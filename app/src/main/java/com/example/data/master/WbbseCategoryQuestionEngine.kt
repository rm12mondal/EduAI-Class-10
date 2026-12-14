package com.example.data.master

import android.content.Context
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.exam.OnlineExamHistoryStore
import com.example.data.exam.ShortMasterLocalBank
import com.example.data.exam.WbbseExamBank
import com.example.data.local.MasterDataEntity
import com.example.data.local.TopicImportance
import com.example.model.BrahmastramExamQuestion
import com.example.model.BrahmastramStudyNote
import com.example.model.OnlineExamQuestion
import com.example.model.OnlineExamQuestionEvaluation
import com.example.model.OnlineExamQuestionType
import com.example.model.OnlineExamResultReport
import com.example.model.RapidFireQuestion
import com.example.model.RapidFireQuestionType
import com.example.model.TopperInlineQuestionFilter
import com.example.model.TopperQuestion
import com.example.model.TopperSectionType
import com.example.model.WbbseExamCategory
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import com.example.ui.master.HundredSetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Unified Question & Study Note Engine for ALL 16 official WBBSE Madhyamik Class 10 categories
 * ([WbbseExamCategory]).
 *
 * Powers non-repeating 10–60+ sets across Online Exam Studio, Brahmastram, Topper Set 1,
 * Twisted Challenge, 15-Minute Topper Capsule, Rapid Fire, 100/100 Master Hub, and 7 Subjects.
 */
object WbbseCategoryQuestionEngine {

    data class CategorySeed(
        val id: String,
        val category: WbbseExamCategory,
        val subject: WbbseSubject,
        val type: OnlineExamQuestionType,
        val chapter: String,
        val marks: Int,
        val questionText: String,
        val options: List<String> = emptyList(),
        val correctIndex: Int = -1,
        val isTwisted: Boolean = false,
        val simpleMeaningBn: String = "",
        val modelAnswer: String,
        val presentationTip: String = "",
        val keyTerms: List<String> = emptyList()
    )

    // ==================== Public Converters ====================

    fun buildOnlineQuestions(
        category: WbbseExamCategory,
        questionType: OnlineExamQuestionType,
        count: Int,
        chaptersFilter: List<String> = emptyList(),
        masterNotes: List<MasterDataEntity> = emptyList()
    ): List<OnlineExamQuestion> {
        val safeCount = count.coerceIn(1, 120)
        val pool = getExpandedSeeds(
            category = category,
            requestedTypes = setOf(questionType),
            targetCount = safeCount,
            chaptersFilter = chaptersFilter,
            masterNotes = masterNotes
        )
        val rng = Random(System.nanoTime())
        return pool.take(safeCount).mapIndexed { idx, seed ->
            val enforcedMarks = WbbseMarkDistribution.enforceMarks(
                rawMarks = seed.marks,
                category = category,
                type = seed.type,
                questionText = seed.questionText
            )
            if (seed.type == OnlineExamQuestionType.MCQ && seed.options.size >= 4) {
                val indexed = seed.options.take(4).mapIndexed { i, o -> i to o }.shuffled(rng)
                val newCorrect = indexed.indexOfFirst { it.first == seed.correctIndex }.coerceIn(0, 3)
                OnlineExamQuestion(
                    id = "cat_oe_${category.id}_${idx + 1}",
                    number = idx + 1,
                    type = OnlineExamQuestionType.MCQ,
                    chapterName = seed.chapter,
                    questionText = MathUnicodeFormatter.format(seed.questionText),
                    marks = 1,
                    options = indexed.map { MathUnicodeFormatter.format(it.second) },
                    correctOptionIndex = newCorrect,
                    explanationBn = MathUnicodeFormatter.format(seed.modelAnswer),
                    modelAnswerBn = MathUnicodeFormatter.format(seed.modelAnswer),
                    keyTerms = seed.keyTerms
                )
            } else {
                OnlineExamQuestion(
                    id = "cat_oe_${category.id}_${idx + 1}",
                    number = idx + 1,
                    type = seed.type,
                    chapterName = seed.chapter,
                    questionText = MathUnicodeFormatter.format(seed.questionText),
                    marks = enforcedMarks,
                    modelAnswerBn = MathUnicodeFormatter.format(seed.modelAnswer),
                    keyTerms = seed.keyTerms
                )
            }
        }
    }

    fun buildTopperQuestions(
        category: WbbseExamCategory,
        filter: TopperInlineQuestionFilter,
        count: Int,
        twistedPreferred: Boolean = false,
        excludeStems: Set<String> = emptySet(),
        masterNotes: List<MasterDataEntity> = emptyList()
    ): List<TopperQuestion> {
        val safeCount = count.coerceIn(10, 60)
        val typeFilter: Set<OnlineExamQuestionType> = when (filter) {
            TopperInlineQuestionFilter.MCQ -> setOf(OnlineExamQuestionType.MCQ)
            TopperInlineQuestionFilter.SAQ -> setOf(OnlineExamQuestionType.SAQ)
            TopperInlineQuestionFilter.LAQ -> setOf(OnlineExamQuestionType.ANALYTICAL, OnlineExamQuestionType.LAQ)
            TopperInlineQuestionFilter.MIXED -> setOf(
                OnlineExamQuestionType.MCQ,
                OnlineExamQuestionType.SAQ,
                OnlineExamQuestionType.ANALYTICAL,
                OnlineExamQuestionType.LAQ
            )
        }
        val pool = getExpandedSeeds(
            category = category,
            requestedTypes = typeFilter,
            targetCount = safeCount + 12,
            excludeStems = excludeStems,
            masterNotes = masterNotes
        )

        val ordered = if (filter == TopperInlineQuestionFilter.MIXED) {
            val mcqs = pool.filter { it.type == OnlineExamQuestionType.MCQ }.shuffled()
            val saqs = pool.filter { it.type == OnlineExamQuestionType.SAQ }.shuffled()
            val laqs = pool.filter { it.type == OnlineExamQuestionType.ANALYTICAL || it.type == OnlineExamQuestionType.LAQ }.shuffled()
            val mTarget = (safeCount * 0.45f).roundToInt().coerceAtLeast(1)
            val sTarget = (safeCount * 0.30f).roundToInt().coerceAtLeast(1)
            val lTarget = (safeCount - mTarget - sTarget).coerceAtLeast(1)
            val mixed = (mcqs.take(mTarget) + saqs.take(sTarget) + laqs.take(lTarget)).toMutableList()
            val used = mixed.map { normalizeKey(it.questionText) }.toMutableSet()
            pool.shuffled().forEach { s ->
                if (mixed.size < safeCount && used.add(normalizeKey(s.questionText))) {
                    mixed.add(s)
                }
            }
            mixed
        } else {
            val prioritized = if (twistedPreferred) {
                pool.filter { it.isTwisted }.shuffled() + pool.filterNot { it.isTwisted }.shuffled()
            } else {
                pool.shuffled()
            }
            prioritized.take(safeCount)
        }

        val rng = Random(System.nanoTime())
        return ordered.take(safeCount).mapIndexed { idx, seed ->
            val enforcedMarks = WbbseMarkDistribution.enforceMarks(
                rawMarks = seed.marks,
                category = category,
                type = seed.type,
                questionText = seed.questionText
            )
            val section = when {
                seed.type == OnlineExamQuestionType.MCQ -> TopperSectionType.SECTION_A_MCQ
                seed.type == OnlineExamQuestionType.SAQ && enforcedMarks == 1 -> TopperSectionType.SECTION_B_VSAQ
                seed.type == OnlineExamQuestionType.SAQ -> TopperSectionType.SECTION_C_SAQ_2M
                category in setOf(
                    WbbseExamCategory.BENGALI_KONI,
                    WbbseExamCategory.BENGALI_WRITING,
                    WbbseExamCategory.BENGALI_BONGANUBAD,
                    WbbseExamCategory.ENGLISH_WRITING,
                    WbbseExamCategory.ENGLISH_VOCABULARY
                ) && enforcedMarks >= 4 -> TopperSectionType.SECTION_E_SPECIAL
                else -> TopperSectionType.SECTION_D_BROAD
            }
            if (seed.type == OnlineExamQuestionType.MCQ && seed.options.size >= 4) {
                val indexed = seed.options.take(4).mapIndexed { i, o -> i to o }.shuffled(rng)
                val newCorrect = indexed.indexOfFirst { it.first == seed.correctIndex }.coerceIn(0, 3)
                TopperQuestion(
                    id = "tp_cat_${category.id}_${idx + 1}",
                    section = section,
                    marks = 1,
                    chapter = seed.chapter,
                    questionText = MathUnicodeFormatter.format(seed.questionText),
                    options = indexed.map { MathUnicodeFormatter.format(it.second) },
                    correctOptionIndex = newCorrect,
                    isTwisted = seed.isTwisted,
                    simpleMeaningBn = seed.simpleMeaningBn,
                    modelAnswer = MathUnicodeFormatter.format(seed.modelAnswer),
                    presentationTip = seed.presentationTip.ifBlank { "সঠিক বিকল্প বেছে মূল পয়েন্ট মনে রাখো।" },
                    keyTerms = seed.keyTerms
                )
            } else {
                TopperQuestion(
                    id = "tp_cat_${category.id}_${idx + 1}",
                    section = section,
                    marks = enforcedMarks,
                    chapter = seed.chapter,
                    questionText = MathUnicodeFormatter.format(seed.questionText),
                    options = emptyList(),
                    correctOptionIndex = -1,
                    isTwisted = seed.isTwisted,
                    simpleMeaningBn = seed.simpleMeaningBn,
                    modelAnswer = MathUnicodeFormatter.format(seed.modelAnswer),
                    presentationTip = seed.presentationTip.ifBlank {
                        "$enforcedMarks নম্বরের প্রশ্নে ভূমিকা, পয়েন্ট ও মূল কীওয়ার্ড আন্ডারলাইন করবে।"
                    },
                    keyTerms = seed.keyTerms
                )
            }
        }
    }

    fun buildRapidFireQuestions(
        category: WbbseExamCategory?,
        questionType: RapidFireQuestionType,
        count: Int,
        masterNotes: List<MasterDataEntity> = emptyList()
    ): List<RapidFireQuestion> {
        val safeCount = count.coerceIn(10, 60)
        val categories = if (category != null) listOf(category) else WbbseExamCategory.entries
        val targetTypes: Set<OnlineExamQuestionType> = when (questionType) {
            RapidFireQuestionType.MCQ -> setOf(OnlineExamQuestionType.MCQ)
            RapidFireQuestionType.SAQ -> setOf(OnlineExamQuestionType.SAQ)
            RapidFireQuestionType.MIXED -> setOf(OnlineExamQuestionType.MCQ, OnlineExamQuestionType.SAQ)
        }
        val perCat = ((safeCount / categories.size) + 4).coerceAtLeast(if (category != null) safeCount + 8 else 6)
        val seeds = categories.flatMap { cat ->
            getExpandedSeeds(
                category = cat,
                requestedTypes = targetTypes,
                targetCount = perCat,
                masterNotes = masterNotes
            )
        }.distinctBy { normalizeKey(it.questionText) }.shuffled()

        val orderedSeeds = when (questionType) {
            RapidFireQuestionType.MCQ -> seeds.filter { it.options.size >= 4 }
            RapidFireQuestionType.SAQ -> seeds.filter { it.options.isEmpty() }
            RapidFireQuestionType.MIXED -> {
                val m = seeds.filter { it.options.size >= 4 }.take((safeCount + 1) / 2)
                val s = seeds.filter { it.options.isEmpty() }.take(safeCount - m.size)
                (m + s).shuffled()
            }
        }.take(safeCount)

        val rng = Random(System.nanoTime())
        return orderedSeeds.mapIndexed { idx, seed ->
            if (seed.options.size >= 4) {
                val indexed = seed.options.take(4).mapIndexed { i, o -> i to o }.shuffled(rng)
                val newCorrect = indexed.indexOfFirst { it.first == seed.correctIndex }.coerceIn(0, 3)
                RapidFireQuestion(
                    id = "rf_cat_${seed.category.id}_${idx + 1}",
                    subject = seed.subject,
                    chapterLabel = "${seed.category.shortPillBn} • ${seed.chapter}",
                    questionText = MathUnicodeFormatter.format(seed.questionText),
                    options = indexed.map { MathUnicodeFormatter.format(it.second) },
                    correctIndex = newCorrect,
                    explanation = MathUnicodeFormatter.format(seed.modelAnswer),
                    isSaq = false,
                    marks = 1
                )
            } else {
                RapidFireQuestion(
                    id = "rf_cat_${seed.category.id}_${idx + 1}",
                    subject = seed.subject,
                    chapterLabel = "${seed.category.shortPillBn} • ${seed.chapter}",
                    questionText = MathUnicodeFormatter.format(seed.questionText),
                    explanation = MathUnicodeFormatter.format(seed.modelAnswer),
                    isSaq = true,
                    marks = seed.marks.coerceIn(1, 2),
                    modelAnswer = MathUnicodeFormatter.format(seed.modelAnswer),
                    keyTerms = seed.keyTerms
                )
            }
        }
    }

    fun buildBrahmastramNotesForCategory(
        category: WbbseExamCategory,
        completedIds: Set<String>,
        masterNotes: List<MasterDataEntity>,
        targetCount: Int = 20
    ): List<BrahmastramStudyNote> {
        val safeTarget = targetCount.coerceIn(10, 60)
        val seeds = getExpandedSeeds(
            category = category,
            requestedTypes = setOf(
                OnlineExamQuestionType.LAQ,
                OnlineExamQuestionType.ANALYTICAL,
                OnlineExamQuestionType.SAQ,
                OnlineExamQuestionType.MCQ
            ),
            targetCount = safeTarget + 10,
            masterNotes = masterNotes
        )
        val mcqPool = seeds.filter { it.options.size >= 4 }
        val primarySeeds = (seeds.filter { it.type == OnlineExamQuestionType.LAQ || it.type == OnlineExamQuestionType.ANALYTICAL } +
            seeds.filter { it.type == OnlineExamQuestionType.SAQ } +
            mcqPool).distinctBy { normalizeKey(it.questionText) }.take(safeTarget)

        return primarySeeds.mapIndexed { idx, seed ->
            val id = "br_${category.id}_${idx + 1}"
            val enforcedMarks = WbbseMarkDistribution.enforceMarks(
                rawMarks = seed.marks,
                category = category,
                type = seed.type,
                questionText = seed.questionText
            )
            val fallbackMcq = if (seed.options.size >= 4) seed else mcqPool.getOrNull(idx % mcqPool.size.coerceAtLeast(1))
            val pyq = StrictWbbsePrecisionEngine.getPyqTrend(seed.subject.id, seed.chapter, seed.questionText.take(40), TopicImportance.VVI)
            val noteBody = buildString {
                if (seed.simpleMeaningBn.isNotBlank()) {
                    appendLine("🔍 সহজ প্রশ্ন বিশ্লেষণ: ${seed.simpleMeaningBn}")
                    appendLine()
                }
                appendLine(seed.modelAnswer)
                if (seed.presentationTip.isNotBlank()) {
                    appendLine()
                    append("💡 বোর্ড টিপ: ${seed.presentationTip}")
                }
            }
            BrahmastramStudyNote(
                id = id,
                chapter = seed.chapter,
                title = seed.questionText.take(82).let { if (seed.questionText.length > 82) "$it…" else it },
                marksWeight = enforcedMarks,
                pyqBadge = "${pyq.yearsBadge} • ${pyq.probabilityBadge}",
                sureShotNoteBn = MathUnicodeFormatter.format(noteBody),
                topperWritingStructureBn = StrictWbbsePrecisionEngine.formatTopperAnswerSheet(
                    seed.modelAnswer,
                    seed.subject,
                    enforcedMarks
                ),
                keyFormulaOrFact = MathUnicodeFormatter.format(
                    seed.keyTerms.takeIf { it.isNotEmpty() }?.joinToString(" • ") ?: seed.chapter
                ),
                examQuestionPrompt = MathUnicodeFormatter.format(fallbackMcq?.questionText ?: seed.questionText),
                mcqOptions = fallbackMcq?.options?.take(4)?.map { MathUnicodeFormatter.format(it) } ?: emptyList(),
                correctOptionIndex = (fallbackMcq?.correctIndex ?: 0).coerceIn(0, 3),
                isCompleted = id in completedIds
            )
        }
    }

    fun buildBrahmastramQuestionsForCategory(
        category: WbbseExamCategory,
        requestedTypes: Set<OnlineExamQuestionType>,
        count: Int,
        masterNotes: List<MasterDataEntity> = emptyList()
    ): List<BrahmastramExamQuestion> {
        val safeCount = count.coerceIn(10, 60)
        val seeds = getExpandedSeeds(
            category = category,
            requestedTypes = requestedTypes,
            targetCount = safeCount + 8,
            masterNotes = masterNotes
        )
        val selected = if (requestedTypes.size > 1) {
            val m = seeds.filter { it.type == OnlineExamQuestionType.MCQ }.shuffled()
            val s = seeds.filter { it.type == OnlineExamQuestionType.SAQ }.shuffled()
            val l = seeds.filter { it.type == OnlineExamQuestionType.ANALYTICAL || it.type == OnlineExamQuestionType.LAQ }.shuffled()
            val mN = (safeCount * 0.45f).roundToInt().coerceAtLeast(1)
            val sN = (safeCount * 0.30f).roundToInt().coerceAtLeast(1)
            val lN = (safeCount - mN - sN).coerceAtLeast(1)
            val combined = (m.take(mN) + s.take(sN) + l.take(lN)).toMutableList()
            val used = combined.map { normalizeKey(it.questionText) }.toMutableSet()
            seeds.shuffled().forEach { seed ->
                if (combined.size < safeCount && used.add(normalizeKey(seed.questionText))) {
                    combined.add(seed)
                }
            }
            combined
        } else {
            seeds.shuffled()
        }.take(safeCount)

        val rng = Random(System.nanoTime())
        return selected.mapIndexed { idx, seed ->
            val enforcedMarks = WbbseMarkDistribution.enforceMarks(
                rawMarks = seed.marks,
                category = category,
                type = seed.type,
                questionText = seed.questionText
            )
            val trap = StrictWbbsePrecisionEngine.detectQuestionTraps(seed.questionText)
            if (seed.type == OnlineExamQuestionType.MCQ && seed.options.size >= 4) {
                val indexed = seed.options.take(4).mapIndexed { i, o -> i to o }.shuffled(rng)
                val newCorrect = indexed.indexOfFirst { it.first == seed.correctIndex }.coerceIn(0, 3)
                BrahmastramExamQuestion(
                    id = "br_cat_${category.id}_${idx + 1}",
                    sourceNoteId = seed.id,
                    chapter = seed.chapter,
                    questionText = MathUnicodeFormatter.format(seed.questionText),
                    marks = 1,
                    options = indexed.map { MathUnicodeFormatter.format(it.second) },
                    correctOptionIndex = newCorrect,
                    modelAnswer = MathUnicodeFormatter.format(seed.modelAnswer),
                    trapKeywords = trap.detectedTraps,
                    questionType = OnlineExamQuestionType.MCQ
                )
            } else {
                BrahmastramExamQuestion(
                    id = "br_cat_${category.id}_${idx + 1}",
                    sourceNoteId = seed.id,
                    chapter = seed.chapter,
                    questionText = MathUnicodeFormatter.format(seed.questionText),
                    marks = enforcedMarks,
                    options = emptyList(),
                    correctOptionIndex = -1,
                    modelAnswer = MathUnicodeFormatter.format(seed.modelAnswer),
                    trapKeywords = trap.detectedTraps,
                    questionType = seed.type
                )
            }
        }
    }

    // ==================== Online AI + Offline Fallback Generator & Grader ====================

    suspend fun generateOnlineCategoryQuestions(
        appContext: Context,
        category: WbbseExamCategory,
        questionType: OnlineExamQuestionType,
        count: Int,
        chaptersScope: List<String> = emptyList()
    ): List<OnlineExamQuestion> = withContext(Dispatchers.IO) {
        if (!OnlineApiKeyStore.hasActiveApiKey()) {
            return@withContext emptyList()
        }
        val safeCount = count.coerceIn(10, 60)
        val batchSize = questionType.batchSize
        val recentStems = OnlineExamHistoryStore.getRecentStems(appContext, category.linkedSubject, chaptersScope)
        val typeSpec = WbbseMarkDistribution.getSpec(category, questionType)
        val distRule = WbbseMarkDistribution.buildCategoryDistributionRule(category)
        val chapterScopeText = if (chaptersScope.isEmpty()) category.focusHintBn else chaptersScope.joinToString(", ")

        val out = LinkedHashMap<String, OnlineExamQuestion>()
        var remaining = safeCount
        var batchIdx = 0
        while (remaining > 0 && batchIdx < 5) {
            val chunk = remaining.coerceAtMost(batchSize)
            val seed = "${System.currentTimeMillis()}-${Random.nextInt(10000, 99999)}-B$batchIdx"
            val schema = if (questionType == OnlineExamQuestionType.MCQ) {
                """{"questions":[{"chapter":"...","question":"...","marks":1,"options":["A","B","C","D"],"correctIndex":0,"explanationBn":"..."}]}"""
            } else {
                """{"questions":[{"chapter":"...","question":"...","marks":${typeSpec.defaultMarks},"modelAnswerBn":"...","keyTerms":["..."]}]}"""
            }
            val prompt = """
                Session Seed: $seed
                Generate EXACTLY $chunk 100% NEW, non-repeating WBBSE Madhyamik Class 10 questions.
                DO NOT repeat: ${recentStems.take(24).joinToString(" | ")}

                Category Scope (STRICT): ${category.titleBn} (${category.englishName})
                Mandatory Content Scope: ${category.aiPromptScopeRule}
                Chapters/Topics Focus: $chapterScopeText
                Question Type: ${typeSpec.labelBn} (${typeSpec.marksBadgeBn})
                Mandatory Marks Rule: $distRule
                Allowed JSON "marks" values: ${typeSpec.allowedMarks.joinToString(", ")}
                ${if (category.linkedSubject == WbbseSubject.ENGLISH) "Write questions/answers in English with short Bengali explanationBn." else "Write in clear WBBSE Bengali using clean Unicode symbols (², ³, ₂, ₄, ×, ÷, √, π)."}

                Return ONLY raw JSON matching: $schema
            """.trimIndent()

            val rawJson = runCatching {
                withTimeout(55_000L) {
                    MultiProviderOnlineAiClient.generateJsonObject(
                        userPrompt = prompt,
                        roleInstruction = "WBBSE Class 10 Question Paper Setter strictly following category scope and exact board marks.",
                        temperature = 0.8,
                        maxTokens = 3800
                    )
                }
            }.getOrNull() ?: break

            val arr = runCatching { JSONObject(rawJson).optJSONArray("questions") }.getOrNull()
            if (arr != null) {
                val rng = Random(System.nanoTime())
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val qText = MathUnicodeFormatter.format(item.optString("question").trim())
                    if (qText.length < 6) continue
                    val norm = normalizeKey(qText)
                    if (out.containsKey(norm)) continue
                    val chapter = item.optString("chapter").trim().ifBlank { category.shortPillBn }
                    val rawMarks = item.optInt("marks", typeSpec.defaultMarks).coerceIn(1, 10)
                    val enforcedMarks = WbbseMarkDistribution.enforceMarks(rawMarks, category, questionType, qText)

                    if (questionType == OnlineExamQuestionType.MCQ) {
                        val optsArr = item.optJSONArray("options") ?: continue
                        val opts = buildList {
                            for (j in 0 until optsArr.length()) {
                                val s = MathUnicodeFormatter.format(optsArr.optString(j).trim())
                                if (s.isNotBlank()) add(s)
                            }
                        }.take(4)
                        if (opts.size < 4) continue
                        val cIdx = item.optInt("correctIndex", 0).coerceIn(0, 3)
                        val indexed = opts.mapIndexed { idx, s -> idx to s }.shuffled(rng)
                        val newCorrect = indexed.indexOfFirst { it.first == cIdx }.coerceIn(0, 3)
                        val exp = MathUnicodeFormatter.format(
                            item.optString("explanationBn").trim().ifBlank { "সঠিক উত্তর: ${opts[cIdx]}" }
                        )
                        out[norm] = OnlineExamQuestion(
                            id = "ai_${category.id}_${out.size + 1}",
                            number = out.size + 1,
                            type = OnlineExamQuestionType.MCQ,
                            chapterName = chapter,
                            questionText = qText,
                            marks = 1,
                            options = indexed.map { it.second },
                            correctOptionIndex = newCorrect,
                            explanationBn = exp,
                            modelAnswerBn = "${opts[cIdx]} — $exp"
                        )
                    } else {
                        val modelAns = MathUnicodeFormatter.format(
                            item.optString("modelAnswerBn").trim().ifBlank { "পাঠ্যবইয়ের মূল পয়েন্ট ও যুক্তিসহ উত্তর লেখো।" }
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
                        out[norm] = OnlineExamQuestion(
                            id = "ai_${category.id}_${out.size + 1}",
                            number = out.size + 1,
                            type = questionType,
                            chapterName = chapter,
                            questionText = qText,
                            marks = enforcedMarks,
                            modelAnswerBn = modelAns,
                            keyTerms = terms
                        )
                    }
                }
            }
            remaining = safeCount - out.size
            batchIdx++
        }

        val generated = out.values.take(safeCount)
        if (generated.isNotEmpty()) {
            OnlineExamHistoryStore.recordGeneratedQuestions(appContext, category.linkedSubject, generated)
        }
        generated
    }

    fun gradeOnlineQuestionsOffline(
        sessionId: String,
        category: WbbseExamCategory,
        questionType: OnlineExamQuestionType,
        chaptersLabelBn: String,
        questions: List<OnlineExamQuestion>,
        mcqAnswers: Map<String, Int>,
        typedAnswers: Map<String, String>,
        attachedPhotoPaths: Map<String, String>
    ): OnlineExamResultReport {
        val evals = questions.map { q ->
            if (q.options.size >= 4) {
                val picked = mcqAnswers[q.id]
                val correct = picked != null && picked == q.correctOptionIndex
                val rightOpt = q.options.getOrElse(q.correctOptionIndex) { "" }
                val pickedOpt = picked?.let { q.options.getOrNull(it) }
                val mistake = when {
                    correct -> "সঠিক উত্তর নির্বাচন করেছ।"
                    pickedOpt == null -> "উত্তর দাওনি। সঠিক উত্তর: $rightOpt"
                    else -> "তোমার উত্তর '$pickedOpt', সঠিক উত্তর '$rightOpt'।"
                }
                OnlineExamQuestionEvaluation(
                    questionId = q.id,
                    questionNumber = q.number,
                    obtainedMarks = if (correct) 1f else 0f,
                    maxMarks = 1f,
                    isCorrect = correct,
                    mistakeSummaryBn = mistake,
                    modelAnswerBn = "$rightOpt — ${q.explanationBn}",
                    feedbackBn = q.explanationBn
                )
            } else {
                val ans = typedAnswers[q.id].orEmpty().trim()
                val photo = attachedPhotoPaths[q.id]
                val maxM = q.marks.toFloat().coerceAtLeast(1f)
                val keyTerms = q.keyTerms.ifEmpty {
                    q.modelAnswerBn.split(Regex("""[\s,।:;()\-]+""")).filter { it.length >= 3 }.distinct().take(6)
                }
                val matched = keyTerms.count { ans.contains(it, ignoreCase = true) }
                val ratio = when {
                    ans.isBlank() && !photo.isNullOrBlank() -> 0.70f
                    ans.isBlank() -> 0f
                    keyTerms.isEmpty() -> if (ans.length >= 20) 0.75f else 0.4f
                    else -> ((matched.toFloat() / keyTerms.size.coerceAtLeast(1)) * 1.25f).coerceIn(0.25f, 1f)
                }
                val obtained = ((maxM * ratio * 2f).roundToInt() / 2f).coerceIn(0f, maxM)
                val isStrong = obtained >= maxM * 0.6f
                val missing = keyTerms.filterNot { ans.contains(it, ignoreCase = true) }
                val mistake = when {
                    ans.isBlank() && !photo.isNullOrBlank() -> "📷 খাতার ছবি সংযুক্ত আছে (অফলাইন আনুমানিক নম্বর)। নিচের আদর্শ উত্তরের সাথে মিলিয়ে নাও।"
                    ans.isBlank() -> "উত্তর লেখা হয়নি।"
                    missing.isEmpty() -> "মূল পয়েন্টগুলো সঠিকভাবে এসেছে।"
                    else -> "বাদ পড়া মূল কীওয়ার্ড: ${missing.take(4).joinToString(", ")}"
                }
                OnlineExamQuestionEvaluation(
                    questionId = q.id,
                    questionNumber = q.number,
                    obtainedMarks = obtained,
                    maxMarks = maxM,
                    isCorrect = isStrong,
                    mistakeSummaryBn = mistake,
                    modelAnswerBn = q.modelAnswerBn,
                    feedbackBn = if (isStrong) "✅ চমৎকার প্রচেষ্টা!" else "💡 আদর্শ উত্তরের মূল পয়েন্ট ও কাঠামো অনুশীলন করো।"
                )
            }
        }
        val obtained = (evals.sumOf { it.obtainedMarks.toDouble() }.toFloat() * 2f).roundToInt() / 2f
        val maxM = evals.sumOf { it.maxMarks.toDouble() }.toFloat().coerceAtLeast(1f)
        val accuracy = ((obtained / maxM) * 100f).roundToInt().coerceIn(0, 100)
        val correctCnt = evals.count { it.isCorrect }
        val xp = (correctCnt * 10) + if (accuracy >= 80) 25 else if (accuracy >= 60) 10 else 5

        return OnlineExamResultReport(
            sessionId = sessionId,
            subject = category.linkedSubject,
            category = category,
            questionType = questionType,
            chaptersLabelBn = chaptersLabelBn,
            totalObtained = obtained,
            totalMaxMarks = maxM,
            accuracyPercent = accuracy,
            correctCount = correctCnt,
            wrongCount = evals.size - correctCnt,
            xpAwarded = xp,
            providerBadge = "⚡ অফলাইন WBBSE ভান্ডার ও মূল্যায়ন ইঞ্জিন",
            overallVerdictBn = when {
                accuracy >= 85 -> "🏆 অসাধারণ! ${category.shortPillBn}-এ মাধ্যমিক টপার মানের প্রস্তুতি!"
                accuracy >= 65 -> "🌟 ভালো চেষ্টা! ভুল প্রশ্নগুলো রিভিশন করলে ৯৫%+ নিশ্চিত।"
                else -> "📘 আদর্শ উত্তরগুলো দেখে আরও একটি সেট অনুশীলন করো।"
            },
            questionResults = evals,
            savedToResultsAndMistakeBook = true
        )
    }

    // ==================== Core Seed & Non-Repeating Expansion Engine ====================

    private fun getExpandedSeeds(
        category: WbbseExamCategory,
        requestedTypes: Set<OnlineExamQuestionType>,
        targetCount: Int,
        chaptersFilter: List<String> = emptyList(),
        excludeStems: Set<String> = emptySet(),
        masterNotes: List<MasterDataEntity> = emptyList()
    ): List<CategorySeed> {
        val result = LinkedHashMap<String, CategorySeed>()
        val excludedNorm = excludeStems.map { normalizeKey(it) }.toSet()

        fun addSeed(seed: CategorySeed) {
            if (seed.type !in requestedTypes) return
            if (chaptersFilter.isNotEmpty()) {
                val match = chaptersFilter.any { cf ->
                    seed.chapter.contains(cf.substringAfter(". ").trim(), ignoreCase = true) ||
                        cf.contains(seed.chapter, ignoreCase = true) ||
                        seed.questionText.contains(cf.substringAfter(". ").trim(), ignoreCase = true)
                }
                if (!match && result.size >= targetCount) return
            }
            val norm = normalizeKey(seed.questionText)
            if (norm.length >= 4 && norm !in excludedNorm && !result.containsKey(norm)) {
                val enforced = WbbseMarkDistribution.enforceMarks(seed.marks, category, seed.type, seed.questionText)
                result[norm] = seed.copy(marks = enforced)
            }
        }

        // 1. High-precision curated category seeds
        curatedSeedsForCategory(category).forEach(::addSeed)

        // 2. Supplement from WbbseExamBank & ShortMasterLocalBank matching subject/keywords
        if (result.size < targetCount) {
            val subjs = listOfNotNull(category.linkedSubject, category.secondarySubject)
            subjs.forEach { subj ->
                if (OnlineExamQuestionType.MCQ in requestedTypes) {
                    WbbseExamBank.getMcqs(subj).shuffled().forEachIndexed { idx, mcq ->
                        if (matchesCategoryKeyword(category, mcq.question, mcq.explanation)) {
                            addSeed(
                                CategorySeed(
                                    id = "eb_mcq_${category.id}_$idx",
                                    category = category,
                                    subject = subj,
                                    type = OnlineExamQuestionType.MCQ,
                                    chapter = category.shortPillBn,
                                    marks = 1,
                                    questionText = mcq.question,
                                    options = mcq.options.take(4),
                                    correctIndex = mcq.correctIndex.coerceIn(0, 3),
                                    modelAnswer = "${mcq.options.getOrElse(mcq.correctIndex) { "" }} — ${mcq.explanation}",
                                    keyTerms = listOf(mcq.options.getOrElse(mcq.correctIndex) { "" })
                                )
                            )
                        }
                    }
                    ShortMasterLocalBank.buildTestPaper(subj, com.example.model.ShortMasterTestMode.MCQ, 40, masterNotes)
                        .forEachIndexed { idx, sm ->
                            if (sm.options.size >= 4 && matchesCategoryKeyword(category, "${sm.chapter} ${sm.questionText}", sm.explanation)) {
                                addSeed(
                                    CategorySeed(
                                        id = "sm_mcq_${category.id}_$idx",
                                        category = category,
                                        subject = subj,
                                        type = OnlineExamQuestionType.MCQ,
                                        chapter = sm.chapter,
                                        marks = 1,
                                        questionText = sm.questionText,
                                        options = sm.options.take(4),
                                        correctIndex = sm.correctOptionIndex.coerceIn(0, 3),
                                        modelAnswer = sm.explanation.ifBlank { sm.idealAnswer },
                                        keyTerms = sm.matchKeywords
                                    )
                                )
                            }
                        }
                }
                if (OnlineExamQuestionType.SAQ in requestedTypes) {
                    WbbseExamBank.getSaqs(subj).shuffled().forEachIndexed { idx, saq ->
                        if (matchesCategoryKeyword(category, saq.question, saq.modelAnswer)) {
                            addSeed(
                                CategorySeed(
                                    id = "eb_saq_${category.id}_$idx",
                                    category = category,
                                    subject = subj,
                                    type = OnlineExamQuestionType.SAQ,
                                    chapter = category.shortPillBn,
                                    marks = saq.maxMarks.coerceIn(1, 3),
                                    questionText = saq.question,
                                    modelAnswer = saq.modelAnswer,
                                    keyTerms = saq.keyTerms
                                )
                            )
                        }
                    }
                    ShortMasterLocalBank.buildTestPaper(subj, com.example.model.ShortMasterTestMode.SAQ, 40, masterNotes)
                        .forEachIndexed { idx, sm ->
                            if (matchesCategoryKeyword(category, "${sm.chapter} ${sm.questionText}", sm.idealAnswer)) {
                                addSeed(
                                    CategorySeed(
                                        id = "sm_saq_${category.id}_$idx",
                                        category = category,
                                        subject = subj,
                                        type = OnlineExamQuestionType.SAQ,
                                        chapter = sm.chapter,
                                        marks = category.defaultSaqMarks,
                                        questionText = sm.questionText,
                                        modelAnswer = sm.idealAnswer,
                                        keyTerms = sm.matchKeywords
                                    )
                                )
                            }
                        }
                }
                if (OnlineExamQuestionType.LAQ in requestedTypes || OnlineExamQuestionType.ANALYTICAL in requestedTypes) {
                    val targetT = if (OnlineExamQuestionType.LAQ in requestedTypes) OnlineExamQuestionType.LAQ else OnlineExamQuestionType.ANALYTICAL
                    WbbseExamBank.getLongQuestions(subj).shuffled().forEachIndexed { idx, lq ->
                        if (matchesCategoryKeyword(category, lq.question, lq.modelOutline)) {
                            addSeed(
                                CategorySeed(
                                    id = "eb_laq_${category.id}_$idx",
                                    category = category,
                                    subject = subj,
                                    type = targetT,
                                    chapter = category.shortPillBn,
                                    marks = WbbseMarkDistribution.enforceMarks(lq.maxMarks, category, targetT, lq.question),
                                    questionText = lq.question,
                                    modelAnswer = lq.modelOutline,
                                    keyTerms = lq.keyTerms
                                )
                            )
                        }
                    }
                }
            }
        }

        // 3. Chapter-level fallback synthesis from syllabus chapters & Room notes so 10–60 count ALWAYS completes cleanly
        if (result.size < targetCount) {
            val syllabusChapters = getCategoryChapters(category)
            val fallbackNotes = masterNotes.filter { category.matchesSubject(WbbseSubject.fromId(it.subjectId) ?: WbbseSubject.BENGALI) }
            var round = 0
            while (result.size < targetCount && round < 4) {
                round++
                syllabusChapters.forEachIndexed { idx, ch ->
                    if (result.size >= targetCount) return@forEachIndexed
                    val cleanCh = ch.substringAfter(". ").trim()
                    val matchingNote = fallbackNotes.firstOrNull {
                        it.chapterName.contains(cleanCh.take(6), ignoreCase = true)
                    } ?: fallbackNotes.getOrNull(idx % fallbackNotes.size.coerceAtLeast(1))

                    if (OnlineExamQuestionType.MCQ in requestedTypes && result.size < targetCount) {
                        val qPrompt = buildChapterMcqPrompt(category, cleanCh, round)
                        val fact = matchingNote?.keyFormulaOrFact?.takeIf { it.isNotBlank() } ?: "$cleanCh-এর মূল WBBSE বোর্ড ধারণা"
                        val opts = listOf(
                            fact.take(75),
                            "$cleanCh বহির্ভূত অসম্পর্কিত তথ্য",
                            "শুধুমাত্র কাল্পনিক ধারণা",
                            "উপরের কোনোটিই প্রযোজ্য নয়"
                        )
                        addSeed(
                            CategorySeed(
                                id = "syn_mcq_${category.id}_${round}_$idx",
                                category = category,
                                subject = category.linkedSubject,
                                type = OnlineExamQuestionType.MCQ,
                                chapter = cleanCh,
                                marks = 1,
                                questionText = qPrompt,
                                options = opts,
                                correctIndex = 0,
                                modelAnswer = matchingNote?.content?.take(220) ?: "$cleanCh: $fact",
                                keyTerms = listOf(cleanCh)
                            )
                        )
                    }
                    if (OnlineExamQuestionType.SAQ in requestedTypes && result.size < targetCount) {
                        val saqPrompt = buildChapterSaqPrompt(category, cleanCh, round)
                        val ans = matchingNote?.let { "${it.topicTitle}: ${it.content.take(180)}" }
                            ?: "$cleanCh অধ্যায়ের মূল সূত্র/ঘটনা ও পাঠ্যভিত্তিক উদাহরণ ১–২ বাক্যে স্পষ্ট করে লেখো।"
                        addSeed(
                            CategorySeed(
                                id = "syn_saq_${category.id}_${round}_$idx",
                                category = category,
                                subject = category.linkedSubject,
                                type = OnlineExamQuestionType.SAQ,
                                chapter = cleanCh,
                                marks = category.defaultSaqMarks,
                                questionText = saqPrompt,
                                modelAnswer = ans,
                                keyTerms = listOf(cleanCh)
                            )
                        )
                    }
                    val broadType = if (OnlineExamQuestionType.LAQ in requestedTypes) {
                        OnlineExamQuestionType.LAQ
                    } else if (OnlineExamQuestionType.ANALYTICAL in requestedTypes) {
                        OnlineExamQuestionType.ANALYTICAL
                    } else null
                    if (broadType != null && result.size < targetCount) {
                        val targetMarks = WbbseMarkDistribution.enforceMarks(
                            category.defaultLaqMarks,
                            category,
                            broadType,
                            cleanCh
                        )
                        val laqPrompt = buildChapterLaqPrompt(category, cleanCh, targetMarks, round)
                        val ans = matchingNote?.let {
                            "• ভূমিকা (${cleanCh}): ${it.topicTitle}\n• মূল বিশ্লেষণ: ${it.content}\n• সূত্র/তথ্য: ${it.keyFormulaOrFact}\n• বোর্ড টিপ: ${it.examTip}"
                        } ?: "$cleanCh প্রসঙ্গে বোর্ড স্ট্যান্ডার্ড $targetMarks নম্বরের পূর্ণাঙ্গ উত্তর ভূমিকা, ৩–৫টি মূল পয়েন্ট ও উপসংহারসহ উপস্থাপন করো।"
                        addSeed(
                            CategorySeed(
                                id = "syn_laq_${category.id}_${round}_$idx",
                                category = category,
                                subject = category.linkedSubject,
                                type = broadType,
                                chapter = cleanCh,
                                marks = targetMarks,
                                questionText = laqPrompt,
                                modelAnswer = ans,
                                keyTerms = listOf(cleanCh)
                            )
                        )
                    }
                }
            }
        }

        // 4. Final relaxed fallback across same category curated seeds if user filtered aggressively
        if (result.size < targetCount) {
            curatedSeedsForCategory(category).forEach { seed ->
                val norm = normalizeKey(seed.questionText)
                if (result.size < targetCount && !result.containsKey(norm)) {
                    result[norm] = seed
                }
            }
        }

        return result.values.toList()
    }

    private fun getCategoryChapters(category: WbbseExamCategory): List<String> = when (category) {
        WbbseExamCategory.BENGALI_LITERATURE -> listOf(
            "জ্ঞানচক্ষু", "বহুরূপী", "পথের দাবী", "অদল-বদল", "নদীর বিদ্রোহ",
            "অসুখী একজন", "আয় আরো বেঁধে বেঁধে থাকি", "আফ্রিকা", "কবিতা: শিবাজী উৎসব [2028 সিলেবাস]", "অভিষেক", "প্রলয়োল্লাস", "সিন্ধুতীরে", "অস্ত্রের বিরুদ্ধে গান"
        )
        WbbseExamCategory.BENGALI_PRABANDHA -> listOf("হারিয়ে যাওয়া কালি কলম", "বাংলা ভাষায় বিজ্ঞান")
        WbbseExamCategory.BENGALI_SIRAJ -> listOf(
            "নাটক: মেবার পতন [2028 সিলেবাস] — অমরসিংহ ও সত্যবতী",
            "নাটক: মেবার পতন [2028 সিলেবাস] — কল্যাণী ও গোবিন্দসিংহ",
            "সিরাজদ্দৌলা নাটক — চরিত্র ও সংলাপ",
            "সিরাজ ও ঘসেটি বেগম",
            "মীরজাফর ও ওয়াটস"
        )
        WbbseExamCategory.BENGALI_KONI -> listOf("কোনি ও বারুণীর মেলা", "ক্ষিতীশ সিংহ ও জুপিটার ক্লাব", "প্রজাপতি ও কোনির সংগ্রাম", "মাদ্রাজ ন্যাশনাল চ্যাম্পিয়নশিপ")
        WbbseExamCategory.BENGALI_GRAMMAR -> listOf("কারক ও অকারক সম্পর্ক", "সমাস ও ব্যাসবাক্য", "বাক্য পরিবর্তন", "বাচ্য পরিবর্তন")
        WbbseExamCategory.BENGALI_BONGANUBAD -> listOf("দেশপ্রেম ও শিক্ষা বিষয়ক বঙ্গানুবাদ", "বিজ্ঞান ও চরিত্র গঠন বিষয়ক বঙ্গানুবাদ", "সমাজ ও মানবিকতা বিষয়ক বঙ্গানুবাদ")
        WbbseExamCategory.BENGALI_WRITING -> listOf("কাল্পনিক সংলাপ", "সংবাদ প্রতিবেদন", "প্রবন্ধ রচনা — বিজ্ঞান ও পরিবেশ", "প্রবন্ধ রচনা — ছাত্রজীবন ও সাহিত্য")
        WbbseExamCategory.ENGLISH_SEEN -> listOf(
            "Father's Help", "Fable", "The Passing Away of Bapu", "My Own True Family",
            "Our Runaway Kite", "Sea Fever", "How I Taught My Grandmother to Read", "Where the Mind is Without Fear"
        )
        WbbseExamCategory.ENGLISH_UNSEEN -> listOf("Unseen Environment Report", "Unseen Science & Youth News", "Unseen Heritage & Biography Passage")
        WbbseExamCategory.ENGLISH_GRAMMAR -> listOf("Tense & Proper Verbs", "Voice Change", "Narration Change", "Phrasal Verbs", "Joining & Transformation")
        WbbseExamCategory.ENGLISH_VOCABULARY -> listOf("Unseen Synonym Drill — Set A", "Unseen Synonym Drill — Set B", "Unseen Synonym Drill — Set C")
        WbbseExamCategory.ENGLISH_WRITING -> listOf("Paragraph Writing", "School Notice Writing", "Editorial & Formal Letter", "Newspaper Report", "Story Writing", "Biography", "Process Writing")
        WbbseExamCategory.MATHEMATICS -> HundredSetRepository.getChaptersForSubject(WbbseSubject.MATHEMATICS).map { it.chapterTitle }
        WbbseExamCategory.PHYSICAL_SCIENCE -> HundredSetRepository.getChaptersForSubject(WbbseSubject.PHYSICAL_SCIENCE).map { it.chapterTitle }
        WbbseExamCategory.LIFE_SCIENCE -> HundredSetRepository.getChaptersForSubject(WbbseSubject.LIFE_SCIENCE).map { it.chapterTitle }
        WbbseExamCategory.HISTORY_AND_GEOGRAPHY ->
            HundredSetRepository.getChaptersForSubject(WbbseSubject.HISTORY).map { "ইতিহাস: ${it.chapterTitle}" } +
                HundredSetRepository.getChaptersForSubject(WbbseSubject.GEOGRAPHY).map { "ভূগোল: ${it.chapterTitle}" }
    }

    private fun matchesCategoryKeyword(category: WbbseExamCategory, titleOrQ: String, body: String): Boolean {
        val text = "$titleOrQ $body".lowercase()
        return when (category) {
            WbbseExamCategory.BENGALI_LITERATURE ->
                !text.contains("সিরাজ") && !text.contains("মেবার পতন") && !text.contains("কোনি") && !text.contains("কারক") &&
                    !text.contains("সমাস") && !text.contains("বঙ্গানুবাদ") && !text.contains("প্রবন্ধ রচনা")
            WbbseExamCategory.BENGALI_PRABANDHA ->
                text.contains("কালি কলম") || text.contains("শ্রীপান্থ") || text.contains("বিজ্ঞান") || text.contains("রাজশেখর")
            WbbseExamCategory.BENGALI_SIRAJ -> text.contains("সিরাজ") || text.contains("ঘসেটি") || text.contains("মীরজাফর") || text.contains("মেবার পতন") || text.contains("অমরসিংহ") || text.contains("সত্যবতী")
            WbbseExamCategory.BENGALI_KONI -> text.contains("কোনি") || text.contains("ক্ষিতীশ") || text.contains("জুপিটার")
            WbbseExamCategory.BENGALI_GRAMMAR -> text.contains("কারক") || text.contains("সমাস") || text.contains("বাক্য") || text.contains("বাচ্য")
            WbbseExamCategory.BENGALI_BONGANUBAD -> text.contains("বঙ্গানুবাদ") || text.contains("বাংলায় অনুবাদ")
            WbbseExamCategory.BENGALI_WRITING -> text.contains("সংলাপ") || text.contains("প্রতিবেদন") || text.contains("প্রবন্ধ") || text.contains("রচনা")
            WbbseExamCategory.ENGLISH_SEEN -> listOf("father", "fable", "bapu", "family", "kite", "sea fever", "grandmother", "krishtakka", "kashi yatre", "without fear", "heaven of freedom").any { text.contains(it) }
            WbbseExamCategory.ENGLISH_UNSEEN -> text.contains("unseen") || text.contains("supporting statement")
            WbbseExamCategory.ENGLISH_GRAMMAR -> listOf("voice", "narration", "phrasal", "tense", "joining", "preposition").any { text.contains(it) }
            WbbseExamCategory.ENGLISH_VOCABULARY -> text.contains("synonym") || text.contains("vocabulary") || text.contains("nearest in meaning")
            WbbseExamCategory.ENGLISH_WRITING -> listOf("notice", "letter", "report", "paragraph", "biography", "story", "process").any { text.contains(it) }
            WbbseExamCategory.MATHEMATICS,
            WbbseExamCategory.PHYSICAL_SCIENCE,
            WbbseExamCategory.LIFE_SCIENCE,
            WbbseExamCategory.HISTORY_AND_GEOGRAPHY -> true
        }
    }

    private fun buildChapterMcqPrompt(cat: WbbseExamCategory, ch: String, round: Int): String =
        if (cat.linkedSubject == WbbseSubject.ENGLISH) {
            "[$ch • Drill #$round] Identify the accurate WBBSE Madhyamik Class 10 concept/fact for '$ch':"
        } else {
            "[$ch • অনুশীলন #$round] ‘$ch’ অধ্যায় সম্পর্কিত সঠিক মাধ্যমিক বোর্ড তথ্য কোনটি?"
        }

    private fun buildChapterSaqPrompt(cat: WbbseExamCategory, ch: String, round: Int): String =
        if (cat.linkedSubject == WbbseSubject.ENGLISH) {
            "[$ch • Set #$round] Write a precise WBBSE ${cat.defaultSaqMarks}-mark short answer highlighting the core rule or fact of '$ch'."
        } else {
            "[$ch • সেট #$round] ‘$ch’ বিষয়ের মূল সূত্র/উদাহরণ বা তাৎপর্য ${cat.defaultSaqMarks} নম্বরের উপযোগী সংক্ষিপ্ত আকারে লেখো।"
        }

    private fun buildChapterLaqPrompt(cat: WbbseExamCategory, ch: String, marks: Int, round: Int): String =
        if (cat.linkedSubject == WbbseSubject.ENGLISH) {
            "[$ch • Board $marks Marks #$round] Write a complete WBBSE Class 10 $marks-mark response on '$ch' following strict board format."
        } else {
            "[$ch • বোর্ড $marks নম্বর #$round] ‘$ch’ বিষয়ের ওপর মাধ্যমিক পূর্ণমান $marks অনুযায়ী ভূমিকা, মূল পয়েন্ট ও উদাহরণসহ পূর্ণাঙ্গ উত্তর লেখো।"
        }

    private fun normalizeKey(raw: String): String =
        raw.lowercase().replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()

    // ==================== Curated Authentic WBBSE Pools (All 16 Categories) ====================

    private fun curatedSeedsForCategory(category: WbbseExamCategory): List<CategorySeed> = when (category) {
        WbbseExamCategory.BENGALI_LITERATURE -> listOf(
            CategorySeed("bl_1", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "জ্ঞানচক্ষু", 1,
                "‘তপন প্রথমটা ভেবেছিল…’—লেখকদের সম্পর্কে তপনের কোন ধারণা ছোটোমেসোকে দেখে ভেঙে যায়?",
                listOf("লেখকরা অন্য গ্রহের প্রাণী", "লেখকরাও সাধারণ মানুষের মতোই আচরণ করেন", "লেখকরা স্কুলে পড়ান না", "লেখকরা গল্প ছাপান না"), 1, true,
                "ছোটোমেসোকে দেখে তপন বুঝেছিল লেখকরা সাধারণ মানুষের মতোই হন।",
                "লেখকরা সাধারণ মানুষের মতোই হন।"),
            CategorySeed("bl_2", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "বহুরূপী", 1,
                "বিরাগীবেশী হরিদা জগদীশবাবুর কাছ থেকে কত টাকার প্রণামী নিতে অস্বীকার করেছিলেন?",
                listOf("৫১ টাকা", "১০১ টাকা", "৫০১ টাকা", "১০০১ টাকা"), 1, false, "", "১০১ টাকা প্রণামী তিনি ‘ঢং নষ্ট’ হবে বলে ফিরিয়ে দিয়েছিলেন।"),
            CategorySeed("bl_3", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "পথের দাবী", 1,
                "গিরীশ মহাপাত্রের পকেট থেকে কী কী পাওয়া গিয়েছিল?",
                listOf("রিভলবার ও মানচিত্র", "একটা লোহার কম্পাস, কাঠের ফুটরুল, বিড়ি, দেশলাই ও গাঁজার কলকে", "জাল পাসপোর্ট", "শুধু টাকা"), 1, false, "",
                "লোহার কম্পাস, কাঠের ফুটরুল, কয়েকটি বিড়ি, দেশলাই ও একটি গাঁজার কলকে।"),
            CategorySeed("bl_4", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "আফ্রিকা", 1,
                "‘হায় ছায়াবৃতা’—কবি রবীন্দ্রনাথ কাকে ‘ছায়াবৃতা’ বলে সম্বোধন করেছেন?",
                listOf("ভারতবর্ষকে", "আফ্রিকাকে", "ইউরোপকে", "নদীকে"), 1, false, "", "ঘন অরণ্যাবৃত আফ্রিকা মহাদেশকে কবি ‘ছায়াবৃতা’ বলেছেন।"),
            CategorySeed("bl_5", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "অভিষেক", 3,
                "‘হায় বিধি, বাম মম প্রতি’—রাবণের এই আক্ষেপের কারণ ৩ নম্বরের উপযোগী ব্যাখ্যা করো।",
                modelAnswer = "মেঘনাদের মতো মহাবীর পুত্রের মৃত্যুর আশঙ্কা এবং প্রিয় ভ্রাতা কুম্ভকর্ণের অকাল মৃত্যুতে লঙ্কার বিপন্ন অবস্থায় শোকার্ত রাবণ বিধি অর্থাৎ ভাগ্যকে নিজের প্রতি বিরূপ মনে করে এই আক্ষেপ করেছেন।",
                keyTerms = listOf("মেঘনাদ", "কুম্ভকর্ণ", "রাবণ", "লঙ্কা")),
            CategorySeed("bl_6", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "অসুখী একজন", 3,
                "‘শিশু আর বাড়িরা খুন হলো’—যুদ্ধের ভয়াবহতা কীভাবে কবিতায় ফুটে উঠেছে?",
                modelAnswer = "পাবলো নেরুদার ‘অসুখী একজন’ কবিতায় রক্তের এক আগ্নেয়পাহাড়ের মতো যুদ্ধ নেমে আসে; নিরপরাধ শিশু, প্রিয় গৃহ, প্রাচীন সমতল ও দেবমূর্তি চূর্ণ হয়ে শান্ত জীবন ধ্বংস হয়ে যায়।",
                keyTerms = listOf("যুদ্ধ", "আগ্নেয়পাহাড়", "শিশু", "ধ্বংস")),
            CategorySeed("bl_7", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "পথের দাবী", 5,
                "‘পথের দাবী’ পাঠ্যাংশে গিরীশ মহাপাত্র ও সব্যসাচী মল্লিকের ছদ্মবেশ এবং পুলিশি জেরার দৃশ্যটি ৫ নম্বরে বিশ্লেষণ করো।",
                modelAnswer = "• ভূমিকা: শরৎচন্দ্র চট্টোপাধ্যায়ের ‘পথের দাবী’ উপন্যাসের অংশে অসাধারণ বুদ্ধিমত্তার পরিচয় মেলে।\n• বিচিত্র বেশভূষা: ফুটিফাটা বাহারি পাঞ্জাবি ও রুগ্ন কাশির ছদ্মবেশে সব্যসাচী নিমাইবাবুকে বিভ্রান্ত করেন।\n• জেরা ও প্রত্যুৎপন্নমতিত্ব: গাঁজার কলকে নিয়ে অদ্ভুত রসিকতা ও তীক্ষ্ণ যুক্তিতে পুলিশকে নাকাল করে তিনি ছাড়া পান।\n• উপসংহার: বিপ্লবীর অসমসাহসিকতা ও উপস্থিত বুদ্ধির এটি শ্রেষ্ঠ নিদর্শন।",
                keyTerms = listOf("শরৎচন্দ্র", "সব্যসাচী", "গিরীশ মহাপাত্র", "নিমাইবাবু")),
            CategorySeed("bl_8", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "আয় আরো বেঁধে বেঁধে থাকি", 5,
                "‘আমাদের ইতিহাস নেই’—শঙ্খ ঘোষের ‘আয় আরো বেঁধে বেঁধে থাকি’ কবিতায় বিপন্ন মানুষের ঐক্যবদ্ধ হওয়ার আহ্বান বিশ্লেষণ করো। (৫ নম্বর)",
                modelAnswer = "• ভূমিকা: যুদ্ধ ও সাম্রাজ্যবাদের মাঝে সাধারণ মানুষের অসহায়তা তুলে ধরা হয়েছে।\n• অস্তিত্বের সংকট: ‘ডান পাশে ধস, বাঁয়ে গিরিখাদ’ ও ‘মাথায় বোমারু’ অবস্থায় মানুষ গৃহহীন।\n• ঐক্যের ডাক: সব হারিয়েও হাতে হাত রেখে একসঙ্গে বাঁচার ‘বেঁধে বেঁধে থাকা’-ই একমাত্র ভরসা।",
                keyTerms = listOf("শঙ্খ ঘোষ", "বেঁধে বেঁধে", "ইতিহাস", "ঐক্য")),
            CategorySeed("bl_9", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "কবিতা: শিবাজী উৎসব [2028 সিলেবাস]", 1,
                "‘শিবাজী উৎসব’ [2028 সিলেবাস] কবিতায় ছত্রপতি শিবাজীকে কোন গুরুর আদর্শে দীক্ষিত বলা হয়েছে?",
                listOf("চাণক্য", "গুরু রামদাস", "গুরু নানক", "শঙ্করাচার্য"), 1, false, "",
                "গৈরিক-বসন-পরা গুরু রামদাসের আদর্শে শিবাজী ধর্মরাজ্য প্রতিষ্ঠার দীক্ষা নিয়েছিলেন।"),
            CategorySeed("bl_10", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "কবিতা: শিবাজী উৎসব [2028 সিলেবাস]", 5,
                "‘শিবাজী উৎসব’ [2028 সিলেবাস] কবিতায় রবীন্দ্রনাথ ঠাকুর কীভাবে বঙ্গ ও মারাঠার ঐতিহাসিক ও সাংস্কৃতিক ঐক্যের আহ্বান জানিয়েছেন? (৫ নম্বর)",
                modelAnswer = "• ভূমিকা: রবীন্দ্রনাথ ঠাকুরের ‘শিবাজী উৎসব’ কবিতায় মারাঠা বীর শিবাজীর আদর্শে অখণ্ড ভারতের মিলনমন্ত্র উচ্চারিত হয়েছে।\n• অতীতের স্মৃতি অতিক্রম: বর্গি আক্রমণের ভয় ভুলে বঙ্গ ও মারাঠার ভ্রাতৃত্ববোধ জাগ্রত করা হয়েছে।\n• গুরু রামদাসের দীক্ষা: ত্যাগ ও ধর্মরাজ্যের আদর্শে ‘জয়তু শিবাজী’ ধ্বনিতে দেশপ্রেমকে প্রাদেশিকতার ঊর্ধ্বে তুলে ধরা হয়েছে।",
                keyTerms = listOf("রবীন্দ্রনাথ", "গুরু রামদাস", "বঙ্গ", "মারাঠা", "ঐক্য"))
        )

        WbbseExamCategory.BENGALI_PRABANDHA -> listOf(
            CategorySeed("bp_1", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "হারিয়ে যাওয়া কালি কলম", 1,
                "‘ক্যালিগ্রাফিস্ট’ বলতে কাদের বোঝানো হয়েছে?",
                listOf("ছাপাখানার কর্মীদের", "যাঁরা ওস্তাদ কলমবাজ বা সুন্দর হস্তাক্ষরের শিল্পী", "বই বাঁধাইকারীদের", "কাগজ ব্যবসায়ীদের"), 1, false, "",
                "সুন্দর হাতের লেখা বা লিপিকলার ওস্তাদদের ‘ক্যালিগ্রাফিস্ট’ বলা হয়।"),
            CategorySeed("bp_2", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "হারিয়ে যাওয়া কালি কলম", 1,
                "লেখক শ্রীপান্থ ছেলেবেলায় কিসের তৈরি কালি দিয়ে হোম-টাস্ক লিখতেন?",
                listOf("লাউপাতা ও চুন দিয়ে", "কাঠের উনুনের কড়াইয়ের তলা থেকে সংগ্রহ করা কালি দিয়ে", "রসায়ন ল্যাবের কেমিক্যাল দিয়ে", "বিদেশি ইমপোর্টেড কালি দিয়ে"), 1, false, "",
                "মাটির দোয়াতে রাখা কড়াইয়ের তলার কালি ঘষে তৈরি দেশি কালি।"),
            CategorySeed("bp_3", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "হারিয়ে যাওয়া কালি কলম", 1,
                "‘পালকের কলম’ বা কুইল ইংরেজিতে প্রচলিত ছিল, আর প্রাচীন মিশর ও চিনে কীসের কলম হতো?",
                listOf("স্টিলের নিব", "নলখাগড়া ও বাঁশের কঞ্চির কলম", "বলপয়েন্ট", "প্লাস্টিক স্টাইলাস"), 1, false, "",
                "নলখাগড়া, শর বা বাঁশের কঞ্চি কেটে কলম তৈরি হতো।"),
            CategorySeed("bp_4", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "বাংলা ভাষায় বিজ্ঞান", 1,
                "রাজশেখর বসু ‘বাংলা ভাষায় বিজ্ঞান’ প্রবন্ধে বাংলায় বিজ্ঞান লেখার ক্ষেত্রে কাদের দুরবস্থার কথা বলেছেন?",
                listOf("বিদেশি বিজ্ঞানীদের", "যাঁরা ইংরেজি জানেন না এমন সাধারণ বাংলা পাঠকদের", "শুধু গবেষকদের", "প্রকাশকদের"), 1, false, "",
                "ইংরেজি-অভিজ্ঞতা কম এমন বাংলা পাঠকদের জন্য সরল পরিভাষা জরুরি।"),
            CategorySeed("bp_5", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "বাংলা ভাষায় বিজ্ঞান", 1,
                "‘ত্রিদোষের’ উল্লেখ করে প্রাবন্ধিক কোন ধরনের ভাষার বিরুদ্ধে সতর্ক করেছেন?",
                listOf("সংস্কৃত শব্দ", "বাংলা রচনার আড়ষ্টতা ও ইংরেজি-আশ্রিত অনুবাদ দোষ", "সহজ সরল বাংলা", "গাণিতিক চিহ্ন"), 1, true, "বাংলায় বিজ্ঞান লিখতে গিয়ে ইংরেজি বাক্যগঠন হুবহু অনুবাদ করলে যে আড়ষ্টতা আসে।",
                "ইংরেজি বাক্যের আক্ষরিক অনুবাদ-সৃষ্ট আড়ষ্টতা।"),
            CategorySeed("bp_6", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "হারিয়ে যাওয়া কালি কলম", 1,
                "ফাউন্টেন পেনের বাংলা নাম ‘ঝরনা কলম’ কে দিয়েছিলেন?",
                modelAnswer = "রবীন্দ্রনাথ ঠাকুর (মনে করা হয় ‘ফাউন্টেন পেন’ থেকে ঝরনা কলম নামকরণ হয়েছিল)।",
                keyTerms = listOf("রবীন্দ্রনাথ")),
            CategorySeed("bp_7", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "বাংলা ভাষায় বিজ্ঞান", 3,
                "‘অলংকারিক প্রয়োগের’ ক্ষেত্রে রাজশেখর বসু কী সতর্কতা দিয়েছেন? (৩ নম্বর)",
                modelAnswer = "বিজ্ঞানের ভাষায় উপমা, রূপক ও ব্যঞ্জনা যতটা সম্ভব বর্জন করা উচিত; বৈজ্ঞানিক রচনার ভাষা হবে স্পষ্ট, যুক্তিনিষ্ঠ ও আবেগবর্জিত যাতে পাঠক ঠিক অর্থই বোঝেন।",
                keyTerms = listOf("উপমা", "রূপক", "স্পষ্ট", "আবেগবর্জিত")),
            CategorySeed("bp_8", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "হারিয়ে যাওয়া কালি কলম", 5,
                "‘আমার মনে পড়ে প্রথম ফাউন্টেন কেনার কথা’—শ্রীপান্থের ‘হারিয়ে যাওয়া কালি কলম’ প্রবন্ধে কলম ও কালির বিবর্তনের ইতিহাস ৫ নম্বরে আলোচনা করো।",
                modelAnswer = "• ভূমিকা: নিখিল সরকার (শ্রীপান্থ) প্রবন্ধে কলমের প্রতি গভীর মমত্ববোধ প্রকাশ করেছেন।\n• কালি ও কঞ্চির কলম: ত্রিফলা, শিমূল পাতা, কড়াইয়ের কালি আর বাঁশের কলমে ছেলেবেলার লেখা।\n• ফাউন্টেন ও বলপেন: ‘ওয়াটারম্যান’, ‘শেফার্ড’, ‘পার্কার’-এর পর সস্তা ডটপেন কলমের আভিজাত্য কেড়ে নিয়েছে।\n• উপসংহার: কম্পিউটার ও বলপেনের যুগেও কলম শুধু লেখার যন্ত্র নয়, সংস্কৃতির স্মারক।",
                keyTerms = listOf("শ্রীপান্থ", "কঞ্চি", "ফাউন্টেন", "ওয়াটারম্যান", "বলপেন")),
            CategorySeed("bp_9", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "বাংলা ভাষায় বিজ্ঞান", 5,
                "বাংলা ভাষায় বিজ্ঞানচর্চার প্রধান বাধা ও সেগুলি দূর করার উপায় রাজশেখর বসুর ‘বাংলা ভাষায় বিজ্ঞান’ প্রবন্ধ অবলম্বনে লেখো। (৫ নম্বর)",
                modelAnswer = "• ভূমিকা: রাজশেখর বসু বাংলায় বিজ্ঞান রচনার প্রধান দুটি শ্রেণির পাঠকের কথা বলেছেন।\n• সমস্যা: পারিভাষিক শব্দের অভাব, ইংরেজি বাক্যের আক্ষরিক আড়ষ্ট অনুবাদ ও পাঠকের বৈজ্ঞানিক জ্ঞানের স্বল্পতা।\n• সমাধান: বঙ্গীয় সাহিত্য পরিষদ ও কলিকাতা বিশ্ববিদ্যালয়ের মতো সংস্থার যৌথ পরিভাষা গঠন, সহজ বাংলা বাক্যরীতি ও উপমা-বাহুল্য বর্জন।",
                keyTerms = listOf("রাজশেখর বসু", "পরিভাষা", "অনুবাদ", "বঙ্গীয় সাহিত্য পরিষদ"))
        )

        WbbseExamCategory.BENGALI_SIRAJ -> listOf(
            CategorySeed("bs_1", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "সিরাজদ্দৌলা", 1,
                "‘বাংলার ভাগ্যাকাশে আজ দুর্যোগের ঘনঘটা’—‘সিরাজদ্দৌলা’ নাট্যাংশে এই উক্তিটি কার?",
                listOf("মীরজাফরের", "নবাব সিরাজদ্দৌলার", "ওয়াটসের", "ঘসেটি বেগমের"), 1, false, "",
                "নবাব সিরাজদ্দৌলা দরবার কক্ষে এই উক্তিটি করেছিলেন।"),
            CategorySeed("bs_2", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "সিরাজদ্দৌলা", 1,
                "নাট্যাংশে ইংরেজ প্রতিনিধি ওয়াটসকে নবাব কীসের সঙ্গে তুলনা করে দরবার থেকে বিতাড়িত করেছিলেন?",
                listOf("সাপ", "শৃগাল ও গুপ্তচর", "সিংহ", "বণিক"), 1, false, "",
                "চক্রান্তের প্রমাণ হাতে পাওয়ায় সিরাজ ওয়াটসকে গুপ্তচর ও বিশ্বাসঘাতক বলে তিরস্কার করেন।"),
            CategorySeed("bs_3", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "সিরাজদ্দৌলা", 1,
                "সিরাজদ্দৌলার স্ত্রী লুৎফুন্নেসা নবাবকে কার প্রাসাদ-ষড়যন্ত্র সম্পর্কে বারবার সতর্ক করেছিলেন?",
                listOf("রানি ভবানীর", "ঘসেটি বেগম ও রাজবল্লভদের চক্রান্ত", "আহমদ শাহের", "হয়দর আলীর"), 1, false, "",
                "লুৎফা ঘসেটি বেগম ও অভ্যন্তরীণ অমাত্যদের ষড়যন্ত্র সম্পর্কে সিরাজকে সতর্ক করেন।"),
            CategorySeed("bs_4", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "সিরাজদ্দৌলা", 1,
                "‘আমার এ অক্ষমতা আমাকে ক্ষমা করো’—সিরাজদ্দৌলা কাদের কাছে অক্ষমতা স্বীকার করেছিলেন?",
                listOf("ইংরেজদের কাছে", "ফরাসি বণিক মঁসিয়ে লা-র কাছে", "মীরজাফরের কাছে", "জগৎ শেঠের কাছে"), 1, true, "নিজের দুর্বল অবস্থানের কারণে কাকে সাহায্য করতে না পারায় সিরাজ ক্ষমা চেয়েছিলেন?",
                "ফরাসি প্রতিনিধি মঁসিয়ে লা-কে ইংরেজদের বিরুদ্ধে সাহায্য করতে না পারায় সিরাজ ক্ষমা চান।"),
            CategorySeed("bs_5", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "সিরাজদ্দৌলা", 2,
                "‘কলিকাতা জয়ের পর থেকেই আমি দেখছি...’—কলিকাতা জয়ের পর সিরাজকে কী কী মানসিক যন্ত্রণা সহ্য করতে হয়েছিল?",
                modelAnswer = "কলিকাতা জয়ের পর ইংরেজদের বিশ্বাসঘাতকতা, ঘসেটি বেগমের অভিশাপ এবং দরবারের প্রধান সেনাপতি মীরজাফর ও রাজবল্লভদের গোপন চক্রান্ত সিরাজকে মানসিকভাবে বিপর্যস্ত করেছিল।",
                keyTerms = listOf("মীরজাফর", "ঘসেটি", "চক্রান্ত")),
            CategorySeed("bs_6", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "সিরাজদ্দৌলা", 2,
                "‘মনে হচ্ছে আজ আমার শেষ দিন আসন্ন’—লুৎফা কেন সিরাজের এই আশঙ্কা দূর করতে চেয়েছিলেন?",
                modelAnswer = "লুৎফা নবাবকে সাহস জুগিয়ে বলেছিলেন যে অন্তত তিনি ও অল্পসংখ্যক বিশ্বস্ত সৈনিক নবাবের পাশে আছেন এবং মানুষের ভালোবাসা নবাবের শক্তি।",
                keyTerms = listOf("লুৎফা", "সাহস", "ভালোবাসা")),
            CategorySeed("bs_7", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "সিরাজদ্দৌলা", 4,
                "‘বাংলার মানুষ আজ যদি এক হয়...’—শচীন্দ্রনাথ সেনগুপ্তের ‘সিরাজদ্দৌলা’ নাট্যাংশ অবলম্বনে সিরাজদ্দৌলার চরিত্রের দেশপ্রেম ও ট্র্যাজেডি বিশ্লেষণ করো। (৪ নম্বর)",
                modelAnswer = "• ভূমিকা: শচীন্দ্রনাথ সেনগুপ্তের ‘সিরাজদ্দৌলা’ নাটকে সিরাজ কেবল নবাব নন, একজন অসহায় দেশপ্রেমিক।\n• সাম্প্রদায়িক সম্প্রীতি ও দেশপ্রেম: জাতি-ধর্ম নির্বিশেষে ‘বাংলার স্বার্থ’-কে তিনি নিজের সিংহাসনের চেয়ে বড় মনে করেছেন।\n• বিশ্বাসঘাতকতার শিকার: মীরজাফর, জগৎ শেঠ, রায়দুর্লভ ও ঘসেটি বেগমের ষড়যন্ত্রের সামনে তিনি অসহায় ছিলেন।\n• উপসংহার: আত্মসমর্পণের বদলে দেশমাতৃকার মর্যাদা রক্ষার আকুতি সিরাজকে ট্র্যাজিক নায়কে পরিণত করেছে।",
                keyTerms = listOf("শচীন্দ্রনাথ", "দেশপ্রেম", "মীরজাফর", "ঘসেটি", "ট্র্যাজিক")),
            CategorySeed("bs_8", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "সিরাজদ্দৌলা", 4,
                "‘তোমাদের কাছে আমি লজ্জিত’—ঘসেটি বেগম ও মীরজাফরের প্রতি সিরাজের মনোভাব এবং ঘসেটি বেগমের চরিত্রের স্বরূপ আলোচনা করো। (৪ নম্বর)",
                modelAnswer = "• ভূমিকা: পলাশী যুদ্ধের প্রাক্কালে নবাবের অন্তরঙ্গ ও প্রকাশ্য দ্বন্দ্ব ঘসেটি বেগমের সংলাপে তীব্র হয়ে উঠেছে।\n• ঘসেটির প্রতিহিংসা: ক্ষমতা হারানোর ক্ষোভে অন্ধ হয়ে তিনি সিরাজের ধ্বংস কামনা করেছেন।\n• সিরাজের সহিষ্ণুতা: আঘাত ও অভিশাপের মুখেও সিরাজ প্রজাদের মঙ্গলের জন্য অমাত্যদের ক্ষমা ও ঐক্যের আবেদন জানিয়েছেন।",
                keyTerms = listOf("ঘসেটি বেগম", "প্রতিহিংসা", "ক্ষমা", "ঐক্য")),
            CategorySeed("bs_9", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "সিরাজদ্দৌলা", 4,
                "‘জাতির সৌভাগ্য-সূর্য আজ অস্তাচলগামী’—মঁসিয়ে লা-র উদ্দেশে সিরাজের এই উক্তির তাৎপর্য ও ঐতিহাসিক প্রেক্ষাপট লেখো। (৪ নম্বর)",
                modelAnswer = "• প্রসঙ্গ: ইংরেজদের চাপে ফরাসি প্রতিনিধি মঁসিয়ে লা বাংলা ছাড়তে বাধ্য হওয়ার সময় সিরাজ কথাটি বলেন।\n• তাৎপর্য: সিরাজ বুঝতে পেরেছিলেন ফরাসিরা চলে গেলে ইংরেজ ইস্ট ইন্ডিয়া কোম্পানির একচেটিয়া আধিপত্য রোখা অসম্ভব হবে এবং বাংলার স্বাধীনতা অস্তমিত হবে।",
                keyTerms = listOf("মঁসিয়ে লা", "ফরাসি", "ইংরেজ", "স্বাধীনতা")),
            CategorySeed("bs_10", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "নাটক: মেবার পতন [2028 সিলেবাস]", 1,
                "‘মেবার পতন’ [2028 সিলেবাস] নাটকের রচয়িতা কে এবং নাটকটি কোন বংশের বীরত্বের ওপর রচিত?",
                listOf("শচীন্দ্রনাথ সেনগুপ্ত — বাংলা", "দ্বিজেন্দ্রলাল রায় — মেবারের শিশোদিয়া রাজপুত বংশ", "গিরিশচন্দ্র ঘোষ — মারাঠা", "রবীন্দ্রনাথ — বিজয়নগর"), 1, false, "",
                "দ্বিজেন্দ্রলাল রায়ের ‘মেবার পতন’ মহারাণা প্রতাপ-পরবর্তী রাণা অমরসিংহ ও মেবারের কাহিনি।"),
            CategorySeed("bs_11", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "নাটক: মেবার পতন [2028 সিলেবাস]", 4,
                "দ্বিজেন্দ্রলাল রায়ের ‘মেবার পতন’ [2028 সিলেবাস] নাট্যাংশ অবলম্বনে রাণা অমরসিংহ অথবা সত্যবতীর চরিত্র ও স্বদেশপ্রেম বিশ্লেষণ করো। (strictly ৪ নম্বর)",
                modelAnswer = "• ভূমিকা: দ্বিজেন্দ্রলাল রায়ের ‘মেবার পতন’ নাটকে মোগল শক্তির বিরুদ্ধে মেবারের স্বাধীনতা রক্ষার করুণ ও বীরত্বপূর্ণ লড়াই চিত্রিত হয়েছে।\n• চরিত্র বিশ্লেষণ: রাণা অমরসিংহের অন্তর্দ্বন্দ্ব এবং সত্যবতী-কল্যাণীর নির্ভীক আদর্শবাদ পরাধীন জাতির মর্যাদা ও অহিংস ঐক্যের বার্তা বহন করে।\n• উপসংহার: পরাজয়ের মাঝেও আত্মমর্যাদা ও দেশপ্রেমই নাটকটিকে মহিমান্বিত করেছে।",
                keyTerms = listOf("দ্বিজেন্দ্রলাল", "অমরসিংহ", "সত্যবতী", "স্বাধীনতা", "মেবার"))
        )

        WbbseExamCategory.BENGALI_KONI -> listOf(
            CategorySeed("bk_1", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "কোনি", 1,
                "‘অবশেষে কোনি বাংলা সাঁতার দলের হয়ে খেলল’—জাতীয় সাঁতার চ্যাম্পিয়নশিপ কোন শহরে হয়েছিল?",
                listOf("কলকাতায়", "মুম্বাইয়ে", "মাদ্রাজে (চেন্নাই)", "দিল্লিতে"), 2, false, "",
                "মাদ্রাজে জাতীয় সাঁতার চ্যাম্পিয়নশিপ অনুষ্ঠিত হয়েছিল।"),
            CategorySeed("bk_2", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "কোনি", 1,
                "ক্ষিতীশ সিংহ অ্যাপোলো ক্লাবে কোনিকে কোন অজুহাতে বা কৌশলে খাবার ও ডিম-কলা দেওয়ার ব্যবস্থা করেন?",
                listOf("প্রতিদিন ১ টাকা ও কাজের বিনিময়ে ‘প্রজাপতি’ দোকানের মাধ্যমে", "জুপিটার ক্লাবের স্কলারশিপ দিয়ে", "রাজ্য সরকারের অনুদানে", "বিনামূল্যে ক্লাবের ফান্ড থেকে"), 0, false, "",
                "ক্ষিতীশ প্রতিদিন ১ টাকা ও স্ত্রী লীলাবতীর ‘প্রজাপতি’ দোকানে কাজের ব্যবস্থা করে দেন।"),
            CategorySeed("bk_3", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "কোনি", 1,
                "বিষ্টুচরণ ধর কোনি উপন্যাসে কোন নির্বাচন জিততে ক্ষিতীশের সাহায্য নিয়েছিলেন?",
                listOf("লোকসভা", "পৌরসভা / কর্পোরেশন নির্বাচন", "গ্রাম পঞ্চায়েত", "ক্লাব কমিটি"), 1, false, "",
                "বিষ্টু ধর নির্বাচনী প্রচারের বক্তৃতা ও ভোটের কৌশলে ক্ষিতীশের সাহায্য নিতেন।"),
            CategorySeed("bk_4", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "কোনি", 2,
                "‘তোর লজ্জা নেই কোনি?’—গঙ্গার ঘাটে বারুণীর দিন কোনির সাথে ক্ষিতীশের প্রথম সাক্ষাৎ কীভাবে হয়েছিল?",
                modelAnswer = "গঙ্গার ঘাটে আম কুড়োনোর সময় দাদা কমল ক্ষিতীশের হাত থেকে এক টাকা চাইলে ক্ষিতীশ কোনির অসাধারণ সাঁতারের দক্ষতা দেখে তাকে ‘অ্যাপোলো’ ক্লাবে আনার আগ্রহ প্রকাশ করেন।",
                keyTerms = listOf("বারুণী", "আম", "কমল", "অ্যাপোলো")),
            CategorySeed("bk_5", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "কোনি", 5,
                "‘ফাইট কোনি, ফাইট!’—মাদ্রাজ ন্যাশনাল চ্যাম্পিয়নশিপের শেষ রিলে রেসে কোনি কীভাবে প্রতিকূলতা জয় করে বাংলাকে চ্যাম্পিয়ন করল? (৫ নম্বর)",
                modelAnswer = "• জুপিটার ষড়যন্ত্র: হরিচরণ ও ধীরেন ঘোষের বাধায় কোনিকে প্রথমে রিজার্ভে রাখা হয়েছিল।\n• অপমান ও জেদ: অমিয়া ও বেলার উপহাসে কোনি আহত হলেও ক্ষিতীশের প্রশিক্ষণে প্রস্তুত ছিল।\n• চূড়ান্ত সাফল্য: ৪×১০০ মিটার ফ্রিস্টাইল রিলেতে হিয়ার ব্যর্থতায় কোনি জলে নেমে ক্ষিতীশের ‘ফাইট কোনি, ফাইট’ শুনে রমাকে হারিয়ে প্রথম হয়।",
                keyTerms = listOf("ফাইট কোনি", "মাদ্রাজ", "হরিচরণ", "অমিয়া", "রমা")),
            CategorySeed("bk_6", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "কোনি", 5,
                "মতি নন্দীর ‘কোনি’ উপন্যাস অবলম্বনে প্রশিক্ষক ক্ষিতীশ সিংহ চরিত্রের সংগ্রাম ও আদর্শবাদ বিশ্লেষণ করো। (৫ নম্বর)",
                modelAnswer = "• আপসহীন প্রশিক্ষক: ৩৫ বছর জুপিটার ক্লাবকে সাঁতারু দিয়েও ক্লাব-রাজনীতির শিকার হয়ে বিতাড়িত হন।\n• প্রতিভার জহুরি: শ্যামপুকুর বস্তির গরিব মেয়ে কনির মধ্যে চ্যাম্পিয়ন হওয়ার আগুন দেখতে পান।\n• আত্মত্যাগ: পকেটের টাকা ও স্ত্রী লীলাবতীর ‘প্রজাপতি’র সহায়তায় কোনিকে তৈরি করেন।",
                keyTerms = listOf("ক্ষিতীশ সিংহ", "জুপিটার", "প্রজাপতি", "আপসহীন"))
        )

        WbbseExamCategory.BENGALI_GRAMMAR -> listOf(
            CategorySeed("bg_1", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "কারক ও অকারক", 1,
                "‘পাগলে কিনা বলে’—‘পাগলে’ পদটি কোন কারকে কোন বিভক্তি?",
                listOf("কর্ম কারকে এ বিভক্তি", "কর্তৃ কারকে ‘এ’ বিভক্তি", "করণ কারকে শূন্য বিভক্তি", "অধিকরণ কারকে এ বিভক্তি"), 1, false, "",
                "‘কে বলে?’—পাগল বলে; তাই কর্তৃ কারকে ‘এ’ বিভক্তি।"),
            CategorySeed("bg_2", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "সমাস", 1,
                "‘উপকূল’ সমস্তপদটির সঠিক ব্যাসবাক্য ও সমাসের নাম কী?",
                listOf("কূলের সমীপে — অব্যয়ীভাব সমাস", "উপ যে কূল — কর্মধারয়", "কূলের অভাব — তৎপুরুষ", "কূল ও উপ — দ্বন্দ্ব"), 0, false, "",
                "‘কূলের সমীপে’ (সামিপ্য অর্থে অব্যয়ীভাব সমাস)।"),
            CategorySeed("bg_3", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "বাক্য পরিবর্তন", 1,
                "‘যে পরিশ্রম করে, সে সফল হয়’—সরল বাক্যে রূপান্তর করলে কোনটি সঠিক?",
                listOf("পরিশ্রম করো এবং সফল হও।", "পরিশ্রমী ব্যক্তি সফল হয়।", "যদি পরিশ্রম করো তবে সফল হবে।", "সফলতা আসে পরিশ্রমে।"), 1, false, "",
                "একটি সমাপিকা ক্রিয়াযুক্ত সরল বাক্য: ‘পরিশ্রমী ব্যক্তি সফল হয়।’"),
            CategorySeed("bg_4", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "বাচ্য পরিবর্তন", 1,
                "‘তোমার দ্বারা একাজ হবে না’—এটি কোন বাচ্যের উদাহরণ?",
                listOf("কর্তৃবাচ্য", "কর্মবাচ্য / ভাববাচ্য (অনুসর্গ যুক্ত কর্মবাচ্য)", "কর্মকর্তৃবাচ্য", "নিত্যবাচ্য"), 1, false, "",
                "কর্তার পরে ‘দ্বারা’ অনুসর্গ থাকায় এটি কর্মবাচ্য।"),
            CategorySeed("bg_5", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "কারক ও সমাস", 2,
                "ব্যাসবাক্যসহ সমাসের নাম লেখো: (ক) ‘সিংহাসন’ (খ) ‘দশানন’। (২ নম্বর)",
                modelAnswer = "(ক) সিংহ চিহ্নিত আসন = সিংহাসন (মধ্যপদলোপী কর্মধারয় সমাস)।\n(খ) দশ আনন যার = দশানন (সংখ্যাবাচক বহুব্রীহি সমাস — রাবণ)।",
                keyTerms = listOf("মধ্যপদলোপী কর্মধারয়", "বহুব্রীহি")),
            CategorySeed("bg_6", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "বাক্য ও বাচ্য", 2,
                "(ক) ‘আমি বই পড়ি।’ — কর্মবাচ্যে পরিবর্তন করো। (খ) ‘রাম এসে পড়ল এবং শ্যাম চলে গেল।’ — সরল বাক্যে লেখো।",
                modelAnswer = "(ক) আমার দ্বারা বই পঠিত হয়।\n(খ) রাম এসে পড়লে শ্যাম চলে গেল।",
                keyTerms = listOf("আমার দ্বারা", "পঠিত হয়", "পড়লে"))
        )

        WbbseExamCategory.BENGALI_BONGANUBAD -> listOf(
            CategorySeed("bb_1", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "বঙ্গানুবাদ কৌশল", 1,
                "‘Honesty is the best policy.’—এর সবচেয়ে প্রাঞ্জল ও প্রচলিত বাংলা বঙ্গানুবাদ কোনটি?",
                listOf("সততা একটি ভালো নীতি", "সততাই উৎকৃষ্ট পন্থা", "সৎ হওয়া খুব কঠিন", "নীতিবান হওয়া ভালো"), 1, false, "",
                "ভাবানুবাদের নিয়ম অনুযায়ী ‘সততাই উৎকৃষ্ট পন্থা’ সবচেয়ে যথাযথ।"),
            CategorySeed("bb_2", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "বাক্য বঙ্গানুবাদ", 2,
                "বাংলায় অনুবাদ করো: \"Work is another name of life. Idle persons can never succeed in life.\"",
                modelAnswer = "কর্মই জীবনের অপর নাম। অলস ব্যক্তিরা জীবনে কখনোই সফল হতে পারে না।",
                keyTerms = listOf("কর্ম", "অলস", "সফল")),
            CategorySeed("bb_3", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "বঙ্গানুবাদ সেট ১ (৪ নম্বর)", 4,
                "বঙ্গানুবাদ করো (৪ নম্বর):\n\"Student life is the time of sowing seeds of future life. It is the golden period of life. A student should read attentively and obey his teachers and parents. Thus he can become a worthy citizen.\"",
                modelAnswer = "ছাত্রজীবন হলো ভবিষ্যৎ জীবনের বীজ বপনের সময়। এটি জীবনের স্বর্ণযুগ। একজন ছাত্রের উচিত মনোযোগ দিয়ে পড়াশোনা করা এবং শিক্ষক ও পিতামাতার আদেশ মান্য করা। এইভাবেই সে একজন যোগ্য নাগরিক হয়ে উঠতে পারে।",
                presentationTip = "প্রতিটি ইংরেজি বাক্যের আক্ষরিক নয়, প্রাঞ্জল ভাবানুগ বাংলা ১টি করে বাক্যে অনুবাদ করবে (৪ বাক্য = ৪ নম্বর)।",
                keyTerms = listOf("ছাত্রজীবন", "বীজ বপন", "স্বর্ণযুগ", "যোগ্য নাগরিক")),
            CategorySeed("bb_4", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "বঙ্গানুবাদ সেট ২ (৪ নম্বর)", 4,
                "বঙ্গানুবাদ করো (৪ নম্বর):\n\"Home is the first school where the child learns his first lesson. He sees, hears and begins to learn at home. It is home that builds his character. In a good home honest and healthy men are made.\"",
                modelAnswer = "গৃহই হলো প্রথম বিদ্যালয় যেখানে শিশু তার প্রথম পাঠ গ্রহণ করে। সে বাড়িতেই দেখে, শোনে এবং শিখতে শুরু করে। গৃহই তার চরিত্র গঠন করে। একটি আদর্শ গৃহে সৎ ও সুস্থ মানুষের জন্ম হয়।",
                keyTerms = listOf("গৃহ", "প্রথম বিদ্যালয়", "চরিত্র", "আদর্শ"))
        )

        WbbseExamCategory.BENGALI_WRITING -> listOf(
            CategorySeed("bw_1", category, WbbseSubject.BENGALI, OnlineExamQuestionType.MCQ, "প্রতিবেদন ফরম্যাট", 1,
                "সংবাদপত্রের প্রতিবেদন লেখার একেবারে শুরুতে কী থাকা বাধ্যতামূলক?",
                listOf("সম্বোধন ‘মাননীয় মহাশয়’", "একটি আকর্ষণীয় শিরোনাম এবং ‘নিজস্ব সংবাদদাতা, স্থান, তারিখ’", "শুধু প্রেরকের ঠিকানা", "গল্পের নীতিবাক্য"), 1, false, "",
                "সংবাদ প্রতিবেদন = শিরোনাম + ‘নিজস্ব সংবাদদাতা, স্থান, তারিখ:’।"),
            CategorySeed("bw_2", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "কাল্পনিক সংলাপ (৫ নম্বর)", 5,
                "‘মোবাইল ফোনের অতিরিক্ত ব্যবহারের কুফল’ বিষয়ে দুই বন্ধুর মধ্যে একটি কাল্পনিক সংলাপ রচনা করো। (৫ নম্বর)",
                modelAnswer = "• অর্ক: কীরে সুমন, কাল থেকে তোকে খেলার মাঠে দেখছি না কেন?\n• সুমন: আর বলিস না, ফোনে গেম আর রিলস দেখতে গিয়ে সময় পেরিয়ে যাচ্ছে!\n• অর্ক: ওটা কিন্তু চোখের ও পড়াশোনার ভীষণ ক্ষতি করছে। ঘুমেও ব্যাঘাত ঘটে।\n• সুমন: ঠিকই বলেছিস। আজ থেকেই ফোনের ব্যবহার কমিয়ে নিয়মিত পড়া আর খেলায় ফিরব।",
                keyTerms = listOf("সংলাপ", "মোবাইল", "পড়াশোনা", "ক্ষতি")),
            CategorySeed("bw_3", category, WbbseSubject.BENGALI, OnlineExamQuestionType.SAQ, "সংবাদ প্রতিবেদন (৫ নম্বর)", 5,
                "তোমার বিদ্যালয়ে পালিত ‘বিশ্ব পরিবেশ দিবস ও বৃক্ষরোপণ উৎসব’ বিষয়ে একটি সংবাদ প্রতিবেদন লেখো। (৫ নম্বর)",
                modelAnswer = "• শিরোনাম: সবুজায়নের বার্তা নিয়ে বিদ্যালয়ে বিশ্ব পরিবেশ দিবস পালিত\n• নিজস্ব সংবাদদাতা, কলকাতা, ৬ই জুন: গতকাল ‘ক খ গ’ উচ্চ বিদ্যালয়ে উৎসাহের সাথে বিশ্ব পরিবেশ দিবস পালিত হলো। প্রধান শিক্ষক প্রথম চারাগাছ রোপণ করে অনুষ্ঠানের সূচনা করেন। ছাত্রছাত্রীরা ২০০টি চারাগাছ রোপণ ও ‘প্লাস্টিক বর্জন’ শপথ নেয়।",
                keyTerms = listOf("শিরোনাম", "নিজস্ব সংবাদদাতা", "চারাগাছ", "পরিবেশ")),
            CategorySeed("bw_4", category, WbbseSubject.BENGALI, OnlineExamQuestionType.LAQ, "প্রবন্ধ রচনা (১০ নম্বর)", 10,
                "প্রবন্ধ রচনা করো (৪০০ শব্দ — ১০ নম্বর): ‘বিজ্ঞান ও কুসংস্কার’ অথবা ‘পরিবেশ রক্ষায় ছাত্রসমাজের ভূমিকা’।",
                modelAnswer = "• ভূমিকা: আধুনিক যুগে বিজ্ঞান আমাদের জীবন বদলে দিলেও সমাজে এখনো নানা কুসংস্কার রয়ে গেছে।\n• বিজ্ঞানের আলো ও কুসংস্কারের অন্ধকার: গ্রহ-নক্ষত্র, ভূত-প্রেত বা ঝাড়ফুঁক নয়—সব ঘটনার পেছনে কার্যকারণ সূত্র আছে।\n• ছাত্রসমাজের ভূমিকা: যুক্তিবাদী মনন গড়া ও বিজ্ঞানমঞ্চের মাধ্যমে গ্রামে গ্রামে সচেতনতা বাড়ানো।\n• উপসংহার: বিজ্ঞানমনস্ক জাতিই প্রকৃত প্রগতির পথে এগিয়ে যায়।",
                keyTerms = listOf("ভূমিকা", "যুক্তিবাদী", "কুসংস্কার", "উপসংহার"))
        )

        WbbseExamCategory.ENGLISH_SEEN -> listOf(
            CategorySeed("es_1", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "Father's Help", 1,
                "Why did Swami change his tactics at the school gate?",
                listOf("He lost his bag", "He decided to deliver the letter at the end of the day so Samuel might do something to justify it", "He saw the Headmaster", "School was closed"), 1, false,
                "স্বামী কেন দিনের শেষে চিঠি দেওয়ার কথা ভেবেছিল?", "He hoped Samuel would scold or punish him during the day to justify the letter."),
            CategorySeed("es_2", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "Fable", 1,
                "In 'Fable', what can the squirrel do that the mountain cannot?",
                listOf("Carry forests on its back", "Crack a nut", "Create storms", "Make a squirrel track"), 1, false, "",
                "The little squirrel can easily crack a nut, whereas the huge mountain cannot."),
            CategorySeed("es_3", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "Our Runaway Kite", 1,
                "Who pasted the old letter onto the torn kite?",
                listOf("Aunt Esther", "Philippa and Claude", "Father", "Mimi"), 1, false, "",
                "Claude and Philippa patched the torn kite using an old letter found in Father's cupboard."),
            CategorySeed("es_4", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.SAQ, "My Own True Family", 2,
                "What threat did the oak trees give to the poet in 'My Own True Family'?",
                modelAnswer = "The oak trees threatened that if the poet did not swear to plant two oak trees whenever he saw one felled, the black oak bark would wrinkle over him and root him among the oaks where he was born but never grew.",
                keyTerms = listOf("swear", "plant two", "felled", "wrinkle")),
            CategorySeed("es_5", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "How I Taught My Grandmother to Read", 1,
                "In 'How I Taught My Grandmother to Read', why did Krishtakka touch her granddaughter's feet on Saraswati Puja day?",
                listOf("As an old family superstition", "Out of respect for her teacher who taught her to read", "To ask for money", "Because she was sick"), 1, false, "",
                "Krishtakka explained she was touching the feet of a teacher, not her granddaughter, as a mark of respect."),
            CategorySeed("es_6", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.SAQ, "How I Taught My Grandmother to Read", 2,
                "Why did Avva feel helpless while her granddaughter was away at a wedding?",
                modelAnswer = "While her granddaughter was away for a week, the weekly magazine Karmaveera arrived, but being illiterate, Avva could not read the next episode of Triveni's 'Kashi Yatre' herself and was too shy to ask others.",
                keyTerms = listOf("Karmaveera", "Kashi Yatre", "illiterate", "helpless")),
            CategorySeed("es_7", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.SAQ, "Where the Mind is Without Fear", 2,
                "What does Rabindranath Tagore mean by 'narrow domestic walls' and 'dreary desert sand of dead habit'?",
                modelAnswer = "'Narrow domestic walls' refers to petty divisions of caste, religion, language, and region that break humanity into fragments; 'dreary desert sand of dead habit' refers to lifeless superstitions and outdated customs that block rational thinking.",
                keyTerms = listOf("divisions", "caste", "superstitions", "reason"))
        )

        WbbseExamCategory.ENGLISH_UNSEEN -> listOf(
            CategorySeed("eu_1", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "Unseen Passage", 1,
                "Read: 'Solar-powered street lamps installed across 40 villages in Bankura reduced evening accidents and helped students study outdoors safely.' — What was the main impact of solar lamps in Bankura?",
                listOf("Villages stopped farming", "Evening safety improved and students got light to study", "Electricity bills doubled", "Schools closed early"), 1, false,
                "সোলার ল্যাম্প বসানোয় গ্রামে কী সুবিধা হলো?", "Reduced evening accidents and helped students study safely."),
            CategorySeed("eu_2", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.SAQ, "Unseen T/F + Supporting Statement", 2,
                "Read: 'Dr. Vikram Sarabhai founded the Indian Space Research Organisation (ISRO) in 1969 because he believed space science should solve everyday problems of farmers and fishermen.'\nTask: Write T/F and quote the exact Supporting Statement: 'Vikram Sarabhai wanted space science only for military prestige.' (2 Marks)",
                modelAnswer = "False (F).\nSupporting Statement: \"he believed space science should solve everyday problems of farmers and fishermen.\"",
                presentationTip = "1 mark for T/F + 1 mark ONLY if you copy the exact verbatim sentence from the passage.",
                keyTerms = listOf("false", "everyday problems", "farmers")),
            CategorySeed("eu_3", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.SAQ, "Unseen T/F + Supporting Statement", 2,
                "Read: 'Wetlands like East Kolkata Wetlands naturally purify nearly 750 million litres of city sewage daily while producing fresh vegetables and fish for thousands of families.'\nTask: State T/F + Supporting Statement: 'East Kolkata Wetlands depend on expensive chemical factories to clean sewage.' (2 Marks)",
                modelAnswer = "False (F).\nSupporting Statement: \"Wetlands like East Kolkata Wetlands naturally purify nearly 750 million litres of city sewage daily\"",
                keyTerms = listOf("false", "naturally purify")),
            CategorySeed("eu_4", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.SAQ, "Unseen Wh-Question", 2,
                "From the passage: 'Wetlands like East Kolkata Wetlands naturally purify nearly 750 million litres of city sewage daily while producing fresh vegetables and fish for thousands of families.' — Mention two major benefits of East Kolkata Wetlands. (2 Marks)",
                modelAnswer = "East Kolkata Wetlands (1) naturally purify around 750 million litres of urban sewage every day, and (2) yield fresh vegetables and fish supporting thousands of families.",
                keyTerms = listOf("purify", "vegetables", "fish"))
        )

        WbbseExamCategory.ENGLISH_GRAMMAR -> listOf(
            CategorySeed("eg_1", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "Phrasal Verbs", 1,
                "The brave villagers did not ___ to the robbers' threats. (Choose phrasal verb for 'surrender')",
                listOf("give away", "give in", "give up", "give off"), 1, false, "", "'give in' means to surrender/yield."),
            CategorySeed("eg_2", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "Prepositions", 1,
                "He died ___ overwork, though his friend died ___ cholera.",
                listOf("of, from", "from, of", "by, with", "with, of"), 1, true, "অতিরিক্ত পরিশ্রম (cause) বনাম রোগ (disease)-এ কী Preposition বসে?",
                "die FROM overwork (cause), die OF cholera (disease)."),
            CategorySeed("eg_3", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.SAQ, "Voice & Narration", 2,
                "Do as directed: (a) Change voice: 'Who taught you English grammar?' (b) Indirect speech: He said to me, 'Why are you late today?'",
                modelAnswer = "(a) By whom were you taught English grammar?\n(b) He asked me why I was late that day.",
                keyTerms = listOf("by whom", "asked me", "that day"))
        )

        WbbseExamCategory.ENGLISH_VOCABULARY -> listOf(
            CategorySeed("ev_1", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "Unseen Synonym", 2,
                "In an Unseen passage: 'The mountaineers endured freezing blizzards with remarkable fortitude.' Which word from the line means 'great courage in pain or adversity'?",
                listOf("blizzards", "fortitude", "endured", "freezing"), 1, false, "", "'fortitude' = courage in adversity."),
            CategorySeed("ev_2", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.SAQ, "Unseen Vocabulary (2 Marks)", 2,
                "Read: 'Coastal communities promptly evacuated low-lying huts before the severe tempest struck the shore.' — Find one word from the passage meaning 'a violent storm'. (2 Marks)",
                modelAnswer = "tempest (Matches singular noun clue 'a violent storm').",
                keyTerms = listOf("tempest")),
            CategorySeed("ev_3", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.LAQ, "Unseen Vocabulary Full Set (8 Marks = 4×2)", 8,
                "Read this Unseen Excerpt carefully and find 4 exact words from it nearest in meaning to clues (i)–(iv) [4 × 2 = 8 Marks]:\n\"Last Sunday, a team of young botanists discovered a rare medicinal herb inside a secluded valley in Darjeeling. Local elders had preserved this precious plant for centuries, believing it could alleviate chronic fever. However, rampant deforestation now imperils its fragile habitat.\"\nClues: (i) hidden / isolated  (ii) very valuable  (iii) lessen / relieve  (iv) puts in danger",
                modelAnswer = "(i) hidden / isolated -> secluded (2 marks)\n(ii) very valuable -> precious (2 marks)\n(iii) lessen / relieve -> alleviate (2 marks)\n(iv) puts in danger -> imperils (2 marks)\nTotal = 8/8!",
                presentationTip = "Match the exact grammatical tense/number: 'puts in danger' (3rd person singular verb) -> 'imperils'.",
                keyTerms = listOf("secluded", "precious", "alleviate", "imperils")),
            CategorySeed("ev_4", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.LAQ, "Unseen Vocabulary Full Set 2 (8 Marks = 4×2)", 8,
                "Read the Unseen Excerpt and find 4 exact words nearest in meaning to clues (i)–(iv) [4 × 2 = 8 Marks]:\n\"Ancient mariners navigated vast oceans without modern compasses, relying on bright constellations to steer safely home. Though sudden tempests often shattered their wooden vessels, their indomitable spirit ushered in a glorious era of global trade.\"\nClues: (i) sailors  (ii) groups of stars  (iii) impossible to defeat  (iv) brought in / started",
                modelAnswer = "(i) sailors -> mariners (2 marks)\n(ii) groups of stars -> constellations (2 marks)\n(iii) impossible to defeat -> indomitable (2 marks)\n(iv) brought in / started -> ushered (2 marks)",
                keyTerms = listOf("mariners", "constellations", "indomitable", "ushered"))
        )

        WbbseExamCategory.ENGLISH_WRITING -> listOf(
            CategorySeed("ewc_1", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.MCQ, "Process Writing", 1,
                "Which tense and voice should dominate a 'Process Writing' paragraph (e.g., How Mango Pickle is Made)?",
                listOf("Past Continuous", "Simple Present Passive ('are washed, cut, and dried')", "Future Perfect", "Imperative only"), 1, false, "",
                "Simple Present Passive ('is/are + V3') linked with 'First, Next, Then, Finally'."),
            CategorySeed("ewc_2", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.LAQ, "Process Writing (10 Marks)", 10,
                "Write a Process Paragraph (100–120 words) describing 'How Mustard Oil is Extracted' or 'How Soap is Prepared' using flow-chart linkers. (10 Marks)",
                modelAnswer = "• Title: Preparation of Mustard Oil / Soap\n• Opening: Mustard oil is widely used across Bengal and follows a systematic extraction process.\n• Body (Present Passive): First, ripe mustard seeds are collected, cleaned, and sun-dried. Next, they are crushed in an oil mill (ghani/expeller). Then, the extracted oil is filtered carefully to remove impurities. Finally, it is packed into sealed tins and labelled for sale.",
                keyTerms = listOf("first", "next", "then", "finally", "filtered")),
            CategorySeed("ewc_3", category, WbbseSubject.ENGLISH, OnlineExamQuestionType.LAQ, "Editorial Letter (10 Marks)", 10,
                "Write a Letter to the Editor of an English daily expressing concern over 'Reckless Driving and Traffic Noise Near School Zones'. (10 Marks)",
                modelAnswer = "To\nThe Editor, The Telegraph\nSub: Reckless Driving Near School Zones\nSir,\nThrough the columns of your esteemed daily, I wish to draw the attention of traffic authorities to reckless driving and blaring horns near school gates during peak hours...\n[Give 2 concrete suggestions: speed-breakers & zebra crossings]\nYours faithfully,\n[Your Name], Kolkata.",
                keyTerms = listOf("esteemed daily", "speed-breakers", "yours faithfully"))
        )

        WbbseExamCategory.MATHEMATICS -> listOf(
            CategorySeed("mth_1", category, WbbseSubject.MATHEMATICS, OnlineExamQuestionType.MCQ, "চক্রবৃদ্ধি সুদ", 1,
                "বার্ষিক 10% হারে 1000 টাকার 2 বছরের চক্রবৃদ্ধি সুদ ও সরল সুদের অন্তর কত?",
                listOf("5 টাকা", "10 টাকা", "20 টাকা", "100 টাকা"), 1, true, "Diff = P(r/100)² সূত্র ব্যবহার করো।",
                "Diff = 1000 × (10/100)² = 1000 × 0.01 = 10 টাকা।"),
            CategorySeed("mth_2", category, WbbseSubject.MATHEMATICS, OnlineExamQuestionType.SAQ, "দ্বিঘাত সমীকরণ", 2,
                "kx² - 21x + 18 = 0 সমীকরণের একটি বীজ 2 হলে k-এর মান কত? (২ নম্বর)",
                modelAnswer = "x = 2 বসিয়ে পাই: 4k - 42 + 18 = 0 ⇒ 4k = 24 ⇒ k = 6।",
                keyTerms = listOf("4k", "24", "k = 6")),
            CategorySeed("mth_3", category, WbbseSubject.MATHEMATICS, OnlineExamQuestionType.LAQ, "উপপাদ্য ৩৪", 5,
                "প্রমাণ করো: কোনো বৃত্তের একটি বৃত্তচাপের দ্বারা গঠিত সম্মুখ কেন্দ্রস্থ কোণ ওই চাপের দ্বারা গঠিত যেকোনো বৃত্তস্থ কোণের দ্বিগুণ। (৫ নম্বর)",
                modelAnswer = "• প্রদত্ত: O-কেন্দ্রীয় বৃত্তে APB চাপের ওপর ∠AOB কেন্দ্রস্থ এবং ∠ACB বৃত্তস্থ কোণ।\n• অঙ্কন: C, O যুক্ত করে D পর্যন্ত বর্ধিত করা হলো।\n• প্রমাণ: ΔOAC-তে OA = OC ⇒ ∠OAC = ∠OCA ⇒ বহিঃস্থ ∠AOD = 2∠OCA। অনুরূপে ∠BOD = 2∠OCB। যোগ করে পাই ∠AOB = 2∠ACB।",
                keyTerms = listOf("কেন্দ্রস্থ", "বৃত্তস্থ", "দ্বিগুণ", "oa = oc"))
        )

        WbbseExamCategory.PHYSICAL_SCIENCE -> listOf(
            CategorySeed("psc_1", category, WbbseSubject.PHYSICAL_SCIENCE, OnlineExamQuestionType.MCQ, "আলো", 1,
                "কোনো উত্তল লেন্সের ফোকাস দৈর্ঘ্য f হলে বস্তু কোথায় রাখলে বিবর্ধিত অসদ বিম্ব গঠিত হবে?",
                listOf("2f-এ", "f এবং আলোককেন্দ্রের (O) মধ্যে", "অসীমে", "f ও 2f-এর মাঝে"), 1, false, "",
                "ফোকাস দূরত্ব f-এর কম দূরত্বে রাখলে অসদ ও বিবর্ধিত প্রতিবিম্ব হয়।"),
            CategorySeed("psc_2", category, WbbseSubject.PHYSICAL_SCIENCE, OnlineExamQuestionType.SAQ, "চলতড়িৎ", 2,
                "একটি পরিবাহীর প্রস্থচ্ছেদের মধ্য দিয়ে 2 মিনিটে 120 C আধান প্রবাহিত হলে প্রবাহমাত্রা কত অ্যাম্পিয়ার? (২ নম্বর)",
                modelAnswer = "Q = 120 C, t = 2×60 = 120 s ⇒ I = Q/t = 120/120 = 1 A।",
                keyTerms = listOf("120 s", "q/t", "1 a")),
            CategorySeed("psc_3", category, WbbseSubject.PHYSICAL_SCIENCE, OnlineExamQuestionType.LAQ, "চলতড়িৎ ও তাপ", 3,
                "তড়িৎ প্রবাহের তাপীয় ফল সংক্রান্ত জুলের সূত্র তিনটি লেখো এবং 220V–100W বাল্বের রোধ নির্ণয় করো। (২+১ = ৩ নম্বর)",
                modelAnswer = "• জুলের সূত্র: (১) H ∝ I² (R, t স্থির) (২) H ∝ R (I, t স্থির) (৩) H ∝ t (I, R স্থির) ⇒ H = I²Rt / J।\n• গাণিতিক অংশ: R = V²/P = (220×220)/100 = 484 Ω।",
                keyTerms = listOf("i²rt", "484 ω", "v²/p"))
        )

        WbbseExamCategory.LIFE_SCIENCE -> listOf(
            CategorySeed("lsc_1", category, WbbseSubject.LIFE_SCIENCE, OnlineExamQuestionType.MCQ, "হরমোন", 1,
                "জরুরিকালীন হরমোন কাকে বলা হয় যা সংকটকালে হৃদস্পন্দন ও রক্তচাপ বাড়ায়?",
                listOf("ইনসুলিন", "অ্যাড্রেনালিন", "থাইরক্সিন", "ইস্ট্রোজেন"), 1, false, "",
                "অ্যাড্রেনালিন হরমোনকে জরুরিকালীন (Fight or Flight) হরমোন বলে।"),
            CategorySeed("lsc_2", category, WbbseSubject.LIFE_SCIENCE, OnlineExamQuestionType.LAQ, "কোষ বিভাজন", 5,
                "মাইটোসিস কোষ বিভাজনের অ্যানাফেজ দশার ৩টি প্রধান বৈশিষ্ট্য লেখো ও একটি উদ্ভিদ/প্রাণী কোষের অ্যানাফেজ চিত্র অঙ্কন করে ৪টি অংশ চিহ্নিত করো। (৩+২ = ৫ নম্বর)",
                modelAnswer = "• বৈশিষ্ট্য: (১) সেন্ট্রোমিয়ারের বিভাজন ও অপত্য ক্রোমোজোম গঠন, (২) V, L, J, I আকৃতিতে বিপরীত মেরুর দিকে চলন (অ্যানাফেজীয় চলন), (৩) স্টেমবডি গঠন।\n• চিহ্নিত চিত্র (৩+২=৫): ১. মেরু অঞ্চল, ২. বেম তন্তু, ৩. অপত্য ক্রোমোজোম, ৪. ইন্টারজোনাল তন্তু।",
                keyTerms = listOf("অ্যানাফেজ", "সেন্ট্রোমিয়ার", "বেম তন্তু", "অপত্য"))
        )

        WbbseExamCategory.HISTORY_AND_GEOGRAPHY -> listOf(
            CategorySeed("hg_1", category, WbbseSubject.HISTORY, OnlineExamQuestionType.MCQ, "ইতিহাস: মহাবিদ্রোহ ১৮৫৭", 1,
                "১৮৫৭ সালের মহাবিদ্রোহের প্রথম শহিদ কে ছিলেন?",
                listOf("তাঁতিয়া তোপি", "মঙ্গল পাণ্ডে", "নানাসাহেব", "বাহাদুর শাহ"), 1, false, "",
                "ব্যারাকপুরের সিপাহি মঙ্গল পাণ্ডে ১৮৫৭ সালের প্রথম শহিদ।"),
            CategorySeed("hg_2", category, WbbseSubject.GEOGRAPHY, OnlineExamQuestionType.MCQ, "ভূগোল: বহির্জাত প্রক্রিয়া", 1,
                "পাখির পায়ের মতো ব-দ্বীপ (Bird's-foot Delta) কোন নদীর মোহনায় দেখা যায়?",
                listOf("গঙ্গা-ব্রহ্মপুত্র", "মিসিসিপি-মিসৌরি", "নীল নদ", "সিন্ধু"), 1, false, "",
                "মিসিসিপি-মিসৌরি নদীর মোহনায় পাখির পায়ের মতো ব-দ্বীপ গঠিত হয়েছে।"),
            CategorySeed("hg_3", category, WbbseSubject.HISTORY, OnlineExamQuestionType.SAQ, "ইতিহাস: সংস্কার", 2,
                "‘তিন আইন’ (১৮৭২) কেন প্রবর্তিত হয়েছিল? (২ নম্বর)",
                modelAnswer = "কেশবচন্দ্র সেনের উদ্যোগে ১৮৭২ খ্রিষ্টাব্দে ‘নেটিভ ম্যারেজ অ্যাক্ট’ বা তিন আইন পাস হয়, যার দ্বারা বাল্যবিবাহ ও বহুবিবাহ নিষিদ্ধ এবং বিধবাবিবাহ ও অসবর্ণ বিবাহ আইনসিদ্ধ হয়।",
                keyTerms = listOf("১৮৭২", "কেশবচন্দ্র", "বাল্যবিবাহ")),
            CategorySeed("hg_4", category, WbbseSubject.GEOGRAPHY, OnlineExamQuestionType.ANALYTICAL, "ভূগোল: বায়ুমণ্ডল", 3,
                "জেট বায়ুর সাথে ভারতীয় মৌসুমি বায়ুর সম্পর্ক সংক্ষেপে ব্যাখ্যা করো। (৩ নম্বর)",
                modelAnswer = "• গ্রীষ্মকালে হিমালয়ের উত্তরে ক্রান্তীয় পূবালী জেট সরে গেলে ভারতে নিম্নচাপ গভীর হয়ে দক্ষিণ-পশ্চিম মৌসুমি বায়ু দ্রুত প্রবেশ করে।\n• শীতকালে পশ্চিমা জেট বায়ু উত্তর ভারতে ‘পশ্চিমি ঝঞ্ঝা’ নিয়ে আসে।",
                keyTerms = listOf("পূবালী জেট", "মৌসুমি", "পশ্চিমি ঝঞ্ঝা")),
            CategorySeed("hg_5", category, WbbseSubject.HISTORY, OnlineExamQuestionType.ANALYTICAL, "ইতিহাস: বিদ্রোহ", 4,
                "সাঁওতাল বিদ্রোহের (১৮৫৫) প্রধান কারণ ও গুরুত্ব বিশ্লেষণ করো। (৪ নম্বর)",
                modelAnswer = "• কারণ: জমিদার, মহাজন (দিকু) ও ব্রিটিশ কর্মচারীদের খাজনা ও সুদের অত্যাচার এবং রেলপথ নির্মাণে বেগার খাটানো।\n• নেতৃত্ব: সিধু, কানু, চাঁদ ও ভৈরব।\n• গুরুত্ব: ব্রিটিশরা পৃথক ‘সাঁওতাল পরগনা’ গঠনে বাধ্য হয়।",
                keyTerms = listOf("১৮৫৫", "সিধু", "কানু", "দিকু", "সাঁওতাল পরগনা")),
            CategorySeed("hg_6", category, WbbseSubject.GEOGRAPHY, OnlineExamQuestionType.LAQ, "ভূগোল: প্রাকৃতিক", 5,
                "হিমবাহের ক্ষয়কার্যের ফলে সৃষ্ট যেকোনো ৩টি ভূমিরূপের (করি/সার্ক, অ্যারেট, ঝুলন্ত উপত্যকা) সচিত্র বিবরণ দাও। (৫ নম্বর)",
                modelAnswer = "• ১. করি বা সার্ক: পাহাড়ের গায়ে হাতলওয়ালা চেয়ারের মতো অবনত হিমগহ্বর।\n• ২. অ্যারেট: দুটি করি পাশাপাশি ক্ষয় হয়ে মাঝখানে করাতের দাঁতের মতো শৈলশিরা।\n• ৩. ঝুলন্ত উপত্যকা: প্রধান হিমবাহের গভীর U-উপত্যকার ওপর ক্ষুদ্র উপহিমবাহ ঝুলন্ত অবস্থায় থাকে (জলপ্রপাত সৃষ্টি হয়)।",
                keyTerms = listOf("করি", "অ্যারেট", "ঝুলন্ত উপত্যকা", "চিত্র")),
            CategorySeed("hg_7", category, WbbseSubject.HISTORY, OnlineExamQuestionType.LAQ, "ইতিহাস: উনিশ শতক", 8,
                "উনিশ শতকে বাংলার নবজাগরণ ও সমাজসংস্কার আন্দোলনে রাজা রামমোহন রায় ও ঈশ্বরচন্দ্র বিদ্যাসাগরের অবদান মূল্যায়ন করো। (৮ নম্বর)",
                modelAnswer = "• ভূমিকা: উনিশ শতকে বাংলায় কুসংস্কার দূরীকরণ ও আধুনিক শিক্ষার প্রসারে রামমোহন ও বিদ্যাসাগরের ভূমিকা যুগান্তকারী।\n• রামমোহন রায়: আত্মীয় সভা (১৮১৫), ব্রাহ্মসমাজ (১৮২৮), সতীদাহ প্রথা রদ (১৮২৯, ১৭নং রেগুলেশন) ও পাশ্চাত্য শিক্ষায় সহায়তা।\n• বিদ্যাসাগর: বিধবাবিবাহ আইন (১৮৫৬), বহুবিবাহ ও বাল্যবিবাহ বিরোধিতা, বর্ণপরিচয় ও ৩৫টি বালিকা বিদ্যালয় স্থাপন।\n• উপসংহার: আধুনিক মানবতাবাদী বাংলার ভিত্তি এঁদের হাতেই রচিত হয়।",
                keyTerms = listOf("রামমোহন", "১৮২৯", "সতীদাহ", "বিদ্যাসাগর", "১৮৫৬", "বিধবাবিবাহ"))
        )
    }
}
