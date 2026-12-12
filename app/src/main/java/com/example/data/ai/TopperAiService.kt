package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.topper.TopperQuestionBank
import com.example.model.OnlineExamQuestionType
import com.example.model.SectionTimeBreakdown
import com.example.model.TopperInlineQuestionFilter
import com.example.model.TopperPaper
import com.example.model.TopperQuestion
import com.example.model.TopperQuestionFeedback
import com.example.model.TopperSectionType
import com.example.model.TopperSubjectTrack
import com.example.model.TopperSubmissionReport
import com.example.model.WbbseMarkDistribution
import com.example.model.WbbseSubject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.roundToInt

private const val TOPPER_TAG = "TopperAiService"
private const val TOPPER_TIMEOUT_MS = 65_000L

/**
 * Multi-Provider Online AI (Gemini / ChatGPT / Claude / OpenRouter) + Offline Board Evaluator
 * powering flagship "টপার (TOPPER)" mode:
 * - Online: Generates zero-repeat rotational WBBSE Master Suggestion papers (25+ questions)
 *   and custom 20–60 question inline sets with Twisted Questions + Bengali Decoders + Presentation Tips.
 * - Offline: Evaluates MCQs & SAQs locally using board rubrics, presents verified model answers
 *   + Presentation Tips for Broad self-check, and transparently prompts Online Mode for photo grading.
 */
class TopperAiService {

    suspend fun generateOnlineTopperPaper(
        track: TopperSubjectTrack,
        nextSetNumber: Int,
        previouslyCoveredChapters: List<String>,
        twistedChallengeMode: Boolean,
        fullBoardMode: Boolean
    ): TopperPaper {
        val targetCount = if (fullBoardMode) 30 else 25
        val generated = generateBatchedOnlineQuestions(
            track = track,
            filter = TopperInlineQuestionFilter.MIXED,
            requestedCount = targetCount,
            twistedChallengeMode = twistedChallengeMode,
            excludeStems = previouslyCoveredChapters.toSet(),
            setSeed = nextSetNumber
        )
        val totalMarks = generated.sumOf { it.marks }
        val durationSec = if (fullBoardMode) 195L * 60L else 60L * 60L

        return TopperPaper(
            setNumber = nextSetNumber,
            track = track,
            title = "${track.bengaliName} — AI টপার সেট $nextSetNumber" +
                if (twistedChallengeMode) " (ঘোরানো প্রশ্ন চ্যালেঞ্জ)" else "",
            blueprintSubtitle = track.blueprintSummaryBn,
            isTwistedChallenge = twistedChallengeMode,
            isCapsule15Min = false,
            isMistakeRecovery = false,
            fullMarks = totalMarks,
            durationSeconds = durationSec,
            sourceBadge = "অনলাইন AI মাস্টার সাজেশন (${generated.size} প্রশ্ন) • ${MultiProviderOnlineAiClient.activeProviderBadge()}",
            previousYearTrendSummary = TopperQuestionBank.getPreviousYearTrendSummary(track),
            questions = generated
        )
    }

    suspend fun generateOnlineCustomTopperSet(
        track: TopperSubjectTrack,
        filter: TopperInlineQuestionFilter,
        questionCount: Int,
        twistedChallengeMode: Boolean,
        isCapsule15Min: Boolean,
        excludeStems: Set<String>
    ): TopperPaper {
        val safeCount = questionCount.coerceIn(20, 60)
        val questions = generateBatchedOnlineQuestions(
            track = track,
            filter = filter,
            requestedCount = safeCount,
            twistedChallengeMode = twistedChallengeMode,
            excludeStems = excludeStems,
            setSeed = (System.currentTimeMillis() % 10000).toInt()
        )
        val durationSec = when {
            isCapsule15Min -> 15L * 60L
            filter == TopperInlineQuestionFilter.MCQ -> (questions.size * 60L).coerceAtLeast(20L * 60L)
            else -> (questions.size * 90L).coerceIn(30L * 60L, 195L * 60L)
        }
        return TopperPaper(
            setNumber = 0,
            track = track,
            title = "✨ ${track.shortPillLabel} — ${filter.labelBn} (${questions.size}টি প্রশ্ন)",
            blueprintSubtitle = "${track.bengaliName} • ${filter.subtitleBn}",
            isTwistedChallenge = twistedChallengeMode,
            isCapsule15Min = isCapsule15Min,
            isMistakeRecovery = false,
            fullMarks = questions.sumOf { it.marks },
            durationSeconds = durationSec,
            sourceBadge = "অনলাইন AI জেনারেটেড (${questions.size} প্রশ্ন) • ${MultiProviderOnlineAiClient.activeProviderBadge()}",
            previousYearTrendSummary = TopperQuestionBank.getPreviousYearTrendSummary(track),
            questions = questions
        )
    }

    private suspend fun generateBatchedOnlineQuestions(
        track: TopperSubjectTrack,
        filter: TopperInlineQuestionFilter,
        requestedCount: Int,
        twistedChallengeMode: Boolean,
        excludeStems: Set<String>,
        setSeed: Int
    ): List<TopperQuestion> {
        val subj = track.linkedSubject
        val batchLimit = when (filter) {
            TopperInlineQuestionFilter.LAQ -> 10
            TopperInlineQuestionFilter.SAQ -> 14
            TopperInlineQuestionFilter.MCQ -> 15
            TopperInlineQuestionFilter.MIXED -> 15
        }
        val batchSpecs = buildBatchSpecs(filter, requestedCount, batchLimit)
        val semaphore = Semaphore(2)

        val rawBatchResults = coroutineScope {
            batchSpecs.mapIndexed { batchIdx, spec ->
                async {
                    semaphore.withPermit {
                        fetchOnlineQuestionBatch(
                            track = track,
                            subj = subj,
                            batchIndex = batchIdx,
                            totalBatches = batchSpecs.size,
                            mcqTarget = spec.first,
                            saqTarget = spec.second,
                            laqTarget = spec.third,
                            twistedChallengeMode = twistedChallengeMode,
                            excludeStems = excludeStems,
                            setSeed = setSeed
                        )
                    }
                }
            }.awaitAll()
        }

        val deduped = LinkedHashMap<String, TopperQuestion>()
        val normalizedExcluded = excludeStems.map { it.trim().lowercase() }.toSet()
        rawBatchResults.flatten().forEach { q ->
            val key = q.questionText.trim().lowercase()
            if (key.isNotBlank() && key !in normalizedExcluded && !deduped.containsKey(key)) {
                deduped[key] = q
            }
        }

        val list = deduped.values.toList()
        if (list.isEmpty()) {
            throw IllegalStateException("AI কোনো প্রশ্ন পাঠায়নি। আবার চেষ্টা করো।")
        }
        return list.take(requestedCount)
    }

    private fun buildBatchSpecs(
        filter: TopperInlineQuestionFilter,
        total: Int,
        batchMax: Int
    ): List<Triple<Int, Int, Int>> {
        val specs = mutableListOf<Triple<Int, Int, Int>>()
        var remaining = total
        while (remaining > 0) {
            val chunk = minOf(remaining, batchMax)
            remaining -= chunk
            when (filter) {
                TopperInlineQuestionFilter.MCQ -> specs += Triple(chunk, 0, 0)
                TopperInlineQuestionFilter.SAQ -> specs += Triple(0, chunk, 0)
                TopperInlineQuestionFilter.LAQ -> specs += Triple(0, 0, chunk)
                TopperInlineQuestionFilter.MIXED -> {
                    val m = (chunk * 0.55f).roundToInt().coerceAtLeast(1)
                    val s = (chunk * 0.30f).roundToInt().coerceAtLeast(1)
                    val l = (chunk - m - s).coerceAtLeast(1)
                    specs += Triple(m, s, l)
                }
            }
        }
        return specs
    }

    private suspend fun fetchOnlineQuestionBatch(
        track: TopperSubjectTrack,
        subj: WbbseSubject,
        batchIndex: Int,
        totalBatches: Int,
        mcqTarget: Int,
        saqTarget: Int,
        laqTarget: Int,
        twistedChallengeMode: Boolean,
        excludeStems: Set<String>,
        setSeed: Int
    ): List<TopperQuestion> {
        val laqMarks = WbbseMarkDistribution.getSpec(subj, OnlineExamQuestionType.LAQ).marksBadgeBn
        val subjectRule = WbbseMarkDistribution.buildSubjectDistributionRule(subj)
        val twistedInstruction = if (twistedChallengeMode) {
            "TWISTED MODE ON: At least 75% of questions MUST be Twisted / Indirect / Conceptual ('ঘুরিয়ে আসা প্রশ্ন')."
        } else {
            "Include 30–40% Twisted / Indirect Questions ('ঘুরিয়ে আসা প্রশ্ন') mixed with direct board questions."
        }
        val focusNote = when (track) {
            TopperSubjectTrack.BENGALI_GRAMMAR -> "FOCUS STRICTLY ON WBBSE Bengali Grammar: কারক ও অকারক সম্পর্ক, সমাস, বাক্য পরিবর্তন ও বাচ্য পরিবর্তন."
            TopperSubjectTrack.BENGALI_WRITING -> "FOCUS STRICTLY ON WBBSE Bengali Writing: বঙ্গানুবাদ, কাল্পনিক সংলাপ, প্রতিবেদন ও প্রবন্ধ রচনা."
            TopperSubjectTrack.ENGLISH_GRAMMAR -> "FOCUS STRICTLY ON WBBSE English Grammar: Tense, Articles & Prepositions, Voice, Narration, Phrasal Verbs, Joining & Transformation."
            TopperSubjectTrack.ENGLISH_SEEN_UNSEEN -> "FOCUS STRICTLY ON WBBSE English Seen Prose/Poetry (Father's Help, Fable, Bapu, My Own True Family, Runaway Kite, Sea Fever, Cat, Snail) and Unseen Passage Solving (include short excerpt in questionText)."
            TopperSubjectTrack.ENGLISH_WRITING -> "FOCUS STRICTLY ON WBBSE English Writing Skills (10 Marks each for LAQ, format tips for MCQ/SAQ): Paragraph, School Notice, Editorial Letter, Newspaper Report, Story, Biography."
            TopperSubjectTrack.KONI_GRAMMAR -> "FOCUS STRICTLY ON WBBSE 'কোনি (মতি নন্দী)' ও বাংলা ব্যাকরণ (কারক, সমাস, বাক্য, বাচ্য)."
            else -> "Cover diverse official WBBSE Class 10 chapters across the full syllabus of ${track.bengaliName}."
        }
        val composition = buildString {
            append("Batch ${batchIndex + 1}/$totalBatches (Seed $setSeed). Generate EXACTLY ${mcqTarget + saqTarget + laqTarget} unique questions: ")
            if (mcqTarget > 0) append("$mcqTarget Section A MCQs (1m each, 4 distinct options), ")
            if (saqTarget > 0) append("$saqTarget Section B/C SAQs (1m or 2m/3m/4m authentic to ${subj.bengaliName}), ")
            if (laqTarget > 0) append("$laqTarget Section D/E Broad/LAQ Questions (strictly $laqMarks for ${subj.bengaliName}).")
        }

        val prompt = buildString {
            append("You are the Chief WBBSE Madhyamik Question Paper Setter for West Bengal Class 10.\n")
            append("Track: ${track.bengaliName} (${track.englishName})\n")
            append("Topic Focus: $focusNote\n")
            append("MANDATORY WBBSE SUBJECT MARK RULE: $subjectRule\n")
            if (excludeStems.isNotEmpty()) {
                append("DO NOT REPEAT any of these previously used topics/questions: ${excludeStems.take(18).joinToString(" | ")}\n")
            }
            append("\nREQUIREMENTS:\n")
            append("1. $composition\n")
            append("2. $twistedInstruction\n")
            append("3. STRICTLY obey WBBSE marks (History LAQ=8m, History Analytical=4m, Geo LAQ=5m/Explanatory=3m, PhysSci LAQ=3m, LifeSci LAQ=5m, Bengali Essay=10m/Broad=5m, English Writing=10m).\n")
            append("4. Use Bengali language EXCEPT English tracks (use English questions/answers for English tracks, with concise Bengali presentationTip & simpleMeaningBn).\n")
            append("5. Return ONLY JSON: {\"questions\":[{\"sectionCode\":\"A|B|C|D|E\",\"marks\":1,\"chapter\":\"...\",\"questionText\":\"...\",\"options\":[\"...\"],\"correctOptionIndex\":0,\"isTwisted\":false,\"simpleMeaningBn\":\"\",\"modelAnswer\":\"...\",\"presentationTip\":\"...\",\"keyTerms\":[\"...\"]}]}")
        }

        val rawJson = try {
            withTimeout(TOPPER_TIMEOUT_MS) {
                MultiProviderOnlineAiClient.generateJsonObject(
                    userPrompt = prompt,
                    roleInstruction = "You are the Chief WBBSE Madhyamik Question Paper Setter.",
                    temperature = 0.72,
                    maxTokens = 4096
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TOPPER_TAG, "Online Topper batch generation timed out", e)
            throw IllegalStateException("টপার প্রশ্নপত্র তৈরিতে সময় বেশি লেগেছে (Timeout)। আবার চেষ্টা করো।")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TOPPER_TAG, "Online Topper batch generation failed", e)
            throw e
        }

        val root = JSONObject(rawJson)
        val questionsJson = root.optJSONArray("questions") ?: return emptyList()
        val parsedQuestions = mutableListOf<TopperQuestion>()
        for (i in 0 until questionsJson.length()) {
            val item = questionsJson.optJSONObject(i) ?: continue
            val sectionCode = item.optString("sectionCode", "C")
            val section = TopperSectionType.entries.firstOrNull { it.code == sectionCode }
                ?: TopperSectionType.SECTION_C_SAQ_2M
            val optsArray = item.optJSONArray("options")
            val options = if (optsArray != null) {
                (0 until optsArray.length()).map { optsArray.optString(it) }.filter { it.isNotBlank() }
            } else {
                emptyList()
            }
            val keyTermsArray = item.optJSONArray("keyTerms")
            val keyTerms = if (keyTermsArray != null) {
                (0 until keyTermsArray.length()).map { keyTermsArray.optString(it) }.filter { it.isNotBlank() }
            } else {
                emptyList()
            }
            val qText = item.optString("questionText", "").trim()
            if (qText.isBlank()) continue
            val rawMarks = item.optInt("marks", if (section == TopperSectionType.SECTION_A_MCQ) 1 else 2).coerceIn(1, 10)
            val marks = when (section) {
                TopperSectionType.SECTION_A_MCQ, TopperSectionType.SECTION_B_VSAQ -> 1
                TopperSectionType.SECTION_C_SAQ_2M -> WbbseMarkDistribution.enforceMarks(
                    rawMarks = rawMarks,
                    subject = subj,
                    type = if ((subj == WbbseSubject.HISTORY && rawMarks >= 4) || (subj == WbbseSubject.GEOGRAPHY && rawMarks == 3)) {
                        OnlineExamQuestionType.ANALYTICAL
                    } else {
                        OnlineExamQuestionType.SAQ
                    },
                    questionText = qText
                )
                TopperSectionType.SECTION_D_BROAD -> WbbseMarkDistribution.enforceMarks(
                    rawMarks = rawMarks,
                    subject = subj,
                    type = OnlineExamQuestionType.LAQ,
                    questionText = qText
                )
                TopperSectionType.SECTION_E_SPECIAL -> WbbseMarkDistribution.enforceMarks(
                    rawMarks = rawMarks,
                    subject = subj,
                    type = OnlineExamQuestionType.LAQ,
                    questionText = qText
                )
            }
            parsedQuestions.add(
                TopperQuestion(
                    id = "ai_${track.id}_b${batchIndex}_q${i + 1}_${System.currentTimeMillis() % 10000}",
                    section = section,
                    marks = marks,
                    chapter = item.optString("chapter", track.shortPillLabel),
                    questionText = qText,
                    options = if (section == TopperSectionType.SECTION_A_MCQ && options.size >= 2) options else emptyList(),
                    correctOptionIndex = if (section == TopperSectionType.SECTION_A_MCQ && options.isNotEmpty()) {
                        item.optInt("correctOptionIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0))
                    } else {
                        -1
                    },
                    isTwisted = item.optBoolean("isTwisted", false),
                    simpleMeaningBn = item.optString("simpleMeaningBn", ""),
                    modelAnswer = item.optString("modelAnswer", ""),
                    presentationTip = item.optString(
                        "presentationTip",
                        "মূল কীওয়ার্ড আন্ডারলাইন করে পয়েন্ট আকারে স্পষ্টভাবে লিখবে।"
                    ),
                    keyTerms = keyTerms
                )
            )
        }
        return parsedQuestions
    }

    suspend fun evaluateTopperSubmissionOnline(
        paper: TopperPaper,
        mcqAnswers: Map<String, Int>,
        typedAnswers: Map<String, String>,
        photoPagesByQuestion: Map<String, List<Bitmap>>,
        timeBreakdown: SectionTimeBreakdown
    ): TopperSubmissionReport {
        val subjectiveQuestions = paper.questions.filter { it.section != TopperSectionType.SECTION_A_MCQ }

        // 1. Score all MCQs deterministically
        val mcqFeedbacks = paper.questions
            .filter { it.section == TopperSectionType.SECTION_A_MCQ }
            .map { q ->
                val chosen = mcqAnswers[q.id]
                val correct = chosen == q.correctOptionIndex
                val awarded = if (correct) q.marks.toFloat() else 0f
                val studentLabel = chosen?.let { q.options.getOrElse(it) { "উত্তর দেওয়া হয়নি" } } ?: "উত্তর দেওয়া হয়নি"
                TopperQuestionFeedback(
                    question = q,
                    marksAwarded = awarded,
                    maxMarks = q.marks.toFloat(),
                    isCorrectOrStrong = correct,
                    studentSummary = "তোমার উত্তর: $studentLabel",
                    feedbackNote = if (correct) "সঠিক উত্তর!" else "সঠিক উত্তর হবে: ${q.options.getOrElse(q.correctOptionIndex) { q.modelAnswer }}",
                    decoderNoteBn = buildDecoderNote(q),
                    presentationTip = q.presentationTip,
                    modelAnswer = q.modelAnswer
                )
            }

        // 2. Evaluate subjective typed + multi-page handwritten sheet photos via Gemini 3.8 Flash
        val evalPrompt = buildString {
            append("You are an official WBBSE Madhyamik Head Examiner grading a student's TOPPER Mock Test submission.\n")
            append("Paper: ${paper.title} (${paper.track.bengaliName})\n\n")
            append("Grade each subjective question strictly per WBBSE board rubrics (award 0 if completely blank and no photo attached).\n")
            append("Provide feedback in clear Bengali (or English for English writing/grammar details).\n\n")

            subjectiveQuestions.forEachIndexed { idx, q ->
                val typed = typedAnswers[q.id].orEmpty().trim()
                val photos = photoPagesByQuestion[q.id].orEmpty()
                append("--- Question ${idx + 1} [ID: ${q.id}] (${q.marks} Marks | Section ${q.section.code}) ---\n")
                append("Question: ${q.questionText}\n")
                append("Model Answer: ${q.modelAnswer}\n")
                append("Required Key Terms: ${q.keyTerms.joinToString(", ")}\n")
                append("Student Typed Answer: ${typed.ifBlank { "(No typed text)" }}\n")
                append("Handwritten Answer Sheet Photos Attached: ${photos.size} page(s)\n\n")
            }
            append("Attached images follow in the exact order of questions that have photos attached. Read every handwritten page carefully.\n")
            append("Return ONLY JSON: {\"verdictTitle\":\"...\",\"strengths\":\"...\",\"mistakesAndMissingKeywords\":\"...\",\"improvementAdvice\":\"...\",\"subjectiveScores\":[{\"questionId\":\"...\",\"marksAwarded\":0.0,\"feedbackNote\":\"...\"}]}")
        }

        val attachedImages = mutableListOf<Bitmap>()
        subjectiveQuestions.forEach { q ->
            photoPagesByQuestion[q.id].orEmpty().take(2).forEach { bmp ->
                if (attachedImages.size < 4) attachedImages.add(bmp)
            }
        }

        val jsonText = try {
            withTimeout(TOPPER_TIMEOUT_MS) {
                MultiProviderOnlineAiClient.generateJsonObject(
                    userPrompt = evalPrompt,
                    roleInstruction = "You are a strict WBBSE Madhyamik Head Examiner grading mock papers.",
                    images = attachedImages,
                    temperature = 0.2,
                    maxTokens = 2048
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TOPPER_TAG, "Online Topper grading timed out", e)
            throw IllegalStateException("টপার খাতা মূল্যায়নে ৬০ সেকেন্ডের বেশি সময় লেগেছে। আবার জমা দাও।")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TOPPER_TAG, "Online Topper grading failed", e)
            throw e
        }

        val json = JSONObject(jsonText)

        val scoresMap = mutableMapOf<String, Pair<Float, String>>()
        val scoresArray = json.optJSONArray("subjectiveScores")
        if (scoresArray != null) {
            for (i in 0 until scoresArray.length()) {
                val entry = scoresArray.getJSONObject(i)
                val qId = entry.optString("questionId", "")
                val raw = entry.optDouble("marksAwarded", 0.0).toFloat()
                val note = entry.optString("feedbackNote", "মূল্যায়ন সম্পন্ন।")
                scoresMap[qId] = raw to note
            }
        }

        val subjectiveFeedbacks = subjectiveQuestions.map { q ->
            val typed = typedAnswers[q.id].orEmpty().trim()
            val photoCount = photoPagesByQuestion[q.id].orEmpty().size
            val hasSubmission = typed.isNotBlank() || photoCount > 0
            val pair = scoresMap[q.id]
            val clamped = if (!hasSubmission) {
                0f
            } else {
                val raw = pair?.first ?: 0f
                ((raw * 2f).roundToInt() / 2f).coerceIn(0f, q.marks.toFloat())
            }
            val summary = buildString {
                if (typed.isNotBlank()) append("টাইপ উত্তর: ${typed.take(90)}")
                if (photoCount > 0) {
                    if (isNotEmpty()) append(" + ")
                    append("📷 $photoCount পাতা খাতার ছবি জমা দেওয়া হয়েছে")
                }
                if (isEmpty()) append("কোনো উত্তর জমা দেওয়া হয়নি")
            }

            TopperQuestionFeedback(
                question = q,
                marksAwarded = clamped,
                maxMarks = q.marks.toFloat(),
                isCorrectOrStrong = clamped >= q.marks * 0.7f,
                studentSummary = summary,
                feedbackNote = pair?.second ?: if (hasSubmission) "বোর্ড রুব্রিক অনুযায়ী মূল্যায়িত।" else "উত্তর ফাঁকা ছিল — মডেল উত্তরটি মুখস্থ করে নাও।",
                decoderNoteBn = buildDecoderNote(q),
                presentationTip = q.presentationTip,
                modelAnswer = q.modelAnswer
            )
        }

        val allFeedbacks = (mcqFeedbacks + subjectiveFeedbacks).sortedBy { fb ->
            paper.questions.indexOfFirst { it.id == fb.question.id }
        }
        val obtained = allFeedbacks.sumOf { it.marksAwarded.toDouble() }.toFloat()
        val total = paper.fullMarks.toFloat().coerceAtLeast(1f)
        val pct = ((obtained / total) * 100f).roundToInt().coerceIn(0, 100)

        return TopperSubmissionReport(
            paperTitle = paper.title,
            track = paper.track,
            setNumber = paper.setNumber,
            obtainedMarks = obtained,
            totalMarks = total,
            readinessPercent = pct,
            verdictTitle = json.optString("verdictTitle", defaultVerdict(pct)),
            strengths = json.optString("strengths", "MCQ ও মূল ধারণাগুলিতে ভালো দখল দেখা গেছে।"),
            mistakesAndMissingKeywords = json.optString("mistakesAndMissingKeywords", "কিছু বড় প্রশ্নে গুরুত্বপূর্ণ কীওয়ার্ড/সূত্র বাদ পড়েছে।"),
            improvementAdvice = json.optString("improvementAdvice", "ভুলের খাতা থেকে দুর্বল প্রশ্নগুলো রিভিশন করে পরবর্তী টপার সেট দাও।"),
            pacingAdviceBn = buildPacingAdvice(timeBreakdown),
            timeBreakdown = timeBreakdown,
            questionFeedbacks = allFeedbacks,
            evaluatorSource = "অনলাইন WBBSE হেড এক্সামিনার • ${MultiProviderOnlineAiClient.activeProviderBadge()}"
        )
    }

    fun evaluateTopperSubmissionOffline(
        paper: TopperPaper,
        mcqAnswers: Map<String, Int>,
        typedAnswers: Map<String, String>,
        photoPagesByQuestion: Map<String, List<Bitmap>>,
        timeBreakdown: SectionTimeBreakdown
    ): TopperSubmissionReport {
        var attachedAnyPhoto = false

        val feedbacks = paper.questions.map { q ->
            if (q.section == TopperSectionType.SECTION_A_MCQ) {
                val chosen = mcqAnswers[q.id]
                val correct = chosen == q.correctOptionIndex
                TopperQuestionFeedback(
                    question = q,
                    marksAwarded = if (correct) q.marks.toFloat() else 0f,
                    maxMarks = q.marks.toFloat(),
                    isCorrectOrStrong = correct,
                    studentSummary = "তোমার উত্তর: ${chosen?.let { q.options.getOrElse(it) { "উত্তর দেওয়া হয়নি" } } ?: "উত্তর দেওয়া হয়নি"}",
                    feedbackNote = if (correct) "✅ একদম সঠিক উত্তর!" else "❌ সঠিক উত্তর: ${q.options.getOrElse(q.correctOptionIndex) { q.modelAnswer }}",
                    decoderNoteBn = buildDecoderNote(q),
                    presentationTip = q.presentationTip,
                    modelAnswer = q.modelAnswer
                )
            } else {
                val typed = typedAnswers[q.id].orEmpty().trim()
                val photoCount = photoPagesByQuestion[q.id].orEmpty().size
                if (photoCount > 0) attachedAnyPhoto = true

                val isBroad = q.section == TopperSectionType.SECTION_D_BROAD || q.section == TopperSectionType.SECTION_E_SPECIAL
                val normalized = typed.lowercase()
                val matched = q.keyTerms.filter { normalized.contains(it.lowercase()) }
                val missing = q.keyTerms.filterNot { normalized.contains(it.lowercase()) }

                val awarded = when {
                    typed.isBlank() && photoCount == 0 -> 0f
                    typed.isBlank() && photoCount > 0 -> 0f // Needs Online Vision AI
                    else -> {
                        val ratio = if (q.keyTerms.isEmpty()) 0.6f else matched.size.toFloat() / q.keyTerms.size.toFloat()
                        val lengthBoost = if (typed.length >= 40) 0.15f else 0f
                        val raw = ((ratio + lengthBoost).coerceIn(0f, 1f) * q.marks)
                        ((raw * 2f).roundToInt() / 2f).coerceIn(0f, q.marks.toFloat())
                    }
                }

                val note = when {
                    photoCount > 0 && typed.isBlank() ->
                        "📷 $photoCount পাতা খাতার ছবি যুক্ত হয়েছে — ছবি মূল্যায়নের জন্য অনলাইন মোড চালু করো, অথবা নীচের যাচাইকৃত মডেল উত্তর দেখে নিজে মিলিয়ে নাও।"
                    isBroad ->
                        "অফলাইন যাচাইকৃত মডেল উত্তর দেওয়া হলো (স্ব-মূল্যায়নের জন্য)। মিল পাওয়া কীওয়ার্ড: ${matched.ifEmpty { listOf("কোনোটিই নয়") }.joinToString(", ")}।"
                    else ->
                        if (missing.isEmpty()) "দারুণ! সব মূল শব্দ তোমার উত্তরে আছে।" else "অনুপস্থিত কীওয়ার্ড: ${missing.take(4).joinToString(", ")}"
                }

                val summary = buildString {
                    if (typed.isNotBlank()) append("টাইপ উত্তর: ${typed.take(85)}")
                    if (photoCount > 0) {
                        if (isNotEmpty()) append(" + ")
                        append("📷 $photoCount পাতা ছবি")
                    }
                    if (isEmpty()) append("উত্তর দেওয়া হয়নি")
                }

                TopperQuestionFeedback(
                    question = q,
                    marksAwarded = awarded,
                    maxMarks = q.marks.toFloat(),
                    isCorrectOrStrong = awarded >= q.marks * 0.7f,
                    studentSummary = summary,
                    feedbackNote = note,
                    decoderNoteBn = buildDecoderNote(q),
                    presentationTip = q.presentationTip,
                    modelAnswer = q.modelAnswer
                )
            }
        }

        val obtained = feedbacks.sumOf { it.marksAwarded.toDouble() }.toFloat()
        val total = paper.fullMarks.toFloat().coerceAtLeast(1f)
        val pct = ((obtained / total) * 100f).roundToInt().coerceIn(0, 100)
        val strongCount = feedbacks.count { it.isCorrectOrStrong }
        val weakQuestions = feedbacks.filterNot { it.isCorrectOrStrong }

        return TopperSubmissionReport(
            paperTitle = paper.title,
            track = paper.track,
            setNumber = paper.setNumber,
            obtainedMarks = obtained,
            totalMarks = total,
            readinessPercent = pct,
            verdictTitle = defaultVerdict(pct),
            strengths = "মোট ${feedbacks.size}টি প্রশ্নের মধ্যে ${strongCount}টিতে তুমি চমৎকার ফল করেছ।",
            mistakesAndMissingKeywords = if (weakQuestions.isNotEmpty()) {
                "${weakQuestions.size}টি প্রশ্ন ভুলের খাতায় সংরক্ষিত হয়েছে — বিশেষ করে ${weakQuestions.take(2).joinToString(", ") { it.question.chapter }} অধ্যায়ে আরও অনুশীলন দরকার।"
            } else {
                "কোনো বড় ঘাটতি পাওয়া যায়নি — দুর্দান্ত প্রস্তুতি!"
            },
            improvementAdvice = "বড় প্রশ্নের মডেল উত্তর ও ‘টপার টিপস’ দেখে খাতা সাজানোর অভ্যাস করো এবং ভুলের খাতা থেকে রিকভারি টেস্ট দাও।",
            pacingAdviceBn = buildPacingAdvice(timeBreakdown),
            timeBreakdown = timeBreakdown,
            questionFeedbacks = feedbacks,
            evaluatorSource = "অফলাইন WBBSE যাচাইকৃত রুব্রিক ও মডেল উত্তর",
            offlinePhotoWarning = if (attachedAnyPhoto) {
                "তুমি খাতার ছবি আপলোড করেছ — হাতের লেখা খাতার ছবি AI মূল্যায়নের জন্য ইন্টারনেট সংযোগসহ অনলাইন মোড (Online Mode) চালু করো।"
            } else {
                null
            }
        )
    }

    private fun buildDecoderNote(q: TopperQuestion): String? {
        if (!q.isTwisted) return null
        val decoded = q.simpleMeaningBn.ifBlank { q.chapter }
        return "এই প্রশ্নটি ঘুরিয়ে করা হয়েছে — এর আসল মানে হলো: $decoded, এবং এখানে পাঠ্যবইয়ের এই মূল উত্তরটি পয়েন্ট করে লিখতে হবে।"
    }

    private fun defaultVerdict(pct: Int): String = when {
        pct >= 85 -> "🏆 অসাধারণ! তুমি মাধ্যমিক টপার স্তরের কাছাকাছি!"
        pct >= 65 -> "🌟 ভালো প্রস্তুতি! আর একটু ঘষামাজা করলেই ৯০%+ নিশ্চিত।"
        pct >= 40 -> "📘 মাঝারি প্রস্তুতি — দুর্বল অধ্যায় ও ঘোরানো প্রশ্নগুলো বেশি প্র্যাকটিস করো।"
        else -> "💪 শুরুটা ভালো হয়েছে — ভুলের খাতা ও মডেল উত্তর পড়ে আবার চেষ্টা করো!"
    }

    private fun buildPacingAdvice(t: SectionTimeBreakdown): String {
        val mcqMin = (t.mcqSeconds / 60f)
        val saqMin = (t.saqSeconds / 60f)
        val broadMin = (t.broadSeconds / 60f)
        return buildString {
            append("বিভাগভিত্তিক সময় বিশ্লেষণ: MCQ = ${formatMinSec(t.mcqSeconds)}, SAQ = ${formatMinSec(t.saqSeconds)}, বড় প্রশ্ন = ${formatMinSec(t.broadSeconds)}। ")
            when {
                mcqMin > 8f -> append("MCQ-তে তুলনামূলক বেশি সময় লেগেছে — ৩ ঘণ্টা ১৫ মিনিটের আসল পরীক্ষায় বিভাগ ‘ক’ ২৫ মিনিটের মধ্যে শেষ করার লক্ষ্য রাখো।")
                broadMin < 1f && saqMin > 0f -> append("বড় প্রশ্নে পর্যাপ্ত সময় দিয়ে সাব-হেডিং ও পেন্সিল চিত্রসহ উত্তর লেখার অভ্যাস করো (আসল পরীক্ষায় প্রায় ১ ঘণ্টা ৪০ মিনিট হাতে রাখবে)।")
                else -> append("তোমার সময়ের গতি ভারসাম্যপূর্ণ! ৩ ঘণ্টা ১৫ মিনিটের মাধ্যমিক পরীক্ষার শেষ ১৫ মিনিট সর্বদা খাতা রিভিশনের জন্য রাখবে।")
            }
        }
    }

    private fun formatMinSec(seconds: Long): String {
        val m = seconds / 60L
        val s = seconds % 60L
        return "${m} মি. ${s} সে."
    }
}
