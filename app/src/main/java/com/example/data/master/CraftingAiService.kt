package com.example.data.master

import android.graphics.Bitmap
import android.util.Log
import com.example.data.gguf.GgufManagerState
import com.example.data.gguf.LlamaNativeBridge
import com.example.data.local.MasterDataEntity
import com.example.model.CraftingAiEngine
import com.example.model.CraftingFormulaResult
import com.example.model.CraftingMasterAnswerResult
import com.example.model.CraftingMasterSection
import com.example.model.CraftingPhotoCheckResult
import com.example.model.GgufModelStatus
import com.example.model.LlamaInferenceConfig
import com.example.model.WbbseSubject
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

private const val CRAFT_TAG = "CraftingAiService"
private const val CRAFT_MODEL_NAME = "gemini-3.8-flash"
private const val CRAFT_TIMEOUT_MS = 60_000L

/**
 * Dual-engine AI service powering the "ক্রাফটিং (Crafting)" study module:
 * - Online Engine: Firebase AI Logic (`Firebase.ai` with `gemini-3.8-flash` & structured JSON schemas)
 * - Offline Engine: Local C++ Llama GGUF engine (`LlamaNativeBridge.generateNativeIfLoaded`)
 */
class CraftingAiService {

    private val formulaSchema = Schema.obj(
        properties = mapOf(
            "introHookBn" to Schema.string("1-2 engaging introductory lines in Bengali for WBBSE exam answer"),
            "keyPointsBn" to Schema.array(
                items = Schema.string("Easy-to-remember bullet point with bold WBBSE keyword in Bengali")
            ),
            "conclusionBn" to Schema.string("Smart 1-2 line concluding summary in Bengali"),
            "secretTipsBn" to Schema.string("Actionable Bengali tip on how to expand these points cleanly in the exam hall")
        )
    )

    private val formulaModel by lazy {
        Firebase.ai.generativeModel(
            modelName = CRAFT_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = formulaSchema
                temperature = 0.3f
            }
        )
    }

    private val photoCheckSchema = Schema.obj(
        properties = mapOf(
            "accuracyPercent" to Schema.integer("Estimated accuracy percentage from 0 to 100"),
            "estimatedMarks" to Schema.double("Estimated WBBSE score out of 5 in 0.5 increments"),
            "strengthsBn" to Schema.array(
                items = Schema.string("What the student wrote accurately in their handwritten answer in Bengali")
            ),
            "correctionsAndMissingBn" to Schema.array(
                items = Schema.string("Exact mistakes, spelling issues, or missing WBBSE keywords in Bengali")
            )
        )
    )

    private val photoCheckModel by lazy {
        Firebase.ai.generativeModel(
            modelName = CRAFT_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = photoCheckSchema
                temperature = 0.2f
            }
        )
    }

    private val masterAnswerSchema = Schema.obj(
        properties = mapOf(
            "titleBn" to Schema.string("Clear Bengali master title covering all merged WBBSE questions"),
            "sections" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "headingBn" to Schema.string("Clear Bengali subheading for this unified section"),
                        "bodyBn" to Schema.string("Rich, board-ready Bengali explanation paragraph/points for WBBSE full marks")
                    )
                )
            ),
            "examHallGuideBn" to Schema.array(
                items = Schema.string("Mapping line in Bengali explaining which paragraph/subheading to write if Question 1, 2, 3, or 4 appears in the exam")
            )
        )
    )

    private val masterAnswerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = CRAFT_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = masterAnswerSchema
                temperature = 0.3f
            }
        )
    }

    // ==================== Tab 1 Action 1: Answer Crafting Formula ====================

    suspend fun generateAnswerFormula(
        engine: CraftingAiEngine,
        subject: WbbseSubject,
        question: String,
        masterNotes: List<MasterDataEntity>,
        ggufState: GgufManagerState,
        llamaConfig: LlamaInferenceConfig
    ): Result<CraftingFormulaResult> = withContext(Dispatchers.IO) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("প্রথমে একটি মাধ্যমিক প্রশ্ন লেখো।")
            )
        }

        val ragContext = retrieveRelevantContext(subject, cleanQuestion, masterNotes)

        when (engine) {
            CraftingAiEngine.ONLINE -> generateFormulaOnline(subject, cleanQuestion, ragContext)
            CraftingAiEngine.OFFLINE -> generateFormulaOffline(
                subject = subject,
                question = cleanQuestion,
                ragContext = ragContext,
                ggufState = ggufState,
                llamaConfig = llamaConfig
            )
        }
    }

    private suspend fun generateFormulaOnline(
        subject: WbbseSubject,
        question: String,
        ragContext: String
    ): Result<CraftingFormulaResult> {
        return try {
            val response = withTimeout(CRAFT_TIMEOUT_MS) {
                val prompt = """
                    You are a veteran WBBSE (West Bengal Board of Secondary Education, Madhyamik Class 10) Topper Writing Coach.
                    Teach the student how to craft a full-marks answer in their own words ("বানিয়ে লেখার কৌশল") for this question:
                    - Subject: ${subject.bengaliName} (${subject.englishName})
                    - Question: "$question"
                    - Reference Syllabus Context (if relevant): ${ragContext.ifBlank { "Use authentic WBBSE Class 10 Madhyamik syllabus." }}

                    Generate a crystal-clear, student-friendly Bengali writing formula strictly matching the JSON schema:
                    1. introHookBn: "সূচনা" — 1-2 catchy, board-standard opening lines in Bengali (for English subject, include English quote/line with Bengali guidance).
                    2. keyPointsBn: "মূল পয়েন্টসমূহ ও কী-ওয়ার্ড" — 4 to 5 concise, super-easy bullet points containing the exact WBBSE keywords, dates, terms, or formulas to remember.
                    3. conclusionBn: "উপসংহার" — a smart 1-2 line closing statement that leaves a strong impression on the board examiner.
                    4. secretTipsBn: "বানিয়ে লেখার গোপন টিপস" — practical exam-hall trick explaining how to turn those 4-5 points into a clean, high-scoring answer without rote memorization.
                    Use Unicode symbols (², ³, ₂, ₄, ×, ÷, √, π, Δ) instead of LaTeX.
                """.trimIndent()

                formulaModel.generateContent(content { text(prompt) })
            }

            val raw = response.text?.trim().orEmpty()
            if (raw.isBlank()) {
                return Result.failure(IllegalStateException("অনলাইন AI থেকে উত্তর পাওয়া যায়নি। আবার চেষ্টা করো।"))
            }
            val json = JSONObject(raw)
            val intro = MathUnicodeFormatter.format(json.optString("introHookBn").trim())
            val points = json.optJSONArray("keyPointsBn").toCleanList().map { MathUnicodeFormatter.format(it) }
            val conclusion = MathUnicodeFormatter.format(json.optString("conclusionBn").trim())
            val tips = MathUnicodeFormatter.format(json.optString("secretTipsBn").trim())

            if (intro.isBlank() && points.isEmpty()) {
                return Result.failure(IllegalStateException("উত্তর ফরম্যাট সঠিকভাবে পাওয়া যায়নি। আবার চেষ্টা করো।"))
            }

            Result.success(
                CraftingFormulaResult(
                    subject = subject,
                    question = question,
                    introHookBn = intro.ifBlank { "মূল সংজ্ঞা ও প্রসঙ্গ দিয়ে পরিষ্কার ২ লাইনে উত্তর শুরু করো।" },
                    keyPointsBn = points.ifEmpty { listOf("পাঠ্যবইয়ের ৪–৫টি মূল কী-ওয়ার্ড পয়েন্ট আকারে সাজিয়ে লেখো।") },
                    conclusionBn = conclusion.ifBlank { "সর্বশেষে এক লাইনে প্রশ্নের মূল সিদ্ধান্ত টেনে দাও।" },
                    secretTipsBn = tips.ifBlank { "প্রতিটি মূল পয়েন্টের সাথে ১টি কারণ ও ১টি উদাহরণ জুড়ে দিলেই উত্তর বড় ও মানসম্মত হবে।" },
                    engineSourceLabel = "🌐 অনলাইন AI (Gemini 3.8 Flash)"
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(CRAFT_TAG, "Online crafting formula timed out", e)
            Result.failure(Exception("অনলাইন AI রেসপন্স সময়সীমা (৬০ সেকেন্ড) অতিক্রম করেছে। আবার চেষ্টা করো।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(CRAFT_TAG, "Online crafting formula failed", e)
            Result.failure(Exception("অনলাইন AI চালু করা যায়নি: ${e.localizedMessage ?: "ইন্টারনেট সংযোগ যাচাই করো।"}"))
        }
    }

    private fun generateFormulaOffline(
        subject: WbbseSubject,
        question: String,
        ragContext: String,
        ggufState: GgufManagerState,
        llamaConfig: LlamaInferenceConfig
    ): Result<CraftingFormulaResult> {
        val loadedMeta = ggufState.activeMetadata
        if (ggufState.status != GgufModelStatus.READY_LOADED || loadedMeta == null) {
            return Result.failure(
                IllegalStateException(
                    "অফলাইন .gguf মডেল এখনো লোড করা নেই। 'মডেল হাব' থেকে Llama .gguf ফাইল লোড করো অথবা উপরে 'অনলাইন AI' বেছে নাও।"
                )
            )
        }

        val userPrompt = """
            বিষয়: ${subject.bengaliName} (WBBSE ক্লাস ১০)।
            প্রশ্ন: $question
            নিচের ৪টি শিরোনাম দিয়ে সহজ বাংলায় বানিয়ে লেখার কৌশল দাও:
            ১) সূচনা:
            ২) মূল পয়েন্টসমূহ ও কী-ওয়ার্ড: (৪-৫টি পয়েন্ট '-' দিয়ে লেখো)
            ৩) উপসংহার:
            ৪) বানিয়ে লেখার গোপন টিপস:
        """.trimIndent()

        val llamaPrompt = LlamaNativeBridge.buildLlama32Prompt(
            userQuery = userPrompt,
            subject = subject,
            ragContext = ragContext
        )

        val nativeText = LlamaNativeBridge.generateNativeIfLoaded(llamaPrompt, llamaConfig)
        if (nativeText.isNullOrBlank()) {
            return Result.failure(
                IllegalStateException(
                    if (!LlamaNativeBridge.isNativeRuntimeAvailable) {
                        "এই বিল্ডে লোকাল C++ Llama ইঞ্জিন (libllama_jni.so) যুক্ত নেই। GitHub Actions-এর 64-bit APK ব্যবহার করো অথবা উপরে 'অনলাইন AI' চালু করো।"
                    } else {
                        "অফলাইন Llama মডেল উত্তর তৈরি করতে পারেনি। মডেল রিলোড করে আবার চেষ্টা করো।"
                    }
                )
            )
        }

        val parsed = parseOfflineFormulaOutput(
            rawText = MathUnicodeFormatter.format(nativeText),
            subject = subject,
            question = question,
            modelName = loadedMeta.fileName
        )
        return Result.success(parsed)
    }

    // ==================== Tab 1 Action 2: Handwritten Answer Photo Check ====================

    suspend fun evaluateHandwrittenAnswerPhoto(
        engine: CraftingAiEngine,
        subject: WbbseSubject,
        question: String,
        bitmap: Bitmap,
        ggufState: GgufManagerState,
        llamaConfig: LlamaInferenceConfig
    ): Result<CraftingPhotoCheckResult> = withContext(Dispatchers.IO) {
        val cleanQuestion = question.trim()

        if (engine == CraftingAiEngine.OFFLINE) {
            val loadedMeta = ggufState.activeMetadata
            if (ggufState.status != GgufModelStatus.READY_LOADED || loadedMeta == null) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "অফলাইন .gguf মডেল লোড নেই এবং হাতে লেখা ছবির অক্ষর পড়ার জন্য ভিশন AI প্রয়োজন। উপরে 'অনলাইন AI (দ্রুত ও বিস্তারিত)' বেছে নিয়ে ছবি যাচাই করো।"
                    )
                )
            }
            return@withContext Result.failure(
                IllegalStateException(
                    "লোকাল অফলাইন Llama টেক্সট মডেল হাতে লেখা ছবির ছবি-বিশ্লেষণ (Vision OCR) করতে পারে না। খাতার ছবি নিখুঁতভাবে যাচাই করতে উপরে 'অনলাইন AI (দ্রুত ও বিস্তারিত)' নির্বাচন করো।"
                )
            )
        }

        try {
            val response = withTimeout(CRAFT_TIMEOUT_MS) {
                val prompt = """
                    You are a strict, encouraging WBBSE (West Bengal Board of Secondary Education, Madhyamik Class 10) Answer Sheet Checker inside "ক্রাফটিং (Crafting)".
                    Carefully read the student's handwritten answer in the attached image and evaluate it out of 5 marks.

                    - Subject: ${subject.bengaliName} (${subject.englishName})
                    - Question (if provided by student; otherwise detect from image): ${cleanQuestion.ifBlank { "Detect directly from the handwritten image" }}

                    Respond strictly in JSON matching the schema:
                    1. accuracyPercent: integer 0-100 reflecting conceptual and WBBSE board accuracy.
                    2. estimatedMarks: double 0.0-5.0 in 0.5 steps (e.g., 4.0, 3.5, 4.5).
                    3. strengthsBn: 2-4 clear Bengali bullet points listing "কী কী ঠিক হয়েছে" (good points, accurate keywords, neat presentation).
                    4. correctionsAndMissingBn: 2-4 clear Bengali bullet points listing "কী কী ভুল হয়েছে বা কী বাদ পড়েছে" (spelling errors, missing WBBSE keywords/dates/units/diagrams, weak intro or conclusion).
                    Use clean Unicode symbols (², ³, ₂, ₄, ×, ÷, √, π, Δ) instead of LaTeX.
                """.trimIndent()

                photoCheckModel.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    }
                )
            }

            val raw = response.text?.trim().orEmpty()
            if (raw.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("অনলাইন AI ছবির মূল্যায়ন ফিরিয়ে দেয়নি। আরও পরিষ্কার ছবি তুলে চেষ্টা করো।")
                )
            }

            val json = JSONObject(raw)
            val accuracy = json.optInt("accuracyPercent", 70).coerceIn(0, 100)
            val rawMarks = json.optDouble("estimatedMarks", (accuracy / 20.0))
            val marks = ((rawMarks * 2.0).roundToInt() / 2.0).coerceIn(0.0, 5.0)
            val strengths = json.optJSONArray("strengthsBn").toCleanList()
                .map { MathUnicodeFormatter.format(it) }
                .ifEmpty { listOf("উত্তরটি নিজের ভাষায় গুছিয়ে লেখার চেষ্টা প্রশংসনীয়।") }
            val missing = json.optJSONArray("correctionsAndMissingBn").toCleanList()
                .map { MathUnicodeFormatter.format(it) }
                .ifEmpty { listOf("আরও ২–৩টি পাঠ্যবইয়ের মূল কী-ওয়ার্ড ও স্পষ্ট উপসংহার যুক্ত করলে পূর্ণ নম্বর পাবে।") }

            val headline = "সঠিকতা: ${toBnDigits(accuracy.toString())}% | সম্ভাব্য নম্বর: ${formatBnMarks(marks)}/৫"

            Result.success(
                CraftingPhotoCheckResult(
                    subject = subject,
                    question = cleanQuestion.ifBlank { "${subject.bengaliName} হাতে লেখা উত্তর" },
                    accuracyPercent = accuracy,
                    estimatedMarks = marks,
                    maxMarks = 5,
                    scoreHeadlineBn = headline,
                    strengthsBn = strengths,
                    correctionsAndMissingBn = missing,
                    engineSourceLabel = "🌐 অনলাইন ভিশন AI (Gemini 3.8 Flash)"
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(CRAFT_TAG, "Online photo check timed out", e)
            Result.failure(Exception("ছবি যাচাইয়ের সময়সীমা (৬০ সেকেন্ড) অতিক্রম করেছে। আবার চেষ্টা করো।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(CRAFT_TAG, "Online photo check failed", e)
            Result.failure(Exception("খাতার ছবি যাচাই করা যায়নি: ${e.localizedMessage ?: "ইন্টারনেট সংযোগ যাচাই করো।"}"))
        }
    }

    // ==================== Tab 2: All-in-One Master Answer Merger ====================

    suspend fun generateAllInOneMasterAnswer(
        engine: CraftingAiEngine,
        subject: WbbseSubject,
        chapterName: String,
        questions: List<String>,
        masterNotes: List<MasterDataEntity>,
        ggufState: GgufManagerState,
        llamaConfig: LlamaInferenceConfig
    ): Result<CraftingMasterAnswerResult> = withContext(Dispatchers.IO) {
        val cleanQuestions = questions.map { it.trim() }.filter { it.isNotBlank() }
        if (cleanQuestions.size < 2) {
            return@withContext Result.failure(
                IllegalArgumentException("অল-ইন-ওয়ান মাস্টার উত্তর তৈরি করতে কমপক্ষে ২টি প্রশ্ন লেখো (সর্বোচ্চ ৪টি)।")
            )
        }

        val cleanChapter = chapterName.trim()
        val combinedQuery = (listOf(cleanChapter) + cleanQuestions).joinToString(" ")
        val ragContext = retrieveRelevantContext(subject, combinedQuery, masterNotes)

        when (engine) {
            CraftingAiEngine.ONLINE -> generateMasterAnswerOnline(
                subject = subject,
                chapterName = cleanChapter,
                questions = cleanQuestions,
                ragContext = ragContext
            )

            CraftingAiEngine.OFFLINE -> generateMasterAnswerOffline(
                subject = subject,
                chapterName = cleanChapter,
                questions = cleanQuestions,
                ragContext = ragContext,
                ggufState = ggufState,
                llamaConfig = llamaConfig
            )
        }
    }

    private suspend fun generateMasterAnswerOnline(
        subject: WbbseSubject,
        chapterName: String,
        questions: List<String>,
        ragContext: String
    ): Result<CraftingMasterAnswerResult> {
        return try {
            val numberedQs = questions.mapIndexed { idx, q -> "প্রশ্ন ${idx + 1}: $q" }.joinToString("\n")
            val response = withTimeout(CRAFT_TIMEOUT_MS) {
                val prompt = """
                    You are a legendary WBBSE (West Bengal Board of Secondary Education, Madhyamik Class 10) Master Note Synthesizer.
                    The student wants to memorize ONE unified, high-scoring 5-mark/8-mark WBBSE Master Answer in Bengali that seamlessly covers ALL of the following related questions:
                    - Subject: ${subject.bengaliName} (${subject.englishName})
                    - Chapter: ${chapterName.ifBlank { "General WBBSE Class 10 Chapter" }}
                    - Questions to Merge:
                    $numberedQs
                    - Reference Syllabus Context: ${ragContext.ifBlank { "Use authentic WBBSE Class 10 Madhyamik textbook facts, dates, and keywords." }}

                    Respond strictly in JSON matching the schema:
                    1. titleBn: An attractive Bengali Master Answer title covering the unified theme.
                    2. sections: 4 to 6 clearly structured subheadings (`headingBn` + rich board-ready `bodyBn` in Bengali) starting with "সূচনা (Introduction)" and ending with "উপসংহার (Conclusion)", seamlessly integrating every point needed across all entered questions.
                    3. examHallGuideBn: Exactly ${questions.size} crisp Bengali mapping items ("প্রশ্ন ১ এলে..." .. "প্রশ্ন ${questions.size} এলে...") telling the student EXACTLY which subheadings/paragraphs from the Master Answer to write and what 1 opening line to tweak in the exam hall!
                    Use clean Unicode symbols (², ³, ₂, ₄, ×, ÷, √, π, Δ) instead of LaTeX.
                """.trimIndent()

                masterAnswerModel.generateContent(content { text(prompt) })
            }

            val raw = response.text?.trim().orEmpty()
            if (raw.isBlank()) {
                return Result.failure(IllegalStateException("অনলাইন AI মাস্টার উত্তর তৈরি করতে পারেনি। আবার চেষ্টা করো।"))
            }

            val json = JSONObject(raw)
            val title = MathUnicodeFormatter.format(
                json.optString("titleBn").trim().ifBlank { "${subject.bengaliName} — অল-ইন-ওয়ান মাস্টার উত্তর" }
            )
            val sections = mutableListOf<CraftingMasterSection>()
            val secArr = json.optJSONArray("sections")
            if (secArr != null) {
                for (i in 0 until secArr.length()) {
                    val obj = secArr.optJSONObject(i) ?: continue
                    val h = MathUnicodeFormatter.format(obj.optString("headingBn").trim())
                    val b = MathUnicodeFormatter.format(obj.optString("bodyBn").trim())
                    if (h.isNotBlank() && b.isNotBlank()) {
                        sections.add(CraftingMasterSection(headingBn = h, bodyBn = b))
                    }
                }
            }
            val guide = json.optJSONArray("examHallGuideBn").toCleanList()
                .map { MathUnicodeFormatter.format(it) }
                .ifEmpty {
                    questions.mapIndexed { idx, q ->
                        "প্রশ্ন ${toBnDigits((idx + 1).toString())} (\"${q.take(45)}\") এলে উপরের সূচনা, সংশ্লিষ্ট মূল প্যারাগ্রাফ ও উপসংহার সাজিয়ে লেখো।"
                    }
                }

            if (sections.isEmpty()) {
                return Result.failure(IllegalStateException("মাস্টার উত্তরের প্যারাগ্রাফ পাওয়া যায়নি। আবার চেষ্টা করো।"))
            }

            Result.success(
                CraftingMasterAnswerResult(
                    subject = subject,
                    chapterName = chapterName.ifBlank { subject.bengaliName },
                    mergedQuestions = questions,
                    titleBn = title,
                    sections = sections,
                    examHallGuideBn = guide,
                    engineSourceLabel = "🌐 অনলাইন AI (Gemini 3.8 Flash)"
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(CRAFT_TAG, "Online master answer timed out", e)
            Result.failure(Exception("মাস্টার উত্তর তৈরির সময়সীমা (৬০ সেকেন্ড) অতিক্রম করেছে। আবার চেষ্টা করো।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(CRAFT_TAG, "Online master answer failed", e)
            Result.failure(Exception("অনলাইন AI মাস্টার উত্তর তৈরি করতে পারেনি: ${e.localizedMessage ?: "ইন্টারনেট সংযোগ যাচাই করো।"}"))
        }
    }

    private fun generateMasterAnswerOffline(
        subject: WbbseSubject,
        chapterName: String,
        questions: List<String>,
        ragContext: String,
        ggufState: GgufManagerState,
        llamaConfig: LlamaInferenceConfig
    ): Result<CraftingMasterAnswerResult> {
        val loadedMeta = ggufState.activeMetadata
        if (ggufState.status != GgufModelStatus.READY_LOADED || loadedMeta == null) {
            return Result.failure(
                IllegalStateException(
                    "অফলাইন .gguf মডেল এখনো লোড করা নেই। 'মডেল হাব' থেকে Llama .gguf ফাইল লোড করো অথবা উপরে 'অনলাইন AI' বেছে নাও।"
                )
            )
        }

        val numberedQs = questions.mapIndexed { idx, q -> "প্রশ্ন ${idx + 1}: $q" }.joinToString("\n")
        val userPrompt = """
            বিষয়: ${subject.bengaliName}, অধ্যায়: ${chapterName.ifBlank { "মাধ্যমিক সিলেবাস" }}।
            নিচের ${questions.size}টি বড় প্রশ্ন মিলিয়ে একটি মাত্র অল-ইন-ওয়ান মাস্টার উত্তর বাংলায় লেখো (স্পষ্ট উপশিরোনামসহ) এবং শেষে "পরীক্ষার হলে কোন প্রশ্ন এলে কোন প্যারাগ্রাফ লিখবে" নির্দেশিকা দাও:
            $numberedQs
        """.trimIndent()

        val llamaPrompt = LlamaNativeBridge.buildLlama32Prompt(
            userQuery = userPrompt,
            subject = subject,
            ragContext = ragContext
        )

        val nativeText = LlamaNativeBridge.generateNativeIfLoaded(llamaPrompt, llamaConfig)
        if (nativeText.isNullOrBlank()) {
            return Result.failure(
                IllegalStateException(
                    if (!LlamaNativeBridge.isNativeRuntimeAvailable) {
                        "এই বিল্ডে লোকাল C++ Llama ইঞ্জিন (libllama_jni.so) যুক্ত নেই। GitHub Actions-এর 64-bit APK ব্যবহার করো অথবা উপরে 'অনলাইন AI' চালু করো।"
                    } else {
                        "অফলাইন Llama মডেল মাস্টার উত্তর তৈরি করতে পারেনি। আবার চেষ্টা করো।"
                    }
                )
            )
        }

        val parsed = parseOfflineMasterAnswerOutput(
            rawText = MathUnicodeFormatter.format(nativeText),
            subject = subject,
            chapterName = chapterName,
            questions = questions,
            modelName = loadedMeta.fileName
        )
        return Result.success(parsed)
    }

    // ==================== Parsing & RAG Helpers ====================

    private fun retrieveRelevantContext(
        subject: WbbseSubject,
        query: String,
        masterNotes: List<MasterDataEntity>
    ): String {
        val tokens = query
            .lowercase()
            .split(Regex("[\\s,।.;:!?()\\[\\]-]+"))
            .filter { it.length >= 2 }
            .distinct()

        val subjectNotes = masterNotes.filter { it.subjectId == subject.id }
        if (subjectNotes.isEmpty()) return ""

        val ranked = subjectNotes.sortedByDescending { note ->
            val hay = "${note.chapterName} ${note.topicTitle} ${note.keywords} ${note.content}".lowercase()
            tokens.count { hay.contains(it) }
        }.take(3)

        return ranked.joinToString("\n") { note ->
            "• ${note.chapterName} — ${note.topicTitle}: ${note.content.take(220)}"
        }.take(750)
    }

    private fun parseOfflineFormulaOutput(
        rawText: String,
        subject: WbbseSubject,
        question: String,
        modelName: String
    ): CraftingFormulaResult {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        var section = 0
        val intro = StringBuilder()
        val points = mutableListOf<String>()
        val conclusion = StringBuilder()
        val tips = StringBuilder()

        for (line in lines) {
            val lower = line.lowercase()
            when {
                line.contains("সূচনা") || lower.contains("introduction") -> {
                    section = 1
                    val after = line.substringAfter(":", "").trim()
                    if (after.isNotBlank()) intro.append(after).append(' ')
                }
                line.contains("মূল পয়েন্ট") || line.contains("কী-ওয়ার্ড") || lower.contains("key point") -> {
                    section = 2
                }
                line.contains("উপসংহার") || lower.contains("conclusion") -> {
                    section = 3
                    val after = line.substringAfter(":", "").trim()
                    if (after.isNotBlank()) conclusion.append(after).append(' ')
                }
                line.contains("গোপন টিপস") || line.contains("বানিয়ে লেখার") || lower.contains("tip") -> {
                    section = 4
                    val after = line.substringAfter(":", "").trim()
                    if (after.isNotBlank()) tips.append(after).append(' ')
                }
                else -> {
                    val cleaned = line.trimStart('-', '*', '•', ' ').trim()
                    if (cleaned.isNotBlank()) {
                        when (section) {
                            1 -> intro.append(cleaned).append(' ')
                            2 -> points.add(cleaned)
                            3 -> conclusion.append(cleaned).append(' ')
                            4 -> tips.append(cleaned).append(' ')
                            else -> points.add(cleaned)
                        }
                    }
                }
            }
        }

        return CraftingFormulaResult(
            subject = subject,
            question = question,
            introHookBn = intro.toString().trim().ifBlank { lines.firstOrNull() ?: rawText.take(200) },
            keyPointsBn = points.take(6).ifEmpty { lines.drop(1).take(4).ifEmpty { listOf(rawText) } },
            conclusionBn = conclusion.toString().trim().ifBlank {
                "সর্বশেষে মূল বক্তব্য এক লাইনে গুছিয়ে উপসংহার টেনে দাও।"
            },
            secretTipsBn = tips.toString().trim().ifBlank {
                "প্রতিটি পয়েন্টের নিচে ১টি উদাহরণ ও মূল কী-ওয়ার্ড আন্ডারলাইন করে লিখলে নম্বর বাড়ে।"
            },
            engineSourceLabel = "⚡ অফলাইন Llama ($modelName)"
        )
    }

    private fun parseOfflineMasterAnswerOutput(
        rawText: String,
        subject: WbbseSubject,
        chapterName: String,
        questions: List<String>,
        modelName: String
    ): CraftingMasterAnswerResult {
        val blocks = rawText.split(Regex("\n\\s*\n")).map { it.trim() }.filter { it.isNotBlank() }
        val sections = mutableListOf<CraftingMasterSection>()
        val guide = mutableListOf<String>()

        blocks.forEachIndexed { idx, block ->
            val lines = block.lines().map { it.trim() }.filter { it.isNotBlank() }
            val first = lines.firstOrNull().orEmpty()
            if (first.contains("পরীক্ষার হলে") || first.contains("কোন প্রশ্ন এলে")) {
                lines.drop(1).forEach { guide.add(it.trimStart('-', '*', '•', ' ')) }
            } else {
                val heading = first.trimStart('#', '*', ' ').trimEnd('*', ':')
                    .ifBlank { "অংশ ${toBnDigits((idx + 1).toString())}" }
                val body = if (lines.size > 1) lines.drop(1).joinToString("\n") else block
                sections.add(CraftingMasterSection(headingBn = heading, bodyBn = body))
            }
        }

        val finalSections = sections.ifEmpty {
            listOf(CraftingMasterSection(headingBn = "সমন্বিত মাস্টার উত্তর", bodyBn = rawText))
        }
        val finalGuide = guide.ifEmpty {
            questions.mapIndexed { idx, q ->
                "প্রশ্ন ${toBnDigits((idx + 1).toString())} (\"${q.take(44)}\") এলে উপরের সূচনা, মূল অংশ ও উপসংহার মিলিয়ে লেখো।"
            }
        }

        return CraftingMasterAnswerResult(
            subject = subject,
            chapterName = chapterName.ifBlank { subject.bengaliName },
            mergedQuestions = questions,
            titleBn = "${subject.bengaliName} — অল-ইন-ওয়ান মাস্টার উত্তর",
            sections = finalSections,
            examHallGuideBn = finalGuide,
            engineSourceLabel = "⚡ অফলাইন Llama ($modelName)"
        )
    }

    private fun JSONArray?.toCleanList(): List<String> {
        if (this == null) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until length()) {
            val s = optString(i).trim()
            if (s.isNotBlank()) out.add(s)
        }
        return out
    }

    private fun formatBnMarks(value: Double): String {
        val formatted = if (value % 1.0 == 0.0) value.toInt().toString() else String.format("%.1f", value)
        return toBnDigits(formatted)
    }

    private fun toBnDigits(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            sb.append(
                when (ch) {
                    '0' -> '০'
                    '1' -> '১'
                    '2' -> '২'
                    '3' -> '৩'
                    '4' -> '৪'
                    '5' -> '৫'
                    '6' -> '৬'
                    '7' -> '৭'
                    '8' -> '৮'
                    '9' -> '৯'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }
}
