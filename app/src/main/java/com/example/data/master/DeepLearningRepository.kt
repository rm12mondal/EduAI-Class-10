package com.example.data.master

import android.content.Context
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineApiKeyStore
import com.example.data.local.MasterDataEntity
import com.example.model.DeepBoardAnswer
import com.example.model.DeepChapterContent
import com.example.model.DeepChatQuickAction
import com.example.model.DeepDiagramKind
import com.example.model.DeepDiagramNode
import com.example.model.DeepDiagramSpec
import com.example.model.DeepExplanationPage
import com.example.model.DeepLearningChapterItem
import com.example.model.DeepRuleOrFormula
import com.example.model.WbbseMarkDistribution
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Offline-cached "Saved Study Vault" & AI Textbook Engine for "📚 ডিপ লার্নিং".
 * Uses the active Universal All-Rounder API -> MultiProviderOnlineAiClient -> Offline WBBSE Synthesizer,
 * and caches every generated chapter as JSON inside `filesDir/saved_study_vault` for instant offline study.
 */
object DeepLearningRepository {

    private const val VAULT_DIR_NAME = "saved_study_vault"

    fun listCachedChapterIds(context: Context): Set<String> {
        val dir = File(context.filesDir, VAULT_DIR_NAME)
        if (!dir.exists() || !dir.isDirectory) return emptySet()
        return dir.listFiles()
            ?.filter { it.isFile && it.name.startsWith("deep_") && it.name.endsWith(".json") }
            ?.map { it.name.removePrefix("deep_").removeSuffix(".json") }
            ?.toSet()
            ?: emptySet()
    }

    fun getCachedChapterCount(context: Context): Int = listCachedChapterIds(context).size

    suspend fun loadOrGenerateChapter(
        context: Context,
        chapter: DeepLearningChapterItem,
        masterNotes: List<MasterDataEntity>,
        universalApiEnabled: Boolean,
        universalApiKey: String,
        universalApiBaseUrl: String,
        universalApiModelName: String,
        forceRegenerateOnline: Boolean = false
    ): DeepChapterContent = withContext(Dispatchers.IO) {
        if (!forceRegenerateOnline) {
            readFromStudyVault(context, chapter.id)?.let { cached ->
                return@withContext cached.copy(isFromVaultCache = true)
            }
        }

        val onlineGenerated = tryGenerateChapterOnline(
            chapter = chapter,
            universalApiEnabled = universalApiEnabled,
            universalApiKey = universalApiKey,
            universalApiBaseUrl = universalApiBaseUrl,
            universalApiModelName = universalApiModelName
        )

        val finalContent = onlineGenerated ?: DeepLearningOfflineSynthesizer.synthesizeChapter(chapter, masterNotes)
        saveToStudyVault(context, finalContent)
        finalContent
    }

    suspend fun askChapterTutor(
        chapter: DeepLearningChapterItem,
        chapterContent: DeepChapterContent?,
        quickAction: DeepChatQuickAction?,
        userMessage: String,
        universalApiEnabled: Boolean,
        universalApiKey: String,
        universalApiBaseUrl: String,
        universalApiModelName: String
    ): Triple<String, String, DeepDiagramSpec?> = withContext(Dispatchers.IO) {
        val focusSummary = chapterContent?.overviewSummaryBn?.take(380).orEmpty()
        val effectiveQuestion = when (quickAction) {
            DeepChatQuickAction.SIMPLIFY_WRITING ->
                "এই অধ্যায়টি (${chapter.titleBn}) একেবারে সহজ ভাষায় বাস্তব জীবনের উদাহরণ দিয়ে ধাপে ধাপে লিখে বোঝাও।"
            DeepChatQuickAction.AUDIO_EXPLAIN ->
                "এই অধ্যায়টির (${chapter.titleBn}) মূল কথাগুলো এমনভাবে ছোট ছোট স্পষ্ট বাক্যে বুঝিয়ে দাও যাতে শুনেই মুখস্থ হয়ে যায়।"
            DeepChatQuickAction.DIAGRAM_VISUAL ->
                if (userMessage.isBlank()) {
                    "${chapter.titleBn}-এর মূল ধারণা ও ধাপগুলো পরিষ্কার ডায়াগ্রাম/ফ্লোচার্ট আকারে বুঝিয়ে দাও।"
                } else {
                    userMessage
                }
            null -> userMessage.trim()
        }

        if (quickAction == DeepChatQuickAction.DIAGRAM_VISUAL) {
            val onlineDiagram = tryGenerateDiagramOnline(
                chapter = chapter,
                topicPrompt = effectiveQuestion,
                universalApiEnabled = universalApiEnabled,
                universalApiKey = universalApiKey,
                universalApiBaseUrl = universalApiBaseUrl,
                universalApiModelName = universalApiModelName
            )
            val diagram = onlineDiagram?.first
                ?: DeepLearningOfflineSynthesizer.buildDiagramForTopic(chapter, effectiveQuestion)
            val replyText = onlineDiagram?.second
                ?: "🖼️ ‘${chapter.titleBn}’ অধ্যায়ের উপর নিচের লেবেলযুক্ত ভিজ্যুয়াল ডায়াগ্রামটি দেখো:\n• ${diagram.nodes.joinToString("\n• ") { "${it.label}: ${it.detail}" }}"
            val badge = if (onlineDiagram != null) "🌐 AI ডায়াগ্রাম জেনারেটর" else "📊 অফলাইন লেবেলযুক্ত ডায়াগ্রাম"
            return@withContext Triple(MathUnicodeFormatter.format(replyText), badge, diagram)
        }

        val systemPrompt = """
            You are "Raj Deep AI Tutor", an expert WBBSE Class 10 Madhyamik textbook teacher.
            Subject: ${chapter.subject.bengaliName} (${chapter.subject.englishName})
            Sub-Section: ${chapter.sectionLabelBn}
            Active Chapter: ${chapter.titleBn}
            Authentic Board Weight: ${chapter.authenticMarksHintBn}
            Context Summary: $focusSummary
            Reply in clear, student-friendly Bengali (or English for English subject with Bengali hints where helpful).
            Include real-life examples, highlight key board-exam terms, and avoid unnecessary filler.
        """.trimIndent()

        // 1. Universal All-Rounder API
        if (universalApiEnabled && universalApiKey.isNotBlank()) {
            val universalReply = runCatching {
                withTimeout(35_000L) {
                    callUniversalChatText(
                        baseUrl = universalApiBaseUrl,
                        apiKey = universalApiKey,
                        modelName = universalApiModelName,
                        systemPrompt = systemPrompt,
                        userPrompt = effectiveQuestion
                    )
                }
            }.getOrNull()
            if (!universalReply.isNullOrBlank()) {
                return@withContext Triple(
                    MathUnicodeFormatter.format(universalReply),
                    "🌐 Universal All-Rounder AI",
                    null
                )
            }
        }

        // 2. MultiProviderOnlineAiClient
        if (OnlineApiKeyStore.hasActiveApiKey()) {
            val multiReply = runCatching {
                withTimeout(40_000L) {
                    MultiProviderOnlineAiClient.generateText(
                        userPrompt = "Chapter: ${chapter.titleBn}\nStudent Request: $effectiveQuestion",
                        roleInstruction = systemPrompt,
                        temperature = 0.35,
                        maxTokens = 1600,
                        rawUserQueryForPreFilter = effectiveQuestion
                    )
                }
            }.getOrNull()
            if (!multiReply.isNullOrBlank()) {
                return@withContext Triple(
                    MathUnicodeFormatter.format(multiReply),
                    "🌐 ${MultiProviderOnlineAiClient.activeProviderLabel()}",
                    null
                )
            }
        }

        // 3. Context-aware offline explanation
        val pages = chapterContent?.explanationPages.orEmpty()
        val rules = chapterContent?.keyRulesAndFormulas.orEmpty()
        val offlineText = buildString {
            when (quickAction) {
                DeepChatQuickAction.SIMPLIFY_WRITING -> {
                    appendLine("✍️ সহজ বাংলায় ‘${chapter.chapterMatchKey}’:")
                    val p1 = pages.firstOrNull()
                    if (p1 != null) {
                        appendLine(p1.realLifeExampleBn)
                        appendLine()
                        p1.bodyParagraphs.take(2).forEach { appendLine("• $it") }
                    }
                    rules.take(2).forEach { r ->
                        appendLine("🔑 ${r.titleBn}: ${r.formulaOrRuleText}")
                    }
                }
                DeepChatQuickAction.AUDIO_EXPLAIN -> {
                    appendLine("🔊 শোনার জন্য সংক্ষিপ্ত ব্যাখ্যা (${chapter.titleBn}):")
                    pages.take(2).forEach { p ->
                        appendLine(p.headingBn)
                        p.bodyParagraphs.firstOrNull()?.let { appendLine(it) }
                    }
                }
                else -> {
                    val tokens = effectiveQuestion.lowercase().split(Regex("""[\s,?।!]+""")).filter { it.length >= 2 }
                    val bestPage = pages.maxByOrNull { page ->
                        val hay = "${page.headingBn} ${page.bodyParagraphs.joinToString(" ")}".lowercase()
                        tokens.count { hay.contains(it) }
                    } ?: pages.firstOrNull()
                    appendLine("📘 ‘${chapter.titleBn}’ থেকে উত্তর:")
                    bestPage?.bodyParagraphs?.take(2)?.forEach { appendLine(it) }
                    rules.firstOrNull()?.let {
                        appendLine()
                        appendLine("📌 মূল নিয়ম/তথ্য: ${it.formulaOrRuleText}")
                    }
                    chapterContent?.boardModelAnswers?.firstOrNull()?.let {
                        appendLine()
                        append("📝 বোর্ড প্রশ্ন টিপস (${it.marksLabelBn}): ${it.boardScoringTipBn}")
                    }
                }
            }
        }.trim()

        Triple(
            MathUnicodeFormatter.format(offlineText.ifBlank { "‘${chapter.titleBn}’ অধ্যায়টি উপরের ৩টি ট্যাবে বিস্তারিত দেওয়া আছে।" }),
            "⚡ অফলাইন WBBSE শিক্ষক",
            null
        )
    }

    private suspend fun tryGenerateChapterOnline(
        chapter: DeepLearningChapterItem,
        universalApiEnabled: Boolean,
        universalApiKey: String,
        universalApiBaseUrl: String,
        universalApiModelName: String
    ): DeepChapterContent? {
        val markRule = WbbseMarkDistribution.buildSubjectDistributionRule(chapter.subject)
        val prompt = """
            Generate a deep, multi-page WBBSE Class 10 Madhyamik textbook study guide in JSON for:
            Subject: ${chapter.subject.bengaliName} (${chapter.subject.englishName})
            Sub-Section: ${chapter.sectionLabelBn}
            Chapter/Topic: ${chapter.titleBn}
            Authentic Marks Rule: $markRule
            
            Return ONLY valid JSON matching this schema:
            {
              "overviewSummaryBn": "2-3 sentence overview in Bengali",
              "explanationPages": [
                {
                  "pageNumber": 1,
                  "headingBn": "পৃষ্ঠা ১ • ...",
                  "bodyParagraphs": ["Detailed paragraph 1", "Detailed paragraph 2"],
                  "realLifeExampleBn": "Simple everyday example",
                  "underlineKeywordsBn": ["keyword1", "keyword2", "keyword3"]
                }
              ],
              "keyRulesAndFormulas": [
                {
                  "badgeBn": "⭐ সূত্র / নিয়ম / সাল",
                  "titleBn": "Title",
                  "formulaOrRuleText": "Exact formula, date, or grammar rule",
                  "exampleOrUseBn": "Example usage"
                }
              ],
              "boardModelAnswers": [
                {
                  "marks": 3,
                  "questionBn": "Authentic WBBSE board question",
                  "modelAnswerBn": "Full-marks model answer in structured points",
                  "boardScoringTipBn": "Examiner tip"
                }
              ],
              "defaultDiagram": {
                "kind": "FLOWCHART",
                "titleBn": "Diagram title",
                "centerLabelBn": "Central concept",
                "nodes": [
                  {"label": "Node 1", "detail": "Short detail"},
                  {"label": "Node 2", "detail": "Short detail"},
                  {"label": "Node 3", "detail": "Short detail"},
                  {"label": "Node 4", "detail": "Short detail"}
                ],
                "captionBn": "Caption"
              }
            }
            Provide 4 rich explanationPages (multi-paragraph, textbook depth — NOT a tiny summary), 5 keyRulesAndFormulas, and 3 boardModelAnswers strictly obeying $markRule.
        """.trimIndent()

        var rawJsonText: String? = null
        var badge = ""

        if (universalApiEnabled && universalApiKey.isNotBlank()) {
            rawJsonText = runCatching {
                withTimeout(45_000L) {
                    callUniversalChatText(
                        baseUrl = universalApiBaseUrl,
                        apiKey = universalApiKey,
                        modelName = universalApiModelName,
                        systemPrompt = "You are a WBBSE Class 10 textbook author. Output strictly valid JSON without markdown fences.",
                        userPrompt = prompt
                    )
                }
            }.getOrNull()
            if (!rawJsonText.isNullOrBlank()) {
                badge = "🌐 Universal All-Rounder AI (Saved Vault)"
            }
        }

        if (rawJsonText.isNullOrBlank() && OnlineApiKeyStore.hasActiveApiKey()) {
            rawJsonText = runCatching {
                withTimeout(45_000L) {
                    MultiProviderOnlineAiClient.generateJsonObject(
                        userPrompt = prompt,
                        roleInstruction = "You are a WBBSE Class 10 textbook author. Output strictly valid JSON.",
                        temperature = 0.25,
                        maxTokens = 3072
                    )
                }
            }.getOrNull()
            if (!rawJsonText.isNullOrBlank()) {
                badge = "🌐 ${MultiProviderOnlineAiClient.activeProviderLabel()} (Saved Vault)"
            }
        }

        if (rawJsonText.isNullOrBlank()) return null
        return parseChapterJson(rawJsonText, chapter, badge)
    }

    private suspend fun tryGenerateDiagramOnline(
        chapter: DeepLearningChapterItem,
        topicPrompt: String,
        universalApiEnabled: Boolean,
        universalApiKey: String,
        universalApiBaseUrl: String,
        universalApiModelName: String
    ): Pair<DeepDiagramSpec, String>? {
        val prompt = """
            Create an educational diagram JSON + brief Bengali explanation for WBBSE Class 10:
            Subject: ${chapter.subject.bengaliName}, Chapter: ${chapter.titleBn}
            Topic: $topicPrompt
            Return ONLY JSON:
            {
              "explanationBn": "3-4 line clear explanation of the diagram",
              "kind": "FLOWCHART | MIND_MAP | CYCLE | TIMELINE | LABELED_SCIENCE | GEOMETRY",
              "titleBn": "Diagram title",
              "centerLabelBn": "Center concept",
              "nodes": [
                {"label": "Part/Step 1", "detail": "Short label detail"},
                {"label": "Part/Step 2", "detail": "Short label detail"},
                {"label": "Part/Step 3", "detail": "Short label detail"},
                {"label": "Part/Step 4", "detail": "Short label detail"}
              ],
              "captionBn": "Exam drawing tip"
            }
        """.trimIndent()

        val raw: String? = if (universalApiEnabled && universalApiKey.isNotBlank()) {
            runCatching {
                withTimeout(30_000L) {
                    callUniversalChatText(
                        baseUrl = universalApiBaseUrl,
                        apiKey = universalApiKey,
                        modelName = universalApiModelName,
                        systemPrompt = "Return valid JSON only.",
                        userPrompt = prompt
                    )
                }
            }.getOrNull()
        } else if (OnlineApiKeyStore.hasActiveApiKey()) {
            runCatching {
                withTimeout(30_000L) {
                    MultiProviderOnlineAiClient.generateJsonObject(
                        userPrompt = prompt,
                        roleInstruction = "Return valid JSON only.",
                        temperature = 0.25,
                        maxTokens = 1200
                    )
                }
            }.getOrNull()
        } else {
            null
        }
        val nonNullRaw: String = raw ?: return null

        return runCatching {
            val obj = extractJsonObject(nonNullRaw) ?: return null
            val kindStr = obj.optString("kind", "MIND_MAP").uppercase()
            val kind = DeepDiagramKind.entries.firstOrNull { it.name == kindStr } ?: DeepDiagramKind.MIND_MAP
            val nodesArr = obj.optJSONArray("nodes") ?: JSONArray()
            val nodes = buildList {
                for (i in 0 until nodesArr.length()) {
                    val n = nodesArr.optJSONObject(i) ?: continue
                    val label = n.optString("label").trim()
                    if (label.isNotEmpty()) {
                        add(DeepDiagramNode(label = label, detail = n.optString("detail").trim()))
                    }
                }
            }.ifEmpty { return null }

            val spec = DeepDiagramSpec(
                kind = kind,
                titleBn = obj.optString("titleBn", chapter.titleBn),
                subtitleBn = "${chapter.subject.bengaliName} • ${kind.labelBn}",
                centerLabelBn = obj.optString("centerLabelBn", chapter.chapterMatchKey),
                nodes = nodes.take(6),
                captionBn = obj.optString("captionBn", "বোর্ডের খাতায় চিত্রটি পরিষ্কারভাবে লেবেল করো।")
            )
            val exp = obj.optString("explanationBn", "🖼️ নিচের ডায়াগ্রামটি ভালোভাবে লক্ষ্য করো:")
            spec to exp
        }.getOrNull()
    }

    private fun parseChapterJson(
        rawText: String,
        chapter: DeepLearningChapterItem,
        badge: String
    ): DeepChapterContent? {
        return runCatching {
            val obj = extractJsonObject(rawText) ?: return null
            val pagesArr = obj.optJSONArray("explanationPages") ?: JSONArray()
            val pages = buildList {
                for (i in 0 until pagesArr.length()) {
                    val p = pagesArr.optJSONObject(i) ?: continue
                    val parasArr = p.optJSONArray("bodyParagraphs") ?: JSONArray()
                    val paras = buildList {
                        for (j in 0 until parasArr.length()) {
                            val t = parasArr.optString(j).trim()
                            if (t.isNotEmpty()) add(MathUnicodeFormatter.format(t))
                        }
                    }
                    val kwArr = p.optJSONArray("underlineKeywordsBn") ?: JSONArray()
                    val kws = buildList {
                        for (j in 0 until kwArr.length()) {
                            val k = kwArr.optString(j).trim()
                            if (k.isNotEmpty()) add(k)
                        }
                    }
                    if (paras.isNotEmpty()) {
                        add(
                            DeepExplanationPage(
                                pageNumber = p.optInt("pageNumber", i + 1),
                                headingBn = MathUnicodeFormatter.format(p.optString("headingBn", "পৃষ্ঠা ${i + 1}")),
                                bodyParagraphs = paras,
                                realLifeExampleBn = MathUnicodeFormatter.format(p.optString("realLifeExampleBn")),
                                underlineKeywordsBn = kws
                            )
                        )
                    }
                }
            }
            if (pages.isEmpty()) return null

            val rulesArr = obj.optJSONArray("keyRulesAndFormulas") ?: JSONArray()
            val rules = buildList {
                for (i in 0 until rulesArr.length()) {
                    val r = rulesArr.optJSONObject(i) ?: continue
                    val ruleText = r.optString("formulaOrRuleText").trim()
                    if (ruleText.isNotEmpty()) {
                        add(
                            DeepRuleOrFormula(
                                badgeBn = r.optString("badgeBn", "📌 মূল নিয়ম"),
                                titleBn = MathUnicodeFormatter.format(r.optString("titleBn", chapter.titleBn)),
                                formulaOrRuleText = MathUnicodeFormatter.format(ruleText),
                                exampleOrUseBn = MathUnicodeFormatter.format(r.optString("exampleOrUseBn"))
                            )
                        )
                    }
                }
            }

            val qaArr = obj.optJSONArray("boardModelAnswers") ?: JSONArray()
            val qaList = buildList {
                for (i in 0 until qaArr.length()) {
                    val q = qaArr.optJSONObject(i) ?: continue
                    val qText = q.optString("questionBn").trim()
                    val aText = q.optString("modelAnswerBn").trim()
                    if (qText.isNotEmpty() && aText.isNotEmpty()) {
                        val m = q.optInt("marks", 3).coerceIn(1, 10)
                        add(
                            DeepBoardAnswer(
                                marks = m,
                                marksLabelBn = "$m নম্বর",
                                questionBn = MathUnicodeFormatter.format(qText),
                                modelAnswerBn = MathUnicodeFormatter.format(aText),
                                boardScoringTipBn = MathUnicodeFormatter.format(q.optString("boardScoringTipBn"))
                            )
                        )
                    }
                }
            }

            val diagObj = obj.optJSONObject("defaultDiagram")
            val diagSpec = if (diagObj != null) {
                val kindStr = diagObj.optString("kind", "MIND_MAP").uppercase()
                val kind = DeepDiagramKind.entries.firstOrNull { it.name == kindStr } ?: DeepDiagramKind.MIND_MAP
                val dNodesArr = diagObj.optJSONArray("nodes") ?: JSONArray()
                val dNodes = buildList {
                    for (i in 0 until dNodesArr.length()) {
                        val n = dNodesArr.optJSONObject(i) ?: continue
                        val lbl = n.optString("label").trim()
                        if (lbl.isNotEmpty()) add(DeepDiagramNode(lbl, n.optString("detail").trim()))
                    }
                }
                if (dNodes.isNotEmpty()) {
                    DeepDiagramSpec(
                        kind = kind,
                        titleBn = diagObj.optString("titleBn", chapter.titleBn),
                        subtitleBn = "${chapter.subject.bengaliName} • ${kind.labelBn}",
                        centerLabelBn = diagObj.optString("centerLabelBn", chapter.chapterMatchKey),
                        nodes = dNodes.take(6),
                        captionBn = diagObj.optString("captionBn")
                    )
                } else {
                    DeepLearningOfflineSynthesizer.buildDiagramForTopic(chapter, chapter.titleBn)
                }
            } else {
                DeepLearningOfflineSynthesizer.buildDiagramForTopic(chapter, chapter.titleBn)
            }

            DeepChapterContent(
                chapterId = chapter.id,
                subjectId = chapter.subject.id,
                subjectNameBn = chapter.subject.bengaliName,
                sectionLabelBn = chapter.sectionLabelBn,
                chapterTitleBn = chapter.titleBn,
                overviewSummaryBn = MathUnicodeFormatter.format(obj.optString("overviewSummaryBn").ifBlank { pages.first().bodyParagraphs.firstOrNull().orEmpty() }),
                explanationPages = pages,
                keyRulesAndFormulas = rules,
                boardModelAnswers = qaList,
                defaultDiagram = diagSpec,
                sourceBadge = badge,
                savedAtEpochMs = System.currentTimeMillis(),
                isFromVaultCache = false
            )
        }.getOrNull()
    }

    private fun saveToStudyVault(context: Context, content: DeepChapterContent) {
        runCatching {
            val dir = File(context.filesDir, VAULT_DIR_NAME)
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "deep_${content.chapterId}.json")
            val json = JSONObject().apply {
                put("chapterId", content.chapterId)
                put("subjectId", content.subjectId)
                put("subjectNameBn", content.subjectNameBn)
                put("sectionLabelBn", content.sectionLabelBn)
                put("chapterTitleBn", content.chapterTitleBn)
                put("overviewSummaryBn", content.overviewSummaryBn)
                put("sourceBadge", content.sourceBadge)
                put("savedAtEpochMs", content.savedAtEpochMs)
                put("explanationPages", JSONArray().apply {
                    content.explanationPages.forEach { p ->
                        put(JSONObject().apply {
                            put("pageNumber", p.pageNumber)
                            put("headingBn", p.headingBn)
                            put("bodyParagraphs", JSONArray(p.bodyParagraphs))
                            put("realLifeExampleBn", p.realLifeExampleBn)
                            put("underlineKeywordsBn", JSONArray(p.underlineKeywordsBn))
                        })
                    }
                })
                put("keyRulesAndFormulas", JSONArray().apply {
                    content.keyRulesAndFormulas.forEach { r ->
                        put(JSONObject().apply {
                            put("badgeBn", r.badgeBn)
                            put("titleBn", r.titleBn)
                            put("formulaOrRuleText", r.formulaOrRuleText)
                            put("exampleOrUseBn", r.exampleOrUseBn)
                        })
                    }
                })
                put("boardModelAnswers", JSONArray().apply {
                    content.boardModelAnswers.forEach { qa ->
                        put(JSONObject().apply {
                            put("marks", qa.marks)
                            put("marksLabelBn", qa.marksLabelBn)
                            put("questionBn", qa.questionBn)
                            put("modelAnswerBn", qa.modelAnswerBn)
                            put("boardScoringTipBn", qa.boardScoringTipBn)
                        })
                    }
                })
                put("defaultDiagram", JSONObject().apply {
                    put("kind", content.defaultDiagram.kind.name)
                    put("titleBn", content.defaultDiagram.titleBn)
                    put("subtitleBn", content.defaultDiagram.subtitleBn)
                    put("centerLabelBn", content.defaultDiagram.centerLabelBn)
                    put("captionBn", content.defaultDiagram.captionBn)
                    put("nodes", JSONArray().apply {
                        content.defaultDiagram.nodes.forEach { n ->
                            put(JSONObject().apply {
                                put("label", n.label)
                                put("detail", n.detail)
                            })
                        }
                    })
                })
            }
            file.writeText(json.toString(), Charsets.UTF_8)
        }
    }

    private fun readFromStudyVault(context: Context, chapterId: String): DeepChapterContent? {
        return runCatching {
            val file = File(File(context.filesDir, VAULT_DIR_NAME), "deep_$chapterId.json")
            if (!file.exists()) return null
            val obj = JSONObject(file.readText(Charsets.UTF_8))
            val pagesArr = obj.optJSONArray("explanationPages") ?: return null
            val pages = buildList {
                for (i in 0 until pagesArr.length()) {
                    val p = pagesArr.optJSONObject(i) ?: continue
                    val parasArr = p.optJSONArray("bodyParagraphs") ?: JSONArray()
                    val paras = List(parasArr.length()) { idx -> parasArr.optString(idx) }.filter { it.isNotBlank() }
                    val kwArr = p.optJSONArray("underlineKeywordsBn") ?: JSONArray()
                    val kws = List(kwArr.length()) { idx -> kwArr.optString(idx) }.filter { it.isNotBlank() }
                    add(
                        DeepExplanationPage(
                            pageNumber = p.optInt("pageNumber", i + 1),
                            headingBn = p.optString("headingBn"),
                            bodyParagraphs = paras,
                            realLifeExampleBn = p.optString("realLifeExampleBn"),
                            underlineKeywordsBn = kws
                        )
                    )
                }
            }
            val rulesArr = obj.optJSONArray("keyRulesAndFormulas") ?: JSONArray()
            val rules = List(rulesArr.length()) { i ->
                val r = rulesArr.optJSONObject(i) ?: JSONObject()
                DeepRuleOrFormula(
                    badgeBn = r.optString("badgeBn"),
                    titleBn = r.optString("titleBn"),
                    formulaOrRuleText = r.optString("formulaOrRuleText"),
                    exampleOrUseBn = r.optString("exampleOrUseBn")
                )
            }.filter { it.formulaOrRuleText.isNotBlank() }

            val qaArr = obj.optJSONArray("boardModelAnswers") ?: JSONArray()
            val qas = List(qaArr.length()) { i ->
                val q = qaArr.optJSONObject(i) ?: JSONObject()
                DeepBoardAnswer(
                    marks = q.optInt("marks", 3),
                    marksLabelBn = q.optString("marksLabelBn", "৩ নম্বর"),
                    questionBn = q.optString("questionBn"),
                    modelAnswerBn = q.optString("modelAnswerBn"),
                    boardScoringTipBn = q.optString("boardScoringTipBn")
                )
            }.filter { it.questionBn.isNotBlank() }

            val diagObj = obj.optJSONObject("defaultDiagram") ?: JSONObject()
            val kindStr = diagObj.optString("kind", "MIND_MAP")
            val kind = DeepDiagramKind.entries.firstOrNull { it.name == kindStr } ?: DeepDiagramKind.MIND_MAP
            val nArr = diagObj.optJSONArray("nodes") ?: JSONArray()
            val nodes = List(nArr.length()) { i ->
                val n = nArr.optJSONObject(i) ?: JSONObject()
                DeepDiagramNode(n.optString("label"), n.optString("detail"))
            }.filter { it.label.isNotBlank() }

            DeepChapterContent(
                chapterId = obj.optString("chapterId", chapterId),
                subjectId = obj.optString("subjectId"),
                subjectNameBn = obj.optString("subjectNameBn"),
                sectionLabelBn = obj.optString("sectionLabelBn"),
                chapterTitleBn = obj.optString("chapterTitleBn"),
                overviewSummaryBn = obj.optString("overviewSummaryBn"),
                explanationPages = pages,
                keyRulesAndFormulas = rules,
                boardModelAnswers = qas,
                defaultDiagram = DeepDiagramSpec(
                    kind = kind,
                    titleBn = diagObj.optString("titleBn"),
                    subtitleBn = diagObj.optString("subtitleBn"),
                    centerLabelBn = diagObj.optString("centerLabelBn"),
                    nodes = nodes,
                    captionBn = diagObj.optString("captionBn")
                ),
                sourceBadge = obj.optString("sourceBadge", "💾 Saved Study Vault"),
                savedAtEpochMs = obj.optLong("savedAtEpochMs", System.currentTimeMillis()),
                isFromVaultCache = true
            )
        }.getOrNull()
    }

    private fun extractJsonObject(raw: String): JSONObject? {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        return runCatching { JSONObject(cleaned.substring(start, end + 1)) }.getOrNull()
    }

    private fun callUniversalChatText(
        baseUrl: String,
        apiKey: String,
        modelName: String,
        systemPrompt: String,
        userPrompt: String
    ): String? {
        val cleanBase = baseUrl.trim().trimEnd('/').ifBlank { "https://api.openai.com/v1" }
        val endpoint = if (cleanBase.endsWith("/chat/completions")) cleanBase else "$cleanBase/chat/completions"
        val resolvedModel = modelName.trim().ifBlank { "gpt-4o-mini" }

        val payload = JSONObject().apply {
            put("model", resolvedModel)
            put("temperature", 0.3)
            put("max_tokens", 2400)
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", userPrompt)
                })
            })
        }

        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 35_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
        }
        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
            }
            if (conn.responseCode in 200..299) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                JSONObject(body)
                    .optJSONArray("choices")
                    ?.optJSONObject(0)
                    ?.optJSONObject("message")
                    ?.optString("content")
                    ?.trim()
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }
}
