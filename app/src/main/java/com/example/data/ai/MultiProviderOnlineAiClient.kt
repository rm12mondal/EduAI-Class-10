package com.example.data.ai

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.Immutable
import com.example.data.master.WbbseSyllabusGuard
import com.example.model.WbbseSubject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val MULTI_AI_TAG = "MultiProviderOnlineAi"
private const val PREFS_NAME = "eduai_online_api_keys_prefs"
private const val KEY_ACTIVE_PROVIDER = "active_online_provider"
private const val KEY_GEMINI_API = "api_key_gemini"
private const val KEY_OPENAI_API = "api_key_openai"
private const val KEY_CLAUDE_API = "api_key_claude"

enum class OnlineAiProvider(
    val id: String,
    val displayName: String,
    val chipLabel: String,
    val modelId: String,
    val placeholderHint: String
) {
    GEMINI(
        id = "gemini",
        displayName = "Gemini",
        chipLabel = "Gemini",
        modelId = "gemini-2.5-flash",
        placeholderHint = "AIzaSy..."
    ),
    OPENAI(
        id = "openai",
        displayName = "ChatGPT",
        chipLabel = "ChatGPT (OpenAI)",
        modelId = "gpt-4o-mini",
        placeholderHint = "sk-..."
    ),
    CLAUDE(
        id = "claude",
        displayName = "Claude",
        chipLabel = "Claude (Anthropic)",
        modelId = "claude-3-5-haiku-latest",
        placeholderHint = "sk-ant-..."
    );

    companion object {
        fun fromId(id: String?): OnlineAiProvider =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GEMINI
    }
}

@Immutable
data class OnlineAiConfigState(
    val activeProvider: OnlineAiProvider = OnlineAiProvider.GEMINI,
    val hasGeminiKey: Boolean = false,
    val hasOpenAiKey: Boolean = false,
    val hasClaudeKey: Boolean = false,
    val geminiKeyMasked: String = "",
    val openAiKeyMasked: String = "",
    val claudeKeyMasked: String = "",
    val isVerifying: Boolean = false,
    val verificationMessage: String? = null,
    val verificationSucceeded: Boolean? = null
) {
    val hasActiveApiKey: Boolean
        get() = hasKeyFor(activeProvider)

    val activeMaskedKey: String
        get() = maskedKeyFor(activeProvider)

    val activeProviderBadge: String
        get() = "${activeProvider.displayName} (${activeProvider.modelId})"

    fun hasKeyFor(provider: OnlineAiProvider): Boolean = when (provider) {
        OnlineAiProvider.GEMINI -> hasGeminiKey
        OnlineAiProvider.OPENAI -> hasOpenAiKey
        OnlineAiProvider.CLAUDE -> hasClaudeKey
    }

    fun maskedKeyFor(provider: OnlineAiProvider): String = when (provider) {
        OnlineAiProvider.GEMINI -> geminiKeyMasked
        OnlineAiProvider.OPENAI -> openAiKeyMasked
        OnlineAiProvider.CLAUDE -> claudeKeyMasked
    }
}

class MissingOnlineApiKeyException(
    val provider: OnlineAiProvider
) : IllegalStateException(
    "অনলাইন AI চালু করতে ${provider.chipLabel}-এর API Key প্রয়োজন। 'মডেল' ট্যাবের 'ইনফারেন্স ও হাইব্রিড সেটিংস' থেকে তোমার API Key সেভ করো।"
)

/**
 * Local SharedPreferences store for Multi-Provider API Keys (Gemini, OpenAI ChatGPT, Anthropic Claude).
 * Zero Firebase dependency, zero main-thread blocking, instant reactive StateFlow updates.
 */
object OnlineApiKeyStore {
    @Volatile
    private var prefs: SharedPreferences? = null

    private val _state = MutableStateFlow(OnlineAiConfigState())
    val state: StateFlow<OnlineAiConfigState> = _state.asStateFlow()

    fun init(context: Context) {
        if (prefs == null) {
            synchronized(this) {
                if (prefs == null) {
                    prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                }
            }
        }
        refreshState(preserveStatus = false)
    }

    fun getActiveProvider(): OnlineAiProvider = _state.value.activeProvider

    fun getApiKeyFor(provider: OnlineAiProvider): String {
        val p = prefs ?: return ""
        return p.getString(prefKeyFor(provider), "").orEmpty().trim()
    }

    fun getActiveApiKey(): String = getApiKeyFor(getActiveProvider())

    fun hasActiveApiKey(): Boolean = getActiveApiKey().isNotBlank()

    fun selectProvider(provider: OnlineAiProvider) {
        prefs?.edit()?.putString(KEY_ACTIVE_PROVIDER, provider.id)?.apply()
        _state.value = _state.value.copy(
            activeProvider = provider,
            verificationMessage = null,
            verificationSucceeded = null
        )
    }

    fun saveApiKey(provider: OnlineAiProvider, rawKey: String) {
        val clean = rawKey.trim()
        prefs?.edit()
            ?.putString(KEY_ACTIVE_PROVIDER, provider.id)
            ?.putString(prefKeyFor(provider), clean)
            ?.apply()
        refreshState(preserveStatus = false)
    }

    fun clearApiKey(provider: OnlineAiProvider) {
        prefs?.edit()?.remove(prefKeyFor(provider))?.apply()
        refreshState(preserveStatus = false)
        _state.value = _state.value.copy(
            verificationMessage = "${provider.displayName} API Key মুছে ফেলা হয়েছে।",
            verificationSucceeded = null
        )
    }

    fun setVerifying(verifying: Boolean) {
        _state.value = _state.value.copy(
            isVerifying = verifying,
            verificationMessage = if (verifying) "API Key যাচাই করা হচ্ছে..." else _state.value.verificationMessage,
            verificationSucceeded = if (verifying) null else _state.value.verificationSucceeded
        )
    }

    fun setVerificationResult(succeeded: Boolean, message: String) {
        _state.value = _state.value.copy(
            isVerifying = false,
            verificationSucceeded = succeeded,
            verificationMessage = message
        )
    }

    private fun refreshState(preserveStatus: Boolean) {
        val p = prefs ?: return
        val provider = OnlineAiProvider.fromId(p.getString(KEY_ACTIVE_PROVIDER, OnlineAiProvider.GEMINI.id))
        val gemini = p.getString(KEY_GEMINI_API, "").orEmpty().trim()
        val openai = p.getString(KEY_OPENAI_API, "").orEmpty().trim()
        val claude = p.getString(KEY_CLAUDE_API, "").orEmpty().trim()
        val prev = _state.value
        _state.value = OnlineAiConfigState(
            activeProvider = provider,
            hasGeminiKey = gemini.isNotBlank(),
            hasOpenAiKey = openai.isNotBlank(),
            hasClaudeKey = claude.isNotBlank(),
            geminiKeyMasked = maskKey(gemini),
            openAiKeyMasked = maskKey(openai),
            claudeKeyMasked = maskKey(claude),
            isVerifying = if (preserveStatus) prev.isVerifying else false,
            verificationMessage = if (preserveStatus) prev.verificationMessage else null,
            verificationSucceeded = if (preserveStatus) prev.verificationSucceeded else null
        )
    }

    private fun prefKeyFor(provider: OnlineAiProvider): String = when (provider) {
        OnlineAiProvider.GEMINI -> KEY_GEMINI_API
        OnlineAiProvider.OPENAI -> KEY_OPENAI_API
        OnlineAiProvider.CLAUDE -> KEY_CLAUDE_API
    }

    private fun maskKey(key: String): String {
        if (key.isBlank()) return ""
        return if (key.length <= 8) {
            "••••${key.takeLast(2)}"
        } else {
            "${key.take(4)}••••${key.takeLast(4)}"
        }
    }
}

/**
 * Direct HTTPS Multi-Provider REST AI Client supporting:
 * - Google Gemini (`generativelanguage.googleapis.com` - `gemini-2.5-flash`)
 * - OpenAI ChatGPT (`api.openai.com/v1/chat/completions` - `gpt-4o-mini`)
 * - Anthropic Claude (`api.anthropic.com/v1/messages` - `claude-3-5-haiku-latest`)
 *
 * Enforces an unbypassable WBBSE Class 10 Study-Only System Instruction on EVERY request
 * plus a local keyword pre-filter to block obvious non-study queries without wasting tokens.
 */
object MultiProviderOnlineAiClient {

    /**
     * Mandatory, unbypassable System Instruction prepended to EVERY online API call.
     */
    const val MANDATORY_WBBSE_SYSTEM_INSTRUCTION: String =
        WbbseSyllabusGuard.STRICT_WBBSE_STUDY_ONLY_SYSTEM_INSTRUCTION

    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 60_000

    fun activeProviderLabel(): String = OnlineApiKeyStore.getActiveProvider().displayName

    fun activeProviderBadge(): String = OnlineApiKeyStore.state.value.activeProviderBadge

    /**
     * Executes a text or multimodal (Vision) prompt on the currently selected online provider.
     * Always enforces the strict WBBSE Class 10 Study-Only guardrail.
     */
    suspend fun generateText(
        userPrompt: String,
        roleInstruction: String = "",
        images: List<Bitmap> = emptyList(),
        jsonMode: Boolean = false,
        temperature: Double = 0.3,
        maxTokens: Int = 2048,
        rawUserQueryForPreFilter: String? = null
    ): String = withContext(Dispatchers.IO) {
        // Lightweight local keyword pre-filter to save API tokens on obvious non-study queries
        val checkText = rawUserQueryForPreFilter?.trim().orEmpty()
        if (images.isEmpty() && checkText.isNotEmpty() && WbbseSyllabusGuard.isClearlyOutOfSyllabus(checkText)) {
            return@withContext WbbseSyllabusGuard.STUDY_ONLY_REFUSAL_BN
        }

        val provider = OnlineApiKeyStore.getActiveProvider()
        val apiKey = OnlineApiKeyStore.getApiKeyFor(provider)
        if (apiKey.isBlank()) {
            throw MissingOnlineApiKeyException(provider)
        }

        val fullSystemInstruction = buildSystemInstruction(roleInstruction, jsonMode)
        callProviderApi(
            provider = provider,
            apiKey = apiKey,
            systemInstruction = fullSystemInstruction,
            userPrompt = userPrompt,
            images = images,
            jsonMode = jsonMode,
            temperature = temperature,
            maxTokens = maxTokens
        )
    }

    /**
     * Executes a structured JSON request on the active provider and extracts a clean JSON object string.
     */
    suspend fun generateJsonObject(
        userPrompt: String,
        roleInstruction: String = "",
        images: List<Bitmap> = emptyList(),
        temperature: Double = 0.25,
        maxTokens: Int = 3072,
        rawUserQueryForPreFilter: String? = null
    ): String {
        val raw = generateText(
            userPrompt = "$userPrompt\n\nIMPORTANT: Return ONLY a valid raw JSON object (no markdown fences, no extra text outside the JSON).",
            roleInstruction = roleInstruction,
            images = images,
            jsonMode = true,
            temperature = temperature,
            maxTokens = maxTokens,
            rawUserQueryForPreFilter = rawUserQueryForPreFilter
        )
        return extractCleanJsonObject(raw)
    }

    /**
     * Verifies a user-provided API key live against the chosen provider's HTTPS endpoint.
     */
    suspend fun verifyApiKey(
        provider: OnlineAiProvider,
        rawApiKey: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanKey = rawApiKey.trim()
        if (cleanKey.length < 10) {
            return@withContext Result.failure(
                IllegalArgumentException("সঠিক API Key দাও (খুব ছোট বা ফাঁকা)।")
            )
        }
        try {
            val reply = callProviderApi(
                provider = provider,
                apiKey = cleanKey,
                systemInstruction = MANDATORY_WBBSE_SYSTEM_INSTRUCTION,
                userPrompt = "WBBSE Class 10 connection test. Reply briefly with: Ready for WBBSE Class 10.",
                images = emptyList(),
                jsonMode = false,
                temperature = 0.0,
                maxTokens = 32
            )
            if (reply.isNotBlank()) {
                Result.success("✅ ${provider.chipLabel} (${provider.modelId}) সফলভাবে যাচাই ও সেভ হয়েছে!")
            } else {
                Result.failure(IllegalStateException("সার্ভার থেকে খালি উত্তর এসেছে। আবার চেষ্টা করো।"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(MULTI_AI_TAG, "API Key verification failed for ${provider.id}", e)
            Result.failure(e)
        }
    }

    /**
     * Generates a clean 2D textbook-style educational diagram Bitmap by asking the active online provider
     * for structured diagram nodes/steps/formulas and rendering them cleanly onto a high-res Canvas.
     */
    suspend fun generateEducationalDiagramBitmap(
        conceptQuery: String,
        subject: WbbseSubject?
    ): Bitmap = withContext(Dispatchers.IO) {
        val subjectLabel = subject?.let { "${it.bengaliName} (${it.englishName})" } ?: "WBBSE Class 10"
        val prompt = """
            Create a structured textbook 2D educational diagram blueprint for a West Bengal Board (WBBSE) Class 10 student.
            Subject: $subjectLabel
            Topic: $conceptQuery
            
            Return ONLY JSON with this exact structure:
            {
              "title": "Short diagram heading in Bengali/English",
              "subtitle": "WBBSE Class 10 chapter/concept subtitle",
              "steps": [
                {"label": "Step or Part 1 name", "detail": "Short crisp 1-line explanation"},
                {"label": "Step or Part 2 name", "detail": "Short crisp 1-line explanation"},
                {"label": "Step or Part 3 name", "detail": "Short crisp 1-line explanation"},
                {"label": "Step or Part 4 name", "detail": "Short crisp 1-line explanation"}
              ],
              "keyFormulaOrFact": "Important formula, equation, date, or exam note",
              "boardTip": "1-line Madhyamik exam diagram drawing tip in Bengali"
            }
        """.trimIndent()

        val jsonText = generateJsonObject(
            userPrompt = prompt,
            roleInstruction = "You design clean WBBSE Class 10 textbook diagrams and flowcharts.",
            temperature = 0.25,
            maxTokens = 1024,
            rawUserQueryForPreFilter = conceptQuery
        )

        val obj = runCatching { JSONObject(jsonText) }.getOrElse { JSONObject() }
        val title = obj.optString("title").ifBlank { conceptQuery.take(48) }
        val subtitle = obj.optString("subtitle").ifBlank { "$subjectLabel • WBBSE ডায়াগ্রাম" }
        val stepsArr = obj.optJSONArray("steps") ?: JSONArray()
        val steps = mutableListOf<Pair<String, String>>()
        for (i in 0 until stepsArr.length().coerceAtMost(6)) {
            val item = stepsArr.optJSONObject(i) ?: continue
            val lbl = item.optString("label").trim()
            val det = item.optString("detail").trim()
            if (lbl.isNotBlank()) steps.add(lbl to det)
        }
        if (steps.isEmpty()) {
            steps.add("১. মূল ধারণা" to conceptQuery.take(80))
            steps.add("২. প্রধান অংশ / ধাপ" to "পাঠ্যবইয়ের চিহ্নিত চিত্র ও সূত্র অনুসরণ করো")
            steps.add("৩. পরীক্ষার সিদ্ধান্ত" to "সঠিক একক ও লেবেলিংসহ উত্তর লেখো")
        }
        val keyFact = obj.optString("keyFormulaOrFact").trim()
        val tip = obj.optString("boardTip").trim()

        renderDiagramCanvas(
            title = title,
            subtitle = subtitle,
            steps = steps,
            keyFormulaOrFact = keyFact,
            boardTip = tip
        )
    }

    private fun buildSystemInstruction(roleInstruction: String, jsonMode: Boolean): String {
        return buildString {
            append(MANDATORY_WBBSE_SYSTEM_INSTRUCTION)
            if (roleInstruction.isNotBlank()) {
                append("\n\nAdditional Pedagogical Role:\n")
                append(roleInstruction.trim())
            }
            if (jsonMode) {
                append("\n\nOutput strict valid JSON matching the requested schema. Never break the WBBSE Class 10 Study-Only rule.")
            }
        }
    }

    private fun callProviderApi(
        provider: OnlineAiProvider,
        apiKey: String,
        systemInstruction: String,
        userPrompt: String,
        images: List<Bitmap>,
        jsonMode: Boolean,
        temperature: Double,
        maxTokens: Int
    ): String {
        return when (provider) {
            OnlineAiProvider.GEMINI -> callGeminiRest(
                apiKey = apiKey,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                images = images,
                jsonMode = jsonMode,
                temperature = temperature,
                maxTokens = maxTokens
            )

            OnlineAiProvider.OPENAI -> callOpenAiRest(
                apiKey = apiKey,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                images = images,
                jsonMode = jsonMode,
                temperature = temperature,
                maxTokens = maxTokens
            )

            OnlineAiProvider.CLAUDE -> callClaudeRest(
                apiKey = apiKey,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                images = images,
                temperature = temperature,
                maxTokens = maxTokens
            )
        }
    }

    // ==================== 1. Google Gemini REST (gemini-2.5-flash) ====================

    private fun callGeminiRest(
        apiKey: String,
        systemInstruction: String,
        userPrompt: String,
        images: List<Bitmap>,
        jsonMode: Boolean,
        temperature: Double,
        maxTokens: Int
    ): String {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/${OnlineAiProvider.GEMINI.modelId}:generateContent?key=$encodedKey"

        val parts = JSONArray()
        images.take(4).forEach { bmp ->
            val inlineData = JSONObject()
                .put("mime_type", "image/jpeg")
                .put("data", encodeBitmapToJpegBase64(bmp))
            parts.put(JSONObject().put("inline_data", inlineData))
        }
        parts.put(JSONObject().put("text", userPrompt))

        val genConfig = JSONObject()
            .put("temperature", temperature)
            .put("maxOutputTokens", maxTokens)
        if (jsonMode) {
            genConfig.put("responseMimeType", "application/json")
        }

        val payload = JSONObject()
            .put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemInstruction))
                )
            )
            .put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", parts)
                )
            )
            .put("generationConfig", genConfig)

        val responseStr = executeHttpsPost(
            urlStr = endpoint,
            headers = mapOf("Content-Type" to "application/json; charset=utf-8"),
            body = payload.toString(),
            provider = OnlineAiProvider.GEMINI
        )

        val root = JSONObject(responseStr)
        val candidates = root.optJSONArray("candidates")
        val first = candidates?.optJSONObject(0)
        val contentParts = first?.optJSONObject("content")?.optJSONArray("parts")
        val out = StringBuilder()
        if (contentParts != null) {
            for (i in 0 until contentParts.length()) {
                val partText = contentParts.optJSONObject(i)?.optString("text").orEmpty()
                if (partText.isNotEmpty()) out.append(partText)
            }
        }
        return out.toString().trim().ifBlank {
            throw IllegalStateException("Gemini থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করো।")
        }
    }

    // ==================== 2. OpenAI ChatGPT REST (gpt-4o-mini) ====================

    private fun callOpenAiRest(
        apiKey: String,
        systemInstruction: String,
        userPrompt: String,
        images: List<Bitmap>,
        jsonMode: Boolean,
        temperature: Double,
        maxTokens: Int
    ): String {
        val endpoint = "https://api.openai.com/v1/chat/completions"

        val messages = JSONArray()
        messages.put(
            JSONObject()
                .put("role", "system")
                .put("content", systemInstruction)
        )

        if (images.isEmpty()) {
            messages.put(
                JSONObject()
                    .put("role", "user")
                    .put("content", userPrompt)
            )
        } else {
            val contentArr = JSONArray()
            contentArr.put(
                JSONObject()
                    .put("type", "text")
                    .put("text", userPrompt)
            )
            images.take(4).forEach { bmp ->
                val b64 = encodeBitmapToJpegBase64(bmp)
                contentArr.put(
                    JSONObject()
                        .put("type", "image_url")
                        .put(
                            "image_url",
                            JSONObject().put("url", "data:image/jpeg;base64,$b64")
                        )
                )
            }
            messages.put(
                JSONObject()
                    .put("role", "user")
                    .put("content", contentArr)
            )
        }

        val payload = JSONObject()
            .put("model", OnlineAiProvider.OPENAI.modelId)
            .put("messages", messages)
            .put("temperature", temperature)
            .put("max_tokens", maxTokens)
        if (jsonMode) {
            payload.put("response_format", JSONObject().put("type", "json_object"))
        }

        val responseStr = executeHttpsPost(
            urlStr = endpoint,
            headers = mapOf(
                "Content-Type" to "application/json; charset=utf-8",
                "Authorization" to "Bearer $apiKey"
            ),
            body = payload.toString(),
            provider = OnlineAiProvider.OPENAI
        )

        val root = JSONObject(responseStr)
        val choice = root.optJSONArray("choices")?.optJSONObject(0)
        val text = choice?.optJSONObject("message")?.optString("content").orEmpty().trim()
        return text.ifBlank {
            throw IllegalStateException("ChatGPT (OpenAI) থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করো।")
        }
    }

    // ==================== 3. Anthropic Claude REST (claude-3-5-haiku-latest) ====================

    private fun callClaudeRest(
        apiKey: String,
        systemInstruction: String,
        userPrompt: String,
        images: List<Bitmap>,
        temperature: Double,
        maxTokens: Int
    ): String {
        val endpoint = "https://api.anthropic.com/v1/messages"

        val contentArr = JSONArray()
        images.take(4).forEach { bmp ->
            val b64 = encodeBitmapToJpegBase64(bmp)
            contentArr.put(
                JSONObject()
                    .put("type", "image")
                    .put(
                        "source",
                        JSONObject()
                            .put("type", "base64")
                            .put("media_type", "image/jpeg")
                            .put("data", b64)
                    )
            )
        }
        contentArr.put(
            JSONObject()
                .put("type", "text")
                .put("text", userPrompt)
        )

        val payload = JSONObject()
            .put("model", OnlineAiProvider.CLAUDE.modelId)
            .put("max_tokens", maxTokens)
            .put("temperature", temperature)
            .put("system", systemInstruction)
            .put(
                "messages",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", contentArr)
                )
            )

        val responseStr = executeHttpsPost(
            urlStr = endpoint,
            headers = mapOf(
                "Content-Type" to "application/json; charset=utf-8",
                "x-api-key" to apiKey,
                "anthropic-version" to "2023-06-01"
            ),
            body = payload.toString(),
            provider = OnlineAiProvider.CLAUDE
        )

        val root = JSONObject(responseStr)
        val contentBlocks = root.optJSONArray("content")
        val out = StringBuilder()
        if (contentBlocks != null) {
            for (i in 0 until contentBlocks.length()) {
                val block = contentBlocks.optJSONObject(i) ?: continue
                if (block.optString("type") == "text") {
                    out.append(block.optString("text"))
                }
            }
        }
        return out.toString().trim().ifBlank {
            throw IllegalStateException("Claude (Anthropic) থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করো।")
        }
    }

    // ==================== Shared HTTPS Transport & Utilities ====================

    private fun executeHttpsPost(
        urlStr: String,
        headers: Map<String, String>,
        body: String,
        provider: OnlineAiProvider
    ): String {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(urlStr)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doInput = true
                doOutput = true
                useCaches = false
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body)
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (code !in 200..299) {
                val serverMsg = extractProviderErrorMessage(text)
                val friendlyBn = when (code) {
                    400 -> "${provider.displayName} অনুরোধ ত্রুটি (400): ${serverMsg.ifBlank { "API Key বা অনুরোধের ফরম্যাট যাচাই করো।" }}"
                    401, 403 -> "❌ ${provider.displayName} API Key সঠিক নয় বা অনুমতি নেই ($code)। 'মডেল' সেটিংসে সঠিক Key দাও।"
                    404 -> "${provider.displayName} মডেল পাওয়া যায়নি (404): ${serverMsg.ifBlank { provider.modelId }}"
                    429 -> "⏳ ${provider.displayName} API কোটা বা রেট লিমিট পূর্ণ হয়েছে (429)। কিছুক্ষণ পর আবার চেষ্টা করো।"
                    else -> "${provider.displayName} সার্ভার ত্রুটি (HTTP $code): ${serverMsg.ifBlank { "ইন্টারনেট সংযোগ যাচাই করো।" }}"
                }
                throw IllegalStateException(friendlyBn)
            }
            return text
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException(
                "ইন্টারনেট সংযোগে সমস্যা হয়েছে (${provider.displayName}): ${e.localizedMessage ?: "নেটওয়ার্ক যাচাই করো।"}"
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun extractProviderErrorMessage(rawError: String): String {
        if (rawError.isBlank()) return ""
        return runCatching {
            val obj = JSONObject(rawError)
            val errObj = obj.optJSONObject("error")
            errObj?.optString("message")?.takeIf { it.isNotBlank() }
                ?: obj.optString("message").takeIf { it.isNotBlank() }
                ?: rawError.take(160)
        }.getOrElse { rawError.take(160) }
    }

    fun extractCleanJsonObject(raw: String): String {
        val trimmed = raw.trim()
        val unfenced = if (trimmed.startsWith("```")) {
            trimmed
                .removePrefix("```json")
                .removePrefix("```JSON")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
        } else {
            trimmed
        }
        val firstBrace = unfenced.indexOf('{')
        val lastBrace = unfenced.lastIndexOf('}')
        return if (firstBrace >= 0 && lastBrace > firstBrace) {
            unfenced.substring(firstBrace, lastBrace + 1)
        } else {
            unfenced
        }
    }

    private fun encodeBitmapToJpegBase64(bitmap: Bitmap): String {
        val maxSide = 1280
        val w = bitmap.width.coerceAtLeast(1)
        val h = bitmap.height.coerceAtLeast(1)
        val scaled = if (w > maxSide || h > maxSide) {
            val scale = maxSide.toFloat() / maxOf(w, h).toFloat()
            Bitmap.createScaledBitmap(
                bitmap,
                (w * scale).toInt().coerceAtLeast(1),
                (h * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            bitmap
        }
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, baos)
        if (scaled !== bitmap) {
            scaled.recycle()
        }
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    private fun renderDiagramCanvas(
        title: String,
        subtitle: String,
        steps: List<Pair<String, String>>,
        keyFormulaOrFact: String,
        boardTip: String
    ): Bitmap {
        val width = 1080
        val rowHeight = 148
        val headerHeight = 180
        val footerHeight = if (keyFormulaOrFact.isNotBlank() || boardTip.isNotBlank()) 220 else 60
        val height = (headerHeight + (steps.size * rowHeight) + footerHeight).coerceIn(720, 1650)

        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // Textbook warm-ivory background
        canvas.drawColor(Color.parseColor("#FFFDF7"))

        // Top header banner
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E3A8A")
        }
        canvas.drawRoundRect(RectF(32f, 28f, width - 32f, 152f), 26f, 26f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 26f
        }
        canvas.drawText(title.take(44), 60f, 86f, titlePaint)
        canvas.drawText(subtitle.take(58), 60f, 128f, subtitlePaint)

        val boxColors = listOf("#EFF6FF", "#ECFDF5", "#FEF3C7", "#F5F3FF", "#FFF1F2", "#ECFEFF")
        val borderColors = listOf("#2563EB", "#059669", "#D97706", "#7C3AED", "#E11D48", "#0891B2")

        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
        }
        val stepTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val stepDetailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 25f
        }
        val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            strokeWidth = 5f
        }

        var y = headerHeight.toFloat()
        steps.forEachIndexed { idx, (label, detail) ->
            val bg = Color.parseColor(boxColors[idx % boxColors.size])
            val stroke = Color.parseColor(borderColors[idx % borderColors.size])
            boxPaint.color = bg
            strokePaint.color = stroke

            val rect = RectF(56f, y, width - 56f, y + 112f)
            canvas.drawRoundRect(rect, 20f, 20f, boxPaint)
            canvas.drawRoundRect(rect, 20f, 20f, strokePaint)

            // Number badge
            boxPaint.color = stroke
            canvas.drawCircle(98f, y + 56f, 26f, boxPaint)
            val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("${idx + 1}", 98f, y + 66f, numPaint)

            canvas.drawText(label.take(46), 142f, y + 48f, stepTitlePaint)
            canvas.drawText(detail.take(64), 142f, y + 88f, stepDetailPaint)

            if (idx < steps.lastIndex) {
                val cx = width / 2f
                canvas.drawLine(cx, y + 112f, cx, y + rowHeight - 6f, arrowPaint)
                canvas.drawLine(cx - 12f, y + rowHeight - 18f, cx, y + rowHeight - 4f, arrowPaint)
                canvas.drawLine(cx + 12f, y + rowHeight - 18f, cx, y + rowHeight - 4f, arrowPaint)
            }
            y += rowHeight
        }

        if (keyFormulaOrFact.isNotBlank() || boardTip.isNotBlank()) {
            val footRect = RectF(44f, y + 12f, width - 44f, height - 28f)
            boxPaint.color = Color.parseColor("#FEF9C3")
            strokePaint.color = Color.parseColor("#CA8A04")
            canvas.drawRoundRect(footRect, 20f, 20f, boxPaint)
            canvas.drawRoundRect(footRect, 20f, 20f, strokePaint)

            var fy = y + 62f
            if (keyFormulaOrFact.isNotBlank()) {
                canvas.drawText("📌 সূত্র/মূল তথ্য: ${keyFormulaOrFact.take(54)}", 72f, fy, stepTitlePaint)
                fy += 54f
            }
            if (boardTip.isNotBlank()) {
                canvas.drawText("💡 বোর্ড টিপ: ${boardTip.take(62)}", 72f, fy, stepDetailPaint)
            }
        }

        return bmp
    }
}
