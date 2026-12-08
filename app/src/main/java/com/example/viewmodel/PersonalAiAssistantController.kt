package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.gguf.GgufFileInspector
import com.example.data.gguf.LlamaNativeBridge
import com.example.data.local.MasterDataEntity
import com.example.data.local.StudyRepository
import com.example.data.speech.EduSpeechRecognizer
import com.example.data.speech.EduTtsManager
import com.example.data.speech.VoiceInputLanguage
import com.example.data.textbook.WbbseOfficialTextbookBank
import com.example.model.InferenceMode
import com.example.model.LlamaInferenceConfig
import com.example.model.TtsVoiceSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * Natural human-like Male & Female voice profile with conversational pacing (`speechRate = 0.96f`)
 * and subtle natural pitch (`0.95f` for Male and `1.06f` for Female).
 */
enum class PersonalAssistantVoiceGender(
    val id: String,
    val labelBn: String,
    val pitch: Float,
    val speechRate: Float
) {
    MALE("male", "ছেলে (Male)", 0.95f, 0.96f),
    FEMALE("female", "মেয়ে (Female)", 1.06f, 0.96f);

    val isMale: Boolean
        get() = this == MALE

    companion object {
        fun fromId(id: String?): PersonalAssistantVoiceGender {
            return entries.firstOrNull { it.id == id } ?: FEMALE
        }
    }
}

data class PersonalAssistantChatMessage(
    val id: Long,
    val role: String, // "user" or "assistant"
    val content: String,
    val engineBadgeBn: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

data class OfflineWbbseJsonChapterEntry(
    val subjectId: String,
    val bookTitleBn: String,
    val chapterNumber: Int,
    val chapterTitleBn: String,
    val pageRangeBn: String,
    val keywords: List<String>,
    val keyDefinitions: List<String>,
    val formulasAndFacts: List<String>,
    val summaryBn: String
)

data class PersonalAiAssistantUiState(
    val isEnabled: Boolean = false,
    val assistantName: String = "AI",
    val voiceGender: PersonalAssistantVoiceGender = PersonalAssistantVoiceGender.FEMALE,
    val savedModelFileName: String = "",
    val savedModelPath: String = "",
    val savedModelSizeBytes: Long = 0L,
    val isValidGgufHeader: Boolean = false,
    val isImportingModel: Boolean = false,
    val importProgress: Float = 0f,
    val statusMessage: String? = null,
    val messages: List<PersonalAssistantChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val isQuickBubblesExpanded: Boolean = false,
    val isMiniChatOpen: Boolean = false,
    val isVoiceListening: Boolean = false,
    val voiceLiveTranscript: String = ""
) {
    val effectiveAssistantName: String
        get() = assistantName.trim().ifBlank { "AI" }

    val hasLoadedModel: Boolean
        get() = savedModelPath.isNotBlank() && savedModelSizeBytes > 0L

    /**
     * Shows the floating Assistant button immediately whenever the toggle is ON,
     * even before a local model file is uploaded.
     */
    val shouldShowFloatingButton: Boolean
        get() = isEnabled

    /**
     * Always displays the exact imported file size in MB (up to 500 MB).
     */
    val formattedModelSize: String
        get() = when {
            savedModelSizeBytes <= 0L -> "0.00 MB"
            savedModelSizeBytes >= 1_048_576L ->
                String.format(Locale.US, "%.2f MB", savedModelSizeBytes / 1_048_576.0)
            else ->
                String.format(Locale.US, "%.3f MB", (savedModelSizeBytes / 1_048_576.0).coerceAtLeast(0.001))
        }
}

/**
 * Smart Hybrid Personal AI Assistant Controller:
 * 1. Up to 500 MB Local Model Support:
 *    - Supports `.gguf` and `.bin` files up to 500 MB (comfortably supporting ~355 MB Qwen2.5 models)
 *      and displays the exact imported file size in MB.
 * 2. Smart Hybrid Reply Routing (Mini-Chat & Mic Voice Replies):
 *    - Includes the custom Assistant Name and recent persistent conversation memory in every query.
 *    - When online with an active API key in Smart Settings (and not forced into "অফলাইন মোড"),
 *      routes queries through the 4-slot multi-key API rotation engine (`MultiProviderOnlineAiClient.generateText`),
 *      automatically falling back to the local offline engine if offline or if all keys hit quota.
 *    - When offline (or if "অফলাইন মোড" is active), processes queries using the imported local GGUF model state
 *      combined with the offline WBBSE textbook JSON database (`wbbse_class10_textbooks.json`).
 * 3. Natural Human-Like Male & Female Voice Engine (TTS):
 *    - Uses `EduTtsManager.speakWithNaturalGenderProfile` to query `TextToSpeech.getVoices()` for `bn-IN`/`bn-BD`
 *      and `en-IN` neural voices matching Male or Female gender, applies `speechRate = 0.96f` and subtle natural pitch
 *      (`0.95f` for Male, `1.06f` for Female), and strips markdown symbols/emojis before speaking aloud.
 */
class PersonalAiAssistantController(
    context: Context,
    private val scope: CoroutineScope,
    private val studyRepository: StudyRepository,
    private val ttsManager: EduTtsManager,
    private val currentBaseTtsSettingsProvider: () -> TtsVoiceSettings,
    private val isDeviceOnlineProvider: () -> Boolean = { false },
    private val getInferenceMode: () -> InferenceMode = { InferenceMode.OFFLINE },
    private val getLlamaConfig: () -> LlamaInferenceConfig = { LlamaInferenceConfig() },
    private val onDispatchAppCommand: (PersonalAssistantAppCommand) -> Unit = {}
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val modelsDir = File(appContext.filesDir, "personal_assistant_models").apply {
        if (!exists()) mkdirs()
    }
    private val memoryFile = File(appContext.filesDir, "personal_assistant_chat_memory.json")

    private val offlineTextbookJsonEntries: List<OfflineWbbseJsonChapterEntry> by lazy {
        loadOfflineTextbookJsonDatabase()
    }

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<PersonalAiAssistantUiState> = _state.asStateFlow()

    private val assistantSpeechRecognizer = EduSpeechRecognizer(
        context = appContext,
        onFinalTranscript = { spokenText ->
            onVoiceTranscriptCaptured(spokenText)
        }
    )

    init {
        scope.launch {
            assistantSpeechRecognizer.state.collect { speechState ->
                _state.update { current ->
                    current.copy(
                        isVoiceListening = speechState.isListening,
                        voiceLiveTranscript = speechState.partialText
                    )
                }
            }
        }
    }

    private fun loadInitialState(): PersonalAiAssistantUiState {
        val enabled = prefs.getBoolean(KEY_ENABLED, false)
        val name = prefs.getString(KEY_ASSISTANT_NAME, "AI").orEmpty().ifBlank { "AI" }
        val gender = PersonalAssistantVoiceGender.fromId(prefs.getString(KEY_VOICE_GENDER, null))
        val savedPath = prefs.getString(KEY_MODEL_PATH, "").orEmpty()
        val savedFile = if (savedPath.isNotBlank()) File(savedPath) else null
        val validFile = savedFile?.takeIf {
            it.exists() && it.isFile && it.length() in 1L..MAX_MODEL_SIZE_BYTES
        }
        val fileName = validFile?.name ?: prefs.getString(KEY_MODEL_NAME, "").orEmpty()
        val fileSize = validFile?.length() ?: 0L
        val validGguf = validFile?.let { file ->
            runCatching { GgufFileInspector.inspect(file).isValidMagic }.getOrDefault(false)
        } ?: false
        val restoredMessages = readPersistedMessages()

        return PersonalAiAssistantUiState(
            isEnabled = enabled,
            assistantName = name,
            voiceGender = gender,
            savedModelFileName = if (validFile != null) fileName else "",
            savedModelPath = validFile?.absolutePath.orEmpty(),
            savedModelSizeBytes = fileSize,
            isValidGgufHeader = validGguf,
            messages = restoredMessages
        )
    }

    /**
     * Non-destructive toggle:
     * Turning OFF only hides the floating button and closes open popups;
     * saved model file, custom name, voice preference, and chat memory remain 100% intact.
     */
    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        if (!enabled) {
            assistantSpeechRecognizer.stopListening()
        }
        _state.update { current ->
            current.copy(
                isEnabled = enabled,
                isQuickBubblesExpanded = if (enabled) current.isQuickBubblesExpanded else false,
                isMiniChatOpen = if (enabled) current.isMiniChatOpen else false,
                statusMessage = if (enabled) {
                    if (current.hasLoadedModel) {
                        "✅ '${current.effectiveAssistantName}' ফ্লোটিং বাটন (${current.formattedModelSize}) ও পূর্বের চ্যাট মেমোরি সক্রিয় হয়েছে।"
                    } else {
                        "✅ '${current.effectiveAssistantName}' ফ্লোটিং বাটন পর্দায় চালু হয়েছে! চাইলে নিচে সর্বোচ্চ ৫০০ MB অফলাইন মডেল (.gguf / .bin) আপলোড করতে পারো।"
                    }
                } else {
                    "ফ্লোটিং বাটন লুকানো হয়েছে (মডেল, নাম, কণ্ঠস্বর ও চ্যাট মেমোরি সুরক্ষিত আছে)।"
                }
            )
        }
    }

    fun updateAssistantName(rawName: String) {
        val cleaned = rawName.take(24)
        val effective = cleaned.trim().ifBlank { "AI" }
        prefs.edit().putString(KEY_ASSISTANT_NAME, effective).apply()
        _state.update { it.copy(assistantName = cleaned) }
    }

    fun selectVoiceGender(gender: PersonalAssistantVoiceGender) {
        prefs.edit().putString(KEY_VOICE_GENDER, gender.id).apply()
        _state.update {
            it.copy(
                voiceGender = gender,
                statusMessage = "🎙️ মানবিক কণ্ঠস্বর '${gender.labelBn}' (পিচ ${gender.pitch}, গতি ${gender.speechRate}x) সক্রিয় হয়েছে।"
            )
        }
        speakAssistantText(
            text = "হ্যালো! আমি ${_state.value.effectiveAssistantName}। আমি এখন তোমার মাধ্যমিক প্রস্তুতিতে সাহায্য করতে প্রস্তুত।",
            genderOverride = gender
        )
    }

    /**
     * Imports and persists a local `.gguf` or `.bin` model file up to 500 MB (comfortably supporting ~355 MB Qwen2.5 models),
     * displaying the exact imported file size in MB.
     */
    fun importModelFromUri(uri: Uri) {
        if (_state.value.isImportingModel) return
        scope.launch(Dispatchers.IO) {
            val resolvedName = resolveFileName(uri)
            val lower = resolvedName.lowercase(Locale.ROOT)
            if (!lower.endsWith(".gguf") && !lower.endsWith(".bin")) {
                _state.update {
                    it.copy(
                        isImportingModel = false,
                        statusMessage = "⚠️ শুধুমাত্র .gguf অথবা .bin অফলাইন মডেল ফাইল (সর্বোচ্চ ৫০০ MB) নির্বাচন করো।"
                    )
                }
                return@launch
            }

            val reportedBytes = queryFileSize(uri)
            if (reportedBytes > MAX_MODEL_SIZE_BYTES) {
                val reportedMb = String.format(Locale.US, "%.2f MB", reportedBytes / 1_048_576.0)
                _state.update {
                    it.copy(
                        isImportingModel = false,
                        importProgress = 0f,
                        statusMessage = "⚠️ ফাইলটির সাইজ ৫০০ MB সীমার বেশি ($reportedMb)। অনুগ্রহ করে সর্বোচ্চ ৫০০ MB-এর মধ্যে (.gguf / .bin) মডেল নির্বাচন করো।"
                    )
                }
                return@launch
            }

            _state.update {
                it.copy(
                    isImportingModel = true,
                    importProgress = 0.04f,
                    statusMessage = "অফলাইন মডেল '$resolvedName' ইমপোর্ট হচ্ছে (সর্বোচ্চ ৫০০ MB সাপোর্টেড)..."
                )
            }

            runCatching {
                val safeName = resolvedName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val tempFile = File(modelsDir, "${safeName}.importing")
                val destFile = File(modelsDir, safeName)
                val totalBytes = reportedBytes.coerceAtLeast(1L)

                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(128 * 1024)
                        var copied = 0L
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            copied += read
                            if (copied > MAX_MODEL_SIZE_BYTES) {
                                output.close()
                                tempFile.delete()
                                val exceededMb = String.format(Locale.US, "%.2f MB", copied / 1_048_576.0)
                                error("মডেল ফাইলটির সাইজ ৫০০ MB সীমার বেশি ($exceededMb)। সর্বোচ্চ ৫০০ MB অনুমোদিত।")
                            }
                            output.write(buffer, 0, read)
                            val prog = (copied.toFloat() / totalBytes.toFloat()).coerceIn(0.05f, 0.98f)
                            _state.update { it.copy(importProgress = prog) }
                        }
                        output.flush()
                    }
                } ?: error("ফাইলটি খোলা যায়নি।")

                if (!tempFile.exists() || tempFile.length() <= 0L) {
                    tempFile.delete()
                    error("মডেল ফাইলটি খালি বা পড়া যায়নি।")
                }

                if (destFile.exists()) {
                    destFile.delete()
                }
                if (!tempFile.renameTo(destFile)) {
                    tempFile.copyTo(destFile, overwrite = true)
                    tempFile.delete()
                }

                // Remove any older model file in personal_assistant_models to save storage
                modelsDir.listFiles()?.forEach { existing ->
                    if (existing.absolutePath != destFile.absolutePath) {
                        runCatching { existing.delete() }
                    }
                }

                val ggufMeta = runCatching { GgufFileInspector.inspect(destFile) }.getOrNull()
                val isValidGguf = ggufMeta?.isValidMagic == true
                if (isValidGguf && destFile.length() >= 1_000_000L) {
                    runCatching {
                        LlamaNativeBridge.loadNativeModelIfSupported(destFile.absolutePath, getLlamaConfig())
                    }
                }

                val finalBytes = destFile.length()
                val exactMbLabel = if (finalBytes >= 1_048_576L) {
                    String.format(Locale.US, "%.2f MB", finalBytes / 1_048_576.0)
                } else {
                    String.format(Locale.US, "%.3f MB", (finalBytes / 1_048_576.0).coerceAtLeast(0.001))
                }

                prefs.edit()
                    .putString(KEY_MODEL_NAME, resolvedName)
                    .putString(KEY_MODEL_PATH, destFile.absolutePath)
                    .putLong(KEY_MODEL_SIZE, finalBytes)
                    .apply()

                _state.update { current ->
                    current.copy(
                        savedModelFileName = resolvedName,
                        savedModelPath = destFile.absolutePath,
                        savedModelSizeBytes = finalBytes,
                        isValidGgufHeader = isValidGguf,
                        isImportingModel = false,
                        importProgress = 1f,
                        statusMessage = "✅ '$resolvedName' ($exactMbLabel) অফলাইন মডেল সফলভাবে লোড ও সেভ হয়েছে! '${current.effectiveAssistantName}' ফ্লোটিং বাটন সক্রিয়।"
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isImportingModel = false,
                        importProgress = 0f,
                        statusMessage = "⚠️ মডেল আপলোড ব্যর্থ: ${err.message ?: "ফাইলটি আবার নির্বাচন করো"}"
                    )
                }
            }
        }
    }

    /**
     * Explicit memory clear button handler ("চ্যাট মেমোরি মুছুন").
     * Only clears history when explicitly clicked by the user.
     */
    fun clearChatMemory() {
        scope.launch(Dispatchers.IO) {
            runCatching {
                if (memoryFile.exists()) {
                    memoryFile.delete()
                }
            }
            _state.update {
                it.copy(
                    messages = emptyList(),
                    statusMessage = "🧹 পার্সোনাল অ্যাসিস্ট্যান্টের চ্যাট মেমোরি সম্পূর্ণ মুছে ফেলা হয়েছে।"
                )
            }
        }
    }

    fun dismissStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun toggleQuickBubbles() {
        _state.update { current ->
            current.copy(isQuickBubblesExpanded = !current.isQuickBubblesExpanded)
        }
    }

    fun hideQuickBubbles() {
        _state.update { it.copy(isQuickBubblesExpanded = false) }
    }

    fun openMiniChatWindow() {
        val isOnlineWithActiveKey = isDeviceOnlineProvider() &&
            OnlineApiKeyStore.state.value.hasActiveApiKey &&
            getInferenceMode() == InferenceMode.ONLINE

        _state.update { current ->
            val needsOfflineModelPrompt = !current.hasLoadedModel && !isOnlineWithActiveKey
            val welcomeContent = if (current.hasLoadedModel) {
                "হ্যালো! আমি ${current.effectiveAssistantName} (${current.savedModelFileName} • ${current.formattedModelSize})। তুমি লিখে বা মাইকে কথা বলে মাধ্যমিকের যেকোনো প্রশ্ন করতে পারো!"
            } else if (isOnlineWithActiveKey) {
                "হ্যালো! আমি ${current.effectiveAssistantName} (অনলাইন হাইব্রিড মোড সক্রিয়)। তুমি লিখে বা মাইকে কথা বলে মাধ্যমিকের যেকোনো প্রশ্ন করতে পারো! অফলাইনে ব্যবহারের জন্য 'স্মার্ট সেটিংস' থেকে লোকাল মডেল (.gguf / .bin) আপলোড করে রাখতে পারো।"
            } else {
                "হ্যালো! আমি ${current.effectiveAssistantName}।\n💡 তুমি এখনো কোনো অফলাইন মডেল আপলোড করোনি (এবং বর্তমানে অফলাইন মোডে আছো)। সম্পূর্ণ অফলাইন AI মডেলের জন্য 'স্মার্ট সেটিংস' (Smart Settings)-এ গিয়ে তোমার লোকাল .gguf বা .bin মডেল ফাইলটি (সর্বোচ্চ ৫০০ MB) আপলোড করে নাও। তার আগ পর্যন্ত আমি বিল্ট-ইন WBBSE মাধ্যমিক পাঠ্যবই ডেটাবেস থেকে তোমার প্রশ্নের উত্তর দেব!"
            }

            val seededMessages = if (current.messages.isEmpty()) {
                val welcome = PersonalAssistantChatMessage(
                    id = System.currentTimeMillis(),
                    role = "assistant",
                    content = welcomeContent
                )
                val list = listOf(welcome)
                persistMessagesAsync(list)
                list
            } else if (needsOfflineModelPrompt && current.messages.none { it.content.contains("স্মার্ট সেটিংস") }) {
                val reminder = PersonalAssistantChatMessage(
                    id = System.currentTimeMillis(),
                    role = "assistant",
                    content = "💡 অফলাইন মডেল এখনো আপলোড করা হয়নি। 'স্মার্ট সেটিংস' (Smart Settings) থেকে তোমার লোকাল .gguf / .bin মডেল (সর্বোচ্চ ৫০০ MB) আপলোড করে নাও।"
                )
                val list = current.messages + reminder
                persistMessagesAsync(list)
                list
            } else {
                current.messages
            }
            current.copy(
                isQuickBubblesExpanded = false,
                isMiniChatOpen = true,
                messages = seededMessages
            )
        }
    }

    fun closeMiniChatWindow() {
        assistantSpeechRecognizer.stopListening()
        _state.update {
            it.copy(
                isMiniChatOpen = false,
                isQuickBubblesExpanded = false
            )
        }
    }

    fun startVoiceInputFromFloatingBubble() {
        openMiniChatWindow()
        if (_state.value.isVoiceListening) {
            assistantSpeechRecognizer.stopListening()
        } else {
            ttsManager.stop()
            assistantSpeechRecognizer.startListening(VoiceInputLanguage.BENGALI)
        }
    }

    fun stopVoiceInput() {
        assistantSpeechRecognizer.stopListening()
    }

    private fun onVoiceTranscriptCaptured(spokenText: String) {
        val clean = spokenText.trim()
        if (clean.isBlank()) return
        sendMessage(rawQuery = clean, speakReplyAloud = true)
    }

    /**
     * Smart Hybrid Reply Routing for both Mini-Chat keyboard messages and Mic voice queries:
     * - Always includes the custom Assistant Name and recent persistent conversation memory.
     * - When online with an active API key in Smart Settings (and not forced into "অফলাইন মোড"),
     *   routes through the 4-slot multi-key API rotation engine (`MultiProviderOnlineAiClient.generateText`),
     *   automatically falling back to the local GGUF + `wbbse_class10_textbooks.json` engine if offline or if all keys hit quota.
     */
    fun sendMessage(rawQuery: String, speakReplyAloud: Boolean = false) {
        val query = rawQuery.trim()
        if (query.isBlank() || _state.value.isGenerating) return

        val now = System.currentTimeMillis()
        val userMsg = PersonalAssistantChatMessage(
            id = now,
            role = "user",
            content = query,
            timestampMs = now
        )
        val updatedWithUser = _state.value.messages + userMsg
        _state.update {
            it.copy(
                messages = updatedWithUser,
                isGenerating = true,
                voiceLiveTranscript = ""
            )
        }
        persistMessagesAsync(updatedWithUser)

        scope.launch(Dispatchers.IO) {
            val currentState = _state.value
            val assistantName = currentState.effectiveAssistantName
            val allNotes = runCatching { studyRepository.getMasterDataSnapshot(null) }.getOrDefault(emptyList())

            val masterEvaluation = PersonalAssistantMasterAgent.evaluateQuery(
                rawQuery = query,
                assistantName = assistantName,
                offlineTextbookJsonEntries = offlineTextbookJsonEntries,
                masterNotes = allNotes
            )

            val triggeredCommand = masterEvaluation.command
            val replyText = if (triggeredCommand != null && !masterEvaluation.directMentorReplyBn.isNullOrBlank()) {
                masterEvaluation.directMentorReplyBn
            } else {
                generateHybridReply(
                    query = query,
                    assistantName = assistantName,
                    modelFileName = currentState.savedModelFileName,
                    modelSizeLabel = currentState.formattedModelSize,
                    modelPath = currentState.savedModelPath,
                    history = updatedWithUser,
                    masterNotes = allNotes,
                    masterEvaluation = masterEvaluation
                )
            }

            val assistantMsg = PersonalAssistantChatMessage(
                id = System.currentTimeMillis() + 1L,
                role = "assistant",
                content = replyText,
                engineBadgeBn = if (triggeredCommand != null) "⚡ মাস্টার অ্যাপ এজেন্ট" else "",
                timestampMs = System.currentTimeMillis()
            )
            val finalHistory = _state.value.messages + assistantMsg
            val shouldMinimizeOverlay = triggeredCommand != null && masterEvaluation.shouldMinimizeOverlayOnExecute

            _state.update {
                it.copy(
                    messages = finalHistory,
                    isGenerating = false,
                    isMiniChatOpen = if (shouldMinimizeOverlay) false else it.isMiniChatOpen,
                    isQuickBubblesExpanded = if (shouldMinimizeOverlay) false else it.isQuickBubblesExpanded
                )
            }
            persistMessages(finalHistory)

            if (triggeredCommand != null || speakReplyAloud) {
                withContext(Dispatchers.Main) {
                    if (triggeredCommand != null) {
                        onDispatchAppCommand(triggeredCommand)
                    }
                    if (speakReplyAloud) {
                        speakAssistantText(replyText)
                    }
                }
            }
        }
    }

    /**
     * Speaks the assistant reply using the Natural Human-Like Male & Female Voice Engine:
     * - Queries `TextToSpeech.getVoices()` for `bn-IN`/`bn-BD` and `en-IN` neural voices matching Male or Female gender.
     * - Uses natural conversational pacing (`speechRate = 0.96f`, subtle natural pitch `0.95f` for Male and `1.06f` for Female).
     * - Strips markdown symbols and emojis before speaking aloud.
     */
    fun speakAssistantText(
        text: String,
        genderOverride: PersonalAssistantVoiceGender? = null
    ) {
        val gender = genderOverride ?: _state.value.voiceGender
        val msgId = PERSONAL_ASSISTANT_TTS_MSG_ID + (text.hashCode().toLong() and 0xFFFFL)
        val started = ttsManager.speakWithNaturalGenderProfile(
            messageId = msgId,
            rawText = text,
            isMale = gender.isMale,
            speechRate = gender.speechRate,
            pitch = gender.pitch
        )
        if (!started) {
            val baseSettings = currentBaseTtsSettingsProvider()
            ttsManager.toggleSpeak(
                messageId = msgId,
                rawText = text,
                settings = baseSettings.copy(
                    pitch = gender.pitch,
                    speechRate = gender.speechRate
                )
            )
        }
    }

    private suspend fun generateHybridReply(
        query: String,
        assistantName: String,
        modelFileName: String,
        modelSizeLabel: String,
        modelPath: String,
        history: List<PersonalAssistantChatMessage>,
        masterNotes: List<MasterDataEntity>,
        masterEvaluation: MasterAgentEvaluation
    ): String {
        val conversationMemoryContext = buildRecentMemoryContext(history, currentQuery = query)
        val offlineRagSnippet = masterEvaluation.supplementaryTextbookContextBn.ifBlank {
            findBestOfflineTextbookAndNotesContext(
                query = query,
                history = history,
                masterNotes = masterNotes
            )
        }

        val shouldTryOnlineMultiKey = isDeviceOnlineProvider() &&
            OnlineApiKeyStore.state.value.hasActiveApiKey &&
            getInferenceMode() == InferenceMode.ONLINE

        if (shouldTryOnlineMultiKey) {
            try {
                val roleInstruction = PersonalAssistantMasterAgent.buildHonestMentorSystemInstruction(assistantName)
                val fullOnlinePrompt = buildString {
                    if (conversationMemoryContext.isNotBlank()) {
                        appendLine("[সাম্প্রতিক কথোপকথন মেমোরি (Persistent Conversation Memory)]")
                        appendLine(conversationMemoryContext)
                        appendLine()
                    }
                    if (!masterEvaluation.directMentorReplyBn.isNullOrBlank()) {
                        appendLine("[WBBSE পাঠ্যবই ও লজিক্যাল মেন্টর রেফারেন্স (অবশ্যই সঠিক তথ্য বজায় রাখবে)]")
                        appendLine(masterEvaluation.directMentorReplyBn)
                        appendLine()
                    } else if (offlineRagSnippet.isNotBlank()) {
                        appendLine("[WBBSE Class 10 পাঠ্যবই রেফারেন্স]")
                        appendLine(offlineRagSnippet)
                        appendLine()
                    }
                    appendLine("[ছাত্র/ছাত্রীর বর্তমান প্রশ্ন]")
                    append(query)
                }
                val onlineReply = MultiProviderOnlineAiClient.generateText(
                    userPrompt = fullOnlinePrompt,
                    roleInstruction = roleInstruction,
                    temperature = 0.35,
                    maxTokens = 1024,
                    rawUserQueryForPreFilter = query
                ).trim()
                if (onlineReply.isNotBlank()) {
                    return onlineReply
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Automatic failover fallback to the local offline GGUF + WBBSE textbook JSON engine
            }
        }

        if (!masterEvaluation.directMentorReplyBn.isNullOrBlank()) {
            return masterEvaluation.directMentorReplyBn
        }

        return buildLocalGgufAndTextbookOfflineReply(
            query = query,
            assistantName = assistantName,
            modelFileName = modelFileName,
            modelSizeLabel = modelSizeLabel,
            modelPath = modelPath,
            history = history,
            conversationMemoryContext = conversationMemoryContext,
            masterNotes = masterNotes
        )
    }

    private fun buildRecentMemoryContext(
        history: List<PersonalAssistantChatMessage>,
        currentQuery: String
    ): String {
        val recentTurns = history
            .dropLastWhile { it.role == "user" && it.content == currentQuery }
            .takeLast(6)
        if (recentTurns.isEmpty()) return ""
        return recentTurns.joinToString("\n") { msg ->
            val speaker = if (msg.role == "user") "Student" else "Assistant"
            "$speaker: ${msg.content.take(180)}"
        }
    }

    private fun buildLocalGgufAndTextbookOfflineReply(
        query: String,
        assistantName: String,
        modelFileName: String,
        modelSizeLabel: String,
        modelPath: String,
        history: List<PersonalAssistantChatMessage>,
        conversationMemoryContext: String,
        masterNotes: List<MasterDataEntity>
    ): String {
        val lower = query.lowercase(Locale.ROOT)

        // 1. Check if the user is asking about the assistant's custom name or model state
        if (lower.contains("তোমার নাম") || lower.contains("কে তুমি") || lower.contains("who are you") || lower.contains("your name")) {
            val modelTag = if (modelFileName.isNotBlank()) "$modelFileName ($modelSizeLabel)" else "Local GGUF/BIN"
            return "আমি $assistantName, তোমার ব্যক্তিগত স্মার্ট হাইব্রিড স্টাডি অ্যাসিস্ট্যান্ট। আমার অফলাইন মডেল ($modelTag) এবং মাধ্যমিক পাঠ্যবই ডেটাবেস সক্রিয় আছে। আমাদের আগের কথোপকথনের মেমোরিও আমার মনে থাকে!"
        }

        val previousUserTurns = history
            .filter { it.role == "user" && it.content != query }
            .takeLast(4)

        if (lower.contains("আগের প্রশ্ন") || lower.contains("কী বলেছিলাম") || lower.contains("মনে আছে") || lower.contains("previous question")) {
            return if (previousUserTurns.isNotEmpty()) {
                val prevSummary = previousUserTurns.joinToString(" → ") { "\"${it.content.take(48)}\"" }
                "হ্যাঁ, আমি $assistantName — আমার চ্যাট মেমোরিতে তোমার আগের কথা মনে আছে! তুমি এর আগে জিজ্ঞেস করেছিলে: $prevSummary। সেই বিষয়ে আরও সহজ উদাহরণ বা সূত্র জানতে চাও?"
            } else {
                "আমি $assistantName। এই সেশনে এটিই তোমার প্রথম প্রশ্ন। তুমি যা যা জিজ্ঞেস করবে, আমি মেমোরিতে ধারাবাহিকভাবে মনে রাখব!"
            }
        }

        // 2. Resolve follow-up context using persistent conversation memory
        val isFollowUpQuery = query.length <= 34 && (
            lower.contains("উদাহরণ") ||
                lower.contains("আরও") ||
                lower.contains("সহজ") ||
                lower.contains("ব্যাখ্যা") ||
                lower.contains("সূত্র") ||
                lower.contains("সংজ্ঞা") ||
                lower.contains("explain") ||
                lower.contains("more") ||
                lower.contains("formula")
            )
        val effectiveSearchQuery = if (isFollowUpQuery && previousUserTurns.isNotEmpty()) {
            "${previousUserTurns.last().content} $query"
        } else {
            query
        }

        // 3. Retrieve matching knowledge from offline WBBSE textbook JSON (`wbbse_class10_textbooks.json`),
        //    WbbseOfficialTextbookBank, and Room Master Notes
        val ragContext = findBestOfflineTextbookAndNotesContext(
            query = effectiveSearchQuery,
            history = history,
            masterNotes = masterNotes
        )

        // 4. If native GGUF runtime (`libllama_jni.so`) is loaded with the imported `.gguf` model, run native inference
        if (modelPath.isNotBlank() && LlamaNativeBridge.isNativeRuntimeAvailable) {
            val llamaPrompt = buildString {
                append("<|begin_of_text|><|start_header_id|>system<|end_header_id|>\n\n")
                append("You are $assistantName, a helpful WBBSE Class 10 Madhyamik personal tutor.\n")
                if (conversationMemoryContext.isNotBlank()) {
                    append("\n[Conversation Memory]\n$conversationMemoryContext\n")
                }
                if (ragContext.isNotBlank()) {
                    append("\n[WBBSE Textbook Context]\n$ragContext\n")
                }
                append("<|eot_id|><|start_header_id|>user<|end_header_id|>\n\n")
                append(query)
                append("<|eot_id|><|start_header_id|>assistant<|end_header_id|>\n\n")
            }
            val nativeOut = LlamaNativeBridge.generateNativeIfLoaded(llamaPrompt, getLlamaConfig())
            if (!nativeOut.isNullOrBlank()) {
                return nativeOut.trim()
            }
        }

        if (ragContext.isNotBlank()) {
            val followUpPrefix = if (isFollowUpQuery && previousUserTurns.isNotEmpty()) {
                "আগের প্রশ্নের সূত্র ধরে ($assistantName মেমোরি): "
            } else {
                ""
            }
            val uploadTipSuffix = if (modelFileName.isBlank()) {
                "\n\n💡 টিপস: 'স্মার্ট সেটিংস' থেকে তোমার লোকাল .gguf বা .bin অফলাইন মডেল (সর্বোচ্চ ৫০০ MB) আপলোড করে নিলে অফলাইন মডেলটিও সরাসরি সক্রিয় হবে।"
            } else {
                ""
            }
            return "$followUpPrefix$ragContext$uploadTipSuffix"
        }

        val activeModelBadge = if (modelFileName.isNotBlank()) {
            "$modelFileName • $modelSizeLabel"
        } else {
            "WBBSE অফলাইন ইঞ্জিন • মডেল আপলোড বাকি"
        }
        val uploadPromptNote = if (modelFileName.isBlank()) {
            " (💡 অফলাইন মডেল ব্যবহারের জন্য 'স্মার্ট সেটিংস'-এ গিয়ে তোমার .gguf বা .bin মডেল ফাইলটি আপলোড করে নাও।)"
        } else {
            ""
        }
        return if (previousUserTurns.isNotEmpty()) {
            "[$assistantName • $activeModelBadge]: তোমার আগের প্রশ্ন (\"${previousUserTurns.last().content.take(36)}\") এবং বর্তমান প্রশ্ন (\"$query\") অনুযায়ী মাধ্যমিক পাঠ্যবইয়ের মূল পয়েন্ট হলো—অধ্যায়ের সংজ্ঞা, মূল সূত্র ও উদাহরণ স্পষ্টভাবে পয়েন্ট করে অনুশীলন করা। তুমি কি ভৌতবিজ্ঞান, জীবনবিজ্ঞান, গণিত, ইতিহাস বা ভূগোলের কোনো নির্দিষ্ট অধ্যায়ের নাম বলবে?$uploadPromptNote"
        } else {
            "[$assistantName • $activeModelBadge]: আমি তোমার প্রশ্নটি (\"$query\") পেয়েছি। মাধ্যমিকের যেকোনো অধ্যায়ের সংজ্ঞা, সূত্র বা টপিক (যেমন বয়েলের সূত্র, ওহমের সূত্র, সালোকসংশ্লেষ, নিউরন, দ্বিঘাত সমীকরণ, সাঁওতাল বিদ্রোহ বা পর্যায়ন) লিখলে কিংবা মাইকে বললে আমি সাথে সাথে বুঝিয়ে দেব!$uploadPromptNote"
        }
    }

    private fun findBestOfflineTextbookAndNotesContext(
        query: String,
        history: List<PersonalAssistantChatMessage>,
        masterNotes: List<MasterDataEntity>
    ): String {
        val tokens = query
            .lowercase(Locale.ROOT)
            .split(Regex("[\\s,।?!:;()\"'—–-]+"))
            .filter { it.length >= 2 }

        if (tokens.isEmpty()) return ""

        // 1. Search `wbbse_class10_textbooks.json` entries first
        val bestJsonChapter = offlineTextbookJsonEntries
            .map { entry ->
                val keywordBoost = entry.keywords.count { kw ->
                    val kwLower = kw.lowercase(Locale.ROOT)
                    query.lowercase(Locale.ROOT).contains(kwLower) || tokens.any { kwLower.contains(it) }
                } * 6
                val haystack = buildString {
                    append(entry.bookTitleBn).append(' ')
                    append(entry.chapterTitleBn).append(' ')
                    append(entry.keywords.joinToString(" ")).append(' ')
                    append(entry.keyDefinitions.joinToString(" ")).append(' ')
                    append(entry.formulasAndFacts.joinToString(" ")).append(' ')
                    append(entry.summaryBn)
                }.lowercase(Locale.ROOT)
                val tokenHits = tokens.count { token -> haystack.contains(token) } * 3
                entry to (keywordBoost + tokenHits)
            }
            .maxByOrNull { it.second }
            ?.takeIf { it.second >= 4 }
            ?.first

        if (bestJsonChapter != null) {
            val matchingDef = bestJsonChapter.keyDefinitions.firstOrNull { def ->
                tokens.any { tok -> def.lowercase(Locale.ROOT).contains(tok) }
            } ?: bestJsonChapter.keyDefinitions.firstOrNull()

            val matchingFormula = bestJsonChapter.formulasAndFacts.firstOrNull { fact ->
                tokens.any { tok -> fact.lowercase(Locale.ROOT).contains(tok) }
            } ?: bestJsonChapter.formulasAndFacts.firstOrNull()

            return buildString {
                append("${bestJsonChapter.bookTitleBn} (অধ্যায় ${bestJsonChapter.chapterNumber}: ${bestJsonChapter.chapterTitleBn}, ${bestJsonChapter.pageRangeBn}): ")
                if (!matchingDef.isNullOrBlank()) {
                    append(matchingDef).append(" ")
                } else {
                    append(bestJsonChapter.summaryBn).append(" ")
                }
                if (!matchingFormula.isNullOrBlank()) {
                    append("গুরুত্বপূর্ণ সূত্র ও তথ্য: $matchingFormula।")
                }
            }.trim()
        }

        // 2. Search Page-by-Page `WbbseOfficialTextbookBank`
        val bestPageMatch = WbbseOfficialTextbookBank.allTextbooks
            .flatMap { book ->
                book.chapters.flatMap { ch ->
                    ch.pages.map { page -> Triple(book, ch, page) }
                }
            }
            .map { (book, ch, page) ->
                val text = "${ch.titleBn} ${page.pageHeadingBn} ${page.keyDefinitions.joinToString(" ")} ${page.formulasAndFacts.joinToString(" ")} ${page.paragraphs.joinToString(" ")}".lowercase(Locale.ROOT)
                val score = tokens.count { tok -> text.contains(tok) } * 3 +
                    if (page.pageHeadingBn.lowercase(Locale.ROOT).let { h -> tokens.any { h.contains(it) } }) 5 else 0
                Triple(book, ch, page) to score
            }
            .maxByOrNull { it.second }
            ?.takeIf { it.second >= 5 }
            ?.first

        if (bestPageMatch != null) {
            val (book, ch, page) = bestPageMatch
            val defText = page.keyDefinitions.firstOrNull() ?: page.paragraphs.firstOrNull().orEmpty()
            val formulaText = page.formulasAndFacts.firstOrNull().orEmpty()
            return buildString {
                append("${book.bookTitleBn} (${ch.titleBn}, পৃষ্ঠা ${page.pageNumberBn}): ")
                append(defText.take(260))
                if (formulaText.isNotBlank()) {
                    append(" মূল তথ্য: ").append(formulaText)
                }
            }.trim()
        }

        // 3. Search Room Master Notes
        val bestNote = masterNotes
            .map { note ->
                val haystack = "${note.topicTitle} ${note.content} ${note.keywords} ${note.keyFormulaOrFact}".lowercase(Locale.ROOT)
                val score = tokens.count { token -> haystack.contains(token) } * 3 +
                    if (note.topicTitle.lowercase(Locale.ROOT).contains(query.lowercase(Locale.ROOT).take(8))) 5 else 0
                note to score
            }
            .maxByOrNull { it.second }
            ?.takeIf { it.second > 0 }
            ?.first

        if (bestNote != null) {
            return "${bestNote.topicTitle}: ${bestNote.content.take(320)} মূল তথ্য: ${bestNote.keyFormulaOrFact}"
        }

        return ""
    }

    private fun loadOfflineTextbookJsonDatabase(): List<OfflineWbbseJsonChapterEntry> {
        return runCatching {
            val jsonText = appContext.assets.open(TEXTBOOK_JSON_ASSET_NAME)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JSONObject(jsonText)
            val booksArr = root.optJSONArray("textbooks") ?: return emptyList()
            buildList {
                for (i in 0 until booksArr.length()) {
                    val bookObj = booksArr.optJSONObject(i) ?: continue
                    val subjectId = bookObj.optString("subjectId")
                    val bookTitleBn = bookObj.optString("bookTitleBn")
                    val chaptersArr = bookObj.optJSONArray("chapters") ?: continue
                    for (j in 0 until chaptersArr.length()) {
                        val chObj = chaptersArr.optJSONObject(j) ?: continue
                        add(
                            OfflineWbbseJsonChapterEntry(
                                subjectId = subjectId,
                                bookTitleBn = bookTitleBn,
                                chapterNumber = chObj.optInt("chapterNumber", j + 1),
                                chapterTitleBn = chObj.optString("chapterTitleBn"),
                                pageRangeBn = chObj.optString("pageRangeBn"),
                                keywords = chObj.optJSONArray("keywords").toStringList(),
                                keyDefinitions = chObj.optJSONArray("keyDefinitions").toStringList(),
                                formulasAndFacts = chObj.optJSONArray("formulasAndFacts").toStringList(),
                                summaryBn = chObj.optString("summaryBn")
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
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

    private fun resolveFileName(uri: Uri): String {
        var displayName = ""
        runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        displayName = cursor.getString(idx).orEmpty()
                    }
                }
            }
        }
        if (displayName.isBlank()) {
            displayName = uri.lastPathSegment?.substringAfterLast('/') ?: "offline_assistant_model.gguf"
        }
        return displayName
    }

    private fun queryFileSize(uri: Uri): Long {
        var size = 0L
        runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0) {
                        size = cursor.getLong(idx)
                    }
                }
            }
        }
        return size
    }

    private fun persistMessagesAsync(messages: List<PersonalAssistantChatMessage>) {
        scope.launch(Dispatchers.IO) {
            persistMessages(messages)
        }
    }

    private fun persistMessages(messages: List<PersonalAssistantChatMessage>) {
        runCatching {
            val arr = JSONArray()
            messages.takeLast(60).forEach { msg ->
                arr.put(
                    JSONObject().apply {
                        put("id", msg.id)
                        put("role", msg.role)
                        put("content", msg.content)
                        put("timestampMs", msg.timestampMs)
                    }
                )
            }
            memoryFile.writeText(arr.toString(), Charsets.UTF_8)
        }
    }

    private fun readPersistedMessages(): List<PersonalAssistantChatMessage> {
        if (!memoryFile.exists()) return emptyList()
        return runCatching {
            val raw = memoryFile.readText(Charsets.UTF_8)
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val content = obj.optString("content").trim()
                    if (content.isNotBlank()) {
                        add(
                            PersonalAssistantChatMessage(
                                id = obj.optLong("id", System.currentTimeMillis() + i),
                                role = obj.optString("role", "assistant"),
                                content = content,
                                timestampMs = obj.optLong("timestampMs", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun destroy() {
        assistantSpeechRecognizer.destroy()
    }

    companion object {
        private const val PREFS_NAME = "eduai_personal_ai_assistant_prefs"
        private const val KEY_ENABLED = "personal_ai_enabled"
        private const val KEY_ASSISTANT_NAME = "personal_ai_name"
        private const val KEY_VOICE_GENDER = "personal_ai_voice_gender"
        private const val KEY_MODEL_NAME = "personal_ai_model_name"
        private const val KEY_MODEL_PATH = "personal_ai_model_path"
        private const val KEY_MODEL_SIZE = "personal_ai_model_size"
        private const val TEXTBOOK_JSON_ASSET_NAME = "wbbse_class10_textbooks.json"
        private const val PERSONAL_ASSISTANT_TTS_MSG_ID = 9_800_000L

        /**
         * Maximum supported local `.gguf` / `.bin` model size: 500 MB (comfortably supporting ~355 MB Qwen2.5 models).
         */
        const val MAX_MODEL_SIZE_BYTES: Long = 500L * 1024L * 1024L
    }
}
