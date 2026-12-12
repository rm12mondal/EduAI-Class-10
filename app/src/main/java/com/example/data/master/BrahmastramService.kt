package com.example.data.master

import android.content.Context
import android.graphics.Bitmap
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.gguf.GgufModelManager
import com.example.data.local.MasterDataEntity
import com.example.data.local.TopicImportance
import com.example.data.media.NotebookImageHelper
import com.example.model.BrahmastramExamQuestion
import com.example.model.BrahmastramExamReport
import com.example.model.BrahmastramGenerateType
import com.example.model.BrahmastramGradedItem
import com.example.model.BrahmastramStudyNote
import com.example.model.BrahmastramTrack
import com.example.model.GgufModelStatus
import com.example.model.InferenceMode
import com.example.model.OnlineExamQuestionType
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

data class BrahmastramGeneratedBundle(
    val notes: List<BrahmastramStudyNote>,
    val examQuestions: List<BrahmastramExamQuestion>,
    val sourceBadge: String
)

/**
 * Feature #4: "ব্রহ্মাস্ত্র (Brahmastram — 3-Step Sure-Shot WBBSE Mastery Engine)"
 * Supports all 12 Madhyamik subjects/sections, 10–60 custom generator (Notes/MCQ/SAQ/LAQ/Mixed),
 * handwritten answer photo + typed/MCQ exam, and strict WBBSE Head Examiner Red-Pen grading.
 */
class BrahmastramService(
    private val ggufModelManager: GgufModelManager
) {

    suspend fun generateSureShotNotes(
        track: BrahmastramTrack,
        inferenceMode: InferenceMode,
        allMasterNotes: List<MasterDataEntity>,
        completedIds: Set<String>,
        requestedCount: Int = 20
    ): Pair<List<BrahmastramStudyNote>, String> {
        val subject = track.linkedSubject
        val subjectNotes = allMasterNotes.filter { it.subjectId == subject.id }
            .sortedBy { if (it.importanceLevel == TopicImportance.VVI) 0 else 1 }

        val offlineNotes = BrahmastramTrackBank.getCuratedTrackNotes(
            track = track,
            completedIds = completedIds,
            masterNotes = allMasterNotes,
            targetCount = requestedCount.coerceAtLeast(20)
        )

        if (inferenceMode == InferenceMode.ONLINE) {
            try {
                val aiBatchCount = requestedCount.coerceIn(10, 18)
                val aiNotes = generateOnlineBrahmastramNotes(track, subjectNotes.take(14), completedIds, aiBatchCount)
                if (aiNotes.size >= 6) {
                    val existingTitles = aiNotes.map { it.title.trim().lowercase() }.toMutableSet()
                    val combined = aiNotes.toMutableList()
                    for (curated in offlineNotes) {
                        if (combined.size >= requestedCount) break
                        val key = curated.title.trim().lowercase()
                        if (existingTitles.add(key)) {
                            val newId = "br_${track.id}_${combined.size + 1}"
                            combined.add(curated.copy(id = newId, isCompleted = newId in completedIds))
                        }
                    }
                    return combined.take(requestedCount) to
                        "🌐 অনলাইন ${MultiProviderOnlineAiClient.activeProviderLabel()} + ${combined.size}টি ${track.pillLabelBn} ব্রহ্মাস্ত্র"
                }
            } catch (_: Exception) {
                // Smooth fallback to verified offline WBBSE syllabus bank
            }
        }

        val finalNotes = offlineNotes.take(requestedCount)
        val badge = if (ggufModelManager.state.value.status == GgufModelStatus.READY_LOADED) {
            "⚡ অফলাইন Llama .gguf + ${finalNotes.size}টি ${track.pillLabelBn} ব্রহ্মাস্ত্র"
        } else {
            "⚡ ১০০% অফলাইন ${finalNotes.size}টি যাচাইকৃত ${track.pillLabelBn} ব্রহ্মাস্ত্র"
        }
        return finalNotes to badge
    }

    suspend fun generateCustomSet(
        track: BrahmastramTrack,
        generateType: BrahmastramGenerateType,
        requestedCount: Int,
        inferenceMode: InferenceMode,
        allMasterNotes: List<MasterDataEntity>,
        completedIds: Set<String>,
        existingNotes: List<BrahmastramStudyNote>
    ): BrahmastramGeneratedBundle {
        if (generateType == BrahmastramGenerateType.SURE_SHOT_NOTES) {
            val (notes, badge) = generateSureShotNotes(
                track = track,
                inferenceMode = inferenceMode,
                allMasterNotes = allMasterNotes,
                completedIds = completedIds,
                requestedCount = requestedCount
            )
            val exam = buildExamPaperStrictlyFromNotes(notes, track)
            return BrahmastramGeneratedBundle(notes = notes, examQuestions = exam, sourceBadge = badge)
        }

        val offlineQuestions = BrahmastramTrackBank.buildOfflineGeneratedPaper(
            track = track,
            type = generateType,
            count = requestedCount,
            currentNotes = existingNotes
        )

        var finalQuestions = offlineQuestions
        var badge = "⚡ অফলাইন ${track.pillLabelBn} • ${generateType.labelBn} (${offlineQuestions.size}টি)"

        if (inferenceMode == InferenceMode.ONLINE) {
            try {
                val aiCount = requestedCount.coerceIn(10, 18)
                val onlineQs = generateOnlineQuestions(track, generateType, aiCount)
                if (onlineQs.isNotEmpty()) {
                    val merged = LinkedHashMap<String, BrahmastramExamQuestion>()
                    onlineQs.forEach { q ->
                        merged[q.questionText.trim().lowercase()] = q
                    }
                    offlineQuestions.forEach { q ->
                        if (merged.size < requestedCount) {
                            merged.putIfAbsent(q.questionText.trim().lowercase(), q)
                        }
                    }
                    finalQuestions = merged.values.take(requestedCount)
                    badge = "🌐 অনলাইন ${MultiProviderOnlineAiClient.activeProviderLabel()} • ${track.pillLabelBn} (${finalQuestions.size}টি)"
                }
            } catch (_: Exception) {
                // Keep shuffled offline paper
            }
        }

        val syncedNotes = questionsToStudyNotes(
            track = track,
            questions = finalQuestions,
            fallbackNotes = existingNotes.ifEmpty {
                BrahmastramTrackBank.getCuratedTrackNotes(track, completedIds, allMasterNotes, targetCount = 20)
            },
            completedIds = completedIds
        )

        return BrahmastramGeneratedBundle(
            notes = syncedNotes,
            examQuestions = finalQuestions,
            sourceBadge = badge
        )
    }

    private suspend fun generateOnlineBrahmastramNotes(
        track: BrahmastramTrack,
        syllabusSeeds: List<MasterDataEntity>,
        completedIds: Set<String>,
        targetNotes: Int
    ): List<BrahmastramStudyNote> {
        val subject = track.linkedSubject
        val groundTruthChapters = syllabusSeeds.joinToString("\n") {
            "- ${it.chapterName}: ${it.topicTitle} (${it.keyFormulaOrFact})"
        }
        val distRule = WbbseMarkDistribution.buildSubjectDistributionRule(subject)

        val prompt = """
            ${StrictWbbsePrecisionEngine.STRICT_FACT_LOCK_PROMPT_RULE}
            Generate $targetNotes high-probability WBBSE Class 10 Madhyamik "ব্রহ্মাস্ত্র (Brahmastram)" Sure-Shot Study Notes for:
            Section/Subject: ${track.pillLabelBn} (${subject.englishName})
            Focus Scope: ${track.focusHintBn}
            Mandatory WBBSE Marks Distribution: $distRule

            Ground every note strictly in these verified WBBSE syllabus topics:
            $groundTruthChapters

            For each note include:
            - "marksWeight": authentic WBBSE board marks (e.g., 8 for History LAQ, 3 for Physical Science LAQ, 10 for English Writing/Bengali Essay, 5 for Geo/LifeSci/Math)
            - "sureShotNoteBn": board-ready study note with a "💡 বোর্ড টিপ:" line
            - "keyFormulaOrFact": key formulas/dates/authors/rules
            - "examQuestionPrompt", "mcqOptions" (4 options), and "correctOptionIndex" (0..3). Include negative trap words ('নয়'/'ব্যতীত') in at least 2 MCQs.
            Return ONLY valid JSON: {"notes":[{"chapter":"...","title":"...","marksWeight":3,"sureShotNoteBn":"...","keyFormulaOrFact":"...","examQuestionPrompt":"...","mcqOptions":["A","B","C","D"],"correctOptionIndex":0}]}
        """.trimIndent()

        val rawJson = withTimeout(50_000L) {
            MultiProviderOnlineAiClient.generateJsonObject(
                userPrompt = prompt,
                roleInstruction = "You generate WBBSE Class 10 Brahmastram Sure-Shot notes strictly following board marks.",
                temperature = 0.3,
                maxTokens = 3600
            )
        }
        val arr = JSONObject(rawJson).optJSONArray("notes") ?: JSONArray()
        val result = mutableListOf<BrahmastramStudyNote>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = "br_${track.id}_${i + 1}"
            val chapter = o.optString("chapter").ifBlank { track.pillLabelBn }
            val title = o.optString("title").ifBlank { continue }
            val rawMarks = o.optInt("marksWeight", WbbseMarkDistribution.defaultEvaluatorMark(track.examCategory))
            val marks = WbbseMarkDistribution.enforceMarks(
                rawMarks = rawMarks,
                category = track.examCategory,
                type = OnlineExamQuestionType.LAQ,
                questionText = title
            )
            val noteBody = MathUnicodeFormatter.format(o.optString("sureShotNoteBn")).ifBlank { continue }
            val keyFact = MathUnicodeFormatter.format(o.optString("keyFormulaOrFact"))
            val qPrompt = MathUnicodeFormatter.format(
                o.optString("examQuestionPrompt").ifBlank { "$title সম্পর্কে মূল বোর্ড তথ্য কোনটি?" }
            )
            val optsArr = o.optJSONArray("mcqOptions")
            val opts = mutableListOf<String>()
            if (optsArr != null) {
                for (j in 0 until optsArr.length()) {
                    val s = optsArr.optString(j)
                    if (s.isNotBlank()) opts.add(MathUnicodeFormatter.format(s))
                }
            }
            val correctIdx = o.optInt("correctOptionIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
            val pyq = StrictWbbsePrecisionEngine.getPyqTrend(subject.id, chapter, title, TopicImportance.VVI)
            result.add(
                BrahmastramStudyNote(
                    id = id,
                    chapter = chapter,
                    title = title,
                    marksWeight = marks,
                    pyqBadge = "${pyq.yearsBadge} • ${pyq.probabilityBadge}",
                    sureShotNoteBn = noteBody,
                    topperWritingStructureBn = StrictWbbsePrecisionEngine.formatTopperAnswerSheet(noteBody, subject, marks),
                    keyFormulaOrFact = keyFact,
                    examQuestionPrompt = qPrompt,
                    mcqOptions = if (opts.size >= 4) opts.take(4) else emptyList(),
                    correctOptionIndex = correctIdx,
                    isCompleted = id in completedIds
                )
            )
        }
        return result
    }

    private suspend fun generateOnlineQuestions(
        track: BrahmastramTrack,
        generateType: BrahmastramGenerateType,
        count: Int
    ): List<BrahmastramExamQuestion> {
        val subject = track.linkedSubject
        val distRule = WbbseMarkDistribution.buildCategoryDistributionRule(track.examCategory)
        val typeInstruction = when (generateType) {
            BrahmastramGenerateType.MCQ -> "ALL $count questions MUST be 1-mark MCQs with 4 distinct options and correctOptionIndex 0..3."
            BrahmastramGenerateType.SAQ -> "ALL $count questions MUST be subject-authentic SAQs (options = [], marks strictly per WBBSE category rule)."
            BrahmastramGenerateType.LAQ -> "ALL $count questions MUST be subject-authentic Long/Broad LAQs (options = [], marks strictly matching ${track.examCategory.marksSummaryBn})."
            else -> "Mix ~50% 1-mark MCQs (4 options), ~30% SAQs (options=[]), and ~20% category-authentic Broad/LAQ questions (options=[])."
        }

        val prompt = """
            ${StrictWbbsePrecisionEngine.STRICT_FACT_LOCK_PROMPT_RULE}
            Generate $count WBBSE Class 10 Madhyamik "ব্রহ্মাস্ত্র প্রশ্নপত্র" questions for:
            Track: ${track.pillLabelBn} (${track.examCategory.englishName})
            Scope Rule: ${track.examCategory.aiPromptScopeRule}
            WBBSE Subject Mark Rule: $distRule
            Format Rule: $typeInstruction

            Return ONLY valid JSON:
            {
              "questions": [
                {
                  "chapter": "chapter name",
                  "questionText": "clear question text",
                  "marks": 1,
                  "options": ["opt1","opt2","opt3","opt4"] (or [] for SAQ/LAQ),
                  "correctOptionIndex": 0,
                  "modelAnswer": "100/100 topper board answer with points/formulas/units"
                }
              ]
            }
        """.trimIndent()

        val rawJson = withTimeout(55_000L) {
            MultiProviderOnlineAiClient.generateJsonObject(
                userPrompt = prompt,
                roleInstruction = "You generate authentic WBBSE Class 10 board exam questions with exact subject mark weights.",
                temperature = 0.35,
                maxTokens = 3800
            )
        }

        val arr = JSONObject(rawJson).optJSONArray("questions") ?: JSONArray()
        val list = mutableListOf<BrahmastramExamQuestion>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val qText = MathUnicodeFormatter.format(o.optString("questionText").trim())
            if (qText.isBlank()) continue
            val chapter = o.optString("chapter").ifBlank { track.pillLabelBn }
            val optsArr = o.optJSONArray("options")
            val opts = buildList {
                if (optsArr != null) {
                    for (j in 0 until optsArr.length()) {
                        val s = optsArr.optString(j).trim()
                        if (s.isNotBlank()) add(MathUnicodeFormatter.format(s))
                    }
                }
            }.take(4)

            val isMcq = generateType == BrahmastramGenerateType.MCQ ||
                (generateType == BrahmastramGenerateType.MIXED_PAPER && opts.size >= 4)

            val rawMarks = o.optInt("marks", 1)
            val resolvedType = when {
                isMcq && opts.size >= 4 -> OnlineExamQuestionType.MCQ
                generateType == BrahmastramGenerateType.SAQ -> OnlineExamQuestionType.SAQ
                generateType == BrahmastramGenerateType.LAQ -> OnlineExamQuestionType.LAQ
                rawMarks <= 2 -> OnlineExamQuestionType.SAQ
                else -> OnlineExamQuestionType.LAQ
            }
            val marks = WbbseMarkDistribution.enforceMarks(
                rawMarks = rawMarks,
                category = track.examCategory,
                type = resolvedType,
                questionText = qText
            )
            val correctIdx = if (isMcq && opts.size >= 4) o.optInt("correctOptionIndex", 0).coerceIn(0, 3) else -1
            val modelAns = MathUnicodeFormatter.format(
                o.optString("modelAnswer").ifBlank {
                    if (isMcq && opts.isNotEmpty()) opts.getOrElse(correctIdx) { "" } else chapter
                }
            )
            val trap = StrictWbbsePrecisionEngine.detectQuestionTraps(qText)
            list.add(
                BrahmastramExamQuestion(
                    id = "br_ai_${track.id}_${i + 1}",
                    sourceNoteId = "ai_${track.id}_${i + 1}",
                    chapter = chapter,
                    questionText = qText,
                    marks = marks,
                    options = if (isMcq && opts.size >= 4) opts else emptyList(),
                    correctOptionIndex = correctIdx,
                    modelAnswer = modelAns,
                    trapKeywords = trap.detectedTraps,
                    questionType = resolvedType
                )
            )
        }
        return list
    }

    private fun questionsToStudyNotes(
        track: BrahmastramTrack,
        questions: List<BrahmastramExamQuestion>,
        fallbackNotes: List<BrahmastramStudyNote>,
        completedIds: Set<String>
    ): List<BrahmastramStudyNote> {
        val subj = track.linkedSubject
        val generatedNotes = questions.take(30).mapIndexed { idx, q ->
            val id = q.sourceNoteId.ifBlank { "br_sync_${track.id}_$idx" }
            val pyq = StrictWbbsePrecisionEngine.getPyqTrend(subj.id, q.chapter, q.questionText.take(40), TopicImportance.VVI)
            BrahmastramStudyNote(
                id = id,
                chapter = q.chapter,
                title = q.questionText.take(78).let { if (q.questionText.length > 78) "$it…" else it },
                marksWeight = q.marks,
                pyqBadge = "${pyq.yearsBadge} • ${pyq.probabilityBadge}",
                sureShotNoteBn = "${q.modelAnswer}\n\n💡 বোর্ড টিপ: ${q.chapter} থেকে ${q.marks} নম্বরের প্রশ্ন হিসেবে মূল কীওয়ার্ডগুলো অবশ্যই লিখবে।",
                topperWritingStructureBn = StrictWbbsePrecisionEngine.formatTopperAnswerSheet(q.modelAnswer, subj, q.marks),
                keyFormulaOrFact = q.modelAnswer.lines().firstOrNull()?.take(140) ?: q.chapter,
                examQuestionPrompt = q.questionText,
                mcqOptions = q.options,
                correctOptionIndex = q.correctOptionIndex.coerceAtLeast(0),
                isCompleted = id in completedIds
            )
        }
        return generatedNotes.ifEmpty { fallbackNotes }
    }

    /**
     * Builds a timed "ব্রহ্মাস্ত্র প্রশ্নপত্র" STRICTLY from the generated Brahmastram notes,
     * applying true WBBSE subject-wise marks (History 8m, Physical Science 3m, English Writing 10m, etc.).
     */
    fun buildExamPaperStrictlyFromNotes(
        notes: List<BrahmastramStudyNote>,
        track: BrahmastramTrack = BrahmastramTrack.PHYSICAL_SCIENCE
    ): List<BrahmastramExamQuestion> {
        val subj = track.linkedSubject
        val questions = mutableListOf<BrahmastramExamQuestion>()
        val saqMarksDefault = WbbseMarkDistribution.getSpec(track.examCategory, OnlineExamQuestionType.SAQ).defaultMarks
        val laqMarksDefault = WbbseMarkDistribution.getSpec(track.examCategory, OnlineExamQuestionType.LAQ).defaultMarks

        notes.forEachIndexed { idx, note ->
            if (note.mcqOptions.size >= 4) {
                val trap = StrictWbbsePrecisionEngine.detectQuestionTraps(note.examQuestionPrompt)
                questions.add(
                    BrahmastramExamQuestion(
                        id = "brq_mcq_${idx + 1}",
                        sourceNoteId = note.id,
                        chapter = note.chapter,
                        questionText = note.examQuestionPrompt,
                        marks = 1,
                        options = note.mcqOptions,
                        correctOptionIndex = note.correctOptionIndex,
                        modelAnswer = note.mcqOptions.getOrElse(note.correctOptionIndex) { note.keyFormulaOrFact },
                        trapKeywords = trap.detectedTraps,
                        questionType = OnlineExamQuestionType.MCQ
                    )
                )
            }
            // Include 2 SAQs + 2 Subject-Authentic Full-Mark LAQs directly from top notes
            if (idx in 0..1) {
                val saqPrompt = "“${note.title}” (${note.chapter}) — এর মূল সূত্র/তথ্য ও ২টি গুরুত্বপূর্ণ পয়েন্ট সংক্ষেপে লেখো।"
                questions.add(
                    BrahmastramExamQuestion(
                        id = "brq_saq_${idx + 1}",
                        sourceNoteId = note.id,
                        chapter = note.chapter,
                        questionText = saqPrompt,
                        marks = saqMarksDefault,
                        options = emptyList(),
                        correctOptionIndex = -1,
                        modelAnswer = "${note.keyFormulaOrFact}\n${note.sureShotNoteBn.take(280)}",
                        trapKeywords = emptyList(),
                        questionType = OnlineExamQuestionType.SAQ
                    )
                )
            }
            if (idx in 2..3) {
                val targetLaqMarks = if (track == BrahmastramTrack.BENGALI_WRITING && idx == 2) 10 else laqMarksDefault
                val laqPrompt = "“${note.title}” (${note.chapter}) — বোর্ডের পূর্ণমান ($targetLaqMarks নম্বর) অনুযায়ী ভূমিকা, মূল পয়েন্ট ও উদাহরণ/চিত্রসহ বিশদ উত্তর লেখো।"
                questions.add(
                    BrahmastramExamQuestion(
                        id = "brq_laq_${idx + 1}",
                        sourceNoteId = note.id,
                        chapter = note.chapter,
                        questionText = laqPrompt,
                        marks = targetLaqMarks,
                        options = emptyList(),
                        correctOptionIndex = -1,
                        modelAnswer = "${note.keyFormulaOrFact}\n\n${note.topperWritingStructureBn}",
                        trapKeywords = emptyList(),
                        questionType = OnlineExamQuestionType.LAQ
                    )
                )
            }
        }
        return questions
    }

    /**
     * Grades the Brahmastram Exam with Strict WBBSE Head Examiner Red-Pen Evaluation,
     * supporting MCQs, typed answers, AND handwritten answer sheet photos!
     */
    suspend fun gradeBrahmastramExamAsync(
        appContext: Context,
        track: BrahmastramTrack,
        questions: List<BrahmastramExamQuestion>,
        selectedOptions: Map<String, Int>,
        typedAnswers: Map<String, String>,
        attachedPhotoPaths: Map<String, String>,
        inferenceMode: InferenceMode
    ): BrahmastramExamReport {
        val subject = track.linkedSubject
        val subjectiveQs = questions.filter { it.options.isEmpty() }
        val attemptedSubjective = subjectiveQs.filter { q ->
            !typedAnswers[q.id].isNullOrBlank() || !attachedPhotoPaths[q.id].isNullOrBlank()
        }

        val onlineAiMap = HashMap<String, JSONObject>()
        var usedOnlineHeadExaminer = false

        if (inferenceMode == InferenceMode.ONLINE && attemptedSubjective.isNotEmpty()) {
            try {
                val bitmaps = mutableListOf<Bitmap>()
                val promptBody = buildString {
                    attemptedSubjective.take(12).forEach { q ->
                        val typed = typedAnswers[q.id].orEmpty().trim()
                        val photoPath = attachedPhotoPaths[q.id]
                        var photoNote = "No photo"
                        if (!photoPath.isNullOrBlank()) {
                            val bmp = NotebookImageHelper.decodeFullBitmap(photoPath)
                            if (bmp != null) {
                                bitmaps.add(bmp)
                                photoNote = "Handwritten Answer Photo #${bitmaps.size} attached"
                            }
                        }
                        appendLine("- questionId: ${q.id} | Chapter: ${q.chapter} | Max Marks: ${q.marks}")
                        appendLine("  Question: ${q.questionText}")
                        appendLine("  Typed Answer: ${typed.ifBlank { "(none)" }}")
                        appendLine("  Photo Status: $photoNote")
                        appendLine("  Reference Model Answer: ${q.modelAnswer.take(320)}")
                    }
                }
                val distRule = WbbseMarkDistribution.buildSubjectDistributionRule(subject)
                val prompt = """
                    You are a strict WBBSE Class 10 (Madhyamik) Head Examiner performing Red-Pen Evaluation (লাল-কালি মূল্যায়ন).
                    Subject/Track: ${track.pillLabelBn} (${subject.englishName})
                    Mandatory WBBSE Marking Rule: $distRule
                    ${if (bitmaps.isNotEmpty()) "Carefully read the attached handwritten answer sheet photos alongside typed answers." else ""}

                    Questions & Student Submissions:
                    $promptBody

                    Return ONLY JSON:
                    {
                      "evaluations": [
                        {
                          "questionId": "exact id",
                          "obtainedMarks": 0.0 to Max Marks (0.5 increments),
                          "exactMistakeBn": "Red-pen deduction log in Bengali: exact missing formulas, wrong dates/spelling/units, or structure flaws",
                          "topperModelAnswerBn": "Complete 100/100 WBBSE board model answer with clear bullet points"
                        }
                      ]
                    }
                """.trimIndent()

                val rawJson = withTimeout(55_000L) {
                    MultiProviderOnlineAiClient.generateJsonObject(
                        userPrompt = prompt,
                        roleInstruction = "Strict WBBSE Head Examiner evaluating typed and handwritten photo answers with Red-Pen feedback.",
                        images = bitmaps,
                        temperature = 0.2,
                        maxTokens = 3200
                    )
                }
                val arr = JSONObject(rawJson).optJSONArray("evaluations") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val qId = obj.optString("questionId").trim()
                    if (qId.isNotBlank()) onlineAiMap[qId] = obj
                }
                if (onlineAiMap.isNotEmpty()) usedOnlineHeadExaminer = true
            } catch (_: Exception) {
                // Smooth fallback to offline precision engine
            }
        }

        return buildReport(
            track = track,
            questions = questions,
            selectedOptions = selectedOptions,
            typedAnswers = typedAnswers,
            attachedPhotoPaths = attachedPhotoPaths,
            onlineAiMap = onlineAiMap,
            usedOnlineHeadExaminer = usedOnlineHeadExaminer
        )
    }

    private fun buildReport(
        track: BrahmastramTrack,
        questions: List<BrahmastramExamQuestion>,
        selectedOptions: Map<String, Int>,
        typedAnswers: Map<String, String>,
        attachedPhotoPaths: Map<String, String>,
        onlineAiMap: Map<String, JSONObject>,
        usedOnlineHeadExaminer: Boolean
    ): BrahmastramExamReport {
        val subject = track.linkedSubject
        var totalObtained = 0f
        var totalMax = 0f
        var trapCount = 0
        val gradedItems = mutableListOf<BrahmastramGradedItem>()

        questions.forEach { q ->
            totalMax += q.marks.toFloat()
            if (q.trapKeywords.isNotEmpty()) trapCount++

            if (q.options.isNotEmpty()) {
                val picked = selectedOptions[q.id]
                val isCorrect = picked == q.correctOptionIndex
                val score = if (isCorrect) q.marks.toFloat() else 0f
                totalObtained += score
                val deductions = mutableListOf<String>()
                if (!isCorrect) {
                    if (q.trapKeywords.isNotEmpty()) {
                        deductions.add("🚨 ট্র্যাপ অ্যালার্ট মিস: প্রশ্নে ‘${q.trapKeywords.joinToString("/")}’ ছিল — ভালো করে পড়তে হবে!")
                    }
                    val pickedLabel = if (picked != null) q.options.getOrElse(picked) { "অজানা" } else "উত্তর দেওয়া হয়নি"
                    deductions.add("❌ তোমার উত্তর: $pickedLabel")
                    deductions.add("🔴 সঠিক উত্তর: ${q.options.getOrElse(q.correctOptionIndex) { q.modelAnswer }}")
                } else {
                    deductions.add("✅ সঠিক MCQ উত্তর (+${q.marks})")
                }
                val topper100 = "সঠিক বিকল্প: ${q.options.getOrElse(q.correctOptionIndex) { "" }}\nব্যাখ্যা: ${q.modelAnswer}"
                gradedItems.add(
                    BrahmastramGradedItem(
                        question = q,
                        selectedOption = picked,
                        typedAnswer = "",
                        obtainedMarks = score,
                        maxMarks = q.marks.toFloat(),
                        redPenDeductions = deductions,
                        unitOrGrammarAudit = emptyList(),
                        isCorrect = isCorrect,
                        attachedPhotoPath = null,
                        topperModelAnswerBn = topper100
                    )
                )
            } else {
                val ans = typedAnswers[q.id].orEmpty().trim()
                val photoPath = attachedPhotoPaths[q.id]
                val aiObj = onlineAiMap[q.id]
                val maxM = q.marks.toFloat().coerceAtLeast(1f)

                if (aiObj != null) {
                    val rawScore = aiObj.optDouble("obtainedMarks", 0.0)
                    val awarded = (((rawScore * 2.0).roundToInt() / 2.0).toFloat()).coerceIn(0f, maxM)
                    totalObtained += awarded
                    val mistakeBn = MathUnicodeFormatter.format(
                        aiObj.optString("exactMistakeBn").ifBlank {
                            if (awarded >= maxM * 0.8f) "✅ বোর্ডের মানদণ্ডে চমৎকার উত্তর।" else "⚠️ মূল পয়েন্ট ও কাঠামো আরও সুস্পষ্ট করতে হবে।"
                        }
                    )
                    val topperModel = MathUnicodeFormatter.format(
                        aiObj.optString("topperModelAnswerBn").ifBlank {
                            StrictWbbsePrecisionEngine.formatTopperAnswerSheet(q.modelAnswer, subject, q.marks)
                        }
                    )
                    gradedItems.add(
                        BrahmastramGradedItem(
                            question = q,
                            selectedOption = null,
                            typedAnswer = ans,
                            obtainedMarks = awarded,
                            maxMarks = maxM,
                            redPenDeductions = listOf(mistakeBn),
                            unitOrGrammarAudit = if (!photoPath.isNullOrBlank()) {
                                listOf("📷 হাতে লেখা খাতার ছবি AI প্রধান পরীক্ষক দ্বারা মূল্যায়িত")
                            } else emptyList(),
                            isCorrect = awarded >= maxM * 0.65f,
                            attachedPhotoPath = photoPath,
                            topperModelAnswerBn = topperModel
                        )
                    )
                } else {
                    val keyTerms = q.modelAnswer.split(Regex("""[\s,।:;()\-]+"""))
                        .filter { it.length >= 4 }
                        .distinct()
                        .take(8)
                    val matched = keyTerms.count { term -> ans.contains(term, ignoreCase = true) }
                    val missing = keyTerms.filterNot { term -> ans.contains(term, ignoreCase = true) }

                    val baseRatio = when {
                        ans.isBlank() && !photoPath.isNullOrBlank() -> 0.70f // Photo uploaded offline: provisional + checklist
                        ans.isBlank() -> 0f
                        keyTerms.isEmpty() -> if (ans.length > 25) 0.8f else 0.4f
                        else -> ((matched.toFloat() / keyTerms.size.coerceAtLeast(1)) * 1.25f).coerceIn(0.25f, 1.0f)
                    }
                    val unitAudit = StrictWbbsePrecisionEngine.analyzeMathPhysicsStepsAndUnits(subject, q.questionText, ans)
                    val langAudit = StrictWbbsePrecisionEngine.analyzeBengaliEnglishLanguage(subject, ans)

                    var score = (q.marks * baseRatio * 2f).roundToInt() / 2f
                    if (ans.isNotBlank() && unitAudit != null && !unitAudit.hasProperUnit && score >= 0.5f) {
                        score = (score - 0.5f).coerceAtLeast(0f)
                    }
                    totalObtained += score

                    val deductions = if (ans.isBlank() && !photoPath.isNullOrBlank()) {
                        listOf(
                            "📷 খাতার ছবি সংযুক্ত আছে (অফলাইন মোডে আনুমানিক নম্বর)।",
                            "💡 খাতার ছবিটি অনলাইন মোডে জমা দিলে AI প্রধান পরীক্ষক লাইন ধরে লাল-কালিতে কেটে দেবে। নিচে দেওয়া ১০০/১০০ আদর্শ উত্তরের সাথে নিজের খাতা মিলিয়ে নাও:"
                        )
                    } else {
                        StrictWbbsePrecisionEngine.buildRedPenDeductionLog(
                            subject = subject,
                            questionText = q.questionText,
                            studentAnswer = ans,
                            obtainedMarks = score,
                            maxMarks = maxM,
                            missingKeyTerms = missing
                        )
                    }

                    val extraAudits = buildList {
                        if (ans.isNotBlank()) {
                            unitAudit?.let { add(it.summaryBn) }
                            langAudit?.let { add(it.summaryBn) }
                        }
                    }

                    val topper100 = if (q.modelAnswer.contains("টপারের খাতায়")) {
                        q.modelAnswer
                    } else {
                        "${q.modelAnswer}\n\n${StrictWbbsePrecisionEngine.formatTopperAnswerSheet(q.modelAnswer, subject, q.marks)}"
                    }

                    gradedItems.add(
                        BrahmastramGradedItem(
                            question = q,
                            selectedOption = null,
                            typedAnswer = ans,
                            obtainedMarks = score,
                            maxMarks = maxM,
                            redPenDeductions = deductions,
                            unitOrGrammarAudit = extraAudits,
                            isCorrect = score >= maxM * 0.65f,
                            attachedPhotoPath = photoPath,
                            topperModelAnswerBn = topper100
                        )
                    )
                }
            }
        }

        val accuracy = if (totalMax > 0f) ((totalObtained / totalMax) * 100f).roundToInt().coerceIn(0, 100) else 0
        val correctCnt = gradedItems.count { it.isCorrect }
        val wrongCnt = gradedItems.count { !it.isCorrect }
        val verdictBadge = if (accuracy >= 80) {
            "✅ ১০০/১০০ পাওয়ার যোগ্য"
        } else {
            "⚠️ আরও উন্নতি প্রয়োজন"
        }
        val redSummary = when {
            accuracy >= 80 -> "🏆 WBBSE প্রধান পরীক্ষকের মূল্যায়ন: $verdictBadge! ${track.pillLabelBn}-এ তোমার দখল অসাধারণ — ছোট ছোট লাল-কালির টিপস ঝালিয়ে নিলেই ১০০% পাকা।"
            accuracy >= 55 -> "👍 ভালো প্রচেষ্টা, তবে $verdictBadge। নিচের ভুলগুলো ও ‘১০০/১০০ আদর্শ উত্তর’ দেখে নিয়ে পুনরায় ব্রহ্মাস্ত্র পরীক্ষা দাও।"
            else -> "📚 $verdictBadge — ১ নম্বর ধাপের ‘শিওর-শট নোটস’ ও ‘টপারের খাতার স্ট্রাকচার’ আরেকবার পড়ে আবার পরীক্ষা দাও।"
        }
        val evaluatorSource = if (usedOnlineHeadExaminer) {
            "🌐 অনলাইন ${MultiProviderOnlineAiClient.activeProviderLabel()} হেড এক্সামিনার (Red-Pen)"
        } else {
            "⚡ অফলাইন WBBSE হেড এক্সামিনার Red-Pen"
        }

        return BrahmastramExamReport(
            subject = subject,
            obtainedMarks = totalObtained,
            maxMarks = totalMax,
            accuracyPercent = accuracy,
            gradedItems = gradedItems,
            trapAlertsCount = trapCount,
            redPenSummaryBn = redSummary,
            track = track,
            correctCount = correctCnt,
            wrongCount = wrongCnt,
            verdictBadgeBn = verdictBadge,
            evaluatorSourceBadge = evaluatorSource
        )
    }
}
