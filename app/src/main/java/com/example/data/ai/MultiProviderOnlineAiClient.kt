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
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import javax.net.ssl.SSLException

private const val MULTI_AI_TAG = "MultiProviderOnlineAi"
private const val PREFS_NAME = "eduai_online_api_keys_prefs"
private const val KEY_ACTIVE_PROVIDER = "active_online_provider"
private const val KEY_GEMINI_API = "api_key_gemini"
private const val KEY_OPENAI_API = "api_key_openai"
private const val KEY_CLAUDE_API = "api_key_claude"
private const val KEY_GEMINI_MODEL = "cached_model_gemini"
private const val KEY_OPENAI_MODEL = "cached_model_openai"
private const val KEY_CLAUDE_MODEL = "cached_model_claude"

enum class OnlineAiProvider(
    val id: String,
    val displayName: String,
    val chipLabel: String,
    val defaultModelLabel: String,
    val placeholderHint: String
) {
    GEMINI(
        id = "gemini",
        displayName = "Gemini",
        chipLabel = "Gemini",
        defaultModelLabel = "Auto-Flash",
        placeholderHint = "AIzaSy..."
    ),
    OPENAI(
        id = "openai",
        displayName = "ChatGPT",
        chipLabel = "ChatGPT (OpenAI)",
        defaultModelLabel = "Auto-GPT",
        placeholderHint = "sk-..."
    ),
    CLAUDE(
        id = "claude",
        displayName = "Claude",
        chipLabel = "Claude (Anthropic)",
        defaultModelLabel = "Auto-Claude",
        placeholderHint = "sk-ant-..."
    );

    companion object {
        fun fromId(id: String?): OnlineAiProvider =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GEMINI

        /**
         * Automatically detects the provider from the API key prefix so students never fail
         * even if they forget to tap the matching provider chip first:
         * - `AIza...` -> Google Gemini
         * - `sk-ant-...` -> Anthropic Claude
         * - `sk-...` -> OpenAI / ChatGPT
         */
        fun detectFromApiKey(rawKey: String): OnlineAiProvider? {
            val clean = rawKey.trim()
            if (clean.length < 4) return null
            return when {
                clean.startsWith("AIza", ignoreCase = false) -> GEMINI
                clean.startsWith("sk-ant-", ignoreCase = true) -> CLAUDE
                clean.startsWith("sk-", ignoreCase = true) -> OPENAI
                else -> null
            }
        }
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
    val geminiCachedModel: String = "",
    val openAiCachedModel: String = "",
    val claudeCachedModel: String = "",
    val isVerifying: Boolean = false,
    val verificationMessage: String? = null,
    val verificationSucceeded: Boolean? = null
) {
    val hasActiveApiKey: Boolean
        get() = hasKeyFor(activeProvider)

    val activeMaskedKey: String
        get() = maskedKeyFor(activeProvider)

    val activeModelId: String
        get() = resolvedModelIdFor(activeProvider)

    val activeProviderBadge: String
        get() = "${activeProvider.displayName} ($activeModelId)"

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

    fun resolvedModelIdFor(provider: OnlineAiProvider): String {
        val cached = when (provider) {
            OnlineAiProvider.GEMINI -> geminiCachedModel
            OnlineAiProvider.OPENAI -> openAiCachedModel
            OnlineAiProvider.CLAUDE -> claudeCachedModel
        }
        return cached.ifBlank { provider.defaultModelLabel }
    }
}

class MissingOnlineApiKeyException(
    val provider: OnlineAiProvider
) : IllegalStateException(
    "অনলাইন AI চালু করতে ${provider.chipLabel}-এর API Key প্রয়োজন। 'মডেল' ট্যাবের 'ইনফারেন্স ও হাইব্রিড সেটিংস' থেকে তোমার API Key সেভ করো।"
)

internal class ProviderHttpException(
    val statusCode: Int,
    val serverMessage: String,
    val provider: OnlineAiProvider,
    val attemptedModelId: String,
    val friendlyMessage: String
) : IllegalStateException(friendlyMessage) {

    /**
     * Returns true when the server error indicates an invalid/unauthorized API key or quota limit
     * (where retrying different models would be pointless).
     */
    fun isAuthOrQuotaError(): Boolean {
        if (statusCode == 401 || statusCode == 403 || statusCode == 429) return true
        val msg = serverMessage.lowercase()
        return msg.contains("api key not valid") ||
            msg.contains("api_key_invalid") ||
            msg.contains("invalid api key") ||
            msg.contains("incorrect api key") ||
            msg.contains("invalid x-api-key") ||
            msg.contains("authentication") ||
            msg.contains("billing") ||
            msg.contains("quota") ||
            msg.contains("rate limit")
    }

    /**
     * Returns true when HTTP 404 or 400 indicates a retired, deprecated, renamed,
     * or unsupported model ID so the client can seamlessly clear cache, re-discover, and retry.
     */
    fun isModelRetirementOrUnsupportedError(): Boolean {
        if (isAuthOrQuotaError()) return false
        return statusCode == 404 || statusCode == 400
    }
}

/**
 * Local SharedPreferences store for Multi-Provider API Keys AND dynamically discovered active Model IDs
 * (Gemini, OpenAI ChatGPT, Anthropic Claude).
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

    fun getCachedModelId(provider: OnlineAiProvider): String? {
        val p = prefs ?: return null
        return p.getString(modelPrefKeyFor(provider), null)?.trim()?.takeIf { it.isNotBlank() }
    }

    fun saveCachedModelId(provider: OnlineAiProvider, modelId: String) {
        val clean = modelId.trim()
        if (clean.isBlank()) return
        prefs?.edit()?.putString(modelPrefKeyFor(provider), clean)?.apply()
        refreshState(preserveStatus = true)
    }

    fun clearCachedModelId(provider: OnlineAiProvider) {
        prefs?.edit()?.remove(modelPrefKeyFor(provider))?.apply()
        refreshState(preserveStatus = true)
    }

    fun selectProvider(provider: OnlineAiProvider) {
        prefs?.edit()?.putString(KEY_ACTIVE_PROVIDER, provider.id)?.apply()
        _state.value = _state.value.copy(
            activeProvider = provider,
            verificationMessage = null,
            verificationSucceeded = null
        )
    }

    /**
     * Saves the API key (auto-detecting provider from key prefix if applicable) and clears
     * any previously cached model ID for that provider so fresh active discovery runs cleanly.
     */
    fun saveApiKey(provider: OnlineAiProvider, rawKey: String): OnlineAiProvider {
        val clean = rawKey.trim()
        val resolvedProvider = OnlineAiProvider.detectFromApiKey(clean) ?: provider
        prefs?.edit()
            ?.putString(KEY_ACTIVE_PROVIDER, resolvedProvider.id)
            ?.putString(prefKeyFor(resolvedProvider), clean)
            ?.remove(modelPrefKeyFor(resolvedProvider))
            ?.apply()
        refreshState(preserveStatus = false)
        return resolvedProvider
    }

    fun clearApiKey(provider: OnlineAiProvider) {
        prefs?.edit()
            ?.remove(prefKeyFor(provider))
            ?.remove(modelPrefKeyFor(provider))
            ?.apply()
        refreshState(preserveStatus = false)
        _state.value = _state.value.copy(
            verificationMessage = "${provider.displayName} API Key মুছে ফেলা হয়েছে।",
            verificationSucceeded = null
        )
    }

    fun setVerifying(verifying: Boolean, provider: OnlineAiProvider = getActiveProvider()) {
        _state.value = _state.value.copy(
            isVerifying = verifying,
            verificationMessage = if (verifying) {
                "${provider.displayName}-এর সর্বশেষ সক্রিয় মডেল খোঁজা ও Key যাচাই করা হচ্ছে..."
            } else {
                _state.value.verificationMessage
            },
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
        val geminiModel = p.getString(KEY_GEMINI_MODEL, "").orEmpty().trim()
        val openaiModel = p.getString(KEY_OPENAI_MODEL, "").orEmpty().trim()
        val claudeModel = p.getString(KEY_CLAUDE_MODEL, "").orEmpty().trim()
        val prev = _state.value
        _state.value = OnlineAiConfigState(
            activeProvider = provider,
            hasGeminiKey = gemini.isNotBlank(),
            hasOpenAiKey = openai.isNotBlank(),
            hasClaudeKey = claude.isNotBlank(),
            geminiKeyMasked = maskKey(gemini),
            openAiKeyMasked = maskKey(openai),
            claudeKeyMasked = maskKey(claude),
            geminiCachedModel = geminiModel,
            openAiCachedModel = openaiModel,
            claudeCachedModel = claudeModel,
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

    private fun modelPrefKeyFor(provider: OnlineAiProvider): String = when (provider) {
        OnlineAiProvider.GEMINI -> KEY_GEMINI_MODEL
        OnlineAiProvider.OPENAI -> KEY_OPENAI_MODEL
        OnlineAiProvider.CLAUDE -> KEY_CLAUDE_MODEL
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
 * Future-Proof, Model-Agnostic Direct HTTPS Multi-Provider REST AI Client supporting:
 * - Google Gemini (dynamic `/v1beta/models` discovery -> latest active Flash-Lite / Flash)
 * - OpenAI ChatGPT (dynamic `/v1/models` discovery -> latest active `gpt-*-mini` / `gpt-4o`)
 * - Anthropic Claude (dynamic `/v1/models` + resilient active Haiku/Sonnet alias chain)
 *
 * Automatically clears cache, re-discovers active models, and retries seamlessly on 404/400 retirement errors.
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
    private const val MAX_DISCOVERY_FALLBACK_ATTEMPTS = 4

    fun activeProviderLabel(): String = OnlineApiKeyStore.getActiveProvider().displayName

    fun activeProviderBadge(): String = OnlineApiKeyStore.state.value.activeProviderBadge

    /**
     * Converts any Online AI / network / API / parsing exception into a clean, student-friendly
     * Bengali message so raw English stack traces, Java class names, or server JSON errors
     * are NEVER shown in the UI.
     */
    fun toCleanBengaliErrorMessage(
        error: Throwable?,
        fallbackProvider: OnlineAiProvider? = null
    ): String {
        val provider = fallbackProvider ?: OnlineApiKeyStore.getActiveProvider()
        val providerName = provider.displayName
        if (error == null) {
            return "অনলাইন AI ($providerName) সংযোগ করা যায়নি। অফলাইন ইঞ্জিন ব্যবহার করা হচ্ছে।"
        }
        if (error is MissingOnlineApiKeyException) {
            return "🔑 ${error.provider.displayName}-এর API Key সেট করা নেই। 'স্মার্ট সেটিংস' থেকে API Key সেভ করো, অথবা এখনই ১০০% অফলাইন মোডে পড়ো।"
        }
        if (error is ProviderHttpException) {
            val pName = error.provider.displayName
            return when {
                error.statusCode == 401 || error.statusCode == 403 || error.isAuthOrQuotaError() && error.statusCode != 429 ->
                    "🔑 $pName API Key সঠিক নয় বা মেয়াদ শেষ হয়েছে। 'স্মার্ট সেটিংস'-এ গিয়ে সঠিক API Key যাচাই করো।"
                error.statusCode == 429 ->
                    "⏳ $pName API-এর দৈনিক কোটা বা রেট লিমিট পূর্ণ হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করো — এখন অফলাইন ইঞ্জিন ব্যবহার করা হচ্ছে।"
                error.statusCode == 404 ->
                    "📡 $pName-এর সক্রিয় মডেল এই মুহূর্তে পাওয়া যায়নি। 'স্মার্ট সেটিংস' থেকে API Key পুনরায় যাচাই করো।"
                error.statusCode == 400 ->
                    "⚠️ $pName API অনুরোধটি গ্রহণ করা যায়নি। API Key-এর ফরম্যাট যাচাই করে আবার চেষ্টা করো।"
                error.statusCode in 500..599 ->
                    "🌐 $pName সার্ভার সাময়িকভাবে ব্যস্ত আছে। কিছুক্ষণ পর আবার চেষ্টা করো।"
                else ->
                    "🌐 $pName অনলাইন সার্ভারে সংযোগ করা যায়নি। ইন্টারনেট সংযোগ যাচাই করো।"
            }
        }
        if (error is TimeoutCancellationException || error is SocketTimeoutException) {
            return "⏱️ অনলাইন AI ($providerName) উত্তর দিতে অতিরিক্ত সময় নিচ্ছে (Timeout)। ইন্টারনেট গতি যাচাই করে আবার চেষ্টা করো।"
        }
        if (error is UnknownHostException || error is ConnectException || error is NoRouteToHostException || error is SSLException) {
            return "📶 ইন্টারনেট সংযোগ পাওয়া যায়নি। Wi-Fi বা মোবাইল ডেটা চালু করো, অথবা অফলাইন ইঞ্জিনে পড়াশোনা চালিয়ে যাও।"
        }
        if (error is JSONException) {
            return "⚠️ অনলাইন AI থেকে প্রাপ্ত তথ্য পড়া যায়নি। আবার চেষ্টা করো বা অফলাইন মোড ব্যবহার করো।"
        }
        if (error is IOException) {
            return "📶 নেটওয়ার্ক সংযোগে বিঘ্ন ঘটেছে। ইন্টারনেট যাচাই করে আবার চেষ্টা করো।"
        }

        val rawMsg = error.message?.trim().orEmpty()
        val hasBengali = rawMsg.any { ch -> ch in '\u0980'..'\u09FF' }
        val leaksRawTechnicalEnglish = rawMsg.contains("Exception", ignoreCase = true) ||
            rawMsg.contains("java.", ignoreCase = true) ||
            rawMsg.contains("javax.", ignoreCase = true) ||
            rawMsg.contains("kotlin.", ignoreCase = true) ||
            rawMsg.contains("okhttp", ignoreCase = true) ||
            rawMsg.contains("Unable to resolve host", ignoreCase = true) ||
            rawMsg.contains("Failed to connect", ignoreCase = true) ||
            rawMsg.contains("Software caused connection", ignoreCase = true) ||
            rawMsg.contains("Socket", ignoreCase = true) ||
            rawMsg.contains("SSL", ignoreCase = true) ||
            rawMsg.contains("EAI_NODATA", ignoreCase = true) ||
            rawMsg.contains("ENOENT", ignoreCase = true) ||
            rawMsg.contains("stacktrace", ignoreCase = true) ||
            rawMsg.contains("NullPointer", ignoreCase = true)

        if (hasBengali && !leaksRawTechnicalEnglish && rawMsg.length <= 280) {
            return rawMsg
        }
        val lower = rawMsg.lowercase()
        return when {
            lower.contains("429") || lower.contains("quota") || lower.contains("rate limit") ->
                "⏳ $providerName API-এর দৈনিক কোটা বা রেট লিমিট পূর্ণ হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করো।"
            lower.contains("401") || lower.contains("403") || lower.contains("api key") || lower.contains("unauthorized") ->
                "🔑 $providerName API Key সঠিক নয় বা অনুমতি নেই। 'স্মার্ট সেটিংস'-এ সঠিক API Key সেভ করো।"
            lower.contains("timeout") || lower.contains("timed out") ->
                "⏱️ অনলাইন AI ($providerName) সংযোগের সময়সীমা শেষ হয়েছে। আবার চেষ্টা করো।"
            lower.contains("network") || lower.contains("host") || lower.contains("connect") || lower.contains("offline") ->
                "📶 ইন্টারনেট সংযোগ পাওয়া যায়নি। মোবাইল ডেটা বা Wi-Fi যাচাই করো।"
            else ->
                "⚠️ অনলাইন AI ($providerName) এই মুহূর্তে উত্তর দিতে পারেনি। অফলাইন মোডে নির্বিঘ্নে পড়াশোনা চালিয়ে যাও।"
        }
    }

    /**
     * Executes a text or multimodal (Vision) prompt on the currently selected online provider
     * with automatic model discovery & seamless 400/404 retirement fallback.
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

        val activeProvider = OnlineApiKeyStore.getActiveProvider()
        val rawApiKey = OnlineApiKeyStore.getApiKeyFor(activeProvider)
        if (rawApiKey.isBlank()) {
            throw MissingOnlineApiKeyException(activeProvider)
        }
        // Extra safety: if key prefix explicitly belongs to a provider, route to that provider
        val provider = OnlineAiProvider.detectFromApiKey(rawApiKey) ?: activeProvider

        val fullSystemInstruction = buildSystemInstruction(roleInstruction, jsonMode)
        val (reply, _) = callProviderWithAutoDiscovery(
            provider = provider,
            apiKey = rawApiKey,
            systemInstruction = fullSystemInstruction,
            userPrompt = userPrompt,
            images = images,
            jsonMode = jsonMode,
            temperature = temperature,
            maxTokens = maxTokens,
            forceRediscover = false
        )
        reply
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
     * Verifies a user-provided API key live by dynamically discovering the latest active model
     * for that key (auto-detecting provider from key prefix if needed) and caching the verified model ID.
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
        val detectedProvider = OnlineAiProvider.detectFromApiKey(cleanKey)
        val effectiveProvider = detectedProvider ?: provider
        val wasAutoDetected = detectedProvider != null && detectedProvider != provider

        try {
            val (reply, activeModelId) = callProviderWithAutoDiscovery(
                provider = effectiveProvider,
                apiKey = cleanKey,
                systemInstruction = MANDATORY_WBBSE_SYSTEM_INSTRUCTION,
                userPrompt = "WBBSE Class 10 connection test. Reply briefly with: Ready for WBBSE Class 10.",
                images = emptyList(),
                jsonMode = false,
                temperature = 0.0,
                maxTokens = 32,
                forceRediscover = true
            )
            if (reply.isNotBlank()) {
                val prefix = if (wasAutoDetected) "✅ অটো-ডিটেক্ট: " else "✅ "
                Result.success("$prefix${effectiveProvider.chipLabel} ($activeModelId) সফলভাবে যাচাই ও সেভ হয়েছে!")
            } else {
                Result.failure(IllegalStateException("সার্ভার থেকে খালি উত্তর এসেছে। আবার চেষ্টা করো।"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(MULTI_AI_TAG, "API Key verification failed for ${effectiveProvider.id}", e)
            Result.failure(IllegalStateException(toCleanBengaliErrorMessage(e, effectiveProvider)))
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

    /**
     * Core future-proof execution pipeline:
     * 1. Fast path: tries locally cached working model ID (unless `forceRediscover = true`).
     * 2. If cached model returns 404/400 (retired/deprecated/unsupported), clears cache silently.
     * 3. Dynamically discovers currently active models from the provider's `/models` endpoint,
     *    tries ranked candidates in order, caches the first working model, and returns seamlessly.
     */
    private fun callProviderWithAutoDiscovery(
        provider: OnlineAiProvider,
        apiKey: String,
        systemInstruction: String,
        userPrompt: String,
        images: List<Bitmap>,
        jsonMode: Boolean,
        temperature: Double,
        maxTokens: Int,
        forceRediscover: Boolean
    ): Pair<String, String> {
        var failedCachedModel: String? = null
        val cachedModel = if (forceRediscover) null else OnlineApiKeyStore.getCachedModelId(provider)

        // 1. Fast path using cached active model
        if (!cachedModel.isNullOrBlank()) {
            try {
                val reply = callProviderApiForModel(
                    provider = provider,
                    modelId = cachedModel,
                    apiKey = apiKey,
                    systemInstruction = systemInstruction,
                    userPrompt = userPrompt,
                    images = images,
                    jsonMode = jsonMode,
                    temperature = temperature,
                    maxTokens = maxTokens
                )
                return reply to cachedModel
            } catch (e: ProviderHttpException) {
                if (e.isModelRetirementOrUnsupportedError()) {
                    Log.w(
                        MULTI_AI_TAG,
                        "Cached ${provider.id} model '$cachedModel' returned HTTP ${e.statusCode}; clearing cache & rediscovering active models"
                    )
                    OnlineApiKeyStore.clearCachedModelId(provider)
                    failedCachedModel = cachedModel
                } else {
                    throw e
                }
            }
        }

        // 2. Dynamic model discovery + seamless multi-candidate retry
        val discoveredCandidates = DynamicModelDiscovery.discoverActiveModels(provider, apiKey)
            .filterNot { it.equals(failedCachedModel, ignoreCase = true) }
            .take(MAX_DISCOVERY_FALLBACK_ATTEMPTS)

        var lastError: Exception? = null
        for (candidateModelId in discoveredCandidates) {
            try {
                val reply = callProviderApiForModel(
                    provider = provider,
                    modelId = candidateModelId,
                    apiKey = apiKey,
                    systemInstruction = systemInstruction,
                    userPrompt = userPrompt,
                    images = images,
                    jsonMode = jsonMode,
                    temperature = temperature,
                    maxTokens = maxTokens
                )
                OnlineApiKeyStore.saveCachedModelId(provider, candidateModelId)
                return reply to candidateModelId
            } catch (e: ProviderHttpException) {
                lastError = e
                if (e.isModelRetirementOrUnsupportedError()) {
                    Log.w(
                        MULTI_AI_TAG,
                        "Candidate ${provider.id} model '$candidateModelId' failed (HTTP ${e.statusCode}); trying next active model..."
                    )
                    continue
                } else {
                    throw e
                }
            } catch (e: Exception) {
                lastError = e
                throw e
            }
        }

        throw lastError ?: IllegalStateException(
            "${provider.displayName}-এর কোনো সক্রিয় মডেল পাওয়া যায়নি। API Key ও ইন্টারনেট সংযোগ যাচাই করো।"
        )
    }

    private fun callProviderApiForModel(
        provider: OnlineAiProvider,
        modelId: String,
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
                modelId = modelId,
                apiKey = apiKey,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                images = images,
                jsonMode = jsonMode,
                temperature = temperature,
                maxTokens = maxTokens
            )

            OnlineAiProvider.OPENAI -> callOpenAiRest(
                modelId = modelId,
                apiKey = apiKey,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                images = images,
                jsonMode = jsonMode,
                temperature = temperature,
                maxTokens = maxTokens
            )

            OnlineAiProvider.CLAUDE -> callClaudeRest(
                modelId = modelId,
                apiKey = apiKey,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                images = images,
                temperature = temperature,
                maxTokens = maxTokens
            )
        }
    }

    // ==================== 1. Google Gemini REST (Dynamic Model-Agnostic) ====================

    private fun callGeminiRest(
        modelId: String,
        apiKey: String,
        systemInstruction: String,
        userPrompt: String,
        images: List<Bitmap>,
        jsonMode: Boolean,
        temperature: Double,
        maxTokens: Int
    ): String {
        val cleanModel = modelId.removePrefix("models/").trim()
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=$encodedKey"

        // Modern Gemini spec: last content turn strictly has role = "user" with non-empty parts
        val userParts = JSONArray()
        images.take(4).forEach { bmp ->
            val inlineData = JSONObject()
                .put("mime_type", "image/jpeg")
                .put("data", encodeBitmapToJpegBase64(bmp))
            userParts.put(JSONObject().put("inline_data", inlineData))
        }
        val safeUserText = userPrompt.trim().ifBlank { "Please help with this WBBSE Class 10 question." }
        userParts.put(JSONObject().put("text", safeUserText))

        // Strictly modern generationConfig: NO unsupported penalty parameters (presencePenalty/frequencyPenalty)
        val genConfig = JSONObject()
            .put("temperature", temperature.coerceIn(0.0, 2.0))
            .put("maxOutputTokens", maxTokens.coerceIn(16, 8192))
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
                        .put("parts", userParts)
                )
            )
            .put("generationConfig", genConfig)

        val responseStr = executeHttpsPost(
            urlStr = endpoint,
            headers = mapOf("Content-Type" to "application/json; charset=utf-8"),
            body = payload.toString(),
            provider = OnlineAiProvider.GEMINI,
            modelId = cleanModel
        )

        val root = JSONObject(responseStr)
        val candidates = root.optJSONArray("candidates")
        val first = candidates?.optJSONObject(0)
        val contentParts = first?.optJSONObject("content")?.optJSONArray("parts")
        val out = StringBuilder()
        if (contentParts != null) {
            for (i in 0 until contentParts.length()) {
                val partObj = contentParts.optJSONObject(i) ?: continue
                // Skip internal reasoning/thought blocks emitted by newer Gemini 2.5/3+ thinking models
                if (partObj.optBoolean("thought", false)) continue
                val partText = partObj.optString("text").orEmpty()
                if (partText.isNotEmpty()) out.append(partText)
            }
        }
        return out.toString().trim().ifBlank {
            throw IllegalStateException("Gemini থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করো।")
        }
    }

    // ==================== 2. OpenAI ChatGPT REST (Dynamic Model-Agnostic) ====================

    private fun callOpenAiRest(
        modelId: String,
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

        val safeUserText = userPrompt.trim().ifBlank { "Please help with this WBBSE Class 10 question." }
        if (images.isEmpty()) {
            messages.put(
                JSONObject()
                    .put("role", "user")
                    .put("content", safeUserText)
            )
        } else {
            val contentArr = JSONArray()
            contentArr.put(
                JSONObject()
                    .put("type", "text")
                    .put("text", safeUserText)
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

        val lowerModel = modelId.lowercase()
        val usesCompletionTokensParam = lowerModel.startsWith("gpt-5") ||
            lowerModel.startsWith("o1") ||
            lowerModel.startsWith("o3") ||
            lowerModel.startsWith("o4")

        fun buildOpenAiPayload(useMaxCompletionTokens: Boolean, includeTemperature: Boolean): String {
            val payload = JSONObject()
                .put("model", modelId)
                .put("messages", messages)
            if (includeTemperature) {
                payload.put("temperature", temperature.coerceIn(0.0, 2.0))
            }
            if (useMaxCompletionTokens) {
                payload.put("max_completion_tokens", maxTokens.coerceIn(16, 8192))
            } else {
                payload.put("max_tokens", maxTokens.coerceIn(16, 8192))
            }
            if (jsonMode) {
                payload.put("response_format", JSONObject().put("type", "json_object"))
            }
            return payload.toString()
        }

        val headers = mapOf(
            "Content-Type" to "application/json; charset=utf-8",
            "Authorization" to "Bearer $apiKey"
        )

        val responseStr = try {
            executeHttpsPost(
                urlStr = endpoint,
                headers = headers,
                body = buildOpenAiPayload(
                    useMaxCompletionTokens = usesCompletionTokensParam,
                    includeTemperature = !usesCompletionTokensParam
                ),
                provider = OnlineAiProvider.OPENAI,
                modelId = modelId
            )
        } catch (e: ProviderHttpException) {
            val msgLower = e.serverMessage.lowercase()
            // Seamless compatibility retry if a future OpenAI model requires max_completion_tokens or default temperature
            if (
                e.statusCode == 400 &&
                !e.isAuthOrQuotaError() &&
                (msgLower.contains("max_completion_tokens") || msgLower.contains("max_tokens") || msgLower.contains("temperature"))
            ) {
                executeHttpsPost(
                    urlStr = endpoint,
                    headers = headers,
                    body = buildOpenAiPayload(
                        useMaxCompletionTokens = true,
                        includeTemperature = false
                    ),
                    provider = OnlineAiProvider.OPENAI,
                    modelId = modelId
                )
            } else {
                throw e
            }
        }

        val root = JSONObject(responseStr)
        val choice = root.optJSONArray("choices")?.optJSONObject(0)
        val text = choice?.optJSONObject("message")?.optString("content").orEmpty().trim()
        return text.ifBlank {
            throw IllegalStateException("ChatGPT (OpenAI) থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করো।")
        }
    }

    // ==================== 3. Anthropic Claude REST (Dynamic Model-Agnostic) ====================

    private fun callClaudeRest(
        modelId: String,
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
        val safeUserText = userPrompt.trim().ifBlank { "Please help with this WBBSE Class 10 question." }
        contentArr.put(
            JSONObject()
                .put("type", "text")
                .put("text", safeUserText)
        )

        val payload = JSONObject()
            .put("model", modelId)
            .put("max_tokens", maxTokens.coerceIn(16, 8192))
            .put("temperature", temperature.coerceIn(0.0, 1.0))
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
            provider = OnlineAiProvider.CLAUDE,
            modelId = modelId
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
        provider: OnlineAiProvider,
        modelId: String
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
                val lowerErr = serverMsg.lowercase()
                val friendlyBn = when {
                    code == 401 || code == 403 || lowerErr.contains("api key") || lowerErr.contains("invalid x-api-key") ->
                        "🔑 ${provider.displayName} API Key সঠিক নয় বা অনুমতি নেই। 'স্মার্ট সেটিংস'-এ গিয়ে সঠিক Key যাচাই করো।"
                    code == 429 || lowerErr.contains("quota") || lowerErr.contains("rate limit") ->
                        "⏳ ${provider.displayName} API কোটা বা রেট লিমিট পূর্ণ হয়েছে। কিছুক্ষণ পর আবার চেষ্টা করো।"
                    code == 400 ->
                        "⚠️ ${provider.displayName} অনুরোধটি প্রক্রিয়া করা যায়নি। API Key ও ইন্টারনেট সংযোগ যাচাই করো।"
                    code == 404 ->
                        "📡 ${provider.displayName} সক্রিয় মডেলটি এই মুহূর্তে পাওয়া যায়নি। 'স্মার্ট সেটিংস' থেকে API Key পুনরায় যাচাই করো।"
                    code in 500..599 ->
                        "🌐 ${provider.displayName} সার্ভার সাময়িকভাবে ব্যস্ত আছে। কিছুক্ষণ পর আবার চেষ্টা করো।"
                    else ->
                        "🌐 ${provider.displayName} অনলাইন সার্ভারে সংযোগ করা যায়নি। ইন্টারনেট সংযোগ যাচাই করো।"
                }
                throw ProviderHttpException(
                    statusCode = code,
                    serverMessage = serverMsg,
                    provider = provider,
                    attemptedModelId = modelId,
                    friendlyMessage = friendlyBn
                )
            }
            return text
        } catch (e: ProviderHttpException) {
            throw e
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException(toCleanBengaliErrorMessage(e, provider))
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
