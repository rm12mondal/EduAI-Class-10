package com.example.data.master

import com.example.model.IqBoardQuestion
import com.example.model.IqBoardQuestionFormat
import com.example.model.IqMatchPair
import com.example.model.WbbseSubject
import kotlin.random.Random

/**
 * Curated WBBSE Madhyamik Class 10 real-exam bank strictly adhering to subject format locks
 * and chapter-wise board mark blueprints:
 * - Bengali: MCQ(1), VSAQ(1), ব্যাখ্যামূলক(3), সিরাজ(4), বঙ্গানুবাদ(4), গদ্য/পদ্য/কোনি/সংলাপ/প্রতিবেদন(5), প্রবন্ধ(10). NO Match, NO T/F.
 * - English: Seen MCQ/Complete/SAQ, Unseen MCQ, Unseen T/F + Supporting Statement(2), Unseen SAQ(2), Grammar(1), Vocab(8), Writing(10). NO Match.
 * - Math: MCQ(1), Blank(1), T/F(1), SAQ(2), Chapter-Locked LAQ (3/4/5). NO Match.
 * - History, Geo, Physical Science, Life Science: MCQ(1), VSAQ(1), T/F(1), Blank(1), Column Match, Assertion-Reason(History), SAQ(2), Subject/Chapter-Locked LAQ.
 */
object IqStudioBoardBank {

    fun getCuratedQuestions(subject: WbbseSubject): List<IqBoardQuestion> = when (subject) {
        WbbseSubject.BENGALI -> bengaliQuestions()
        WbbseSubject.ENGLISH -> englishQuestions()
        WbbseSubject.MATHEMATICS -> mathQuestions()
        WbbseSubject.PHYSICAL_SCIENCE -> physicalScienceQuestions()
        WbbseSubject.LIFE_SCIENCE -> lifeScienceQuestions()
        WbbseSubject.HISTORY -> historyQuestions()
        WbbseSubject.GEOGRAPHY -> geographyQuestions()
    }

    private fun matchBlock(
        id: String,
        subject: WbbseSubject,
        chapter: String,
        prompt: String,
        pairs: List<Pair<String, String>>
    ): IqBoardQuestion {
        val matchPairs = pairs.mapIndexed { idx, (l, r) -> IqMatchPair(idx, l, r) }
        val rng = Random(id.hashCode())
        val rightShuffled = pairs.map { it.second }.shuffled(rng)
        val correctMap = matchPairs.associate { it.leftIndex to it.rightText }
        return IqBoardQuestion(
            id = id,
            number = 0,
            format = IqBoardQuestionFormat.COLUMN_MATCH,
            subject = subject,
            chapter = chapter,
            marks = pairs.size,
            prompt = prompt,
            matchPairs = matchPairs,
            shuffledRightOptions = rightShuffled,
            correctMatchMap = correctMap,
            modelAnswer = matchPairs.joinToString(" | ") { "${it.leftText} ➔ ${it.rightText}" }
        )
    }

    private fun bengaliQuestions(): List<IqBoardQuestion> = listOf(
        IqBoardQuestion(
            id = "iq_bn_mcq_1",
            number = 0,
            format = IqBoardQuestionFormat.MCQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১. জ্ঞানচক্ষু",
            marks = 1,
            prompt = "‘জ্ঞানচক্ষু’ গল্পে তপনের লেখা গল্পের নাম কী ছিল?",
            options = listOf("প্রথম দিন", "সন্ধ্যাতারা", "রাত্রে", "অলৌকিক দিন"),
            correctOptionIndex = 0,
            modelAnswer = "প্রথম দিন (‘সন্ধ্যাতারা’ ছিল পত্রিকার নাম)।",
            keyTerms = listOf("প্রথম দিন")
        ),
        IqBoardQuestion(
            id = "iq_bn_mcq_2",
            number = 0,
            format = IqBoardQuestionFormat.MCQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১৫. সমাস",
            marks = 1,
            prompt = "‘দশানন’ পদটি কোন সমাসের উদাহরণ?",
            options = listOf("বহুব্রীহি সমাস", "দ্বিগু সমাস", "কর্মধারয় সমাস", "তৎপুরুষ সমাস"),
            correctOptionIndex = 0,
            modelAnswer = "বহুব্রীহি সমাস (দশ আনন যার = রাবণ)।",
            keyTerms = listOf("বহুব্রীহি")
        ),
        IqBoardQuestion(
            id = "iq_bn_vsaq_1",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "২. বহুরূপী",
            marks = 1,
            prompt = "অতি-সংক্ষিপ্ত প্রশ্ন (VSAQ — ১ নম্বর): ‘বহুরূপী’ গল্পে হরিদা জগদীশবাবুর বাড়িতে কত টাকার বকশিস প্রত্যাখ্যান করে বিরাগীর রূপে চলে গিয়েছিলেন?",
            modelAnswer = "হরিদা একশো এক (১০১) টাকা প্রণামী স্পর্শ না করেই চলে গিয়েছিলেন।",
            keyTerms = listOf("একশো এক", "১০১", "বিরাগী")
        ),
        IqBoardQuestion(
            id = "iq_bn_vsaq_2",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১৪. কারক ও অকারক সম্পর্ক",
            marks = 1,
            prompt = "ব্যাকরণ VSAQ (১ নম্বর): ‘বুলবুলিতে ধান খেয়েছে’ — রেখাঙ্কিত ‘বুলবুলিতে’ পদটির কারক ও বিভক্তি নির্ণয় করো।",
            modelAnswer = "কর্তৃকারকে ‘তে’ বিভক্তি।",
            keyTerms = listOf("কর্তৃকারক", "তে")
        ),
        IqBoardQuestion(
            id = "iq_bn_vsaq_3",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১৬. বাক্য ও বাচ্য পরিবর্তন",
            marks = 1,
            prompt = "ব্যাকরণ VSAQ (১ নম্বর): ‘তোমার দ্বারা এ কাজ হবে না’ — বাক্যটিকে কর্তৃবাচ্যে রূপান্তরিত করো।",
            modelAnswer = "তুমি এ কাজ করতে পারবে না / তুমি এ কাজ করবে না।",
            keyTerms = listOf("তুমি", "করবে না")
        ),
        IqBoardQuestion(
            id = "iq_bn_saq_3m_1",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১. জ্ঞানচক্ষু",
            marks = 3,
            prompt = "“পৃথিবীতে এমন অলৌকিক ঘটনাও ঘটে?” — কোন ঘটনাকে এবং কেন ‘অলৌকিক’ বলা হয়েছে? (ব্যাখ্যামূলক প্রশ্ন — ৩ নম্বর)",
            modelAnswer = "উৎস: আশাপূর্ণা দেবীর ‘জ্ঞানচক্ষু’। তপনের লেখা গল্প ‘প্রথম দিন’ সত্যিই ‘সন্ধ্যাতারা’ পত্রিকায় ছাপা হয়ে বাড়িতে পৌঁছেছে দেখে তপন বিস্মিত হয়ে একে অলৌকিক ঘটনা বলেছে।",
            keyTerms = listOf("আশাপূর্ণা", "সন্ধ্যাতারা", "প্রথম দিন", "ছাপা")
        ),
        IqBoardQuestion(
            id = "iq_bn_saq_3m_2",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "৮. আফ্রিকা",
            marks = 3,
            prompt = "“চিরচিহ্ন দিয়ে গেল তোমার অপমানিত ইতিহাসে” — ‘তোমার’ বলতে কার কথা বলা হয়েছে এবং কীভাবে তার অপমানিত ইতিহাসে চিরচিহ্ন মুদ্রিত হলো? (৩ নম্বর)",
            modelAnswer = "উৎস: রবীন্দ্রনাথ ঠাকুরের ‘আফ্রিকা’। ‘তোমার’ বলতে আফ্রিকা মহাদেশের কথা বলা হয়েছে। ইউরোপীয় সাম্রাজ্যবাদী বর্বরতা ও দাস ব্যবসার অত্যাচার আফ্রিকার ইতিহাসে রক্ত ও অশ্রুতে অপমানের চিরচিহ্ন এঁকে দিয়েছে।",
            keyTerms = listOf("রবীন্দ্রনাথ", "আফ্রিকা", "সাম্রাজ্যবাদ", "অপমান")
        ),
        IqBoardQuestion(
            id = "iq_bn_laq_siraj_4m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "নাটক: সিরাজদ্দৌলা",
            marks = 4,
            prompt = "“বাংলার ভাগ্যাকাশে আজ দুর্যোগের ঘনঘটা”— নাটক ‘সিরাজদ্দৌলা’ অনুসারে সিরাজের এই উক্তির তাৎপর্য ও পটভূমি আলোচনা করো। (strictly ৪ নম্বর)",
            modelAnswer = "উৎস: শচীন্দ্রনাথ সেনগুপ্তের ‘সিরাজদ্দৌলা’ নাটক। পলাশী যুদ্ধের প্রাক্কালে মীরজাফর ও রাজবল্লভদের বিশ্বাসঘাতকতা, ঘসেটি বেগমের ষড়যন্ত্র এবং ইংরেজদের ঔদ্ধত্যের কারণে বাংলার স্বাধীনতা বিপন্ন দেখে সিরাজ এই বেদনাঘন উক্তি করেন। (১২৫ শব্দে ৪ নম্বর)।",
            keyTerms = listOf("শচীন্দ্রনাথ", "মীরজাফর", "ঘসেটি", "পলাশী", "স্বাধীনতা")
        ),
        IqBoardQuestion(
            id = "iq_bn_laq_mewar_4m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "২০. নাটক: মেবার পতন (৪ নম্বর) [2028 সিলেবাস]",
            marks = 4,
            prompt = "দ্বিজেন্দ্রলাল রায়ের ‘মেবার পতন’ [2028 সিলেবাস] নাট্যাংশ অবলম্বনে রাণা অমরসিংহ বা সত্যবতীর চরিত্র ও স্বদেশপ্রেমের আদর্শ আলোচনা করো। (strictly ৪ নম্বর)",
            modelAnswer = "উৎস: দ্বিজেন্দ্রলাল রায়ের ‘মেবার পতন’ ঐতিহাসিক নাটক। মোগল শক্তির বিরুদ্ধে মেবারের স্বাধীনতা রক্ষায় রাণা অমরসিংহের অন্তর্দ্বন্দ্ব এবং সত্যবতী-কল্যাণীর নির্ভীক দেশপ্রেম ও বিশ্বভ্রাতৃত্বের আদর্শ নাট্যাংশে উজ্জ্বল হয়ে উঠেছে। (১২৫ শব্দে ৪ নম্বর)।",
            keyTerms = listOf("দ্বিজেন্দ্রলাল", "অমরসিংহ", "সত্যবতী", "স্বাধীনতা")
        ),
        IqBoardQuestion(
            id = "iq_bn_saq_shibaji_3m",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১৯. কবিতা: শিবাজী উৎসব [2028 সিলেবাস]",
            marks = 3,
            prompt = "‘শিবাজী উৎসব’ [2028 সিলেবাস] কবিতায় রবীন্দ্রনাথ ঠাকুর কীভাবে গুরু রামদাসের আদর্শ ও বঙ্গ-মারাঠার ঐক্য তুলে ধরেছেন? (৩ নম্বর)",
            modelAnswer = "উৎস: রবীন্দ্রনাথ ঠাকুরের ‘শিবাজী উৎসব’। গৈরিক-বসন-পরা গুরু রামদাসের কাছ থেকে শিবাজী ধর্মরাজ্যের দীক্ষা নিয়েছিলেন; কবি বর্গি-স্মৃতি ভুলে বঙ্গ ও মারাঠার অভিন্ন ভারতীয় ঐক্যের আহ্বান জানিয়েছেন।",
            keyTerms = listOf("রবীন্দ্রনাথ", "রামদাস", "বঙ্গ", "মারাঠা")
        ),
        IqBoardQuestion(
            id = "iq_bn_laq_bonganubad_4m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১৭. বঙ্গানুবাদ ও সংলাপ",
            marks = 4,
            passageExcerpt = "Home is the first school where a child learns his first lessons. He sees, hears and begins to learn at home. It is home that builds his character. In a good home, honest and healthy men are made.",
            prompt = "নিচের ইংরেজি অনুচ্ছেদটির প্রাঞ্জল বাংলায় অনুবাদ করো (বঙ্গানুবাদ — strictly ৪ নম্বর):",
            modelAnswer = "গৃহই হলো প্রথম বিদ্যালয়, যেখানে শিশু তার প্রথম পাঠ শেখে। বাড়িতেই সে দেখে, শোনে এবং শিখতে শুরু করে। গৃহই তার চরিত্র গঠন করে। একটি আদর্শ গৃহেই সৎ ও সুস্থ মানুষ গড়ে ওঠে।",
            keyTerms = listOf("গৃহ", "বিদ্যালয়", "শিশু", "চরিত্র", "সৎ")
        ),
        IqBoardQuestion(
            id = "iq_bn_laq_koni_5m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১৩. কোনি (সম্পূর্ণ সহায়ক পাঠ)",
            marks = 5,
            prompt = "“ফাইট কোনি, ফাইট” — এই সংলাপ কীভাবে কোনির জীবন ও মাদ্রাজ ন্যাশনাল চ্যাম্পিয়নশিপ জয়ের প্রেরণা হয়ে উঠেছিল? (সহায়ক পাঠ — ৫ নম্বর)",
            modelAnswer = "মতি নন্দীর ‘কোনি’ উপন্যাসে ক্ষিতীশ সিংহের দেওয়া এই মন্ত্র কোনিকে অভাব, অপমান ও শারীরিক ক্লান্তি জয় করে মাদ্রাজে রিলে রেসে বাংলাকে চ্যাম্পিয়ন করতে উদ্বুদ্ধ করেছিল।",
            keyTerms = listOf("মতি নন্দী", "ক্ষিতীশ", "মাদ্রাজ", "রিলে", "অভাব")
        ),
        IqBoardQuestion(
            id = "iq_bn_laq_prose_5m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "৩. পথের দাবী",
            marks = 5,
            prompt = "“পলিটিক্যাল সাসপেক্ট সব্যসাচী মল্লিককে নিমাইবাবুর সম্মুখে হাজির করা হইল”— এরপর পুলিশ স্টেশনে কী নাটকীয় পরিস্থিতি সৃষ্টি হয়েছিল তা গিরীশ মহাপাত্রের চরিত্র বিশ্লেষণসহ লেখো। (৫ নম্বর)",
            modelAnswer = "শরৎচন্দ্র চট্টোপাধ্যায়ের ‘পথের দাবী’ রচনায় গিরীশ মহাপাত্রের অদ্ভুত বেশভূষা, কাশির ভান, গাঁজার কলকে ও ছদ্মবেশী বুদ্ধিমত্তায় পুলিশ বিভ্রান্ত হয় এবং বিপ্লবী সব্যসাচী নির্বিঘ্নে রক্ষা পান।",
            keyTerms = listOf("শরৎচন্দ্র", "গিরীশ", "সব্যসাচী", "নিমাইবাবু")
        ),
        IqBoardQuestion(
            id = "iq_bn_laq_dialogue_5m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১৭. বঙ্গানুবাদ ও সংলাপ",
            marks = 5,
            prompt = "মোবাইল ফোনের অতিরিক্ত ব্যবহারের কুফল বিষয়ে দুই বন্ধুর মধ্যে একটি কাল্পনিক সংলাপ রচনা করো। (১৫০ শব্দ — ৫ নম্বর)",
            modelAnswer = "অনিকেত ও সৌম্যর মধ্যে শুভেচ্ছা বিনিময় -> চোখের ক্ষতি ও পড়াশোনায় অমনোযোগ -> খেলাধুলা ও বই পড়ায় ফেরার শপথ -> বিদায় সম্ভাষণ।",
            keyTerms = listOf("বন্ধু", "চোখ", "পড়াশোনা", "সময়", "বই")
        ),
        IqBoardQuestion(
            id = "iq_bn_laq_essay_10m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.BENGALI,
            chapter = "১৮. প্রবন্ধ রচনা (১০০/১০০ ফরম্যাট)",
            marks = 10,
            prompt = "প্রবন্ধ রচনা করো (কমবেশি ৪০০ শব্দ — strictly ১০ নম্বর): ‘দৈনন্দিন জীবনে বিজ্ঞান’ অথবা ‘পরিবেশ রক্ষায় ছাত্রছাত্রীদের ভূমিকা’।",
            modelAnswer = "ভূমিকা -> প্রাচীন বনাম আধুনিক বিজ্ঞান/পরিবেশের সংকট -> যোগাযোগ, চিকিৎসা ও শিক্ষায় প্রভাব/বৃক্ষরোপণ ও প্লাস্টিক বর্জন -> অপব্যবহারের কুফল -> উপসংহার (উদ্ধৃতি সহ)।",
            keyTerms = listOf("ভূমিকা", "উপসংহার", "দৈনন্দিন", "সমাজ", "ছাত্র")
        )
    )

    private fun englishQuestions(): List<IqBoardQuestion> = listOf(
        IqBoardQuestion(
            id = "iq_en_seen_mcq_1",
            number = 0,
            format = IqBoardQuestionFormat.MCQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "1. Father's Help",
            marks = 1,
            prompt = "Seen MCQ ('Father's Help'): As Swami entered the school gate, an idea occurred to him — what was it?",
            options = listOf(
                "He would deliver the letter to the headmaster at the end of the day",
                "He would tear up the letter immediately",
                "He would go back home feigning fever",
                "He would hand the letter to Samuel during assembly"
            ),
            correctOptionIndex = 0,
            modelAnswer = "He decided to deliver the letter to the headmaster at the end of the day.",
            keyTerms = listOf("end of the day")
        ),
        IqBoardQuestion(
            id = "iq_en_seen_blank_1",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.ENGLISH,
            chapter = "1. Father's Help",
            marks = 1,
            prompt = "Seen Complete Sentence (1 Mark): Father's behaviour took an unexpected turn when he proposed to send ______.",
            expectedBlankAnswers = listOf("a letter", "letter", "a letter with swami to the headmaster"),
            modelAnswer = "a letter with Swami to the headmaster."
        ),
        IqBoardQuestion(
            id = "iq_en_seen_saq_1",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "3. The Passing Away of Bapu",
            marks = 2,
            prompt = "Seen SAQ (2 Marks): Why did people who walked with Bapu's funeral procession feel that walking was 'the last time'?",
            modelAnswer = "Walking was the only way open to the average Indian; it was agonizing yet sacred as they would never walk with Bapu again.",
            keyTerms = listOf("average Indian", "walk", "agonizing")
        ),
        IqBoardQuestion(
            id = "iq_en_seen_mcq_2028",
            number = 0,
            format = IqBoardQuestionFormat.MCQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "7. How I Taught My Grandmother to Read (Sudha Murty)",
            marks = 1,
            prompt = "Seen MCQ ('How I Taught My Grandmother to Read'): Which Kannada serial novel did Krishtakka wait eagerly for every week in Karmaveera?",
            options = listOf(
                "Kashi Yatre by Triveni",
                "Malgudi Days by R. K. Narayan",
                "Gitanjali by Tagore",
                "Big Half Moon"
            ),
            correctOptionIndex = 0,
            modelAnswer = "Kashi Yatre by Triveni.",
            keyTerms = listOf("Kashi Yatre", "Triveni")
        ),
        IqBoardQuestion(
            id = "iq_en_seen_saq_2028",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "8. Where the Mind is Without Fear (Rabindranath Tagore)",
            marks = 2,
            prompt = "Seen SAQ (2 Marks — 'Where the Mind is Without Fear'): What does Rabindranath Tagore pray for in the closing line 'Into that heaven of freedom, my Father, let my country awake'?",
            modelAnswer = "Tagore prays to God ('my Father') to awaken his countrymen into a truly free nation guided by fearless dignity, free knowledge, truthfulness, tireless striving, and rational thought beyond narrow prejudices.",
            keyTerms = listOf("freedom", "fearless", "reason", "knowledge")
        ),
        IqBoardQuestion(
            id = "iq_en_unseen_mcq_1",
            number = 0,
            format = IqBoardQuestionFormat.MCQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "10. Unseen Comprehension (Passage & Vocabulary)",
            marks = 1,
            passageExcerpt = "Mangrove forests in the Sundarbans act as a natural barrier against cyclonic storms and protect coastal villages from tidal surges.",
            prompt = "Unseen MCQ (1 Mark): According to the passage, what role do the Sundarbans mangroves play during cyclones?",
            options = listOf(
                "They act as a natural protective shield against storms and tidal surges",
                "They increase wind velocity near villages",
                "They prevent rainfall in winter",
                "They replace river embankments with concrete walls"
            ),
            correctOptionIndex = 0,
            modelAnswer = "They act as a natural barrier against cyclonic storms and tidal surges.",
            keyTerms = listOf("natural barrier")
        ),
        IqBoardQuestion(
            id = "iq_en_tfss_1",
            number = 0,
            format = IqBoardQuestionFormat.ENGLISH_UNSEEN_TF_SS,
            subject = WbbseSubject.ENGLISH,
            chapter = "10. Unseen Comprehension (Passage & Vocabulary)",
            marks = 2,
            passageExcerpt = "Plastic bags choke urban drains and take over four hundred years to decompose in soil. Last Sunday, over five hundred students of Vidyasagar High School launched a clean-city drive and distributed cloth bags to local shopkeepers.",
            prompt = "Unseen T/F + Supporting Statement (2 Marks): Statement: Plastic bags decompose easily within a few months in soil.",
            correctBooleanAnswer = false,
            supportingStatementExpected = "Plastic bags choke urban drains and take over four hundred years to decompose in soil.",
            modelAnswer = "F (False). Supporting Statement: \"Plastic bags choke urban drains and take over four hundred years to decompose in soil.\"",
            keyTerms = listOf("four hundred years", "decompose", "urban drains")
        ),
        IqBoardQuestion(
            id = "iq_en_tfss_2",
            number = 0,
            format = IqBoardQuestionFormat.ENGLISH_UNSEEN_TF_SS,
            subject = WbbseSubject.ENGLISH,
            chapter = "10. Unseen Comprehension (Passage & Vocabulary)",
            marks = 2,
            passageExcerpt = "Dr. A.P.J. Abdul Kalam spent his childhood in Rameswaram and sold newspapers in the morning to support his family. He always urged young learners to dream big and work with honesty.",
            prompt = "Unseen T/F + Supporting Statement (2 Marks): Statement: Abdul Kalam helped his family financially during his childhood by distributing newspapers.",
            correctBooleanAnswer = true,
            supportingStatementExpected = "sold newspapers in the morning to support his family.",
            modelAnswer = "T (True). Supporting Statement: \"Dr. A.P.J. Abdul Kalam spent his childhood in Rameswaram and sold newspapers in the morning to support his family.\"",
            keyTerms = listOf("sold newspapers", "support his family")
        ),
        IqBoardQuestion(
            id = "iq_en_unseen_saq_1",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "10. Unseen Comprehension (Passage & Vocabulary)",
            marks = 2,
            passageExcerpt = "Last Sunday, over five hundred students of Vidyasagar High School launched a clean-city drive and distributed cloth bags to local shopkeepers.",
            prompt = "Unseen SAQ (2 Marks): Who launched the clean-city drive and what did they distribute to local shopkeepers?",
            modelAnswer = "Over five hundred students of Vidyasagar High School launched the clean-city drive and distributed cloth bags to local shopkeepers.",
            keyTerms = listOf("students", "Vidyasagar", "cloth bags")
        ),
        IqBoardQuestion(
            id = "iq_en_gram_blank_1",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.ENGLISH,
            chapter = "11. Complete English Grammar (Tense, Voice, Narration, Phrasal Verbs, Joining)",
            marks = 1,
            prompt = "Grammar — Preposition (1 Mark): Swami felt guilty as he arrived ______ school late.",
            expectedBlankAnswers = listOf("at"),
            modelAnswer = "at (arrive at a place like school/station)."
        ),
        IqBoardQuestion(
            id = "iq_en_gram_saq_1",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "11. Complete English Grammar (Tense, Voice, Narration, Phrasal Verbs, Joining)",
            marks = 1,
            prompt = "Grammar — Do as Directed (1 Mark): Change the voice: 'The teacher praised the honest student.'",
            modelAnswer = "The honest student was praised by the teacher.",
            keyTerms = listOf("was praised", "by the teacher")
        ),
        IqBoardQuestion(
            id = "iq_en_gram_saq_2",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "11. Complete English Grammar (Tense, Voice, Narration, Phrasal Verbs, Joining)",
            marks = 1,
            prompt = "Grammar — Phrasal Verb (1 Mark): Replace the underlined word with a Phrasal Verb: 'He rejected the offer politely.' (List: turn down / put out / carry on)",
            modelAnswer = "turned down (Past tense matching 'rejected').",
            keyTerms = listOf("turned down")
        ),
        IqBoardQuestion(
            id = "iq_en_saq_vocab_8m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "10. Unseen Comprehension (Passage & Vocabulary)",
            marks = 8,
            passageExcerpt = "Early morning brisk walking is an effective habit that enhances cardiovascular endurance and alleviates mental stress. Physicians consistently advocate at least thirty minutes of moderate exercise daily to prevent chronic ailments.",
            prompt = "Unseen Vocabulary (4 × 2 = 8 Marks): Find 4 single words from the passage above meaning: (i) improves/increases, (ii) reduces/eases, (iii) doctors, (iv) long-lasting diseases/illnesses.",
            modelAnswer = "(i) enhances  (ii) alleviates  (iii) physicians  (iv) ailments (2 marks each = 8 Marks).",
            keyTerms = listOf("enhances", "alleviates", "physicians", "ailments")
        ),
        IqBoardQuestion(
            id = "iq_en_laq_writing_10m_1",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "12. Complete Writing Skills (Paragraph, Notice, Editorial Letter, Report, Story, Biography)",
            marks = 10,
            prompt = "Writing Skill (strictly 10 Marks): Write a School Notice (within 100 words) as Cultural Secretary inviting students to participate in the Annual Tree Plantation Programme.",
            modelAnswer = "School Name -> NOTICE -> Date -> Heading ('Tree Plantation Drive') -> Body (date, time, venue, saplings distribution, contact undersigned) -> Signature & Designation inside a neat box.",
            keyTerms = listOf("NOTICE", "Date", "students", "saplings", "Cultural Secretary")
        ),
        IqBoardQuestion(
            id = "iq_en_laq_writing_10m_2",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.ENGLISH,
            chapter = "12. Complete Writing Skills (Paragraph, Notice, Editorial Letter, Report, Story, Biography)",
            marks = 10,
            prompt = "Writing Skill (strictly 10 Marks): Write a Newspaper Report (within 100 words) on a free eye check-up camp organized by a local youth club in your locality.",
            modelAnswer = "Headline -> By a Staff Reporter -> Place & Date -> Opening lead (what, when, where) -> Doctors team, number of patients treated, free spectacles distributed -> Concluding remark.",
            keyTerms = listOf("Reporter", "eye", "patients", "doctors", "spectacles")
        )
    )

    private fun mathQuestions(): List<IqBoardQuestion> = listOf(
        IqBoardQuestion(
            id = "iq_math_tf_1",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "১৪. অংশীদারি কারবার",
            marks = 1,
            prompt = "অংশীদারি ব্যবসায় সময়ের উল্লেখ না থাকলে লভ্যাংশ অংশীদারদের মূলধনের অনুপাতে বণ্টিত হয় — সত্য না মিথ্যা?",
            correctBooleanAnswer = true,
            modelAnswer = "সত্য। সরল অংশীদারি কারবারে সময় সমান থাকলে লভ্যাংশ মূলধনের অনুপাতে ভাগ হয়।"
        ),
        IqBoardQuestion(
            id = "iq_math_tf_2",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "১০. বৃত্তস্থ চতুর্ভুজ সংক্রান্ত উপপাদ্য",
            marks = 1,
            prompt = "একটি বৃত্তস্থ সামান্তরিক সর্বদা একটি আয়তক্ষেত্র হয় — সত্য না মিথ্যা?",
            correctBooleanAnswer = true,
            modelAnswer = "সত্য। বৃত্তস্থ সামান্তরিকের বিপরীত কোণদ্বয় পরস্পর সম্পূরক ও সমান হওয়ায় প্রতিটি কোণ ৯০° হয়।"
        ),
        IqBoardQuestion(
            id = "iq_math_tf_3",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "২৩. ত্রিকোণমিতিক অনুপাত ও অভেদাবলি",
            marks = 1,
            prompt = "কোনো সূক্ষ্মকোণ θ-এর জন্য sin θ = 4/3 হতে পারে — সত্য না মিথ্যা?",
            correctBooleanAnswer = false,
            modelAnswer = "মিথ্যা। যেকোনো সূক্ষ্মকোণ θ-এর জন্য sin θ-এর মান সর্বদা 0 থেকে 1-এর মধ্যে থাকে (কখনো 1-এর বড় হয় না)।"
        ),
        IqBoardQuestion(
            id = "iq_math_blank_1",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "৬. চক্রবৃদ্ধি সুদ ও সমহার বৃদ্ধি/হ্রাস",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: বার্ষিক r% চক্রবৃদ্ধি সুদের হারে P টাকার n বছরের সমূল চক্রবৃদ্ধি = P(1 + r/100)^______।",
            expectedBlankAnswers = listOf("n"),
            modelAnswer = "n"
        ),
        IqBoardQuestion(
            id = "iq_math_blank_2",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "১২. গোলক",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: r ব্যাসার্ধবিশিষ্ট একটি নিরেট অর্ধগোলকের সমগ্রতলের ক্ষেত্রফল = ______πr²।",
            expectedBlankAnswers = listOf("3", "৩"),
            modelAnswer = "3 (বক্রতল 2πr² + ভূমি πr² = 3πr²)"
        ),
        IqBoardQuestion(
            id = "iq_math_saq_2m_1",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "২. সরল সুদকষা",
            marks = 2,
            prompt = "SAQ (strictly ২ নম্বর): বার্ষিক কত হার সুদে কোনো আসল ১০ বছরে সুদে-আসলে দ্বিগুণ হবে?",
            modelAnswer = "ধরি আসল = P, সুদ = P, সময় t = 10 বছর। r = (100 × I)/(P × t) = (100 × P)/(P × 10) = 10%।",
            keyTerms = listOf("10%", "১০%")
        ),
        IqBoardQuestion(
            id = "iq_math_saq_2m_2",
            number = 0,
            format = IqBoardQuestionFormat.SAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "৫. অনুপাত ও সমানুপাত",
            marks = 2,
            prompt = "SAQ (strictly ২ নম্বর): a : b = 2 : 3 এবং b : c = 4 : 5 হলে, a : b : c নির্ণয় করো।",
            modelAnswer = "a : b = 8 : 12 এবং b : c = 12 : 15। অতএব a : b : c = 8 : 12 : 15।",
            keyTerms = listOf("8", "12", "15")
        ),
        IqBoardQuestion(
            id = "iq_math_laq_3m_alg",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "১. একচলবিশিষ্ট দ্বিঘাত সমীকরণ",
            marks = 3,
            prompt = "বীজগণিত (৩ নম্বর): x² − 5x + 6 = 0 সমীকরণের বীজদ্বয় α ও β হলে, α² + β² এবং 1/α + 1/β-এর মান নির্ণয় করো।",
            modelAnswer = "α + β = 5, αβ = 6। অতএব α² + β² = (α + β)² − 2αβ = 25 − 12 = 13। এবং 1/α + 1/β = (α + β)/αβ = 5/6।",
            keyTerms = listOf("5", "6", "13", "5/6")
        ),
        IqBoardQuestion(
            id = "iq_math_laq_3m_trig",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "২৩. ত্রিকোণমিতিক অনুপাত ও অভেদাবলি",
            marks = 3,
            prompt = "ত্রিকোণমিতি (৩ নম্বর): sec θ + tan θ = 2 হলে, sec θ − tan θ এবং sin θ-এর মান নির্ণয় করো।",
            modelAnswer = "sec²θ − tan²θ = 1 ⇒ sec θ − tan θ = 1/2। যোগ করে 2 sec θ = 5/2 ⇒ sec θ = 5/4, cos θ = 4/5, sin θ = 3/5।",
            keyTerms = listOf("1/2", "5/4", "3/5")
        ),
        IqBoardQuestion(
            id = "iq_math_laq_4m_mens",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "৮. লম্ব বৃত্তাকার চোঙ",
            marks = 4,
            prompt = "পরিমিতি (strictly ৪ নম্বর): একটি লম্ব বৃত্তাকার চোঙের বক্রতলের ক্ষেত্রফল ২৬৪ বর্গসেমি এবং আয়তন ৯২৪ ঘনসেমি হলে, চোঙটির ব্যাসার্ধ ও উচ্চতা নির্ণয় করো।",
            modelAnswer = "2πrh = 264 এবং πr²h = 924। ভাগ করে r/2 = 924/264 = 3.5 ⇒ r = 7 সেমি। মান বসিয়ে 2 × (22/7) × 7 × h = 264 ⇒ h = 6 সেমি।",
            keyTerms = listOf("7", "6", "πr²h", "2πrh")
        ),
        IqBoardQuestion(
            id = "iq_math_laq_4m_stat",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "২৬. রাশিবিজ্ঞান: গড়, মধ্যমা, ওজাইভ, সংখ্যাগুরু মান",
            marks = 4,
            prompt = "রাশিবিজ্ঞান (strictly ৪ নম্বর): 0–10 (4), 10–20 (6), 20–30 (10), 30–40 (6), 40–50 (4) পরিসংখ্যা বিভাজনের গড় ও সংখ্যাগুরু মান (Mode) নির্ণয় করো।",
            modelAnswer = "প্রতিসম বিভাজন হওয়ায় শ্রেণি-মধ্যক 5, 15, 25, 35, 45; যৌগিক গড় = 25। সর্বোচ্চ পরিসংখ্যা 10 (শ্রেণি 20–30), Mode = 20 + [(10−6)/(20−6−6)]×10 = 25।",
            keyTerms = listOf("25", "Mode", "গড়")
        ),
        IqBoardQuestion(
            id = "iq_math_laq_5m_hd",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "২৫. ত্রিকোণমিতিক অনুপাতের প্রয়োগ: উচ্চতা ও দূরত্ব",
            marks = 5,
            prompt = "উচ্চতা ও দূরত্ব (strictly ৫ নম্বর): সূর্যের উন্নতি কোণ 30° থেকে বেড়ে 60° হলে একটি স্তম্ভের ছায়ার দৈর্ঘ্য 20 মিটার কমে যায়। স্তম্ভটির উচ্চতা কত? (√3 = 1.732)",
            modelAnswer = "ধরি উচ্চতা h। cot 30° − cot 60° = 20/h ⇒ h(√3 − 1/√3) = 20 ⇒ h(2/√3) = 20 ⇒ h = 10√3 = 17.32 মিটার।",
            diagramTip = "সমকোণী ত্রিভুজ এঁকে 30° ও 60° উন্নতি কোণ এবং ছায়ার দৈর্ঘ্য হ্রাস (20 মিটার) স্পষ্ট চিহ্নিত করবে।",
            keyTerms = listOf("10√3", "17.32", "cot", "মিটার")
        ),
        IqBoardQuestion(
            id = "iq_math_laq_5m_arith",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "৬. চক্রবৃদ্ধি সুদ ও সমহার বৃদ্ধি/হ্রাস",
            marks = 5,
            prompt = "পাটিগণিত (strictly ৫ নম্বর): বার্ষিক 8% চক্রবৃদ্ধি সুদের হারে কত টাকা ২ বছরে সমূল চক্রবৃদ্ধি ২৪,৯৪৮ টাকা হবে?",
            modelAnswer = "P(1 + 8/100)² = 24948 ⇒ P × (27/25)² = 24948 ⇒ P = (24948 × 625) / 729 = 21,388.89 টাকা (বা সমতুল্য সঠিক হিসাব)।",
            keyTerms = listOf("P(1 + r/100)^n", "8%", "টাকা")
        ),
        IqBoardQuestion(
            id = "iq_math_laq_5m_thm",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.MATHEMATICS,
            chapter = "২২. পিথাগোরাসের উপপাদ্য",
            marks = 5,
            prompt = "উপপাদ্য (strictly ৫ নম্বর): প্রমাণ করো যে, কোনো সমকোণী ত্রিভুজের অতিভুজের ওপর অঙ্কিত বর্গক্ষেত্রের ক্ষেত্রফল অপর দুই বাহুর ওপর অঙ্কিত বর্গক্ষেত্রদ্বয়ের ক্ষেত্রফলের সমষ্টির সমান।",
            modelAnswer = "প্রদত্ত -> প্রামাণ্য: AC² = AB² + BC² -> অঙ্কন: BD ⊥ AC -> প্রমাণ: ΔADB ~ ΔABC থেকে AB² = AC·AD এবং ΔBDC ~ ΔABC থেকে BC² = AC·DC; যোগ করে AC² = AB² + BC² (প্রমাণিত)।",
            diagramTip = "সমকোণী ত্রিভুজ ABC (∠B = 90°) এঁকে B থেকে AC-এর ওপর BD লম্ব দেখাবে।",
            keyTerms = listOf("প্রদত্ত", "প্রামাণ্য", "অঙ্কন", "প্রমাণ", "AC²")
        )
    )

    private fun physicalScienceQuestions(): List<IqBoardQuestion> = listOf(
        matchBlock(
            id = "iq_ps_match_1",
            subject = WbbseSubject.PHYSICAL_SCIENCE,
            chapter = "৬. চলতড়িৎ",
            prompt = "ক-স্তম্ভের ভৌত রাশির সঙ্গে খ-স্তম্ভের SI একক সঠিকভাবে মেলাও (৪ নম্বর):",
            pairs = listOf(
                "রোধাঙ্ক (Resistivity)" to "Ω·m (ওহম-মিটার)",
                "তড়িৎ ক্ষমতা" to "Watt (ওয়াট)",
                "তড়িৎ আধান" to "Coulomb (কুলম্ব)",
                "তড়িচ্চালক বল (EMF)" to "Volt (ভোল্ট)"
            )
        ),
        matchBlock(
            id = "iq_ps_match_2",
            subject = WbbseSubject.PHYSICAL_SCIENCE,
            chapter = "৮. পদার্থের ভৌত ও রাসায়নিক ধর্মসমূহ (পর্যায় সারণি, রাসায়নিক বন্ধন, তড়িৎ বিশ্লেষণ, অজৈব ও জৈব রসায়ন)",
            prompt = "ক-স্তম্ভের যৌগ/গ্যাসের সঙ্গে খ-স্তম্ভের বৈশিষ্ট্য মেলাও (৪ নম্বর):",
            pairs = listOf(
                "CH₄ (মিথেন)" to "গ্রীনহাউস ও জৈব যৌগের সরলতম হাইড্রোকার্বন",
                "NH₃ (অ্যামোনিয়া)" to "নেসলার বিকারকের সাথে বাদামী অধঃক্ষেপ",
                "H₂S" to "পচা ডিমের গন্ধযুক্ত গ্যাস",
                "CuSO₄ তড়িৎ বিশ্লেষণ" to "কপার অ্যানোড ক্ষয়প্রাপ্ত হয়"
            )
        ),
        IqBoardQuestion(
            id = "iq_ps_tf_1",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.PHYSICAL_SCIENCE,
            chapter = "২. গ্যাসের আচরণ",
            marks = 1,
            prompt = "বাস্তব গ্যাসগুলি উচ্চ উষ্ণতা ও নিম্ন চাপে আদর্শ গ্যাসের মতো আচরণ করে — সত্য না মিথ্যা?",
            correctBooleanAnswer = true,
            modelAnswer = "সত্য। উচ্চ উষ্ণতা ও অতি নিম্ন চাপে গ্যাস অণুগুলির মধ্যে আকর্ষণ বল নগণ্য হয়।"
        ),
        IqBoardQuestion(
            id = "iq_ps_tf_2",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.PHYSICAL_SCIENCE,
            chapter = "৫. আলো",
            marks = 1,
            prompt = "কাচের স্ল্যাবের মধ্যে দিয়ে সাদা আলোর বিচ্ছুরণ ঘটে না, কিন্তু শূন্য মাধ্যমে লাল ও বেগুনি আলোর বেগ আলাদা — সত্য না মিথ্যা?",
            correctBooleanAnswer = false,
            modelAnswer = "মিথ্যা। শূন্য মাধ্যমে সকল বর্ণের আলোর বেগ সমান (c = 3×10⁸ m/s); কেবল প্রতিসারক মাধ্যমে বেগ ভিন্ন হয়।"
        ),
        IqBoardQuestion(
            id = "iq_ps_blank_1",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.PHYSICAL_SCIENCE,
            chapter = "১. পরিবেশের জন্য ভাবনা",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: বায়ুমণ্ডলের ______ স্তরে জেট বিমান চলাচল করে এবং ওজোন স্তর অবস্থিত।",
            expectedBlankAnswers = listOf("স্ট্র্যাটোস্ফিয়ার", "স্ট্র্যাটোস্ফিয়ার", "Stratosphere"),
            modelAnswer = "স্ট্র্যাটোস্ফিয়ার (Stratosphere)"
        ),
        IqBoardQuestion(
            id = "iq_ps_blank_2",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.PHYSICAL_SCIENCE,
            chapter = "৪. তাপের ঘটনাসমূহ",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: কঠিন পদার্থের দৈর্ঘ্য, ক্ষেত্র ও আয়তন প্রসারণ গুণাঙ্কের অনুপাত α : β : γ = ______।",
            expectedBlankAnswers = listOf("1:2:3", "1 : 2 : 3", "১:২:৩"),
            modelAnswer = "1 : 2 : 3"
        ),
        IqBoardQuestion(
            id = "iq_ps_laq_3m_1",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.PHYSICAL_SCIENCE,
            chapter = "২. গ্যাসের আচরণ",
            marks = 3,
            prompt = "বড় প্রশ্ন (strictly ৩ নম্বর): আদর্শ গ্যাস সমীকরণ PV = nRT প্রতিষ্ঠা করো এবং R-এর সর্বজনীন গ্যাস ধ্রুবক একক লেখো।",
            modelAnswer = "বয়েল (V ∝ 1/P), চার্লস (V ∝ T) ও অ্যাভোগাড্রো সূত্র (V ∝ n) সমন্বয় করে V ∝ nT/P ⇒ PV = nRT। R-এর SI একক J·mol⁻¹·K⁻¹ (মান 8.314)।",
            keyTerms = listOf("বয়েল", "চার্লস", "অ্যাভোগাড্রো", "8.314", "mol")
        ),
        IqBoardQuestion(
            id = "iq_ps_laq_3m_2",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.PHYSICAL_SCIENCE,
            chapter = "৫. আলো",
            marks = 3,
            prompt = "বড় প্রশ্ন (strictly ৩ নম্বর): দীর্ঘদৃষ্টি (Hypermetropia) কী? কোন ধরনের লেন্স ব্যবহার করে এই ত্রুটি দূর করা হয় তা রশ্মিচিত্রসহ লেখো।",
            modelAnswer = "দূরের বস্তু স্পষ্ট দেখলেও কাছের বস্তু অস্পষ্ট দেখাকে দীর্ঘদৃষ্টি বলে (প্রতিবিম্ব রেটিনার পিছনে গঠিত হয়)। উপযুক্ত ফোকাস দূরত্বের উত্তল লেন্স (Convex lens) ব্যবহার করে সংশোধন করা হয়।",
            diagramTip = "রেটিনার পিছনে প্রতিবিম্ব এবং উত্তল লেন্স যোগ করার পর রেটিনায় প্রতিবিম্বের রশ্মিচিত্র দেখাবে।",
            keyTerms = listOf("রেটিনা", "উত্তল লেন্স", "দীর্ঘদৃষ্টি", "রশ্মিচিত্র")
        )
    )

    private fun lifeScienceQuestions(): List<IqBoardQuestion> = listOf(
        matchBlock(
            id = "iq_ls_match_1",
            subject = WbbseSubject.LIFE_SCIENCE,
            chapter = "১. জীবজগতে নিয়ন্ত্রণ ও সমন্বয়",
            prompt = "ক-স্তম্ভের হরমোনের সঙ্গে খ-স্তম্ভের সঠিক কাজের সম্পর্ক মেলাও (৪ নম্বর):",
            pairs = listOf(
                "অক্সিন (Auxin)" to "অগ্রস্থ প্রকটতা ও ট্রপিক চলন নিয়ন্ত্রণ",
                "ইনসুলিন (Insulin)" to "রক্তে গ্লুকোজের মাত্রা হ্রাস করা",
                "অ্যাড্রেনালিন" to "আপৎকালীন (Fight or Flight) পরিস্থিতি সামলানো",
                "সাইটোকাইনিন" to "পার্শ্বীয় মুকুলের বৃদ্ধি ও বার্ধক্য বিলম্ব"
            )
        ),
        matchBlock(
            id = "iq_ls_match_2",
            subject = WbbseSubject.LIFE_SCIENCE,
            chapter = "৫. পরিবেশ, তার সম্পদ এবং তাদের সংরক্ষণ",
            prompt = "ক-স্তম্ভের সংরক্ষিত বনাঞ্চলের সঙ্গে খ-স্তম্ভের প্রধান প্রাণীর নাম মেলাও (৪ নম্বর):",
            pairs = listOf(
                "জলদাপাড়া জাতীয় উদ্যান" to "একশৃঙ্গ গন্ডার",
                "সুন্দরবন বায়োস্ফিয়ার রিজার্ভ" to "রয়্যাল বেঙ্গল টাইগার",
                "গির জাতীয় উদ্যান" to "এশীয় সিংহ",
                "লোকটাক হ্রদ (মণিপুর)" to "সাঙ্গাই / থামিন হরিণ"
            )
        ),
        IqBoardQuestion(
            id = "iq_ls_tf_1",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.LIFE_SCIENCE,
            chapter = "২. জীবনের প্রবহমানতা",
            marks = 1,
            prompt = "মাইটোসিস কোষ বিভাজনকে ‘হ্রাস বিভাজন’ বলা হয় কারণ এতে ক্রোমোজোম সংখ্যা অর্ধেক হয় — সত্য না মিথ্যা?",
            correctBooleanAnswer = false,
            modelAnswer = "মিথ্যা। মায়োসিস (Meiosis) কোষ বিভাজনকে হ্রাস বিভাজন বলে; মাইটোসিস হলো সমবিভাজন।"
        ),
        IqBoardQuestion(
            id = "iq_ls_tf_2",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.LIFE_SCIENCE,
            chapter = "৩. বংশগতি এবং কয়েকটি সাধারণ জিনগত রোগ",
            marks = 1,
            prompt = "হিমোফিলিয়া ও বর্ণান্ধতা X-ক্রোমোজোম বাহিত প্রচ্ছন্ন জিনঘটিত বংশগত রোগ — সত্য না মিথ্যা?",
            correctBooleanAnswer = true,
            modelAnswer = "সত্য। উভয়ই X-লিঙ্কড প্রচ্ছন্ন জিনঘটিত রোগ; থ্যালাসেমিয়া অটোজোম বাহিত।"
        ),
        IqBoardQuestion(
            id = "iq_ls_blank_1",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.LIFE_SCIENCE,
            chapter = "১. জীবজগতে নিয়ন্ত্রণ ও সমন্বয়",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: মানুষের মস্তিষ্কের ভারসাম্য রক্ষাকারী প্রধান অংশ হলো ______।",
            expectedBlankAnswers = listOf("লঘুমস্তিষ্ক", "সেরিবেলাম", "Cerebellum"),
            modelAnswer = "লঘুমস্তিষ্ক (Cerebellum)"
        ),
        IqBoardQuestion(
            id = "iq_ls_blank_2",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.LIFE_SCIENCE,
            chapter = "৪. অভিব্যক্তি ও অভিযোজন",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: ‘যোগ্যতমের উদ্বর্তন’ (Survival of the Fittest) মতবাদটির প্রবক্তা হলেন ______।",
            expectedBlankAnswers = listOf("ডারউইন", "চার্লস ডারউইন", "Darwin"),
            modelAnswer = "চার্লস ডারউইন"
        ),
        IqBoardQuestion(
            id = "iq_ls_laq_5m_1",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.LIFE_SCIENCE,
            chapter = "১. জীবজগতে নিয়ন্ত্রণ ও সমন্বয়",
            marks = 5,
            prompt = "চিত্রাঙ্কন ও বর্ণনা (৫ নম্বর — ৩+২): একটি আদর্শ নিউরনের পরিচ্ছন্ন চিত্র অঙ্কন করে ডেন্ড্রন, কোষদেহ, অ্যাক্সন ও মায়েলিন সিথ চিহ্নিত করো এবং সিন্যাপসের কাজ লেখো।",
            modelAnswer = "চিত্র অঙ্কন (৩ নম্বর): স্পষ্ট কোষদেহ, নিসল দানা, ডেন্ড্রাইট, অ্যাক্সন, র‍্যানভিয়ারের পর্ব, মায়েলিন সিথ ও প্রান্তবুরুশ চিহ্নিত করা। কাজ (২ নম্বর): সিন্যাপস দুটি নিউরনের সংযোগস্থলে নিউরোট্রান্সমিটার (অ্যাসিটাইলকোলিন)-এর মাধ্যমে একমুখী স্নায়ুস্পন্দন পরিবহণ করে।",
            diagramTip = "ডানদিকে সমান্তরাল সরলরেখায় তীর ছাড়া ৪টি অংশ স্পষ্টভাবে চিহ্নিত করবে।",
            keyTerms = listOf("ডেন্ড্রন", "কোষদেহ", "অ্যাক্সন", "মায়েলিন", "সিন্যাপস")
        ),
        IqBoardQuestion(
            id = "iq_ls_laq_5m_2",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.LIFE_SCIENCE,
            chapter = "৩. বংশগতি এবং কয়েকটি সাধারণ জিনগত রোগ",
            marks = 5,
            prompt = "বড় প্রশ্ন (৫ নম্বর — ৩+২): মেন্ডেলের একসংকর জনন পরীক্ষাটি চেকারবোর্ডের সাহায্যে দেখাও এবং এর থেকে প্রাপ্ত প্রথম সূত্রটি বিবৃত করো।",
            modelAnswer = "বিশুদ্ধ লম্বা (TT) × বিশুদ্ধ বেঁটে (tt) -> F₁ জনু (Tt সংকর লম্বা) -> F₂ জনুতে ফিনোটাইপ অনুপাত 3:1 ও জিনোটাইপ অনুপাত 1:2:1 (চেকারবোর্ডসহ ৩ নম্বর) + পৃথকীভবন সূত্র (২ নম্বর)।",
            keyTerms = listOf("TT", "tt", "3:1", "1:2:1", "পৃথকীভবন")
        )
    )

    private fun historyQuestions(): List<IqBoardQuestion> = listOf(
        matchBlock(
            id = "iq_hist_match_1",
            subject = WbbseSubject.HISTORY,
            chapter = "২. সংস্কার: বৈশিষ্ট্য ও পর্যালোচনা",
            prompt = "ক-স্তম্ভের পত্রিকা/গ্রন্থের সঙ্গে খ-স্তম্ভের সম্পাদক/রচয়িতাকে মেলাও (৪ নম্বর):",
            pairs = listOf(
                "সোমপ্রকাশ" to "দ্বারকানাথ বিদ্যাভূষণ",
                "বামাবোধিনী" to "উমেশচন্দ্র দত্ত",
                "হুতুম প্যাঁচার নকশা" to "কালীপ্রসন্ন সিংহ",
                "নীলদর্পণ" to "দীনবন্ধু মিত্র"
            )
        ),
        matchBlock(
            id = "iq_hist_match_2",
            subject = WbbseSubject.HISTORY,
            chapter = "৩. প্রতিরোধ ও বিদ্রোহ: বৈশিষ্ট্য ও বিশ্লেষণ",
            prompt = "ক-স্তম্ভের বিদ্রোহের সঙ্গে খ-স্তম্ভের প্রধান নেতা মেলাও (৪ নম্বর):",
            pairs = listOf(
                "সাঁওতাল হুল (১৮৫৫)" to "সিধু ও কানহু",
                "মুন্ডা উলগুলান (১৮৯৯)" to "বিরসা মুন্ডা",
                "বারাসাত বিদ্রোহ" to "তিতুমীর (মির নিশার আলি)",
                "ফরাজি আন্দোলন" to "হাজি শরিয়তউল্লাহ"
            )
        ),
        IqBoardQuestion(
            id = "iq_hist_tf_1",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.HISTORY,
            chapter = "১. ইতিহাসের ধারণা",
            marks = 1,
            prompt = "‘ইন্দিরাকে লেখা জওহরলাল নেহরুর চিঠি’ বাংলায় অনুবাদ করেন মুন্সি প্রেমচাঁদ — সত্য না মিথ্যা?",
            correctBooleanAnswer = false,
            modelAnswer = "মিথ্যা। ‘Letters from a Father to His Daughter’ মূলত হিন্দিতে অনুবাদ করেন মুন্সি প্রেমচাঁদ; বাংলায় কল্যাণী দেবী প্রমুখ অনুবাদ করেন।"
        ),
        IqBoardQuestion(
            id = "iq_hist_tf_2",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.HISTORY,
            chapter = "৪. সংঘবদ্ধতার গোড়ার কথা",
            marks = 1,
            prompt = "গগনেন্দ্রনাথ ঠাকুর ‘ভারতমাতা’ চিত্রটি অঙ্কন করেছিলেন — সত্য না মিথ্যা?",
            correctBooleanAnswer = false,
            modelAnswer = "মিথ্যা। ‘ভারতমাতা’ চিত্রটি অবনীন্দ্রনাথ ঠাকুর (১৯০৫) অঙ্কন করেছিলেন; গগনেন্দ্রনাথ ব্যঙ্গচিত্র অঙ্কন করতেন।"
        ),
        IqBoardQuestion(
            id = "iq_hist_blank_1",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.HISTORY,
            chapter = "৩. প্রতিরোধ ও বিদ্রোহ: বৈশিষ্ট্য ও বিশ্লেষণ",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: প্রথম অরণ্য আইন পাস হয় ______ খ্রিস্টাব্দে।",
            expectedBlankAnswers = listOf("1865", "১৮৬৫"),
            modelAnswer = "১৮৬৫ (1865)"
        ),
        IqBoardQuestion(
            id = "iq_hist_blank_2",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.HISTORY,
            chapter = "৬. বিশ শতকের ভারতে কৃষক, শ্রমিক ও বামপন্থী আন্দোলন",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: ‘লাঙল যার জমি তার’ — এই স্লোগান তুলেছিল বঙ্গীয় প্রাদেশিক কৃষক সভা / ______ আন্দোলনে।",
            expectedBlankAnswers = listOf("তেভাগা", "Tebhaga"),
            modelAnswer = "তেভাগা আন্দোলন"
        ),
        IqBoardQuestion(
            id = "iq_hist_ar_1",
            number = 0,
            format = IqBoardQuestionFormat.ASSERTION_REASON,
            subject = WbbseSubject.HISTORY,
            chapter = "৪. সংঘবদ্ধতার গোড়ার কথা",
            marks = 1,
            assertionText = "বিবৃতি (A): ১৮৫৭ খ্রিস্টাব্দের মহাবিদ্রোহকে ভারতের শিক্ষিত বাঙালি সমাজের বৃহৎ অংশ সমর্থন করেনি।",
            prompt = "নিচের কোন ব্যাখ্যাটি (R) বিবৃতিটির জন্য সবচেয়ে সঠিক?",
            reasonOptions = listOf(
                "ব্যাখ্যা ১: শিক্ষিত বাঙালিরা সামন্ততান্ত্রিক রাজতন্ত্রের পুনঃপ্রতিষ্ঠার বদলে ব্রিটিশ শাসনে আধুনিক প্রগতি চেয়েছিলেন।",
                "ব্যাখ্যা ২: বাংলায় তখন কোনো ছাপাখানা বা সংবাদপত্র ছিল না।",
                "ব্যাখ্যা ৩: সিপাহীরা বাংলা ভাষায় কথা বলতে পারত না।"
            ),
            correctOptionIndex = 0,
            modelAnswer = "ব্যাখ্যা ১ সঠিক: মধ্যবিত্ত শিক্ষিত বাঙালিরা ব্রিটিশ শাসনের সংস্কারমূলক দিককে প্রগতিশীল মনে করতেন ও সামন্ততান্ত্রিক নেতৃত্বকে সমর্থন করেননি।"
        ),
        IqBoardQuestion(
            id = "iq_hist_ar_2",
            number = 0,
            format = IqBoardQuestionFormat.ASSERTION_REASON,
            subject = WbbseSubject.HISTORY,
            chapter = "৫. বিকল্প চিন্তা ও উদ্যোগ",
            marks = 1,
            assertionText = "বিবৃতি (A): রবীন্দ্রনাথ ঠাকুর প্রথাগত ঔপনিবেশিক শিক্ষাব্যবস্থার বিকল্প হিসেবে শান্তিনিকেতন ও বিশ্বভারতী প্রতিষ্ঠা করেন।",
            prompt = "নিচের কোন ব্যাখ্যাটি (R) সবচেয়ে উপযুক্ত?",
            reasonOptions = listOf(
                "ব্যাখ্যা ১: তিনি প্রকৃতি ও মানুষের নিবিড় সান্নিধ্যে আনন্দময় ও সৃষ্টিশীল শিক্ষা গড়ে তুলতে চেয়েছিলেন।",
                "ব্যাখ্যা ২: তিনি কেবল ইংরেজি বিজ্ঞান পড়ানো সম্পূর্ণ বন্ধ করতে চেয়েছিলেন।",
                "ব্যাখ্যা ৩: তিনি ব্রিটিশ সরকারের অনুদান ছাড়াই স্কুল তৈরি করতে চেয়েছিলেন।"
            ),
            correctOptionIndex = 0,
            modelAnswer = "ব্যাখ্যা ১ সঠিক: রবীন্দ্রনাথ প্রকৃতির কোলে মুক্ত ও সমন্বিত শিক্ষা-পরিবেশ (শান্তিনিকেতন আশ্রম) গড়তে চেয়েছিলেন।"
        ),
        IqBoardQuestion(
            id = "iq_hist_laq_ch1_4m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.HISTORY,
            chapter = "১. ইতিহাসের ধারণা",
            marks = 4,
            prompt = "বিশ্লেষণধর্মী প্রশ্ন (strictly ৪ নম্বর — অধ্যায় ১): আধুনিক ভারতের ইতিহাস রচনার উপাদান হিসেবে ‘জীবনের ঝরাপাতা’ এবং ‘ইন্দিরাকে লেখা জওহরলাল নেহরুর চিঠি’-র গুরুত্ব লেখো।",
            modelAnswer = "সরলাদেবী চৌধুরানীর ‘জীবনের ঝরাপাতা’ থেকে বঙ্গীয় সমাজ, স্বদেশি আন্দোলন ও ঠাকুরবাড়ির সংস্কৃতির পরিচয় মেলে; আর নেহরুর চিঠিতে বিশ্ব ইতিহাস ও বিজ্ঞানমনস্কতার দৃষ্টিভঙ্গি ফুটে উঠেছে।",
            keyTerms = listOf("সরলাদেবী", "জীবনের ঝরাপাতা", "নেহরু", "উপাদান")
        ),
        IqBoardQuestion(
            id = "iq_hist_laq_ch8_4m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.HISTORY,
            chapter = "৮. উত্তর-ঔপনিবেশিক ভারত (১৯৪৭–১৯৬৪)",
            marks = 4,
            prompt = "বিশ্লেষণধর্মী প্রশ্ন (strictly ৪ নম্বর — অধ্যায় ৮): দেশভাগের পরবর্তী সময়ে ভারতে উদ্বাস্তু সমস্যা কীভাবে দেখা দিয়েছিল ও সরকার কীভাবে তা সমাধানের চেষ্টা করে?",
            modelAnswer = "১৯৪৭-এর দেশভাগের ফলে পূর্ব বাংলা ও পশ্চিম পাঞ্জাব থেকে লক্ষ লক্ষ উদ্বাস্তু ভারতে আসে। ত্রাণশিবির, দণ্ডকারণ্য প্রকল্প ও পুনর্বাসন ব্যবস্থার মাধ্যমে ভারত সরকার এই সংকট মোকাবিলা করে।",
            keyTerms = listOf("১৯৪৭", "উদ্বাস্তু", "দণ্ডকারণ্য", "পুনর্বাসন")
        ),
        IqBoardQuestion(
            id = "iq_hist_laq_4m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.HISTORY,
            chapter = "৪. সংঘবদ্ধতার গোড়ার কথা",
            marks = 4,
            prompt = "বিশ্লেষণধর্মী প্রশ্ন (strictly ৪ নম্বর): মহারানির ঘোষণাপত্রের (১৮৫৮) মূল উদ্দেশ্য ও ঐতিহাসিক তাৎপর্য লেখো।",
            modelAnswer = "১৮৫৮ সালের ১ নভেম্বর লর্ড ক্যানিং এলাহাবাদে মহারানি ভিক্টোরিয়ার ঘোষণাপত্র পাঠ করেন। ইস্ট ইন্ডিয়া কোম্পানির শাসনের অবসান, দেশীয় রাজ্য স্বত্ববিলোপ নীতি বাতিল, ধর্মীয় নিরপেক্ষতা ও যোগ্যতা অনুযায়ী চাকরির প্রতিশ্রুতি ছিল মূল উদ্দেশ্য; তবে বাস্তবে প্রতিশ্রুতি পুরোপুরি রক্ষিত হয়নি।",
            keyTerms = listOf("১৮৫৮", "ক্যানিং", "এলাহাবাদ", "স্বত্ববিলোপ", "কোম্পানি")
        ),
        IqBoardQuestion(
            id = "iq_hist_laq_8m_ch3",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.HISTORY,
            chapter = "৩. প্রতিরোধ ও বিদ্রোহ: বৈশিষ্ট্য ও বিশ্লেষণ",
            marks = 8,
            prompt = "রচনাধর্মী বড় প্রশ্ন (strictly ৮ নম্বর — অধ্যায় ৩): নীল বিদ্রোহ (১৮৫৯–৬০)-এর কারণ, বিস্তৃতি ও গুরুত্ব আলোচনা করো এবং এই বিদ্রোহে হরিশ্চন্দ্র মুখোপাধ্যায় ও দীনবন্ধু মিত্রের ভূমিকা লেখো।",
            modelAnswer = "ভূমিকা -> কারণ (নীলকর সাহেবদের অত্যাচার, দাদন প্রথা, পঞ্চম আইন ও আদালতের পক্ষপাত) -> নেতৃত্ব (দিগম্বর বিশ্বাস ও বিষ্ণুচরণ বিশ্বাস — চৌগাছা, নদীয়া) -> শিক্ষিত সমাজের সমর্থন (হিন্দু প্যাট্রিয়ট পত্রিকায় হরিশ্চন্দ্র ও নীলদর্পণ নাটকে দীনবন্ধু মিত্র) -> ফলাফল ও গুরুত্ব (১৮৬০ নীল কমিশন, ঐক্যবদ্ধ গণপ্রতিরোধের জয়) -> উপসংহার।",
            keyTerms = listOf("১৮৫৯", "দাদন", "দিগম্বর", "বিষ্ণুচরণ", "হরিশ্চন্দ্র", "নীলদর্পণ", "নীল কমিশন")
        ),
        IqBoardQuestion(
            id = "iq_hist_laq_8m_ch2",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.HISTORY,
            chapter = "২. সংস্কার: বৈশিষ্ট্য ও পর্যালোচনা",
            marks = 8,
            prompt = "রচনাধর্মী বড় প্রশ্ন (strictly ৮ নম্বর — অধ্যায় ২): উনিশ শতকের বাংলার নবজাগরণ ও সমাজ সংস্কার আন্দোলনে ঈশ্বরচন্দ্র বিদ্যাসাগর এবং স্বামী বিবেকানন্দের অবদান আলোচনা করো।",
            modelAnswer = "ভূমিকা -> বিদ্যাসাগরের বিধবাবিবাহ আইন (১৮৫৬), নারীশিক্ষা ও বর্ণপরিচয় -> রামমোহন/ডিরোজিওর প্রেক্ষাপট -> স্বামী বিবেকানন্দের নব্য বেদান্ত, মানবসেবা ও জাতপাত বিরোধী বক্তব্য -> সীমাবদ্ধতা ও মূল্যায়ন -> উপসংহার।",
            keyTerms = listOf("বিদ্যাসাগর", "১৮৫৬", "বিবেকানন্দ", "নব্য বেদান্ত", "নারীশিক্ষা")
        )
    )

    private fun geographyQuestions(): List<IqBoardQuestion> = listOf(
        matchBlock(
            id = "iq_geo_match_1",
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "১. বহির্জাত প্রক্রিয়া ও তাদের দ্বারা সৃষ্ট ভূমিরূপ",
            prompt = "ক-স্তম্ভের ভূমিরূপের সঙ্গে খ-স্তম্ভের সৃষ্টিকারী প্রাকৃতিক শক্তিকে মেলাও (৪ নম্বর):",
            pairs = listOf(
                "অশ্বক্ষুরাকৃতি হ্রদ" to "নদীর মধ্য ও নিম্নগতি সঞ্চয়কার্য",
                "মোনাদিনক / ইনসেলবার্জ" to "ক্ষয়চক্র বা বায়ুর ক্ষয়কার্যে গঠিত টিলা",
                "গ্রাবরেখা (Moraine)" to "হিমবাহের সঞ্চয়কার্য",
                "বার্খান" to "বায়ুর সঞ্চয়কার্যে অর্ধচন্দ্রাকৃতি বালিয়াড়ি"
            )
        ),
        matchBlock(
            id = "iq_geo_match_2",
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "৫. ভারত (প্রাকৃতিক ও অর্থনৈতিক পরিবেশ)",
            prompt = "ক-স্তম্ভের অঞ্চল/শিল্পের সঙ্গে খ-স্তম্ভের সঠিক উপাধি মেলাও (৪ নম্বর):",
            pairs = listOf(
                "আহমেদাবাদ" to "ভারতের ম্যাঞ্চেস্টার",
                "চেন্নাই / মাদ্রাজ" to "দক্ষিণ ভারতের ডেট্রয়েট (মোটরগাড়ি শিল্প)",
                "দুর্গাপুর" to "ভারতের রূঢ় (Ruhr)",
                "সুন্দরবন ব-দ্বীপ" to "ভারতের বৃহত্তম ম্যানগ্রোভ অরণ্য"
            )
        ),
        IqBoardQuestion(
            id = "iq_geo_tf_1",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "২. বায়ুমণ্ডল",
            marks = 1,
            prompt = "ট্রপোস্ফিয়ার স্তরে উচ্চতা বৃদ্ধির সঙ্গে সঙ্গে উষ্ণতা বাড়তে থাকে — শুদ্ধ না অশুদ্ধ?",
            correctBooleanAnswer = false,
            modelAnswer = "অশুদ্ধ। ট্রপোস্ফিয়ার স্তরে উচ্চতা বৃদ্ধির সাথে প্রতি ১০০০ মিটারে প্রায় ৬.৪°C হারে উষ্ণতা কমে (Lapse Rate)।"
        ),
        IqBoardQuestion(
            id = "iq_geo_tf_2",
            number = 0,
            format = IqBoardQuestionFormat.TRUE_FALSE,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "৫. ভারত (প্রাকৃতিক ও অর্থনৈতিক পরিবেশ)",
            marks = 1,
            prompt = "কচ্ছের রণ অঞ্চলে লুনি নদী পতিত হওয়ার পর অবলুপ্ত হয়ে যাওয়ায় এটি ভারতের প্রধান অন্তর্বাহিনী নদী — শুদ্ধ না অশুদ্ধ?",
            correctBooleanAnswer = true,
            modelAnswer = "শুদ্ধ। লুনি নদী স্থলভাগের মধ্যেই (কচ্ছের রণ) মিলিত হয়।"
        ),
        IqBoardQuestion(
            id = "iq_geo_blank_1",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "৩. বারিমণ্ডল",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: মুখ্য ও গৌণ জোয়ারের মধ্যে সময়ের ব্যবধান প্রায় ______ ঘণ্টা ২৬ মিনিট।",
            expectedBlankAnswers = listOf("12", "১২"),
            modelAnswer = "১২ ঘণ্টা ২৬ মিনিট"
        ),
        IqBoardQuestion(
            id = "iq_geo_blank_2",
            number = 0,
            format = IqBoardQuestionFormat.FILL_IN_BLANK,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "৬. উপগ্রহ চিত্র ও ভূবৈচিত্র্যসূচক মানচিত্র",
            marks = 1,
            prompt = "শূন্যস্থান পূরণ করো: টপোশিটে স্থায়ী জনবসতি ______ রঙের প্রতীকে এবং কৃষিজমি হলুদ রঙে দেখানো হয়।",
            expectedBlankAnswers = listOf("লাল", "Red"),
            modelAnswer = "লাল (জনবসতি)"
        ),
        IqBoardQuestion(
            id = "iq_geo_laq_ch1_3m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "১. বহির্জাত প্রক্রিয়া ও তাদের দ্বারা সৃষ্ট ভূমিরূপ",
            marks = 3,
            prompt = "ব্যাখ্যামূলক প্রশ্ন (strictly ৩ নম্বর — অধ্যায় ১): বার্খান ও সিফ বালিয়াড়ির মধ্যে তিনটি প্রধান পার্থক্য ছক আকারে লেখো।",
            modelAnswer = "১. আকার: বার্খান অর্ধচন্দ্রাকৃতি, সিফ দীর্ঘ ছুরির ফলার মতো। ২. বায়ুর দিক: বার্খান বায়ুর সাথে আড়াআড়ি, সিফ বায়ুর সমান্তরালে গঠিত। ৩. শিং: বার্খানে দুটি শিং অগ্রবর্তী, সিফে একটি বাহু লম্বা হয়।",
            diagramTip = "পাশে ছোট বার্খান ও সিফ বালিয়াড়ির পেন্সিল স্কেচ দেখাবে।",
            keyTerms = listOf("অর্ধচন্দ্রাকৃতি", "আড়াআড়ি", "সমান্তরালে", "শিং")
        ),
        IqBoardQuestion(
            id = "iq_geo_laq_ch2_3m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "২. বায়ুমণ্ডল",
            marks = 3,
            prompt = "ব্যাখ্যামূলক প্রশ্ন (strictly ৩ নম্বর — অধ্যায় ২): স্থলবায়ু ও সমুদ্রবায়ুর মধ্যে তিনটি প্রধান পার্থক্য চিত্রসহ লেখো।",
            modelAnswer = "১. সময়: সমুদ্রবায়ু দিনে ও স্থলবায়ু রাতে প্রবাহিত হয়। ২. দিক: সমুদ্রবায়ু সমুদ্র থেকে স্থলে, স্থলবায়ু স্থল থেকে সমুদ্রে বয়। ৩. প্রভাব: সমুদ্রবায়ু উপকূলকে শীতল রাখে, স্থলবায়ু ভোরের দিকে সর্বাধিক শক্তিশালী হয়।",
            diagramTip = "দিন ও রাতের চাপ-তাপের ছোট তীরচিহ্নসহ স্কেচ এঁকে দেবে।",
            keyTerms = listOf("দিনে", "রাতে", "উচ্চচাপ", "নিম্নচাপ")
        ),
        IqBoardQuestion(
            id = "iq_geo_laq_ch3_3m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "৩. বারিমণ্ডল",
            marks = 3,
            prompt = "ব্যাখ্যামূলক প্রশ্ন (strictly ৩ নম্বর — অধ্যায় ৩): শৈবাল সাগর (Sargasso Sea) ও মগ্নচড়া কীভাবে সমুদ্রস্রোতের প্রভাবে সৃষ্টি হয় এবং মৎস্য চাষে সাহায্য করে?",
            modelAnswer = "উত্তর আটলান্টিক স্রোতের চক্রাকার প্রবাহের মাঝে শান্ত জলভাগই শৈবাল সাগর; আর শীতল ও উষ্ণ স্রোতের মিলনস্থলে হিমশৈল গলে নুড়ি-পলি জমে গ্র্যান্ড ব্যাংকের মতো মগ্নচড়া তৈরি হয়, যা প্ল্যাঙ্কটন ও মৎস্য চাষের আদর্শ ক্ষেত্র।",
            keyTerms = listOf("আটলান্টিক", "প্ল্যাঙ্কটন", "গ্র্যান্ড ব্যাংক", "মগ্নচড়া")
        ),
        IqBoardQuestion(
            id = "iq_geo_laq_ch4_3m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "৪. বর্জ্য ব্যবস্থাপনা",
            marks = 3,
            prompt = "ব্যাখ্যামূলক প্রশ্ন (strictly ৩ নম্বর — অধ্যায় ৪): বর্জ্য ব্যবস্থাপনায় 4R নীতি (Reduce, Reuse, Recycle, Refuse)-এর গুরুত্ব উদাহরণসহ ব্যাখ্যা করো।",
            modelAnswer = "Reduce (বর্জ্য উৎপাদন কমানো), Reuse (পুরনো জিনিস পুনর্ব্যবহার), Recycle (কাগজ/প্লাস্টিক/ধাতু পুনর্নবীকরণ) ও Refuse (একবার ব্যবহৃত প্লাস্টিক বর্জন) — এই চার নীতিতে পরিবেশ দূষণ ও ভাগাড়ের চাপ হ্রাস পায়।",
            keyTerms = listOf("Reduce", "Reuse", "Recycle", "প্লাস্টিক")
        ),
        IqBoardQuestion(
            id = "iq_geo_laq_ch6_3m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "৬. উপগ্রহ চিত্র ও ভূবৈচিত্র্যসূচক মানচিত্র",
            marks = 3,
            prompt = "ব্যাখ্যামূলক প্রশ্ন (strictly ৩ নম্বর — অধ্যায় ৬): ভূবৈচিত্র্যসূচক মানচিত্র (Topographical Map) ও উপগ্রহ চিত্র (Satellite Imagery)-এর মধ্যে তিনটি পার্থক্য লেখো।",
            modelAnswer = "১. মাধ্যম: টপোশিট প্রথাগত জরিপ ও প্রচলিত প্রতীকে তৈরি, উপগ্রহ চিত্র কৃত্রিম উপগ্রহের সেন্সর-নির্ভর। ২. রঙ: টপোশিটে প্রকৃত বা প্রচলিত রঙ, উপগ্রহ চিত্রে FCC (False Colour Composite) ব্যবহৃত হয়। ৩. পরিবর্তন: উপগ্রহ চিত্র দ্রুত ও পুনরাবৃত্তিমূলক তথ্য দেয়।",
            keyTerms = listOf("টপোশিট", "উপগ্রহ", "FCC", "সেন্সর")
        ),
        IqBoardQuestion(
            id = "iq_geo_laq_ch1_5m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "১. বহির্জাত প্রক্রিয়া ও তাদের দ্বারা সৃষ্ট ভূমিরূপ",
            marks = 5,
            prompt = "রচনাধর্মী বড় প্রশ্ন (strictly ৫ নম্বর — অধ্যায় ১): হিমবাহের ক্ষয়কার্যের ফলে সৃষ্ট তিনটি প্রধান ভূমিরূপ (করি বা সার্ক, এরিটি ও ইউ-আকৃতির উপত্যকা) চিত্রসহ বর্ণনা করো।",
            modelAnswer = "ভূমিকা -> ১. করি বা সার্ক (আরামকেদারার মতো গহ্বর) -> ২. এরিটি বা হিমশিরা ও পিরামিড চূড়া (ম্যাটারহর্ন) -> ৩. ইউ (U) আকৃতির উপত্যকা ও ঝুলন্ত উপত্যকা -> স্পষ্ট পেন্সিল স্কেচ-ডায়াগ্রাম।",
            diagramTip = "করি, এরিটি এবং U-উপত্যকার পরিষ্কার পেন্সিল স্কেচ এঁকে অংশ চিহ্নিত করবে।",
            keyTerms = listOf("করি", "সার্ক", "এরিটি", "ইউ-আকৃতি", "হিমবাহ")
        ),
        IqBoardQuestion(
            id = "iq_geo_laq_ch5_5m",
            number = 0,
            format = IqBoardQuestionFormat.LAQ,
            subject = WbbseSubject.GEOGRAPHY,
            chapter = "৫. ভারত (প্রাকৃতিক ও অর্থনৈতিক পরিবেশ)",
            marks = 5,
            prompt = "রচনাধর্মী বড় প্রশ্ন (strictly ৫ নম্বর — অধ্যায় ৫): ভারতের চা বা কার্পাস চাষের অনুকূল প্রাকৃতিক পরিবেশ (উষ্ণতা, বৃষ্টিপাত, মৃত্তিকা ও ভূমিরূপ) আলোচনা করো।",
            modelAnswer = "কার্পাস: উষ্ণতা ২০°-৩০°C, বৃষ্টি ৫০-১০০ সেমি (তুষারমুক্ত ২১০ দিন), কৃষ্ণ মৃত্তিকা (রেগুর) ও সমতল/উচ্চভূমি। (অথবা চা: ২০°-৩০°C, ১৫০-২৫০ সেমি বৃষ্টি, পাহাড়ি ঢাল, অম্লীয় পটাসযুক্ত মৃত্তিকা ও ছায়াপ্রদানকারী বৃক্ষ)। ম্যাপ বা স্কেচ সহ লিখলে পূর্ণ ৫ নম্বর।",
            diagramTip = "অসম-দার্জিলিং বা দাক্ষিণাত্য রেগুর অঞ্চলের ছোট স্কেচ দেবে।",
            keyTerms = listOf("উষ্ণতা", "বৃষ্টিপাত", "মৃত্তিকা", "রেগুর", "ঢাল")
        )
    )
}
