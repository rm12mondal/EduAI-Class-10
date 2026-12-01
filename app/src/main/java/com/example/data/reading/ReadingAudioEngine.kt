package com.example.data.reading

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.model.ReadingAudioState
import com.example.model.VoiceSpeakerRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

private const val READING_TTS_TAG = "ReadingAudioEngine"

/**
 * Represent a single playable narration chunk with language & speaker voice role.
 */
data class ReadingSpeechUnit(
    val index: Int,
    val text: String,
    val isEnglish: Boolean,
    val speakerRole: VoiceSpeakerRole = VoiceSpeakerRole.NARRATOR,
    val speakerLabel: String = ""
)

/**
 * Zero-bloat, offline + online multi-voice Android TextToSpeech engine dedicated to Reading Learning:
 * - Supports Bengali (`bn-IN` / `bn-BD`) and English (`en-IN` / `en-US`)
 * - Automatically switches pitch & installed male/female voice profile per dialogue line:
 *   - MALE dialogues -> deeper male voice/pitch (`0.78f`–`0.84f`)
 *   - FEMALE dialogues -> higher female voice/pitch (`1.18f`–`1.24f`)
 *   - NARRATOR -> natural clear pitch (`1.0f`)
 * - Supports Play / Pause / Resume from exact segment, live speed control (`0.75x`, `1.0x`, `1.25x`, `1.5x`),
 *   and synchronized highlighting of the currently spoken card.
 */
class ReadingAudioEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null

    private var bnMaleVoice: Voice? = null
    private var bnFemaleVoice: Voice? = null
    private var bnDefaultVoice: Voice? = null
    private var enDefaultVoice: Voice? = null

    private var queue: List<ReadingSpeechUnit> = emptyList()
    private var currentIndex: Int = 0
    private var playbackGeneration: Long = 0L
    private var currentSpeed: Float = 1.0f
    private var currentIsTranslationAudio: Boolean = false

    private val _state = MutableStateFlow(ReadingAudioState())
    val state: StateFlow<ReadingAudioState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(appContext, this)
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
            discoverVoiceProfiles()
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    // Handled eagerly before speak() for zero-latency highlight sync
                }

                override fun onDone(utteranceId: String?) {
                    val parsed = parseUtteranceId(utteranceId) ?: return
                    if (parsed.first != playbackGeneration) return
                    val nextIdx = parsed.second + 1
                    mainHandler.post {
                        if (parsed.first != playbackGeneration) return@post
                        if (nextIdx < queue.size) {
                            speakUnitAt(nextIdx, parsed.first)
                        } else {
                            _state.update {
                                it.copy(
                                    isPlaying = false,
                                    isPaused = false,
                                    activeSegmentIndex = -1,
                                    activeVoiceLabel = ""
                                )
                            }
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    handleUtteranceError(utteranceId)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    Log.w(READING_TTS_TAG, "Reading TTS error code=$errorCode id=$utteranceId")
                    handleUtteranceError(utteranceId)
                }
            })
            _state.update { it.copy(isEngineReady = true) }
        } else {
            Log.e(READING_TTS_TAG, "Reading TextToSpeech init failed: $status")
            _state.update { it.copy(isEngineReady = false) }
        }
    }

    private fun handleUtteranceError(utteranceId: String?) {
        val parsed = parseUtteranceId(utteranceId) ?: return
        if (parsed.first != playbackGeneration) return
        mainHandler.post {
            if (parsed.first != playbackGeneration) return@post
            _state.update {
                it.copy(
                    isPlaying = false,
                    isPaused = false,
                    activeVoiceLabel = ""
                )
            }
        }
    }

    private fun discoverVoiceProfiles() {
        val engine = tts ?: return
        val voices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
        if (voices.isEmpty()) return

        val bnVoices = voices
            .filter { it.locale?.language.equals("bn", ignoreCase = true) }
            .sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }

        if (bnVoices.isNotEmpty()) {
            // Heuristic matching for Google/Samsung Android TTS Bengali voice naming (e.g. bnd/bnx/male/female)
            bnMaleVoice = bnVoices.firstOrNull { v ->
                val n = v.name.lowercase(Locale.ROOT)
                n.contains("male") && !n.contains("female") ||
                    n.contains("-bnd-") || n.contains("-bnx-") || n.contains("bng-m")
            } ?: bnVoices.getOrNull(1) ?: bnVoices.first()

            bnFemaleVoice = bnVoices.firstOrNull { v ->
                val n = v.name.lowercase(Locale.ROOT)
                n.contains("female") ||
                    n.contains("-bnm-") || n.contains("-bna-") || n.contains("-bnb-") || n.contains("bng-f")
            } ?: bnVoices.first()

            bnDefaultVoice = bnVoices.firstOrNull { !it.isNetworkConnectionRequired } ?: bnVoices.first()
        }

        val enVoices = voices
            .filter { it.locale?.language.equals("en", ignoreCase = true) }
            .sortedWith(
                compareBy<Voice> { if (it.isNetworkConnectionRequired) 1 else 0 }
                    .thenBy {
                        when (it.locale?.country?.uppercase(Locale.ROOT)) {
                            "IN" -> 0
                            "US" -> 1
                            "GB" -> 2
                            else -> 3
                        }
                    }
            )
        enDefaultVoice = enVoices.firstOrNull()
    }

    /**
     * Starts speaking a full chapter/list of speech units from [startIndex].
     */
    fun playUnits(
        units: List<ReadingSpeechUnit>,
        startIndex: Int = 0,
        isTranslationAudio: Boolean = false
    ) {
        if (units.isEmpty()) return
        queue = units
        currentIsTranslationAudio = isTranslationAudio
        val safeStart = startIndex.coerceIn(0, units.lastIndex)
        playbackGeneration++
        val gen = playbackGeneration
        tts?.stop()
        speakUnitAt(safeStart, gen)
    }

    fun togglePlayPause(
        fallbackUnits: () -> List<ReadingSpeechUnit>,
        isTranslationAudio: Boolean = false
    ) {
        val st = _state.value
        when {
            st.isPlaying -> pause()
            st.isPaused && queue.isNotEmpty() && currentIsTranslationAudio == isTranslationAudio -> resume()
            else -> playUnits(
                units = fallbackUnits(),
                startIndex = 0,
                isTranslationAudio = isTranslationAudio
            )
        }
    }

    fun pause() {
        if (!_state.value.isPlaying) return
        playbackGeneration++
        tts?.stop()
        _state.update { it.copy(isPlaying = false, isPaused = true) }
    }

    fun resume() {
        if (queue.isEmpty()) return
        val safeIdx = currentIndex.coerceIn(0, queue.lastIndex)
        playbackGeneration++
        speakUnitAt(safeIdx, playbackGeneration)
    }

    fun stop() {
        playbackGeneration++
        tts?.stop()
        currentIndex = 0
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                activeSegmentIndex = -1,
                activeVoiceLabel = ""
            )
        }
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.70f, 1.60f)
        currentSpeed = clamped
        _state.update { it.copy(speed = clamped) }
        // Apply immediately if currently playing by restarting the current unit smoothly
        if (_state.value.isPlaying && queue.isNotEmpty()) {
            val safeIdx = currentIndex.coerceIn(0, queue.lastIndex)
            playbackGeneration++
            speakUnitAt(safeIdx, playbackGeneration)
        }
    }

    private fun speakUnitAt(index: Int, generation: Long) {
        val engine = tts ?: return
        if (!_state.value.isEngineReady || index !in queue.indices) {
            _state.update { it.copy(isPlaying = false, isPaused = false, activeSegmentIndex = -1) }
            return
        }
        val unit = queue[index]
        currentIndex = index

        val cleanText = sanitizeForTts(unit.text)
        if (cleanText.isBlank()) {
            if (index + 1 < queue.size) {
                speakUnitAt(index + 1, generation)
            } else {
                stop()
            }
            return
        }

        // Select language + distinct Male/Female voice profile & pitch
        val resolvedRole = if (!unit.isEnglish && unit.speakerRole == VoiceSpeakerRole.NARRATOR && unit.speakerLabel.isNotBlank()) {
            inferBengaliSpeakerRole(unit.speakerLabel, unit.text)
        } else {
            unit.speakerRole
        }

        if (unit.isEnglish) {
            val enLocale = enDefaultVoice?.locale ?: Locale("en", "IN")
            val langRes = engine.setLanguage(enLocale)
            if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.US)
            }
            enDefaultVoice?.let { runCatching { engine.voice = it } }
            engine.setPitch(1.0f)
        } else {
            val bnLocale = Locale("bn", "IN")
            val langRes = engine.setLanguage(bnLocale)
            if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale("bn", "BD"))
            }
            when (resolvedRole) {
                VoiceSpeakerRole.MALE -> {
                    bnMaleVoice?.let { runCatching { engine.voice = it } }
                    // Deeper, warm male dialogue tone
                    engine.setPitch(0.80f)
                }
                VoiceSpeakerRole.FEMALE -> {
                    bnFemaleVoice?.let { runCatching { engine.voice = it } }
                    // Clear, higher female dialogue tone
                    engine.setPitch(1.22f)
                }
                VoiceSpeakerRole.NARRATOR -> {
                    bnDefaultVoice?.let { runCatching { engine.voice = it } }
                    engine.setPitch(1.0f)
                }
            }
        }

        engine.setSpeechRate(currentSpeed)

        val voiceBadge = when {
            unit.isEnglish -> "English Audio"
            resolvedRole == VoiceSpeakerRole.MALE -> {
                if (unit.speakerLabel.isNotBlank()) "${unit.speakerLabel} • পুরুষ কণ্ঠ" else "পুরুষ কণ্ঠ"
            }
            resolvedRole == VoiceSpeakerRole.FEMALE -> {
                if (unit.speakerLabel.isNotBlank()) "${unit.speakerLabel} • নারী কণ্ঠ" else "নারী কণ্ঠ"
            }
            currentIsTranslationAudio -> "বাংলা অনুবাদ অডিও"
            else -> "বাংলা পাঠক"
        }

        _state.update {
            it.copy(
                isPlaying = true,
                isPaused = false,
                activeSegmentIndex = unit.index,
                totalSegments = queue.size,
                isBengaliTranslationAudio = currentIsTranslationAudio,
                activeVoiceLabel = voiceBadge
            )
        }

        val utteranceId = "reading_${generation}_$index"
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    private fun parseUtteranceId(id: String?): Pair<Long, Int>? {
        if (id == null || !id.startsWith("reading_")) return null
        val parts = id.split("_")
        if (parts.size != 3) return null
        val gen = parts[1].toLongOrNull() ?: return null
        val idx = parts[2].toIntOrNull() ?: return null
        return gen to idx
    }

    private fun sanitizeForTts(raw: String): String {
        return raw
            .replace("**", "")
            .replace("__", "")
            .replace("###", "")
            .replace("##", "")
            .replace("•", ", ")
            .replace("—", ", ")
            .replace("→", " থেকে ")
            .replace("∴", " অতএব ")
            .replace("∵", " যেহেতু ")
            .replace("√", " রুট ")
            .replace("²", " স্কোয়ার ")
            .replace("³", " কিউব ")
            .replace("π", " পাই ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(3600)
    }

    fun shutdown() {
        playbackGeneration++
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    companion object {
        private val FEMALE_SPEAKER_KEYWORDS = listOf(
            "মাসি", "মা", "দিদি", "বোন", "কোনি", "লীলাবতী", "হিয়া", "প্রমীলা",
            "রমা", "লক্ষ্মী", "পদ্মা", "সখী", "মেয়ে", "বৌদি", "মাসীমা", "রানী"
        )
        private val MALE_SPEAKER_KEYWORDS = listOf(
            "তপন", "মেসো", "বাবা", "ক্ষিতীশ", "হরিদা", "অপূর্ব", "গিরীশ", "নিমাই",
            "তেওয়ারি", "অমৃত", "ইসাব", "হাসান", "নদেরচাঁদ", "জগদীশ", "ভবতোষ",
            "ইন্দ্রজিৎ", "রাবণ", "বীরবাহু", "দাদা", "সন্ন্যাসী", "ছেলে", "শিক্ষক", "মাস্টার"
        )

        /**
         * Automatically infers Male vs. Female speaker role from Bengali character name / dialogue tags.
         */
        fun inferBengaliSpeakerRole(speakerName: String, lineText: String): VoiceSpeakerRole {
            val combined = "$speakerName ${lineText.take(40)}".lowercase(Locale.ROOT)
            if (FEMALE_SPEAKER_KEYWORDS.any { combined.contains(it) }) return VoiceSpeakerRole.FEMALE
            if (MALE_SPEAKER_KEYWORDS.any { combined.contains(it) }) return VoiceSpeakerRole.MALE
            return VoiceSpeakerRole.NARRATOR
        }
    }
}
