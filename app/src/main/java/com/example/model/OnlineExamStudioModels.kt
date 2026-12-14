package com.example.model

import androidx.compose.runtime.Immutable

enum class OnlineExamQuestionType(
    val id: String,
    val labelBn: String,
    val shortBadgeBn: String,
    val subtitleBn: String,
    val defaultMarks: Int,
    val batchSize: Int
) {
    MCQ(
        id = "mcq",
        labelBn = "MCQ",
        shortBadgeBn = "১ নম্বর",
        subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা",
        defaultMarks = 1,
        batchSize = 15
    ),
    SAQ(
        id = "saq",
        labelBn = "SAQ",
        shortBadgeBn = "১ ও ২ নম্বর",
        subtitleBn = "সংক্ষিপ্ত উত্তর • টাইপ বা খাতার ছবি",
        defaultMarks = 2,
        batchSize = 15
    ),
    ANALYTICAL(
        id = "analytical",
        labelBn = "বিশ্লেষণধর্মী",
        shortBadgeBn = "৩ / ৪ নম্বর",
        subtitleBn = "বিশ্লেষণ ও ব্যাখ্যামূলক উত্তর • টাইপ বা খাতার ছবি",
        defaultMarks = 4,
        batchSize = 12
    ),
    LAQ(
        id = "laq",
        labelBn = "বড় প্রশ্ন (LAQ)",
        shortBadgeBn = "বোর্ড পূর্ণমান",
        subtitleBn = "রচনাধর্মী • টাইপ বা খাতার ছবি",
        defaultMarks = 5,
        batchSize = 10
    )
}

@Immutable
data class SubjectQuestionTypeSpec(
    val type: OnlineExamQuestionType,
    val labelBn: String,
    val marksBadgeBn: String,
    val subtitleBn: String,
    val allowedMarks: List<Int>,
    val defaultMarks: Int,
    val aiGenerationRule: String,
    val aiGradingRule: String
)

/**
 * Single source of truth for authentic WBBSE Madhyamik Class 10 subject-wise mark distributions.
 */
object WbbseMarkDistribution {

    fun getTypesForSubject(subject: WbbseSubject): List<SubjectQuestionTypeSpec> = when (subject) {
        WbbseSubject.HISTORY -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE History MCQ (4 distinct options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ / সংক্ষিপ্ত",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "১ নম্বরের অতি-সংক্ষিপ্ত ও ২ নম্বরের সংক্ষিপ্ত উত্তর • টাইপ বা ছবি",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Mix of 1-mark VSAQ and 2-mark WBBSE History SAQ (marks MUST be 1 or 2 only, NEVER 3/4/5).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking exact historical dates, names, and facts."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.ANALYTICAL,
                labelBn = "বিশ্লেষণধর্মী",
                marksBadgeBn = "৪ নম্বর",
                subtitleBn = "টীকা ও বিশ্লেষণধর্মী উত্তর (৪ নম্বর) • ৭-৮ বাক্যে পয়েন্টসহ",
                allowedMarks = listOf(4),
                defaultMarks = 4,
                aiGenerationRule = "Strictly 4-mark WBBSE History Analytical Question (marks MUST be 4). Frame 7-8 sentence board-standard answers with 4 underlined points.",
                aiGradingRule = "Grade strictly out of 4 marks: 1m intro + 2.5m historical points/dates + 0.5m conclusion."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৮ নম্বর",
                subtitleBn = "রচনাধর্মী বড় প্রশ্ন (strictly ৮ নম্বর) • ভূমিকা + ৬-৮ পয়েন্ট + উপসংহার",
                allowedMarks = listOf(8),
                defaultMarks = 8,
                aiGenerationRule = "Strictly 8-mark WBBSE History Long Analytical Question (marks MUST be 8, NEVER 5). Include structured model answer with ভূমিকা, ৬-৮ উপশিরোনাম ও উপসংহার.",
                aiGradingRule = "Grade strictly out of 8 marks (NOT 5): 1m intro + 6m historical points/dates/personalities + 1m conclusion."
            )
        )

        WbbseSubject.GEOGRAPHY -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Geography MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "সংজ্ঞা, উদাহরণ ও সংক্ষিপ্ত প্রশ্ন (১ ও ২ নম্বর) • টাইপ বা ছবি",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Mix of 1-mark VSAQ and 2-mark WBBSE Geography SAQ (definition + Indian example).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking geographic terms and examples."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.ANALYTICAL,
                labelBn = "ব্যাখ্যামূলক",
                marksBadgeBn = "৩ নম্বর",
                subtitleBn = "পার্থক্য ও কারণ ব্যাখ্যা (৩ নম্বর) • ছক বা ছোট চিত্রসহ",
                allowedMarks = listOf(3),
                defaultMarks = 3,
                aiGenerationRule = "Strictly 3-mark WBBSE Geography Explanatory / Difference Question (marks MUST be 3).",
                aiGradingRule = "Grade strictly out of 3 marks: check 3 distinct points, comparison table or diagram."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৫ নম্বর",
                subtitleBn = "রচনাধর্মী সচিত্র বিবরণ (৫ নম্বর) • পেন্সিল চিত্র ও ভারতীয় উদাহরণ",
                allowedMarks = listOf(5),
                defaultMarks = 5,
                aiGenerationRule = "Strictly 5-mark WBBSE Geography Descriptive Question (marks MUST be 5; include labeled sketch diagram & Indian examples).",
                aiGradingRule = "Grade strictly out of 5 marks: 3.5m explanation/features + 1m pencil sketch diagram + 0.5m Indian examples."
            )
        )

        WbbseSubject.PHYSICAL_SCIENCE -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Physical Science MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "VSAQ / SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "অতি-সংক্ষিপ্ত ও সংক্ষিপ্ত সূত্র/সংজ্ঞা (১ ও ২ নম্বর) • টাইপ বা ছবি",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Mix of 1-mark VSAQ and 2-mark WBBSE Physical Science SAQ (marks MUST be 1 or 2 only).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking scientific condition, equation, and SI/CGS unit."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৩ নম্বর",
                subtitleBn = "দীর্ঘ গাণিতিক, রশ্মিচিত্র ও প্রমাণ প্রশ্ন (strictly ৩ নম্বর)",
                allowedMarks = listOf(3),
                defaultMarks = 3,
                aiGenerationRule = "Strictly 3-mark WBBSE Physical Science Long Question (marks MUST be 3, NEVER 5 — e.g., 2+1 split, numericals, balanced chemical equations, or ray diagrams).",
                aiGradingRule = "Grade strictly out of 3 marks (NEVER 5): check formula/equation balance, conditions, ray diagram, and final SI/CGS unit."
            )
        )

        WbbseSubject.LIFE_SCIENCE -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • অটো-গ্রেড ও ব্যাখ্যা (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Life Science MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "VSAQ / SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "অতি-সংক্ষিপ্ত ও ২ নম্বরের জীববিজ্ঞান প্রশ্ন • টাইপ বা ছবি",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Mix of 1-mark VSAQ and 2-mark WBBSE Life Science SAQ (marks MUST be 1 or 2).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking scientific terminology and examples."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৫ নম্বর",
                subtitleBn = "৩+২ বিভাজন ও চিহ্নিত চিত্র অঙ্কন টিপসসহ (৫ নম্বর)",
                allowedMarks = listOf(5),
                defaultMarks = 5,
                aiGenerationRule = "Strictly 5-mark WBBSE Life Science Long Question (marks MUST be 5, structured as 3+2 split or labeled 2D diagram + 4 callouts + function tips).",
                aiGradingRule = "Grade strictly out of 5 marks (3+2 pattern): check diagram accuracy/4 labels or 5 key biological points."
            )
        )

        WbbseSubject.MATHEMATICS -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "৪ অপশন • দ্রুত গণনা ও অটো-গ্রেড (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Class 10 Mathematics MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "২ নম্বর",
                subtitleBn = "সংক্ষিপ্ত অঙ্ক ও শর্ট প্রশ্ন (strictly ২ নম্বর) • টাইপ বা ছবি",
                allowedMarks = listOf(2),
                defaultMarks = 2,
                aiGenerationRule = "Strictly 2-mark WBBSE Mathematics Short Answer Problem (marks MUST be 2).",
                aiGradingRule = "Grade strictly out of 2 marks checking formula, steps, and correct unit."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় অঙ্ক ও উপপাদ্য / LAQ",
                marksBadgeBn = "৩, ৪ ও ৫ নম্বর",
                subtitleBn = "প্রয়োগ (৩), রাশিবিজ্ঞান/ত্রিকোণমিতি (৪) ও উপপাদ্য/সম্পাদ্য (৫ নম্বর)",
                allowedMarks = listOf(3, 4, 5),
                defaultMarks = 5,
                aiGenerationRule = "WBBSE Mathematics Long Problem (marks MUST be 3, 4, or 5 — 3m for algebra/application, 4m for statistics/trigonometry/heights, 5m for theorem/construction/arithmetic).",
                aiGradingRule = "Grade strictly out of the question's 3, 4, or 5 marks using WBBSE step-marking (প্রদত্ত, সূত্র, ধাপ, চিত্র, উত্তর)."
            )
        )

        WbbseSubject.BENGALI -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "গদ্য, পদ্য, কোনি ও ব্যাকরণ MCQ (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Bengali MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "১ ও ৩ নম্বর",
                subtitleBn = "১ নম্বরের অতি-সংক্ষিপ্ত/ব্যাকরণ ও ৩ নম্বরের ব্যাখ্যামূলক প্রশ্ন",
                allowedMarks = listOf(1, 3),
                defaultMarks = 3,
                aiGenerationRule = "WBBSE Bengali Short Questions strictly 1 mark (অতি-সংক্ষিপ্ত/ব্যাকরণ) or 3 marks (৬০ শব্দে প্রসঙ্গ ও তাৎপর্য).",
                aiGradingRule = "Grade strictly out of 1 or 3 marks checking source reference, spelling, and 60-word clarity."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন ও প্রবন্ধ রচনা / LAQ",
                marksBadgeBn = "৫ ও ১০ নম্বর",
                subtitleBn = "রচনাধর্মী/কোনি/প্রতিবেদন (৫ নম্বর) ও প্রবন্ধ রচনা (১০ নম্বর)",
                allowedMarks = listOf(5, 10),
                defaultMarks = 5,
                aiGenerationRule = "WBBSE Bengali Broad Questions strictly 5 marks (গদ্য/পদ্য/কোনি/প্রতিবেদন/সংলাপ — ১৫০ শব্দ) OR 10 marks (প্রবন্ধ রচনা — ৪০০ শব্দ).",
                aiGradingRule = "Grade strictly out of 5 marks (150 words) or 10 marks for প্রবন্ধ রচনা (400 words, ভূমিকা-উপশিরোনাম-উপসংহার)."
            )
        )

        WbbseSubject.ENGLISH -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "Reading Comprehension & Grammar MCQ (1 Mark)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE Class 10 English MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ & Grammar",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "Comprehension SAQ (2m) ও Grammar (Voice/Narration/Phrasal Verb — 1/2m)",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "WBBSE English SAQ & Grammar strictly 1 mark (Article/Preposition/Phrasal Verb/Transformation) or 2 marks (25-word Comprehension SAQ).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking tense, grammar accuracy, and concise factual phrasing."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "Writing Skills / LAQ",
                marksBadgeBn = "১০ নম্বর",
                subtitleBn = "Paragraph, Notice, Editorial Letter, Report, Story ও Biography (strictly ১০ নম্বর)",
                allowedMarks = listOf(10),
                defaultMarks = 10,
                aiGenerationRule = "Strictly 10-mark WBBSE Madhyamik English Writing Skill (Paragraph, Notice, Editorial Letter, Report, Story, or Biography; marks MUST be 10, NEVER 5).",
                aiGradingRule = "Grade strictly out of 10 marks (NOT 5): format/heading/box/salutation (2m) + content & cohesion (5m) + grammar & vocabulary (3m)."
            )
        )
    }

    fun getTypesForCategory(category: WbbseExamCategory): List<SubjectQuestionTypeSpec> = when (category) {
        WbbseExamCategory.BENGALI_LITERATURE -> getTypesForSubject(WbbseSubject.BENGALI)
        WbbseExamCategory.BENGALI_PRABANDHA -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "‘হারিয়ে যাওয়া কালি কলম’ ও ‘বাংলা ভাষায় বিজ্ঞান’ MCQ (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark MCQ strictly from 'হারিয়ে যাওয়া কালি কলম' or 'বাংলা ভাষায় বিজ্ঞান'.",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "১ ও ৩ নম্বর",
                subtitleBn = "প্রবন্ধ থেকে ১ ও ৩ নম্বরের সংক্ষিপ্ত/ব্যাখ্যামূলক প্রশ্ন",
                allowedMarks = listOf(1, 3),
                defaultMarks = 1,
                aiGenerationRule = "1-mark VSAQ or 3-mark analytical SAQ from Bengali Essays.",
                aiGradingRule = "Grade strictly out of 1 or 3 marks checking essayist reference (শ্রীপান্থ/রাজশেখর বসু)."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "রচনাধর্মী প্রশ্ন / LAQ",
                marksBadgeBn = "৫ নম্বর",
                subtitleBn = "‘হারিয়ে যাওয়া কালি কলম’ বা ‘বাংলা ভাষায় বিজ্ঞান’ থেকে ৫ নম্বরের বড় প্রশ্ন",
                allowedMarks = listOf(5),
                defaultMarks = 5,
                aiGenerationRule = "Strictly 5-mark WBBSE Bengali Essay analytical LAQ (marks MUST be 5).",
                aiGradingRule = "Grade strictly out of 5 marks checking textual quotes and clear 3-4 headings."
            )
        )
        WbbseExamCategory.BENGALI_SIRAJ -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "‘মেবার পতন’ [2028] ও ‘সিরাজদ্দৌলা’ নাটকের চরিত্র ও সংলাপ MCQ (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark MCQ strictly from 'মেবার পতন' (দ্বিজেন্দ্রলাল রায়) or 'সিরাজদ্দৌলা' drama.",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "নাটকের সংক্ষিপ্ত প্রশ্ন ও প্রসঙ্গ (১ ও ২ নম্বর)",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "1 or 2-mark SAQ from 'মেবার পতন' [2028] or 'সিরাজদ্দৌলা'.",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking speaker, listener & context."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "নাটক বড় প্রশ্ন (মেবার পতন / সিরাজ)",
                marksBadgeBn = "৪ নম্বর",
                subtitleBn = "‘মেবার পতন’ [2028 সিলেবাস] ও ‘সিরাজদ্দৌলা’ — strictly ৪ নম্বর",
                allowedMarks = listOf(4),
                defaultMarks = 4,
                aiGenerationRule = "Strictly 4-mark WBBSE Drama question from 'মেবার পতন' (দ্বিজেন্দ্রলাল রায়) or 'সিরাজদ্দৌলা' (marks MUST be 4, NEVER 5 or 8).",
                aiGradingRule = "Grade strictly out of 4 marks: speaker/context (1m) + character/significance analysis (2.5m) + conclusion (0.5m)."
            )
        )
        WbbseExamCategory.BENGALI_KONI -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "‘কোনি’ উপন্যাসের ঘটনা ও চরিত্রভিত্তিক MCQ (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark MCQ strictly from 'কোনি' novel by মতি নন্দী.",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "ক্ষিতীশ, কোনি ও জুপিটার ক্লাব সংক্রান্ত সংক্ষিপ্ত প্রশ্ন",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "1 or 2-mark SAQ strictly from 'কোনি'.",
                aiGradingRule = "Grade strictly out of 1 or 2 marks."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "কোনি বড় প্রশ্ন / LAQ",
                marksBadgeBn = "৫ নম্বর",
                subtitleBn = "সহায়ক পাঠ ‘কোনি’ থেকে ৫ নম্বরের চরিত্র ও তাৎপর্য বিশ্লেষণ (৫×২=১০)",
                allowedMarks = listOf(5),
                defaultMarks = 5,
                aiGenerationRule = "Strictly 5-mark WBBSE Supplementary Reader 'কোনি' question (marks MUST be 5).",
                aiGradingRule = "Grade strictly out of 5 marks checking author (মতি নন্দী), textual incidents, and thematic analysis."
            )
        )
        WbbseExamCategory.BENGALI_GRAMMAR -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "ব্যাকরণ MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "কারক, সমাস, বাক্য ও বাচ্য MCQ (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark Bengali Grammar MCQ (কারক, সমাস, বাক্য, বাচ্য).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "ব্যাকরণ SAQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "ব্যাসবাক্যসহ সমাস, কারক-বিভক্তি নির্ণয়, বাক্য ও বাচ্য পরিবর্তন (১ নম্বর)",
                allowedMarks = listOf(1, 2),
                defaultMarks = 1,
                aiGenerationRule = "1-mark or 2-mark WBBSE Bengali Grammar transformation/analysis SAQ.",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking exact Vibhakti, Samas Vigraha, or transformation."
            )
        )
        WbbseExamCategory.BENGALI_BONGANUBAD -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "অনুবাদ MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "ইংরেজি প্রবাদ ও বাক্যাংশের সঠিক বাংলা ভাবানুবাদ (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark MCQ choosing the best idiomatic Bengali translation of an English sentence.",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "বাক্য অনুবাদ SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "১ বা ২টি ইংরেজি বাক্যের প্রাঞ্জল বাংলা অনুবাদ",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "1 or 2-mark English-to-Bengali sentence translation.",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking natural Bengali phrasing and accurate meaning."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "পূর্ণাঙ্গ বঙ্গানুবাদ",
                marksBadgeBn = "৪ নম্বর",
                subtitleBn = "৪টি ইংরেজি বাক্যের অনুচ্ছেদের ভাবানুগ বাংলা অনুবাদ (strictly ৪ নম্বর)",
                allowedMarks = listOf(4),
                defaultMarks = 4,
                aiGenerationRule = "Strictly 4-mark WBBSE 4-sentence English-to-Bengali Bonganubad passage (marks MUST be 4).",
                aiGradingRule = "Grade strictly out of 4 marks (1 mark per accurately & naturally translated sentence)."
            )
        )
        WbbseExamCategory.BENGALI_WRITING -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "নির্মিতি ফরম্যাট MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "সংলাপ, প্রতিবেদন ও প্রবন্ধের নিয়ম ও কাঠামো MCQ",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark MCQ on Bengali writing structure (প্রতিবেদন, সংলাপ, প্রবন্ধ).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "সংলাপ ও প্রতিবেদন",
                marksBadgeBn = "৫ নম্বর",
                subtitleBn = "কাল্পনিক সংলাপ বা সংবাদ প্রতিবেদন (strictly ৫ নম্বর • ১৫০ শব্দ)",
                allowedMarks = listOf(5),
                defaultMarks = 5,
                aiGenerationRule = "Strictly 5-mark WBBSE Bengali Dialogue (সংলাপ) or Report (প্রতিবেদন).",
                aiGradingRule = "Grade strictly out of 5 marks checking title/date/place (for report) or balanced dialogue turns."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "প্রবন্ধ রচনা / বড় প্রশ্ন",
                marksBadgeBn = "১০ ও ৫ নম্বর",
                subtitleBn = "প্রবন্ধ রচনা (৪০০ শব্দ — ১০ নম্বর) অথবা সংলাপ/প্রতিবেদন (৫ নম্বর)",
                allowedMarks = listOf(5, 10),
                defaultMarks = 10,
                aiGenerationRule = "WBBSE Bengali Essay (প্রবন্ধ রচনা = strictly 10 marks) or Dialogue/Report (5 marks).",
                aiGradingRule = "Grade strictly out of 10 marks for প্রবন্ধ রচনা (400 words) or 5 marks for সংলাপ/প্রতিবেদন."
            )
        )
        WbbseExamCategory.ENGLISH_SEEN -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "Seen MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "'Bliss' Prose & Poetry MCQ (1 Mark)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark MCQ from WBBSE 'Bliss' Seen Prose/Poetry.",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "Seen Comprehension SAQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "Sentence Completion (1m) & Wh-Questions from 'Bliss' (2m)",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "1-mark completion/T-F or 2-mark Wh-SAQ from 'Bliss' Seen chapters.",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking textual facts and tense."
            )
        )
        WbbseExamCategory.ENGLISH_UNSEEN -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "Unseen MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "Unseen Passage Reading MCQ (1 Mark)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark MCQ with short Unseen Passage included in the question.",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "T/F + Supporting Statement & Wh-SAQ",
                marksBadgeBn = "২ নম্বর",
                subtitleBn = "True/False + Supporting Statement (২ নম্বর) ও Wh-Question (২ নম্বর)",
                allowedMarks = listOf(2),
                defaultMarks = 2,
                aiGenerationRule = "Strictly 2-mark Unseen question: either True/False requiring an exact Supporting Statement (1+1=2m) OR 2-mark Wh-question from an embedded Unseen passage.",
                aiGradingRule = "Grade strictly out of 2 marks (1m for T/F + 1m for exact supporting quote, or 2m for Wh-answer)."
            )
        )
        WbbseExamCategory.ENGLISH_GRAMMAR -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "Grammar MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "Tense, Prepositions, Phrasal Verbs & Voice MCQ (1 Mark)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE English Grammar MCQ.",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "Do as Directed & Phrasal Verbs",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "Voice, Narration, Joining, Splitting & Phrasal Verbs (1–2 Marks)",
                allowedMarks = listOf(1, 2),
                defaultMarks = 1,
                aiGenerationRule = "1 or 2-mark English Grammar transformation (Voice, Narration, Joining, Phrasal Verbs).",
                aiGradingRule = "Grade strictly out of 1 or 2 marks checking tense, punctuation, and exact phrasal verb form."
            )
        )
        WbbseExamCategory.ENGLISH_VOCABULARY -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "Synonym MCQ",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "Unseen Context Synonym Identification (1–2 Marks)",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "Unseen Vocabulary synonym MCQ (1 or 2 marks).",
                aiGradingRule = "Strict MCQ grading."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "Single Clue Synonym",
                marksBadgeBn = "২ নম্বর",
                subtitleBn = "Find 1 exact synonym from the given Unseen excerpt (২ নম্বর)",
                allowedMarks = listOf(2),
                defaultMarks = 2,
                aiGenerationRule = "Strictly 2-mark Unseen Vocabulary synonym finding (give passage excerpt + clue).",
                aiGradingRule = "Grade strictly out of 2 marks checking exact word form & tense match."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "পূর্ণাঙ্গ Unseen Vocabulary সেট",
                marksBadgeBn = "৮ নম্বর (৪×২)",
                subtitleBn = "Unseen Passage থেকে ৪টি সমার্থক শব্দ নির্ণয় (strictly ৮ নম্বর)",
                allowedMarks = listOf(8),
                defaultMarks = 8,
                aiGenerationRule = "Strictly 8-mark (4 × 2) WBBSE Unseen Vocabulary full set with passage excerpt + 4 clues.",
                aiGradingRule = "Grade strictly out of 8 marks (2 marks per exact synonym found from passage)."
            )
        )
        WbbseExamCategory.ENGLISH_WRITING -> getTypesForSubject(WbbseSubject.ENGLISH).let { list ->
            list.filter { it.type != OnlineExamQuestionType.SAQ } + SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "Writing Format & Hints",
                marksBadgeBn = "২ নম্বর",
                subtitleBn = "Notice Box, Editorial Subject & Format Rules (2 Marks)",
                allowedMarks = listOf(2),
                defaultMarks = 2,
                aiGenerationRule = "2-mark WBBSE English Writing Format & Heading/Opening practice.",
                aiGradingRule = "Grade strictly out of 2 marks checking WBBSE layout rules."
            )
        }
        WbbseExamCategory.MATHEMATICS -> getTypesForSubject(WbbseSubject.MATHEMATICS)
        WbbseExamCategory.PHYSICAL_SCIENCE -> getTypesForSubject(WbbseSubject.PHYSICAL_SCIENCE)
        WbbseExamCategory.LIFE_SCIENCE -> getTypesForSubject(WbbseSubject.LIFE_SCIENCE)
        WbbseExamCategory.HISTORY_AND_GEOGRAPHY -> listOf(
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.MCQ,
                labelBn = "MCQ",
                marksBadgeBn = "১ নম্বর",
                subtitleBn = "ইতিহাস ও ভূগোল সমন্বিত MCQ (১ নম্বর)",
                allowedMarks = listOf(1),
                defaultMarks = 1,
                aiGenerationRule = "1-mark WBBSE History & Geography MCQ (4 options).",
                aiGradingRule = "Strict 1 mark per MCQ."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.SAQ,
                labelBn = "SAQ / সংক্ষিপ্ত",
                marksBadgeBn = "১ ও ২ নম্বর",
                subtitleBn = "ইতিহাস ও ভূগোলের ১ ও ২ নম্বরের প্রশ্ন (সাল, সংজ্ঞা, উদাহরণ)",
                allowedMarks = listOf(1, 2),
                defaultMarks = 2,
                aiGenerationRule = "1 or 2-mark SAQ from WBBSE History & Geography.",
                aiGradingRule = "Grade strictly out of 1 or 2 marks."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.ANALYTICAL,
                labelBn = "বিশ্লেষণ / ব্যাখ্যামূলক",
                marksBadgeBn = "৩ ও ৪ নম্বর",
                subtitleBn = "ভূগোল ব্যাখ্যামূলক (৩ নম্বর) ও ইতিহাস বিশ্লেষণধর্মী (৪ নম্বর)",
                allowedMarks = listOf(3, 4),
                defaultMarks = 4,
                aiGenerationRule = "Strictly 4 marks for History Analytical questions and 3 marks for Geography Explanatory questions.",
                aiGradingRule = "Grade strictly out of 4 marks (History) or 3 marks (Geography)."
            ),
            SubjectQuestionTypeSpec(
                type = OnlineExamQuestionType.LAQ,
                labelBn = "বড় প্রশ্ন / LAQ",
                marksBadgeBn = "ইতিহাস ৮ • ভূগোল ৫",
                subtitleBn = "ইতিহাস রচনাধর্মী strictly ৮ নম্বর এবং ভূগোল সচিত্র বড় প্রশ্ন ৫ নম্বর",
                allowedMarks = listOf(5, 8),
                defaultMarks = 8,
                aiGenerationRule = "History Broad/LAQ MUST be 8 marks (NEVER 5); Geography Broad/LAQ MUST be 5 marks.",
                aiGradingRule = "Grade History LAQ strictly out of 8 marks and Geography LAQ strictly out of 5 marks."
            )
        )
    }

    fun getSpec(category: WbbseExamCategory, type: OnlineExamQuestionType): SubjectQuestionTypeSpec {
        val list = getTypesForCategory(category)
        return list.firstOrNull { it.type == type } ?: list.last()
    }

    fun normalizeType(category: WbbseExamCategory, type: OnlineExamQuestionType): OnlineExamQuestionType {
        val list = getTypesForCategory(category)
        return if (list.any { it.type == type }) type else OnlineExamQuestionType.MCQ
    }

    fun enforceMarks(
        rawMarks: Int,
        category: WbbseExamCategory,
        type: OnlineExamQuestionType,
        questionText: String = ""
    ): Int {
        if (type == OnlineExamQuestionType.MCQ) return 1
        val lower = questionText.lowercase()
        when (category) {
            WbbseExamCategory.HISTORY_AND_GEOGRAPHY -> {
                val isGeo = lower.contains("ভূগোল") || lower.contains("নদী") || lower.contains("হিমবাহ") ||
                    lower.contains("বায়ু") || lower.contains("মৌসুমি") || lower.contains("মৃত্তিকা") ||
                    lower.contains("শিল্প") || lower.contains("মানচিত্র") && !lower.contains("মিরাট") && !lower.contains("বিদ্রোহ")
                return when (type) {
                    OnlineExamQuestionType.SAQ -> rawMarks.coerceIn(1, 2)
                    OnlineExamQuestionType.ANALYTICAL -> if (isGeo) 3 else 4
                    OnlineExamQuestionType.LAQ -> if (isGeo) 5 else 8
                    else -> 1
                }
            }
            WbbseExamCategory.BENGALI_SIRAJ -> {
                return if (type == OnlineExamQuestionType.LAQ || type == OnlineExamQuestionType.ANALYTICAL || rawMarks >= 4) 4
                else rawMarks.coerceIn(1, 2)
            }
            WbbseExamCategory.BENGALI_BONGANUBAD -> {
                return if (type == OnlineExamQuestionType.LAQ || type == OnlineExamQuestionType.ANALYTICAL || rawMarks >= 3) 4
                else rawMarks.coerceIn(1, 2)
            }
            WbbseExamCategory.ENGLISH_VOCABULARY -> {
                return if (type == OnlineExamQuestionType.LAQ || rawMarks >= 5) 8 else 2
            }
            WbbseExamCategory.BENGALI_WRITING -> {
                val isShortGenre = lower.contains("সংলাপ") || lower.contains("প্রতিবেদন")
                return when (type) {
                    OnlineExamQuestionType.SAQ -> 5
                    OnlineExamQuestionType.LAQ -> if (isShortGenre && rawMarks <= 6) 5 else 10
                    else -> 1
                }
            }
            WbbseExamCategory.ENGLISH_WRITING -> {
                return if (type == OnlineExamQuestionType.LAQ) 10 else rawMarks.coerceIn(1, 2)
            }
            else -> Unit
        }
        val spec = getSpec(category, type)
        if (spec.allowedMarks.size == 1) return spec.allowedMarks.first()
        if (rawMarks in spec.allowedMarks) return rawMarks
        return spec.allowedMarks.minByOrNull { kotlin.math.abs(it - rawMarks) } ?: spec.defaultMarks
    }

    fun getEvaluatorMarkChoices(category: WbbseExamCategory): List<Int> = when (category) {
        WbbseExamCategory.BENGALI_SIRAJ -> listOf(1, 2, 4)
        WbbseExamCategory.BENGALI_BONGANUBAD -> listOf(1, 2, 4)
        WbbseExamCategory.BENGALI_WRITING -> listOf(5, 10)
        WbbseExamCategory.BENGALI_GRAMMAR -> listOf(1, 2, 3)
        WbbseExamCategory.ENGLISH_VOCABULARY -> listOf(2, 8)
        WbbseExamCategory.ENGLISH_WRITING -> listOf(2, 10)
        WbbseExamCategory.ENGLISH_SEEN, WbbseExamCategory.ENGLISH_UNSEEN -> listOf(1, 2)
        WbbseExamCategory.ENGLISH_GRAMMAR -> listOf(1, 2, 3)
        WbbseExamCategory.HISTORY_AND_GEOGRAPHY -> listOf(1, 2, 3, 4, 5, 8)
        else -> getEvaluatorMarkChoices(category.linkedSubject)
    }

    fun defaultEvaluatorMark(category: WbbseExamCategory): Int = category.defaultLaqMarks

    fun buildCategoryDistributionRule(category: WbbseExamCategory): String = category.aiPromptScopeRule

    fun getSpec(subject: WbbseSubject, type: OnlineExamQuestionType): SubjectQuestionTypeSpec {
        val list = getTypesForSubject(subject)
        return list.firstOrNull { it.type == type } ?: list.last()
    }

    fun normalizeType(subject: WbbseSubject, type: OnlineExamQuestionType): OnlineExamQuestionType {
        val list = getTypesForSubject(subject)
        return if (list.any { it.type == type }) type else OnlineExamQuestionType.MCQ
    }

    fun enforceMarks(
        rawMarks: Int,
        subject: WbbseSubject,
        type: OnlineExamQuestionType,
        questionText: String = ""
    ): Int {
        val spec = getSpec(subject, type)
        if (spec.allowedMarks.size == 1) {
            return spec.allowedMarks.first()
        }
        if (subject == WbbseSubject.BENGALI && type == OnlineExamQuestionType.LAQ) {
            val lower = questionText.lowercase()
            val looksLikeSiraj = lower.contains("সিরাজ")
            if (looksLikeSiraj) return 4
            val looksLikeEssay = lower.contains("প্রবন্ধ") || lower.contains("রচনা লেখো") || rawMarks >= 8
            return if (looksLikeEssay) 10 else 5
        }
        if (rawMarks in spec.allowedMarks) return rawMarks
        return spec.allowedMarks.minByOrNull { kotlin.math.abs(it - rawMarks) } ?: spec.defaultMarks
    }

    fun getEvaluatorMarkChoices(subject: WbbseSubject): List<Int> = when (subject) {
        WbbseSubject.HISTORY -> listOf(1, 2, 4, 8)
        WbbseSubject.GEOGRAPHY -> listOf(1, 2, 3, 5)
        WbbseSubject.PHYSICAL_SCIENCE -> listOf(1, 2, 3)
        WbbseSubject.LIFE_SCIENCE -> listOf(1, 2, 3, 5)
        WbbseSubject.MATHEMATICS -> listOf(1, 2, 3, 4, 5)
        WbbseSubject.BENGALI -> listOf(1, 3, 4, 5, 10)
        WbbseSubject.ENGLISH -> listOf(1, 2, 8, 10)
    }

    fun defaultEvaluatorMark(subject: WbbseSubject): Int = when (subject) {
        WbbseSubject.HISTORY -> 8
        WbbseSubject.GEOGRAPHY -> 5
        WbbseSubject.PHYSICAL_SCIENCE -> 3
        WbbseSubject.LIFE_SCIENCE -> 5
        WbbseSubject.MATHEMATICS -> 5
        WbbseSubject.BENGALI -> 5
        WbbseSubject.ENGLISH -> 10
    }

    fun buildSubjectDistributionRule(subject: WbbseSubject): String = when (subject) {
        WbbseSubject.HISTORY -> "History (ইতিহাস): MCQ=1m, VSAQ/SAQ=1 or 2m, Analytical=4m, Broad/LAQ=strictly 8m (NEVER 5m)."
        WbbseSubject.GEOGRAPHY -> "Geography (ভূগোল): MCQ=1m, VSAQ/SAQ=1 or 2m, Explanatory=3m, Broad/LAQ=5m."
        WbbseSubject.PHYSICAL_SCIENCE -> "Physical Science (ভৌত বিজ্ঞান): MCQ=1m, VSAQ/SAQ=1 or 2m, Long/LAQ=strictly 3m (NEVER 5m)."
        WbbseSubject.LIFE_SCIENCE -> "Life Science (জীবন বিজ্ঞান): MCQ=1m, VSAQ/SAQ=1 or 2m, Long/LAQ=5m (3+2 split with diagram)."
        WbbseSubject.MATHEMATICS -> "Mathematics (গণিত): MCQ=1m, SAQ=2m, Long/Theorem/Application/LAQ=3, 4 or 5m."
        WbbseSubject.BENGALI -> "Bengali (বাংলা): MCQ=1m, SAQ=1 or 3m, Siraj/Bonganubad=4m, Broad/Koni/Dialogue/Report=5m and Essay (প্রবন্ধ রচনা)=10m."
        WbbseSubject.ENGLISH -> "English (ইংরেজি): MCQ=1m, SAQ & Grammar=1 or 2m, Unseen Vocabulary=8m (4×2), Writing Skills (Paragraph/Notice/Letter/Report/Story/Biography/Process)=strictly 10m."
    }
}

enum class OnlineExamStudioStage {
    SUBJECT_SELECT,
    CONFIG,
    GENERATING,
    ACTIVE_EXAM,
    EVALUATING,
    RESULT
}

@Immutable
data class OnlineExamQuestion(
    val id: String,
    val number: Int,
    val type: OnlineExamQuestionType,
    val chapterName: String,
    val questionText: String,
    val marks: Int,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = -1,
    val explanationBn: String = "",
    val modelAnswerBn: String = "",
    val keyTerms: List<String> = emptyList()
)

@Immutable
data class OnlineExamQuestionEvaluation(
    val questionId: String,
    val questionNumber: Int,
    val obtainedMarks: Float,
    val maxMarks: Float,
    val isCorrect: Boolean,
    val mistakeSummaryBn: String,
    val modelAnswerBn: String,
    val feedbackBn: String
)

@Immutable
data class OnlineExamResultReport(
    val sessionId: String,
    val subject: WbbseSubject,
    val category: WbbseExamCategory? = null,
    val questionType: OnlineExamQuestionType,
    val chaptersLabelBn: String,
    val totalObtained: Float,
    val totalMaxMarks: Float,
    val accuracyPercent: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val xpAwarded: Int,
    val providerBadge: String,
    val overallVerdictBn: String,
    val questionResults: List<OnlineExamQuestionEvaluation>,
    val savedToResultsAndMistakeBook: Boolean = true
)

@Immutable
data class OnlineExamStudioUiState(
    val isOpen: Boolean = false,
    val stage: OnlineExamStudioStage = OnlineExamStudioStage.SUBJECT_SELECT,
    val selectedSubject: WbbseSubject? = null,
    val selectedCategory: WbbseExamCategory? = null,
    val availableChapters: List<String> = emptyList(),
    val isFullSyllabus: Boolean = true,
    val selectedChapters: Set<String> = emptySet(),
    val selectedType: OnlineExamQuestionType = OnlineExamQuestionType.MCQ,
    val selectedCount: Int = 10,
    val generationProgressCurrent: Int = 0,
    val generationProgressTotal: Int = 0,
    val generationStatusBn: String = "",
    val questions: List<OnlineExamQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val mcqAnswers: Map<String, Int> = emptyMap(),
    val typedAnswers: Map<String, String> = emptyMap(),
    val attachedPhotoPaths: Map<String, String> = emptyMap(),
    val evaluationProgressBn: String = "",
    val resultReport: OnlineExamResultReport? = null,
    val errorMessage: String? = null
) {
    val answeredCount: Int
        get() = when (selectedType) {
            OnlineExamQuestionType.MCQ -> mcqAnswers.size
            OnlineExamQuestionType.SAQ,
            OnlineExamQuestionType.ANALYTICAL,
            OnlineExamQuestionType.LAQ -> {
                questions.count { q ->
                    !typedAnswers[q.id].isNullOrBlank() || !attachedPhotoPaths[q.id].isNullOrBlank()
                }
            }
        }

    companion object {
        val ALLOWED_COUNTS: List<Int> = listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 120)
    }
}
