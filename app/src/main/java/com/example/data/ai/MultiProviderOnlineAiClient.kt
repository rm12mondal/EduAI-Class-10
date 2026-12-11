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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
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
import java.net.UnknownHostException
import javax.net.ssl.SSLException

private const val MULTI_AI_TAG = "MultiProviderOnlineAi"
private const val PREFS_NAME = "eduai_online_api_keys_prefs"
private const val KEY_ACTIVE_PROVIDER = "active_online_provider"
private const val KEY_ACTIVE_SLOT_INDEX = "active_api_key_slot_index"
private const val KEY_GEMINI_API = "api_key_gemini"
private const val KEY_OPENAI_API = "api_key_openai"
private const val KEY_CLAUDE_API = "api_key_claude"
private const val KEY_OPENROUTER_API = "api_key_openrouter"
private const val KEY_GEMINI_MODEL = "cached_model_gemini"
private const val KEY_OPENAI_MODEL = "cached_model_openai"
private const val KEY_CLAUDE_MODEL = "cached_model_claude"
private const val KEY_OPENROUTER_MODEL = "cached_model_openrouter"
private const val KEY_GEMINI_MODEL_TS = "cached_model_ts_gemini"
private const val KEY_OPENAI_MODEL_TS = "cached_model_ts_openai"
private const val KEY_CLAUDE_MODEL_TS = "cached_model_ts_claude"
private const val KEY_OPENROUTER_MODEL_TS = "cached_model_ts_openrouter"
private const val MODEL_CACHE_TTL_MS = 24L * 60L * 60L * 1000L // 24 hours
private const val EXHAUSTED_COOLDOWN_MS = 60_000L // Auto-reset exhausted keys after 60 seconds
private const val MAX_API_KEY_SLOTS = 4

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
        placeholderHint = "AIzaSy... / AQ...."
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
    ),
    OPENROUTER(
        id = "openrouter",
        displayName = "OpenRouter",
        chipLabel = "OpenRouter",
        defaultModelLabel = "Auto-Router",
        placeholderHint = "sk-or-..."
    );

    companion object {
        fun fromId(id: String?): OnlineAiProvider =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GEMINI

        /**
         * Universal API key auto-detection:
         * - `AQ....` or `AIza...` -> Google Gemini (Google AI Studio & standard Gemini API keys)
         * - `sk-or-...` -> OpenRouter
         * - `sk-ant-...` -> Anthropic Claude
         * - `sk-...` -> OpenAI / ChatGPT
         */
        fun detectFromApiKey(rawKey: String): OnlineAiProvider? {
            val clean = rawKey.trim()
            if (clean.length < 4) return null
            return when {
                clean.startsWith("AQ.", ignoreCase = false) ||
                    clean.startsWith("AIza", ignoreCase = false) -> GEMINI
                clean.startsWith("sk-or-", ignoreCase = true) -> OPENROUTER
                clean.startsWith("sk-ant-", ignoreCase = true) -> CLAUDE
                clean.startsWith("sk-", ignoreCase = true) -> OPENAI
                else -> null
            }
        }
    }
}

enum class ApiKeySlotStatus(
    val id: String,
    val badgeBn: String
) {
    EMPTY("empty", "খালি"),
    READY("ready", "প্রস্তুত (Ready)"),
    ACTIVE("active", "সক্রিয় (Active)"),
    EXHAUSTED("exhausted", "লিমিট শেষ (Exhausted)");

    companion object {
        fun fromId(id: String?): ApiKeySlotStatus =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: EMPTY
    }
}

@Immutable
data class ApiKeySlotInfo(
    val slotNumber: Int, // 1..4 ("Key 1", "Key 2", "Key 3", "Key 4")
    val provider: OnlineAiProvider = OnlineAiProvider.GEMINI,
    val hasKey: Boolean = false,
    val maskedKey: String = "",
    val cachedModelId: String = "",
    val manualModelOverride: String = "",
    val discoveredModels: List<String> = emptyList(),
    val status: ApiKeySlotStatus = ApiKeySlotStatus.EMPTY,
    val lastStatusNoteBn: String = ""
) {
    val slotLabel: String
        get() = "Key $slotNumber"

    val isAutoModelMode: Boolean
        get() = manualModelOverride.isBlank()

    val resolvedModelLabel: String
        get() = manualModelOverride.ifBlank { cachedModelId.ifBlank { provider.defaultModelLabel } }

    val providerWithModelBadge: String
        get() = "${provider.displayName} ($resolvedModelLabel)"
}

@Immutable
data class OnlineAiConfigState(
    val activeProvider: OnlineAiProvider = OnlineAiProvider.GEMINI,
    val activeSlotNumber: Int = 1,
    val keySlots: List<ApiKeySlotInfo> = (1..4).map { ApiKeySlotInfo(slotNumber = it) },
    val hasGeminiKey: Boolean = false,
    val hasOpenAiKey: Boolean = false,
    val hasClaudeKey: Boolean = false,
    val hasOpenRouterKey: Boolean = false,
    val geminiKeyMasked: String = "",
    val openAiKeyMasked: String = "",
    val claudeKeyMasked: String = "",
    val openRouterKeyMasked: String = "",
    val geminiCachedModel: String = "",
    val openAiCachedModel: String = "",
    val claudeCachedModel: String = "",
    val openRouterCachedModel: String = "",
    val isVerifying: Boolean = false,
    val isRefreshingModels: Boolean = false,
    val verifyingSlotNumber: Int? = null,
    val verificationMessage: String? = null,
    val verificationSucceeded: Boolean? = null,
    val latestRotationNoticeBn: String? = null
) {
    val activeSlotInfo: ApiKeySlotInfo?
        get() = keySlots.firstOrNull { it.slotNumber == activeSlotNumber && it.hasKey }
            ?: keySlots.firstOrNull { it.hasKey && it.status != ApiKeySlotStatus.EXHAUSTED }
            ?: keySlots.firstOrNull { it.hasKey }

    val savedKeysCount: Int
        get() = keySlots.count { it.hasKey }

    val availableKeysCount: Int
        get() = keySlots.count { it.hasKey && it.status != ApiKeySlotStatus.EXHAUSTED }

    val hasActiveApiKey: Boolean
        get() = keySlots.any { it.hasKey } || hasKeyFor(activeProvider)

    val activeMaskedKey: String
        get() = activeSlotInfo?.maskedKey?.takeIf { it.isNotBlank() } ?: maskedKeyFor(activeProvider)

    val activeModelId: String
        get() = activeSlotInfo?.resolvedModelLabel ?: resolvedModelIdFor(activeProvider)

    val activeProviderBadge: String
        get() = activeSlotInfo?.let { "${it.slotLabel} • ${it.provider.displayName} (${it.resolvedModelLabel})" }
            ?: "${activeProvider.displayName} ($activeModelId)"

    fun slotInfo(slotNumber: Int): ApiKeySlotInfo =
        keySlots.firstOrNull { it.slotNumber == slotNumber } ?: ApiKeySlotInfo(slotNumber = slotNumber)

    fun hasKeyFor(provider: OnlineAiProvider): Boolean = when (provider) {
        OnlineAiProvider.GEMINI -> hasGeminiKey || keySlots.any { it.hasKey && it.provider == OnlineAiProvider.GEMINI }
        OnlineAiProvider.OPENAI -> hasOpenAiKey || keySlots.any { it.hasKey && it.provider == OnlineAiProvider.OPENAI }
        OnlineAiProvider.CLAUDE -> hasClaudeKey || keySlots.any { it.hasKey && it.provider == OnlineAiProvider.CLAUDE }
        OnlineAiProvider.OPENROUTER -> hasOpenRouterKey || keySlots.any { it.hasKey && it.provider == OnlineAiProvider.OPENROUTER }
    }

    fun maskedKeyFor(provider: OnlineAiProvider): String = when (provider) {
        OnlineAiProvider.GEMINI -> geminiKeyMasked
        OnlineAiProvider.OPENAI -> openAiKeyMasked
        OnlineAiProvider.CLAUDE -> claudeKeyMasked
        OnlineAiProvider.OPENROUTER -> openRouterKeyMasked
    }

    fun resolvedModelIdFor(provider: OnlineAiProvider): String {
        val slotModel = keySlots.firstOrNull { it.hasKey && it.provider == provider && it.resolvedModelLabel.isNotBlank() }?.resolvedModelLabel
        if (!slotModel.isNullOrBlank()) return slotModel
        val cached = when (provider) {
            OnlineAiProvider.GEMINI -> geminiCachedModel
            OnlineAiProvider.OPENAI -> openAiCachedModel
            OnlineAiProvider.CLAUDE -> claudeCachedModel
            OnlineAiProvider.OPENROUTER -> openRouterCachedModel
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
     * Returns true when the server error indicates an invalid/unauthorized API key
     * (where switching models on the same key cannot succeed).
     */
    fun isAuthError(): Boolean {
        if (statusCode == 401 || statusCode == 403) return true
        val msg = serverMessage.lowercase()
        return msg.contains("api key not valid") ||
            msg.contains("api_key_invalid") ||
            msg.contains("invalid api key") ||
            msg.contains("incorrect api key") ||
            msg.contains("invalid x-api-key") ||
            msg.contains("invalid authentication") ||
            msg.contains("authentication") ||
            msg.contains("permission_denied") ||
            msg.contains("billing")
    }

    /**
     * Returns true when the server error indicates an invalid/unauthorized API key or quota limit.
     */
    fun isAuthOrQuotaError(): Boolean {
        if (isAuthError() || statusCode == 429) return true
        val msg = serverMessage.lowercase()
        return msg.contains("quota") || msg.contains("rate limit")
    }

    /**
     * Self-healing fallback predicate:
     * Returns true on HTTP 404 (Model Deprecated/Not Found), HTTP 429 (Model Quota Exceeded),
     * HTTP 503 (High Demand / Service Unavailable), HTTP 500/502/504 (Transient Server Errors),
     * or non-auth HTTP 400 mentioning an unsupported model so the runtime automatically
     * invalidates cache, re-fetches live `/models`, picks the next working model, and retries seamlessly.
     */
    fun isRecoverableByModelFallback(): Boolean {
        if (isAuthError()) return false
        return statusCode == 404 ||
            statusCode == 429 ||
            statusCode == 503 ||
            statusCode == 500 ||
            statusCode == 502 ||
            statusCode == 504 ||
            (statusCode == 400 && serverMessage.lowercase().contains("model"))
    }
}

/**
 * Local SharedPreferences store for Multi-Provider API Keys AND dynamically discovered active Model IDs
 * (Gemini, OpenAI ChatGPT, Anthropic Claude).
 * Zero Firebase dependency, zero main-thread blocking, instant reactive StateFlow updates.
 */
object OnlineApiKeyStore {
    const val MAX_API_KEY_SLOTS = 4

    @Volatile
    private var prefs: SharedPreferences? = null

    private val _state = MutableStateFlow(OnlineAiConfigState())
    val state: StateFlow<OnlineAiConfigState> = _state.asStateFlow()

    private val _rotationToastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val rotationToastEvents: SharedFlow<String> = _rotationToastEvents.asSharedFlow()

    private val cooldownScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val slotResetJobs = mutableMapOf<Int, Job>()

    fun init(context: Context) {
        if (prefs == null) {
            synchronized(this) {
                if (prefs == null) {
                    prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                }
            }
        }
        migrateLegacySingleKeysToSlotsIfNeeded()
        refreshState(preserveStatus = false)
    }

    private fun migrateLegacySingleKeysToSlotsIfNeeded() {
        val p = prefs ?: return
        val anySlotPopulated = (1..MAX_API_KEY_SLOTS).any { slot ->
            p.getString(slotKeyPref(slot), "").orEmpty().isNotBlank()
        }
        if (anySlotPopulated) return

        val legacyGemini = p.getString(KEY_GEMINI_API, "").orEmpty().trim()
        val legacyOpenAi = p.getString(KEY_OPENAI_API, "").orEmpty().trim()
        val legacyClaude = p.getString(KEY_CLAUDE_API, "").orEmpty().trim()
        val legacyItems = buildList {
            if (legacyGemini.isNotBlank()) add(Triple(OnlineAiProvider.GEMINI, legacyGemini, p.getString(KEY_GEMINI_MODEL, "").orEmpty().trim()))
            if (legacyOpenAi.isNotBlank()) add(Triple(OnlineAiProvider.OPENAI, legacyOpenAi, p.getString(KEY_OPENAI_MODEL, "").orEmpty().trim()))
            if (legacyClaude.isNotBlank()) add(Triple(OnlineAiProvider.CLAUDE, legacyClaude, p.getString(KEY_CLAUDE_MODEL, "").orEmpty().trim()))
        }
        if (legacyItems.isEmpty()) return

        val editor = p.edit()
        legacyItems.forEachIndexed { idx, (prov, keyVal, modelVal) ->
            val slot = idx + 1
            editor.putString(slotKeyPref(slot), keyVal)
            editor.putString(slotProviderPref(slot), prov.id)
            if (modelVal.isNotBlank()) {
                editor.putString(slotModelPref(slot), modelVal)
            }
            editor.putString(slotStatusPref(slot), if (slot == 1) ApiKeySlotStatus.ACTIVE.id else ApiKeySlotStatus.READY.id)
        }
        editor.putInt(KEY_ACTIVE_SLOT_INDEX, 1)
        editor.apply()
    }

    fun getActiveProvider(): OnlineAiProvider = _state.value.activeSlotInfo?.provider ?: _state.value.activeProvider

    fun getActiveSlotNumber(): Int = _state.value.activeSlotInfo?.slotNumber ?: _state.value.activeSlotNumber

    fun getSlotRawApiKey(slotNumber: Int): String {
        val p = prefs ?: return ""
        return p.getString(slotKeyPref(slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)), "").orEmpty().trim()
    }

    fun getSlotProvider(slotNumber: Int): OnlineAiProvider {
        val p = prefs ?: return OnlineAiProvider.GEMINI
        val slotNum = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val rawKey = getSlotRawApiKey(slotNum)
        val detected = OnlineAiProvider.detectFromApiKey(rawKey)
        if (detected != null) return detected
        return OnlineAiProvider.fromId(p.getString(slotProviderPref(slotNum), OnlineAiProvider.GEMINI.id))
    }

    fun getApiKeyFor(provider: OnlineAiProvider): String {
        val p = prefs ?: return ""
        val activeSlot = _state.value.activeSlotInfo
        if (activeSlot != null && activeSlot.hasKey && activeSlot.provider == provider) {
            val k = getSlotRawApiKey(activeSlot.slotNumber)
            if (k.isNotBlank()) return k
        }
        for (slot in 1..MAX_API_KEY_SLOTS) {
            val k = getSlotRawApiKey(slot)
            if (k.isNotBlank() && getSlotProvider(slot) == provider) return k
        }
        return p.getString(prefKeyFor(provider), "").orEmpty().trim()
    }

    fun getActiveApiKey(): String {
        val activeSlot = _state.value.activeSlotInfo
        if (activeSlot != null && activeSlot.hasKey) {
            val k = getSlotRawApiKey(activeSlot.slotNumber)
            if (k.isNotBlank()) return k
        }
        for (slot in 1..MAX_API_KEY_SLOTS) {
            val k = getSlotRawApiKey(slot)
            if (k.isNotBlank()) return k
        }
        return getApiKeyFor(_state.value.activeProvider)
    }

    fun hasActiveApiKey(): Boolean = getActiveApiKey().isNotBlank()

    /**
     * Returns all populated slots (1..4) ordered starting from the currently active slot,
     * prioritizing non-exhausted slots first, then exhausted slots as a final retry pass.
     */
    fun getRotationOrderedPopulatedSlots(): List<Int> {
        autoResetExpiredExhaustedSlots()
        val populated = (1..MAX_API_KEY_SLOTS).filter { getSlotRawApiKey(it).isNotBlank() }
        if (populated.isEmpty()) return emptyList()
        val currentActive = _state.value.activeSlotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val startIdx = populated.indexOf(currentActive).takeIf { it >= 0 } ?: 0
        val circular = populated.indices.map { offset ->
            populated[(startIdx + offset) % populated.size]
        }
        val nonExhausted = circular.filter { slot ->
            _state.value.slotInfo(slot).status != ApiKeySlotStatus.EXHAUSTED
        }
        val exhausted = circular.filter { slot ->
            _state.value.slotInfo(slot).status == ApiKeySlotStatus.EXHAUSTED
        }
        return (nonExhausted + exhausted).distinct()
    }

    /**
     * Returns the locally cached working model ID ONLY if it is still within the 24-hour TTL window
     * and not a deprecated Gemini 1.x model. Otherwise returns null to trigger fresh live `/models` discovery.
     */
    fun getCachedModelIdForSlot(slotNumber: Int, provider: OnlineAiProvider): String? {
        val p = prefs ?: return null
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val cachedTs = p.getLong(slotModelTsPref(slot), 0L)
        val isFresh = cachedTs > 0L && (System.currentTimeMillis() - cachedTs) < MODEL_CACHE_TTL_MS
        if (isFresh) {
            val slotModel = p.getString(slotModelPref(slot), null)
                ?.trim()
                ?.takeIf { it.isNotBlank() && !isDeprecatedGeminiModel(provider, it) }
            if (slotModel != null) return slotModel
        }
        return getCachedModelId(provider)
    }

    fun getManualModelOverrideForSlot(slotNumber: Int): String? {
        val p = prefs ?: return null
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        return p.getString(slotManualModelPref(slot), null)?.trim()?.takeIf { it.isNotBlank() }
    }

    fun setManualModelOverrideForSlot(slotNumber: Int, modelId: String?) {
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val clean = modelId?.trim().orEmpty()
        val editor = prefs?.edit() ?: return
        if (clean.isBlank()) {
            editor.remove(slotManualModelPref(slot))
            editor.putString(slotNotePref(slot), "Auto (সবচেয়ে নতুন ও ফাস্ট মডেল)")
        } else {
            editor.putString(slotManualModelPref(slot), clean)
            editor.putString(slotModelPref(slot), clean)
            editor.putLong(slotModelTsPref(slot), System.currentTimeMillis())
            editor.putString(slotNotePref(slot), "Manual • $clean")
        }
        editor.apply()
        refreshState(preserveStatus = true)
    }

    fun saveDiscoveredModelsForSlot(slotNumber: Int, models: List<String>) {
        if (models.isEmpty()) return
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val serialized = models.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(24).joinToString("|")
        prefs?.edit()?.putString(slotDiscoveredModelsPref(slot), serialized)?.apply()
        refreshState(preserveStatus = true)
    }

    fun saveCachedModelIdForSlot(slotNumber: Int, provider: OnlineAiProvider, modelId: String) {
        val clean = modelId.trim()
        if (clean.isBlank()) return
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val now = System.currentTimeMillis()
        prefs?.edit()
            ?.putString(slotModelPref(slot), clean)
            ?.putLong(slotModelTsPref(slot), now)
            ?.putString(modelPrefKeyFor(provider), clean)
            ?.putLong(modelTsPrefKeyFor(provider), now)
            ?.apply()
        refreshState(preserveStatus = true)
    }

    fun clearCachedModelIdForSlot(slotNumber: Int, provider: OnlineAiProvider) {
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        prefs?.edit()
            ?.remove(slotModelPref(slot))
            ?.remove(slotModelTsPref(slot))
            ?.remove(modelPrefKeyFor(provider))
            ?.remove(modelTsPrefKeyFor(provider))
            ?.apply()
        refreshState(preserveStatus = true)
    }

    fun getCachedModelId(provider: OnlineAiProvider): String? {
        val p = prefs ?: return null
        val cachedTs = p.getLong(modelTsPrefKeyFor(provider), 0L)
        val isFresh = cachedTs > 0L && (System.currentTimeMillis() - cachedTs) < MODEL_CACHE_TTL_MS
        if (!isFresh) return null
        return p.getString(modelPrefKeyFor(provider), null)
            ?.trim()
            ?.takeIf { it.isNotBlank() && !isDeprecatedGeminiModel(provider, it) }
    }

    private fun isDeprecatedGeminiModel(provider: OnlineAiProvider, modelId: String): Boolean {
        return provider == OnlineAiProvider.GEMINI && modelId.lowercase().startsWith("gemini-1.")
    }

    fun saveCachedModelId(provider: OnlineAiProvider, modelId: String) {
        val clean = modelId.trim()
        if (clean.isBlank()) return
        val activeSlot = getActiveSlotNumber()
        val now = System.currentTimeMillis()
        prefs?.edit()
            ?.putString(modelPrefKeyFor(provider), clean)
            ?.putLong(modelTsPrefKeyFor(provider), now)
            ?.putString(slotModelPref(activeSlot), clean)
            ?.putLong(slotModelTsPref(activeSlot), now)
            ?.apply()
        refreshState(preserveStatus = true)
    }

    fun clearCachedModelId(provider: OnlineAiProvider) {
        prefs?.edit()
            ?.remove(modelPrefKeyFor(provider))
            ?.remove(modelTsPrefKeyFor(provider))
            ?.apply()
        refreshState(preserveStatus = true)
    }

    fun setRefreshingModels(refreshing: Boolean) {
        _state.value = _state.value.copy(isRefreshingModels = refreshing)
    }

    fun selectProvider(provider: OnlineAiProvider) {
        prefs?.edit()?.putString(KEY_ACTIVE_PROVIDER, provider.id)?.apply()
        val matchingSlot = _state.value.keySlots.firstOrNull { it.hasKey && it.provider == provider }?.slotNumber
        if (matchingSlot != null) {
            selectActiveSlot(matchingSlot)
        } else {
            _state.value = _state.value.copy(
                activeProvider = provider,
                verificationMessage = null,
                verificationSucceeded = null
            )
        }
    }

    fun selectActiveSlot(slotNumber: Int) {
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val p = prefs ?: return
        val keyVal = getSlotRawApiKey(slot)
        val prov = if (keyVal.isNotBlank()) getSlotProvider(slot) else _state.value.activeProvider
        val editor = p.edit()
            .putInt(KEY_ACTIVE_SLOT_INDEX, slot)
            .putString(KEY_ACTIVE_PROVIDER, prov.id)
        if (keyVal.isNotBlank()) {
            editor.putString(slotStatusPref(slot), ApiKeySlotStatus.ACTIVE.id)
            editor.remove(slotExhaustedTsPref(slot))
            cancelSlotAutoResetTimer(slot)
        }
        editor.apply()
        refreshState(preserveStatus = true)
    }

    fun saveApiKeyInSlot(
        slotNumber: Int,
        fallbackProvider: OnlineAiProvider,
        rawKey: String,
        makeActive: Boolean = true
    ): OnlineAiProvider {
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val clean = rawKey.trim()
        val resolvedProvider = OnlineAiProvider.detectFromApiKey(clean) ?: fallbackProvider
        val editor = prefs?.edit()
            ?.putString(slotKeyPref(slot), clean)
            ?.putString(slotProviderPref(slot), resolvedProvider.id)
            ?.remove(slotModelPref(slot))
            ?.remove(slotModelTsPref(slot))
            ?.remove(slotManualModelPref(slot))
            ?.remove(slotDiscoveredModelsPref(slot))
            ?.putString(slotStatusPref(slot), if (makeActive) ApiKeySlotStatus.ACTIVE.id else ApiKeySlotStatus.READY.id)
            ?.remove(slotExhaustedTsPref(slot))
            ?.putString(slotNotePref(slot), "প্রস্তুত • ${resolvedProvider.chipLabel}")
            ?.putString(prefKeyFor(resolvedProvider), clean)
            ?.remove(modelPrefKeyFor(resolvedProvider))
            ?.remove(modelTsPrefKeyFor(resolvedProvider))
        cancelSlotAutoResetTimer(slot)
        if (makeActive) {
            editor?.putInt(KEY_ACTIVE_SLOT_INDEX, slot)
            editor?.putString(KEY_ACTIVE_PROVIDER, resolvedProvider.id)
        }
        editor?.apply()
        refreshState(preserveStatus = false)
        return resolvedProvider
    }

    /**
     * Legacy single-key save entry point — saves into the currently selected slot (or Slot 1).
     */
    fun saveApiKey(provider: OnlineAiProvider, rawKey: String): OnlineAiProvider {
        val targetSlot = _state.value.activeSlotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        return saveApiKeyInSlot(
            slotNumber = targetSlot,
            fallbackProvider = provider,
            rawKey = rawKey,
            makeActive = true
        )
    }

    fun clearApiKeySlot(slotNumber: Int) {
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val prevProvider = getSlotProvider(slot)
        prefs?.edit()
            ?.remove(slotKeyPref(slot))
            ?.remove(slotProviderPref(slot))
            ?.remove(slotModelPref(slot))
            ?.remove(slotModelTsPref(slot))
            ?.remove(slotManualModelPref(slot))
            ?.remove(slotDiscoveredModelsPref(slot))
            ?.remove(slotStatusPref(slot))
            ?.remove(slotExhaustedTsPref(slot))
            ?.remove(slotNotePref(slot))
            ?.apply()
        cancelSlotAutoResetTimer(slot)

        // If another slot exists, make the first available slot active
        val nextAvailable = (1..MAX_API_KEY_SLOTS).firstOrNull { it != slot && getSlotRawApiKey(it).isNotBlank() }
        if (nextAvailable != null) {
            prefs?.edit()
                ?.putInt(KEY_ACTIVE_SLOT_INDEX, nextAvailable)
                ?.putString(KEY_ACTIVE_PROVIDER, getSlotProvider(nextAvailable).id)
                ?.putString(slotStatusPref(nextAvailable), ApiKeySlotStatus.ACTIVE.id)
                ?.apply()
        }
        refreshState(preserveStatus = false)
        _state.value = _state.value.copy(
            verificationMessage = "Key $slot (${prevProvider.displayName}) মুছে ফেলা হয়েছে।",
            verificationSucceeded = null
        )
    }

    fun clearApiKey(provider: OnlineAiProvider) {
        val matchingSlot = _state.value.keySlots.firstOrNull { it.hasKey && it.provider == provider }?.slotNumber
        if (matchingSlot != null) {
            clearApiKeySlot(matchingSlot)
            return
        }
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

    fun resetExhaustedKeyStatuses() {
        val p = prefs ?: return
        val editor = p.edit()
        val activeSlot = p.getInt(KEY_ACTIVE_SLOT_INDEX, 1).coerceIn(1, MAX_API_KEY_SLOTS)
        for (slot in 1..MAX_API_KEY_SLOTS) {
            cancelSlotAutoResetTimer(slot)
            editor.remove(slotExhaustedTsPref(slot))
            if (getSlotRawApiKey(slot).isNotBlank()) {
                val status = if (slot == activeSlot) ApiKeySlotStatus.ACTIVE else ApiKeySlotStatus.READY
                editor.putString(slotStatusPref(slot), status.id)
                editor.putString(slotNotePref(slot), "পুনরায় সক্রিয় করা হয়েছে")
            }
        }
        editor.apply()
        refreshState(preserveStatus = false)
        _state.value = _state.value.copy(
            verificationMessage = "✅ সব সেভ করা API Key পুনরায় সক্রিয় (Ready) করা হয়েছে।",
            verificationSucceeded = true
        )
    }

    /**
     * Automatically resets any slot marked EXHAUSTED once its 60-second cooldown has elapsed
     * (or if a legacy EXHAUSTED status has no recorded timestamp), ensuring single-key users
     * are never permanently locked out.
     */
    fun autoResetExpiredExhaustedSlots() {
        val p = prefs ?: return
        if (pruneExpiredExhaustedSlots(p)) {
            refreshState(preserveStatus = true)
        }
    }

    private fun pruneExpiredExhaustedSlots(p: SharedPreferences): Boolean {
        val now = System.currentTimeMillis()
        val activeSlot = p.getInt(KEY_ACTIVE_SLOT_INDEX, 1).coerceIn(1, MAX_API_KEY_SLOTS)
        var changed = false
        val editor = p.edit()
        for (slot in 1..MAX_API_KEY_SLOTS) {
            val rawKey = p.getString(slotKeyPref(slot), "").orEmpty().trim()
            val rawStatus = ApiKeySlotStatus.fromId(p.getString(slotStatusPref(slot), null))
            if (rawKey.isNotBlank() && rawStatus == ApiKeySlotStatus.EXHAUSTED) {
                val exhaustedAt = p.getLong(slotExhaustedTsPref(slot), 0L)
                val elapsed = now - exhaustedAt
                if (exhaustedAt <= 0L || elapsed >= EXHAUSTED_COOLDOWN_MS) {
                    val restored = if (slot == activeSlot) ApiKeySlotStatus.ACTIVE else ApiKeySlotStatus.READY
                    editor.putString(slotStatusPref(slot), restored.id)
                    editor.remove(slotExhaustedTsPref(slot))
                    editor.putString(slotNotePref(slot), "পুনরায় সক্রিয় (৬০ সেকেন্ড অটো-রিসেট)")
                    cancelSlotAutoResetTimer(slot)
                    changed = true
                } else {
                    scheduleSlotAutoResetTimer(slot, (EXHAUSTED_COOLDOWN_MS - elapsed).coerceAtLeast(1_000L))
                }
            }
        }
        if (changed) {
            editor.apply()
        }
        return changed
    }

    private fun scheduleSlotAutoResetTimer(slot: Int, delayMs: Long = EXHAUSTED_COOLDOWN_MS) {
        synchronized(slotResetJobs) {
            val existing = slotResetJobs[slot]
            if (existing?.isActive == true) return
            slotResetJobs[slot] = cooldownScope.launch {
                delay(delayMs)
                autoResetExpiredExhaustedSlots()
            }
        }
    }

    private fun cancelSlotAutoResetTimer(slot: Int) {
        synchronized(slotResetJobs) {
            slotResetJobs.remove(slot)?.cancel()
        }
    }

    /**
     * Marks a slot as EXHAUSTED strictly on HTTP 429 (Quota Exceeded / Resource Exhausted),
     * records a 60-second auto-reset timestamp/timer, and rotates to the next available slot if any.
     */
    internal fun markSlotExhaustedAndRotate(
        failedSlotNumber: Int,
        reasonBn: String,
        nextSlotNumber: Int?
    ): String? {
        val p = prefs ?: return null
        val failedSlot = failedSlotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val now = System.currentTimeMillis()
        val editor = p.edit()
            .putString(slotStatusPref(failedSlot), ApiKeySlotStatus.EXHAUSTED.id)
            .putLong(slotExhaustedTsPref(failedSlot), now)
            .putString(slotNotePref(failedSlot), "$reasonBn • ৬০ সেকেন্ড পর স্বয়ংক্রিয় রিসেট")

        var rotationToast: String? = null
        if (nextSlotNumber != null && nextSlotNumber != failedSlot) {
            val nextSlot = nextSlotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
            val nextProvider = getSlotProvider(nextSlot)
            editor.putInt(KEY_ACTIVE_SLOT_INDEX, nextSlot)
            editor.putString(KEY_ACTIVE_PROVIDER, nextProvider.id)
            editor.putString(slotStatusPref(nextSlot), ApiKeySlotStatus.ACTIVE.id)
            editor.remove(slotExhaustedTsPref(nextSlot))
            editor.putString(slotNotePref(nextSlot), "অটো-ফেইলওভার সক্রিয়")
            cancelSlotAutoResetTimer(nextSlot)
            rotationToast = "🔄 Key $failedSlot-এর কোটা লিমিট শেষ (429), স্বয়ংক্রিয়ভাবে Key $nextSlot (${nextProvider.displayName}) চালু হয়েছে"
        }
        editor.apply()
        cancelSlotAutoResetTimer(failedSlot)
        scheduleSlotAutoResetTimer(failedSlot, EXHAUSTED_COOLDOWN_MS)
        refreshState(preserveStatus = true)
        if (rotationToast != null) {
            _state.value = _state.value.copy(latestRotationNoticeBn = rotationToast)
            _rotationToastEvents.tryEmit(rotationToast)
        }
        return rotationToast
    }

    internal fun markSlotActiveSuccess(slotNumber: Int, provider: OnlineAiProvider, modelId: String) {
        val slot = slotNumber.coerceIn(1, MAX_API_KEY_SLOTS)
        val now = System.currentTimeMillis()
        cancelSlotAutoResetTimer(slot)
        prefs?.edit()
            ?.putInt(KEY_ACTIVE_SLOT_INDEX, slot)
            ?.putString(KEY_ACTIVE_PROVIDER, provider.id)
            ?.putString(slotProviderPref(slot), provider.id)
            ?.putString(slotModelPref(slot), modelId)
            ?.putLong(slotModelTsPref(slot), now)
            ?.putString(slotStatusPref(slot), ApiKeySlotStatus.ACTIVE.id)
            ?.remove(slotExhaustedTsPref(slot))
            ?.putString(slotNotePref(slot), "সক্রিয় • $modelId")
            ?.putString(modelPrefKeyFor(provider), modelId)
            ?.putLong(modelTsPrefKeyFor(provider), now)
            ?.apply()
        refreshState(preserveStatus = true)
    }

    fun setVerifying(
        verifying: Boolean,
        provider: OnlineAiProvider = getActiveProvider(),
        slotNumber: Int? = null
    ) {
        val slotTag = slotNumber?.let { "Key $it (${provider.displayName})" } ?: provider.displayName
        _state.value = _state.value.copy(
            isVerifying = verifying,
            verifyingSlotNumber = if (verifying) slotNumber else null,
            verificationMessage = if (verifying) {
                "$slotTag-এর সর্বশেষ সক্রিয় মডেল খোঁজা ও Key যাচাই করা হচ্ছে..."
            } else {
                _state.value.verificationMessage
            },
            verificationSucceeded = if (verifying) null else _state.value.verificationSucceeded
        )
    }

    fun setVerificationResult(succeeded: Boolean, message: String) {
        _state.value = _state.value.copy(
            isVerifying = false,
            verifyingSlotNumber = null,
            verificationSucceeded = succeeded,
            verificationMessage = message
        )
    }

    private fun refreshState(preserveStatus: Boolean) {
        val p = prefs ?: return
        pruneExpiredExhaustedSlots(p)
        val savedActiveSlot = p.getInt(KEY_ACTIVE_SLOT_INDEX, 1).coerceIn(1, MAX_API_KEY_SLOTS)
        val firstPopulatedSlot = (1..MAX_API_KEY_SLOTS).firstOrNull {
            p.getString(slotKeyPref(it), "").orEmpty().isNotBlank()
        }
        val effectiveActiveSlot = if (p.getString(slotKeyPref(savedActiveSlot), "").orEmpty().isNotBlank()) {
            savedActiveSlot
        } else {
            firstPopulatedSlot ?: savedActiveSlot
        }

        val slots = (1..MAX_API_KEY_SLOTS).map { slotNum ->
            val rawKey = p.getString(slotKeyPref(slotNum), "").orEmpty().trim()
            val hasKey = rawKey.isNotBlank()
            val storedProvider = OnlineAiProvider.fromId(p.getString(slotProviderPref(slotNum), OnlineAiProvider.GEMINI.id))
            val resolvedProvider = OnlineAiProvider.detectFromApiKey(rawKey) ?: storedProvider
            val rawCachedModel = p.getString(slotModelPref(slotNum), "").orEmpty().trim()
            val cachedModel = if (isDeprecatedGeminiModel(resolvedProvider, rawCachedModel)) "" else rawCachedModel
            val manualModel = p.getString(slotManualModelPref(slotNum), "").orEmpty().trim()
            val discoveredList = p.getString(slotDiscoveredModelsPref(slotNum), "")
                .orEmpty()
                .split("|")
                .map { it.trim() }
                .filter { it.isNotBlank() && !isDeprecatedGeminiModel(resolvedProvider, it) }
                .distinct()
            val rawStatus = ApiKeySlotStatus.fromId(p.getString(slotStatusPref(slotNum), null))
            val effectiveStatus = when {
                !hasKey -> ApiKeySlotStatus.EMPTY
                rawStatus == ApiKeySlotStatus.EXHAUSTED -> ApiKeySlotStatus.EXHAUSTED
                slotNum == effectiveActiveSlot -> ApiKeySlotStatus.ACTIVE
                else -> ApiKeySlotStatus.READY
            }
            val note = p.getString(slotNotePref(slotNum), "").orEmpty().trim()
            ApiKeySlotInfo(
                slotNumber = slotNum,
                provider = resolvedProvider,
                hasKey = hasKey,
                maskedKey = maskKey(rawKey),
                cachedModelId = cachedModel,
                manualModelOverride = manualModel,
                discoveredModels = discoveredList,
                status = effectiveStatus,
                lastStatusNoteBn = note
            )
        }

        val activeSlotObj = slots.firstOrNull { it.slotNumber == effectiveActiveSlot && it.hasKey }
            ?: slots.firstOrNull { it.hasKey && it.status != ApiKeySlotStatus.EXHAUSTED }
            ?: slots.firstOrNull { it.hasKey }

        val provider = activeSlotObj?.provider
            ?: OnlineAiProvider.fromId(p.getString(KEY_ACTIVE_PROVIDER, OnlineAiProvider.GEMINI.id))

        val gemini = p.getString(KEY_GEMINI_API, "").orEmpty().trim()
            .ifBlank { slots.firstOrNull { it.hasKey && it.provider == OnlineAiProvider.GEMINI }?.let { getSlotRawApiKey(it.slotNumber) }.orEmpty() }
        val openai = p.getString(KEY_OPENAI_API, "").orEmpty().trim()
            .ifBlank { slots.firstOrNull { it.hasKey && it.provider == OnlineAiProvider.OPENAI }?.let { getSlotRawApiKey(it.slotNumber) }.orEmpty() }
        val claude = p.getString(KEY_CLAUDE_API, "").orEmpty().trim()
            .ifBlank { slots.firstOrNull { it.hasKey && it.provider == OnlineAiProvider.CLAUDE }?.let { getSlotRawApiKey(it.slotNumber) }.orEmpty() }
        val openrouter = p.getString(KEY_OPENROUTER_API, "").orEmpty().trim()
            .ifBlank { slots.firstOrNull { it.hasKey && it.provider == OnlineAiProvider.OPENROUTER }?.let { getSlotRawApiKey(it.slotNumber) }.orEmpty() }

        val rawGeminiModel = p.getString(KEY_GEMINI_MODEL, "").orEmpty().trim()
        val geminiModel = if (isDeprecatedGeminiModel(OnlineAiProvider.GEMINI, rawGeminiModel)) "" else rawGeminiModel
        val openaiModel = p.getString(KEY_OPENAI_MODEL, "").orEmpty().trim()
        val claudeModel = p.getString(KEY_CLAUDE_MODEL, "").orEmpty().trim()
        val openrouterModel = p.getString(KEY_OPENROUTER_MODEL, "").orEmpty().trim()
        val prev = _state.value

        _state.value = OnlineAiConfigState(
            activeProvider = provider,
            activeSlotNumber = effectiveActiveSlot,
            keySlots = slots,
            hasGeminiKey = gemini.isNotBlank(),
            hasOpenAiKey = openai.isNotBlank(),
            hasClaudeKey = claude.isNotBlank(),
            hasOpenRouterKey = openrouter.isNotBlank(),
            geminiKeyMasked = maskKey(gemini),
            openAiKeyMasked = maskKey(openai),
            claudeKeyMasked = maskKey(claude),
            openRouterKeyMasked = maskKey(openrouter),
            geminiCachedModel = geminiModel,
            openAiCachedModel = openaiModel,
            claudeCachedModel = claudeModel,
            openRouterCachedModel = openrouterModel,
            isVerifying = if (preserveStatus) prev.isVerifying else false,
            isRefreshingModels = if (preserveStatus) prev.isRefreshingModels else false,
            verifyingSlotNumber = if (preserveStatus) prev.verifyingSlotNumber else null,
            verificationMessage = if (preserveStatus) prev.verificationMessage else null,
            verificationSucceeded = if (preserveStatus) prev.verificationSucceeded else null,
            latestRotationNoticeBn = if (preserveStatus) prev.latestRotationNoticeBn else null
        )
    }

    private fun slotKeyPref(slot: Int): String = "api_key_slot_$slot"
    private fun slotProviderPref(slot: Int): String = "api_provider_slot_$slot"
    private fun slotModelPref(slot: Int): String = "api_model_slot_$slot"
    private fun slotModelTsPref(slot: Int): String = "api_model_ts_slot_$slot"
    private fun slotManualModelPref(slot: Int): String = "api_manual_model_slot_$slot"
    private fun slotDiscoveredModelsPref(slot: Int): String = "api_discovered_models_slot_$slot"
    private fun slotStatusPref(slot: Int): String = "api_status_slot_$slot"
    private fun slotExhaustedTsPref(slot: Int): String = "api_exhausted_ts_slot_$slot"
    private fun slotNotePref(slot: Int): String = "api_note_slot_$slot"

    private fun prefKeyFor(provider: OnlineAiProvider): String = when (provider) {
        OnlineAiProvider.GEMINI -> KEY_GEMINI_API
        OnlineAiProvider.OPENAI -> KEY_OPENAI_API
        OnlineAiProvider.CLAUDE -> KEY_CLAUDE_API
        OnlineAiProvider.OPENROUTER -> KEY_OPENROUTER_API
    }

    private fun modelPrefKeyFor(provider: OnlineAiProvider): String = when (provider) {
        OnlineAiProvider.GEMINI -> KEY_GEMINI_MODEL
        OnlineAiProvider.OPENAI -> KEY_OPENAI_MODEL
        OnlineAiProvider.CLAUDE -> KEY_CLAUDE_MODEL
        OnlineAiProvider.OPENROUTER -> KEY_OPENROUTER_MODEL
    }

    private fun modelTsPrefKeyFor(provider: OnlineAiProvider): String = when (provider) {
        OnlineAiProvider.GEMINI -> KEY_GEMINI_MODEL_TS
        OnlineAiProvider.OPENAI -> KEY_OPENAI_MODEL_TS
        OnlineAiProvider.CLAUDE -> KEY_CLAUDE_MODEL_TS
        OnlineAiProvider.OPENROUTER -> KEY_OPENROUTER_MODEL_TS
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

    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 15_000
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
            return formatProviderHttpError(error)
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
     * Executes a text or multimodal (Vision) prompt across the 4-slot API key rotation pool:
     * - Starts with the currently active API key slot.
     * - Marks a slot as EXHAUSTED ("লিমিট শেষ (Exhausted)") STRICTLY when the server returns HTTP 429
     *   (Quota Exceeded / Resource Exhausted) on non-diagram requests, and automatically resets any
     *   Exhausted status after 60 seconds so single-key users are never permanently locked out.
     * - NEVER marks a key as EXHAUSTED for temporary HTTP 500/503 server overload, network timeouts,
     *   or single failed diagram requests.
     */
    suspend fun generateText(
        userPrompt: String,
        roleInstruction: String = "",
        images: List<Bitmap> = emptyList(),
        jsonMode: Boolean = false,
        temperature: Double = 0.3,
        maxTokens: Int = 2048,
        rawUserQueryForPreFilter: String? = null,
        allowQuotaExhaustionMarking: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        // Lightweight local keyword pre-filter to save API tokens on obvious non-study queries
        val checkText = rawUserQueryForPreFilter?.trim().orEmpty()
        if (images.isEmpty() && checkText.isNotEmpty() && WbbseSyllabusGuard.isClearlyOutOfSyllabus(checkText)) {
            return@withContext WbbseSyllabusGuard.STUDY_ONLY_REFUSAL_BN
        }

        val candidateSlots = OnlineApiKeyStore.getRotationOrderedPopulatedSlots()
        val fullSystemInstruction = buildSystemInstruction(roleInstruction, jsonMode)

        if (candidateSlots.isEmpty()) {
            val activeProvider = OnlineApiKeyStore.getActiveProvider()
            val legacyKey = OnlineApiKeyStore.getApiKeyFor(activeProvider)
            if (legacyKey.isBlank()) {
                throw MissingOnlineApiKeyException(activeProvider)
            }
            val provider = OnlineAiProvider.detectFromApiKey(legacyKey) ?: activeProvider
            val (reply, _) = callProviderWithAutoDiscovery(
                provider = provider,
                apiKey = legacyKey,
                systemInstruction = fullSystemInstruction,
                userPrompt = userPrompt,
                images = images,
                jsonMode = jsonMode,
                temperature = temperature,
                maxTokens = maxTokens,
                forceRediscover = false,
                slotNumber = 1
            )
            return@withContext reply
        }

        var lastError: Exception? = null
        for ((attemptIdx, slotNum) in candidateSlots.withIndex()) {
            val rawApiKey = OnlineApiKeyStore.getSlotRawApiKey(slotNum)
            if (rawApiKey.isBlank()) continue
            val slotProvider = OnlineApiKeyStore.getSlotProvider(slotNum)
            val provider = OnlineAiProvider.detectFromApiKey(rawApiKey) ?: slotProvider
            try {
                val (reply, resolvedModelId) = callProviderWithAutoDiscovery(
                    provider = provider,
                    apiKey = rawApiKey,
                    systemInstruction = fullSystemInstruction,
                    userPrompt = userPrompt,
                    images = images,
                    jsonMode = jsonMode,
                    temperature = temperature,
                    maxTokens = maxTokens,
                    forceRediscover = false,
                    slotNumber = slotNum
                )
                OnlineApiKeyStore.markSlotActiveSuccess(slotNum, provider, resolvedModelId)
                return@withContext reply
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                val nextSlot = candidateSlots.getOrNull(attemptIdx + 1)
                val isStrictHttp429QuotaError = e is ProviderHttpException && e.statusCode == 429
                val reasonBn = when {
                    isStrictHttp429QuotaError -> "লিমিট শেষ (429)"
                    e is ProviderHttpException && e.statusCode == 503 -> "সার্ভার ব্যস্ত (503)"
                    e is ProviderHttpException && e.statusCode == 500 -> "সার্ভার ত্রুটি (500)"
                    e is ProviderHttpException && (e.statusCode == 401 || e.statusCode == 403) -> "Key অবৈধ (${e.statusCode})"
                    e is SocketTimeoutException -> "টাইমআউট (15s)"
                    else -> "সংযোগ ব্যর্থ"
                }
                val isNetworkDown = e is UnknownHostException || e is ConnectException || e is NoRouteToHostException
                // STRICT RULE: Only mark a key as EXHAUSTED on HTTP 429 (Quota Exceeded / Resource Exhausted),
                // and NEVER for temporary HTTP 500/503 server overload, timeouts, or single failed diagram requests.
                if (allowQuotaExhaustionMarking && isStrictHttp429QuotaError) {
                    OnlineApiKeyStore.markSlotExhaustedAndRotate(
                        failedSlotNumber = slotNum,
                        reasonBn = reasonBn,
                        nextSlotNumber = nextSlot
                    )
                }
                if (nextSlot != null && !isNetworkDown) {
                    Log.w(
                        MULTI_AI_TAG,
                        "Key $slotNum (${provider.displayName}) failed ($reasonBn); trying backup Key $nextSlot"
                    )
                    continue
                } else {
                    break
                }
            }
        }

        throw lastError ?: MissingOnlineApiKeyException(OnlineApiKeyStore.getActiveProvider())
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
        rawUserQueryForPreFilter: String? = null,
        allowQuotaExhaustionMarking: Boolean = true
    ): String {
        val raw = generateText(
            userPrompt = "$userPrompt\n\nIMPORTANT: Return ONLY a valid raw JSON object (no markdown fences, no extra text outside the JSON).",
            roleInstruction = roleInstruction,
            images = images,
            jsonMode = true,
            temperature = temperature,
            maxTokens = maxTokens,
            rawUserQueryForPreFilter = rawUserQueryForPreFilter,
            allowQuotaExhaustionMarking = allowQuotaExhaustionMarking
        )
        return extractCleanJsonObject(raw)
    }

    /**
     * Formats an HTTP error from an online AI provider with its actual HTTP status code
     * and a concise reason (e.g., "Invalid Key (400)", "Model Not Found (404)", "Quota Exceeded (429)")
     * instead of masking errors behind a generic "Server busy" message.
     */
    private fun formatProviderHttpError(error: ProviderHttpException): String {
        return formatProviderHttpError(
            provider = error.provider,
            statusCode = error.statusCode,
            serverMessage = error.serverMessage,
            attemptedModelId = error.attemptedModelId
        )
    }

    private fun formatProviderHttpError(
        provider: OnlineAiProvider,
        statusCode: Int,
        serverMessage: String,
        attemptedModelId: String
    ): String {
        val pName = provider.displayName
        val briefReason = serverMessage
            .replace(Regex("<[^>]*>"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(120)
        val reasonSuffix = if (briefReason.isNotBlank()) " — $briefReason" else ""
        val lower = briefReason.lowercase()

        return when {
            statusCode == 400 && (
                lower.contains("api key") ||
                    lower.contains("api_key") ||
                    lower.contains("invalid key") ||
                    lower.contains("invalid argument") ||
                    lower.contains("invalid_argument")
                ) ->
                "🔑 Invalid Key (400): $pName API Key সঠিক নয়$reasonSuffix"

            statusCode == 400 ->
                "⚠️ Bad Request (400): $pName অনুরোধ ব্যর্থ$reasonSuffix"

            statusCode == 401 ->
                "🔑 Invalid Key / Unauthorized (401): $pName API Key অনুমোদিত নয়$reasonSuffix"

            statusCode == 403 ->
                "🔑 Forbidden / Access Denied (403): $pName API Key-এর অনুমতি নেই$reasonSuffix"

            statusCode == 404 ->
                "📡 Model Not Found (404): $pName মডেল '$attemptedModelId' পাওয়া যায়নি$reasonSuffix"

            statusCode == 429 ->
                "⏳ Quota Exceeded (429): $pName API-এর দৈনিক কোটা বা রেট লিমিট শেষ$reasonSuffix"

            statusCode == 503 ->
                "🌐 High Demand / Service Unavailable (503): $pName সার্ভার সাময়িকভাবে ব্যস্ত$reasonSuffix"

            statusCode == 500 ->
                "🌐 Internal Server Error (500): $pName সার্ভারে সাময়িক সমস্যা$reasonSuffix"

            statusCode in 500..599 ->
                "🌐 Server Error ($statusCode): $pName সার্ভারে সাময়িক সমস্যা$reasonSuffix"

            else ->
                "⚠️ HTTP Error ($statusCode): $pName সংযোগ ব্যর্থ$reasonSuffix"
        }
    }

    /**
     * Live-refreshes the available models list from the provider's `/models` endpoint
     * for the given slot and saves it for the Smart Settings model selector dropdown.
     */
    suspend fun refreshLiveModelsForSlot(slotNumber: Int): Result<List<String>> = withContext(Dispatchers.IO) {
        val rawKey = OnlineApiKeyStore.getSlotRawApiKey(slotNumber)
        if (rawKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException("এই স্লটে কোনো API Key সেভ করা নেই।"))
        }
        val provider = OnlineApiKeyStore.getSlotProvider(slotNumber)
        val discovery = DynamicModelDiscovery.discoverActiveModelsDetailed(provider, rawKey)
        val modelsToStore = if (discovery.liveDiscoveredModels.isNotEmpty()) {
            discovery.liveDiscoveredModels
        } else {
            discovery.rankedCandidates
        }
        OnlineApiKeyStore.saveDiscoveredModelsForSlot(slotNumber, modelsToStore)
        Result.success(modelsToStore)
    }

    /**
     * Verifies a user-provided API key live using Zero-Hardcoded Dynamic Model Discovery:
     * 1. Queries the provider's live `/models` endpoint (`generativelanguage.googleapis.com/v1beta/models`
     *    via `x-goog-api-key`, `api.openai.com/v1/models`, `api.anthropic.com/v1/models`, or
     *    `openrouter.ai/api/v1/models`) and persists all live discovered models for the Smart Settings dropdown.
     * 2. Tests the top-ranked live model with a lightweight request; if it returns 404 or 429,
     *    automatically falls through to the next available model from the live list.
     * 3. Caches the verified working model locally for 24 hours.
     * 4. On failure, surfaces the exact HTTP error code and brief reason.
     */
    suspend fun verifyApiKey(
        provider: OnlineAiProvider,
        rawApiKey: String,
        slotNumber: Int? = null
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
            val (reply, activeModelId) = verifyKeyWithDynamicDiscovery(
                provider = effectiveProvider,
                apiKey = cleanKey,
                slotNumber = slotNumber
            )
            if (reply.isNotBlank()) {
                if (slotNumber != null) {
                    OnlineApiKeyStore.markSlotActiveSuccess(slotNumber, effectiveProvider, activeModelId)
                }
                val prefix = if (wasAutoDetected) "✅ অটো-ডিটেক্ট: " else "✅ "
                val slotTag = slotNumber?.let { "Key $it • " }.orEmpty()
                Result.success("$prefix$slotTag${effectiveProvider.chipLabel} ($activeModelId) সফলভাবে যাচাই ও সেভ হয়েছে!")
            } else {
                Result.failure(IllegalStateException("সার্ভার থেকে খালি উত্তর এসেছে। আবার চেষ্টা করো।"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(MULTI_AI_TAG, "API Key verification failed for ${effectiveProvider.id}", e)
            Result.failure(e)
        }
    }

    private fun verifyKeyWithDynamicDiscovery(
        provider: OnlineAiProvider,
        apiKey: String,
        slotNumber: Int?
    ): Pair<String, String> {
        val discovery = DynamicModelDiscovery.discoverActiveModelsDetailed(provider, apiKey)
        if (slotNumber != null && discovery.rankedCandidates.isNotEmpty()) {
            val toPersist = if (discovery.liveDiscoveredModels.isNotEmpty()) {
                discovery.liveDiscoveredModels
            } else {
                discovery.rankedCandidates
            }
            OnlineApiKeyStore.saveDiscoveredModelsForSlot(slotNumber, toPersist)
        }

        val candidates = discovery.rankedCandidates.take(6)
        var lastError: Exception? = null
        for (modelId in candidates) {
            try {
                val reply = if (provider == OnlineAiProvider.GEMINI) {
                    callGeminiRest(
                        modelId = modelId,
                        apiKey = apiKey,
                        systemInstruction = "",
                        userPrompt = "Reply with OK",
                        images = emptyList(),
                        jsonMode = false,
                        temperature = 0.0,
                        maxTokens = 256,
                        isLightweightPing = true
                    )
                } else {
                    callProviderApiForModel(
                        provider = provider,
                        modelId = modelId,
                        apiKey = apiKey,
                        systemInstruction = "Reply briefly with OK.",
                        userPrompt = "Connection test. Reply with OK.",
                        images = emptyList(),
                        jsonMode = false,
                        temperature = 0.0,
                        maxTokens = 64
                    )
                }
                if (slotNumber != null) {
                    OnlineApiKeyStore.saveCachedModelIdForSlot(slotNumber, provider, modelId)
                } else {
                    OnlineApiKeyStore.saveCachedModelId(provider, modelId)
                }
                return reply to modelId
            } catch (e: ProviderHttpException) {
                lastError = e
                if (e.isRecoverableByModelFallback() && modelId != candidates.last()) {
                    Log.w(MULTI_AI_TAG, "Verification model '$modelId' failed (HTTP ${e.statusCode}); trying next live model...")
                    continue
                }
                throw e
            } catch (e: SocketTimeoutException) {
                lastError = e
                if (modelId != candidates.last()) {
                    Log.w(MULTI_AI_TAG, "Verification model '$modelId' timed out after 15s; trying next live model...")
                    continue
                }
                throw e
            }
        }
        throw lastError ?: IllegalStateException("${provider.displayName} API যাচাই ব্যর্থ হয়েছে।")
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
            rawUserQueryForPreFilter = conceptQuery,
            allowQuotaExhaustionMarking = false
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
     * Self-Healing Future-Proof Dynamic Model Execution Pipeline:
     * 1. Instantaneous fast path: uses manual user selection OR the locally cached working model (valid for 24h).
     * 2. Self-Healing Runtime Fallback: if the cached/primary model returns HTTP 404 (Model Deprecated/Not Found),
     *    HTTP 429 (Quota Exceeded), HTTP 503 (High Demand), HTTP 500 (Server Error), or exceeds the 15s per-attempt
     *    timeout, automatically invalidates the cache, re-fetches the live `/models` list from the provider,
     *    picks the next available working model, caches it for 24h, and retries seamlessly in the background.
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
        forceRediscover: Boolean,
        slotNumber: Int? = null
    ): Pair<String, String> {
        val failedModels = mutableSetOf<String>()
        val manualOverride = if (!forceRediscover && slotNumber != null) {
            OnlineApiKeyStore.getManualModelOverrideForSlot(slotNumber)
        } else {
            null
        }
        val cachedModel = if (forceRediscover) {
            null
        } else if (slotNumber != null) {
            OnlineApiKeyStore.getCachedModelIdForSlot(slotNumber, provider)
        } else {
            OnlineApiKeyStore.getCachedModelId(provider)
        }
        val initialModel = manualOverride ?: cachedModel

        // 1. Instantaneous fast path using manually selected or 24h-cached working model
        if (!initialModel.isNullOrBlank()) {
            try {
                val reply = callProviderApiForModel(
                    provider = provider,
                    modelId = initialModel,
                    apiKey = apiKey,
                    systemInstruction = systemInstruction,
                    userPrompt = userPrompt,
                    images = images,
                    jsonMode = jsonMode,
                    temperature = temperature,
                    maxTokens = maxTokens
                )
                return reply to initialModel
            } catch (e: ProviderHttpException) {
                if (e.isRecoverableByModelFallback()) {
                    Log.w(
                        MULTI_AI_TAG,
                        "Self-healing: ${provider.id} model '$initialModel' returned HTTP ${e.statusCode}; invalidating cache & re-fetching live /models"
                    )
                    if (slotNumber != null) {
                        OnlineApiKeyStore.clearCachedModelIdForSlot(slotNumber, provider)
                    } else {
                        OnlineApiKeyStore.clearCachedModelId(provider)
                    }
                    failedModels.add(initialModel.lowercase())
                } else {
                    throw e
                }
            } catch (e: SocketTimeoutException) {
                Log.w(
                    MULTI_AI_TAG,
                    "Self-healing: ${provider.id} model '$initialModel' timed out after 15s; invalidating cache & switching to next live model"
                )
                if (slotNumber != null) {
                    OnlineApiKeyStore.clearCachedModelIdForSlot(slotNumber, provider)
                } else {
                    OnlineApiKeyStore.clearCachedModelId(provider)
                }
                failedModels.add(initialModel.lowercase())
            }
        }

        // 2. Live `/models` discovery + seamless multi-candidate self-healing retry
        val discovery = DynamicModelDiscovery.discoverActiveModelsDetailed(provider, apiKey)
        if (slotNumber != null && discovery.rankedCandidates.isNotEmpty()) {
            val toPersist = if (discovery.liveDiscoveredModels.isNotEmpty()) {
                discovery.liveDiscoveredModels
            } else {
                discovery.rankedCandidates
            }
            OnlineApiKeyStore.saveDiscoveredModelsForSlot(slotNumber, toPersist)
        }

        val discoveredCandidates = discovery.rankedCandidates
            .filterNot { it.lowercase() in failedModels }
            .take(6)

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
                if (slotNumber != null) {
                    OnlineApiKeyStore.saveCachedModelIdForSlot(slotNumber, provider, candidateModelId)
                } else {
                    OnlineApiKeyStore.saveCachedModelId(provider, candidateModelId)
                }
                return reply to candidateModelId
            } catch (e: ProviderHttpException) {
                lastError = e
                if (e.isRecoverableByModelFallback()) {
                    Log.w(
                        MULTI_AI_TAG,
                        "Self-healing: candidate ${provider.id} model '$candidateModelId' failed (HTTP ${e.statusCode}); switching to next live model..."
                    )
                    continue
                } else {
                    throw e
                }
            } catch (e: SocketTimeoutException) {
                lastError = e
                Log.w(
                    MULTI_AI_TAG,
                    "Self-healing: candidate ${provider.id} model '$candidateModelId' timed out after 15s; switching to next live model..."
                )
                continue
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

            OnlineAiProvider.OPENAI -> callOpenAiCompatibleRest(
                endpoint = "https://api.openai.com/v1/chat/completions",
                provider = OnlineAiProvider.OPENAI,
                modelId = modelId,
                apiKey = apiKey,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                images = images,
                jsonMode = jsonMode,
                temperature = temperature,
                maxTokens = maxTokens
            )

            OnlineAiProvider.OPENROUTER -> callOpenAiCompatibleRest(
                endpoint = "https://openrouter.ai/api/v1/chat/completions",
                provider = OnlineAiProvider.OPENROUTER,
                modelId = modelId,
                apiKey = apiKey,
                systemInstruction = systemInstruction,
                userPrompt = userPrompt,
                images = images,
                jsonMode = jsonMode,
                temperature = temperature,
                maxTokens = maxTokens,
                extraHeaders = mapOf(
                    "HTTP-Referer" to "https://eduai-wbbse.app",
                    "X-Title" to "EduAI Class 10"
                )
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
        maxTokens: Int,
        isLightweightPing: Boolean = false
    ): String {
        val cleanModel = modelId.removePrefix("models/").trim().ifBlank { DynamicModelDiscovery.GEMINI_PRIMARY_MODEL }
        val cleanApiKey = apiKey.trim()
        // Pass API key via x-goog-api-key HTTP header so both Google AI Studio `AQ.` and `AIza` keys work reliably
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent"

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
        if (systemInstruction.isNotBlank()) {
            payload.put(
                "system_instruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemInstruction))
                )
            )
        }
        payload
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
            headers = mapOf(
                "Content-Type" to "application/json; charset=utf-8",
                "x-goog-api-key" to cleanApiKey
            ),
            body = payload.toString(),
            provider = OnlineAiProvider.GEMINI,
            modelId = cleanModel
        )

        val root = JSONObject(responseStr)
        val candidates = root.optJSONArray("candidates")
        val first = candidates?.optJSONObject(0)
        val contentParts = first?.optJSONObject("content")?.optJSONArray("parts")
        val out = StringBuilder()
        var hasThoughtPart = false
        if (contentParts != null) {
            for (i in 0 until contentParts.length()) {
                val partObj = contentParts.optJSONObject(i) ?: continue
                // Skip internal reasoning/thought blocks emitted by newer Gemini 2.5/3+ thinking models
                if (partObj.optBoolean("thought", false)) {
                    hasThoughtPart = true
                    continue
                }
                val partText = partObj.optString("text").orEmpty()
                if (partText.isNotEmpty()) out.append(partText)
            }
        }
        val visibleText = out.toString().trim()
        if (visibleText.isNotBlank()) return visibleText
        if (isLightweightPing && (first != null || hasThoughtPart)) {
            return "OK"
        }
        throw IllegalStateException("Gemini থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করো।")
    }

    // ==================== 2. OpenAI & OpenRouter Compatible REST (Dynamic Model-Agnostic) ====================

    private fun callOpenAiCompatibleRest(
        endpoint: String,
        provider: OnlineAiProvider,
        modelId: String,
        apiKey: String,
        systemInstruction: String,
        userPrompt: String,
        images: List<Bitmap>,
        jsonMode: Boolean,
        temperature: Double,
        maxTokens: Int,
        extraHeaders: Map<String, String> = emptyMap()
    ): String {
        val messages = JSONArray()
        if (systemInstruction.isNotBlank()) {
            messages.put(
                JSONObject()
                    .put("role", "system")
                    .put("content", systemInstruction)
            )
        }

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
        val usesCompletionTokensParam = provider == OnlineAiProvider.OPENAI && (
            lowerModel.startsWith("gpt-5") ||
                lowerModel.startsWith("o1") ||
                lowerModel.startsWith("o3") ||
                lowerModel.startsWith("o4") ||
                lowerModel.startsWith("o5")
            )

        fun buildPayload(useMaxCompletionTokens: Boolean, includeTemperature: Boolean): String {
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

        val headers = buildMap {
            put("Content-Type", "application/json; charset=utf-8")
            put("Authorization", "Bearer ${apiKey.trim()}")
            putAll(extraHeaders)
        }

        val responseStr = try {
            executeHttpsPost(
                urlStr = endpoint,
                headers = headers,
                body = buildPayload(
                    useMaxCompletionTokens = usesCompletionTokensParam,
                    includeTemperature = !usesCompletionTokensParam
                ),
                provider = provider,
                modelId = modelId
            )
        } catch (e: ProviderHttpException) {
            val msgLower = e.serverMessage.lowercase()
            if (
                e.statusCode == 400 &&
                !e.isAuthOrQuotaError() &&
                (msgLower.contains("max_completion_tokens") || msgLower.contains("max_tokens") || msgLower.contains("temperature"))
            ) {
                executeHttpsPost(
                    urlStr = endpoint,
                    headers = headers,
                    body = buildPayload(
                        useMaxCompletionTokens = true,
                        includeTemperature = false
                    ),
                    provider = provider,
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
            throw IllegalStateException("${provider.chipLabel} থেকে কোনো উত্তর পাওয়া যায়নি। আবার চেষ্টা করো।")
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
                val friendlyBn = formatProviderHttpError(
                    provider = provider,
                    statusCode = code,
                    serverMessage = serverMsg,
                    attemptedModelId = modelId
                )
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
        } catch (e: SocketTimeoutException) {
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
        val trimmed = rawError.trim()
        if (trimmed.isBlank()) return ""
        return runCatching {
            val obj = if (trimmed.startsWith("[")) {
                JSONArray(trimmed).optJSONObject(0)
            } else {
                JSONObject(trimmed)
            }
            val errObj = obj?.optJSONObject("error")
            val message = errObj?.optString("message")?.takeIf { it.isNotBlank() }
                ?: obj?.optString("message")?.takeIf { it.isNotBlank() }
            val status = errObj?.optString("status")?.takeIf { it.isNotBlank() }
            when {
                !message.isNullOrBlank() -> message
                !status.isNullOrBlank() -> status
                else -> trimmed.take(160)
            }
        }.getOrElse { trimmed.take(160) }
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
