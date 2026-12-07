package com.example.data.speech

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.model.TtsVoiceOption
import com.example.model.TtsVoiceSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class TtsUiState(
    val isEngineReady: Boolean = false,
    val speakingMessageId: Long? = null,
    val activeLocaleTag: String? = null,
    val availableBengaliVoices: List<TtsVoiceOption> = emptyList(),
    val availableEnglishVoices: List<TtsVoiceOption> = emptyList()
)

data class PodcastUiState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val currentTitle: String = "",
    val currentSubtitle: String = "",
    val speed: Float = 1.0f
)

/**
 * Offline-capable Android TextToSpeech controller supporting:
 * - Automatic Bengali (`bn-IN`) and English (`en-US`) language detection
 * - Real device voice discovery via `TextToSpeech.getVoices()`
 * - Persistent user-selected Bengali/English voices, speech rate (`0.7x..1.5x`), and pitch (`0.8..1.2`)
 */
class EduTtsManager(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var lastUtteranceIdForCurrentMessage: String? = null
    private var cachedVoiceByName: Map<String, Voice> = emptyMap()
    private var completionCallback: (() -> Unit)? = null

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    private val _podcastState = MutableStateFlow(PodcastUiState())
    val podcastState: StateFlow<PodcastUiState> = _podcastState.asStateFlow()

    // Chunk-level bookmark for background Podcast Play/Pause/Resume and live speed toggle
    private var podcastChunks: List<String> = emptyList()
    private var podcastChunkIndex: Int = 0
    private var podcastPreferBengali: Boolean = true
    private var podcastSettings: TtsVoiceSettings = TtsVoiceSettings()
    private var isPodcastModeActive: Boolean = false

    init {
        tts = TextToSpeech(appContext, this)
        PodcastServiceBridge.onTogglePlayPauseRequested = {
            if (_podcastState.value.isPlaying) {
                pausePodcast()
            } else if (_podcastState.value.isPaused) {
                resumePodcast()
            }
        }
        PodcastServiceBridge.onStopRequested = {
            stopPodcast()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            runCatching {
                tts?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
            }
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    if (utteranceId != null && utteranceId.startsWith("podcast_chunk_")) {
                        utteranceId.removePrefix("podcast_chunk_").toIntOrNull()?.let { idx ->
                            podcastChunkIndex = idx
                        }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    if (utteranceId == lastUtteranceIdForCurrentMessage) {
                        val callback = completionCallback
                        completionCallback = null
                        _state.update { it.copy(speakingMessageId = null, activeLocaleTag = null) }
                        if (isPodcastModeActive && utteranceId?.startsWith("podcast_chunk_") == true) {
                            isPodcastModeActive = false
                            podcastChunkIndex = 0
                            _podcastState.update { it.copy(isPlaying = false, isPaused = false) }
                            PodcastAudioService.stopService(appContext)
                        }
                        callback?.invoke()
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    completionCallback = null
                    _state.update { it.copy(speakingMessageId = null, activeLocaleTag = null) }
                    if (isPodcastModeActive) {
                        isPodcastModeActive = false
                        _podcastState.update { it.copy(isPlaying = false, isPaused = false) }
                        PodcastAudioService.stopService(appContext)
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    Log.w(TAG, "TTS utterance error code=$errorCode for $utteranceId")
                    completionCallback = null
                    _state.update { it.copy(speakingMessageId = null, activeLocaleTag = null) }
                    if (isPodcastModeActive) {
                        isPodcastModeActive = false
                        _podcastState.update { it.copy(isPlaying = false, isPaused = false) }
                        PodcastAudioService.stopService(appContext)
                    }
                }
            })
            _state.update { it.copy(isEngineReady = true) }
            refreshVoices()
        } else {
            Log.e(TAG, "TextToSpeech initialization failed with status=$status")
            _state.update { it.copy(isEngineReady = false) }
        }
    }

    /**
     * Queries installed voices from `TextToSpeech.getVoices()` and categorizes Bengali (`bn-IN` / `bn`)
     * and English (`en-US` / `en`) voices with readable labels.
     */
    fun refreshVoices() {
        val engine = tts ?: return
        if (!_state.value.isEngineReady) return

        val rawVoices: Set<Voice> = try {
            engine.voices.orEmpty()
        } catch (e: Exception) {
            Log.w(TAG, "Unable to query TextToSpeech.getVoices()", e)
            emptySet()
        }

        cachedVoiceByName = rawVoices.associateBy { it.name }

        val bengaliVoices = rawVoices
            .filter { voice ->
                val lang = voice.locale?.language?.lowercase(Locale.ROOT)
                lang == "bn"
            }
            .sortedWith(
                compareByDescending<Voice> { it.locale?.country.equals("IN", ignoreCase = true) }
                    .thenBy { it.isNetworkConnectionRequired }
                    .thenBy { it.name }
            )
            .mapIndexed { idx, voice -> toVoiceOption(voice, index = idx + 1, langLabel = "বাংলা") }

        val englishVoices = rawVoices
            .filter { voice ->
                val lang = voice.locale?.language?.lowercase(Locale.ROOT)
                val country = voice.locale?.country?.uppercase(Locale.ROOT)
                lang == "en" && (country == "US" || country == "IN" || country == "GB")
            }
            .sortedWith(
                compareByDescending<Voice> { it.locale?.country.equals("US", ignoreCase = true) }
                    .thenBy { it.isNetworkConnectionRequired }
                    .thenBy { it.name }
            )
            .take(24)
            .mapIndexed { idx, voice -> toVoiceOption(voice, index = idx + 1, langLabel = "English") }

        _state.update {
            it.copy(
                availableBengaliVoices = bengaliVoices,
                availableEnglishVoices = englishVoices
            )
        }
    }

    /**
     * Toggles voice playback for [messageId] using the user's saved [settings].
     */
    fun toggleSpeak(
        messageId: Long,
        rawText: String,
        settings: TtsVoiceSettings
    ): Boolean {
        val engine = tts ?: return false
        if (!_state.value.isEngineReady) return false

        if (_state.value.speakingMessageId == messageId) {
            stop()
            return true
        }

        val cleaned = sanitizeForSpeech(rawText)
        if (cleaned.isBlank()) return false

        val isBengali = detectBengaliScript(cleaned)
        return speakInternal(
            engine = engine,
            messageId = messageId,
            cleanedText = cleaned,
            preferBengali = isBengali,
            settings = settings
        )
    }

    /**
     * Plays or stops a short sample voice preview in Bengali (`bn-IN`) or English (`en-US`)
     * using the currently selected voice, speech rate, and pitch.
     */
    fun toggleTestPreview(
        preferBengali: Boolean,
        settings: TtsVoiceSettings
    ): Boolean {
        val engine = tts ?: return false
        if (!_state.value.isEngineReady) return false

        val previewId = if (preferBengali) TEST_PREVIEW_BN_ID else TEST_PREVIEW_EN_ID
        if (_state.value.speakingMessageId == previewId) {
            stop()
            return true
        }

        val sampleText = if (preferBengali) {
            "নমস্কার! আমি EduAI ক্লাস ১০। পশ্চিমবঙ্গ বোর্ডের মাধ্যমিক প্রস্তুতিতে আমি তোমার সাথে আছি।"
        } else {
            "Hello! I am EduAI Class 10, ready to help you prepare for your West Bengal Madhyamik exams."
        }

        return speakInternal(
            engine = engine,
            messageId = previewId,
            cleanedText = sampleText,
            preferBengali = preferBengali,
            settings = settings
        )
    }

    /**
     * Plays an audio revision track with custom [speedOverride] (e.g., 0.8x, 1.0x, 1.25x)
     * and invokes [onComplete] automatically when finished for continuous podcast-style listening.
     */
    fun speakRevisionTrack(
        trackMessageId: Long,
        rawText: String,
        settings: TtsVoiceSettings,
        speedOverride: Float,
        onComplete: () -> Unit
    ): Boolean {
        val engine = tts ?: return false
        if (!_state.value.isEngineReady) return false

        val cleaned = sanitizeForSpeech(rawText)
        if (cleaned.isBlank()) return false

        val isBengali = detectBengaliScript(cleaned)
        val effectiveSettings = settings.copy(speechRate = speedOverride.coerceIn(0.7f, 1.5f))
        return speakInternal(
            engine = engine,
            messageId = trackMessageId,
            cleanedText = cleaned,
            preferBengali = isBengali,
            settings = effectiveSettings,
            onComplete = onComplete
        )
    }

    /**
     * Plays a background-capable offline TTS Podcast (continues when screen is locked via PodcastAudioService).
     */
    fun startPodcast(
        title: String,
        subtitle: String,
        rawText: String,
        settings: TtsVoiceSettings,
        speed: Float = _podcastState.value.speed
    ): Boolean {
        val engine = tts ?: return false
        if (!_state.value.isEngineReady) return false

        val cleaned = sanitizeForSpeech(rawText)
        if (cleaned.isBlank()) return false

        val chunks = splitIntoChunks(cleaned, maxChunkChars = 340)
        if (chunks.isEmpty()) return false

        podcastChunks = chunks
        podcastChunkIndex = 0
        podcastPreferBengali = detectBengaliScript(cleaned)
        podcastSettings = settings
        val safeSpeed = speed.coerceIn(0.75f, 1.5f)
        _podcastState.value = PodcastUiState(
            isPlaying = true,
            isPaused = false,
            currentTitle = title,
            currentSubtitle = subtitle,
            speed = safeSpeed
        )
        return speakPodcastFromIndex(engine, startIndex = 0, speed = safeSpeed)
    }

    fun pausePodcast() {
        if (!_podcastState.value.isPlaying) return
        completionCallback = null
        tts?.stop()
        lastUtteranceIdForCurrentMessage = null
        _state.update { it.copy(speakingMessageId = null, activeLocaleTag = null) }
        _podcastState.update { it.copy(isPlaying = false, isPaused = true) }
        val snap = _podcastState.value
        PodcastAudioService.syncState(
            context = appContext,
            title = snap.currentTitle.ifBlank { "EduAI পডকাস্ট" },
            subtitle = snap.currentSubtitle,
            isPlaying = false,
            speed = snap.speed
        )
    }

    fun resumePodcast(): Boolean {
        val engine = tts ?: return false
        if (!_state.value.isEngineReady || podcastChunks.isEmpty()) return false
        val safeIndex = podcastChunkIndex.coerceIn(0, podcastChunks.lastIndex)
        val speed = _podcastState.value.speed
        _podcastState.update { it.copy(isPlaying = true, isPaused = false) }
        return speakPodcastFromIndex(engine, startIndex = safeIndex, speed = speed)
    }

    fun setPodcastSpeed(speed: Float, settings: TtsVoiceSettings) {
        val safeSpeed = speed.coerceIn(0.75f, 1.5f)
        podcastSettings = settings
        val wasPlaying = _podcastState.value.isPlaying
        _podcastState.update { it.copy(speed = safeSpeed) }
        if (wasPlaying) {
            val engine = tts ?: return
            speakPodcastFromIndex(
                engine = engine,
                startIndex = podcastChunkIndex.coerceIn(0, (podcastChunks.lastIndex).coerceAtLeast(0)),
                speed = safeSpeed
            )
        }
    }

    fun stopPodcast() {
        isPodcastModeActive = false
        podcastChunks = emptyList()
        podcastChunkIndex = 0
        _podcastState.update { it.copy(isPlaying = false, isPaused = false) }
        PodcastAudioService.stopService(appContext)
        stop()
    }

    private fun speakPodcastFromIndex(
        engine: TextToSpeech,
        startIndex: Int,
        speed: Float
    ): Boolean {
        if (podcastChunks.isEmpty() || startIndex !in podcastChunks.indices) return false

        val appliedLocaleTag = applyVoiceOrLocale(
            engine = engine,
            preferBengali = podcastPreferBengali,
            preferredVoiceName = if (podcastPreferBengali) podcastSettings.bengaliVoiceName else podcastSettings.englishVoiceName
        )
        engine.setSpeechRate(speed.coerceIn(0.75f, 1.5f))
        engine.setPitch(podcastSettings.pitch.coerceIn(0.8f, 1.2f))

        completionCallback = null
        engine.stop()
        isPodcastModeActive = true
        val lastUid = "podcast_chunk_${podcastChunks.lastIndex}"
        lastUtteranceIdForCurrentMessage = lastUid
        _state.update {
            it.copy(
                speakingMessageId = PODCAST_MESSAGE_ID,
                activeLocaleTag = appliedLocaleTag
            )
        }

        val snap = _podcastState.value
        PodcastAudioService.syncState(
            context = appContext,
            title = snap.currentTitle.ifBlank { "EduAI পডকাস্ট রিভিশন" },
            subtitle = snap.currentSubtitle.ifBlank { "অফলাইন অডিও পডকাস্ট" },
            isPlaying = true,
            speed = speed
        )

        for (idx in startIndex..podcastChunks.lastIndex) {
            val mode = if (idx == startIndex) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(podcastChunks[idx], mode, null, "podcast_chunk_$idx")
        }
        return true
    }

    fun stop() {
        completionCallback = null
        tts?.stop()
        lastUtteranceIdForCurrentMessage = null
        _state.update { it.copy(speakingMessageId = null, activeLocaleTag = null) }
        if (isPodcastModeActive) {
            isPodcastModeActive = false
            _podcastState.update { it.copy(isPlaying = false, isPaused = false) }
            PodcastAudioService.stopService(appContext)
        }
    }

    fun shutdown() {
        PodcastServiceBridge.onTogglePlayPauseRequested = null
        PodcastServiceBridge.onStopRequested = null
        stopPodcast()
        tts?.shutdown()
        tts = null
    }

    private fun speakInternal(
        engine: TextToSpeech,
        messageId: Long,
        cleanedText: String,
        preferBengali: Boolean,
        settings: TtsVoiceSettings,
        onComplete: (() -> Unit)? = null
    ): Boolean {
        val appliedLocaleTag = applyVoiceOrLocale(
            engine = engine,
            preferBengali = preferBengali,
            preferredVoiceName = if (preferBengali) settings.bengaliVoiceName else settings.englishVoiceName
        )

        engine.setSpeechRate(settings.speechRate.coerceIn(0.7f, 1.5f))
        engine.setPitch(settings.pitch.coerceIn(0.8f, 1.2f))

        val chunks = splitIntoChunks(cleanedText, maxChunkChars = 900)
        if (chunks.isEmpty()) return false

        completionCallback = null
        engine.stop()
        val lastId = "msg_${messageId}_chunk_${chunks.lastIndex}"
        lastUtteranceIdForCurrentMessage = lastId
        completionCallback = onComplete
        _state.update {
            it.copy(
                speakingMessageId = messageId,
                activeLocaleTag = appliedLocaleTag
            )
        }

        chunks.forEachIndexed { idx, chunk ->
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val uid = "msg_${messageId}_chunk_$idx"
            engine.speak(chunk, mode, null, uid)
        }
        return true
    }

    private fun applyVoiceOrLocale(
        engine: TextToSpeech,
        preferBengali: Boolean,
        preferredVoiceName: String?
    ): String {
        if (!preferredVoiceName.isNullOrBlank()) {
            val targetVoice = cachedVoiceByName[preferredVoiceName]
                ?: runCatching { engine.voices?.firstOrNull { it.name == preferredVoiceName } }.getOrNull()
            if (targetVoice != null) {
                val res = runCatching { engine.setVoice(targetVoice) }.getOrDefault(TextToSpeech.ERROR)
                if (res == TextToSpeech.SUCCESS) {
                    return targetVoice.locale?.toLanguageTag() ?: preferredVoiceName
                }
            }
        }
        return configureBestLocale(engine, preferBengali)
    }

    private fun toVoiceOption(voice: Voice, index: Int, langLabel: String): TtsVoiceOption {
        val localeTag = voice.locale?.toLanguageTag() ?: "default"
        val lower = voice.name.lowercase(Locale.ROOT)
        val styleHint = when {
            lower.contains("female") || lower.contains("bnf") || lower.contains("sfg") || lower.contains("tpf") -> "Female"
            lower.contains("male") || lower.contains("bnm") || lower.contains("iom") || lower.contains("tpd") -> "Male"
            else -> "Voice $index"
        }
        val modeTag = if (voice.isNetworkConnectionRequired) "Online" else "Offline"
        val shortCode = voice.name.substringAfter("-x-", voice.name).take(14)
        return TtsVoiceOption(
            voiceName = voice.name,
            displayLabel = "$langLabel ($localeTag) • $styleHint [$shortCode] ($modeTag)",
            localeTag = localeTag,
            isNetworkRequired = voice.isNetworkConnectionRequired
        )
    }

    private fun detectBengaliScript(text: String): Boolean {
        var bengaliCount = 0
        var latinCount = 0
        for (ch in text) {
            when {
                ch in '\u0980'..'\u09FF' -> bengaliCount++
                ch in 'A'..'Z' || ch in 'a'..'z' -> latinCount++
            }
        }
        val totalLetters = bengaliCount + latinCount
        if (totalLetters == 0) return false
        return bengaliCount >= 4 && (bengaliCount.toFloat() / totalLetters.toFloat()) >= 0.15f
    }

    private fun configureBestLocale(engine: TextToSpeech, preferBengali: Boolean): String {
        val candidates = if (preferBengali) {
            listOf(
                Locale.Builder().setLanguage("bn").setRegion("IN").build(),
                Locale.Builder().setLanguage("bn").setRegion("BD").build(),
                Locale.US
            )
        } else {
            listOf(
                Locale.US,
                Locale.Builder().setLanguage("en").setRegion("IN").build()
            )
        }

        for (locale in candidates) {
            val result = engine.setLanguage(locale)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                return locale.toLanguageTag()
            }
        }
        return Locale.getDefault().toLanguageTag()
    }

    /**
     * Natural Human-Like Male & Female Voice Engine (TTS):
     * - Queries `TextToSpeech.getVoices()` to prioritize high-quality / neural voices (`bn-IN` / `bn-BD` and `en-IN`)
     *   matching the selected Male or Female gender profile rather than only artificially shifting pitch.
     * - Applies natural conversational pacing (`speechRate = 0.96f`, subtle natural pitch `0.95f` for Male and `1.06f` for Female).
     * - Strips markdown symbols and emojis before speaking aloud so sentences flow smoothly like a real human tutor.
     */
    fun speakWithNaturalGenderProfile(
        messageId: Long,
        rawText: String,
        isMale: Boolean,
        speechRate: Float = 0.96f,
        pitch: Float = if (isMale) 0.95f else 1.06f
    ): Boolean {
        val engine = tts ?: return false
        if (!_state.value.isEngineReady) return false

        if (_state.value.speakingMessageId == messageId) {
            stop()
            return true
        }

        val cleaned = sanitizeForNaturalHumanSpeech(rawText)
        if (cleaned.isBlank()) return false

        val preferBengali = detectBengaliScript(cleaned)
        val matchedVoice = selectBestNaturalGenderVoice(
            engine = engine,
            preferBengali = preferBengali,
            isMale = isMale
        )

        val appliedLocaleTag = if (matchedVoice != null) {
            val res = runCatching { engine.setVoice(matchedVoice) }.getOrDefault(TextToSpeech.ERROR)
            if (res == TextToSpeech.SUCCESS) {
                matchedVoice.locale?.toLanguageTag() ?: matchedVoice.name
            } else {
                configureBestLocale(engine, preferBengali)
            }
        } else {
            configureBestLocale(engine, preferBengali)
        }

        engine.setSpeechRate(speechRate.coerceIn(0.75f, 1.35f))
        engine.setPitch(pitch.coerceIn(0.85f, 1.18f))

        val chunks = splitIntoChunks(cleaned, maxChunkChars = 850)
        if (chunks.isEmpty()) return false

        completionCallback = null
        engine.stop()
        val lastId = "msg_${messageId}_chunk_${chunks.lastIndex}"
        lastUtteranceIdForCurrentMessage = lastId
        _state.update {
            it.copy(
                speakingMessageId = messageId,
                activeLocaleTag = appliedLocaleTag
            )
        }

        chunks.forEachIndexed { idx, chunk ->
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val uid = "msg_${messageId}_chunk_$idx"
            engine.speak(chunk, mode, null, uid)
        }
        return true
    }

    /**
     * Queries `TextToSpeech.getVoices()` and selects the best high-quality / neural voice
     * for `bn-IN` / `bn-BD` (or `en-IN` / `en`) matching the target Male or Female gender profile.
     */
    private fun selectBestNaturalGenderVoice(
        engine: TextToSpeech,
        preferBengali: Boolean,
        isMale: Boolean
    ): Voice? {
        val rawVoices: Set<Voice> = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
        if (rawVoices.isEmpty()) return null

        val languageMatches = rawVoices.filter { voice ->
            val lang = voice.locale?.language?.lowercase(Locale.ROOT).orEmpty()
            if (preferBengali) {
                lang == "bn"
            } else {
                lang == "en"
            }
        }
        if (languageMatches.isEmpty()) return null

        return languageMatches.maxByOrNull { voice ->
            scoreVoiceForNaturalGender(voice, preferBengali, isMale)
        }
    }

    private fun scoreVoiceForNaturalGender(
        voice: Voice,
        preferBengali: Boolean,
        isMale: Boolean
    ): Int {
        var score = 0
        val nameLower = voice.name.lowercase(Locale.ROOT)
        val featuresLower = runCatching {
            voice.features?.joinToString(" ")?.lowercase(Locale.ROOT).orEmpty()
        }.getOrDefault("")
        val combined = "$nameLower $featuresLower"
        val country = voice.locale?.country?.uppercase(Locale.ROOT).orEmpty()

        // 1. Prioritize regional accent (bn-IN / bn-BD for Bengali, en-IN for English)
        if (preferBengali) {
            when (country) {
                "IN" -> score += 45
                "BD" -> score += 38
                else -> score += 15
            }
        } else {
            when (country) {
                "IN" -> score += 45
                "GB" -> score += 28
                "US" -> score += 24
                else -> score += 10
            }
        }

        // 2. Prioritize matching Male or Female voice profile markers from Google TTS / Android TTS voices
        val hasMaleMarker = combined.contains("male") && !combined.contains("female") ||
            nameLower.contains("bnm") ||
            nameLower.contains("iom") ||
            nameLower.contains("tpd") ||
            nameLower.contains("-end") ||
            nameLower.contains("-enc") ||
            nameLower.contains("wavenet-b") ||
            nameLower.contains("wavenet-d") ||
            nameLower.contains("neural2-b") ||
            nameLower.contains("neural2-d")

        val hasFemaleMarker = combined.contains("female") ||
            nameLower.contains("bnf") ||
            nameLower.contains("sfg") ||
            nameLower.contains("tpf") ||
            nameLower.contains("-ena") ||
            nameLower.contains("-enb") ||
            nameLower.contains("wavenet-a") ||
            nameLower.contains("wavenet-c") ||
            nameLower.contains("neural2-a") ||
            nameLower.contains("neural2-c")

        if (isMale) {
            when {
                hasMaleMarker -> score += 70
                hasFemaleMarker -> score -= 45
            }
        } else {
            when {
                hasFemaleMarker -> score += 70
                hasMaleMarker -> score -= 45
            }
        }

        // 3. Prioritize high-quality / neural voices
        when {
            voice.quality >= Voice.QUALITY_VERY_HIGH -> score += 35
            voice.quality >= Voice.QUALITY_HIGH -> score += 25
            voice.quality >= Voice.QUALITY_NORMAL -> score += 12
        }
        if (combined.contains("neural") || combined.contains("wavenet") || combined.contains("enhanced") || combined.contains("network")) {
            score += 20
        }
        if (!voice.isNetworkConnectionRequired) {
            score += 10
        }
        return score
    }

    /**
     * Strips markdown formatting (`**`, `*`, `#`, `` ` ``, `_`, `~`, `[...]`), bullet characters,
     * and all Unicode emojis/pictographs before speaking aloud so sentences flow smoothly like a real human tutor.
     */
    fun sanitizeForNaturalHumanSpeech(raw: String): String {
        return raw
            // Strip surrogate-pair emojis and miscellaneous symbols/dingbats
            .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), " ")
            .replace(Regex("[\\u2600-\\u27BF\\uFE0F\\u200D]+"), " ")
            // Strip markdown syntax and decorative bullets
            .replace(Regex("\\*\\*|__|``|`"), "")
            .replace(Regex("(?m)^\\s*[-*+•🔹🔸📌🎯💡📝📖🤖✅❌⚠️🔊🎙️💬]+\\s*"), "")
            .replace(Regex("[*#_~•🔹📘📌🎯📎💡🌐ℹ️✅❌🔊📷✍️📊📝⚠️🤖🎙️💬]"), " ")
            // Replace bracketed prefixes like [AI]: or [অধ্যায় ১] with smooth pauses
            .replace(Regex("\\[[^\\]]{1,36}\\]:?"), " ")
            .replace("|", ", ")
            .replace("—", ", ")
            .replace("–", ", ")
            .replace("→", " থেকে ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun sanitizeForSpeech(raw: String): String {
        return sanitizeForNaturalHumanSpeech(raw)
    }

    private fun splitIntoChunks(text: String, maxChunkChars: Int): List<String> {
        if (text.length <= maxChunkChars) return listOf(text)
        val result = mutableListOf<String>()
        var start = 0
        while (start < text.length) {
            val end = (start + maxChunkChars).coerceAtMost(text.length)
            if (end == text.length) {
                result.add(text.substring(start, end).trim())
                break
            }
            val splitAt = text.lastIndexOfAny(charArrayOf('।', '.', '!', '?', '\n', ' '), end)
                .takeIf { it > start + 100 } ?: end
            result.add(text.substring(start, splitAt).trim())
            start = (splitAt + 1).coerceAtMost(text.length)
        }
        return result.filter { it.isNotBlank() }
    }

    companion object {
        private const val TAG = "EduTtsManager"
        const val TEST_PREVIEW_BN_ID = -101L
        const val TEST_PREVIEW_EN_ID = -102L
        const val PODCAST_MESSAGE_ID = -205L
    }
}
