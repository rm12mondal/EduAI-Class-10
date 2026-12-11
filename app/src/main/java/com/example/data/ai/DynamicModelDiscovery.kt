package com.example.data.ai

import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val DISCOVERY_TAG = "DynamicModelDiscovery"
private const val DISCOVERY_CONNECT_TIMEOUT_MS = 12_000
private const val DISCOVERY_READ_TIMEOUT_MS = 20_000

/**
 * Future-proof, zero-hardcoded-dependency dynamic model discovery & ranking engine for:
 * - Google Gemini (`GET https://generativelanguage.googleapis.com/v1beta/models` via `x-goog-api-key`)
 * - OpenAI ChatGPT (`GET https://api.openai.com/v1/models` via `Authorization: Bearer`)
 * - Anthropic Claude (`GET https://api.anthropic.com/v1/models` via `x-api-key`)
 * - OpenRouter (`GET https://openrouter.ai/api/v1/models` via `Authorization: Bearer`)
 *
 * Dynamically ranks the highest-version active chat/multimodal models returned by each provider's
 * live API so the app automatically adopts future releases (Gemini 3/4, GPT-5/o-series, Claude 4+, etc.)
 * and never breaks when legacy models are deprecated.
 */
internal object DynamicModelDiscovery {

    private val GEMINI_VERSION_REGEX = Regex("""gemini-(\d+)(?:\.(\d+))?""")
    private val OPENAI_GPT_VERSION_REGEX = Regex("""gpt-(\d+)(?:\.(\d+))?""")
    private val OPENAI_O_SERIES_REGEX = Regex("""^o(\d+)(?:[-.](\d+))?""")
    private val CLAUDE_NEW_VERSION_REGEX = Regex("""claude-(?:haiku|sonnet|opus)-(\d+)(?:[-.](\d+))?""")
    private val CLAUDE_OLD_VERSION_REGEX = Regex("""claude-(\d+)(?:[-.](\d+))?""")
    private val DATED_SUFFIX_REGEX = Regex("""-\d{4}-\d{2}-\d{2}$|-\d{8}$|-\d{3}$""")

    private val GEMINI_EXCLUDED_TOKENS = listOf(
        "embedding",
        "aqa",
        "imagen",
        "veo",
        "tts",
        "audio",
        "live",
        "robotics",
        "computer-use",
        "deep-research",
        "flash-image",
        "image-generation",
        "vision-only",
        "learnlm",
        "gemma",
        "nano",
        "bisheng"
    )

    private val OPENAI_EXCLUDED_TOKENS = listOf(
        "realtime",
        "audio",
        "transcribe",
        "tts",
        "search",
        "instruct",
        "image",
        "codex",
        "embedding",
        "moderation",
        "whisper",
        "dall-e",
        "babbage",
        "davinci",
        "sora",
        "omni-moderation"
    )

    private val OPENROUTER_EXCLUDED_TOKENS = listOf(
        "embedding",
        "moderation",
        "whisper",
        "tts",
        "dall-e",
        "imagen",
        "flux",
        "stable-diffusion",
        "audio-only",
        "guard"
    )

    const val GEMINI_PRIMARY_MODEL = "gemini-2.5-flash"
    const val GEMINI_FALLBACK_MODEL = "gemini-2.5-flash-lite"

    // Emergency fallback chains used ONLY if a key lacks list-models permission or the catalog endpoint fails
    private val GEMINI_FALLBACK_CANDIDATES = listOf(
        GEMINI_PRIMARY_MODEL,
        GEMINI_FALLBACK_MODEL,
        "gemini-2.0-flash",
        "gemini-flash-latest"
    )

    private val OPENAI_FALLBACK_CANDIDATES = listOf(
        "gpt-4o-mini",
        "gpt-4.1-mini",
        "gpt-5-mini",
        "o4-mini",
        "gpt-4o",
        "gpt-4.1"
    )

    private val CLAUDE_FALLBACK_CANDIDATES = listOf(
        "claude-haiku-4-5-20251001",
        "claude-sonnet-4-6",
        "claude-sonnet-4-5-20250929",
        "claude-3-5-haiku-latest",
        "claude-3-7-sonnet-latest",
        "claude-3-5-sonnet-latest"
    )

    private val OPENROUTER_FALLBACK_CANDIDATES = listOf(
        "google/gemini-2.5-flash",
        "openai/gpt-4o-mini",
        "anthropic/claude-3.5-haiku",
        "meta-llama/llama-3.3-70b-instruct:free"
    )

    data class DiscoveryResult(
        val liveDiscoveredModels: List<String>,
        val rankedCandidates: List<String>
    ) {
        val usedLiveCatalog: Boolean
            get() = liveDiscoveredModels.isNotEmpty()
    }

    /**
     * Queries the provider's live `/models` endpoint and returns both:
     * - `liveDiscoveredModels`: ranked active models returned by the live API (for UI dropdown & Auto selection)
     * - `rankedCandidates`: live models followed by emergency fallbacks so runtime calls always have candidates.
     */
    fun discoverActiveModelsDetailed(
        provider: OnlineAiProvider,
        apiKey: String
    ): DiscoveryResult {
        return when (provider) {
            OnlineAiProvider.GEMINI -> discoverGeminiModels(apiKey)
            OnlineAiProvider.OPENAI -> discoverOpenAiModels(apiKey)
            OnlineAiProvider.CLAUDE -> discoverClaudeModels(apiKey)
            OnlineAiProvider.OPENROUTER -> discoverOpenRouterModels(apiKey)
        }
    }

    fun discoverActiveModels(
        provider: OnlineAiProvider,
        apiKey: String
    ): List<String> = discoverActiveModelsDetailed(provider, apiKey).rankedCandidates

    // ==================== 1. Google Gemini Dynamic Discovery ====================

    private fun discoverGeminiModels(apiKey: String): DiscoveryResult {
        val cleanKey = apiKey.trim()
        val discovered = mutableListOf<Pair<String, Int>>()
        try {
            var pageToken: String? = null
            var pagesFetched = 0

            while (pagesFetched < 2) {
                val urlStr = buildString {
                    append("https://generativelanguage.googleapis.com/v1beta/models?pageSize=100")
                    if (!pageToken.isNullOrBlank()) {
                        append("&pageToken=")
                        append(URLEncoder.encode(pageToken, "UTF-8"))
                    }
                }
                val raw = executeDiscoveryGet(
                    urlStr = urlStr,
                    headers = mapOf(
                        "Accept" to "application/json",
                        "x-goog-api-key" to cleanKey
                    )
                ) ?: break

                val root = JSONObject(raw)
                val modelsArr = root.optJSONArray("models") ?: break
                for (i in 0 until modelsArr.length()) {
                    val obj = modelsArr.optJSONObject(i) ?: continue
                    if (!supportsGenerateContent(obj)) continue

                    val rawName = obj.optString("name").trim()
                    val modelId = rawName.removePrefix("models/").trim()
                    if (modelId.isBlank()) continue

                    val lower = modelId.lowercase()
                    if (!lower.startsWith("gemini-")) continue
                    // Exclude deprecated Gemini 1.0 / 1.5 generations
                    if (lower.startsWith("gemini-1.")) continue
                    if (GEMINI_EXCLUDED_TOKENS.any { lower.contains(it) }) continue

                    val description = obj.optString("description").lowercase()
                    val score = scoreGeminiModel(lower, description)
                    if (score > 0) {
                        discovered.add(modelId to score)
                    }
                }

                val nextToken = root.optString("nextPageToken").trim()
                pagesFetched++
                if (nextToken.isBlank()) break
                pageToken = nextToken
            }
        } catch (e: Exception) {
            Log.w(DISCOVERY_TAG, "Gemini dynamic model list fetch failed; using resilient fallbacks", e)
        }

        val rankedLive = discovered
            .distinctBy { it.first }
            .sortedByDescending { it.second }
            .map { it.first }

        return if (rankedLive.isNotEmpty()) {
            Log.i(DISCOVERY_TAG, "Gemini live discovered top active models: ${rankedLive.take(6)}")
            DiscoveryResult(
                liveDiscoveredModels = rankedLive.take(20),
                rankedCandidates = (rankedLive.take(12) + GEMINI_FALLBACK_CANDIDATES).distinct()
            )
        } else {
            DiscoveryResult(
                liveDiscoveredModels = emptyList(),
                rankedCandidates = GEMINI_FALLBACK_CANDIDATES
            )
        }
    }

    private fun supportsGenerateContent(modelJson: JSONObject): Boolean {
        val methods = modelJson.optJSONArray("supportedGenerationMethods") ?: return false
        for (i in 0 until methods.length()) {
            if (methods.optString(i).equals("generateContent", ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    /**
     * Dynamically ranks active Gemini models so the newest stable Flash / Flash-Lite / Pro models
     * (e.g., gemini-4-flash, gemini-3.5-flash, gemini-2.5-flash, gemini-2.5-flash-lite, gemini-2.5-pro)
     * automatically bubble to the top without hardcoding version numbers.
     */
    private fun scoreGeminiModel(lowerId: String, lowerDescription: String): Int {
        var score = 0

        val isFlashLite = lowerId.contains("flash-lite") || lowerId.contains("flash_lite")
        val isFlash = lowerId.contains("flash")
        val isPro = lowerId.contains("-pro") || lowerId.endsWith("pro")

        // Prefer standard Flash > Flash-Lite > Pro for speed + quality balance
        score += when {
            isFlash && !isFlashLite -> 1260
            isFlashLite -> 1245
            isPro -> 980
            else -> 400
        }

        // Semantic version score: gemini-4.0 (+400) > gemini-3.5 (+350) > gemini-2.5 (+250) > gemini-2.0 (+200)
        val match = GEMINI_VERSION_REGEX.find(lowerId)
        if (match != null) {
            val major = match.groupValues[1].toIntOrNull() ?: 0
            val minor = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            score += (major * 100) + (minor * 10)
            if (major < 2) score -= 700
        } else if (lowerId.contains("latest")) {
            score += 240
        }

        // Stability preference within the same generation
        when {
            lowerId.contains("exp") || lowerId.contains("experimental") || lowerId.contains("alpha") -> score -= 65
            lowerId.contains("preview") -> score -= 28
            else -> score += 25
        }

        // Prefer clean aliases over dated/numbered snapshots (-001, -05-20, etc.)
        if (!DATED_SUFFIX_REGEX.containsMatchIn(lowerId)) {
            score += 18
        }

        // Heavily penalize models marked deprecated / legacy / discontinued in metadata
        if (
            lowerDescription.contains("deprecated") ||
            lowerDescription.contains("discontinued") ||
            lowerDescription.contains("retired") ||
            lowerDescription.contains("legacy")
        ) {
            score -= 900
        }

        return score
    }

    // ==================== 2. OpenAI / ChatGPT Dynamic Discovery ====================

    private fun discoverOpenAiModels(apiKey: String): DiscoveryResult {
        val discovered = mutableListOf<Pair<String, Int>>()
        try {
            val raw = executeDiscoveryGet(
                urlStr = "https://api.openai.com/v1/models",
                headers = mapOf(
                    "Accept" to "application/json",
                    "Authorization" to "Bearer ${apiKey.trim()}"
                )
            )
            if (!raw.isNullOrBlank()) {
                val root = JSONObject(raw)
                val dataArr = root.optJSONArray("data")
                if (dataArr != null) {
                    for (i in 0 until dataArr.length()) {
                        val id = dataArr.optJSONObject(i)?.optString("id")?.trim().orEmpty()
                        if (id.isBlank()) continue
                        val lower = id.lowercase()
                        val isChatModel = lower.startsWith("gpt-") ||
                            lower.startsWith("chatgpt-") ||
                            OPENAI_O_SERIES_REGEX.containsMatchIn(lower)
                        if (!isChatModel) continue
                        if (OPENAI_EXCLUDED_TOKENS.any { lower.contains(it) }) continue

                        val score = scoreOpenAiModel(lower)
                        if (score > 0) {
                            discovered.add(id to score)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(DISCOVERY_TAG, "OpenAI dynamic model list fetch failed; using resilient fallbacks", e)
        }

        val rankedLive = discovered
            .distinctBy { it.first }
            .sortedByDescending { it.second }
            .map { it.first }

        return if (rankedLive.isNotEmpty()) {
            Log.i(DISCOVERY_TAG, "OpenAI live discovered top active models: ${rankedLive.take(6)}")
            DiscoveryResult(
                liveDiscoveredModels = rankedLive.take(20),
                rankedCandidates = (rankedLive.take(12) + OPENAI_FALLBACK_CANDIDATES).distinct()
            )
        } else {
            DiscoveryResult(
                liveDiscoveredModels = emptyList(),
                rankedCandidates = OPENAI_FALLBACK_CANDIDATES
            )
        }
    }

    private fun scoreOpenAiModel(lowerId: String): Int {
        var score = 0

        val gptMatch = OPENAI_GPT_VERSION_REGEX.find(lowerId)
        val oSeriesMatch = OPENAI_O_SERIES_REGEX.find(lowerId)

        when {
            lowerId.contains("mini") -> score += 1260
            lowerId.contains("4o") -> score += 1200
            lowerId.contains("nano") -> score += 1160
            gptMatch != null -> score += 1120
            oSeriesMatch != null -> score += 1080
            else -> score += 700
        }

        if (gptMatch != null) {
            val major = gptMatch.groupValues[1].toIntOrNull() ?: 0
            val minor = gptMatch.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            score += (major * 90) + (minor * 14)
            if (major < 4) score -= 700
        } else if (oSeriesMatch != null) {
            val major = oSeriesMatch.groupValues[1].toIntOrNull() ?: 0
            val minor = oSeriesMatch.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            score += (major * 85) + (minor * 12)
        }

        if (!DATED_SUFFIX_REGEX.containsMatchIn(lowerId)) {
            score += 28
        }
        if (lowerId.contains("preview") || lowerId.contains("beta")) {
            score -= 35
        }
        if (lowerId.contains("-pro")) {
            score -= 40 // Pro endpoints are often higher-cost/slower than mini/standard chat models
        }

        return score
    }

    // ==================== 3. Anthropic Claude Dynamic Discovery ====================

    private fun discoverClaudeModels(apiKey: String): DiscoveryResult {
        val discovered = mutableListOf<Pair<String, Int>>()
        try {
            val raw = executeDiscoveryGet(
                urlStr = "https://api.anthropic.com/v1/models?limit=50",
                headers = mapOf(
                    "Accept" to "application/json",
                    "x-api-key" to apiKey.trim(),
                    "anthropic-version" to "2023-06-01"
                )
            )
            if (!raw.isNullOrBlank()) {
                val root = JSONObject(raw)
                val dataArr = root.optJSONArray("data")
                if (dataArr != null) {
                    for (i in 0 until dataArr.length()) {
                        val id = dataArr.optJSONObject(i)?.optString("id")?.trim().orEmpty()
                        if (id.isBlank()) continue
                        val lower = id.lowercase()
                        if (!lower.startsWith("claude-")) continue
                        val score = scoreClaudeModel(lower)
                        if (score > 0) {
                            discovered.add(id to score)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(DISCOVERY_TAG, "Claude dynamic model list fetch failed; using active alias chain", e)
        }

        val rankedLive = discovered
            .distinctBy { it.first }
            .sortedByDescending { it.second }
            .map { it.first }

        return if (rankedLive.isNotEmpty()) {
            Log.i(DISCOVERY_TAG, "Claude live discovered top active models: ${rankedLive.take(6)}")
            DiscoveryResult(
                liveDiscoveredModels = rankedLive.take(20),
                rankedCandidates = (rankedLive.take(10) + CLAUDE_FALLBACK_CANDIDATES).distinct()
            )
        } else {
            DiscoveryResult(
                liveDiscoveredModels = emptyList(),
                rankedCandidates = CLAUDE_FALLBACK_CANDIDATES
            )
        }
    }

    private fun scoreClaudeModel(lowerId: String): Int {
        var score = when {
            lowerId.contains("haiku") -> 1250
            lowerId.contains("sonnet") -> 1230
            lowerId.contains("opus") -> 950
            else -> 500
        }

        val newMatch = CLAUDE_NEW_VERSION_REGEX.find(lowerId)
        val oldMatch = if (newMatch == null) CLAUDE_OLD_VERSION_REGEX.find(lowerId) else null
        val match = newMatch ?: oldMatch
        if (match != null) {
            val major = match.groupValues[1].toIntOrNull() ?: 0
            val minor = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            score += (major * 100) + (minor * 12)
            if (major < 3) score -= 500
        }

        if (lowerId.endsWith("-latest")) {
            score += 20
        }

        return score
    }

    // ==================== 4. OpenRouter Dynamic Discovery ====================

    private fun discoverOpenRouterModels(apiKey: String): DiscoveryResult {
        val discovered = mutableListOf<Pair<String, Int>>()
        try {
            val raw = executeDiscoveryGet(
                urlStr = "https://openrouter.ai/api/v1/models",
                headers = mapOf(
                    "Accept" to "application/json",
                    "Authorization" to "Bearer ${apiKey.trim()}"
                )
            )
            if (!raw.isNullOrBlank()) {
                val root = JSONObject(raw)
                val dataArr = root.optJSONArray("data")
                if (dataArr != null) {
                    for (i in 0 until dataArr.length()) {
                        val obj = dataArr.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        if (id.isBlank() || !id.contains("/")) continue
                        val lower = id.lowercase()
                        if (OPENROUTER_EXCLUDED_TOKENS.any { lower.contains(it) }) continue

                        val score = scoreOpenRouterModel(lower)
                        if (score > 0) {
                            discovered.add(id to score)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(DISCOVERY_TAG, "OpenRouter dynamic model list fetch failed; using resilient fallbacks", e)
        }

        val rankedLive = discovered
            .distinctBy { it.first }
            .sortedByDescending { it.second }
            .map { it.first }

        return if (rankedLive.isNotEmpty()) {
            Log.i(DISCOVERY_TAG, "OpenRouter live discovered top active models: ${rankedLive.take(6)}")
            DiscoveryResult(
                liveDiscoveredModels = rankedLive.take(24),
                rankedCandidates = (rankedLive.take(12) + OPENROUTER_FALLBACK_CANDIDATES).distinct()
            )
        } else {
            DiscoveryResult(
                liveDiscoveredModels = emptyList(),
                rankedCandidates = OPENROUTER_FALLBACK_CANDIDATES
            )
        }
    }

    private fun scoreOpenRouterModel(lowerId: String): Int {
        var score = 500

        // Prefer top fast flagship families on OpenRouter (Gemini Flash, GPT-4o/5 mini, Claude Haiku/Sonnet, Llama, DeepSeek)
        score += when {
            lowerId.startsWith("google/gemini-") && lowerId.contains("flash") && !lowerId.contains("1.5") -> 900
            lowerId.startsWith("openai/gpt-") && lowerId.contains("mini") -> 860
            lowerId.startsWith("anthropic/claude-") && (lowerId.contains("haiku") || lowerId.contains("sonnet")) -> 840
            lowerId.startsWith("google/gemini-") && !lowerId.contains("1.5") -> 760
            lowerId.startsWith("openai/gpt-") || lowerId.startsWith("openai/o") -> 740
            lowerId.startsWith("deepseek/") -> 700
            lowerId.startsWith("meta-llama/") -> 680
            lowerId.startsWith("qwen/") -> 650
            else -> 120
        }

        // Boost semantic versions dynamically
        GEMINI_VERSION_REGEX.find(lowerId)?.let { m ->
            val major = m.groupValues[1].toIntOrNull() ?: 0
            val minor = m.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            score += (major * 70) + (minor * 10)
            if (major < 2) score -= 600
        }
        OPENAI_GPT_VERSION_REGEX.find(lowerId)?.let { m ->
            val major = m.groupValues[1].toIntOrNull() ?: 0
            val minor = m.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            score += (major * 65) + (minor * 10)
        }

        if (lowerId.endsWith(":free")) {
            score += 45 // Great accessibility for free-tier OpenRouter student keys
        }
        if (lowerId.contains("preview") || lowerId.contains("exp") || lowerId.contains("beta")) {
            score -= 30
        }

        return score
    }

    // ==================== Shared Discovery HTTP GET ====================

    private fun executeDiscoveryGet(
        urlStr: String,
        headers: Map<String, String>
    ): String? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlStr)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = DISCOVERY_CONNECT_TIMEOUT_MS
                readTimeout = DISCOVERY_READ_TIMEOUT_MS
                doInput = true
                useCaches = false
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            val code = conn.responseCode
            if (code in 200..299) {
                conn.inputStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            } else {
                val errBody = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                Log.w(DISCOVERY_TAG, "Model discovery HTTP $code: ${errBody.take(180)}")
                null
            }
        } catch (e: Exception) {
            Log.w(DISCOVERY_TAG, "Model discovery GET failed", e)
            null
        } finally {
            conn?.disconnect()
        }
    }
}
