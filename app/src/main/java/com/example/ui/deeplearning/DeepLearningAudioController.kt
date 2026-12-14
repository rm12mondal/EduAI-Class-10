package com.example.ui.deeplearning

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.DeepLearningAudioState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

/**
 * Self-contained Bengali/English Text-to-Speech controller for "📚 ডিপ লার্নিং".
 * Supports chunked narration with Play, Pause, Resume, Stop, and Speed (0.75x - 1.5x).
 */
class DeepLearningAudioController(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var chunks: List<String> = emptyList()
    private var currentIndex: Int = 0
    private var preferBengali: Boolean = true

    private val _state = MutableStateFlow(DeepLearningAudioState())
    val state: StateFlow<DeepLearningAudioState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            val ready = status == TextToSpeech.SUCCESS
            if (ready) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        val idx = utteranceId?.substringAfter("deep_chunk_")?.toIntOrNull()
                        if (idx != null) {
                            currentIndex = idx
                            _state.update { it.copy(currentChunkIndex = idx, isPlaying = true, isPaused = false) }
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        val idx = utteranceId?.substringAfter("deep_chunk_")?.toIntOrNull() ?: return
                        if (idx >= chunks.lastIndex) {
                            _state.update {
                                it.copy(
                                    isPlaying = false,
                                    isPaused = false,
                                    currentChunkIndex = 0
                                )
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _state.update { it.copy(isPlaying = false, isPaused = false) }
                    }
                })
            }
            _state.update {
                it.copy(
                    isReady = ready,
                    voiceStatusBn = if (ready) "বাংলা / ইংরেজি অডিও প্রস্তুত" else "TTS ইঞ্জিন পাওয়া যায়নি"
                )
            }
        }
    }

    fun speakText(sourceId: String, titleBn: String, rawText: String) {
        val engine = tts ?: return
        if (!_state.value.isReady) return

        val cleaned = cleanSpeechText(rawText)
        if (cleaned.isBlank()) return

        preferBengali = hasBengaliScript(cleaned)
        chunks = splitChunks(cleaned, maxLen = 650)
        if (chunks.isEmpty()) return
        currentIndex = 0

        _state.update {
            it.copy(
                activeSourceId = sourceId,
                activeTitleBn = titleBn,
                totalChunks = chunks.size,
                currentChunkIndex = 0,
                isPlaying = true,
                isPaused = false
            )
        }
        speakFromIndex(engine, 0, _state.value.speed)
    }

    fun togglePlayPause() {
        val snap = _state.value
        val engine = tts ?: return
        if (snap.isPlaying) {
            engine.stop()
            _state.update { it.copy(isPlaying = false, isPaused = true) }
        } else if (snap.isPaused && chunks.isNotEmpty()) {
            speakFromIndex(engine, currentIndex.coerceIn(0, chunks.lastIndex), snap.speed)
        }
    }

    fun setSpeed(newSpeed: Float) {
        val safe = newSpeed.coerceIn(0.75f, 1.5f)
        val wasPlaying = _state.value.isPlaying
        _state.update { it.copy(speed = safe) }
        if (wasPlaying && chunks.isNotEmpty()) {
            val engine = tts ?: return
            speakFromIndex(engine, currentIndex.coerceIn(0, chunks.lastIndex), safe)
        }
    }

    fun stop() {
        tts?.stop()
        chunks = emptyList()
        currentIndex = 0
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                activeSourceId = "",
                totalChunks = 0,
                currentChunkIndex = 0
            )
        }
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }

    private fun speakFromIndex(engine: TextToSpeech, startIdx: Int, speed: Float) {
        if (startIdx !in chunks.indices) return
        val localeTag = configureBestLocale(engine, preferBengali)
        engine.setSpeechRate(speed)
        engine.setPitch(1.0f)
        engine.stop()
        _state.update {
            it.copy(
                isPlaying = true,
                isPaused = false,
                currentChunkIndex = startIdx,
                voiceStatusBn = "ভয়েস সক্রিয় ($localeTag)"
            )
        }
        for (i in startIdx..chunks.lastIndex) {
            val mode = if (i == startIdx) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(chunks[i], mode, null, "deep_chunk_$i")
        }
    }

    private fun configureBestLocale(engine: TextToSpeech, isBn: Boolean): String {
        val candidates = if (isBn) {
            listOf(
                Locale.Builder().setLanguage("bn").setRegion("IN").build(),
                Locale.Builder().setLanguage("bn").setRegion("BD").build(),
                Locale.US
            )
        } else {
            listOf(
                Locale.Builder().setLanguage("en").setRegion("IN").build(),
                Locale.US
            )
        }
        for (loc in candidates) {
            val res = engine.setLanguage(loc)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                return loc.toLanguageTag()
            }
        }
        return Locale.getDefault().toLanguageTag()
    }

    private fun hasBengaliScript(text: String): Boolean {
        val bn = text.count { it in '\u0980'..'\u09FF' }
        val en = text.count { it in 'A'..'Z' || it in 'a'..'z' }
        return bn >= 4 && bn * 5 >= (bn + en)
    }

    private fun cleanSpeechText(raw: String): String {
        return raw
            .replace(Regex("""[*_`#~•▪▶✔✘⚡🌐📌📝✍️🔊🖼️📊📖💾]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun splitChunks(text: String, maxLen: Int): List<String> {
        if (text.length <= maxLen) return listOf(text)
        val result = mutableListOf<String>()
        val sentences = text.split(Regex("""(?<=[।.!?])\s+"""))
        val current = StringBuilder()
        for (s in sentences) {
            if (current.length + s.length + 1 > maxLen && current.isNotEmpty()) {
                result += current.toString().trim()
                current.clear()
            }
            if (s.length > maxLen) {
                s.chunked(maxLen).forEach { result += it }
            } else {
                if (current.isNotEmpty()) current.append(' ')
                current.append(s)
            }
        }
        if (current.isNotEmpty()) result += current.toString().trim()
        return result
    }
}
