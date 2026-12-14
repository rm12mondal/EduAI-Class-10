package com.example.ui.master

import com.example.model.WbbseSubject

data class HundredSetChapterData(
    val chapterTitle: String,
    val boardMarksTag: String,
    val isVviHighWeight: Boolean,
    val rulesAndSuggestions: List<HundredRuleItem>,
    val questionBank: List<HundredQBankItem>
)

data class HundredRuleItem(
    val title: String,
    val wordLimitAndPoints: String,
    val diagramOrUnderlineTip: String,
    val modelAnswer: String
)

data class HundredQBankItem(
    val mark: Int,
    val question: String,
    val answer: String
)

object HundredSetRepository {
    fun getSubjectBlueprint(subject: WbbseSubject): String {
        return when (subject) {
            WbbseSubject.BENGALI -> "📊 বাংলা ব্লুপ্রিন্ট (৯০ নম্বর): গদ্য, পদ্য, কোনি (সহায়ক পাঠ), ব্যাকরণ (কারক, সমাস, বাক্য ও বাচ্য) ও নির্মিতি (বঙ্গানুবাদ, সংলাপ, প্রতিবেদন ও প্রবন্ধ রচনা) থেকে বোর্ড পরীক্ষামুখী ১০০/১০০ প্রস্তুতি।"
            WbbseSubject.ENGLISH -> "📊 ইংরেজি ব্লুপ্রিন্ট (৯০ নম্বর): Seen Comprehension (২০ নম্বর), Unseen Comprehension (২০ নম্বর), Grammar & Vocabulary (২০ নম্বর) এবং Writing Skills (৩০ নম্বর)।"
            WbbseSubject.MATHEMATICS -> "📊 গণিত ব্লুপ্রিন্ট (৯০ নম্বর): পাটিগণিত, বীজগণিত (দ্বিঘাত সমীকরণ, করণী, অনুপাত, ভেদ), জ্যামিতি (উপপাদ্য ও সম্পাদ্য), পরিমিতি, ত্রিকোণমিতি এবং রাশিবিজ্ঞান।"
            WbbseSubject.PHYSICAL_SCIENCE -> "📊 ভৌত বিজ্ঞান ব্লুপ্রিন্ট (৯০ নম্বর): পরিবেশের জন্য ভাবনা, গ্যাসের আচরণ, রাসায়নিক গণনা, তাপ, আলো, চলতড়িৎ, পরমাণুর নিউক্লিয়াস এবং পর্যায় সারণি ও জৈব-অজৈব রসায়ন।"
            WbbseSubject.LIFE_SCIENCE -> "📊 জীবন বিজ্ঞান ব্লুপ্রিন্ট (৯০ নম্বর): ৫টি অধ্যায়ে বিভক্ত — নিয়ন্ত্রণ ও সমন্বয়, প্রবহমানতা, বংশগতি, অভিব্যক্তি ও অভিযোজন এবং পরিবেশ সংরক্ষণ। চিহ্নিত চিত্র অঙ্কন ও পয়েন্টভিত্তিক উত্তর অত্যন্ত জরুরি।"
            WbbseSubject.HISTORY -> "📊 ইতিহাস ব্লুপ্রিন্ট (৯০ নম্বর): ১, ২, ৪ ও ৮ নম্বরের প্রশ্ন, স্তম্ভ মেলানো, মানচিত্র ও বিবৃতি-ব্যাখ্যা ভিত্তিক প্রশ্ন। সংস্কার, বিদ্রোহ, সংঘবদ্ধতা ও বিংশ শতকের আন্দোলন থেকে বড় প্রশ্ন আসে।"
            WbbseSubject.GEOGRAPHY -> "📊 ভূগোল ব্লুপ্রিন্ট (৯০ নম্বর): বহির্জাত প্রক্রিয়া, বায়ুমণ্ডল, বারিমণ্ডল, বর্জ্য ব্যবস্থাপনা, ভারত (প্রাকৃতিক ও অর্থনৈতিক), উপগ্রহ চিত্র/টপোশিট এবং ১০ নম্বরের ভারতের মানচিত্র।"
        }
    }

    private val bengaliChapters = listOf(
        "১. জ্ঞানচক্ষু",
        "২. বহুরূপী",
        "৩. পথের দাবী",
        "৪. অদল-বদল",
        "৫. নদীর বিদ্রোহ",
        "৬. অসুখী একজন",
        "৭. আয় আরো বেঁধে বেঁধে থাকি",
        "৮. আফ্রিকা",
        "৯. অভিষেক",
        "১০. প্রলয়োল্লাস",
        "১১. সিন্ধুতীরে",
        "১২. অস্ত্রের বিরুদ্ধে গান",
        "১৩. কোনি (সম্পূর্ণ সহায়ক পাঠ)",
        "১৪. কারক ও অকারক সম্পর্ক",
        "১৫. সমাস",
        "১৬. বাক্য ও বাচ্য পরিবর্তন",
        "১৭. বঙ্গানুবাদ ও সংলাপ",
        "১৮. প্রবন্ধ রচনা (১০০/১০০ ফরম্যাট)",
        "১৯. কবিতা: শিবাজী উৎসব [2028 সিলেবাস]",
        "২০. নাটক: মেবার পতন (৪ নম্বর) [2028 সিলেবাস]"
    )

    private val englishChapters = listOf(
        "1. Father's Help",
        "2. Fable",
        "3. The Passing Away of Bapu",
        "4. My Own True Family",
        "5. Our Runaway Kite",
        "6. Sea Fever",
        "7. How I Taught My Grandmother to Read (Sudha Murty)",
        "8. Where the Mind is Without Fear (Rabindranath Tagore)",
        "9. Seen Comprehension (Prose & Poetry)",
        "10. Unseen Comprehension (Passage & Vocabulary)",
        "11. Complete English Grammar (Tense, Voice, Narration, Phrasal Verbs, Joining)",
        "12. Complete Writing Skills (Paragraph, Notice, Editorial Letter, Report, Story, Biography)"
    )

    private val mathChapters = listOf(
        "১. একচলবিশিষ্ট দ্বিঘাত সমীকরণ",
        "২. সরল সুদকষা",
        "৩. বৃত্ত সম্পর্কিত উপপাদ্য",
        "৪. আয়তঘন",
        "৫. অনুপাত ও সমানুপাত",
        "৬. চক্রবৃদ্ধি সুদ ও সমহার বৃদ্ধি/হ্রাস",
        "৭. বৃত্তস্থ কোণ সম্পর্কিত উপপাদ্য",
        "৮. লম্ব বৃত্তাকার চোঙ",
        "৯. দ্বিঘাত করণী",
        "১০. বৃত্তস্থ চতুর্ভুজ সংক্রান্ত উপপাদ্য",
        "১১. সম্পাদ্য: পরিবৃত্ত ও অন্তর্বৃত্ত অঙ্কন",
        "১২. গোলক",
        "১৩. ভেদ",
        "১৪. অংশীদারি কারবার",
        "১৫. বৃত্তের স্পর্শক সংক্রান্ত উপপাদ্য",
        "১৬. লম্ব বৃত্তাকার শঙ্কু",
        "১৭. সম্পাদ্য: বৃত্তের স্পর্শক অঙ্কন",
        "১৮. সদৃশতা",
        "১৯. বিভিন্ন ঘনবস্তু সংক্রান্ত বাস্তব সমস্যা",
        "২০. ত্রিকোণমিতি: কোণ পরিমাপের ধারণা",
        "২১. সম্পাদ্য: মধ্যসমানুপাতী নির্ণয়",
        "২২. পিথাগোরাসের উপপাদ্য",
        "২৩. ত্রিকোণমিতিক অনুপাত ও অভেদাবলি",
        "২৪. পূরক কোণের ত্রিকোণমিতিক অনুপাত",
        "২৫. ত্রিকোণমিতিক অনুপাতের প্রয়োগ: উচ্চতা ও দূরত্ব",
        "২৬. রাশিবিজ্ঞান: গড়, মধ্যমা, ওজাইভ, সংখ্যাগুরু মান"
    )

    private val physicalScienceChapters = listOf(
        "১. পরিবেশের জন্য ভাবনা",
        "২. গ্যাসের আচরণ",
        "৩. রাসায়নিক গণনা",
        "৪. তাপের ঘটনাসমূহ",
        "৫. আলো",
        "৬. চলতড়িৎ",
        "৭. পরমাণুর নিউক্লিয়াস",
        "৮. পদার্থের ভৌত ও রাসায়নিক ধর্মসমূহ (পর্যায় সারণি, রাসায়নিক বন্ধন, তড়িৎ বিশ্লেষণ, অজৈব ও জৈব রসায়ন)"
    )

    private val lifeScienceChapters = listOf(
        "১. জীবজগতে নিয়ন্ত্রণ ও সমন্বয়",
        "২. জীবনের প্রবহমানতা",
        "৩. বংশগতি এবং কয়েকটি সাধারণ জিনগত রোগ",
        "৪. অভিব্যক্তি ও অভিযোজন",
        "৫. পরিবেশ, তার সম্পদ এবং তাদের সংরক্ষণ"
    )

    private val historyChapters = listOf(
        "১. ইতিহাসের ধারণা",
        "২. সংস্কার: বৈশিষ্ট্য ও পর্যালোচনা",
        "৩. প্রতিরোধ ও বিদ্রোহ: বৈশিষ্ট্য ও বিশ্লেষণ",
        "৪. সংঘবদ্ধতার গোড়ার কথা",
        "৫. বিকল্প চিন্তা ও উদ্যোগ",
        "৬. বিশ শতকের ভারতে কৃষক, শ্রমিক ও বামপন্থী আন্দোলন",
        "৭. বিশ শতকের ভারতে নারী, ছাত্র ও প্রান্তিক জনগোষ্ঠীর আন্দোলন",
        "৮. উত্তর-ঔপনিবেশিক ভারত (১৯৪৭–১৯৬৪)"
    )

    private val geographyChapters = listOf(
        "১. বহির্জাত প্রক্রিয়া ও তাদের দ্বারা সৃষ্ট ভূমিরূপ",
        "২. বায়ুমণ্ডল",
        "৩. বারিমণ্ডল",
        "৪. বর্জ্য ব্যবস্থাপনা",
        "৫. ভারত (প্রাকৃতিক ও অর্থনৈতিক পরিবেশ)",
        "৬. উপগ্রহ চিত্র ও ভূবৈচিত্র্যসূচক মানচিত্র"
    )

    fun getChapterTitlesForSubject(subject: WbbseSubject): List<String> = when (subject) {
        WbbseSubject.BENGALI -> bengaliChapters
        WbbseSubject.ENGLISH -> englishChapters
        WbbseSubject.MATHEMATICS -> mathChapters
        WbbseSubject.PHYSICAL_SCIENCE -> physicalScienceChapters
        WbbseSubject.LIFE_SCIENCE -> lifeScienceChapters
        WbbseSubject.HISTORY -> historyChapters
        WbbseSubject.GEOGRAPHY -> geographyChapters
    }

    fun getChaptersForSubject(subject: WbbseSubject): List<HundredSetChapterData> {
        return getChapterTitlesForSubject(subject).mapIndexed { index, title ->
            buildChapterData(subject, title, index)
        }
    }

    private fun buildChapterData(
        subject: WbbseSubject,
        title: String,
        index: Int
    ): HundredSetChapterData {
        val (marksTag, tip, wordLimit, modelAnswer) = when (subject) {
            WbbseSubject.BENGALI -> QuadInfo(
                marks = if (index >= 13) "বোর্ড নম্বর: ৪-১০" else "বোর্ড নম্বর: ৮-১০",
                tip = "মূল পাঠ্যের লেখক/কবির নাম, প্রাসঙ্গিক উদ্ধৃতি ও নির্ভুল বাংলা বানান আন্ডারলাইন করো।",
                wordLimit = if (index == 17) "শব্দসীমা: ৪০০ শব্দ • পয়েন্টভিত্তিক অনুচ্ছেদ" else "শব্দসীমা: ৬০/১৫০ শব্দ • ১, ৩ ও ৫ নম্বরের কাঠামো",
                model = "'$title' অধ্যায়ে ১০০-তে ১০০ পেতে হলে উৎস-নির্দেশ ('উৎস:', 'মূল বক্তব্য:', 'তাৎপর্য:') দিয়ে গুছিয়ে লিখবে এবং ব্যাকরণে ব্যাসবাক্য/কারক-বিভক্তি স্পষ্ট করবে।"
            )
            WbbseSubject.ENGLISH -> QuadInfo(
                marks = if (index >= 8) "বোর্ড নম্বর: ২০-৩০" else "বোর্ড নম্বর: ৬-১০",
                tip = "Write exact factual lines from the passage, maintain proper Tense, and draw a neat box for Notice/Report.",
                wordLimit = "Word Limit: 25 words (2m) / 100-120 words (Writing Skills)",
                model = "For '$title', follow the exact WBBSE answer format: direct point-to-point sentences for Comprehension, correct transformation rules for Grammar, and proper Heading/Date/Salutation for Writing."
            )
            WbbseSubject.MATHEMATICS -> QuadInfo(
                marks = if (title.contains("উপপাদ্য") || title.contains("সম্পাদ্য") || title.contains("রাশিবিজ্ঞান")) "বোর্ড নম্বর: ৫-১০" else "বোর্ড নম্বর: ৪-৮",
                tip = "প্রদত্ত তথ্য, ব্যবহৃত সূত্র, প্রতিটি সমাধান ধাপ ('বা,' চিহ্নসহ), পেন্সিল চিত্র ও শেষে 'উত্তর:' বক্স করে লেখো।",
                wordLimit = "ধাপ অনুযায়ী পূর্ণমান (Step Marking Guaranteed)",
                model = "'$title' অধ্যায়ে পূর্ণ নম্বর পেতে হলে কোনো গণনার ধাপ বাদ দেওয়া যাবে না। জ্যামিতিতে প্রদত্ত, প্রামাণ্য, অঙ্কন ও প্রমাণ আলাদা অনুচ্ছেদে লিখবে।"
            )
            WbbseSubject.PHYSICAL_SCIENCE -> QuadInfo(
                marks = if (title.contains("আলো") || title.contains("চলতড়িৎ") || title.contains("ধর্মসমূহ")) "বোর্ড নম্বর: ১০-১৫" else "বোর্ড নম্বর: ৬-৯",
                tip = "সূত্রের শর্ত (স্থির উষ্ণতা/চাপ), সমতাযুক্ত রাসায়নিক সমীকরণ, রশ্মিচিত্র ও সঠিক SI/CGS একক স্পষ্টভাবে উল্লেখ করো।",
                wordLimit = "সংজ্ঞা + গাণিতিক রূপ + একক/চিত্র (২ ও ৩ নম্বরের স্ট্যান্ডার্ড)",
                model = "'$title' অধ্যায়ে ১০০/১০০ পাওয়ার মূল মন্ত্র হলো পরিষ্কার সংজ্ঞা, গাণিতিক সমীকরণ এবং অঙ্কের শেষে সঠিক একক লেখা।"
            )
            WbbseSubject.LIFE_SCIENCE -> QuadInfo(
                marks = "বোর্ড নম্বর: ১৫-১৮",
                tip = "পেন্সিলে পরিষ্কার ২ডি চিত্র এঁকে ডানদিকে সমান্তরাল তীর দিয়ে ৪টি অংশ চিহ্নিত করো এবং পার্থক্য ছক করে লেখো।",
                wordLimit = "পয়েন্ট আকারে ২, ৩ ও ৫ নম্বরের উত্তর + লেবেলযুক্ত ডায়াগ্রাম",
                model = "'$title' অধ্যায়ে সঠিক বৈজ্ঞানিক পরিভাষা (যেমন: অক্সিন, মাইটোসিস, জিনোটাইপ, জীববৈচিত্র্য হটস্পট) ব্যবহার করলে পূর্ণ নম্বর নিশ্চিত।"
            )
            WbbseSubject.HISTORY -> QuadInfo(
                marks = "বোর্ড নম্বর: ১০-১৪",
                tip = "উপশিরোনাম আন্ডারলাইন করো, সঠিক সাল-তারিখ, নেতা/প্রতিষ্ঠানের নাম ও শেষে সংক্ষিপ্ত মূল্যায়ন (উপসংহার) যোগ করো।",
                wordLimit = "২/৪/৮ নম্বরের কাঠামো (ভূমিকা + ৪-৮ পয়েন্ট + উপসংহার)",
                model = "'$title' অধ্যায়ে ৪ ও ৮ নম্বরের প্রশ্নে ভূমিকা, ঐতিহাসিক কারণ/বৈশিষ্ট্য ও গুরুত্ব আলাদা পয়েন্টে লিখলে বোর্ড পরীক্ষক পূর্ণ নম্বর দেন।"
            )
            WbbseSubject.GEOGRAPHY -> QuadInfo(
                marks = if (title.contains("ভারত")) "বোর্ড নম্বর: ১৮-২২" else "বোর্ড নম্বর: ৮-১২",
                tip = "প্রতিটি বড় প্রশ্নের সাথে পেন্সিলে ছোট স্কেচ-ডায়াগ্রাম বা ভারতের মানচিত্রের অংশ এঁকে উদাহরণ দাও।",
                wordLimit = "পয়েন্টভিত্তিক ব্যাখ্যা + স্কেচ-ডায়াগ্রাম ও উদাহরণ (২/৩/৫ নম্বর)",
                model = "'$title' অধ্যায়ে সংজ্ঞা, উৎপত্তি বা বৈশিষ্ট্য ও ভারতীয় উদাহরণ যুক্ত করলে ১০০-তে ১০০ পাওয়া সহজ।"
            )
        }

        val customQuestions = getChapterSpecificQuestions(subject, title)
        return HundredSetChapterData(
            chapterTitle = title,
            boardMarksTag = "$marksTag (১০০/১০০ সেট)",
            isVviHighWeight = true,
            rulesAndSuggestions = listOf(
                HundredRuleItem(
                    title = "$title — ১০০/১০০ বোর্ড রুলস ও টপার ফরম্যাট",
                    wordLimitAndPoints = wordLimit,
                    diagramOrUnderlineTip = tip,
                    modelAnswer = modelAnswer
                )
            ),
            questionBank = customQuestions
        )
    }

    private fun getChapterSpecificQuestions(
        subject: WbbseSubject,
        title: String
    ): List<HundredQBankItem> {
        return when (subject) {
            WbbseSubject.BENGALI -> if (title.contains("প্রবন্ধ")) {
                listOf(
                    HundredQBankItem(10, "‘$title’ থেকে একটি ১০ নম্বরের পূর্ণাঙ্গ প্রবন্ধ রচনা করো (৪০০ শব্দ)।", "ভূমিকা + ৫-৬টি উপশিরোনামসহ অনুচ্ছেদ + উদ্ধৃতি + উপসংহার লিখলে ৯-১০ নিশ্চিত।"),
                    HundredQBankItem(5, "‘$title’ ও নির্মিতি অংশ থেকে একটি ৫ নম্বরের প্রতিবেদন বা কাল্পনিক সংলাপ রচনা করো।", "শিরোনাম, স্থান, তারিখ ও প্রাসঙ্গিক যুক্তিপূর্ণ বিন্যাস।"),
                    HundredQBankItem(3, "নির্মিতি অংশের প্রাসঙ্গিক উদ্ধৃতি ও বানান শুদ্ধি নিয়ম লেখো।", "কমবেশি ৬০ শব্দে প্রাসঙ্গিক দৃষ্টান্ত।")
                )
            } else if (title.contains("মেবার পতন")) {
                listOf(
                    HundredQBankItem(4, "‘$title’ নাট্যাংশ অবলম্বনে রাণা অমরসিংহ বা সত্যবতীর চরিত্র ও স্বদেশপ্রেম বিশ্লেষণ করো। (strictly ৪ নম্বর)", "দ্বিজেন্দ্রলাল রায়ের ‘মেবার পতন’ নাট্যাংশের উৎস, চরিত্রের মূল বৈশিষ্ট্য (রাজপুত শৌর্য, আত্মত্যাগ ও ঐক্যের বার্তা) ১২৫ শব্দে গুছিয়ে লিখলে ৪-এ ৪ নিশ্চিত।"),
                    HundredQBankItem(2, "‘$title’ থেকে ২ নম্বরের প্রাসঙ্গিক সংলাপ ও বক্তার মনোভাব ব্যাখ্যা করো।", "বক্তা, শ্রোতা ও ঐতিহাসিক প্রেক্ষাপট ২-৩ বাক্যে লেখো।"),
                    HundredQBankItem(1, "‘$title’ নাট্যাংশের নাট্যকার ও ঐতিহাসিক পটভূমি সম্পর্কিত ১ নম্বরের প্রশ্ন।", "নাট্যকার: দ্বিজেন্দ্রলাল রায়; পটভূমি: প্রতাপ সিংহ পরবর্তী মেবার।")
                )
            } else {
                listOf(
                    HundredQBankItem(5, "‘$title’ থেকে একটি ৫ নম্বরের বিশ্লেষণধর্মী প্রশ্ন লেখো ও মূল তাৎপর্য ব্যাখ্যা করো।", "উৎস, প্রসঙ্গ, চরিত্র/মূলভাব বিশ্লেষণ ও উপসংহার পয়েন্ট আকারে লিখলে পূর্ণ ৫ নম্বর পাবে।"),
                    HundredQBankItem(3, "‘$title’ অধ্যায়ের গুরুত্বপূর্ণ লাইন বা ব্যাকরণগত নিয়ম ৩ নম্বরের উপযোগী করে লেখো।", "কমবেশি ৬০ শব্দে মূল প্রসঙ্গ ও প্রাসঙ্গিক উদাহরণসহ উত্তর।"),
                    HundredQBankItem(1, "‘$title’ থেকে মাধ্যমিকে আসা অতি-গুরুত্বপূর্ণ ১ নম্বরের সংক্ষিপ্ত প্রশ্ন।", "পূর্ণবাক্যে নির্ভুল উত্তর।")
                )
            }
            WbbseSubject.ENGLISH -> listOf(
                HundredQBankItem(10, "Practice high-scoring 10-mark WBBSE Madhyamik Writing Skill / Comprehensive Task from '$title'.", "Follow strict WBBSE rubric: proper Heading/Box/Salutation, cohesive content, and accurate tense (10 Marks)."),
                HundredQBankItem(2, "Explain or solve a key 2-mark Comprehension / Grammar question from '$title'.", "Write concise factual answer in 25 words using keywords from the syllabus."),
                HundredQBankItem(1, "Solve a 1-mark vocabulary / phrasal verb / transformation question from '$title'.", "Check spelling, tense, and preposition carefully.")
            )
            WbbseSubject.MATHEMATICS -> listOf(
                HundredQBankItem(5, "‘$title’ অধ্যায়ের একটি ৫ নম্বরের বোর্ড-স্ট্যান্ডার্ড উপপাদ্য/সম্পাদ্য/দীর্ঘ সমস্যা সমাধান করো।", "প্রদত্ত তথ্য, সঠিক সূত্র বা প্রমাণ, পরিষ্কার চিত্র ও শেষে এককসহ উত্তর।"),
                HundredQBankItem(3, "‘$title’ থেকে একটি ৩ নম্বরের প্রয়োগমূলক সমস্যা সমাধান করো।", "ধাপে ধাপে সমাধান এবং শর্ত উল্লেখ।"),
                HundredQBankItem(2, "‘$title’ থেকে ২ নম্বরের একটি অতি-গুরুত্বপূর্ণ শর্ট অঙ্ক কষো।", "সঠিক সূত্র প্রয়োগ করে সংক্ষিপ্ত ও নির্ভুল গণনা।")
            )
            WbbseSubject.PHYSICAL_SCIENCE -> listOf(
                HundredQBankItem(3, "‘$title’ অধ্যায়ের মূল সূত্র বা নীতিটি বিবৃত করো এবং গাণিতিক রূপ ও একক লেখো।", "সংজ্ঞা, শর্ত (স্থির রাশি), গাণিতিক সমীকরণ ও SI/CGS একক।"),
                HundredQBankItem(3, "‘$title’ থেকে একটি গুরুত্বপূর্ণ গাণিতিক সমস্যা বা বিক্রিয়া সমতা করে দেখাও।", "প্রদত্ত মান এককে রূপান্তর করে সূত্র প্রয়োগ।"),
                HundredQBankItem(2, "‘$title’ থেকে ২ নম্বরের কারণ দর্শাও বা পার্থক্য প্রশ্ন।", "সুনির্দিষ্ট বৈজ্ঞানিক কারণসহ ২-৩ লাইনের উত্তর।")
            )
            WbbseSubject.LIFE_SCIENCE -> listOf(
                HundredQBankItem(5, "‘$title’ অধ্যায় থেকে ৫ নম্বরের একটি চিহ্নিত চিত্র বা দীর্ঘ প্রশ্ন উত্তর করো।", "পেন্সিলে পরিষ্কার চিত্র (৪টি চিহ্নিত অংশ) ও ৩টি পয়েন্টের ব্যাখ্যা।"),
                HundredQBankItem(3, "‘$title’ থেকে ৩ নম্বরের গুরুত্ব, কাজ বা পার্থক্য লেখো।", "ছক আকারে অন্তত ৩টি স্পষ্ট বৈশিষ্ট্য।"),
                HundredQBankItem(2, "‘$title’ থেকে ২ নম্বরের সংক্ষিপ্ত জীববৈজ্ঞানিক প্রশ্ন।", "সঠিক বৈজ্ঞানিক পরিভাষা ও ১টি উদাহরণ।")
            )
            WbbseSubject.HISTORY -> listOf(
                HundredQBankItem(8, "‘$title’ অধ্যায় থেকে ৮ নম্বরের একটি পূর্ণাঙ্গ বিশ্লেষণধর্মী প্রশ্ন উত্তর করো।", "ভূমিকা, ৬-৮টি উপশিরোনামসহ সাল-ব্যক্তির নাম এবং মূল্যায়ন।"),
                HundredQBankItem(4, "‘$title’ থেকে ৪ নম্বরের টীকা বা ঐতিহাসিক তাৎপর্য লেখো।", "৭-৮টি বাক্যে সাল, নেতা ও প্রভাব উল্লেখ করে উত্তর।"),
                HundredQBankItem(2, "‘$title’ থেকে ২ নম্বরের সংক্ষিপ্ত ঐতিহাসিক প্রশ্ন।", "সঠিক সাল, স্থান ও মূল তথ্যসহ ২-৩ লাইন।")
            )
            WbbseSubject.GEOGRAPHY -> listOf(
                HundredQBankItem(5, "‘$title’ অধ্যায় থেকে ৫ নম্বরের সচিত্র বিবরণ দাও।", "ভূমিকা, ৩-৪টি বৈশিষ্ট্য/প্রক্রিয়া, পেন্সিল স্কেচ-ডায়াগ্রাম ও উদাহরণ।"),
                HundredQBankItem(3, "‘$title’ থেকে ৩ নম্বরের পার্থক্য বা কারণ ব্যাখ্যা করো।", "ছক বা পয়েন্ট আকারে ও ছোট চিত্রসহ উত্তর।"),
                HundredQBankItem(2, "‘$title’ থেকে ২ নম্বরের সংজ্ঞা ও উদাহরণ দাও।", "সঠিক ভৌগোলিক সংজ্ঞা ও কমপক্ষে ১টি প্রাসঙ্গিক উদাহরণ।")
            )
        }
    }

    private data class QuadInfo(
        val marks: String,
        val tip: String,
        val wordLimit: String,
        val model: String
    )
}
