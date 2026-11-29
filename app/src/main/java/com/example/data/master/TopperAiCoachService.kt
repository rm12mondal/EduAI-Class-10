package com.example.data.master

import android.graphics.Bitmap
import android.util.Log
import com.example.model.BoardExaminerResult
import com.example.model.BoardRubricCriterion
import com.example.model.FeynmanEvaluationResult
import com.example.model.InferenceMode
import com.example.model.WbbseSubject
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

private const val COACH_TAG = "TopperAiCoachService"
private const val COACH_MODEL_NAME = "gemini-3.8-flash"
private const val COACH_TIMEOUT_MS = 50_000L

/**
 * Lightweight Firebase AI Logic + Offline WBBSE Engine powering:
 * 1) Feynman Mode ("AI-কে পড়া বোঝাও") — grades clarity (0–100%) and highlights missing WBBSE board-exam points in Bengali.
 * 2) Board Examiner Mode ("লিখিত খাতা চেকার") — grades handwritten answer photos strictly using WBBSE marking rubrics.
 */
class TopperAiCoachService {

    private val feynmanSchema = Schema.obj(
        properties = mapOf(
            "clarityPercent" to Schema.integer("Student explanation clarity score from 0 to 100"),
            "verdictBn" to Schema.string("Encouraging 1-line Bengali verdict on the explanation"),
            "strongPointsBn" to Schema.array(
                items = Schema.string("Concept point the student explained well in Bengali")
            ),
            "missingBoardPointsBn" to Schema.array(
                items = Schema.string("Specific WBBSE Class 10 board-exam keyword, formula, date, or point missing from the explanation in Bengali")
            ),
            "fullMarksTipBn" to Schema.string("1 concise Bengali tip to score full marks in Madhyamik")
        )
    )

    private val feynmanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = COACH_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = feynmanSchema
                temperature = 0.25f
            }
        )
    }

    private val examinerSchema = Schema.obj(
        properties = mapOf(
            "obtainedMarks" to Schema.double("Strict WBBSE score between 0 and maxMarks in 0.5 increments"),
            "gradeBadgeBn" to Schema.string("Short Bengali grade badge like 'টপার মান (A+)' or 'ভালো চেষ্টা (B+)'"),
            "verdictBn" to Schema.string("1-2 line strict WBBSE board examiner verdict in Bengali"),
            "rubricBreakdown" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "labelBn" to Schema.string("WBBSE rubric criterion name in Bengali"),
                        "awarded" to Schema.double("Marks awarded for this criterion"),
                        "max" to Schema.double("Max marks for this criterion"),
                        "noteBn" to Schema.string("Brief Bengali justification")
                    )
                )
            ),
            "strengthsBn" to Schema.array(
                items = Schema.string("Specific strong points seen in the handwritten answer in Bengali")
            ),
            "deductionsBn" to Schema.array(
                items = Schema.string("Exact reason why marks were deducted (spelling, missing unit, diagram, formula, keyword) in Bengali")
            ),
            "fullMarksTipsBn" to Schema.array(
                items = Schema.string("Exact actionable tip in Bengali to get full marks in WBBSE Madhyamik")
            )
        )
    )

    private val examinerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = COACH_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = examinerSchema
                temperature = 0.2f
            }
        )
    }

    // ==================== 1. Feynman Mode ("AI-কে পড়া বোঝাও") ====================

    suspend fun evaluateFeynmanExplanation(
        subject: WbbseSubject,
        topicTitle: String,
        studentExplanation: String,
        referenceSummary: String,
        inferenceMode: InferenceMode
    ): FeynmanEvaluationResult = withContext(Dispatchers.IO) {
        val cleanTopic = topicTitle.trim().ifBlank { subject.bengaliName }
        val cleanExp = studentExplanation.trim()

        if (inferenceMode == InferenceMode.ONLINE) {
            val online = runCatching {
                withTimeout(COACH_TIMEOUT_MS) {
                    val prompt = """
                        You are a strict yet encouraging WBBSE (West Bengal Board of Secondary Education, Madhyamik Class 10) Topper Coach running Feynman Mode ("AI-কে পড়া বোঝাও").
                        A Class 10 student is teaching you this topic in their own words:
                        - Subject: ${subject.bengaliName} (${subject.englishName})
                        - Topic: $cleanTopic
                        - Reference WBBSE Textbook Points (if available): ${referenceSummary.take(650).ifBlank { "Use authentic WBBSE Class 10 Madhyamik syllabus." }}
                        - Student's Explanation: "$cleanExp"

                        Grade how clearly and accurately the student explained the concept:
                        1. Assign clarityPercent (0 to 100) honestly based on conceptual clarity, accuracy, and WBBSE board completeness.
                        2. List 2-3 strongPointsBn (what the student explained accurately in simple Bengali).
                        3. List 2-4 missingBoardPointsBn (exact missing WBBSE keywords, formulas, units, dates, diagrams, or conditions needed for Madhyamik full marks, in clear Bengali).
                        4. Give 1 sharp fullMarksTipBn in Bengali.
                        Use clean Unicode symbols (², ³, ₂, ₄, ×, ÷, √, π, θ, Δ) instead of raw LaTeX.
                        Respond strictly as JSON matching the schema.
                    """.trimIndent()

                    val response = feynmanModel.generateContent(content { text(prompt) })
                    parseFeynmanJson(response.text.orEmpty())
                }
            }.onFailure { err ->
                Log.w(COACH_TAG, "Online Feynman evaluation failed, falling back to offline analyzer", err)
            }.getOrNull()

            if (online != null) return@withContext online
        }

        evaluateFeynmanOffline(
            subject = subject,
            topicTitle = cleanTopic,
            studentExplanation = cleanExp,
            referenceSummary = referenceSummary
        )
    }

    private fun parseFeynmanJson(raw: String): FeynmanEvaluationResult? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        val json = JSONObject(trimmed)
        val clarity = json.optInt("clarityPercent", -1)
        if (clarity !in 0..100) return null

        val verdict = MathUnicodeFormatter.format(
            json.optString("verdictBn").ifBlank { defaultFeynmanVerdict(clarity) }
        )
        val strong = json.optJSONArray("strongPointsBn").toCleanStringList()
            .ifEmpty { listOf("তুমি নিজের ভাষায় মূল ধারণাটি সাজিয়ে বলার চেষ্টা করেছ।") }
        val missing = json.optJSONArray("missingBoardPointsBn").toCleanStringList()
            .ifEmpty { listOf("বোর্ড পরীক্ষার জন্য মূল সূত্র, একক ও পাঠ্যবইয়ের কীওয়ার্ডগুলো স্পষ্টভাবে উল্লেখ করো।") }
        val tip = MathUnicodeFormatter.format(
            json.optString("fullMarksTipBn").ifBlank {
                "সংজ্ঞা + শর্ত/সূত্র + একটি পরিষ্কার উদাহরণ — এই ৩ ধাপে লিখলে WBBSE পরীক্ষায় পূর্ণ নম্বর নিশ্চিত।"
            }
        )
        return FeynmanEvaluationResult(
            clarityPercent = clarity,
            verdictBn = verdict,
            strongPointsBn = strong.map { MathUnicodeFormatter.format(it) },
            missingBoardPointsBn = missing.map { MathUnicodeFormatter.format(it) },
            fullMarksTipBn = tip,
            evaluatorSource = "🌐 Gemini WBBSE ফাইনম্যান কোচ"
        )
    }

    private fun evaluateFeynmanOffline(
        subject: WbbseSubject,
        topicTitle: String,
        studentExplanation: String,
        referenceSummary: String
    ): FeynmanEvaluationResult {
        val words = studentExplanation
            .split(Regex("[\\s,।.;:!?()\\[\\]]+"))
            .map { it.trim() }
            .filter { it.length >= 2 }

        val refTokens = referenceSummary
            .split(Regex("[\\s,।.;:!?()\\[\\]•]+"))
            .map { it.trim() }
            .filter { it.length >= 3 }
            .distinct()

        val lowerExp = studentExplanation.lowercase()
        val matchedTokens = refTokens.filter { token -> lowerExp.contains(token.lowercase()) }
        val missedTokens = refTokens
            .filterNot { token -> lowerExp.contains(token.lowercase()) }
            .take(4)

        val depthScore = when {
            words.size >= 45 -> 45
            words.size >= 28 -> 36
            words.size >= 15 -> 25
            words.size >= 7 -> 15
            else -> 8
        }
        val matchRatio = if (refTokens.isNotEmpty()) {
            (matchedTokens.size.toFloat() / refTokens.take(12).size.coerceAtLeast(1)).coerceIn(0f, 1f)
        } else {
            if (words.size >= 20) 0.58f else 0.35f
        }
        val structureBonus = listOf("কারণ", "যেমন", "সূত্র", "সুতরাং", "অর্থাৎ", "=", "because", "example", "formula")
            .count { lowerExp.contains(it) } * 5

        val clarity = (depthScore + (matchRatio * 45f).roundToInt() + structureBonus).coerceIn(18, 94)

        val strongPoints = buildList {
            if (words.size >= 15) {
                add("নিজের ভাষায় '$topicTitle' বিষয়টি গুছিয়ে ব্যাখ্যা করার ভালো চেষ্টা করেছ।")
            }
            if (matchedTokens.isNotEmpty()) {
                add("সঠিক বোর্ড কীওয়ার্ড ব্যবহার করেছ: ${matchedTokens.take(4).joinToString(", ")}।")
            }
            if (structureBonus > 0) {
                add("কারণ বা উদাহরণ যুক্ত করায় বোঝানোর স্বচ্ছতা বেড়েছে।")
            }
            if (isEmpty()) {
                add("টপিকটি শুরু করার চেষ্টা ভালো — এখন মূল পয়েন্টগুলো ধাপে ধাপে বাড়াও।")
            }
        }

        val missingPoints = buildList {
            if (missedTokens.isNotEmpty()) {
                add("পাঠ্যবইয়ের এই জরুরি শব্দ/তথ্যগুলো বাদ পড়েছে: ${missedTokens.joinToString(", ")}।")
            }
            when (subject) {
                WbbseSubject.PHYSICAL_SCIENCE, WbbseSubject.MATHEMATICS -> {
                    add("গাণিতিক সূত্র, শর্ত (যেমন: স্থির উষ্ণতা/ভর) এবং SI/CGS একক স্পষ্টভাবে বলো।")
                }
                WbbseSubject.LIFE_SCIENCE -> {
                    add("সঠিক বৈজ্ঞানিক পরিভাষা, অংশের নাম ও চিহ্নিত চিত্রের উল্লেখ যোগ করো।")
                }
                WbbseSubject.HISTORY, WbbseSubject.GEOGRAPHY -> {
                    add("সঠিক সাল/তারিখ, ঐতিহাসিক বা ভৌগোলিক স্থান এবং একটি উদাহরণ যুক্ত করো।")
                }
                WbbseSubject.BENGALI, WbbseSubject.ENGLISH -> {
                    add("মূল পাঠ্যের প্রসঙ্গ, লেখক/কবির নাম ও সঠিক উদ্ধৃতি উল্লেখ করলে নম্বর বাড়বে।")
                }
            }
            if (words.size < 20) {
                add("ব্যাখ্যাটি একটু সংক্ষিপ্ত হয়েছে — অন্তত ৩–৪টি পরিষ্কার পয়েন্টে বললে ধারণা ১০০% পাকা হবে।")
            }
        }

        return FeynmanEvaluationResult(
            clarityPercent = clarity,
            verdictBn = defaultFeynmanVerdict(clarity),
            strongPointsBn = strongPoints,
            missingBoardPointsBn = missingPoints,
            fullMarksTipBn = "অনলাইন মোড চালু করলে Gemini AI তোমার ব্যাখ্যার প্রতিটি লাইন WBBSE খাতার মানদণ্ডে আরও গভীরভাবে যাচাই করে দেবে।",
            evaluatorSource = "⚡ অফলাইন WBBSE ফাইনম্যান বিশ্লেষক"
        )
    }

    private fun defaultFeynmanVerdict(clarity: Int): String = when {
        clarity >= 85 -> "🌟 অসাধারণ! তুমি টপারদের মতো স্পষ্টভাবে পড়াটি বুঝিয়েছ!"
        clarity >= 65 -> "👍 দারুণ বুঝিয়েছ! আর ২–৩টি বোর্ড কীওয়ার্ড জুড়ে দিলেই ১০০% পাকা।"
        clarity >= 45 -> "📘 মূল ধারণা ঠিক আছে, তবে বোর্ড পরীক্ষার গুরুত্বপূর্ণ পয়েন্ট বাদ পড়েছে।"
        else -> "🔁 আরেকবার সহজ ভাষায় মূল সংজ্ঞা, কারণ ও উদাহরণ মিলিয়ে বোঝানোর চেষ্টা করো!"
    }

    // ==================== 2. Board Examiner Mode ("লিখিত খাতা চেকার") ====================

    suspend fun evaluateBoardExaminerPhoto(
        subject: WbbseSubject,
        questionOrTopic: String,
        maxMarks: Int,
        handwrittenBitmap: Bitmap,
        studentTypedNotes: String,
        inferenceMode: InferenceMode
    ): BoardExaminerResult = withContext(Dispatchers.IO) {
        val safeMax = maxMarks.coerceIn(1, 10)
        val cleanQuestion = questionOrTopic.trim()

        if (inferenceMode == InferenceMode.ONLINE) {
            val online = runCatching {
                withTimeout(COACH_TIMEOUT_MS) {
                    val prompt = """
                        You are a strict, veteran West Bengal Board of Secondary Education (WBBSE Madhyamik Class 10) Head Board Examiner running "লিখিত খাতা চেকার (Board Examiner Mode)".
                        Examine the attached photo of the student's handwritten answer sheet carefully.

                        Context:
                        - Subject: ${subject.bengaliName} (${subject.englishName})
                        - Question / Topic (if specified by student; otherwise read from image): ${cleanQuestion.ifBlank { "Detect directly from the handwritten sheet" }}
                        - Full Marks (পূর্ণমান): $safeMax
                        - Extra note from student: ${studentTypedNotes.ifBlank { "None" }}

                        Strict WBBSE Marking Rubric Rules:
                        1. Grade STRICTLY like a real Madhyamik examiner (in 0.5 mark steps, from 0.0 to $safeMax.0). Do NOT inflate marks if keywords, units, steps, dates, or diagrams are missing.
                        2. Break the $safeMax marks into 3 or 4 clear WBBSE rubric criteria whose max values sum to $safeMax.0 (e.g., মূল তথ্য/সংজ্ঞা, সূত্র/ধাপ/যুক্তি, চিত্র/একক/উদাহরণ, উপস্থাপনা ও বানান).
                        3. In strengthsBn, list 2-3 specific things the student got right in their handwriting/content in Bengali.
                        4. In deductionsBn, state the EXACT mistakes or missing WBBSE rubric items where marks were cut (spelling, missing unit, skipped step, missing diagram/label, incomplete conclusion) in Bengali.
                        5. In fullMarksTipsBn, give 3 crisp, actionable Bengali tips explaining EXACTLY what to add or fix to score $safeMax/$safeMax full marks.
                        Use clean Unicode math/science symbols (², ³, ₂, ₄, ×, ÷, √, π, θ, Δ) instead of raw LaTeX.
                        Respond strictly as JSON matching the schema.
                    """.trimIndent()

                    val response = examinerModel.generateContent(
                        content {
                            image(handwrittenBitmap)
                            text(prompt)
                        }
                    )
                    parseBoardExaminerJson(response.text.orEmpty(), safeMax)
                }
            }.onFailure { err ->
                Log.w(COACH_TAG, "Online Board Examiner grading failed, falling back to offline rubric", err)
            }.getOrNull()

            if (online != null) return@withContext online
        }

        buildOfflineBoardExaminerResult(
            subject = subject,
            questionOrTopic = cleanQuestion,
            maxMarks = safeMax,
            studentTypedNotes = studentTypedNotes
        )
    }

    private fun parseBoardExaminerJson(raw: String, maxMarks: Int): BoardExaminerResult? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        val json = JSONObject(trimmed)
        val rawScore = json.optDouble("obtainedMarks", -1.0)
        if (rawScore < 0.0) return null
        val clamped = ((rawScore * 2.0).roundToInt() / 2.0).coerceIn(0.0, maxMarks.toDouble())

        val breakdown = mutableListOf<BoardRubricCriterion>()
        val arr = json.optJSONArray("rubricBreakdown")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val label = obj.optString("labelBn").trim()
                val cMax = obj.optDouble("max", 1.0).coerceAtLeast(0.5)
                val cAward = obj.optDouble("awarded", 0.0).coerceIn(0.0, cMax)
                val note = obj.optString("noteBn").trim()
                if (label.isNotBlank()) {
                    breakdown.add(
                        BoardRubricCriterion(
                            labelBn = MathUnicodeFormatter.format(label),
                            awarded = (cAward * 2.0).roundToInt() / 2.0,
                            max = (cMax * 2.0).roundToInt() / 2.0,
                            noteBn = MathUnicodeFormatter.format(note.ifBlank { "WBBSE রুব্রিক মূল্যায়ন" })
                        )
                    )
                }
            }
        }

        val pct = ((clamped / maxMarks.toDouble()) * 100.0).roundToInt()
        val grade = json.optString("gradeBadgeBn").trim().ifBlank { gradeBadgeForPercent(pct) }
        val verdict = MathUnicodeFormatter.format(
            json.optString("verdictBn").trim().ifBlank {
                "WBBSE বোর্ড রুব্রিক অনুযায়ী তোমার খাতায় ${formatHalfMark(clamped)}/$maxMarks নম্বর দেওয়া হয়েছে।"
            }
        )
        val strengths = json.optJSONArray("strengthsBn").toCleanStringList()
            .ifEmpty { listOf("উত্তরটি পয়েন্ট আকারে লেখার চেষ্টা প্রশংসনীয়।") }
            .map { MathUnicodeFormatter.format(it) }
        val deductions = json.optJSONArray("deductionsBn").toCleanStringList()
            .ifEmpty { listOf("কিছু মূল বোর্ড কীওয়ার্ড ও শেষ সিদ্ধান্ত আরও স্পষ্ট হতে হবে।") }
            .map { MathUnicodeFormatter.format(it) }
        val tips = json.optJSONArray("fullMarksTipsBn").toCleanStringList()
            .ifEmpty {
                listOf(
                    "উত্তরের শুরুতে সংক্ষিপ্ত ভূমিকা ও মূল সংজ্ঞা আন্ডারলাইন করো।",
                    "সূত্র/একক/সাল বোল্ড বা আলাদা লাইনে বক্স করে দেখাও।",
                    "সম্ভব হলে পেন্সিল দিয়ে পরিষ্কার চিহ্নিত চিত্র যুক্ত করো।"
                )
            }
            .map { MathUnicodeFormatter.format(it) }

        return BoardExaminerResult(
            obtainedMarks = clamped,
            maxMarks = maxMarks,
            gradeBadgeBn = grade,
            verdictBn = verdict,
            rubricBreakdown = breakdown.ifEmpty { defaultRubricBreakdown(clamped, maxMarks) },
            strengthsBn = strengths,
            deductionsBn = deductions,
            fullMarksTipsBn = tips,
            evaluatorSource = "🌐 WBBSE বোর্ড এক্সামিনার • Gemini Vision"
        )
    }

    private fun buildOfflineBoardExaminerResult(
        subject: WbbseSubject,
        questionOrTopic: String,
        maxMarks: Int,
        studentTypedNotes: String
    ): BoardExaminerResult {
        // Offline mode cannot run cloud OCR on handwriting; provide transparent WBBSE rubric guidance
        val hasTypedNotes = studentTypedNotes.trim().length >= 20
        val estimated = if (hasTypedNotes) {
            ((maxMarks * 0.70 * 2.0).roundToInt() / 2.0).coerceIn(0.5, maxMarks.toDouble())
        } else {
            ((maxMarks * 0.60 * 2.0).roundToInt() / 2.0).coerceIn(0.5, maxMarks.toDouble())
        }

        val subjectSpecificTip = when (subject) {
            WbbseSubject.PHYSICAL_SCIENCE -> "সমীকরণে তীরচিহ্ন (→), ভৌত অবস্থা এবং অঙ্কের শেষে সঠিক SI/CGS একক অবশ্যই লেখো।"
            WbbseSubject.LIFE_SCIENCE -> "পেন্সিলে পরিষ্কার চিহ্নিত চিত্র এঁকে ডানদিকে সমান্তরাল তীর দিয়ে অন্তত ৪টি অংশ চিহ্নিত করো।"
            WbbseSubject.MATHEMATICS -> "প্রদত্ত তথ্য, ব্যবহৃত সূত্র ও প্রতিটি সমীকরণের ধাপ স্পষ্ট করে শেষে 'উত্তর:' বক্স করে লেখো।"
            WbbseSubject.HISTORY -> "প্রতিটি পয়েন্টের উপশিরোনাম আন্ডারলাইন করো এবং সঠিক সাল, ব্যক্তি ও স্থানের নাম উল্লেখ করো।"
            WbbseSubject.GEOGRAPHY -> "বৈশিষ্ট্য পয়েন্ট করে লেখো ও পাশে ছোট স্কেচ-ডায়াগ্রাম বা ভারতের মানচিত্রের অংশ এঁকে দাও।"
            WbbseSubject.BENGALI, WbbseSubject.ENGLISH -> "উৎস/লেখক-কবির নাম উল্লেখ করে বানান নির্ভুল রাখো এবং শব্দসীমা বজায় রাখো।"
        }

        return BoardExaminerResult(
            obtainedMarks = estimated,
            maxMarks = maxMarks,
            gradeBadgeBn = "অফলাইন রুব্রিক প্রিভিউ",
            verdictBn = "হাতের লেখার ছবিটি সংরক্ষিত হয়েছে! অফলাইন মোডে খাতার অক্ষর পড়া সম্ভব নয় — নিখুঁত WBBSE বোর্ড মার্কিং পেতে উপরের সুইচ থেকে 'অনলাইন মোড' চালু করে আবার চেক করো।",
            rubricBreakdown = defaultRubricBreakdown(estimated, maxMarks),
            strengthsBn = listOf(
                "খাতার পরিষ্কার ছবি আপলোড করেছ${if (questionOrTopic.isNotBlank()) " ($questionOrTopic)" else ""}।",
                "নিজে লিখে অনুশীলন করাই মাধ্যমিকে ৯৫%+ পাওয়ার সেরা অভ্যাস।"
            ),
            deductionsBn = listOf(
                "অফলাইন মোডে ছবি OCR/হাতের লেখা যাচাই বন্ধ থাকে — অনলাইন মোডে Gemini Vision প্রতিটি লাইন ও বানান চেক করে সঠিক নম্বর দেবে।"
            ),
            fullMarksTipsBn = listOf(
                subjectSpecificTip,
                "WBBSE ${maxMarks} নম্বরের উত্তরে অন্তত ${if (maxMarks >= 5) "৫টি" else "${maxMarks}টি"} স্পষ্ট পয়েন্ট ও মূল কীওয়ার্ড আন্ডারলাইন করো।",
                "খাতার মার্জিন ও প্রশ্ন নম্বর স্পষ্ট রাখো এবং শেষে ২ লাইনের উপসংহার দাও।"
            ),
            evaluatorSource = "⚡ অফলাইন WBBSE রুব্রিক গাইড"
        )
    }

    private fun defaultRubricBreakdown(obtained: Double, maxMarks: Int): List<BoardRubricCriterion> {
        val m1 = ((maxMarks * 0.40) * 2.0).roundToInt() / 2.0
        val m2 = ((maxMarks * 0.35) * 2.0).roundToInt() / 2.0
        val m3 = (maxMarks - m1 - m2).coerceAtLeast(0.5)
        val ratio = (obtained / maxMarks.toDouble()).coerceIn(0.0, 1.0)
        return listOf(
            BoardRubricCriterion("মূল তথ্য ও সংজ্ঞা", ((m1 * ratio * 2.0).roundToInt() / 2.0).coerceAtMost(m1), m1, "পাঠ্যবই-সম্মত মূল ধারণা"),
            BoardRubricCriterion("যুক্তি, সূত্র ও পয়েন্ট", ((m2 * ratio * 2.0).roundToInt() / 2.0).coerceAtMost(m2), m2, "ধাপে ধাপে ব্যাখ্যা ও কীওয়ার্ড"),
            BoardRubricCriterion("উপস্থাপনা, একক ও চিত্র", ((m3 * ratio * 2.0).roundToInt() / 2.0).coerceAtMost(m3), m3, "পরিচ্ছন্নতা ও বোর্ড ফরম্যাট")
        )
    }

    private fun gradeBadgeForPercent(pct: Int): String = when {
        pct >= 90 -> "🏆 টপার মান (AA)"
        pct >= 80 -> "🌟 দারুণ উত্তর (A+)"
        pct >= 65 -> "👍 ভালো মান (A)"
        pct >= 50 -> "📘 উন্নতির সুযোগ (B+)"
        else -> "🔴 পুনরায় অনুশীলন প্রয়োজন"
    }

    private fun JSONArray?.toCleanStringList(): List<String> {
        if (this == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until length()) {
            val s = optString(i).trim()
            if (s.isNotBlank()) list.add(s)
        }
        return list
    }

    companion object {
        fun formatHalfMark(value: Double): String {
            return if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
        }
    }
}
