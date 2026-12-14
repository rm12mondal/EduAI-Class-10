package com.example.data.master

import com.example.data.local.MasterDataEntity
import com.example.data.textbook.WbbseOfficialTextbookBank
import com.example.model.DeepBoardAnswer
import com.example.model.DeepChapterContent
import com.example.model.DeepDiagramKind
import com.example.model.DeepDiagramNode
import com.example.model.DeepDiagramSpec
import com.example.model.DeepExplanationPage
import com.example.model.DeepLearningChapterItem
import com.example.model.DeepRuleOrFormula
import com.example.model.WbbseSubject
import com.example.ui.master.HundredSetRepository

/**
 * Offline textbook-depth synthesizer for "📚 ডিপ লার্নিং".
 * Pulls authentic WBBSE textbook pages, Room MasterNotes, and 100-Set board rubrics
 * so every single chapter across all 7 subjects works cleanly even completely offline.
 */
object DeepLearningOfflineSynthesizer {

    fun synthesizeChapter(
        chapter: DeepLearningChapterItem,
        masterNotes: List<MasterDataEntity>
    ): DeepChapterContent {
        val subjNotes = masterNotes.filter { it.subjectId == chapter.subject.id }
        val key = chapter.chapterMatchKey.lowercase()
        val matchedNotes = subjNotes.filter { note ->
            val hay = "${note.chapterName} ${note.topicTitle} ${note.keywords}".lowercase()
            hay.contains(key) || key.split(" ").any { token -> token.length >= 3 && hay.contains(token) }
        }.ifEmpty { subjNotes.take(4) }

        val textbook = WbbseOfficialTextbookBank.getTextbookForSubject(chapter.subject)
        val matchedTextbookChapter = textbook.chapters.firstOrNull { ch ->
            ch.titleBn.contains(chapter.chapterMatchKey, ignoreCase = true) ||
                chapter.titleBn.contains(ch.titleBn.substringAfter(". ").trim(), ignoreCase = true) ||
                ch.chapterNumber == chapter.chapterNumber
        }

        val hundredData = HundredSetRepository.getChaptersForSubject(chapter.subject)
            .firstOrNull {
                it.chapterTitle.contains(chapter.chapterMatchKey, ignoreCase = true) ||
                    chapter.titleBn.contains(it.chapterTitle.substringAfter(". ").trim(), ignoreCase = true)
            }

        val pages = mutableListOf<DeepExplanationPage>()

        // Page 1: Core Introduction & Textbook Overview
        val textbookParas = matchedTextbookChapter?.pages?.flatMap { it.paragraphs }.orEmpty()
        val noteParas = matchedNotes.map { MathUnicodeFormatter.format("${it.topicTitle}: ${it.content}") }
        val introParagraphs = buildList {
            if (matchedTextbookChapter != null && matchedTextbookChapter.summaryBn.isNotBlank()) {
                add(MathUnicodeFormatter.format(matchedTextbookChapter.summaryBn))
            }
            addAll(textbookParas.take(2).map { MathUnicodeFormatter.format(it) })
            if (isEmpty() && noteParas.isNotEmpty()) {
                addAll(noteParas.take(2))
            }
            if (isEmpty()) {
                add("‘${chapter.titleBn}’ (${chapter.sectionLabelBn}) অধ্যায়টি পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ (WBBSE) দশম শ্রেণির বোর্ড পরীক্ষার জন্য অত্যন্ত গুরুত্বপূর্ণ। এখানে মূল ধারণা, পাঠ্যবইয়ের প্রেক্ষাপট ও পরীক্ষামুখী বিশ্লেষণ ধাপে ধাপে সাজানো হলো।")
            }
        }

        pages += DeepExplanationPage(
            pageNumber = 1,
            headingBn = "পৃষ্ঠা ১ • অধ্যায়ের মূল প্রেক্ষাপট ও প্রারম্ভিক ধারণা",
            bodyParagraphs = introParagraphs,
            realLifeExampleBn = buildRealLifeHook(chapter),
            underlineKeywordsBn = extractKeywords(matchedNotes, chapter)
        )

        // Page 2: Deep Concept Breakdown from Textbook & Room Notes
        val deepParas = buildList {
            if (textbookParas.size > 2) {
                addAll(textbookParas.drop(2).take(3).map { MathUnicodeFormatter.format(it) })
            }
            addAll(noteParas.take(3))
            if (isEmpty()) {
                add("এই অংশে ${chapter.titleBn}-এর প্রধান ঘটনাপ্রবাহ, কারণ ও ফলাফল অথবা মূল গাণিতিক/বৈজ্ঞানিক যুক্তিগুলো স্পষ্টভাবে বোঝা দরকার। মাধ্যমিক পরীক্ষায় সরাসরি লাইন তুলে প্রশ্ন বা প্রয়োগমূলক প্রশ্ন আসে।")
            }
        }.distinct()

        pages += DeepExplanationPage(
            pageNumber = 2,
            headingBn = "পৃষ্ঠা ২ • মূল বিষয়বস্তু ও লাইন-ধরে গভীর বিশ্লেষণ",
            bodyParagraphs = deepParas,
            realLifeExampleBn = "বোর্ড পরীক্ষায় উত্তর লেখার সময় মূল পয়েন্টগুলো আলাদা অনুচ্ছেদে লিখে গুরুত্বপূর্ণ শব্দ বা সাল পেনসিল/কালো কালিতে আন্ডারলাইন করবে।",
            underlineKeywordsBn = extractKeywords(matchedNotes.drop(1), chapter)
        )

        // Page 3: Special Sub-section Mechanics / Board Application
        val appParas = buildList {
            matchedTextbookChapter?.pages?.drop(1)?.take(2)?.forEach { p ->
                if (p.paragraphs.isNotEmpty()) {
                    add(MathUnicodeFormatter.format("${p.pageHeadingBn}: ${p.paragraphs.joinToString(" ")}"))
                }
            }
            hundredData?.rulesAndSuggestions?.firstOrNull()?.let { rule ->
                add(MathUnicodeFormatter.format("${rule.title}: ${rule.modelAnswer}"))
            }
            if (isEmpty()) {
                add("${chapter.subtitleBn} — মাধ্যমিক পরীক্ষায় এই অধ্যায় থেকে ${chapter.authenticMarksHintBn} প্রশ্নের পূর্ণ নম্বর পেতে প্রতিটি ধাপের যৌক্তিক ধারাবাহিকতা বজায় রাখতে হয়।")
            }
        }

        pages += DeepExplanationPage(
            pageNumber = 3,
            headingBn = "পৃষ্ঠা ৩ • পরীক্ষামুখী বিশ্লেষণ ও পূর্ণ নম্বর পাওয়ার কৌশল",
            bodyParagraphs = appParas,
            realLifeExampleBn = "সর্বোচ্চ নম্বর পেতে প্রতিটি উত্তরে শুরুতে ভূমিকা বা উৎস, মাঝে ৩–৪টি পয়েন্ট এবং শেষে ১ লাইনের সিদ্ধান্ত/তাৎপর্য যোগ করো।",
            underlineKeywordsBn = listOf(chapter.sectionLabelBn, chapter.authenticMarksHintBn, "বোর্ড রুব্রিক")
        )

        // Page 4: Common Student Mistakes & Quick Revision Checklist
        pages += DeepExplanationPage(
            pageNumber = 4,
            headingBn = "পৃষ্ঠা ৪ • সাধারণ ভুল এড়ানো ও দ্রুত রিভিশন চেকলিস্ট",
            bodyParagraphs = listOf(
                "১. প্রশ্ন ভালোভাবে পড়ে সঠিক নম্বর বিভাজন (${chapter.authenticMarksHintBn}) অনুযায়ী উত্তরের দৈর্ঘ্য ঠিক রাখো।",
                "২. ${subjectSpecificMistakeTip(chapter.subject)}",
                "৩. পড়া শেষে নিচের ‘AI শিক্ষক চ্যাট’-এ গিয়ে ‘আরও সহজ করে বোঝাও’ বা ‘অডিওতে শোনাও’ বাটনে ট্যাপ করে ঝালিয়ে নাও।"
            ),
            realLifeExampleBn = "পরীক্ষার হলে উত্তর শেষ করার পর ২ মিনিট সময় নিয়ে বানান, একক (Unit) ও মূল শব্দগুলো মিলিয়ে দেখো।",
            underlineKeywordsBn = listOf("সঠিক একক", "উৎস ও লেখক", "পয়েন্ট আন্ডারলাইন")
        )

        // Tab 2: Formulas, Definitions, Dates & Grammar Rules
        val rules = mutableListOf<DeepRuleOrFormula>()
        matchedNotes.take(4).forEachIndexed { idx, mn ->
            val formulaText = mn.keyFormulaOrFact.ifBlank { mn.content.take(140) }
            rules += DeepRuleOrFormula(
                badgeBn = if (mn.importanceLevel == "VVI") "⭐ VVI সূত্র/তথ্য" else "📌 মূল নিয়ম ${idx + 1}",
                titleBn = MathUnicodeFormatter.format(mn.topicTitle),
                formulaOrRuleText = MathUnicodeFormatter.format(formulaText),
                exampleOrUseBn = MathUnicodeFormatter.format(mn.examTip.ifBlank { "মূল সংজ্ঞা ও উদাহরণ পরীক্ষার খাতায় স্পষ্টভাবে লিখবে।" })
            )
        }
        matchedTextbookChapter?.pages?.flatMap { it.keyDefinitions + it.formulasAndFacts }?.distinct()?.take(4)?.forEachIndexed { idx, item ->
            rules += DeepRuleOrFormula(
                badgeBn = "📖 পাঠ্যবই তথ্য ${idx + 1}",
                titleBn = chapter.titleBn,
                formulaOrRuleText = MathUnicodeFormatter.format(item),
                exampleOrUseBn = "WBBSE পাঠ্যবই অনুমোদিত প্রামাণ্য তথ্য।"
            )
        }
        if (rules.isEmpty()) {
            rules += DeepRuleOrFormula(
                badgeBn = "📌 বোর্ড নিয়ম",
                titleBn = chapter.titleBn,
                formulaOrRuleText = "${chapter.subtitleBn} — মূল সংজ্ঞা, সূত্র ও ধাপসমূহ।",
                exampleOrUseBn = "বোর্ড নম্বর: ${chapter.authenticMarksHintBn}"
            )
        }

        // Tab 3: Authentic Subject-Wise Board Q&A
        val qaList = buildAuthenticBoardQa(chapter, matchedNotes, hundredData?.questionBank?.map { it.mark to (it.question to it.answer) }.orEmpty())

        val diagram = buildDiagramForTopic(chapter, "${chapter.titleBn} — ${chapter.sectionLabelBn}")

        return DeepChapterContent(
            chapterId = chapter.id,
            subjectId = chapter.subject.id,
            subjectNameBn = chapter.subject.bengaliName,
            sectionLabelBn = chapter.sectionLabelBn,
            chapterTitleBn = chapter.titleBn,
            overviewSummaryBn = pages.first().bodyParagraphs.firstOrNull().orEmpty(),
            explanationPages = pages,
            keyRulesAndFormulas = rules.distinctBy { it.formulaOrRuleText }.take(8),
            boardModelAnswers = qaList,
            defaultDiagram = diagram,
            sourceBadge = "⚡ অফলাইন WBBSE ডিপ পাঠ্যবই ইঞ্জিন (Saved Vault)",
            savedAtEpochMs = System.currentTimeMillis(),
            isFromVaultCache = false
        )
    }

    fun buildDiagramForTopic(
        chapter: DeepLearningChapterItem,
        conceptPrompt: String
    ): DeepDiagramSpec {
        val kind = when (chapter.subject) {
            WbbseSubject.HISTORY -> DeepDiagramKind.TIMELINE
            WbbseSubject.MATHEMATICS -> if (chapter.sectionLabelBn.contains("জ্যামিতি") || chapter.sectionLabelBn.contains("ত্রিকোণমিতি")) {
                DeepDiagramKind.GEOMETRY
            } else {
                DeepDiagramKind.FLOWCHART
            }
            WbbseSubject.LIFE_SCIENCE, WbbseSubject.PHYSICAL_SCIENCE -> DeepDiagramKind.LABELED_SCIENCE
            WbbseSubject.GEOGRAPHY -> DeepDiagramKind.CYCLE
            WbbseSubject.BENGALI, WbbseSubject.ENGLISH -> DeepDiagramKind.MIND_MAP
        }

        val cleanConcept = conceptPrompt.ifBlank { chapter.titleBn }.take(70)
        val nodes = when (chapter.subject) {
            WbbseSubject.BENGALI -> listOf(
                DeepDiagramNode("১. উৎস ও লেখক/কবি", "${chapter.chapterMatchKey} — পাঠ্যবই প্রেক্ষাপট"),
                DeepDiagramNode("২. প্রধান চরিত্র / ভাব", "মূল বক্তব্য ও মানবিক আবেদন"),
                DeepDiagramNode("৩. গুরুত্বপূর্ণ উদ্ধৃতি", "৩ ও ৫ নম্বরের উত্তরে অপরিহার্য"),
                DeepDiagramNode("৪. বোর্ড টিপস", "পয়েন্ট আকারে গুছিয়ে লেখা (${chapter.authenticMarksHintBn})")
            )
            WbbseSubject.ENGLISH -> listOf(
                DeepDiagramNode("1. Core Concept", "${chapter.chapterMatchKey} • Main Theme"),
                DeepDiagramNode("2. Grammar / Vocab", "Tense, Voice, Narration & Synonyms"),
                DeepDiagramNode("3. Format Check", "Heading, Salutation & Word Limit"),
                DeepDiagramNode("4. Scoring Key", "Error-free simple sentences (${chapter.authenticMarksHintBn})")
            )
            WbbseSubject.MATHEMATICS -> listOf(
                DeepDiagramNode("ধাপ ১: প্রদত্ত তথ্য", "সমস্যার চলরাশি ও একক নির্ণয়"),
                DeepDiagramNode("ধাপ ২: মূল সূত্র / উপপাদ্য", "প্রামাণ্য সূত্র ও অঙ্কন চিত্র"),
                DeepDiagramNode("ধাপ ৩: সরলীকরণ", "ধাপে ধাপে নির্ভুল গণনা"),
                DeepDiagramNode("ধাপ ৪: নির্ণেয় উত্তর", "সঠিক এককসহ চূড়ান্ত উত্তর বক্স")
            )
            WbbseSubject.PHYSICAL_SCIENCE -> listOf(
                DeepDiagramNode("১. সংজ্ঞা ও সূত্র", "গাণিতিক রূপ ও ধ্রুবক"),
                DeepDiagramNode("২. SI / CGS একক", "সমীকরণের ভারসাম্য ও শর্ত"),
                DeepDiagramNode("৩. চিহ্নিত চিত্র/রশ্মি", "রশ্মি বা বর্তনীর দিকনির্দেশ"),
                DeepDiagramNode("৪. বোর্ড ৩ নম্বর", "সংক্ষিপ্ত ও যুক্তিনিষ্ঠ ব্যাখ্যা")
            )
            WbbseSubject.LIFE_SCIENCE -> listOf(
                DeepDiagramNode("১. অঙ্গ / কোষের অংশ", "চিহ্নিত চিত্র (Pencil Label)"),
                DeepDiagramNode("২. জৈবিক প্রক্রিয়া", "উৎপত্তি, হরমোন বা বিভাজন ধাপ"),
                DeepDiagramNode("৩. শারীরবৃত্তীয় গুরুত্ব", "জীবদেহে কার্যকরী ভূমিকা"),
                DeepDiagramNode("৪. অভিযোজন/সংরক্ষণ", "৫ নম্বরের বোর্ড প্রশ্নে পয়েন্ট")
            )
            WbbseSubject.HISTORY -> listOf(
                DeepDiagramNode("পটভূমি ও সাল", "ঐতিহাসিক প্রেক্ষাপট ও সূচনা"),
                DeepDiagramNode("প্রধান নেতৃত্ব", "সংস্কারক বা বিপ্লবীর ভূমিকা"),
                DeepDiagramNode("কার্যকলাপ ও প্রসার", "মূল ঘটনা ও আন্দোলনের ধারা"),
                DeepDiagramNode("ফলাফল ও গুরুত্ব", "৪ ও ৮ নম্বরের সিদ্ধান্ত অনুচ্ছেদ")
            )
            WbbseSubject.GEOGRAPHY -> listOf(
                DeepDiagramNode("১. প্রাকৃতিক প্রক্রিয়া", "ক্ষয়, বহন ও সঞ্চয় কার্য"),
                DeepDiagramNode("২. চিহ্নিত ভূমিরূপ", "অবস্থান ও বৈশিষ্ট্য (চিত্রসহ)"),
                DeepDiagramNode("৩. উদাহরণ ও বণ্টন", "ভারতের মানচিত্র ও বাস্তব উদাহরণ"),
                DeepDiagramNode("৪. পরিবেশ প্রভাব", "৩ ও ৫ নম্বরের পূর্ণাঙ্গ কাঠামো")
            )
        }

        return DeepDiagramSpec(
            kind = kind,
            titleBn = "📊 ভিজ্যুয়াল ডায়াগ্রাম: ${chapter.chapterMatchKey}",
            subtitleBn = "${chapter.subject.bengaliName} • ${kind.labelBn}",
            centerLabelBn = cleanConcept,
            nodes = nodes,
            captionBn = "বোর্ড পরীক্ষায় খাতায় এভাবে পরিষ্কার ডায়াগ্রাম বা পয়েন্ট-বক্স আঁকলে পরীক্ষক দ্রুত পূর্ণ নম্বর দেন।"
        )
    }

    private fun buildAuthenticBoardQa(
        chapter: DeepLearningChapterItem,
        matchedNotes: List<MasterDataEntity>,
        hundredQBank: List<Pair<Int, Pair<String, String>>>
    ): List<DeepBoardAnswer> {
        val list = mutableListOf<DeepBoardAnswer>()

        // Authentic WBBSE mark tiers per subject
        val markTiers = when (chapter.subject) {
            WbbseSubject.HISTORY -> listOf(2, 4, 8)
            WbbseSubject.PHYSICAL_SCIENCE -> listOf(2, 3, 3)
            WbbseSubject.BENGALI -> when {
                chapter.sectionLabelBn.contains("নাটক") -> listOf(4, 4)
                chapter.sectionLabelBn.contains("কোনি") -> listOf(5, 5)
                chapter.sectionLabelBn.contains("ব্যাকরণ") -> listOf(1, 1, 2)
                chapter.sectionLabelBn.contains("রচনা") -> listOf(4, 5, 10)
                else -> listOf(1, 3, 5)
            }
            WbbseSubject.ENGLISH -> when {
                chapter.sectionLabelBn.contains("Grammar") || chapter.sectionLabelBn.contains("Vocabulary") -> listOf(1, 2, 2)
                chapter.sectionLabelBn.contains("Writing") -> listOf(10, 10)
                else -> listOf(1, 2, 10)
            }
            WbbseSubject.MATHEMATICS -> listOf(2, 3, 5)
            WbbseSubject.LIFE_SCIENCE -> listOf(2, 3, 5)
            WbbseSubject.GEOGRAPHY -> listOf(2, 3, 5)
        }

        markTiers.forEachIndexed { idx, mark ->
            val qFromBank = hundredQBank.getOrNull(idx)
            val note = matchedNotes.getOrNull(idx) ?: matchedNotes.firstOrNull()
            val qPrompt = qFromBank?.second?.first
                ?: when (mark) {
                    1 -> "‘${chapter.chapterMatchKey}’ থেকে একটি অতি-সংক্ষিপ্ত (১ নম্বরের) বোর্ড প্রশ্ন ও উত্তর লেখো।"
                    2 -> "‘${chapter.chapterMatchKey}’ অধ্যায়ের গুরুত্বপূর্ণ ২ নম্বরের প্রশ্ন: মূল সংজ্ঞা বা কারণ কী?"
                    3 -> "‘${chapter.chapterMatchKey}’ — ৩ নম্বরের বোর্ড মানের ব্যাখ্যামূলক প্রশ্ন বিশ্লেষণ করো।"
                    4 -> "‘${chapter.chapterMatchKey}’ — ৪ নম্বরের বিশ্লেষণধর্মী / নাটক / বঙ্গানুবাদ প্রশ্ন সমাধান করো।"
                    8 -> "‘${chapter.chapterMatchKey}’ — মাধ্যমিক ৮ নম্বরের বড় প্রশ্ন: পটভূমি, বৈশিষ্ট্য ও ঐতিহাসিক গুরুত্ব আলোচনা করো।"
                    10 -> "‘${chapter.chapterMatchKey}’ — ১০ নম্বরের পূর্ণাঙ্গ রচনা / Writing Skills আদর্শ কাঠামো লেখো।"
                    else -> "‘${chapter.chapterMatchKey}’ — ৫ নম্বরের বোর্ড মানের পূর্ণাঙ্গ প্রশ্ন ও আদর্শ উত্তর লেখো।"
                }
            val ansText = qFromBank?.second?.second
                ?: if (note != null) {
                    MathUnicodeFormatter.format(
                        "আদর্শ উত্তর (${mark} নম্বর):\n${note.content}\n\nমূল তথ্য/সূত্র: ${note.keyFormulaOrFact.ifBlank { chapter.subtitleBn }}"
                    )
                } else {
                    "আদর্শ উত্তর (${mark} নম্বর):\n১. প্রাসঙ্গিক ভূমিকা ও উৎস/সংজ্ঞা।\n২. মূল পয়েন্টগুলোর স্পষ্ট ও যুক্তিনির্ভর বিশ্লেষণ।\n৩. সিদ্ধান্ত/গুরুত্ব এবং প্রাসঙ্গিক উদাহরণ বা চিত্র।"
                }
            list += DeepBoardAnswer(
                marks = mark,
                marksLabelBn = "$mark নম্বর",
                questionBn = qPrompt,
                modelAnswerBn = ansText,
                boardScoringTipBn = note?.examTip?.ifBlank { "মূল শব্দগুলো আন্ডারলাইন করে গুছিয়ে লিখবে।" }
                    ?: "মূল শব্দগুলো আন্ডারলাইন করে গুছিয়ে লিখবে।"
            )
        }
        return list
    }

    private fun buildRealLifeHook(chapter: DeepLearningChapterItem): String = when (chapter.subject) {
        WbbseSubject.BENGALI -> "দৈনন্দিন জীবন ও মানবিক অনুভূতির সাথে লেখকের/কবির দৃষ্টিভঙ্গি মিলিয়ে পড়লে পাঠ্যবইয়ের প্রতিটি লাইন মনে থাকে।"
        WbbseSubject.ENGLISH -> "Read each sentence aloud and map unfamiliar words to everyday situations before solving Seen/Unseen questions."
        WbbseSubject.MATHEMATICS -> "ব্যাংক সুদ, ঘরের মাপ বা বাস্তব উচ্চতা-দূরত্বের উদাহরণের সাথে যুক্ত করলে সূত্র আর মুখস্থ করতে হয় না।"
        WbbseSubject.PHYSICAL_SCIENCE -> "ঘরের ফ্যান, প্রেসার কুকার, আয়না বা চশমার লেন্সের উদাহরণ দিয়ে ভৌতবিজ্ঞানের সূত্রগুলো সহজেই বোঝা যায়।"
        WbbseSubject.LIFE_SCIENCE -> "নিজের দেহের স্নায়বিক প্রতিবর্ত ক্রিয়া বা চারপাশের গাছপালা-পরিবেশ লক্ষ্য করে অধ্যায়টি পড়ো।"
        WbbseSubject.HISTORY -> "সময়রেখা (Timeline) হিসেবে ঘটনাগুলো পরপর সাজালে সাল ও কারণ কখনোই ভুলে যাবে না।"
        WbbseSubject.GEOGRAPHY -> "ভারতের মানচিত্রে নদী, পর্বত ও জলবায়ুর অবস্থান কল্পনা করে পড়লে ৩ ও ৫ নম্বরের উত্তর সহজেই লেখা যায়।"
    }

    private fun subjectSpecificMistakeTip(subject: WbbseSubject): String = when (subject) {
        WbbseSubject.BENGALI -> "গল্প/কবিতা/নাটক/কোনির লেখক বা কবির নাম ও বানান নির্ভুল রাখবে; বাংলায় ক-খ স্তম্ভ মেলাবে না।"
        WbbseSubject.ENGLISH -> "Check Tense consistency, Supporting Statement for True/False, and word limits in Writing Skills."
        WbbseSubject.MATHEMATICS -> "প্রমাণ বা সমাধানের শেষে অবশ্যই ‘প্রমাণিত’ বা সঠিক একক (যেমন বর্গসেমি, টাকা, %) লিখবে।"
        WbbseSubject.PHYSICAL_SCIENCE -> "সমীকরণে উভয় দিকের পরমাণু সংখ্যা (Balance) এবং SI/CGS একক স্পষ্টভাবে উল্লেখ করবে।"
        WbbseSubject.LIFE_SCIENCE -> "বড় প্রশ্নের সাথে পেনসিলে পরিষ্কার চিহ্নিত চিত্র (৩–৪টি সঠিক তিরচিহ্নসহ লেবেল) অবশ্যই আঁকবে।"
        WbbseSubject.HISTORY -> "৮ নম্বরের প্রশ্নে ভূমিকা + অন্তত ৬–৭টি উপ-শিরোনাম + উপসংহার দেবে; ৪ ও ৮ নম্বরের তফাত মাথায় রাখবে।"
        WbbseSubject.GEOGRAPHY -> "প্রাকৃতিক ও আঞ্চলিক প্রশ্নের উত্তরে ছোট বক্স চিত্র ও উপযুক্ত ভৌগোলিক উদাহরণ দিলে ফুল মার্কস পাওয়া যায়।"
    }

    private fun extractKeywords(
        notes: List<MasterDataEntity>,
        chapter: DeepLearningChapterItem
    ): List<String> {
        val raw = notes.flatMap { it.keywords.split(',', '•', '|') }
            .map { it.trim() }
            .filter { it.length in 2..28 }
            .distinct()
            .take(5)
        return if (raw.isNotEmpty()) raw else listOf(chapter.chapterMatchKey, chapter.sectionLabelBn, "WBBSE বোর্ড")
    }
}
