package com.example.data.exam

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.data.ai.MissingOnlineApiKeyException
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.master.MathUnicodeFormatter
import com.example.data.media.NotebookImageHelper
import com.example.model.OnlineExamQuestion
import com.example.model.OnlineExamQuestionEvaluation
import com.example.model.OnlineExamQuestionType
import com.example.model.OnlineExamResultReport
import com.example.model.WbbseExamCategory
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

private const val ONLINE_EXAM_TAG = "OnlineExamStudioService"
private const val HISTORY_PREFS_NAME = "eduai_online_exam_history_prefs"
private const val MAX_STORED_STEMS_PER_BUCKET = 45
private const val MAX_STEMS_IN_PROMPT = 36
private const val BATCH_TIMEOUT_MS = 65_000L

/**
 * Local SharedPreferences rolling history store that tracks previously generated question stems
 * per subject & chapter so every new Online Exam Studio generation is 100% fresh & non-repeating.
 */
object OnlineExamHistoryStore {

    fun getRecentStems(
        context: Context,
        subject: WbbseSubject,
        selectedChapters: List<String>
    ): List<String> {
        val prefs = context.applicationContext.getSharedPreferences(HISTORY_PREFS_NAME, Context.MODE_PRIVATE)
        val collected = LinkedHashSet<String>()
        selectedChapters.forEach { chapter ->
            loadList(prefs.getString(bucketKey(subject.id, chapter), null)).forEach { collected.add(it) }
        }
        loadList(prefs.getString(subjectBucketKey(subject.id), null)).forEach { collected.add(it) }
        return collected.toList().takeLast(MAX_STEMS_IN_PROMPT)
    }

    fun recordGeneratedQuestions(
        context: Context,
        subject: WbbseSubject,
        questions: List<OnlineExamQuestion>
    ) {
        if (questions.isEmpty()) return
        val prefs = context.applicationContext.getSharedPreferences(HISTORY_PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()

        // 1. Update subject-wide rolling list
        val subjectKey = subjectBucketKey(subject.id)
        val subjectList = loadList(prefs.getString(subjectKey, null)).toMutableList()
        questions.forEach { q ->
            val summary = summarizeStem(q.questionText)
            if (summary.isNotBlank() && subjectList.none { normalizeKey(it) == normalizeKey(summary) }) {
                subjectList.add(summary)
            }
        }
        editor.putString(subjectKey, encodeList(subjectList.takeLast(MAX_STORED_STEMS_PER_BUCKET)))

        // 2. Update chapter-level rolling lists
        questions.groupBy { it.chapterName.ifBlank { "general" } }.forEach { (chapter, qs) ->
            val key = bucketKey(subject.id, chapter)
            val existing = loadList(prefs.getString(key, null)).toMutableList()
            qs.forEach { q ->
                val summary = summarizeStem(q.questionText)
                if (summary.isNotBlank() && existing.none { normalizeKey(it) == normalizeKey(summary) }) {
                    existing.add(summary)
                }
            }
            editor.putString(key, encodeList(existing.takeLast(MAX_STORED_STEMS_PER_BUCKET)))
        }
        editor.apply()
    }

    private fun subjectBucketKey(subjectId: String): String = "stems_subj_$subjectId"

    private fun bucketKey(subjectId: String, chapter: String): String {
        val norm = normalizeKey(chapter).take(36)
        return "stems_${subjectId}_${norm.hashCode()}"
    }

    private fun summarizeStem(raw: String): String {
        return raw.replace(Regex("\\s+"), " ").trim().take(85)
    }

    internal fun normalizeKey(raw: String): String {
        return Normalizer.normalize(raw, Normalizer.Form.NFC)
            .lowercase(Locale.ROOT)
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
    }

    private fun loadList(jsonStr: String?): List<String> {
        if (jsonStr.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(jsonStr)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotBlank()) add(v)
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun encodeList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }
}

/**
 * Direct Multi-Provider REST Exam Generation & Vision/Text Evaluation Engine for Online Exam Studio.
 * - Smart batching (10–15 questions per API call, max 2 concurrent batches) supports up to 120 questions safely.
 * - Strict anti-repeat prompt with rolling recent-stems exclusion + unique session seed + temperature = 0.85.
 * - Client-side MCQ option shuffling + strict WBBSE Class 10 Study-Only guardrail enforced on every call.
 */
class OnlineExamStudioService(
    private val appContext: Context
) {
    private val batchAngles = listOf(
        "Conceptual Core & Textbook Definitions",
        "Application-Based, Numerical & Reasoning",
        "Twisted WBBSE Board Patterns & Assertion/Cause-Effect",
        "Deep Sub-Topics, Comparisons, Dates, Formulas & Exceptions",
        "Analytical, Diagram/Map/Grammar & Practical Case Scenarios",
        "High-Scoring Madhyamik Differentiators & Critical Thinking"
    )

    suspend fun generateUniqueExamPaper(
        subject: WbbseSubject,
        category: WbbseExamCategory? = null,
        chapters: List<String>,
        isFullSyllabus: Boolean,
        questionType: OnlineExamQuestionType,
        requestedCount: Int,
        onProgress: (completedCount: Int, totalCount: Int, statusBn: String) -> Unit
    ): Result<List<OnlineExamQuestion>> = withContext(Dispatchers.IO) {
        try {
            val safeTotal = requestedCount.coerceIn(10, 120)
            val batchSize = questionType.batchSize
            val batchSizes = buildList {
                var remaining = safeTotal
                while (remaining > 0) {
                    val chunk = remaining.coerceAtMost(batchSize)
                    add(chunk)
                    remaining -= chunk
                }
            }

            val sessionSeed = "${System.currentTimeMillis()}-${Random.nextInt(100_000, 999_999)}"
            val recentStems = OnlineExamHistoryStore.getRecentStems(appContext, subject, chapters)
            val chapterScopeText = if (isFullSyllabus || chapters.isEmpty()) {
                category?.focusHintBn ?: "Full WBBSE Class 10 Syllabus (${chapters.take(10).joinToString(", ")})"
            } else {
                chapters.joinToString(", ")
            }

            val totalBatches = batchSizes.size
            onProgress(
                0,
                safeTotal,
                "ইউনিক প্রশ্নপত্র তৈরি হচ্ছে (ব্যাচ ১/$totalBatches • ${MultiProviderOnlineAiClient.activeProviderLabel()})..."
            )

            // Controlled concurrency (max 2 parallel batches) prevents timeout & speeds up 40-120 question papers
            val semaphore = Semaphore(2)
            val completedLock = Any()
            var completedSoFar = 0
            var completedBatches = 0

            val batchResults = coroutineScope {
                batchSizes.mapIndexed { batchIndex, chunkCount ->
                    async {
                        semaphore.withPermit {
                            val angle = batchAngles[batchIndex % batchAngles.size]
                            val batchFocusChapters = pickChaptersForBatch(
                                chapters = chapters,
                                isFullSyllabus = isFullSyllabus,
                                batchIndex = batchIndex
                            )
                            val generated = generateSingleBatch(
                                subject = subject,
                                category = category,
                                chapterScopeText = batchFocusChapters.ifBlank { chapterScopeText },
                                questionType = questionType,
                                count = chunkCount,
                                batchIndex = batchIndex,
                                totalBatches = totalBatches,
                                sessionSeed = "$sessionSeed-B${batchIndex + 1}",
                                angleFocus = angle,
                                recentStems = recentStems
                            )
                            synchronized(completedLock) {
                                completedBatches += 1
                                completedSoFar = (completedSoFar + generated.size).coerceAtMost(safeTotal)
                                onProgress(
                                    completedSoFar,
                                    safeTotal,
                                    "ব্যাচ $completedBatches/$totalBatches সম্পন্ন ($completedSoFar/$safeTotal ইউনিক প্রশ্ন তৈরি)..."
                                )
                            }
                            generated
                        }
                    }
                }.awaitAll()
            }

            // Deduplicate across batches by normalized question stem
            val seenNorm = HashSet<String>(recentStems.map { OnlineExamHistoryStore.normalizeKey(it) })
            val uniqueQuestions = mutableListOf<OnlineExamQuestion>()
            batchResults.flatten().forEach { rawQ ->
                val norm = OnlineExamHistoryStore.normalizeKey(rawQ.questionText)
                if (norm.length >= 6 && seenNorm.add(norm)) {
                    uniqueQuestions.add(rawQ)
                }
            }

            // If deduplication trimmed a few items, do 1 lightweight top-up batch if still short
            val deficit = safeTotal - uniqueQuestions.size
            if (deficit in 1..20 && uniqueQuestions.isNotEmpty()) {
                onProgress(
                    uniqueQuestions.size,
                    safeTotal,
                    "অবশিষ্ট $deficit টি ইউনিক প্রশ্ন চূড়ান্ত করা হচ্ছে..."
                )
                val extraStems = (recentStems + uniqueQuestions.map { it.questionText.take(80) }).takeLast(MAX_STEMS_IN_PROMPT)
                val topUp = runCatching {
                    generateSingleBatch(
                        subject = subject,
                        category = category,
                        chapterScopeText = chapterScopeText,
                        questionType = questionType,
                        count = deficit,
                        batchIndex = totalBatches,
                        totalBatches = totalBatches + 1,
                        sessionSeed = "$sessionSeed-TOPUP",
                        angleFocus = "Fresh Uncovered Sub-Topics & Twisted Board Questions",
                        recentStems = extraStems
                    )
                }.getOrElse { emptyList() }

                topUp.forEach { q ->
                    val norm = OnlineExamHistoryStore.normalizeKey(q.questionText)
                    if (uniqueQuestions.size < safeTotal && norm.length >= 6 && seenNorm.add(norm)) {
                        uniqueQuestions.add(q)
                    }
                }
            }

            if (uniqueQuestions.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("অনলাইন AI থেকে প্রশ্নপত্র তৈরি করা যায়নি। API Key ও ইন্টারনেট সংযোগ যাচাই করে আবার চেষ্টা করো।")
                )
            }

            // Finalize numbering, unique IDs, and client-side randomized MCQ option shuffling
            val rng = Random(System.currentTimeMillis())
            val finalized = uniqueQuestions.take(safeTotal).mapIndexed { index, q ->
                val num = index + 1
                val baseId = "oe_${sessionSeed}_$num"
                if (q.type == OnlineExamQuestionType.MCQ && q.options.size == 4) {
                    shuffleMcqOptions(q.copy(id = baseId, number = num), rng)
                } else {
                    q.copy(id = baseId, number = num)
                }
            }

            OnlineExamHistoryStore.recordGeneratedQuestions(appContext, subject, finalized)
            Result.success(finalized)
        } catch (e: MissingOnlineApiKeyException) {
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(ONLINE_EXAM_TAG, "Failed to generate unique online exam paper", e)
            Result.failure(
                IllegalStateException(
                    MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(e)
                )
            )
        }
    }

    private suspend fun generateSingleBatch(
        subject: WbbseSubject,
        category: WbbseExamCategory? = null,
        chapterScopeText: String,
        questionType: OnlineExamQuestionType,
        count: Int,
        batchIndex: Int,
        totalBatches: Int,
        sessionSeed: String,
        angleFocus: String,
        recentStems: List<String>
    ): List<OnlineExamQuestion> {
        val recentBlock = if (recentStems.isEmpty()) {
            "None yet."
        } else {
            recentStems.joinToString(separator = " | ") { it.replace("\"", "'") }
        }

        val languageRule = if (subject == WbbseSubject.ENGLISH) {
            "Write questions, options, and model answers in authentic WBBSE Class 10 English, with concise Bengali explanations in explanationBn."
        } else {
            "Write questions, options, explanations, and model answers in pure, natural WBBSE Class 10 Bengali (use clean Unicode symbols ², ³, ₂, ₄, ×, ÷, √, π, Δ instead of LaTeX)."
        }

        val typeSpec = category?.let { WbbseMarkDistribution.getSpec(it, questionType) }
            ?: WbbseMarkDistribution.getSpec(subject, questionType)
        val distributionRule = category?.let { WbbseMarkDistribution.buildCategoryDistributionRule(it) }
            ?: WbbseMarkDistribution.buildSubjectDistributionRule(subject)
        val subjectLabel = category?.let { "${it.titleBn} (${it.englishName})" }
            ?: "${subject.bengaliName} (${subject.englishName})"

        val schemaDescription = when (questionType) {
            OnlineExamQuestionType.MCQ -> """
                {
                  "questions": [
                    {
                      "chapter": "Chapter name",
                      "question": "Unique WBBSE Class 10 MCQ question",
                      "marks": 1,
                      "options": ["Option A", "Option B", "Option C", "Option D"],
                      "correctIndex": 0,
                      "explanationBn": "Short 1-2 line Bengali explanation of the right answer"
                    }
                  ]
                }
            """.trimIndent()

            OnlineExamQuestionType.SAQ -> """
                {
                  "questions": [
                    {
                      "chapter": "Chapter name",
                      "question": "Unique WBBSE Class 10 Short Answer Question (${typeSpec.marksBadgeBn})",
                      "marks": ${typeSpec.defaultMarks},
                      "modelAnswerBn": "Crisp WBBSE board-standard full-marks answer matching ${typeSpec.marksBadgeBn}",
                      "keyTerms": ["keyword1", "keyword2", "keyword3"]
                    }
                  ]
                }
            """.trimIndent()

            OnlineExamQuestionType.ANALYTICAL -> """
                {
                  "questions": [
                    {
                      "chapter": "Chapter name",
                      "question": "Unique WBBSE Class 10 Analytical/Explanatory Question (strictly ${typeSpec.defaultMarks} marks)",
                      "marks": ${typeSpec.defaultMarks},
                      "modelAnswerBn": "Structured ${typeSpec.defaultMarks}-mark WBBSE board model answer with clear points, dates/examples or sketch-diagram notes",
                      "keyTerms": ["keyword1", "keyword2", "keyword3", "keyword4"]
                    }
                  ]
                }
            """.trimIndent()

            OnlineExamQuestionType.LAQ -> """
                {
                  "questions": [
                    {
                      "chapter": "Chapter name",
                      "question": "Unique WBBSE Class 10 Long/Writing Question (${typeSpec.marksBadgeBn})",
                      "marks": ${typeSpec.defaultMarks},
                      "modelAnswerBn": "Structured WBBSE full-marks model answer (${typeSpec.marksBadgeBn}) with sub-headings, formula/date/diagram/format notes",
                      "keyTerms": ["keyword1", "keyword2", "keyword3", "keyword4"]
                    }
                  ]
                }
            """.trimIndent()
        }

        val prompt = """
            Session Seed: $sessionSeed (Batch ${batchIndex + 1} of $totalBatches)
            Batch Variation Focus: $angleFocus

            Generate a 100% NEW, unique, non-repeating WBBSE Class 10 question paper. Vary the question angles (conceptual, application-based, twisted board patterns, different sub-topics). DO NOT repeat or paraphrase any of these previously generated questions: [$recentBlock].

            Exam Blueprint:
            - Board: West Bengal Board of Secondary Education (WBBSE Madhyamik Class 10)
            - Exam Category & Scope: $subjectLabel
            - Chapters Scope: $chapterScopeText
            - Question Type: ${typeSpec.labelBn} (${typeSpec.marksBadgeBn})
            - MANDATORY MARK & SCOPE RULE: $distributionRule
            - STRICT QUESTION TYPE RULE: ${typeSpec.aiGenerationRule}
            - Allowed numeric values for "marks" in JSON: ${typeSpec.allowedMarks.joinToString(", ")}
            - Exact Number of Questions in THIS batch: $count
            - $languageRule
            - Every single question inside this batch MUST cover a distinct concept/sub-topic with zero duplication.

            Return ONLY a valid raw JSON object matching this exact schema:
            $schemaDescription
        """.trimIndent()

        val maxTokens = when (questionType) {
            OnlineExamQuestionType.MCQ -> 3600
            OnlineExamQuestionType.SAQ -> 3600
            OnlineExamQuestionType.ANALYTICAL -> 3800
            OnlineExamQuestionType.LAQ -> 4096
        }

        val rawJson = withTimeout(BATCH_TIMEOUT_MS) {
            MultiProviderOnlineAiClient.generateJsonObject(
                userPrompt = prompt,
                roleInstruction = "You are a veteran WBBSE Class 10 Madhyamik Question Paper Setter strictly following authentic subject-wise WBBSE mark distributions.",
                temperature = 0.85,
                maxTokens = maxTokens
            )
        }

        return parseGeneratedQuestions(rawJson, subject, category, questionType, chapterScopeText)
    }

    private fun parseGeneratedQuestions(
        rawJson: String,
        subject: WbbseSubject,
        category: WbbseExamCategory?,
        questionType: OnlineExamQuestionType,
        fallbackChapter: String
    ): List<OnlineExamQuestion> {
        val obj = runCatching { JSONObject(rawJson) }.getOrNull() ?: return emptyList()
        val arr = obj.optJSONArray("questions") ?: return emptyList()
        val out = mutableListOf<OnlineExamQuestion>()

        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val qText = MathUnicodeFormatter.format(item.optString("question").trim())
            if (qText.length < 6) continue

            val chapter = item.optString("chapter").trim().ifBlank { fallbackChapter.take(40) }
            val typeSpec = category?.let { WbbseMarkDistribution.getSpec(it, questionType) }
                ?: WbbseMarkDistribution.getSpec(subject, questionType)
            val rawMarks = item.optInt("marks", typeSpec.defaultMarks).coerceIn(1, 10)
            val marks = category?.let { WbbseMarkDistribution.enforceMarks(rawMarks, it, questionType, qText) }
                ?: WbbseMarkDistribution.enforceMarks(rawMarks, subject, questionType, qText)

            if (questionType == OnlineExamQuestionType.MCQ) {
                val optsArr = item.optJSONArray("options") ?: continue
                val opts = mutableListOf<String>()
                for (j in 0 until optsArr.length()) {
                    val o = MathUnicodeFormatter.format(optsArr.optString(j).trim())
                    if (o.isNotBlank()) opts.add(o)
                }
                if (opts.size < 4) continue
                val fourOpts = opts.take(4)
                val correctIdx = item.optInt("correctIndex", 0).coerceIn(0, 3)
                val exp = MathUnicodeFormatter.format(
                    item.optString("explanationBn").trim()
                        .ifBlank { "সঠিক উত্তর: ${fourOpts[correctIdx]}" }
                )
                out.add(
                    OnlineExamQuestion(
                        id = "tmp_$i",
                        number = i + 1,
                        type = OnlineExamQuestionType.MCQ,
                        chapterName = chapter,
                        questionText = qText,
                        marks = 1,
                        options = fourOpts,
                        correctOptionIndex = correctIdx,
                        explanationBn = exp,
                        modelAnswerBn = "${fourOpts[correctIdx]} — $exp"
                    )
                )
            } else {
                val modelAns = MathUnicodeFormatter.format(
                    item.optString("modelAnswerBn").trim()
                        .ifBlank { "পাঠ্যবইয়ের মূল সংজ্ঞা, সূত্র/যুক্তি ও স্পষ্ট উদাহরণ দিয়ে ধাপে ধাপে উত্তর লেখো।" }
                )
                val termsArr = item.optJSONArray("keyTerms")
                val terms = buildList {
                    if (termsArr != null) {
                        for (j in 0 until termsArr.length()) {
                            val t = termsArr.optString(j).trim()
                            if (t.isNotBlank()) add(t)
                        }
                    }
                }
                out.add(
                    OnlineExamQuestion(
                        id = "tmp_$i",
                        number = i + 1,
                        type = questionType,
                        chapterName = chapter,
                        questionText = qText,
                        marks = marks,
                        modelAnswerBn = modelAns,
                        keyTerms = terms
                    )
                )
            }
        }
        return out
    }

    private fun shuffleMcqOptions(question: OnlineExamQuestion, rng: Random): OnlineExamQuestion {
        if (question.options.size != 4 || question.correctOptionIndex !in 0..3) return question
        val indexed = question.options.mapIndexed { idx, opt -> idx to opt }.shuffled(rng)
        val newCorrectIdx = indexed.indexOfFirst { it.first == question.correctOptionIndex }.coerceIn(0, 3)
        return question.copy(
            options = indexed.map { it.second },
            correctOptionIndex = newCorrectIdx
        )
    }

    private fun pickChaptersForBatch(
        chapters: List<String>,
        isFullSyllabus: Boolean,
        batchIndex: Int
    ): String {
        if (chapters.isEmpty()) return ""
        if (!isFullSyllabus && chapters.size <= 4) {
            return chapters.joinToString(", ")
        }
        // Rotate chapter subsets across batches so large papers cover the entire syllabus evenly without repetition
        val sliceSize = 3.coerceAtMost(chapters.size)
        val start = (batchIndex * sliceSize) % chapters.size
        val picked = (0 until sliceSize).map { offset ->
            chapters[(start + offset) % chapters.size]
        }.distinct()
        return picked.joinToString(", ")
    }

    // ==================== Interactive Exam Grading (MCQ Auto + SAQ/LAQ AI Vision/Text) ====================

    suspend fun evaluateExamSubmission(
        sessionId: String,
        subject: WbbseSubject,
        category: WbbseExamCategory? = null,
        questionType: OnlineExamQuestionType,
        chaptersLabelBn: String,
        questions: List<OnlineExamQuestion>,
        mcqAnswers: Map<String, Int>,
        typedAnswers: Map<String, String>,
        attachedPhotoPaths: Map<String, String>,
        onProgress: (String) -> Unit
    ): Result<OnlineExamResultReport> = withContext(Dispatchers.IO) {
        try {
            if (questionType == OnlineExamQuestionType.MCQ) {
                return@withContext Result.success(
                    gradeMcqPaperLocally(
                        sessionId = sessionId,
                        subject = subject,
                        category = category,
                        chaptersLabelBn = chaptersLabelBn,
                        questions = questions,
                        mcqAnswers = mcqAnswers
                    )
                )
            }

            // SAQ & LAQ: Evaluate handwritten photo uploads + typed answers via active Online AI provider
            val evaluationsById = HashMap<String, OnlineExamQuestionEvaluation>(questions.size)

            val photoQuestions = mutableListOf<OnlineExamQuestion>()
            val textOnlyQuestions = mutableListOf<OnlineExamQuestion>()

            questions.forEach { q ->
                val typed = typedAnswers[q.id]?.trim().orEmpty()
                val photoPath = attachedPhotoPaths[q.id]?.trim().orEmpty()
                when {
                    photoPath.isNotBlank() -> photoQuestions.add(q)
                    typed.isNotBlank() -> textOnlyQuestions.add(q)
                    else -> {
                        evaluationsById[q.id] = OnlineExamQuestionEvaluation(
                            questionId = q.id,
                            questionNumber = q.number,
                            obtainedMarks = 0f,
                            maxMarks = q.marks.toFloat(),
                            isCorrect = false,
                            mistakeSummaryBn = "এই প্রশ্নটির উত্তর লেখা বা ছবি আপলোড করা হয়নি।",
                            modelAnswerBn = q.modelAnswerBn,
                            feedbackBn = "মডেল উত্তরটি পড়ে মূল পয়েন্টগুলো খাতায় অনুশীলন করো।"
                        )
                    }
                }
            }

            // 1. Evaluate photo-attached answers (1–2 per Vision API call for crisp handwriting OCR)
            photoQuestions.chunked(2).forEachIndexed { idx, chunk ->
                onProgress("হাতের লেখা খাতার ছবি মূল্যায়ন হচ্ছে (${idx + 1}/${((photoQuestions.size + 1) / 2).coerceAtLeast(1)})...")
                val bitmaps = mutableListOf<Bitmap>()
                val descriptions = buildString {
                    chunk.forEachIndexed { imgIdx, q ->
                        val bmp = attachedPhotoPaths[q.id]?.let { NotebookImageHelper.decodeFullBitmap(it) }
                        if (bmp != null) bitmaps.add(bmp)
                        val typed = typedAnswers[q.id]?.trim().orEmpty()
                        appendLine("Question ID: ${q.id} | Q#${q.number} (Max Marks: ${q.marks})")
                        appendLine("Question: ${q.questionText}")
                        appendLine("Expected Model Answer: ${q.modelAnswerBn}")
                        if (typed.isNotBlank()) appendLine("Student Typed Answer: $typed")
                        if (bmp != null) appendLine("Attached Handwritten Sheet Image #${imgIdx + 1} corresponds to Question ID ${q.id}.")
                        appendLine("---")
                    }
                }
                val batchEval = evaluateSubjectiveChunkOnline(
                    subject = subject,
                    category = category,
                    chunk = chunk,
                    promptBody = descriptions,
                    images = bitmaps
                )
                batchEval.forEach { evaluationsById[it.questionId] = it }
            }

            // 2. Evaluate text-only answers in batches of up to 8 per API call
            textOnlyQuestions.chunked(8).forEachIndexed { idx, chunk ->
                val totalChunks = ((textOnlyQuestions.size + 7) / 8).coerceAtLeast(1)
                onProgress("লিখিত উত্তর AI মূল্যায়ন করছে (ব্যাচ ${idx + 1}/$totalChunks)...")
                val descriptions = buildString {
                    chunk.forEach { q ->
                        val typed = typedAnswers[q.id]?.trim().orEmpty()
                        appendLine("Question ID: ${q.id} | Q#${q.number} (Max Marks: ${q.marks})")
                        appendLine("Question: ${q.questionText}")
                        appendLine("Expected Model Answer: ${q.modelAnswerBn}")
                        appendLine("Student Answer: $typed")
                        appendLine("---")
                    }
                }
                val batchEval = evaluateSubjectiveChunkOnline(
                    subject = subject,
                    category = category,
                    chunk = chunk,
                    promptBody = descriptions,
                    images = emptyList()
                )
                batchEval.forEach { evaluationsById[it.questionId] = it }
            }

            val orderedResults = questions.map { q ->
                evaluationsById[q.id] ?: OnlineExamQuestionEvaluation(
                    questionId = q.id,
                    questionNumber = q.number,
                    obtainedMarks = 0f,
                    maxMarks = q.marks.toFloat(),
                    isCorrect = false,
                    mistakeSummaryBn = "মূল্যায়ন সম্পূর্ণ হয়নি।",
                    modelAnswerBn = q.modelAnswerBn,
                    feedbackBn = "মডেল উত্তরটি মিলিয়ে নাও।"
                )
            }

            val totalObtained = orderedResults.sumOf { it.obtainedMarks.toDouble() }.toFloat()
            val totalMax = orderedResults.sumOf { it.maxMarks.toDouble() }.toFloat().coerceAtLeast(1f)
            val accuracy = ((totalObtained / totalMax) * 100f).roundToInt().coerceIn(0, 100)
            val correctCount = orderedResults.count { it.isCorrect }
            val wrongCount = orderedResults.size - correctCount
            val xp = (correctCount * 10) + if (accuracy >= 80) 30 else if (accuracy >= 60) 15 else 5

            Result.success(
                OnlineExamResultReport(
                    sessionId = sessionId,
                    subject = subject,
                    category = category,
                    questionType = questionType,
                    chaptersLabelBn = chaptersLabelBn,
                    totalObtained = ((totalObtained * 2f).roundToInt() / 2f),
                    totalMaxMarks = totalMax,
                    accuracyPercent = accuracy,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    xpAwarded = xp,
                    providerBadge = MultiProviderOnlineAiClient.activeProviderBadge(),
                    overallVerdictBn = buildOverallVerdict(accuracy, subject, category, questionType),
                    questionResults = orderedResults,
                    savedToResultsAndMistakeBook = true
                )
            )
        } catch (e: MissingOnlineApiKeyException) {
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(ONLINE_EXAM_TAG, "Online exam evaluation failed", e)
            Result.failure(
                IllegalStateException(
                    e.localizedMessage ?: "উত্তর মূল্যায়ন করা যায়নি। আবার চেষ্টা করো।"
                )
            )
        }
    }

    private suspend fun evaluateSubjectiveChunkOnline(
        subject: WbbseSubject,
        category: WbbseExamCategory?,
        chunk: List<OnlineExamQuestion>,
        promptBody: String,
        images: List<Bitmap>
    ): List<OnlineExamQuestionEvaluation> {
        val subjectRule = category?.let { WbbseMarkDistribution.buildCategoryDistributionRule(it) }
            ?: WbbseMarkDistribution.buildSubjectDistributionRule(subject)
        val scopeLabel = category?.let { "${it.titleBn} (${it.englishName})" }
            ?: "${subject.bengaliName} (${subject.englishName})"
        val prompt = """
            You are a strict, encouraging WBBSE (West Bengal Board of Secondary Education, Madhyamik Class 10) Board Examiner.
            Grade each student answer below strictly out of its exact Max Marks shown per question (0.5 mark increments, from 0.0 to Max Marks).
            MANDATORY WBBSE MARKING RULE: $subjectRule
            ${if (images.isNotEmpty()) "Carefully read the attached handwritten answer sheet image(s) for the corresponding question IDs." else ""}

            Category/Subject: $scopeLabel
            Questions & Student Submissions:
            $promptBody

            Return ONLY a valid raw JSON object matching this exact schema:
            {
              "evaluations": [
                {
                  "questionId": "exact questionId from above",
                  "obtainedMarks": 0.0 to Max Marks (e.g., 8 for History LAQ, 3 for Physical Science LAQ, 4 for Siraj/Bonganubad, 8 for Vocab, 10 for Writing/Essay),
                  "mistakeSummaryBn": "Exact mistakes, missing keywords, spelling/unit/formula/diagram gaps in Bengali (or 'কোনো বড় ভুল নেই' if full marks)",
                  "modelAnswerBn": "Concise board-ready full-marks model answer matching that question's exact WBBSE Max Marks",
                  "feedbackBn": "1-2 line constructive Bengali feedback for Madhyamik full marks"
                }
              ]
            }
            Use clean Unicode symbols (², ³, ₂, ₄, ×, ÷, √, π, Δ) instead of LaTeX.
        """.trimIndent()

        val rawJson = withTimeout(BATCH_TIMEOUT_MS) {
            MultiProviderOnlineAiClient.generateJsonObject(
                userPrompt = prompt,
                roleInstruction = "You are a strict WBBSE Class 10 Board Examiner grading SAQ/LAQ typed answers and handwritten notebook photos.",
                images = images,
                temperature = 0.2,
                maxTokens = 3072
            )
        }

        val parsedMap = HashMap<String, JSONObject>()
        runCatching {
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("evaluations")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val qId = obj.optString("questionId").trim()
                    if (qId.isNotBlank()) parsedMap[qId] = obj
                }
            }
        }

        return chunk.map { q ->
            val item = parsedMap[q.id]
            val maxM = q.marks.toFloat().coerceAtLeast(1f)
            val rawScore = item?.optDouble("obtainedMarks", -1.0) ?: -1.0
            val awarded = if (rawScore >= 0.0) {
                (((rawScore * 2.0).roundToInt() / 2.0).toFloat()).coerceIn(0f, maxM)
            } else {
                0f
            }
            val isCorrect = awarded >= (maxM * 0.65f)
            val mistake = MathUnicodeFormatter.format(
                item?.optString("mistakeSummaryBn")?.trim().orEmpty().ifBlank {
                    if (isCorrect) "ভালো লিখেছ! কোনো বড় ভুল ধরা পড়েনি।" else "মূল পাঠ্যবইয়ের কীওয়ার্ড/ধাপ অসম্পূর্ণ রয়েছে।"
                }
            )
            val modelAns = MathUnicodeFormatter.format(
                item?.optString("modelAnswerBn")?.trim().orEmpty().ifBlank { q.modelAnswerBn }
            )
            val feedback = MathUnicodeFormatter.format(
                item?.optString("feedbackBn")?.trim().orEmpty().ifBlank {
                    if (isCorrect) "বোর্ড পরীক্ষার মানদণ্ডে দারুণ উত্তর!" else "মডেল উত্তরটি দেখে মূল পয়েন্টগুলো পুনরায় লেখো।"
                }
            )
            OnlineExamQuestionEvaluation(
                questionId = q.id,
                questionNumber = q.number,
                obtainedMarks = awarded,
                maxMarks = maxM,
                isCorrect = isCorrect,
                mistakeSummaryBn = mistake,
                modelAnswerBn = modelAns,
                feedbackBn = feedback
            )
        }
    }

    private fun gradeMcqPaperLocally(
        sessionId: String,
        subject: WbbseSubject,
        category: WbbseExamCategory?,
        chaptersLabelBn: String,
        questions: List<OnlineExamQuestion>,
        mcqAnswers: Map<String, Int>
    ): OnlineExamResultReport {
        val results = questions.map { q ->
            val picked = mcqAnswers[q.id]
            val correct = picked != null && picked == q.correctOptionIndex
            val rightText = q.options.getOrNull(q.correctOptionIndex).orEmpty()
            val pickedText = picked?.let { q.options.getOrNull(it) }
            val mistake = when {
                correct -> "সঠিক উত্তর নির্বাচন করেছ।"
                pickedText == null -> "উত্তর দাওনি। সঠিক উত্তর: $rightText"
                else -> "তুমি বেছেছ '$pickedText', কিন্তু সঠিক উত্তর '$rightText'।"
            }
            OnlineExamQuestionEvaluation(
                questionId = q.id,
                questionNumber = q.number,
                obtainedMarks = if (correct) 1f else 0f,
                maxMarks = 1f,
                isCorrect = correct,
                mistakeSummaryBn = mistake,
                modelAnswerBn = "$rightText — ${q.explanationBn}",
                feedbackBn = q.explanationBn
            )
        }

        val correctCount = results.count { it.isCorrect }
        val total = results.size.coerceAtLeast(1)
        val accuracy = ((correctCount * 100f) / total).roundToInt().coerceIn(0, 100)
        val xp = (correctCount * 10) + if (accuracy >= 80) 25 else if (accuracy >= 60) 10 else 0

        return OnlineExamResultReport(
            sessionId = sessionId,
            subject = subject,
            category = category,
            questionType = OnlineExamQuestionType.MCQ,
            chaptersLabelBn = chaptersLabelBn,
            totalObtained = correctCount.toFloat(),
            totalMaxMarks = total.toFloat(),
            accuracyPercent = accuracy,
            correctCount = correctCount,
            wrongCount = total - correctCount,
            xpAwarded = xp,
            providerBadge = MultiProviderOnlineAiClient.activeProviderBadge(),
            overallVerdictBn = buildOverallVerdict(accuracy, subject, category, OnlineExamQuestionType.MCQ),
            questionResults = results,
            savedToResultsAndMistakeBook = true
        )
    }

    private fun buildOverallVerdict(
        accuracy: Int,
        subject: WbbseSubject,
        category: WbbseExamCategory?,
        type: OnlineExamQuestionType
    ): String {
        val spec = category?.let { WbbseMarkDistribution.getSpec(it, type) }
            ?: WbbseMarkDistribution.getSpec(subject, type)
        val titlePrefix = category?.shortPillBn ?: subject.bengaliName
        return when {
            accuracy >= 90 -> "🏆 অসাধারণ! $titlePrefix — ${spec.labelBn} (${spec.marksBadgeBn}) পরীক্ষায় তুমি মাধ্যমিক টপার মানের পারফরম্যান্স দেখিয়েছ!"
            accuracy >= 75 -> "🌟 দারুণ প্রস্তুতি! আর কয়েকটি ভুল শুধরে নিলেই বোর্ডে ৯৫%+ নিশ্চিত।"
            accuracy >= 55 -> "📘 ভালো চেষ্টা! ভুল প্রশ্নগুলো 'ভুলের খাতা' থেকে রিভিশন করলে নম্বর দ্রুত বাড়বে।"
            else -> "🔁 হতাশ হয়ো না! নিচের মডেল উত্তর ও ভুলের ব্যাখ্যা পড়ে নতুন আরেকটি সেটে পরীক্ষা দাও।"
        }
    }
}
