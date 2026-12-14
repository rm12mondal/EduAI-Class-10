package com.example.data.master

import com.example.model.DeepLearningChapterItem
import com.example.model.WbbseSubject
import com.example.ui.master.HundredSetRepository

/**
 * Complete 7-subject WBBSE Class 10 Deep Learning syllabus catalog.
 * Ensures ALL 7 subjects and every critical Bengali & English sub-section
 * (including প্রবন্ধ, নাটক সিরাজদ্দৌলা, কোনি, বাংলা ব্যাকরণ, বঙ্গানুবাদ ও রচনা,
 * English Seen, Unseen, Grammar, Vocabulary, Writing Skills) are explicitly accessible.
 */
object DeepLearningCatalog {

    private val bengaliSubSections = listOf(
        "সব অধ্যায়",
        "গদ্য ও পদ্য",
        "প্রবন্ধ",
        "নাটক: মেবার পতন ও সিরাজ",
        "সহায়ক পাঠ: কোনি",
        "বাংলা ব্যাকরণ",
        "বঙ্গানুবাদ ও রচনা"
    )

    private val englishSubSections = listOf(
        "All Units",
        "Seen ('Bliss')",
        "Unseen Passage",
        "Grammar",
        "Vocabulary",
        "Writing Skills"
    )

    fun getSubSections(subject: WbbseSubject): List<String> = when (subject) {
        WbbseSubject.BENGALI -> bengaliSubSections
        WbbseSubject.ENGLISH -> englishSubSections
        else -> emptyList()
    }

    fun getAllChaptersForSubject(subject: WbbseSubject): List<DeepLearningChapterItem> {
        return when (subject) {
            WbbseSubject.BENGALI -> buildBengaliItems()
            WbbseSubject.ENGLISH -> buildEnglishItems()
            WbbseSubject.MATHEMATICS -> HundredSetRepository.getChapterTitlesForSubject(subject).mapIndexed { idx, title ->
                DeepLearningChapterItem(
                    id = "deep_math_${idx + 1}",
                    subject = subject,
                    sectionLabelBn = mathSectionTag(idx),
                    titleBn = title,
                    subtitleBn = "সম্পূর্ণ সূত্র, উপপাদ্য/সম্পাদ্য প্রমাণ ও বোর্ড সমাধান",
                    authenticMarksHintBn = "১, ২, ৩, ৪ ও ৫ নম্বর",
                    chapterNumber = idx + 1,
                    chapterMatchKey = title.substringAfter(". ").trim()
                )
            }
            WbbseSubject.PHYSICAL_SCIENCE -> HundredSetRepository.getChapterTitlesForSubject(subject).mapIndexed { idx, title ->
                DeepLearningChapterItem(
                    id = "deep_phy_${idx + 1}",
                    subject = subject,
                    sectionLabelBn = if (idx <= 2) "সাধারণ ও গ্যাসীয় রসায়ন" else if (idx <= 6) "তাপ, আলো, তড়িৎ ও পরমাণু" else "পর্যায় সারণি ও রসায়ন",
                    titleBn = title,
                    subtitleBn = "সূত্র, গাণিতিক উদাহরণ, সমীকরণ ও ৩ নম্বরের বোর্ড প্রশ্নোত্তর",
                    authenticMarksHintBn = "১, ২ ও ৩ নম্বর (সর্বোচ্চ)",
                    chapterNumber = idx + 1,
                    chapterMatchKey = title.substringAfter(". ").trim()
                )
            }
            WbbseSubject.LIFE_SCIENCE -> HundredSetRepository.getChapterTitlesForSubject(subject).mapIndexed { idx, title ->
                DeepLearningChapterItem(
                    id = "deep_life_${idx + 1}",
                    subject = subject,
                    sectionLabelBn = "জীবনবিজ্ঞান ও পরিবেশ",
                    titleBn = title,
                    subtitleBn = "সংজ্ঞা, পার্থক্য, চিহ্নিত চিত্র ও ৫ নম্বরের বড় প্রশ্ন",
                    authenticMarksHintBn = "১, ২, ৩ ও ৫ নম্বর",
                    chapterNumber = idx + 1,
                    chapterMatchKey = title.substringAfter(". ").trim()
                )
            }
            WbbseSubject.HISTORY -> HundredSetRepository.getChapterTitlesForSubject(subject).mapIndexed { idx, title ->
                DeepLearningChapterItem(
                    id = "deep_hist_${idx + 1}",
                    subject = subject,
                    sectionLabelBn = "আধুনিক ভারতের ইতিহাস",
                    titleBn = title,
                    subtitleBn = "সাল-তারিখ, চরিত্র বিশ্লেষণ, ৪ ও ৮ নম্বরের বোর্ড উত্তর",
                    authenticMarksHintBn = "১, ২, ৪ ও ৮ নম্বর",
                    chapterNumber = idx + 1,
                    chapterMatchKey = title.substringAfter(". ").trim()
                )
            }
            WbbseSubject.GEOGRAPHY -> HundredSetRepository.getChapterTitlesForSubject(subject).mapIndexed { idx, title ->
                DeepLearningChapterItem(
                    id = "deep_geo_${idx + 1}",
                    subject = subject,
                    sectionLabelBn = "প্রাকৃতিক ও আঞ্চলিক ভূগোল",
                    titleBn = title,
                    subtitleBn = "ভূমিরূপ প্রক্রিয়া, চিহ্নিত চিত্র, ৩ ও ৫ নম্বরের উত্তর + ম্যাপ",
                    authenticMarksHintBn = "১, ২, ৩ ও ৫ নম্বর + ম্যাপ",
                    chapterNumber = idx + 1,
                    chapterMatchKey = title.substringAfter(". ").trim()
                )
            }
        }
    }

    fun getFilteredChapters(subject: WbbseSubject, selectedSubSection: String): List<DeepLearningChapterItem> {
        val all = getAllChaptersForSubject(subject)
        if (selectedSubSection.isBlank() || selectedSubSection == "সব অধ্যায়" || selectedSubSection == "All Units") {
            return all
        }
        return all.filter { it.sectionLabelBn.equals(selectedSubSection, ignoreCase = true) }
    }

    private fun buildBengaliItems(): List<DeepLearningChapterItem> {
        val base18 = HundredSetRepository.getChapterTitlesForSubject(WbbseSubject.BENGALI)
        val items = mutableListOf<DeepLearningChapterItem>()

        // 1..12: গদ্য ও পদ্য (সাহিত্য সঞ্চয়ন)
        base18.take(12).forEachIndexed { idx, title ->
            items += DeepLearningChapterItem(
                id = "deep_ben_${idx + 1}",
                subject = WbbseSubject.BENGALI,
                sectionLabelBn = "গদ্য ও পদ্য",
                titleBn = title,
                subtitleBn = if (idx < 5) "সাহিত্য সঞ্চয়ন (গদ্য) • উৎস, চরিত্র, লাইন ধরে ব্যাখ্যা" else "সাহিত্য সঞ্চয়ন (পদ্য) • কাব্যভাব, ব্যাখ্যা ও ৫ নম্বরের উত্তর",
                authenticMarksHintBn = "১, ৩ ও ৫ নম্বর",
                chapterNumber = idx + 1,
                chapterMatchKey = title.substringAfter(". ").trim()
            )
        }

        // 19 (from HundredSetRepository): কবিতা: শিবাজী উৎসব [2028 সিলেবাস]
        base18.getOrNull(18)?.let { shibajiTitle ->
            items += DeepLearningChapterItem(
                id = "deep_ben_shibaji",
                subject = WbbseSubject.BENGALI,
                sectionLabelBn = "গদ্য ও পদ্য",
                titleBn = shibajiTitle,
                subtitleBn = "সাহিত্য সঞ্চয়ন (পদ্য) [2028 সিলেবাস] • রবীন্দ্রনাথ ঠাকুর, কাব্যভাব ও ৫ নম্বরের উত্তর",
                authenticMarksHintBn = "১, ৩ ও ৫ নম্বর",
                chapterNumber = 22,
                chapterMatchKey = "শিবাজী উৎসব"
            )
        }

        // Explicit Prabandha sub-section (হারিয়ে যাওয়া কালি কলম + বাংলা ভাষায় বিজ্ঞান)
        items += DeepLearningChapterItem(
            id = "deep_ben_prabandha_1",
            subject = WbbseSubject.BENGALI,
            sectionLabelBn = "প্রবন্ধ",
            titleBn = "প্রবন্ধ ১: হারিয়ে যাওয়া কালি কলম (শ্রীপান্থ)",
            subtitleBn = "কলমের বিবর্তন, ফাউন্টেন পেন ও দোয়াত-সংস্কৃতির সম্পূর্ণ বিশ্লেষণ",
            authenticMarksHintBn = "১, ৩ ও ৫ নম্বর",
            chapterNumber = 19,
            chapterMatchKey = "হারিয়ে যাওয়া কালি কলম"
        )
        items += DeepLearningChapterItem(
            id = "deep_ben_prabandha_2",
            subject = WbbseSubject.BENGALI,
            sectionLabelBn = "প্রবন্ধ",
            titleBn = "প্রবন্ধ ২: বাংলা ভাষায় বিজ্ঞান (রাজশেখর বসু)",
            subtitleBn = "বৈজ্ঞানিক পরিভাষা, লেখকের যুক্তি ও রচনাশৈলীর গভীর ব্যাখ্যা",
            authenticMarksHintBn = "১, ৩ ও ৫ নম্বর",
            chapterNumber = 20,
            chapterMatchKey = "বাংলা ভাষায় বিজ্ঞান"
        )

        // Explicit Natak sub-section (মেবার পতন [2028 সিলেবাস] + সিরাজদ্দৌলা — ৪ নম্বর)
        items += DeepLearningChapterItem(
            id = "deep_ben_mewar",
            subject = WbbseSubject.BENGALI,
            sectionLabelBn = "নাটক: মেবার পতন ও সিরাজ",
            titleBn = "নাটক: মেবার পতন (দ্বিজেন্দ্রলাল রায়) [2028 সিলেবাস]",
            subtitleBn = "অমরসিংহ, সত্যবতী, কল্যাণী, গোবিন্দসিংহ, মানসিংহ • strictly ৪ নম্বরের উত্তর",
            authenticMarksHintBn = "৪ নম্বর (নাটক)",
            chapterNumber = 23,
            chapterMatchKey = "মেবার পতন"
        )
        items += DeepLearningChapterItem(
            id = "deep_ben_siraj",
            subject = WbbseSubject.BENGALI,
            sectionLabelBn = "নাটক: মেবার পতন ও সিরাজ",
            titleBn = "নাটক: সিরাজদ্দৌলা (শচীন্দ্রনাথ সেনগুপ্ত)",
            subtitleBn = "দ্বিতীয় অঙ্কের প্রথম দৃশ্য • সিরাজ, ঘসেটি, মীরজাফর, লুৎফা ও ৪ নম্বরের উত্তর",
            authenticMarksHintBn = "৪ নম্বর (নাটক)",
            chapterNumber = 21,
            chapterMatchKey = "সিরাজদ্দৌলা"
        )

        // 13: সহায়ক পাঠ: কোনি
        val koniTitle = base18.getOrElse(12) { "১৩. কোনি (সম্পূর্ণ সহায়ক পাঠ)" }
        items += DeepLearningChapterItem(
            id = "deep_ben_13",
            subject = WbbseSubject.BENGALI,
            sectionLabelBn = "সহায়ক পাঠ: কোনি",
            titleBn = koniTitle,
            subtitleBn = "মতি নন্দী • ক্ষিতীশ সিংহ, কোনির সংগ্রাম ('ফাইট কোনি ফাইট') ও ৫ নম্বরের ২টি বড় প্রশ্ন",
            authenticMarksHintBn = "৫ নম্বর × ২ (১০ নম্বর)",
            chapterNumber = 13,
            chapterMatchKey = "কোনি"
        )

        // 14..16: বাংলা ব্যাকরণ
        base18.subList(13, 16).forEachIndexed { offset, title ->
            val num = 14 + offset
            items += DeepLearningChapterItem(
                id = "deep_ben_$num",
                subject = WbbseSubject.BENGALI,
                sectionLabelBn = "বাংলা ব্যাকরণ",
                titleBn = title,
                subtitleBn = "সংজ্ঞা, শ্রেণিবিভাগ, ব্যাসবাক্য / বিভক্তি ও বোর্ডের উদাহরণ",
                authenticMarksHintBn = "১ নম্বর × ৮টি",
                chapterNumber = num,
                chapterMatchKey = title.substringAfter(". ").trim()
            )
        }

        // 17..18: বঙ্গানুবাদ ও রচনা
        base18.subList(16, 18).forEachIndexed { offset, title ->
            val num = 17 + offset
            items += DeepLearningChapterItem(
                id = "deep_ben_$num",
                subject = WbbseSubject.BENGALI,
                sectionLabelBn = "বঙ্গানুবাদ ও রচনা",
                titleBn = title,
                subtitleBn = if (num == 17) "বঙ্গানুবাদ (৪), কাল্পনিক সংলাপ ও প্রতিবেদন রচনা (৫)" else "পয়েন্টভিত্তিক ৪০০ শব্দের পূর্ণাঙ্গ প্রবন্ধ রচনা",
                authenticMarksHintBn = if (num == 17) "৪ ও ৫ নম্বর" else "১০ নম্বর",
                chapterNumber = num,
                chapterMatchKey = title.substringAfter(". ").trim()
            )
        }

        return items
    }

    private fun buildEnglishItems(): List<DeepLearningChapterItem> {
        val base12 = HundredSetRepository.getChapterTitlesForSubject(WbbseSubject.ENGLISH)
        val items = mutableListOf<DeepLearningChapterItem>()

        // 1..9: Seen ('Bliss')
        base12.take(9).forEachIndexed { idx, title ->
            items += DeepLearningChapterItem(
                id = "deep_eng_${idx + 1}",
                subject = WbbseSubject.ENGLISH,
                sectionLabelBn = "Seen ('Bliss')",
                titleBn = title,
                subtitleBn = "Line-by-line Bengali meaning, True/False, Cause-Effect & 2m/1m answers",
                authenticMarksHintBn = "Seen: 20 Marks",
                chapterNumber = idx + 1,
                chapterMatchKey = title.substringAfter(". ").trim()
            )
        }

        // 10: Unseen
        items += DeepLearningChapterItem(
            id = "deep_eng_10",
            subject = WbbseSubject.ENGLISH,
            sectionLabelBn = "Unseen Passage",
            titleBn = base12.getOrElse(9) { "10. Unseen Comprehension (Passage & Vocabulary)" },
            subtitleBn = "Newspaper report reading strategy, True/False with supporting statement & 2m answers",
            authenticMarksHintBn = "Unseen: 20 Marks",
            chapterNumber = 10,
            chapterMatchKey = "Unseen"
        )

        // 11: Grammar
        items += DeepLearningChapterItem(
            id = "deep_eng_11",
            subject = WbbseSubject.ENGLISH,
            sectionLabelBn = "Grammar",
            titleBn = base12.getOrElse(10) { "11. Complete English Grammar (Tense, Voice, Narration, Phrasal Verbs, Joining)" },
            subtitleBn = "Article-Preposition, Verb Forms, Voice, Narration, Joining, Transformation & Phrasal Verbs",
            authenticMarksHintBn = "Grammar: 12 Marks",
            chapterNumber = 11,
            chapterMatchKey = "Grammar"
        )

        // Explicit Vocabulary module (Question No. 6 in WBBSE — 4 × 2 = 8 Marks!)
        items += DeepLearningChapterItem(
            id = "deep_eng_vocab",
            subject = WbbseSubject.ENGLISH,
            sectionLabelBn = "Vocabulary",
            titleBn = "11B. WBBSE Vocabulary Master (Find Words from Unseen — 8 Marks)",
            subtitleBn = "High-frequency Madhyamik synonyms, antonyms, one-word clues & exact parts-of-speech matching",
            authenticMarksHintBn = "Vocabulary: 4 × 2 = 8 Marks",
            chapterNumber = 12,
            chapterMatchKey = "Vocabulary"
        )

        // 12: Writing Skills
        items += DeepLearningChapterItem(
            id = "deep_eng_12",
            subject = WbbseSubject.ENGLISH,
            sectionLabelBn = "Writing Skills",
            titleBn = base12.getOrElse(11) { "12. Complete Writing Skills (Paragraph, Notice, Editorial Letter, Report, Story, Biography)" },
            subtitleBn = "Step-by-step templates for Notice, Editorial Letter, Report, Biography, Story & Process",
            authenticMarksHintBn = "Writing: 10 × 3 = 30 Marks",
            chapterNumber = 13,
            chapterMatchKey = "Writing"
        )

        return items
    }

    private fun mathSectionTag(idx: Int): String = when {
        idx in listOf(1, 5, 13) -> "পাটিগণিত"
        idx in listOf(0, 4, 8, 12) -> "বীজগণিত"
        idx in listOf(2, 6, 9, 10, 14, 16, 17, 20, 21) -> "জ্যামিতি ও সম্পাদ্য"
        idx in listOf(3, 7, 11, 15, 18) -> "পরিমিতি"
        idx in listOf(19, 22, 23, 24) -> "ত্রিকোণমিতি"
        else -> "রাশিবিজ্ঞান"
    }
}
