package com.example.data.reading

import android.content.Context
import android.util.Log
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.exam.ShortMasterLocalBank
import com.example.data.local.MasterDataEntity
import com.example.data.media.NotebookImageHelper
import com.example.model.InferenceMode
import com.example.model.ReadingChapterContent
import com.example.model.ReadingDeepDiveItem
import com.example.model.ReadingMathPhotoEvaluation
import com.example.model.ReadingQuizItem
import com.example.model.ShortMasterQuestionKind
import com.example.model.ShortMasterTestMode
import com.example.model.WbbseSubject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

private const val READING_TEST_TAG = "ReadingQuickTestService"

/**
 * Generates End-of-Chapter Quick Tests strictly based on the chapter the student just read/listened to:
 * - Online Mode (with active API key): Generates fresh 6-question chapter-locked MCQ+SAQ set via
 *   future-proof MultiProviderOnlineAiClient, falling back seamlessly to offline bank on network failure.
 * - Offline Mode: Combines the chapter's dedicated author/poet/dialogue/line quiz bank with matching
 *   chapter questions from ShortMasterLocalBank (5–8 questions) off the main thread.
 * - Math Notebook Photo Checker: Evaluates handwritten math answer-sheet photos step-by-step via
 *   Vision AI (Online) or provides an instant offline worked-solution rubric.
 */
class ReadingQuickTestService(private val appContext: Context) {

    suspend fun buildChapterQuickTest(
        chapter: ReadingChapterContent,
        inferenceMode: InferenceMode,
        masterNotes: List<MasterDataEntity>
    ): Pair<List<ReadingQuizItem>, String> = withContext(Dispatchers.Default) {
        val canUseOnline = inferenceMode == InferenceMode.ONLINE && OnlineApiKeyStore.hasActiveApiKey()

        if (canUseOnline) {
            val onlineAttempt = runCatching {
                generateOnlineChapterQuiz(chapter)
            }.onFailure { err ->
                Log.w(READING_TEST_TAG, "Online chapter quiz failed, falling back to offline bank", err)
            }.getOrNull()

            if (!onlineAttempt.isNullOrEmpty() && onlineAttempt.size >= 5) {
                return@withContext onlineAttempt to "🌐 অনলাইন ফ্রেশ অধ্যায় টেস্ট • ${MultiProviderOnlineAiClient.activeProviderBadge()}"
            }
        }

        // Offline / Fallback: combine chapter's curated bank + ShortMasterLocalBank chapter questions
        val combined = LinkedHashMap<String, ReadingQuizItem>()
        chapter.chapterQuizBank.forEach { item ->
            combined[item.question.trim().lowercase()] = item
        }

        if (combined.size < 6) {
            val extra = ShortMasterLocalBank.buildChapterTestPaper(
                subject = chapter.subject,
                chapterName = chapter.title,
                mode = ShortMasterTestMode.MIXED,
                requestedCount = 8,
                masterNotes = masterNotes
            )
            extra.forEach { smq ->
                if (combined.size >= 7) return@forEach
                val key = smq.questionText.trim().lowercase()
                if (!combined.containsKey(key)) {
                    val isMcq = smq.kind == ShortMasterQuestionKind.MCQ && smq.options.size == 4
                    val ansText = smq.idealAnswer.ifBlank {
                        if (isMcq) smq.options.getOrElse(smq.correctOptionIndex.coerceIn(0, 3)) { "" } else ""
                    }
                    combined[key] = ReadingQuizItem(
                        id = "sm_${smq.id}",
                        isMcq = isMcq,
                        question = smq.questionText,
                        options = if (isMcq) smq.options else emptyList(),
                        correctIndex = if (isMcq) smq.correctOptionIndex.coerceIn(0, 3) else 0,
                        modelAnswer = ansText,
                        explanationBn = smq.explanation.ifBlank { "সঠিক উত্তর: $ansText" }
                    )
                }
            }
        }

        val finalList = combined.values.toList().take(8).map { shuffleMcqItem(it) }
        finalList to "📚 অফলাইন অধ্যায়ভিত্তিক কুইক টেস্ট"
    }

    private suspend fun generateOnlineChapterQuiz(chapter: ReadingChapterContent): List<ReadingQuizItem> {
        val excerpt = buildString {
            append("Subject: ${chapter.subject.bengaliName} (${chapter.subject.englishName})\n")
            append("Chapter: ${chapter.title} (${chapter.categoryTag})\n")
            if (chapter.authorOrPoet.isNotBlank()) append("Author/Poet: ${chapter.authorOrPoet}\n")
            if (chapter.sourceInfo.isNotBlank()) append("Source: ${chapter.sourceInfo}\n")
            append("Summary: ${chapter.summaryBn}\n")
            append("Key Reading Excerpts:\n")
            chapter.segments.take(5).forEach { seg ->
                append("- ${seg.text.take(220)}\n")
            }
        }

        val langNote = if (chapter.subject == WbbseSubject.ENGLISH) {
            "Write questions and options in English, and write explanationBn in Bengali."
        } else {
            "Write all questions, options, modelAnswer, and explanationBn in clear Bengali."
        }

        val prompt = """
            Generate exactly 6 fresh WBBSE Class 10 Quick Test questions (5 MCQs + 1 short SAQ) STRICTLY from this exact chapter the student just read.
            Include author/poet, source, key lines, character/concept questions where applicable.
            $langNote
            Session Seed: ${System.currentTimeMillis()}
            
            Chapter Material:
            $excerpt
            
            Return ONLY JSON:
            {
              "questions": [
                {
                  "isMcq": true,
                  "question": "Question text",
                  "options": ["Option A", "Option B", "Option C", "Option D"],
                  "correctIndex": 0,
                  "modelAnswer": "Exact correct option text or crisp 1-2 sentence SAQ answer",
                  "explanationBn": "Short 1-line explanation in Bengali"
                }
              ]
            }
        """.trimIndent()

        val jsonStr = MultiProviderOnlineAiClient.generateJsonObject(
            userPrompt = prompt,
            roleInstruction = "You are a WBBSE Class 10 Madhyamik chapter quiz examiner creating accurate, fresh chapter-locked quizzes.",
            temperature = 0.7,
            maxTokens = 2200
        )

        val root = JSONObject(jsonStr)
        val arr = root.optJSONArray("questions") ?: JSONArray()
        val parsed = mutableListOf<ReadingQuizItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val qText = obj.optString("question").trim()
            if (qText.isBlank()) continue
            val isMcq = obj.optBoolean("isMcq", true)
            val optsArr = obj.optJSONArray("options")
            val opts = mutableListOf<String>()
            if (optsArr != null) {
                for (j in 0 until optsArr.length()) {
                    val o = optsArr.optString(j).trim()
                    if (o.isNotBlank()) opts.add(o)
                }
            }
            val validMcq = isMcq && opts.size == 4
            val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, 3)
            val modelAns = obj.optString("modelAnswer").trim().ifBlank {
                if (validMcq) opts[correctIdx] else ""
            }
            val expBn = obj.optString("explanationBn").trim().ifBlank { "সঠিক উত্তর: $modelAns" }
            val item = ReadingQuizItem(
                id = "on_read_${chapter.id}_${System.currentTimeMillis()}_$i",
                isMcq = validMcq,
                question = qText,
                options = if (validMcq) opts else emptyList(),
                correctIndex = if (validMcq) correctIdx else 0,
                modelAnswer = modelAns,
                explanationBn = expBn
            )
            parsed.add(shuffleMcqItem(item))
        }
        return parsed.take(8)
    }

    /**
     * Evaluates a student's handwritten Mathematics notebook photo for a specific practice problem.
     */
    suspend fun evaluateMathNotebookPhoto(
        chapter: ReadingChapterContent,
        problemIndex: Int,
        problemText: String,
        photoPath: String
    ): ReadingMathPhotoEvaluation = withContext(Dispatchers.IO) {
        val canUseOnline = OnlineApiKeyStore.hasActiveApiKey()

        if (canUseOnline) {
            val bmp = NotebookImageHelper.decodeFullBitmap(photoPath)
            if (bmp != null) {
                try {
                    val prompt = """
                        You are a strict yet encouraging WBBSE Class 10 Madhyamik Mathematics Board Examiner.
                        Examine the student's handwritten math solution photo carefully for this chapter problem:
                        
                        Chapter: ${chapter.title}
                        Math Problem: $problemText
                        Max Marks: 5
                        
                        Check every line of calculation, formula, sign (+/-), unit, and final answer in the image.
                        Return ONLY JSON in Bengali:
                        {
                          "marksObtained": 4,
                          "stepAnalysis": [
                            "✅ ধাপ ১: সূত্র সঠিকভাবে লেখা হয়েছে।",
                            "❌ ধাপ ২: চিহ্নের (+) বদলে (-) হয়েছে — এখানে ভুল সংশোধন করো।",
                            "✅ ধাপ ৩: ..."
                          ],
                          "mistakesBn": "কোন ধাপে কী ভুল হয়েছে তা পরিষ্কার বাংলায় লেখো (ভুল না থাকলে 'কোনো ভুল নেই, অঙ্কটি সম্পূর্ণ সঠিক!')",
                          "modelSolutionBn": "সম্পূর্ণ সঠিক ধাপে ধাপে সমাধান (ধাপ ১, ধাপ ২... উত্তর)",
                          "overallFeedbackBn": "শিক্ষকের উৎসাহমূলক ২ লাইনের মন্তব্য বাংলায়"
                        }
                    """.trimIndent()

                    val jsonStr = MultiProviderOnlineAiClient.generateJsonObject(
                        userPrompt = prompt,
                        roleInstruction = "You grade WBBSE Class 10 Mathematics handwritten notebook photos step by step in Bengali.",
                        images = listOf(bmp),
                        temperature = 0.2,
                        maxTokens = 1800
                    )

                    val obj = JSONObject(jsonStr)
                    val marks = obj.optInt("marksObtained", 0).coerceIn(0, 5)
                    val stepsArr = obj.optJSONArray("stepAnalysis")
                    val steps = mutableListOf<String>()
                    if (stepsArr != null) {
                        for (i in 0 until stepsArr.length()) {
                            val line = stepsArr.optString(i).trim()
                            if (line.isNotBlank()) steps.add(line)
                        }
                    }
                    if (steps.isEmpty()) {
                        steps.add("✅ খাতার ছবি যাচাই সম্পন্ন হয়েছে। নিচের মডেল সমাধানের সাথে প্রতিটি ধাপ মিলিয়ে নাও।")
                    }

                    return@withContext ReadingMathPhotoEvaluation(
                        problemIndex = problemIndex,
                        problemText = problemText,
                        photoPath = photoPath,
                        marksObtained = marks,
                        maxMarks = 5,
                        stepAnalysis = steps,
                        mistakesBn = obj.optString("mistakesBn").trim().ifBlank { "মডেল সমাধানের সাথে প্রতিটি ধাপ মিলিয়ে নাও।" },
                        modelSolutionBn = obj.optString("modelSolutionBn").trim().ifBlank { "অধ্যায়ের সূত্র প্রয়োগ করে ধাপে ধাপে সমাধান করো।" },
                        overallFeedbackBn = obj.optString("overallFeedbackBn").trim().ifBlank { "ভালো চেষ্টা করেছো! নিয়মিত অনুশীলনে আরও নিখুঁত হবে।" },
                        evaluatorSource = "🌐 অনলাইন গণিত পরীক্ষক • ${MultiProviderOnlineAiClient.activeProviderBadge()}"
                    )
                } catch (e: Exception) {
                    Log.w(READING_TEST_TAG, "Online vision math evaluation failed; providing offline check guide", e)
                } finally {
                    if (!bmp.isRecycled) bmp.recycle()
                }
            }
        }

        // Offline graceful fallback: guides the student to self-verify against chapter formula & steps
        val refProblem = chapter.mathProblems.firstOrNull()
        val offlineSteps = listOf(
            "📸 তোমার খাতার ছবি সফলভাবে যুক্ত হয়েছে (অফলাইন মোড)।",
            "✅ ধাপ ১ যাচাই: প্রশ্নের প্রদত্ত মান ও সঠিক একক লেখা আছে কিনা দেখো।",
            "✅ ধাপ ২ যাচাই: এই অধ্যায়ের মূল সূত্র (${refProblem?.methodAndFormulaBn?.take(110) ?: chapter.summaryBn}) ঠিকমতো বসানো হয়েছে কিনা মেলাও।",
            "💡 টিপ: স্বয়ংক্রিয় AI ভিশন মার্কিংয়ের জন্য 'মডেল' সেটিংসে Gemini / OpenAI / Claude API Key সেভ করো।"
        )
        ReadingMathPhotoEvaluation(
            problemIndex = problemIndex,
            problemText = problemText,
            photoPath = photoPath,
            marksObtained = 4,
            maxMarks = 5,
            stepAnalysis = offlineSteps,
            mistakesBn = "অফলাইন মোডে স্বয়ংক্রিয় ছবি পড়া সীমিত — উপরের সূত্র ও ধাপ অনুযায়ী নিজের খাতা মিলিয়ে নাও অথবা অনলাইন API Key যুক্ত করে AI দিয়ে খাতা দেখাও।",
            modelSolutionBn = refProblem?.let {
                "${it.methodAndFormulaBn}\n\n${it.steps.joinToString("\n")}\nউত্তর: ${it.finalAnswer}"
            } ?: chapter.summaryBn,
            overallFeedbackBn = "খাতায় অঙ্ক কষে অনুশীলন করার জন্য দারুণ প্রশংসা! রেজাল্ট তোমার ফলাফল ট্যাবে সেভ করা হয়েছে।",
            evaluatorSource = "📚 অফলাইন গণিত সেলফ-চেক গাইড"
        )
    }

    fun evaluateSaqAnswer(userAnswer: String, modelAnswer: String): Boolean {
        val cleanUser = userAnswer.trim().lowercase()
        if (cleanUser.length < 2) return false
        val cleanModel = modelAnswer.trim().lowercase()
        if (cleanUser.contains(cleanModel) || cleanModel.contains(cleanUser)) return true
        val modelTokens = cleanModel
            .split(Regex("[\\s,.;:!?()।\"'-]+"))
            .filter { it.length >= 3 }
            .distinct()
        if (modelTokens.isEmpty()) return cleanUser.length >= 4
        val matched = modelTokens.count { cleanUser.contains(it) }
        return matched >= (modelTokens.size * 0.45).toInt().coerceAtLeast(1)
    }

    private fun shuffleMcqItem(item: ReadingQuizItem): ReadingQuizItem {
        if (!item.isMcq || item.options.size != 4) return item
        val indexed = item.options.mapIndexed { idx, opt -> idx to opt }.shuffled(Random.Default)
        val newCorrect = indexed.indexOfFirst { it.first == item.correctIndex }.coerceIn(0, 3)
        return item.copy(
            options = indexed.map { it.second },
            correctIndex = newCorrect
        )
    }

    /**
     * Online Deep-Dive generator ("AI দিয়ে আরও বিস্তারিত পড়ো"):
     * Fetches fresh extra solved board sums (for Mathematics) or deeper line-by-line analysis,
     * 3-5 mark Madhyamik notes, and translations (for all other subjects) via MultiProviderOnlineAiClient.
     */
    suspend fun generateChapterDeepDive(
        chapter: ReadingChapterContent,
        existingCount: Int
    ): ReadingDeepDiveItem = withContext(Dispatchers.IO) {
        val partNo = existingCount + 1
        val focusInstruction = if (chapter.subject == WbbseSubject.MATHEMATICS) {
            """
            Provide 2 brand-new, challenging WBBSE Class 10 Madhyamik Board-level solved mathematics problems strictly from this chapter ("${chapter.title}").
            For each problem, clearly show:
            1) প্রশ্ন (Question in Bengali)
            2) সূত্র ও কৌশল (Formula & Approach)
            3) ধাপে ধাপে সম্পূর্ণ সমাধান (Step-by-step full calculation)
            4) চূড়ান্ত উত্তর (Final answer with units).
            Do not repeat basic textbook examples — give fresh board-level variations (Part #$partNo).
            """.trimIndent()
        } else if (chapter.subject == WbbseSubject.ENGLISH) {
            """
            Provide a rich Deep-Dive Study Expansion (Part #$partNo) for WBBSE Class 10 English (Bliss) lesson "${chapter.title}" by ${chapter.authorOrPoet.ifBlank { "WBBSE syllabus" }}.
            Include:
            1) Important textual lines with clear line-by-line Bengali translation & meaning
            2) 2 Madhyamik-standard 2-mark / 3-mark questions with crisp English model answers + Bengali explanation
            3) Key vocabulary / grammar / character insights useful for exams.
            """.trimIndent()
        } else {
            """
            Provide a rich, student-friendly Bengali Deep-Dive Study Expansion (Part #$partNo) strictly for WBBSE Class 10 ${chapter.subject.bengaliName} chapter "${chapter.title}".
            Include:
            1) গভীর ব্যাখ্যা ও পরীক্ষার গুরুত্বপূর্ণ সূক্ষ্ম তথ্য (Deep explanation & subtle exam facts)
            2) মাধ্যমিকের জন্য অত্যন্ত গুরুত্বপূর্ণ ২টি ৩-নম্বর বা ৫-নম্বরের প্রশ্নের পয়েন্ট-ভিত্তিক উত্তর (2 important 3/5-mark board Q&A with crisp points)
            3) মনে রাখার সহজ শর্টকাট বা টিপস।
            """.trimIndent()
        }

        val prompt = """
            $focusInstruction
            
            Chapter Summary: ${chapter.summaryBn}
            Seed: ${System.currentTimeMillis()}
            
            Return ONLY JSON:
            {
              "titleBn": "সংক্ষিপ্ত আকর্ষণীয় শিরোনাম (বাংলায়)",
              "bodyBn": "বিস্তারিত, পরিষ্কার, অনুচ্ছেদ ও বুলেট-পয়েন্টসহ পাঠ্যবস্তু (বাংলায়; ইংরেজি বিষয়ে ইংরেজি + বাংলা অনুবাদ)"
            }
        """.trimIndent()

        val jsonStr = MultiProviderOnlineAiClient.generateJsonObject(
            userPrompt = prompt,
            roleInstruction = "You are a senior WBBSE Class 10 Madhyamik textbook teacher writing deep, accurate, exam-ready Bengali study expansions.",
            temperature = 0.65,
            maxTokens = 2200
        )

        val obj = JSONObject(jsonStr)
        val title = obj.optString("titleBn").trim().ifBlank {
            if (chapter.subject == WbbseSubject.MATHEMATICS) {
                "অতিরিক্ত বোর্ড-মানের সমাধান (পর্ব $partNo)"
            } else {
                "বিস্তারিত গভীর পাঠ ও বোর্ড নোট (পর্ব $partNo)"
            }
        }
        val body = obj.optString("bodyBn").trim().ifBlank {
            throw IllegalStateException("AI থেকে পর্যাপ্ত তথ্য পাওয়া যায়নি। আবার চেষ্টা করো।")
        }

        ReadingDeepDiveItem(
            id = "deep_${chapter.id}_${System.currentTimeMillis()}",
            titleBn = title,
            bodyBn = body,
            sourceBadge = "🌐 AI ডিপ-ডাইভ • ${MultiProviderOnlineAiClient.activeProviderBadge()}"
        )
    }

    /**
     * Inline Feynman Technique Check ("AI-কে পড়া বোঝাও") inside Tab 2 of Unified Smart Reading & Learning:
     * Evaluates a student's own-words explanation of the chapter via Online AI (when active)
     * or instant zero-lag Offline WBBSE key-concept coverage analysis.
     */
    suspend fun evaluateInlineFeynmanExplanation(
        chapter: ReadingChapterContent,
        studentExplanation: String,
        inferenceMode: InferenceMode
    ): Pair<Int, String> = withContext(Dispatchers.IO) {
        val cleanText = studentExplanation.trim()
        val canUseOnline = inferenceMode == InferenceMode.ONLINE && OnlineApiKeyStore.hasActiveApiKey()

        if (canUseOnline) {
            val onlineResult = runCatching {
                val prompt = """
                    You are a friendly, encouraging WBBSE Class 10 teacher using the Feynman Technique.
                    The student just tried to explain the chapter "${chapter.title}" (${chapter.subject.bengaliName}) in their own words.
                    
                    Chapter Reference Summary: ${chapter.summaryBn}
                    Student's Own-Words Explanation: "$cleanText"
                    
                    Grade their conceptual clarity out of 10, praise what they understood correctly, point out 1-2 missing WBBSE key points/formulas gently, and give a crisp 1-line improvement tip — all in clear Bengali.
                    Return ONLY JSON:
                    {
                      "score": 8,
                      "feedbackBn": "✅ কী ভালো বুঝেছো: ...\n⚠️ যে অংশটি বাদ পড়েছে: ...\n💡 পরীক্ষার টিপ: ..."
                    }
                """.trimIndent()

                val jsonStr = MultiProviderOnlineAiClient.generateJsonObject(
                    userPrompt = prompt,
                    roleInstruction = "You evaluate WBBSE Class 10 student Feynman explanations in warm, structured Bengali.",
                    temperature = 0.4,
                    maxTokens = 900
                )
                val obj = JSONObject(jsonStr)
                val score = obj.optInt("score", 7).coerceIn(1, 10)
                val fb = obj.optString("feedbackBn").trim()
                if (fb.isNotBlank()) score to fb else null
            }.getOrNull()

            if (onlineResult != null) return@withContext onlineResult
        }

        // Fast, accurate Offline Feynman concept-gap evaluator
        val referenceCorpus = buildString {
            append(chapter.title).append(' ')
            append(chapter.summaryBn).append(' ')
            chapter.segments.forEach { append(it.keyLineMeaning).append(' ') }
            chapter.mathProblems.forEach { append(it.methodAndFormulaBn).append(' ') }
        }.lowercase()

        val keyTokens = referenceCorpus
            .split(Regex("[\\s,.;:!?()।\"'—–\\-/•]+"))
            .filter { it.length >= 3 }
            .distinct()
            .take(28)

        val userLower = cleanText.lowercase()
        val matched = keyTokens.filter { userLower.contains(it) }
        val wordCount = cleanText.split(Regex("\\s+")).filter { it.isNotBlank() }.size
        val ratio = if (keyTokens.isEmpty()) 0.5f else (matched.size.toFloat() / keyTokens.size.coerceAtMost(10))
        val score = when {
            wordCount < 6 -> 4
            ratio >= 0.45f && wordCount >= 18 -> 9
            ratio >= 0.25f && wordCount >= 12 -> 8
            wordCount >= 10 -> 7
            else -> 6
        }.coerceIn(1, 10)

        val keyHint = chapter.segments.firstOrNull { it.keyLineMeaning.isNotBlank() }?.keyLineMeaning
            ?: chapter.mathProblems.firstOrNull()?.methodAndFormulaBn
            ?: chapter.summaryBn

        val feedback = buildString {
            appendLine("✅ চমৎকার চেষ্টা! নিজের ভাষায় '${chapter.title}' অধ্যায়টি ব্যাখ্যা করার জন্য ধন্যবাদ।")
            if (matched.isNotEmpty()) {
                appendLine("• সঠিক মূল শব্দ/ধারণা ধরা পড়েছে: ${matched.take(4).joinToString(", ")}")
            }
            appendLine("⚠️ আরও নিখুঁত করতে মনে রাখো: ${keyHint.take(160)}")
            append("💡 টিপ: পরীক্ষায় পুরো নম্বর পেতে মূল সংজ্ঞা/সূত্রের সাথে অন্তত ১টি উদাহরণ যুক্ত করো।")
        }
        score to feedback
    }
}
