package com.example.ui.iq

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.local.MasterDataEntity
import com.example.data.master.IqStudioEngine
import com.example.data.media.NotebookImageHelper
import com.example.model.IqMemorizerMode
import com.example.model.IqMentorMessage
import com.example.model.WbbseSubject
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.WarmAmberQuiz
import kotlinx.coroutines.launch

private val IqIndigoAccent = Color(0xFF4F46E5)
private val IqGoldAccent = Color(0xFFF59E0B)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IqStudioSmartReadingTab(
    subject: WbbseSubject,
    chapterFilter: String?,
    masterNotes: List<MasterDataEntity>,
    modifier: Modifier = Modifier
) {
    val sections = remember(subject, chapterFilter, masterNotes) {
        IqStudioEngine.buildSmartReadingSections(subject, chapterFilter, masterNotes)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("iq_smart_reading_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "iq_reading_banner") {
            Surface(
                color = OnlineCobalt.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, OnlineCobalt.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "📖 স্মার্ট রিডিং ও সহজ নোটস (${sections.size}টি টপিক)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnlineCobalt
                    )
                    Text(
                        text = "পাঠ্যবইয়ের মূল সারসংক্ষেপ, গুরুত্বপূর্ণ সাল/সূত্র/সংজ্ঞা এবং পরীক্ষামুখী Q&A এক নজরে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(sections, key = { it.id }) { sec ->
            var showQa by remember(sec.id) { mutableStateOf(true) }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sec.chapter,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = IqGoldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = EmeraldGreenProgress.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = sec.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenProgress,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = sec.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = sec.summaryBn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (sec.keyFactsOrFormulas.isNotEmpty()) {
                        Surface(
                            color = IqIndigoAccent.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "🔑 মূল সূত্র / সাল / সংজ্ঞা:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IqGoldAccent
                                )
                                sec.keyFactsOrFormulas.forEach { fact ->
                                    Text(
                                        text = "• $fact",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = { showQa = !showQa },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(if (showQa) "▼ টপিক Q&A লুকাও" else "▶ টপিকভিত্তিক বোর্ড Q&A দেখো")
                    }

                    if (showQa) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "প্রশ্ন: ${sec.sampleQaPrompt}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OnlineCobalt
                                )
                                Text(
                                    text = sec.sampleQaAnswer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Text(
                                    text = "💡 বোর্ড টিপ: ${sec.examTipBn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmAmberQuiz,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IqStudioMemorizerTab(
    subject: WbbseSubject,
    chapterFilter: String?,
    masterNotes: List<MasterDataEntity>,
    modifier: Modifier = Modifier
) {
    val flashcards = remember(subject, chapterFilter, masterNotes) {
        IqStudioEngine.buildActiveRecallFlashcards(subject, chapterFilter, masterNotes)
    }

    var mode by remember(subject, chapterFilter) { mutableStateOf(IqMemorizerMode.FLIP_CARDS) }
    var currentIndex by remember(subject, chapterFilter) { mutableIntStateOf(0) }
    var isFlipped by remember(subject, chapterFilter, currentIndex) { mutableStateOf(false) }
    var blankGuess by remember(subject, chapterFilter, currentIndex) { mutableStateOf("") }
    var blankCheckedCorrect by remember(subject, chapterFilter, currentIndex) { mutableStateOf<Boolean?>(null) }
    val masteredIds = remember(subject, chapterFilter) { mutableStateMapOf<String, Boolean>() }

    val safeIndex = if (flashcards.isEmpty()) 0 else currentIndex.coerceIn(0, flashcards.lastIndex)
    val card = flashcards.getOrNull(safeIndex)
    val masteredCount = flashcards.count { masteredIds[it.id] == true }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("iq_memorizer_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "iq_memorizer_header") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, IqGoldAccent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🧠 মুখস্থ মাস্টার (Active Recall)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = IqGoldAccent
                        )
                        Text(
                            text = "$masteredCount / ${flashcards.size} মুখস্থ ✔",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreenProgress
                        )
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (flashcards.isEmpty()) 0f
                            else masteredCount.toFloat() / flashcards.size.toFloat()
                        },
                        color = EmeraldGreenProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IqMemorizerMode.entries.forEach { m ->
                            FilterChip(
                                selected = mode == m,
                                onClick = {
                                    mode = m
                                    isFlipped = false
                                    blankCheckedCorrect = null
                                },
                                label = { Text(m.labelBn, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("iq_mem_mode_${m.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        if (card == null) {
            item {
                Text(
                    text = "এই অধ্যায়ে কোনো ফ্ল্যাশকার্ড পাওয়া যায়নি। 'সব অধ্যায়' বেছে নাও।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            item(key = "iq_active_flashcard") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFlipped) EmeraldGreenProgress.copy(alpha = 0.14f) else IqIndigoAccent.copy(alpha = 0.14f)
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (isFlipped) EmeraldGreenProgress.copy(alpha = 0.6f) else IqIndigoAccent.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { if (mode != IqMemorizerMode.BLANK_TESTER) isFlipped = !isFlipped }
                        .testTag("iq_flashcard_surface")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "কার্ড ${safeIndex + 1} / ${flashcards.size} • ${card.chapter}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = IqGoldAccent,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (mode == IqMemorizerMode.BLANK_TESTER) Icons.Rounded.Psychology else Icons.Rounded.Flip,
                                contentDescription = null,
                                tint = IqGoldAccent
                            )
                        }

                        when (mode) {
                            IqMemorizerMode.FLIP_CARDS -> {
                                Text(
                                    text = if (isFlipped) "✅ সঠিক উত্তর ও ব্যাখ্যা:" else "❓ মনে করার চেষ্টা করো:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFlipped) EmeraldGreenProgress else OnlineCobalt
                                )
                                Text(
                                    text = if (isFlipped) card.backAnswer else card.frontPrompt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isFlipped) FontWeight.Normal else FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Button(
                                    onClick = { isFlipped = !isFlipped },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("iq_flip_card_btn")
                                ) {
                                    Icon(imageVector = Icons.Rounded.Flip, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isFlipped) "প্রশ্ন দেখো" else "উত্তর উল্টে দেখো (Flip)")
                                }
                            }

                            IqMemorizerMode.BLANK_TESTER -> {
                                Text(
                                    text = card.fillBlankPrompt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                OutlinedTextField(
                                    value = blankGuess,
                                    onValueChange = {
                                        blankGuess = it
                                        blankCheckedCorrect = null
                                    },
                                    label = { Text("মুখস্থ উত্তরটি টাইপ করো") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("iq_blank_memorize_input")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val g = blankGuess.trim().lowercase()
                                            val exp = card.blankAnswer.trim().lowercase()
                                            val ok = g.isNotBlank() && (g == exp || exp.contains(g) || g.contains(exp))
                                            blankCheckedCorrect = ok
                                            if (ok) masteredIds[card.id] = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("iq_blank_check_btn")
                                    ) {
                                        Text("যাচাই করো")
                                    }
                                    OutlinedButton(
                                        onClick = { blankCheckedCorrect = false },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text("উত্তর দেখো")
                                    }
                                }
                                blankCheckedCorrect?.let { ok ->
                                    Surface(
                                        color = (if (ok) EmeraldGreenProgress else WarmAmberQuiz).copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (ok) "🎉 একদম সঠিক! মূল শব্দ: ${card.blankAnswer}" else "💡 সঠিক শব্দ: ${card.blankAnswer} (${card.hint})",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (ok) EmeraldGreenProgress else WarmAmberQuiz,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }

                            IqMemorizerMode.RAPID_SELF_TEST -> {
                                Text(
                                    text = card.frontPrompt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isFlipped) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = card.backAnswer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { isFlipped = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                    ) {
                                        Icon(imageVector = Icons.Rounded.Lightbulb, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("উত্তর মিলিয়ে নাও")
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            masteredIds[card.id] = true
                                            if (safeIndex < flashcards.lastIndex) currentIndex++ else currentIndex = 0
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenProgress, contentColor = Color.White),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("iq_self_test_know_btn")
                                    ) {
                                        Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("পারি ✔")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            masteredIds[card.id] = false
                                            if (safeIndex < flashcards.lastIndex) currentIndex++ else currentIndex = 0
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("iq_self_test_review_btn")
                                    ) {
                                        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("আবার দেখব")
                                    }
                                }
                            }
                        }

                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { if (safeIndex > 0) currentIndex-- else currentIndex = flashcards.lastIndex },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("আগেরটি")
                            }
                            OutlinedButton(
                                onClick = { if (safeIndex < flashcards.lastIndex) currentIndex++ else currentIndex = 0 },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("পরেরটি")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IqStudioAskMentorTab(
    subject: WbbseSubject,
    chapterFilter: String?,
    masterNotes: List<MasterDataEntity>,
    universalApiEnabled: Boolean,
    universalApiKey: String,
    universalApiBaseUrl: String,
    universalApiModelName: String,
    onPrepareSystemPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val messages = remember {
        mutableStateListOf(
            IqMentorMessage(
                id = "iq_welcome_1",
                isUser = false,
                text = "🤖 নমস্কার! আমি তোমার IQ Mentor। ${subject.bengaliName}-এর যেকোনো প্রশ্ন, কঠিন লাইনের সহজ বাংলা অর্থ বা হাতে লেখা খাতার ছবি পাঠাও — আমি সাথে সাথে বুঝিয়ে ও যাচাই করে দেব।",
                sourceBadge = "IQ Mentor Ready"
            )
        )
    }
    var inputText by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var pendingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingPhotoPath by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = NotebookImageHelper.loadScaledBitmap(context, uri)
                if (bmp != null) {
                    pendingBitmap = bmp
                    pendingPhotoPath = NotebookImageHelper.persistThumbnail(context, bmp)
                }
            }
        }
    }

    fun sendQuery(rawQuery: String) {
        val q = rawQuery.trim()
        if ((q.isBlank() && pendingBitmap == null) || isThinking) return
        val promptToSend = q.ifBlank { "এই ছবিতে থাকা লেখা/উত্তরটি WBBSE মাধ্যমিক মান অনুযায়ী ব্যাখ্যা ও যাচাই করো।" }
        val bmpToSend = pendingBitmap
        val pathForBubble = pendingPhotoPath
        inputText = ""
        pendingBitmap = null
        pendingPhotoPath = null

        messages += IqMentorMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = promptToSend,
            photoPath = pathForBubble
        )
        isThinking = true
        scope.launch {
            val (reply, source) = IqStudioEngine.askIqMentor(
                subject = subject,
                chapterFilter = chapterFilter,
                userQuery = promptToSend,
                attachedBitmap = bmpToSend,
                masterNotes = masterNotes,
                universalApiEnabled = universalApiEnabled,
                universalApiKey = universalApiKey,
                universalApiBaseUrl = universalApiBaseUrl,
                universalApiModelName = universalApiModelName
            )
            messages += IqMentorMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = reply,
                sourceBadge = source
            )
            isThinking = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "এই অধ্যায়ের সহজ সারসংক্ষেপ দাও",
                "মূল সূত্র/সাল ও শর্ট নোটস বোঝাও",
                "মাধ্যমিকে ১০০/১০০ লেখার ফরম্যাট বলো"
            ).forEach { chipPrompt ->
                FilterChip(
                    selected = false,
                    onClick = { sendQuery(chipPrompt) },
                    label = { Text(chipPrompt, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("iq_mentor_chat_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (msg.isUser) IqIndigoAccent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(
                        1.dp,
                        if (msg.isUser) IqIndigoAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (msg.isUser) "👤 তুমি" else "🤖 IQ Mentor",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (msg.isUser) IqGoldAccent else OnlineCobalt
                            )
                            if (msg.sourceBadge.isNotBlank()) {
                                Text(
                                    text = msg.sourceBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreenProgress
                                )
                            }
                        }
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        pendingBitmap?.let { bmp ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Attached notebook image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Text(
                    text = "খাতার/প্রশ্নের ছবি যুক্ত হয়েছে",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        pendingBitmap = null
                        pendingPhotoPath = null
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Remove image")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = {
                    onPrepareSystemPicker()
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .testTag("iq_mentor_attach_photo_btn")
            ) {
                Icon(imageVector = Icons.Rounded.AttachFile, contentDescription = "Attach photo")
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("প্রশ্ন লেখো বা খাতার ছবি দাও…") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("iq_mentor_input")
            )

            IconButton(
                onClick = { sendQuery(inputText) },
                enabled = !isThinking,
                modifier = Modifier
                    .size(48.dp)
                    .background(IqIndigoAccent, CircleShape)
                    .testTag("iq_mentor_send_btn")
            ) {
                if (isThinking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
