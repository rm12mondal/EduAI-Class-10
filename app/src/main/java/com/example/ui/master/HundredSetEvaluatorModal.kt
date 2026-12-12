package com.example.ui.master

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.exam.ExamVaultManager
import com.example.data.master.MathUnicodeFormatter
import com.example.data.media.NotebookImageHelper
import com.example.model.ExamVaultQuestionItem
import com.example.model.WbbseSubject
import com.example.ui.theme.CoralRedVvi
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.WarmAmberQuiz
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

data class HundredAnswerEvalResult(
    val readinessPercent: Int,
    val obtainedMarks: Double,
    val maxMarks: Int,
    val verdictBn: String,
    val strongPointsBn: List<String>,
    val missingBoardPointsBn: List<String>,
    val modelUpgradeBn: String,
    val sourceLabel: String
)

object HundredSetAiEngine {
    suspend fun generateMoreQuestions(
        subject: WbbseSubject,
        chapterTitle: String
    ): Pair<List<HundredQBankItem>, String> = withContext(Dispatchers.IO) {
        if (OnlineApiKeyStore.hasActiveApiKey()) {
            val onlineList = runCatching {
                withTimeout(40_000L) {
                    val prompt = """
                        Generate 3 authentic, high-probability WBBSE Class 10 Madhyamik exam questions with crisp 100/100 model answers in Bengali (or English if Subject is ইংরেজি):
                        - Subject: ${subject.bengaliName} (${subject.englishName})
                        - Chapter: $chapterTitle
                        Include one 5-mark (or 10-mark for English writing), one 3-mark, and one 2-mark/1-mark question.
                        Respond strictly as a valid JSON object:
                        {
                          "questions": [
                            {"mark": 5, "question": "...", "answer": "..."},
                            {"mark": 3, "question": "...", "answer": "..."},
                            {"mark": 2, "question": "...", "answer": "..."}
                          ]
                        }
                    """.trimIndent()
                    val rawJson = MultiProviderOnlineAiClient.generateJsonObject(
                        userPrompt = prompt,
                        roleInstruction = "You are a WBBSE Class 10 Madhyamik question setter.",
                        temperature = 0.35,
                        maxTokens = 2048
                    )
                    val arr = JSONObject(rawJson).optJSONArray("questions") ?: JSONArray()
                    buildList {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val q = obj.optString("question").trim()
                            val a = obj.optString("answer").trim()
                            val m = obj.optInt("mark", 3).coerceIn(1, 10)
                            if (q.isNotBlank() && a.isNotBlank()) {
                                add(HundredQBankItem(m, MathUnicodeFormatter.format(q), MathUnicodeFormatter.format(a)))
                            }
                        }
                    }
                }
            }.getOrNull()

            if (!onlineList.isNullOrEmpty()) {
                return@withContext onlineList to "🌐 ${MultiProviderOnlineAiClient.activeProviderLabel()} থেকে নতুন ${onlineList.size}টি ১০০/১০০ প্রশ্ন যোগ হয়েছে!"
            }
        }

        val offlineExtra = listOf(
            HundredQBankItem(
                5,
                "[$chapterTitle] বোর্ড স্পেশাল: মাধ্যমিকে সম্পূর্ণ ৫ নম্বর পাওয়ার উপযোগী পয়েন্টভিত্তিক বিশ্লেষণধর্মী প্রশ্ন লেখো ও ব্যাখ্যা করো।",
                "উৎস/ভূমিকা + ৪টি মূল পয়েন্ট + প্রাসঙ্গিক উদাহরণ/চিত্র + উপসংহার।"
            ),
            HundredQBankItem(
                3,
                "[$chapterTitle] ৩ নম্বরের VVI প্রশ্ন: এই অধ্যায়ের মূল কারণ, নীতি বা পার্থক্যগুলি লেখো।",
                "কমপক্ষে ৩টি স্পষ্ট ও পাঠ্যবই-সম্মত পয়েন্ট আন্ডারলাইন করে লিখবে।"
            ),
            HundredQBankItem(
                2,
                "[$chapterTitle] ২ নম্বরের শর্ট প্রশ্ন: মূল সংজ্ঞা, শর্ত বা লেখক/সালের নামসহ ২ বাক্যে উত্তর দাও।",
                "অতিরিক্ত কথা না বাড়িয়ে সঠিক কীওয়ার্ড ও একক/সাল উল্লেখ করবে।"
            )
        )
        offlineExtra to "⚡ অফলাইন WBBSE ব্যাংক থেকে '$chapterTitle'-এর নতুন ${offlineExtra.size}টি প্রশ্ন যোগ হয়েছে!"
    }

    suspend fun evaluateAnswer(
        subject: WbbseSubject,
        chapterTitle: String,
        questionText: String,
        studentAnswer: String,
        maxMarks: Int,
        attachedBitmap: Bitmap?
    ): HundredAnswerEvalResult = withContext(Dispatchers.IO) {
        val safeMax = maxMarks.coerceIn(1, 10)
        if (OnlineApiKeyStore.hasActiveApiKey()) {
            val onlineResult = runCatching {
                withTimeout(45_000L) {
                    val prompt = """
                        You are a strict WBBSE Class 10 Madhyamik 100/100 Answer Evaluator.
                        Evaluate the student's answer strictly to see if it deserves 100% full marks in the Madhyamik board exam.
                        - Subject: ${subject.bengaliName} (${subject.englishName})
                        - Chapter: $chapterTitle
                        - Question: ${questionText.ifBlank { "Chapter 100/100 Practice Answer" }}
                        - Full Marks: $safeMax
                        - Student Typed Answer: ${studentAnswer.ifBlank { "(See attached handwritten photo)" }}

                        Respond strictly as a valid JSON object:
                        {
                          "readinessPercent": 0-100 integer,
                          "obtainedMarks": 0.0 to $safeMax.0 (in 0.5 steps),
                          "verdictBn": "Crisp Bengali 1-line verdict on 100/100 readiness",
                          "strongPointsBn": ["strength 1", "strength 2"],
                          "missingBoardPointsBn": ["exact missing keyword/unit/diagram/step 1", "missing point 2"],
                          "modelUpgradeBn": "Short improved 100/100 board-perfect sample answer in Bengali (or English for English subject)"
                        }
                    """.trimIndent()
                    val jsonText = MultiProviderOnlineAiClient.generateJsonObject(
                        userPrompt = prompt,
                        roleInstruction = "You are a strict WBBSE Madhyamik 100/100 Board Examiner.",
                        images = if (attachedBitmap != null) listOf(attachedBitmap) else emptyList(),
                        temperature = 0.2,
                        maxTokens = 2048
                    )
                    val obj = JSONObject(jsonText)
                    val pct = obj.optInt("readinessPercent", 75).coerceIn(0, 100)
                    val obtained = ((obj.optDouble("obtainedMarks", safeMax * (pct / 100.0)) * 2.0).roundToInt() / 2.0)
                        .coerceIn(0.0, safeMax.toDouble())
                    val strong = obj.optJSONArray("strongPointsBn").toStringList()
                        .ifEmpty { listOf("তুমি অধ্যায়ের মূল প্রসঙ্গ স্পর্শ করার চেষ্টা করেছ।") }
                    val missing = obj.optJSONArray("missingBoardPointsBn").toStringList()
                        .ifEmpty { listOf("পূর্ণ নম্বর নিশ্চিত করতে মূল কীওয়ার্ড ও উপসংহার স্পষ্ট করো।") }
                    HundredAnswerEvalResult(
                        readinessPercent = pct,
                        obtainedMarks = obtained,
                        maxMarks = safeMax,
                        verdictBn = MathUnicodeFormatter.format(obj.optString("verdictBn").ifBlank { "১০০/১০০ বোর্ড রুব্রিক অনুযায়ী মূল্যায়ন সম্পন্ন।" }),
                        strongPointsBn = strong.map { MathUnicodeFormatter.format(it) },
                        missingBoardPointsBn = missing.map { MathUnicodeFormatter.format(it) },
                        modelUpgradeBn = MathUnicodeFormatter.format(obj.optString("modelUpgradeBn").ifBlank { "মূল সংজ্ঞা + পয়েন্ট + উদাহরণ/চিত্র যোগ করলে $safeMax/$safeMax নিশ্চিত।" }),
                        sourceLabel = "🌐 ${MultiProviderOnlineAiClient.activeProviderLabel()} • ১০০/১০০ পরীক্ষক"
                    )
                }
            }.getOrNull()

            if (onlineResult != null) return@withContext onlineResult
        }

        // Offline WBBSE 100/100 Evaluator
        val words = studentAnswer.trim().split(Regex("\\s+")).filter { it.length >= 2 }
        val wordScore = when {
            words.size >= safeMax * 12 -> 55
            words.size >= safeMax * 7 -> 42
            words.size >= safeMax * 4 -> 30
            words.isNotEmpty() -> 18
            attachedBitmap != null -> 45
            else -> 10
        }
        val structureKeywords = listOf("কারণ", "উদাহরণ", "সূত্র", "অর্থাৎ", "সুতরাং", "একক", "চিত্র", "because", "example", "therefore")
        val structureBonus = structureKeywords.count { studentAnswer.lowercase().contains(it) } * 8
        val photoBonus = if (attachedBitmap != null) 20 else 0
        val pct = (wordScore + structureBonus + photoBonus).coerceIn(22, 92)
        val obtained = ((safeMax * (pct / 100.0) * 2.0).roundToInt() / 2.0).coerceIn(0.5, safeMax.toDouble())

        HundredAnswerEvalResult(
            readinessPercent = pct,
            obtainedMarks = obtained,
            maxMarks = safeMax,
            verdictBn = when {
                pct >= 80 -> "🌟 দারুণ প্রস্তুতি! আর একটু বোর্ড-ফরম্যাট যোগ করলে ১০০/১০০ নিশ্চিত।"
                pct >= 60 -> "👍 মূল ধারণা ঠিক আছে, তবে পূর্ণ নম্বরের জন্য কিছু বোর্ড কীওয়ার্ড বাড়াতে হবে।"
                else -> "📘 উত্তরটি আরও গুছিয়ে পয়েন্ট ও উদাহরণসহ লেখার অভ্যাস করো।"
            },
            strongPointsBn = buildList {
                if (attachedBitmap != null) add("খাতায় হাতে লিখে ছবি আপলোড করে অনুশীলন করা অত্যন্ত প্রশংসনীয়।")
                if (words.size >= 15) add("'$chapterTitle' অধ্যায়ের ওপর নিজস্ব ভাষায় উত্তর লেখার চেষ্টা ভালো হয়েছে।")
                if (isEmpty()) add("অধ্যায়ভিত্তিক অনুশীলন শুরু করার জন্য ধন্যবাদ!")
            },
            missingBoardPointsBn = listOf(
                "উত্তরের শুরুতে ১ লাইনের ভূমিকা/উৎস এবং মূল কীওয়ার্ডগুলো আন্ডারলাইন করো।",
                when (subject) {
                    WbbseSubject.PHYSICAL_SCIENCE, WbbseSubject.MATHEMATICS -> "গাণিতিক সূত্র, শর্ত ও শেষে SI/CGS একক বা 'উত্তর:' বক্স উল্লেখ করো।"
                    WbbseSubject.LIFE_SCIENCE, WbbseSubject.GEOGRAPHY -> "উত্তরের পাশে পেন্সিলে পরিষ্কার চিহ্নিত চিত্র বা স্কেচ-ডায়াগ্রাম যোগ করো।"
                    WbbseSubject.HISTORY -> "সঠিক সাল, ঐতিহাসিক চরিত্রের নাম ও উপসংহার যুক্ত করো।"
                    WbbseSubject.BENGALI, WbbseSubject.ENGLISH -> "সঠিক বানান, লেখক/কবির নাম ও শব্দসীমা বজায় রাখো।"
                },
                "হাতের লেখার ছবির লাইন-বাই-লাইন OCR যাচাই করতে 'সেটিংস > মডেল' থেকে API Key সেভ করে অনলাইন চেক করো।"
            ),
            modelUpgradeBn = "১০০/১০০ ফরম্যাট: (১) সংজ্ঞা/উৎস → (২) $safeMax-টি মূল পয়েন্ট → (৩) উদাহরণ/সূত্র/চিত্র → (৪) ২ লাইনের উপসংহার।",
            sourceLabel = "⚡ অফলাইন ১০০/১০০ রুব্রিক পরীক্ষক"
        )
    }

    suspend fun chatAboutChapter(
        subject: WbbseSubject,
        chapterTitle: String,
        userQuestion: String
    ): String = withContext(Dispatchers.IO) {
        if (OnlineApiKeyStore.hasActiveApiKey()) {
            val reply = runCatching {
                withTimeout(35_000L) {
                    MultiProviderOnlineAiClient.generateText(
                        userPrompt = """
                            Subject: ${subject.bengaliName} (${subject.englishName})
                            Chapter: $chapterTitle
                            Student Question: $userQuestion
                            Answer clearly in Bengali (or English if asked in English) strictly aligned with WBBSE Class 10 Madhyamik 100/100 board marking scheme. Keep it concise, point-wise, and helpful.
                        """.trimIndent(),
                        roleInstruction = "You are a WBBSE Class 10 100/100 Chapter AI Mentor.",
                        rawUserQueryForPreFilter = userQuestion
                    )
                }
            }.getOrNull()
            if (!reply.isNullOrBlank()) return@withContext MathUnicodeFormatter.format(reply)
        }
        "🤖 অফলাইন চ্যাপ্টার মেন্টর (${subject.bengaliName} • $chapterTitle): '$userQuestion' প্রশ্নে ১০০-তে ১০০ পেতে হলে মূল সংজ্ঞা/উৎস, অন্তত ৩-৫টি পয়েন্ট আন্ডারলাইন এবং প্রাসঙ্গিক উদাহরণ বা চিত্র যুক্ত করো। (অনলাইন API Key সেট করলে গভীর উত্তর পাবে।)"
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val item = optString(i).trim()
                if (item.isNotBlank()) add(item)
            }
        }
    }
}

@Composable
fun HundredSetAnswerEvaluatorDialog(
    subject: WbbseSubject,
    chapterTitle: String,
    initialQuestion: String,
    initialMarks: Int,
    onPrepareSystemPicker: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var questionText by remember(initialQuestion) { mutableStateOf(initialQuestion) }
    var studentAnswer by remember { mutableStateOf("") }
    var selectedMarks by remember(initialMarks) { mutableStateOf(initialMarks.coerceIn(2, 10)) }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var isEvaluating by remember { mutableStateOf(false) }
    var evalResult by remember { mutableStateOf<HundredAnswerEvalResult?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = NotebookImageHelper.loadScaledBitmap(context, uri)
                if (bmp != null) {
                    attachedBitmap = bmp
                } else {
                    onShowMessage("ছবি লোড করা যায়নি। আরেকটি পরিষ্কার ছবি বেছে নাও।")
                }
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = tempCameraUri
        if (success && uri != null) {
            scope.launch {
                val bmp = NotebookImageHelper.loadScaledBitmap(context, uri)
                if (bmp != null) {
                    attachedBitmap = bmp
                }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = NotebookImageHelper.createTempCameraImageUri(context)
            tempCameraUri = uri
            onPrepareSystemPicker()
            takePictureLauncher.launch(uri)
        } else {
            onShowMessage("ক্যামেরা অনুমতি ছাড়া ছবি তোলা সম্ভব নয়। গ্যালারি থেকে ছবি বেছে নিতে পারো।")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.5.dp, EmeraldGreenProgress.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = EmeraldGreenProgress
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🎯 ১০০/১০০ যোগ্যতা ও স্কোর % পরীক্ষক",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress
                            )
                            Text(
                                text = "${subject.bengaliName} • $chapterTitle",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("hundred_eval_close_btn")
                        ) {
                            Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "পূর্ণমান নির্বাচন করো:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(2, 3, 5, 8, 10).forEach { m ->
                                FilterChip(
                                    selected = selectedMarks == m,
                                    onClick = { selectedMarks = m },
                                    label = { Text("$m", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldGreenProgress,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = questionText,
                            onValueChange = { questionText = it },
                            label = { Text("প্রশ্ন / টপিক") },
                            placeholder = { Text("যে প্রশ্নের উত্তর লিখছ সেটি লেখো (ঐচ্ছিক)...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hundred_eval_question_input"),
                            minLines = 2
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = studentAnswer,
                            onValueChange = { studentAnswer = it },
                            label = { Text("তোমার উত্তর লেখো") },
                            placeholder = { Text("এখানে তোমার উত্তর লেখো অথবা নিচে খাতার ছবি তুলে আপলোড করো...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hundred_eval_answer_input"),
                            minLines = 4
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        val uri = NotebookImageHelper.createTempCameraImageUri(context)
                                        tempCameraUri = uri
                                        onPrepareSystemPicker()
                                        takePictureLauncher.launch(uri)
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("hundred_eval_camera_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("খাতার ছবি তোলো", style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = {
                                    onPrepareSystemPicker()
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("hundred_eval_gallery_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("গ্যালারি থেকে নাও", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    if (attachedBitmap != null) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    bitmap = attachedBitmap!!.asImageBitmap(),
                                    contentDescription = "Handwritten answer preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                IconButton(
                                    onClick = { attachedBitmap = null },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(50))
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = Color.White)
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                if (studentAnswer.isBlank() && attachedBitmap == null) {
                                    onShowMessage("দয়া করে উত্তর লেখো অথবা খাতার ছবি যুক্ত করো।")
                                    return@Button
                                }
                                isEvaluating = true
                                scope.launch {
                                    val result = HundredSetAiEngine.evaluateAnswer(
                                        subject = subject,
                                        chapterTitle = chapterTitle,
                                        questionText = questionText,
                                        studentAnswer = studentAnswer,
                                        maxMarks = selectedMarks,
                                        attachedBitmap = attachedBitmap
                                    )
                                    evalResult = result
                                    isEvaluating = false
                                    saveHundredSetResultToVault(
                                        context = context,
                                        subject = subject,
                                        chapterTitle = chapterTitle,
                                        questionText = questionText.ifBlank { "$chapterTitle • ১০০/১০০ মূল্যায়ন" },
                                        studentAnswer = studentAnswer.ifBlank { "[খাতার ছবি আপলোড করা হয়েছে]" },
                                        result = result
                                    )
                                    onShowMessage("📊 ১০০/১০০ মূল্যায়ন সম্পন্ন ও পরীক্ষার ভল্টে সেভ হয়েছে!")
                                }
                            },
                            enabled = !isEvaluating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreenProgress,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("hundred_eval_submit_btn")
                        ) {
                            if (isEvaluating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("১০০/১০০ বোর্ড রুব্রিকে খাতা দেখা হচ্ছে...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("🎯 ১০০/১০০ যোগ্যতা যাচাই করো", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    evalResult?.let { res ->
                        item {
                            HundredReadinessResultCard(result = res)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HundredReadinessResultCard(result: HundredAnswerEvalResult) {
    val readinessColor = when {
        result.readinessPercent >= 80 -> EmeraldGreenProgress
        result.readinessPercent >= 60 -> WarmAmberQuiz
        else -> CoralRedVvi
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, readinessColor.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hundred_readiness_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "১০০/১০০ প্রস্তুতি কার্ড",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = readinessColor
                    )
                    Text(
                        text = result.sourceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = readinessColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${result.readinessPercent}% • ${result.obtainedMarks}/${result.maxMarks}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = readinessColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { result.readinessPercent / 100f },
                color = readinessColor,
                trackColor = readinessColor.copy(alpha = 0.18f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Text(
                text = result.verdictBn,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "✅ শক্তিশালী দিক:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldGreenProgress
            )
            result.strongPointsBn.forEach { pt ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldGreenProgress, modifier = Modifier.size(16.dp))
                    Text(pt, style = MaterialTheme.typography.bodySmall)
                }
            }

            Text(
                text = "⚠️ ১০০/১০০ পেতে যা বাদ পড়েছে:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = WarmAmberQuiz
            )
            result.missingBoardPointsBn.forEach { pt ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = WarmAmberQuiz, modifier = Modifier.size(16.dp))
                    Text(pt, style = MaterialTheme.typography.bodySmall)
                }
            }

            Surface(
                color = OnlineCobalt.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "✨ ১০০/১০০ মডেল আপগ্রেড:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnlineCobalt
                    )
                    Text(
                        text = result.modelUpgradeBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private fun saveHundredSetResultToVault(
    context: Context,
    subject: WbbseSubject,
    chapterTitle: String,
    questionText: String,
    studentAnswer: String,
    result: HundredAnswerEvalResult
) {
    val isPass = result.readinessPercent >= 75
    ExamVaultManager.saveExamRecord(
        context = context,
        examTitle = "$chapterTitle • ১০০/১০০ যাচাই",
        sourceChannel = "১০০-তে ১০০ সেট",
        subjectNameBn = subject.bengaliName,
        chapterName = chapterTitle,
        score = result.obtainedMarks.toFloat(),
        maxMarks = result.maxMarks.toFloat(),
        correctCount = if (isPass) 1 else 0,
        wrongCount = if (isPass) 0 else 1,
        questions = listOf(
            ExamVaultQuestionItem(
                questionText = questionText,
                options = emptyList(),
                userSelectedAnswer = studentAnswer,
                correctAnswer = result.modelUpgradeBn,
                isCorrect = isPass,
                explanation = "${result.verdictBn} (স্কোর: ${result.readinessPercent}%)"
            )
        )
    )
}
