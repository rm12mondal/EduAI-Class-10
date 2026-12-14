package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Single master catalog of ALL 16 official WBBSE Madhyamik Class 10 exam subjects & scoring sections,
 * shared across Subjects, 100/100 Master Hub, Online Exam Studio, Brahmastra,
 * Topper Set 1, Twisted Challenge, 15-Minute Topper Capsule, and Rapid Fire.
 */
enum class WbbseExamCategory(
    val id: String,
    val orderNumber: Int,
    val titleBn: String,
    val shortPillBn: String,
    val englishName: String,
    val linkedSubject: WbbseSubject,
    val secondarySubject: WbbseSubject? = null,
    val accentColor: Color,
    val icon: ImageVector,
    val defaultLaqMarks: Int,
    val allowedLaqMarks: List<Int>,
    val defaultSaqMarks: Int,
    val allowedSaqMarks: List<Int>,
    val marksSummaryBn: String,
    val focusHintBn: String,
    val blueprintSummaryBn: String,
    val aiPromptScopeRule: String
) {
    BENGALI_LITERATURE(
        id = "cat_bengali_literature",
        orderNumber = 1,
        titleBn = "বাংলা (গদ্য ও পদ্য — সাহিত্য সঞ্চয়ন)",
        shortPillBn = "বাংলা গদ্য ও পদ্য",
        englishName = "Bengali Prose & Poetry (Sahitya Sanchayan)",
        linkedSubject = WbbseSubject.BENGALI,
        accentColor = Color(0xFFC0392B),
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        defaultLaqMarks = 5,
        allowedLaqMarks = listOf(5),
        defaultSaqMarks = 3,
        allowedSaqMarks = listOf(1, 3),
        marksSummaryBn = "MCQ ১ • VSAQ ১ • ব্যাখ্যা ৩ • বড় প্রশ্ন ৫",
        focusHintBn = "জ্ঞানচক্ষু, বহুরূপী, পথের দাবী, অদল-বদল, নদীর বিদ্রোহ ও কবিতা (শিবাজী উৎসব [2028 সিলেবাস] সহ)",
        blueprintSummaryBn = "গদ্য ও পদ্য থেকে MCQ (১), VSAQ (১), ব্যাখ্যামূলক (৩) ও রচনাধর্মী (৫ নম্বর) • [2028 সিলেবাস: শিবাজী উৎসব সহ]",
        aiPromptScopeRule = "WBBSE Class 10 Sahitya Sanchayan Prose & Poetry ONLY (জ্ঞানচক্ষু, বহুরূপী, পথের দাবী, অদল-বদল, নদীর বিদ্রোহ, অসুখী একজন, আয় আরো বেঁধে বেঁধে থাকি, আফ্রিকা, শিবাজী উৎসব [2028 Syllabus], অভিষেক, প্রলয়োল্লাস, সিন্ধুতীরে, অস্ত্রের বিরুদ্ধে গান). Marks: MCQ=1, SAQ=1 or 3, LAQ=5."
    ),
    BENGALI_PRABANDHA(
        id = "cat_bengali_prabandha",
        orderNumber = 2,
        titleBn = "বাংলা প্রবন্ধ (কালি কলম ও বিজ্ঞান)",
        shortPillBn = "বাংলা প্রবন্ধ",
        englishName = "Bengali Essays (Kali Kalam & Bigyan)",
        linkedSubject = WbbseSubject.BENGALI,
        accentColor = Color(0xFFA93226),
        icon = Icons.Rounded.MenuBook,
        defaultLaqMarks = 5,
        allowedLaqMarks = listOf(5),
        defaultSaqMarks = 1,
        allowedSaqMarks = listOf(1, 3),
        marksSummaryBn = "MCQ ১ • VSAQ ১ • প্রবন্ধ বড় প্রশ্ন ৫",
        focusHintBn = "শ্রীপান্থ-র ‘হারিয়ে যাওয়া কালি কলম’ ও রাজশেখর বসুর ‘বাংলা ভাষায় বিজ্ঞান’ (১ ও ৫ নম্বর)",
        blueprintSummaryBn = "হারিয়ে যাওয়া কালি কলম এবং বাংলা ভাষায় বিজ্ঞান প্রবন্ধ — MCQ (১), SAQ (১) ও ৫ নম্বরের রচনাধর্মী",
        aiPromptScopeRule = "WBBSE Class 10 Bengali Essays ONLY: 'হারিয়ে যাওয়া কালি কলম' (শ্রীপান্থ) & 'বাংলা ভাষায় বিজ্ঞান' (রাজশেখর বসু). Marks: MCQ=1, SAQ=1 or 3, Broad LAQ=strictly 5."
    ),
    BENGALI_SIRAJ(
        id = "cat_bengali_siraj",
        orderNumber = 3,
        titleBn = "নাটক: মেবার পতন [2028 সিলেবাস] ও সিরাজদ্দৌলা (৪ নম্বর)",
        shortPillBn = "নাটক: মেবার পতন (৪)",
        englishName = "Bengali Drama: Mebar Patan [2028] & Siraj-ud-Daulah (4 Marks)",
        linkedSubject = WbbseSubject.BENGALI,
        accentColor = Color(0xFF922B21),
        icon = Icons.Rounded.TheaterComedy,
        defaultLaqMarks = 4,
        allowedLaqMarks = listOf(4),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2, 3),
        marksSummaryBn = "নাটক LAQ strictly ৪ নম্বর • MCQ/SAQ ১-২",
        focusHintBn = "দ্বিজেন্দ্রলাল রায়ের ‘মেবার পতন’ [2028 সিলেবাস] ও ‘সিরাজদ্দৌলা’ — চরিত্র ও তাৎপর্য (strictly ৪ নম্বর)",
        blueprintSummaryBn = "নাটক ‘মেবার পতন’ [2028 সিলেবাস] ও ‘সিরাজদ্দৌলা’ থেকে বোর্ড ব্লুপ্রিন্ট অনুযায়ী ঠিক ৪ নম্বরের বিশ্লেষণধর্মী প্রশ্ন (১২৫ শব্দ)",
        aiPromptScopeRule = "WBBSE Class 10 Bengali Drama: 'মেবার পতন' by দ্বিজেন্দ্রলাল রায় [2028 Syllabus] (অমরসিংহ, সত্যবতী, কল্যাণী, গোবিন্দসিংহ, মানসিংহ, মহাবৎ খাঁ) & 'সিরাজদ্দৌলা' by শচীন্দ্রনাথ সেনগুপ্ত. Broad/Analytical LAQ MUST strictly carry 4 marks (NEVER 5 or 8)."
    ),
    BENGALI_KONI(
        id = "cat_bengali_koni",
        orderNumber = 4,
        titleBn = "সহায়ক পাঠ: কোনি (৫ নম্বর)",
        shortPillBn = "কোনি (৫ নম্বর)",
        englishName = "Supplementary Reader: Koni (5 Marks)",
        linkedSubject = WbbseSubject.BENGALI,
        accentColor = Color(0xFFD35400),
        icon = Icons.Rounded.AutoStories,
        defaultLaqMarks = 5,
        allowedLaqMarks = listOf(5),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2, 3),
        marksSummaryBn = "কোনি বড় প্রশ্ন ৫×২ = ১০ নম্বর",
        focusHintBn = "মতি নন্দীর ‘কোনি’ — ক্ষিতীশ সিংহ, কোনি, জুপিটার ক্লাব ও ‘ফাইট কোনি, ফাইট’ (strictly ৫ নম্বর)",
        blueprintSummaryBn = "সহায়ক পাঠ ‘কোনি’ থেকে ৫×২ = ১০ নম্বরের বোর্ড-স্ট্যান্ডার্ড চরিত্র ও ঘটনা বিশ্লেষণ (১৫০ শব্দ)",
        aiPromptScopeRule = "WBBSE Class 10 Supplementary Reader 'কোনি' by মতি নন্দী ONLY (ক্ষিতীশ সিংহ, কনকচাঁপা পাল/কোনি, লীলাবতী, হরিচরণ, বিষ্টু ধর, মাদ্রাজ ন্যাশনাল চ্যাম্পিয়নশিপ). LAQ marks MUST strictly be 5."
    ),
    BENGALI_GRAMMAR(
        id = "cat_bengali_grammar",
        orderNumber = 5,
        titleBn = "বাংলা ব্যাকরণ (কারক, সমাস, বাক্য, বাচ্য)",
        shortPillBn = "বাংলা ব্যাকরণ",
        englishName = "Bengali Grammar (16 Marks)",
        linkedSubject = WbbseSubject.BENGALI,
        accentColor = Color(0xFFB03A2E),
        icon = Icons.Rounded.Spellcheck,
        defaultLaqMarks = 2,
        allowedLaqMarks = listOf(1, 2, 3),
        defaultSaqMarks = 1,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "কারক (৪) • সমাস (৪) • বাক্য (৪) • বাচ্য (৪) = ১৬",
        focusHintBn = "কারক-অকারক ও বিভক্তি, সমাস ও ব্যাসবাক্য, সরল-জটিল-যৌগিক বাক্য ও বাচ্য পরিবর্তন",
        blueprintSummaryBn = "কারক ও অকারক সম্পর্ক (৪) • সমাস (৪) • বাক্য পরিবর্তন (৪) • বাচ্য পরিবর্তন (৪) — মোট ১৬ নম্বর",
        aiPromptScopeRule = "WBBSE Class 10 Bengali Grammar ONLY: কারক ও অকারক সম্পর্ক, সমাস ও ব্যাসবাক্য, বাক্য পরিবর্তন (সরল/জটিল/যৌগিক/অর্থগত), বাচ্য পরিবর্তন (কর্তৃ/কর্ম/ভাব/কর্মকর্তৃ). Marks=1 or 2 (or 3 for multi-part grammar sets)."
    ),
    BENGALI_BONGANUBAD(
        id = "cat_bengali_bonganubad",
        orderNumber = 6,
        titleBn = "বঙ্গানুবাদ (৪ নম্বর)",
        shortPillBn = "বঙ্গানুবাদ (৪)",
        englishName = "English-to-Bengali Translation (4 Marks)",
        linkedSubject = WbbseSubject.BENGALI,
        accentColor = Color(0xFF7B241C),
        icon = Icons.Rounded.Translate,
        defaultLaqMarks = 4,
        allowedLaqMarks = listOf(4),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "বঙ্গানুবাদ strictly ৪ নম্বর",
        focusHintBn = "ইংরেজি ৪টি গদ্যাংশ বাক্যের প্রাঞ্জল ও ভাবানুগ বাংলা অনুবাদ (strictly ৪ নম্বর)",
        blueprintSummaryBn = "ইংরেজি অনুচ্ছেদ থেকে ঠিক ৪ নম্বরের প্রাঞ্জল বাংলা অনুবাদ (প্রতি বাক্যে ১ নম্বর, ভাবানুবাদ কৌশল)",
        aiPromptScopeRule = "WBBSE Class 10 Madhyamik Bonganubad (English-to-Bengali 4-sentence passage translation) ONLY. Every LAQ/Translation passage MUST strictly carry 4 marks (4 sentences × 1 mark = 4)."
    ),
    BENGALI_WRITING(
        id = "cat_bengali_writing",
        orderNumber = 7,
        titleBn = "সংলাপ, প্রতিবেদন ও প্রবন্ধ রচনা (৫ ও ১০ নম্বর)",
        shortPillBn = "সংলাপ-প্রতিবেদন-প্রবন্ধ",
        englishName = "Bengali Dialogue, Report (5m) & Essay (10m)",
        linkedSubject = WbbseSubject.BENGALI,
        accentColor = Color(0xFF880E4F),
        icon = Icons.Rounded.EditNote,
        defaultLaqMarks = 10,
        allowedLaqMarks = listOf(5, 10),
        defaultSaqMarks = 5,
        allowedSaqMarks = listOf(2, 5),
        marksSummaryBn = "সংলাপ/প্রতিবেদন ৫ • প্রবন্ধ রচনা ১০",
        focusHintBn = "কাল্পনিক সংলাপ বা প্রতিবেদন (৫ নম্বর) এবং প্রবন্ধ রচনা (৪০০ শব্দ — strictly ১০ নম্বর)",
        blueprintSummaryBn = "কাল্পনিক সংলাপ বা সংবাদ প্রতিবেদন (৫ নম্বর, ১৫০ শব্দ) এবং ৪টি বিকল্প থেকে প্রবন্ধ রচনা (১০ নম্বর, ৪০০ শব্দ)",
        aiPromptScopeRule = "WBBSE Class 10 Bengali Composition ONLY: কাল্পনিক সংলাপ (5m), প্রতিবেদন রচনা (5m), and প্রবন্ধ রচনা (strictly 10m, ~400 words). Enforce 5 marks for সংলাপ/প্রতিবেদন and 10 marks for প্রবন্ধ রচনা."
    ),
    ENGLISH_SEEN(
        id = "cat_english_seen",
        orderNumber = 8,
        titleBn = "ইংরেজি Seen ('Bliss' Prose & Poetry)",
        shortPillBn = "ইংরেজি Seen",
        englishName = "English Seen ('Bliss' Prose & Poetry)",
        linkedSubject = WbbseSubject.ENGLISH,
        accentColor = Color(0xFF1F618D),
        icon = Icons.Rounded.MenuBook,
        defaultLaqMarks = 2,
        allowedLaqMarks = listOf(2, 4),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "Seen (২০ নম্বর): MCQ ১ • T/F ১ • SAQ ২",
        focusHintBn = "Father's Help, Fable, Passing Away of Bapu, My Own True Family, Runaway Kite, Sea Fever, How I Taught My Grandmother to Read, Where the Mind is Without Fear",
        blueprintSummaryBn = "'Bliss' Prose (12m) & Poetry (8m) [Madhyamik 2028]: MCQ (1m), Complete Sentences/T-F (1m), Short Answer Questions (2m)",
        aiPromptScopeRule = "WBBSE Class 10 'Bliss' Seen Prose & Poetry ONLY (Father's Help, Fable, Passing Away of Bapu, My Own True Family, Our Runaway Kite, Sea Fever, How I Taught My Grandmother to Read by Sudha Murty, Where the Mind is Without Fear by Rabindranath Tagore). Marks: MCQ=1, T/F & Sentence Completion=1, Wh-SAQ=2."
    ),
    ENGLISH_UNSEEN(
        id = "cat_english_unseen",
        orderNumber = 9,
        titleBn = "ইংরেজি Unseen (True/False + Supporting Statement সহ)",
        shortPillBn = "ইংরেজি Unseen",
        englishName = "English Unseen (T/F + Supporting Statement)",
        linkedSubject = WbbseSubject.ENGLISH,
        accentColor = Color(0xFF2874A6),
        icon = Icons.Rounded.AutoStories,
        defaultLaqMarks = 2,
        allowedLaqMarks = listOf(2, 4),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "Unseen (২০): MCQ ৬ • T/F+SS ২×৩=৬ • Wh-Q ২×৪=৮",
        focusHintBn = "Unseen Passage Solving — True/False + exact Supporting Statement (2m) এবং ২ নম্বরের Wh-Question",
        blueprintSummaryBn = "Unseen Report/Passage থেকে MCQ (1×6=6), True/False + Supporting Statement (2×3=6) ও Wh-SAQ (2×4=8)",
        aiPromptScopeRule = "WBBSE Class 10 English Unseen Comprehension ONLY: Always include a crisp newspaper/factual Unseen Passage excerpt in the questionText, then test MCQ (1m), True/False WITH Supporting Statement (2m: 1m T/F + 1m quote), or Wh-SAQ (2m)."
    ),
    ENGLISH_GRAMMAR(
        id = "cat_english_grammar",
        orderNumber = 10,
        titleBn = "English Grammar (Tense, Voice, Narration, Phrasal Verbs, Joining)",
        shortPillBn = "English Grammar",
        englishName = "English Grammar (12 Marks Core)",
        linkedSubject = WbbseSubject.ENGLISH,
        accentColor = Color(0xFF1A5276),
        icon = Icons.Rounded.Spellcheck,
        defaultLaqMarks = 3,
        allowedLaqMarks = listOf(1, 2, 3),
        defaultSaqMarks = 1,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "Tense/Articles (৬) • Do as Directed (৩) • Phrasal Verbs (৩)",
        focusHintBn = "Proper Form of Verbs/Tense, Articles & Prepositions, Voice, Narration, Joining & Phrasal Verbs",
        blueprintSummaryBn = "Verb Tense (3) + Articles & Prepositions (3) + Voice/Narration/Joining (3) + Phrasal Verbs (3) — ১/২/৩ নম্বরের সেট",
        aiPromptScopeRule = "WBBSE Class 10 English Grammar ONLY: Proper Verb/Tense, Articles & Prepositions, Voice Change, Narration Change, Phrasal Verbs (Group Verbs), Joining/Splitting & Degree/Transformation (1m each or 3m combined Do-as-Directed)."
    ),
    ENGLISH_VOCABULARY(
        id = "cat_english_vocabulary",
        orderNumber = 11,
        titleBn = "English Vocabulary (Unseen থেকে সমার্থক শব্দ — ৮ নম্বর)",
        shortPillBn = "English Vocabulary (৮)",
        englishName = "English Vocabulary from Unseen (8 Marks)",
        linkedSubject = WbbseSubject.ENGLISH,
        accentColor = Color(0xFF154360),
        icon = Icons.Rounded.Quiz,
        defaultLaqMarks = 8,
        allowedLaqMarks = listOf(2, 8),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(2),
        marksSummaryBn = "Unseen সমার্থক শব্দ ৪×২ = ৮ নম্বর",
        focusHintBn = "Unseen Passage থেকে ৪টি Clue-এর exact সমার্থক শব্দ (Synonym/Matching — ২×৪ = ৮ নম্বর)",
        blueprintSummaryBn = "প্রদত্ত Unseen অনুচ্ছেদ থেকে ৪টি ইংরেজি Clue/Phrase-এর সঠিক সমার্থক শব্দ খুঁজে বের করা (প্রতিটি ২ নম্বর, মোট ৪×২ = ৮ নম্বর)",
        aiPromptScopeRule = "WBBSE Class 10 Madhyamik Section B Question #6 (Vocabulary from Unseen Passage): Provide a short Unseen passage excerpt + 4 target meaning clues/definitions to find exact synonym words from the passage (4 × 2 = strictly 8 marks for full set, or 2 marks per single clue)."
    ),
    ENGLISH_WRITING(
        id = "cat_english_writing",
        orderNumber = 12,
        titleBn = "English Writing (Paragraph, Notice, Letter, Report, Story, Biography, Process — ১০ নম্বর)",
        shortPillBn = "English Writing (১০)",
        englishName = "English Writing Skills (10 Marks Each)",
        linkedSubject = WbbseSubject.ENGLISH,
        accentColor = Color(0xFF1B4F72),
        icon = Icons.Rounded.EditNote,
        defaultLaqMarks = 10,
        allowedLaqMarks = listOf(10),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "Writing Skills (৩০) • প্রতিটি প্রশ্ন strictly ১০ নম্বর",
        focusHintBn = "Paragraph, School Notice, Editorial/Personal Letter, Newspaper Report, Story, Biography & Process (১০ নম্বর)",
        blueprintSummaryBn = "Paragraph, Notice (Box), Editorial/Personal Letter, Newspaper Report, Story (Moral), Biography & Process — প্রতিটি ১০ নম্বর",
        aiPromptScopeRule = "WBBSE Class 10 English Writing Skills ONLY: Paragraph, Notice Writing (with box), Formal/Editorial & Informal Letter, Newspaper Report, Story with Moral, Biography, Process Writing. Every Writing LAQ MUST strictly be 10 marks (NEVER 5)."
    ),
    MATHEMATICS(
        id = "cat_mathematics",
        orderNumber = 13,
        titleBn = "গণিত (Mathematics — ২৬ অধ্যায়)",
        shortPillBn = "গণিত (২৬ অধ্যায়)",
        englishName = "Mathematics (All 26 Chapters)",
        linkedSubject = WbbseSubject.MATHEMATICS,
        accentColor = Color(0xFF6C3483),
        icon = Icons.Rounded.Calculate,
        defaultLaqMarks = 5,
        allowedLaqMarks = listOf(3, 4, 5),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(2),
        marksSummaryBn = "MCQ ১ • SAQ ২ • প্রয়োগ ৩ • ত্রিকোণ/রাশি ৪ • উপপাদ্য/পরিমিতি ৫",
        focusHintBn = "পাটিগণিত, দ্বিঘাত ও করণী, উপপাদ্য-সম্পাদ্য (৫), ত্রিকোণমিতি-রাশিবিজ্ঞান (৪) ও পরিমিতি — ২৬ অধ্যায়",
        blueprintSummaryBn = "সম্পূর্ণ ২৬ অধ্যায়: MCQ (১), শূন্যস্থান/সত্য-মিথ্যা (১), সংক্ষিপ্ত (২), প্রয়োগ (৩), ত্রিকোণমিতি/রাশিবিজ্ঞান (৪) ও উপপাদ্য/সম্পাদ্য/পাটিগণিত (৫)",
        aiPromptScopeRule = "WBBSE Class 10 Mathematics (all 26 chapters). Marks: MCQ=1, SAQ=2, Application=3, Trigonometry/Heights/Statistics=4, Theorem/Construction/Arithmetic/Mensuration LAQ=5."
    ),
    PHYSICAL_SCIENCE(
        id = "cat_physical_science",
        orderNumber = 14,
        titleBn = "ভৌত বিজ্ঞান (Physical Science — LAQ ৩ নম্বর)",
        shortPillBn = "ভৌত বিজ্ঞান (LAQ ৩)",
        englishName = "Physical Science (LAQ 3 Marks)",
        linkedSubject = WbbseSubject.PHYSICAL_SCIENCE,
        accentColor = Color(0xFF0E7490),
        icon = Icons.Rounded.Science,
        defaultLaqMarks = 3,
        allowedLaqMarks = listOf(3),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "MCQ ১ • VSAQ/SAQ ১-২ • বড় প্রশ্ন strictly ৩ নম্বর",
        focusHintBn = "পরিবেশ, গ্যাস, তাপ, আলো, চলতড়িৎ, পরমাণু, পর্যায় সারণি ও রসায়ন — বড় প্রশ্ন strictly ৩ নম্বর",
        blueprintSummaryBn = "ভৌত বিজ্ঞান (৮ অধ্যায়): MCQ (১), VSAQ/SAQ (১-২) এবং দীর্ঘ গাণিতিক, রশ্মিচিত্র ও রাসায়নিক প্রশ্ন strictly ৩ নম্বর (কখনই ৫ নয়)",
        aiPromptScopeRule = "WBBSE Class 10 Physical Science (8 chapters). Marks: MCQ=1, VSAQ=1, SAQ=2, Broad/Long LAQ MUST strictly be 3 marks (NEVER 5)."
    ),
    LIFE_SCIENCE(
        id = "cat_life_science",
        orderNumber = 15,
        titleBn = "জীবন বিজ্ঞান (Life Science — LAQ ৫ নম্বর ও চিত্র)",
        shortPillBn = "জীবন বিজ্ঞান (৫ ও চিত্র)",
        englishName = "Life Science (LAQ 5 Marks & Diagrams)",
        linkedSubject = WbbseSubject.LIFE_SCIENCE,
        accentColor = Color(0xFF1E8449),
        icon = Icons.Rounded.Biotech,
        defaultLaqMarks = 5,
        allowedLaqMarks = listOf(5),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "MCQ ১ • VSAQ/SAQ ১-২ • বড় প্রশ্ন ৫ (৩+২ চিত্র)",
        focusHintBn = "নিয়ন্ত্রণ ও সমন্বয়, কোষ বিভাজন, বংশগতি, অভিব্যক্তি ও পরিবেশ — ৩+২ বিভাজন ও চিহ্নিত চিত্র (৫ নম্বর)",
        blueprintSummaryBn = "জীবন বিজ্ঞান (৫ অধ্যায়): MCQ (১), VSAQ/SAQ (১-২) এবং চিহ্নিত পেন্সিল চিত্র ও বিশ্লেষণধর্মী বড় প্রশ্ন (৩+২ = ৫ নম্বর)",
        aiPromptScopeRule = "WBBSE Class 10 Life Science (5 chapters). Marks: MCQ=1, VSAQ=1, SAQ=2, Broad/Diagram LAQ MUST strictly be 5 marks (3+2 split or labeled diagram 3+2)."
    ),
    HISTORY_AND_GEOGRAPHY(
        id = "cat_history_geography",
        orderNumber = 16,
        titleBn = "ইতিহাস (LAQ ৮ ও ৪ নম্বর) ও ভূগোল (LAQ ৫ নম্বর)",
        shortPillBn = "ইতিহাস (৮/৪) ও ভূগোল (৫)",
        englishName = "History (8 & 4m) & Geography (5m)",
        linkedSubject = WbbseSubject.HISTORY,
        secondarySubject = WbbseSubject.GEOGRAPHY,
        accentColor = Color(0xFFB9770E),
        icon = Icons.Rounded.HistoryEdu,
        defaultLaqMarks = 8,
        allowedLaqMarks = listOf(8, 5, 4, 3),
        defaultSaqMarks = 2,
        allowedSaqMarks = listOf(1, 2),
        marksSummaryBn = "ইতিহাস ৮ ও ৪ • ভূগোল ৫ ও ৩ • ম্যাপ (৪+১০)",
        focusHintBn = "ইতিহাস (MCQ ১, SAQ ২, বিশ্লেষণধর্মী ৪, বড় প্রশ্ন ৮) এবং ভূগোল (MCQ ১, SAQ ২, ব্যাখ্যা ৩, বড় প্রশ্ন ৫)",
        blueprintSummaryBn = "ইতিহাস (৮ অধ্যায়): ৪ ও ৮ নম্বরের বড় প্রশ্ন + ম্যাপ (৪) | ভূগোল (৬ অধ্যায়): ৩ ও ৫ নম্বরের বড় প্রশ্ন + ম্যাপ (১০)",
        aiPromptScopeRule = "Combined WBBSE Class 10 History (8 chapters) AND Geography (6 chapters): For History questions strictly use MCQ=1, SAQ=1/2, Analytical=4, Broad LAQ=8 (NEVER 5). For Geography questions strictly use MCQ=1, SAQ=1/2, Explanatory=3, Broad LAQ=5."
    );

    fun matchesSubject(subject: WbbseSubject): Boolean =
        linkedSubject == subject || secondarySubject == subject

    fun subjectHintLabelBn(): String = if (secondarySubject != null) {
        "${linkedSubject.bengaliName} ও ${secondarySubject.bengaliName}"
    } else {
        linkedSubject.bengaliName
    }

    companion object {
        fun fromId(id: String?): WbbseExamCategory? =
            entries.firstOrNull { it.id == id }

        fun defaultForSubject(subject: WbbseSubject): WbbseExamCategory = when (subject) {
            WbbseSubject.BENGALI -> BENGALI_LITERATURE
            WbbseSubject.ENGLISH -> ENGLISH_SEEN
            WbbseSubject.MATHEMATICS -> MATHEMATICS
            WbbseSubject.PHYSICAL_SCIENCE -> PHYSICAL_SCIENCE
            WbbseSubject.LIFE_SCIENCE -> LIFE_SCIENCE
            WbbseSubject.HISTORY, WbbseSubject.GEOGRAPHY -> HISTORY_AND_GEOGRAPHY
        }
    }
}

/**
 * Unified Master List of all 16 WBBSE Madhyamik Class 10 Exam Categories & Scoring Sections.
 */
val ALL_WBBSE_EXAM_CATEGORIES: List<WbbseExamCategory> = WbbseExamCategory.entries
