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
 * Future-proof, model-agnostic discovery & ranking engine for:
 * - Google Gemini (`/v1beta/models`)
 * - OpenAI ChatGPT (`/v1/models`)
 * - Anthropic Claude (`/v1/models` + resilient active alias chain)
 *
 * Ensures that even if any model version (e.g. Gemini 2.5, Gemini 3, GPT-4o, Claude 3.5)
 * retires or renames in the future, the app dynamically discovers and ranks currently
 * active models for the user's API key without breaking.
 */
internal object DynamicModelDiscovery {

    private val GEMINI_VERSION_REGEX = Regex("""gemini-(\d+)(?:\.(\d+))?""")
    private val OPENAI_GPT_VERSION_REGEX = Regex("""gpt-(\d+)(?:\.(\d+))?""")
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
        "nano"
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

    const val GEMINI_PRIMARY_MODEL = "gemini-2.5-flash"
    const val GEMINI_FALLBACK_MODEL = "gemini-2.5-flash-lite"

    // Resilient fallback chains: gemini-2.5-flash primary, gemini-2.5-flash-lite fallback (never deprecated 1.5 models)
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
        "gpt-4o",
        "gpt-4.1"
    )

    private val CLAUDE_FALLBACK_CANDIDATES = listOf(
        "claude-3-5-haiku-latest",
        "claude-haiku-4-5-20251001",
        "claude-sonnet-4-6",
        "claude-sonnet-4-5-20250929",
        "claude-3-7-sonnet-latest",
        "claude-3-5-sonnet-latest"
    )

    /**
     * Queries the provider's live model catalog and returns a ranked list of active model IDs
     * best suited for fast, accurate WBBSE Class 10 study text + vision tasks.
     */
    fun discoverActiveModels(
        provider: OnlineAiProvider,
        apiKey: String
    ): List<String> {
        return when (provider) {
            OnlineAiProvider.GEMINI -> discoverGeminiModels(apiKey)
            OnlineAiProvider.OPENAI -> discoverOpenAiModels(apiKey)
            OnlineAiProvider.CLAUDE -> discoverClaudeModels(apiKey)
        }
    }

    // ==================== 1. Google Gemini Dynamic Discovery ====================

    private fun discoverGeminiModels(apiKey: String): List<String> {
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
                    // Never select deprecated Gemini 1.0 / 1.5 models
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

        val ranked = discovered
            .distinctBy { it.first }
            .sortedByDescending { it.second }
            .map { it.first }

        return if (ranked.isNotEmpty()) {
            Log.i(DISCOVERY_TAG, "Gemini discovered top active models: ${ranked.take(5)}")
            (listOf(GEMINI_PRIMARY_MODEL, GEMINI_FALLBACK_MODEL) + ranked.take(6) + GEMINI_FALLBACK_CANDIDATES).distinct()
        } else {
            GEMINI_FALLBACK_CANDIDATES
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
     * Ranks active Gemini models so the newest stable Flash-Lite / Flash models
     * (e.g., gemini-4-flash, gemini-3.8-flash, gemini-3.6-flash, gemini-3.5-flash-lite, gemini-2.5-flash)
     * automatically bubble to the top, while retired/deprecated models are heavily penalized.
     */
    private fun scoreGeminiModel(lowerId: String, lowerDescription: String): Int {
        var score = 0

        // Tier 1: Flash-Lite & Flash models (fastest, highest free/paid quota, multimodal)
        val isFlashLite = lowerId.contains("flash-lite") || lowerId.contains("flash_lite")
        val isFlash = lowerId.contains("flash")
        val isPro = lowerId.contains("-pro") || lowerId.endsWith("pro")

        score += when {
            isFlashLite -> 1250
            isFlash -> 1240
            isPro -> 700
            else -> 350
        }

        // Semantic version score: gemini-4.0 (+400) > gemini-3.8 (+380) > gemini-3.6 (+360) > gemini-3.5 (+350) > gemini-2.5 (+250)
        val match = GEMINI_VERSION_REGEX.find(lowerId)
        if (match != null) {
            val major = match.groupValues[1].toIntOrNull() ?: 0
            val minor = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            score += (major * 100) + (minor * 10)
            // Penalize very old 1.0 / 1.5 generations if newer exist
            if (major < 2) score -= 500
        } else if (lowerId.contains("latest")) {
            // Rolling aliases like gemini-flash-latest stay competitive
            score += 260
        }

        // Stability preference within the same generation
        when {
            lowerId.contains("exp") || lowerId.contains("experimental") || lowerId.contains("alpha") -> score -= 45
            lowerId.contains("preview") -> score -= 12
            else -> score += 20
        }

        // Prefer rolling/clean aliases over pinned old snapshots (-001, -002, -05-20, etc.)
        if (!DATED_SUFFIX_REGEX.containsMatchIn(lowerId)) {
            score += 14
        }

        // Heavily penalize models marked deprecated / legacy / discontinued in metadata
        if (
            lowerDescription.contains("deprecated") ||
            lowerDescription.contains("discontinued") ||
            lowerDescription.contains("retired") ||
            lowerDescription.contains("legacy")
        ) {
            score -= 800
        }

        return score
    }

    // ==================== 2. OpenAI / ChatGPT Dynamic Discovery ====================

    private fun discoverOpenAiModels(apiKey: String): List<String> {
        val discovered = mutableListOf<Pair<String, Int>>()
        try {
            val raw = executeDiscoveryGet(
                urlStr = "https://api.openai.com/v1/models",
                headers = mapOf(
                    "Accept" to "application/json",
                    "Authorization" to "Bearer $apiKey"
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
                        if (!lower.startsWith("gpt-") && !lower.startsWith("chatgpt-")) continue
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

        val ranked = discovered
            .distinctBy { it.first }
            .sortedByDescending { it.second }
            .map { it.first }

        return if (ranked.isNotEmpty()) {
            Log.i(DISCOVERY_TAG, "OpenAI discovered top active models: ${ranked.take(5)}")
            (ranked.take(8) + OPENAI_FALLBACK_CANDIDATES).distinct()
        } else {
            OPENAI_FALLBACK_CANDIDATES
        }
    }

    private fun scoreOpenAiModel(lowerId: String): Int {
        var score = 0

        // Prefer fast, affordable, vision-capable mini & 4o models
        when {
            lowerId == "gpt-4o-mini" -> score += 1320
            lowerId.contains("mini") -> score += 1260
            lowerId.contains("4o") -> score += 1180
            lowerId.contains("nano") -> score += 1120
            lowerId.startsWith("gpt-") -> score += 900
            else -> score += 600
        }

        val match = OPENAI_GPT_VERSION_REGEX.find(lowerId)
        if (match != null) {
            val major = match.groupValues[1].toIntOrNull() ?: 0
            val minor = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
            score += (major * 80) + (minor * 12)
            if (major < 4) score -= 600
        }

        // Prefer clean aliases (e.g. gpt-4o-mini, gpt-4.1-mini, gpt-5-mini) over dated snapshots
        if (!DATED_SUFFIX_REGEX.containsMatchIn(lowerId)) {
            score += 25
        }
        if (lowerId.contains("preview") || lowerId.contains("beta")) {
            score -= 30
        }

        return score
    }

    // ==================== 3. Anthropic Claude Dynamic Discovery ====================

    private fun discoverClaudeModels(apiKey: String): List<String> {
        val discovered = mutableListOf<Pair<String, Int>>()
        try {
            val raw = executeDiscoveryGet(
                urlStr = "https://api.anthropic.com/v1/models?limit=50",
                headers = mapOf(
                    "Accept" to "application/json",
                    "x-api-key" to apiKey,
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

        val ranked = discovered
            .distinctBy { it.first }
            .sortedByDescending { it.second }
            .map { it.first }

        return if (ranked.isNotEmpty()) {
            Log.i(DISCOVERY_TAG, "Claude discovered top active models: ${ranked.take(5)}")
            (ranked.take(6) + CLAUDE_FALLBACK_CANDIDATES).distinct()
        } else {
            CLAUDE_FALLBACK_CANDIDATES
        }
    }

    private fun scoreClaudeModel(lowerId: String): Int {
        var score = when {
            lowerId.contains("haiku") -> 1250
            lowerId.contains("sonnet") -> 1220
            lowerId.contains("opus") -> 850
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
