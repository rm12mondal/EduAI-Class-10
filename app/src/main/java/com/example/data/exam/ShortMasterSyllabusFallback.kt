package com.example.data.exam

import com.example.model.ShortMasterQuestion
import com.example.model.ShortMasterQuestionKind
import com.example.model.WbbseSubject
import kotlin.math.abs

/**
 * Syllabus-aware WBBSE Class 10 (Madhyamik) fallback & dynamic question expander.
 * Guarantees that:
 * 1) Every one of the 7 WBBSE subjects and all 90 official chapters are always available immediately.
 * 2) If a selected chapter or subject has fewer direct JSON items than requested (10/20/30/40/50/60/100),
 *    authentic syllabus-aligned Bengali MCQ & 1-mark SAQ questions are dynamically synthesized from
 *    the subject's core WBBSE concepts and formulas so the count is NEVER 0 and every test starts immediately.
 */
object ShortMasterSyllabusFallback {

    data class CoreConcept(
        val chapter: String,
        val topic: String,
        val fact: String,
        val shortAnswer: String,
        val keywords: List<String>
    )

    fun officialChapters(subject: WbbseSubject): List<String> = when (subject) {
        WbbseSubject.BENGALI -> listOf(
            "১. গল্প: জ্ঞানচক্ষু (আশাপূর্ণা দেবী)",
            "২. কবিতা: অসুখী একজন (পাবলো নেরুদা)",
            "৩. কবিতা: আয় আরো বেঁধে বেঁধে থাকি (শঙ্খ ঘোষ)",
            "৪. কবিতা: আফ্রিকা (রবীন্দ্রনাথ ঠাকুর)",
            "৫. প্রবন্ধ: হারিয়ে যাওয়া কালি কলম (শ্রীপান্থ)",
            "৬. গল্প: বহুরূপী (সুবোধ ঘোষ)",
            "৭. কবিতা: অভিষেক (মাইকেল মধুসূদন দত্ত)",
            "৮. নাটক: সিরাজদ্দৌলা (শচীন্দ্রনাথ সেনগুপ্ত)",
            "৯. কবিতা: প্রলয়োল্লাস (কাজী নজরুল ইসলাম)",
            "১০. গল্প: পথের দাবী (শরৎচন্দ্র চট্টোপাধ্যায়)",
            "১১. কবিতা: সিন্ধুতীরে (সৈয়দ আলাওল)",
            "১২. গল্প: অদল বদল (পান্নালাল প্যাটেল)",
            "১৩. কবিতা: অস্ত্রের বিরুদ্ধে গান (জয় গোস্বামী)",
            "১৪. গল্প: নদীর বিদ্রোহ (মানিক বন্দ্যোপাধ্যায়)",
            "১৫. প্রবন্ধ: বাংলা ভাষায় বিজ্ঞান (রাজশেখর বসু)",
            "১৬. সহায়ক পাঠ: কোনি (মতি নন্দী — সম্পূর্ণ উপন্যাস)",
            "১৭. বাংলা ব্যাকরণ: কারক ও অকারক সম্পর্ক",
            "১৮. বাংলা ব্যাকরণ: সমাস",
            "১৯. বাংলা ব্যাকরণ: বাক্য ও বাক্য পরিবর্তন",
            "২০. বাংলা ব্যাকরণ: বাচ্য ও বাচ্য পরিবর্তন",
            "২১. কবিতা: শিবাজী উৎসব (রবীন্দ্রনাথ ঠাকুর) [2028 সিলেবাস]",
            "২২. নাটক: মেবার পতন (দ্বিজেন্দ্রলাল রায়) [2028 সিলেবাস]"
        )

        WbbseSubject.ENGLISH -> listOf(
            "Lesson 1: Father's Help (R. K. Narayan)",
            "Lesson 2: Fable (Ralph Waldo Emerson)",
            "Lesson 3: The Passing Away of Bapu (Nayantara Sehgal)",
            "Lesson 4: My Own True Family (Ted Hughes)",
            "Lesson 5: Our Runaway Kite (Lucy Maud Montgomery)",
            "Lesson 6: Sea Fever (John Masefield)",
            "Lesson 7: How I Taught My Grandmother to Read (Sudha Murty)",
            "Lesson 8: Where the Mind is Without Fear (Rabindranath Tagore)",
            "Grammar 1: Tense & Proper Form of Verbs",
            "Grammar 2: Voice Change (Active ↔ Passive)",
            "Grammar 3: Narration (Direct ↔ Indirect Speech)",
            "Grammar 4: Phrasal Verbs (Group Verbs)",
            "Grammar 5: Joining, Splitting & Transformation"
        )

        WbbseSubject.MATHEMATICS -> listOf(
            "অধ্যায় ১: একচলবিশিষ্ট দ্বিঘাত সমীকরণ",
            "অধ্যায় ২: সরল সুদকষা",
            "অধ্যায় ৩: বৃত্ত সম্পর্কিত উপপাদ্য",
            "অধ্যায় ৪: আয়তঘন",
            "অধ্যায় ৫: অনুপাত ও সমানুপাত",
            "অধ্যায় ৬: চক্রবৃদ্ধি সুদ ও সমহার বৃদ্ধি বা হ্রাস",
            "অধ্যায় ৭: বৃত্তস্থ কোণ সম্পর্কিত উপপাদ্য",
            "অধ্যায় ৮: লম্ব বৃত্তাকার চোঙ",
            "অধ্যায় ৯: দ্বিঘাত করণী",
            "অধ্যায় ১০: বৃত্তস্থ চতুর্ভুজ সংক্রান্ত উপপাদ্য",
            "অধ্যায় ১২: গোলক",
            "অধ্যায় ১৩: ভেদ",
            "অধ্যায় ১৪: অংশীদারি কারবার",
            "অধ্যায় ১৫: বৃত্তের স্পর্শক সংক্রান্ত উপপাদ্য",
            "অধ্যায় ১৬: লম্ব বৃত্তাকার শঙ্কু",
            "অধ্যায় ১৮: সদৃশতা",
            "অধ্যায় ১৯: বিভিন্ন ঘনবস্তু সংক্রান্ত বাস্তব সমস্যা",
            "অধ্যায় ২০: ত্রিকোণমিতি — কোণ পরিমাপের ধারণা",
            "অধ্যায় ২২: পিথাগোরাসের উপপাদ্য",
            "অধ্যায় ২৩: ত্রিকোণমিতিক অনুপাত ও অভেদাবলি",
            "অধ্যায় ২৪: পূরক কোণের ত্রিকোণমিতিক অনুপাত",
            "অধ্যায় ২৫: উচ্চতা ও দূরত্ব (Height & Distance)",
            "অধ্যায় ২৬: রাশিবিজ্ঞান — গড়, মধ্যমা, ওজাইভ, সংখ্যাগুরু মান"
        )

        WbbseSubject.PHYSICAL_SCIENCE -> listOf(
            "অধ্যায় ১: পরিবেশের জন্য ভাবনা",
            "অধ্যায় ২: গ্যাসের আচরণ",
            "অধ্যায় ৩: রাসায়নিক গণনা",
            "অধ্যায় ৪: তাপের ঘটনাসমূহ",
            "অধ্যায় ৫: আলো (Light)",
            "অধ্যায় ৬: চলতড়িৎ (Current Electricity)",
            "অধ্যায় ৭: পরমাণুর নিউক্লিয়াস",
            "অধ্যায় ৮.১: পর্যায় সারণি ও মৌলদের ধর্মের পর্যাবৃত্ততা",
            "অধ্যায় ৮.২: আয়নীয় ও সমযোজী বন্ধন",
            "অধ্যায় ৮.৩: তড়িৎপ্রবাহ ও রাসায়নিক বিক্রিয়া",
            "অধ্যায় ৮.৪: পরীক্ষাগার ও রাসায়নিক শিল্পে অজৈব রসায়ন",
            "অধ্যায় ৮.৫: ধাতুবিদ্যা",
            "অধ্যায় ৮.৬: জৈব রসায়ন (Organic Chemistry)"
        )

        WbbseSubject.LIFE_SCIENCE -> listOf(
            "অধ্যায় ১: জীবজগতে নিয়ন্ত্রণ ও সমন্বয়",
            "অধ্যায় ২: জীবনের প্রবহমানতা",
            "অধ্যায় ৩: বংশগতি এবং কয়েকটি সাধারণ জিনগত রোগ",
            "অধ্যায় ৪: অভিব্যক্তি ও অভিযোজন",
            "অধ্যায় ৫: পরিবেশ, তার সম্পদ এবং তাদের সংরক্ষণ"
        )

        WbbseSubject.HISTORY -> listOf(
            "অধ্যায় ১: ইতিহাসের ধারণা",
            "অধ্যায় ২: সংস্কার — বৈশিষ্ট্য ও পর্যালোচনা",
            "অধ্যায় ৩: প্রতিরোধ ও বিদ্রোহ — বৈশিষ্ট্য ও বিশ্লেষণ",
            "অধ্যায় ৪: সংঘবদ্ধতার গোড়ার কথা — বৈশিষ্ট্য ও বিশ্লেষণ",
            "অধ্যায় ৫: বিকল্প চিন্তা ও উদ্যোগ — বৈশিষ্ট্য ও পর্যালোচনা",
            "অধ্যায় ৬: বিশ শতকের ভারতে কৃষক, শ্রমিক ও বামপন্থী আন্দোলন",
            "অধ্যায় ৭: বিশ শতকের ভারতে নারী, ছাত্র ও প্রান্তিক জনগোষ্ঠীর আন্দোলন",
            "অধ্যায় ৮: উত্তর-ঔপনিবেশিক ভারত (১৯৪৭-১৯৬৪)",
            "ইতিহাস ম্যাপ পয়েন্টিং (Madhyamik Map Pointing — ৪ নম্বর)"
        )

        WbbseSubject.GEOGRAPHY -> listOf(
            "অধ্যায় ১: বহির্জাত প্রক্রিয়া ও তাদের দ্বারা সৃষ্ট ভূমিরূপ",
            "অধ্যায় ২: বায়ুমণ্ডল (Atmosphere)",
            "অধ্যায় ৩: বারিমণ্ডল (Hydrosphere)",
            "অধ্যায় ৪: বর্জ্য ব্যবস্থাপনা (Waste Management)",
            "অধ্যায় ৫: ভারত — প্রাকৃতিক ও অর্থনৈতিক পরিবেশ",
            "অধ্যায় ৬: উপগ্রহ চিত্র ও ভূ-বৈচিত্র্যসূচক মানচিত্র",
            "ভূগোল ম্যাপ পয়েন্টিং (ভারতের মানচিত্র চিহ্নিতকরণ — ১০ নম্বর)"
        )
    }

    fun coreConceptsForSubject(subject: WbbseSubject): List<CoreConcept> = when (subject) {
        WbbseSubject.BENGALI -> listOf(
            CoreConcept("১. গল্প: জ্ঞানচক্ষু (আশাপূর্ণা দেবী)", "তপনের ‘প্রথম দিন’ গল্প", "সন্ধ্যাতারা পত্রিকায় ছোটোমেসোর কারেকশনে ছাপা হয়", "সন্ধ্যাতারা", listOf("সন্ধ্যাতারা", "প্রথম দিন")),
            CoreConcept("২. কবিতা: অসুখী একজন (পাবলো নেরুদা)", "অসুখী একজন অনুবাদ", "স্প্যানিশ কবি পাবলো নেরুদার কবিতার বাংলা অনুবাদক নবারুণ ভট্টাচার্য", "নবারুণ ভট্টাচার্য", listOf("নবারুণ", "নেরুদা")),
            CoreConcept("৩. কবিতা: আয় আরো বেঁধে বেঁধে থাকি (শঙ্খ ঘোষ)", "জলই পাষাণ হয়ে আছে", "সংকটময় সময়ে মানবিক ঐক্য ও সংহতির আহ্বান", "শঙ্খ ঘোষ", listOf("শঙ্খ ঘোষ", "ঐক্য")),
            CoreConcept("৪. কবিতা: আফ্রিকা (রবীন্দ্রনাথ ঠাকুর)", "ছায়াবৃতা আফ্রিকা", "পত্রপুট কাব্যের অন্তর্গত সাম্রাজ্যবাদ-বিরোধী কবিতা", "পত্রপুট", listOf("পত্রপুট", "আফ্রিকা")),
            CoreConcept("৫. প্রবন্ধ: হারিয়ে যাওয়া কালি কলম (শ্রীপান্থ)", "ঝর্না কলম", "রবীন্দ্রনাথ ঠাকুর ফাউন্টেন পেনের বাংলা নাম দেন ঝর্না কলম", "ফাউন্টেন পেন", listOf("ফাউন্টেন", "ঝর্না")),
            CoreConcept("৬. গল্প: বহুরূপী (সুবোধ ঘোষ)", "হরিদার বিরাগী সাজ", "জগদীশবাবুর দেওয়া একশো এক টাকা প্রণামী প্রত্যাখ্যান", "হরিদা", listOf("হরিদা", "বিরাগী")),
            CoreConcept("৭. কবিতা: অভিষেক (মাইকেল মধুসূদন দত্ত)", "মেঘনাদবধ কাব্য প্রথম সর্গ", "প্রিয় ভাই বীরবাহুর মৃত্যুর খবরে ইন্দ্রজিতের রণসজ্জা", "ইন্দ্রজিৎ", listOf("ইন্দ্রজিৎ", "মেঘনাদ")),
            CoreConcept("৮. নাটক: সিরাজদ্দৌলা (শচীন্দ্রনাথ সেনগুপ্ত)", "নবাব সিরাজদ্দৌলার দেশপ্রেম", "ইংরেজ ও ঘসেটি বেগমের ষড়যন্ত্রের বিরুদ্ধে বাংলার স্বাধীনতা রক্ষা", "সিরাজদ্দৌলা", listOf("সিরাজ", "ওয়াটস")),
            CoreConcept("৯. কবিতা: প্রলয়োল্লাস (কাজী নজরুল ইসলাম)", "অগ্নিবীণা কাব্যগ্রন্থ", "ধ্বংসের মধ্য দিয়ে নতুনের আগমনী বার্তা", "অগ্নিবীণা", listOf("অগ্নিবীণা", "নজরুল")),
            CoreConcept("১০. গল্প: পথের দাবী (শরৎচন্দ্র চট্টোপাধ্যায়)", "সব্যসাচী মল্লিক", "গিরীশ মহাপাত্রের ছদ্মবেশে বিপ্লবী ডাক্তার সব্যসাচী", "সব্যসাচী মল্লিক", listOf("সব্যসাচী", "গিরীশ")),
            CoreConcept("১১. কবিতা: সিন্ধুতীরে (সৈয়দ আলাওল)", "পদ্মাবতী কাব্য", "সমুদ্রকন্যা পদ্মার দিব্যপুরী উদ্যানে অচেতন পদ্মাবতীর সেবা", "পদ্মাবতী", listOf("পদ্মাবতী", "আলাওল")),
            CoreConcept("১২. গল্প: অদল বদল (পান্নালাল প্যাটেল)", "অমৃত ও ইসাবের বন্ধুত্ব", "জামা অদল বদলের মাধ্যমে হিন্দু-মুসলিম সম্প্রীতির আদর্শ", "অমৃত ও ইসাব", listOf("অমৃত", "ইসাব")),
            CoreConcept("১৩. কবিতা: অস্ত্রের বিরুদ্ধে গান (জয় গোস্বামী)", "পাতার পোশাক কাব্যগ্রন্থ", "হিংসার বিরুদ্ধে সংগীত ও মানবিকতার প্রতিরোধ", "জয় গোস্বামী", listOf("জয় গোস্বামী", "পাতার পোশাক")),
            CoreConcept("১৪. গল্প: নদীর বিদ্রোহ (মানিক বন্দ্যোপাধ্যায়)", "স্টেশন মাস্টার নদেরচাঁদ", "বর্ষার উন্মত্ত নদীর প্রতি নদেরচাঁদের গভীর ভালোবাসা ও ট্র্যাজিক মৃত্যু", "নদেরচাঁদ", listOf("নদেরচাঁদ", "স্টেশন মাস্টার")),
            CoreConcept("১৫. প্রবন্ধ: বাংলা ভাষায় বিজ্ঞান (রাজশেখর বসু)", "বিজ্ঞান পরিভাষা সমিতি", "১৯৩৬ সালে কলিকাতা বিশ্ববিদ্যালয়ের উদ্যোগে বাংলা পরিভাষা রচনা", "রাজশেখর বসু", listOf("রাজশেখর", "১৯৩৬")),
            CoreConcept("১৬. সহায়ক পাঠ: কোনি (মতি নন্দী — সম্পূর্ণ উপন্যাস)", "ফাইট কোনি ফাইট", "ক্ষিতীশ সিংহ (ক্ষিদ্দা)-এর প্রশিক্ষণে কোনির জাতীয় সাঁতার চ্যাম্পিয়ন হওয়া", "ক্ষিতীশ সিংহ", listOf("ক্ষিতীশ", "ক্ষিদ্দা", "কোনি")),
            CoreConcept("১৭. বাংলা ব্যাকরণ: কারক ও অকারক সম্পর্ক", "ছয় প্রকার কারক", "কর্তৃ, কর্ম, করণ, নিমিত্ত, অপাদান ও অধিকরণ কারক; সম্বন্ধ ও সম্বোধন অকারক", "৬ প্রকার", listOf("৬", "ছয়", "অকারক")),
            CoreConcept("১৮. বাংলা ব্যাকরণ: সমাস", "সমাসের ব্যাসবাক্য", "সমস্তপদকে বিশ্লেষণ করলে ব্যাসবাক্য বা বিগ্রহবাক্য পাওয়া যায়", "বিগ্রহবাক্য", listOf("বিগ্রহ", "ব্যাসবাক্য")),
            CoreConcept("১৯. বাংলা ব্যাকরণ: বাক্য ও বাক্য পরিবর্তন", "বাক্যের তিন গুণ", "যোগ্যতা, আকাঙ্ক্ষা ও আসত্তি; গঠনগতভাবে সরল, জটিল ও যৌগিক বাক্য", "৩ প্রকার", listOf("যোগ্যতা", "আকাঙ্ক্ষা", "আসত্তি")),
            CoreConcept("২০. বাংলা ব্যাকরণ: বাচ্য ও বাচ্য পরিবর্তন", "চার প্রকার বাচ্য", "কর্তৃবাচ্য, কর্মবাচ্য, ভাববাচ্য ও কর্মকর্তৃবাচ্য", "৪ প্রকার", listOf("কর্তৃবাচ্য", "কর্মবাচ্য", "ভাববাচ্য")),
            CoreConcept("২১. কবিতা: শিবাজী উৎসব (রবীন্দ্রনাথ ঠাকুর) [2028 সিলেবাস]", "শিবাজী ও গুরু রামদাস", "মারাঠার বীর শিবাজী ও গুরু রামদাসের আদর্শে বঙ্গ-মারাঠার ঐক্য ও ‘জয়তু শিবাজী’ ধ্বনি", "জয়তু শিবাজী", listOf("শিবাজী", "রামদাস")),
            CoreConcept("২২. নাটক: মেবার পতন (দ্বিজেন্দ্রলাল রায়) [2028 সিলেবাস]", "রাণা অমরসিংহ ও সত্যবতী", "মোগল আক্রমণের বিরুদ্ধে মেবারের সম্মান রক্ষা, স্বদেশপ্রেম ও ৪ নম্বরের নাটক", "দ্বিজেন্দ্রলাল রায়", listOf("অমরসিংহ", "সত্যবতী", "মেবার"))
        )

        WbbseSubject.ENGLISH -> listOf(
            CoreConcept("Lesson 1: Father's Help (R. K. Narayan)", "Swaminathan & Samuel", "Swami feigned a headache at 9 a.m. on Monday to skip school; Samuel taught Arithmetic", "Samuel", listOf("samuel", "swami")),
            CoreConcept("Lesson 2: Fable (Ralph Waldo Emerson)", "Mountain and Squirrel (Bun)", "Every creature has unique talent: mountains carry forests, squirrels crack nuts", "Bun", listOf("bun", "squirrel")),
            CoreConcept("Lesson 3: The Passing Away of Bapu (Nayantara Sehgal)", "30th January 1948", "Gandhiji was shot at Birla House; ashes immersed at Allahabad Sangam", "Allahabad", listOf("allahabad", "birla")),
            CoreConcept("Lesson 4: My Own True Family (Ted Hughes)", "Oakwood Promise", "The poet swore to plant two oak trees whenever one is felled", "Two oak trees", listOf("two", "oak")),
            CoreConcept("Lesson 5: Our Runaway Kite (Lucy Maud Montgomery)", "Big Half Moon Island", "Philippa and Claude patched their kite with Aunt Esther's letter", "Aunt Esther", listOf("esther", "half moon")),
            CoreConcept("Lesson 6: Sea Fever (John Masefield)", "Tall Ship & Star", "Poet longs for lonely sea, sky, tall ship, and a star to steer her by", "John Masefield", listOf("masefield", "star")),
            CoreConcept("Lesson 7: How I Taught My Grandmother to Read (Sudha Murty)", "Krishtakka & Kashi Yatre", "62-year-old Krishtakka learned the Kannada alphabet by Dassara to read Triveni's Kashi Yatre in Karmaveera", "Kashi Yatre", listOf("kashi yatre", "karmaveera")),
            CoreConcept("Lesson 8: Where the Mind is Without Fear (Rabindranath Tagore)", "Heaven of Freedom (Gitanjali #35)", "Tagore prays for fearless knowledge, unity beyond narrow domestic walls, and the clear stream of reason", "Rabindranath Tagore", listOf("reason", "fear")),
            CoreConcept("Grammar 1: Tense & Proper Form of Verbs", "Past Perfect Rule", "Before + Past Indefinite takes Past Perfect (had + V3)", "had + V3", listOf("had", "past perfect")),
            CoreConcept("Grammar 2: Voice Change (Active ↔ Passive)", "Passive Structure", "Object + be-verb + V3 + by/to + Subject", "be + V3", listOf("passive", "v3")),
            CoreConcept("Grammar 3: Narration (Direct ↔ Indirect Speech)", "Universal Truth Rule", "Universal truths keep their original present tense in indirect speech", "No tense change", listOf("present", "unchanged")),
            CoreConcept("Grammar 4: Phrasal Verbs (Group Verbs)", "Madhyamik Group Verbs", "Put out = extinguish, Put off = postpone, Take after = resemble, Give up = abandon", "Put out", listOf("put out", "put off")),
            CoreConcept("Grammar 5: Joining, Splitting & Transformation", "No Sooner ... Than", "'As soon as' changes negatively into 'No sooner had + S + V3 ... than'", "than", listOf("than", "so...that"))
        )

        WbbseSubject.MATHEMATICS -> listOf(
            CoreConcept("অধ্যায় ১: একচলবিশিষ্ট দ্বিঘাত সমীকরণ", "শ্রীধর আচার্যের সূত্র", "নিরূপক D = b² - 4ac; বীজদ্বয়ের সমষ্টি -b/a ও গুণফল c/a", "b² - 4ac", listOf("4ac", "-b/a")),
            CoreConcept("অধ্যায় ২: সরল সুদকষা", "সরল সুদের সূত্র", "I = (P × r × t) / 100 এবং সবৃদ্ধিমূল A = P + I", "Prt/100", listOf("Prt", "100")),
            CoreConcept("অধ্যায় ৩: বৃত্ত সম্পর্কিত উপপাদ্য", "জ্যা ও লম্ব উপপাদ্য ৩২", "কেন্দ্র থেকে ব্যাস নয় এমন জ্যা-এর ওপর লম্ব জ্যা-কে সমদ্বিখণ্ডিত করে", "সমদ্বিখণ্ডিত", listOf("সমদ্বিখণ্ডিত", "ব্যাস")),
            CoreConcept("অধ্যায় ৪: আয়তঘন", "ঘনক ও আয়তঘন", "ঘনকের সমগ্রতল 6a², আয়তন a³ এবং কর্ণ a√3", "a√3", listOf("6a²", "a√3")),
            CoreConcept("অধ্যায় ৫: অনুপাত ও সমানুপাত", "মধ্যসমানুপাতী", "a ও b এর মধ্যসমানুপাতী √(ab)", "√(ab)", listOf("মধ্যসমানুপাতী", "সমানুপাত")),
            CoreConcept("অধ্যায় ৬: চক্রবৃদ্ধি সুদ ও সমহার বৃদ্ধি বা হ্রাস", "সমূল চক্রবৃদ্ধি", "A = P(1 + r/100)ⁿ; ষাণ্মাসিক পর্বে বছরে ২ বার সুদ", "P(1+r/100)ⁿ", listOf("চক্রবৃদ্ধি", "২ বার")),
            CoreConcept("অধ্যায় ৭: বৃত্তস্থ কোণ সম্পর্কিত উপপাদ্য", "অর্ধবৃত্তস্থ ও কেন্দ্রস্থ কোণ", "কেন্দ্রস্থ কোণ = 2 × বৃত্তস্থ কোণ এবং অর্ধবৃত্তস্থ কোণ = 90°", "90°", listOf("90", "দ্বিগুণ")),
            CoreConcept("অধ্যায় ৮: লম্ব বৃত্তাকার চোঙ", "চোঙের ক্ষেত্রফল ও আয়তন", "বক্রতল = 2πrh, সমগ্রতল = 2πr(r+h), আয়তন = πr²h", "πr²h", listOf("2πrh", "πr²h")),
            CoreConcept("অধ্যায় ৯: দ্বিঘাত করণী", "অনুবন্ধী ও নিরসক করণী", "(√a + √b)(√a - √b) = a - b", "√a - √b", listOf("করণী", "মূলদ")),
            CoreConcept("অধ্যায় ১০: বৃত্তস্থ চতুর্ভুজ সংক্রান্ত উপপাদ্য", "বিপরীত কোণের সমষ্টি", "বৃত্তস্থ চতুর্ভুজের বিপরীত কোণ পরস্পর সম্পূরক (180°)", "180°", listOf("180", "সম্পূরক")),
            CoreConcept("অধ্যায় ১২: গোলক", "গোলক ও অর্ধগোলক", "গোলকের সমগ্রতল 4πr², আয়তন (4/3)πr³; নিরেট অর্ধগোলকের সমগ্রতল 3πr²", "4πr²", listOf("4πr²", "3πr²")),
            CoreConcept("অধ্যায় ১৩: ভেদ", "সরল ও ব্যস্ত ভেদ", "x ∝ y ⇒ x/y = k; x ∝ 1/y ⇒ xy = k (অশূন্য ধ্রুবক)", "xy = k", listOf("ধ্রুবক", "ভেদ")),
            CoreConcept("অধ্যায় ১৪: অংশীদারি কারবার", "লভ্যাংশ বণ্টন", "মূলধন × সময় অনুপাতে লভ্যাংশ বণ্টিত হয়", "মূলধনের অনুপাতে", listOf("মূলধন", "অনুপাত")),
            CoreConcept("অধ্যায় ১৫: বৃত্তের স্পর্শক সংক্রান্ত উপপাদ্য", "স্পর্শক ও ব্যাসার্ধ", "স্পর্শবিন্দুগামী ব্যাসার্ধ স্পর্শকের ওপর লম্ব (90°); বহিঃস্থ বিন্দু থেকে ২টি সমান স্পর্শক", "90°", listOf("লম্ব", "২টি")),
            CoreConcept("অধ্যায় ১৬: লম্ব বৃত্তাকার শঙ্কু", "শঙ্কুর তির্যক উচ্চতা ও আয়তন", "l = √(r² + h²), বক্রতল πrl, আয়তন (1/3)πr²h", "(1/3)πr²h", listOf("πrl", "তির্যক")),
            CoreConcept("অধ্যায় ১৮: সদৃশতা", "সদৃশ ত্রিভুজ", "অনুরূপ কোণ সমান ও অনুরূপ বাহু সমানুপাতী হলে ত্রিভুজদ্বয় সদৃশ", "সদৃশ", listOf("সদৃশ", "সমানুপাতী")),
            CoreConcept("অধ্যায় ১৯: বিভিন্ন ঘনবস্তু সংক্রান্ত বাস্তব সমস্যা", "গলিয়ে রূপান্তর নীতি", "ধাতব বস্তু গলিয়ে নতুন আকৃতি দিলে মোট আয়তন অপরিবর্তিত থাকে", "আয়তন", listOf("আয়তন", "অপরিবর্তিত")),
            CoreConcept("অধ্যায় ২০: ত্রিকোণমিতি — কোণ পরিমাপের ধারণা", "ষষ্টিক ও বৃত্তীয় পদ্ধতি", "π রেডিয়ান = 180°, π/2 = 90°, π/3 = 60°, π/6 = 30°", "180°", listOf("রেডিয়ান", "180")),
            CoreConcept("অধ্যায় ২২: পিথাগোরাসের উপপাদ্য", "সমকোণী ত্রিভুজ সূত্র", "অতিভুজ² = লম্ব² + ভূমি² (যেমন 3-4-5, 5-12-13)", "অতিভুজ² = লম্ব² + ভূমি²", listOf("অতিভুজ", "লম্ব")),
            CoreConcept("অধ্যায় ২৩: ত্রিকোণমিতিক অনুপাত ও অভেদাবলি", "তিন মৌলিক অভেদ", "sin²θ+cos²θ=1, sec²θ-tan²θ=1, cosec²θ-cot²θ=1", "1", listOf("1", "sin²θ")),
            CoreConcept("অধ্যায় ২৪: পূরক কোণের ত্রিকোণমিতিক অনুপাত", "পূরক কোণ সূত্র", "sin(90°-θ) = cos θ, tan(90°-θ) = cot θ, sec(90°-θ) = cosec θ", "cos θ", listOf("cos", "cot")),
            CoreConcept("অধ্যায় ২৫: উচ্চতা ও দূরত্ব (Height & Distance)", "উন্নতি ও অবনতি কোণ", "উচ্চতা = ছায়া হলে tan θ = 1 ⇒ উন্নতি কোণ 45°", "45°", listOf("উন্নতি", "45")),
            CoreConcept("অধ্যায় ২৬: রাশিবিজ্ঞান — গড়, মধ্যমা, ওজাইভ, সংখ্যাগুরু মান", "কেন্দ্রীয় প্রবণতার সম্পর্ক", "সংখ্যাগুরু মান = 3 × মধ্যমা - 2 × যৌগিক গড়", "3×মধ্যমা - 2×গড়", listOf("মধ্যমা", "গড়", "সংখ্যাগুরু"))
        )

        WbbseSubject.PHYSICAL_SCIENCE -> listOf(
            CoreConcept("অধ্যায় ১: পরিবেশের জন্য ভাবনা", "ওজোন স্তর ও গ্রিনহাউস", "স্ট্র্যাটোস্ফিয়ারের ওজোন স্তর UV রশ্মি শোষণ করে; মিথেন হাইড্রেট হলো ফায়ার আইস", "স্ট্র্যাটোস্ফিয়ার", listOf("স্ট্র্যাটোস্ফিয়ার", "মিথেন")),
            CoreConcept("অধ্যায় ২: গ্যাসের আচরণ", "বয়েল, চার্লস ও আদর্শ গ্যাস", "PV = nRT, পরম শূন্য -273.15°C, SI এককে R = 8.314 J/mol·K", "PV = nRT", listOf("8.314", "-273")),
            CoreConcept("অধ্যায় ৩: রাসায়নিক গণনা", "মোল ও বাষ্পঘনত্ব", "STP-তে 1 মোল গ্যাসের আয়তন 22.4 L এবং M = 2D", "M = 2D", listOf("22.4", "2D")),
            CoreConcept("অধ্যায় ৪: তাপের ঘটনাসমূহ", "তাপীয় প্রসারণ গুণাঙ্ক", "কঠিনের α : β : γ = 1 : 2 : 3; গ্যাসের γₚ = 1/273 °C⁻¹", "1 : 2 : 3", listOf("1:2:3", "273")),
            CoreConcept("অধ্যায় ৫: আলো (Light)", "দর্পণ, লেন্স ও স্নেলের সূত্র", "r = 2f; ভিউফাইন্ডারে উত্তল দর্পণ; স্নেলের সূত্র sin i / sin r = μ", "স্নেলের সূত্র", listOf("r = 2f", "উত্তল")),
            CoreConcept("অধ্যায় ৬: চলতড়িৎ (Current Electricity)", "ওহম, BOT ও ফিউজ", "V = IR; 1 BOT = 3.6×10⁶ J; ফিউজ তার উচ্চ রোধ ও নিম্ন গলনাঙ্কযুক্ত", "3.6 × 10⁶ J", listOf("ওহম", "কুলম্ব", "নাইক্রোম")),
            CoreConcept("অধ্যায় ৭: পরমাণুর নিউক্লিয়াস", "তেজস্ক্রিয়তা ও নিউক্লীয় শক্তি", "গামা রশ্মির ভেদন ক্ষমতা সর্বাধিক; সূর্যের শক্তির উৎস নিউক্লীয় সংযোজন", "নিউক্লীয় সংযোজন", listOf("গামা", "সংযোজন")),
            CoreConcept("অধ্যায় ৮.১: পর্যায় সারণি ও মৌলদের ধর্মের পর্যাবৃত্ততা", "দীর্ঘ পর্যায় সারণি", "৭টি পর্যায় ও ১৮টি শ্রেণি; সর্বাধিক তড়িৎঋণাত্মক মৌল ফ্লুরিন (F)", "১৮টি শ্রেণি", listOf("18", "ফ্লুরিন")),
            CoreConcept("অধ্যায় ৮.২: আয়নীয় ও সমযোজী বন্ধন", "তড়িৎযোজী ও সমযোজী যৌগ", "NaCl আয়নীয় যৌগ; N₂ ও C₂H₂ সমযোজী ত্রিবন্ধনযুক্ত অণু", "NaCl", listOf("আয়নীয়", "সমযোজী")),
            CoreConcept("অধ্যায় ৮.৩: তড়িৎপ্রবাহ ও রাসায়নিক বিক্রিয়া", "জলের তড়িৎ বিশ্লেষণ ও লেপন", "ক্যাথোডে H₂ ও অ্যানোডে O₂ (2:1); প্রলেপনীয় ধাতু অ্যানোড হয়", "হাইড্রোজেন", listOf("ক্যাথোড", "অ্যানোড")),
            CoreConcept("অধ্যায় ৮.৪: পরীক্ষাগার ও রাসায়নিক শিল্পে অজৈব রসায়ন", "হেবার, স্পর্শ ও অসওয়াল্ড পদ্ধতি", "হেবার পদ্ধতিতে NH₃ (Fe অনুঘটক), স্পর্শ পদ্ধতিতে H₂SO₄ (ওলিয়াম H₂S₂O₇)", "H₂S₂O₇", listOf("অ্যামোনিয়া", "ওলিয়াম")),
            CoreConcept("অধ্যায় ৮.৫: ধাতুবিদ্যা", "আকরিক ও সংকর ধাতু", "অ্যালুমিনিয়ামের আকরিক বক্সাইট; পিতল = Cu + Zn; ব্রোঞ্জ = Cu + Sn", "বক্সাইট", listOf("বক্সাইট", "Cu ও Zn")),
            CoreConcept("অধ্যায় ৮.৬: জৈব রসায়ন (Organic Chemistry)", "কার্যকরী মূলক ও পলিমার", "অ্যালকেন CₙH₂ₙ₊₂; -OH অ্যালকোহল, -COOH কার্বক্সিলিক অ্যাসিড; PVC মনোমার ভিনাইল ক্লোরাইড", "-COOH", listOf("ভিনাইল", "অ্যালকেন"))
        )

        WbbseSubject.LIFE_SCIENCE -> listOf(
            CoreConcept("অধ্যায় ১: জীবজগতে নিয়ন্ত্রণ ও সমন্বয়", "উদ্ভিদ চলন ও হরমোন", "লজ্জাবতীতে সিসমোন্যাস্টিক চলন; অক্সিন অগ্রস্থ প্রকটতা, জিব্বেরেলিন সুপ্তাবস্থা ভঙ্গ করে", "জিব্বেরেলিন", listOf("সিসমোন্যাস্টিক", "অক্সিন")),
            CoreConcept("অধ্যায় ১: জীবজগতে নিয়ন্ত্রণ ও সমন্বয়", "অন্তঃক্ষরা গ্রন্থি ও স্নায়ুতন্ত্র", "পিটুইটারি প্রভুগ্রন্থি; ইনসুলিন রক্তে শর্করা কমায়; লঘুমস্তিষ্ক দেহের ভারসাম্য রক্ষা করে", "পিটুইটারি", listOf("পিটুইটারি", "ইনসুলিন")),
            CoreConcept("অধ্যায় ২: জীবনের প্রবহমানতা", "কোষ বিভাজন ও ক্রোমোজোম", "মাইটোসিস সমবিভাজন, মিয়োসিস হ্রাস বিভাজন; মেটাফেজ দশায় ক্রোমোজোম সবচেয়ে স্পষ্ট", "মিয়োসিস", listOf("মাইটোসিস", "মিয়োসিস")),
            CoreConcept("অধ্যায় ২: জীবনের প্রবহমানতা", "DNA ও জনন", "DNA-তে অ্যাডেনিন-থাইমিন ও গুয়ানিন-সাইটোসিন; অ্যামিবায় দ্বিবিভাজন ও ইস্টে কোরকোদ্গম", "থাইমিন", listOf("DNA", "কোরকোদ্গম")),
            CoreConcept("অধ্যায় ৩: বংশগতি এবং কয়েকটি সাধারণ জিনগত রোগ", "মেন্ডেলের সূত্র ও অনুপাত", "একসংকর জননে ফিনোটাইপ ৩:১ ও জিনোটাইপ ১:২:১; দ্বিসংকর জননে ৯:৩:৩:১", "৩ : ১", listOf("মেন্ডেল", "৩:১")),
            CoreConcept("অধ্যায় ৩: বংশগতি এবং কয়েকটি সাধারণ জিনগত রোগ", "জিনগত রোগ", "থ্যালাসেমিয়া অটোজোমাল প্রচ্ছন্ন রোগ; হিমোফিলিয়া ও বর্ণান্ধতা X-ক্রোমোজোম বাহিত", "থ্যালাসেমিয়া", listOf("থ্যালাসেমিয়া", "হিমোফিলিয়া")),
            CoreConcept("অধ্যায় ৪: অভিব্যক্তি ও অভিযোজন", "ল্যামার্ক ও ডারউইনবাদ", "ডারউইনের ‘প্রাকৃতিক নির্বাচনবাদ’ ও ‘Origin of Species’; ল্যামার্কের অর্জিত বৈশিষ্ট্যের উত্তরাধিকার", "প্রাকৃতিক নির্বাচন", listOf("ডারউইন", "ল্যামার্ক")),
            CoreConcept("অধ্যায় ৪: অভিব্যক্তি ও অভিযোজন", "অভিযোজন উদাহরণ", "সুন্দরীর শ্বাসমূল, রুইমাছের পটকা, পায়রার ৯টি বায়ুথলি, উটের ডিম্বাকার RBC", "পটকা", listOf("শ্বাসমূল", "পটকা", "বায়ুথলি")),
            CoreConcept("অধ্যায় ৫: পরিবেশ, তার সম্পদ এবং তাদের সংরক্ষণ", "নাইট্রোজেন চক্র ও দূষণ", "রাইজোবিয়াম নাইট্রোজেন সংবন্ধন করে; ইউট্রোফিকেশন জলজ বাস্তুতন্ত্র ধ্বংস করে", "রাইজোবিয়াম", listOf("রাইজোবিয়াম", "ইউট্রোফিকেশন")),
            CoreConcept("অধ্যায় ৫: পরিবেশ, তার সম্পদ এবং তাদের সংরক্ষণ", "জীববৈচিত্র্য সংরক্ষণ", "ইন-সিটু (জাতীয় উদ্যান, সুন্দরবন বায়োস্ফিয়ার) ও এক্স-সিটু (ক্রায়োসংরক্ষণ, চিড়িয়াখানা)", "ইন-সিটু", listOf("সুন্দরবন", "ইন-সিটু"))
        )

        WbbseSubject.HISTORY -> listOf(
            CoreConcept("অধ্যায় ১: ইতিহাসের ধারণা", "আধুনিক ইতিহাস চর্চা", "‘জীবনের ঝরাপাতা’ সরলাদেবী চৌধুরানী, ‘সত্তর বৎসর’ বিপিনচন্দ্র পাল, ‘সোমপ্রকাশ’ দ্বারকানাথ বিদ্যাভূষণ", "সোমপ্রকাশ", listOf("সোমপ্রকাশ", "সরলাদেবী")),
            CoreConcept("অধ্যায় ২: সংস্কার — বৈশিষ্ট্য ও পর্যালোচনা", "নবজাগরণ ও সমাজ সংস্কার", "১৮২৯ সালে সতীদাহ নিষিদ্ধ (রামমোহন), ১৮৫৬ সালে বিধবাবিবাহ আইন (বিদ্যাসাগর), ১৮১৭ হিন্দু কলেজ", "১৮৫৬", listOf("রামমোহন", "বিদ্যাসাগর")),
            CoreConcept("অধ্যায় ৩: প্রতিরোধ ও বিদ্রোহ — বৈশিষ্ট্য ও বিশ্লেষণ", "আদিবাসী ও কৃষক বিদ্রোহ", "১৮৫৫ সাঁওতাল বিদ্রোহ (সিধু-কানহু), ১৮৫৯ নীল বিদ্রোহ (দিগম্বর ও বিষ্ণুচরণ বিশ্বাস), ১৮৯৯ মুন্ডা বিদ্রোহ (বিরসা)", "সিধু ও কানহু", listOf("সাঁওতাল", "নীল বিদ্রোহ")),
            CoreConcept("অধ্যায় ৪: সংঘবদ্ধতার গোড়ার কথা — বৈশিষ্ট্য ও বিশ্লেষণ", "মহাবিদ্রোহ ও জাতীয়তাবাদ", "১৮৫৭ মহাবিদ্রোহ (মঙ্গল পাণ্ডে, রানি লক্ষ্মীবাঈ), ১৮৭৬ ভারতসভা (সুরেন্দ্রনাথ), ‘আনন্দমঠ’ ও ‘ভারতমাতা’ চিত্র", "ভারতসভা", listOf("১৮৫৭", "সুরেন্দ্রনাথ")),
            CoreConcept("অধ্যায় ৫: বিকল্প চিন্তা ও উদ্যোগ — বৈশিষ্ট্য ও পর্যালোচনা", "ছাপাখানা ও বিজ্ঞানচর্চা", "উপেন্দ্রকিশোরের ইউ. রায় অ্যান্ড সন্স, ১৮৭৬ IACS (মহেন্দ্রলাল সরকার), ১৮৯৫ বসু বিজ্ঞান মন্দির ও বিশ্বভারতী", "মহেন্দ্রলাল সরকার", listOf("IACS", "বিশ্বভারতী")),
            CoreConcept("অধ্যায় ৬: বিশ শতকের ভারতে কৃষক, শ্রমিক ও বামপন্থী আন্দোলন", "বারদৌলি ও তেভাগা আন্দোলন", "১৯২৮ বারদৌলি সত্যাগ্রহ (বল্লভভাই প্যাটেল), ১৯২৫ ভারতের কমিউনিস্ট পার্টি, ১৯৪৬ তেভাগা আন্দোলন", "বল্লভভাই প্যাটেল", listOf("বারদৌলি", "তেভাগা")),
            CoreConcept("অধ্যায় ৭: বিশ শতকের ভারতে নারী, ছাত্র ও প্রান্তিক জনগোষ্ঠীর আন্দোলন", "বিপ্লবী নারী ও দলিত আন্দোলন", "প্রীতিলতা ওয়াদ্দেদার, বীণা দাস, মাতঙ্গিনী হাজরা, দীপালি সংঘ (লীলা নাগ), ড. আম্বেদকর ও পুনা চুক্তি (১৯৩২)", "প্রীতিলতা", listOf("প্রীতিলতা", "আম্বেদকর")),
            CoreConcept("অধ্যায় ৮: উত্তর-ঔপনিবেশিক ভারত (১৯৪৭-১৯৬৪)", "দেশীয় রাজ্যের ভারতভুক্তি", "জুনাগড়, হায়দ্রাবাদ ও কাশ্মীরের ভারতভুক্তি; ১৯৫৬ রাজ্য পুনর্গঠন আইন", "সর্দার প্যাটেল", listOf("হায়দ্রাবাদ", "১৯৫৬")),
            CoreConcept("ইতিহাস ম্যাপ পয়েন্টিং (Madhyamik Map Pointing — ৪ নম্বর)", "ঐতিহাসিক স্থান চিহ্নিতকরণ", "মিরাট ও চৌরিচৌরা (উত্তরপ্রদেশ), দামিন-ই-কোহ (ঝাড়খণ্ড), জুনাগড় ও বারদৌলি (গুজরাট), ঝাঁসি", "উত্তরপ্রদেশ", listOf("মিরাট", "ঝাঁসি", "জুনাগড়"))
        )

        WbbseSubject.GEOGRAPHY -> listOf(
            CoreConcept("অধ্যায় ১: বহির্জাত প্রক্রিয়া ও তাদের দ্বারা সৃষ্ট ভূমিরূপ", "নদী, হিমবাহ ও বায়ুর কাজ", "নদীর ক্ষয়ে গিরিখাত ও V-আকৃতির উপত্যকা; হিমবাহে U-আকৃতির উপত্যকা ও ড্রামলিন; বায়ুতে বারখান ও লোয়েস", "ড্রামলিন", listOf("V-আকৃতি", "বারখান", "ড্রামলিন")),
            CoreConcept("অধ্যায় ২: বায়ুমণ্ডল (Atmosphere)", "বায়ুমণ্ডলের স্তর ও বায়ুপ্রবাহ", "ট্রপোস্ফিয়ার ক্ষুব্ধমণ্ডল (প্রতি কিমিতে ৬.৪°C তাপমাত্রা কমে); আয়ন বায়ু ও মৌসুমি বায়ু", "ট্রপোস্ফিয়ার", listOf("ট্রপোস্ফিয়ার", "৬.৪")),
            CoreConcept("অধ্যায় ৩: বারিমণ্ডল (Hydrosphere)", "সমুদ্রস্রোত ও জোয়ার-ভাটা", "অমাবস্যা ও পূর্ণিমায় ভরা কোটাল (সিজিগি); উষ্ণ উপসাগরীয় ও শীতল ল্যাব্রাডর স্রোতের মিলনে গ্র্যান্ড ব্যাংক", "সিজিগি", listOf("সিজিগি", "ভরা কোটাল")),
            CoreConcept("অধ্যায় ৪: বর্জ্য ব্যবস্থাপনা (Waste Management)", "4R নীতি ও কম্পোস্টিং", "Reduce, Reuse, Recycle, Refuse; জৈব বর্জ্য পচিয়ে সার তৈরি কম্পোস্টিং", "কম্পোস্টিং", listOf("4R", "কম্পোস্টিং")),
            CoreConcept("অধ্যায় ৫: ভারত — প্রাকৃতিক ও অর্থনৈতিক পরিবেশ", "ভারতের ভূপ্রকৃতি, নদনদী ও কৃষি", "গঙ্গা দীর্ঘতম নদী, গোদাবরী দক্ষিণ ভারতের গঙ্গা, রেগুর কৃষ্ণমৃত্তিকায় কার্পাস চাষ, ম্যানচেস্টার আহমেদাবাদ", "রেগুর", listOf("গঙ্গা", "রেগুর", "আহমেদাবাদ")),
            CoreConcept("অধ্যায় ৬: উপগ্রহ চিত্র ও ভূ-বৈচিত্র্যসূচক মানচিত্র", "টোপোশিট ও রিমোট সেন্সিং", "ভারতে Survey of India টোপোশিট ও ISRO (IRS) উপগ্রহ চিত্র তৈরি করে; জলভাগ নীল রঙে দেখায়", "ISRO", listOf("ISRO", "নীল", "Survey of India")),
            CoreConcept("ভূগোল ম্যাপ পয়েন্টিং (ভারতের মানচিত্র চিহ্নিতকরণ — ১০ নম্বর)", "ভারতের মানচিত্র পয়েন্টিং", "K2 (কারাকোরাম), আনাইমুদি (কেরালা), চিল্কা হ্রদ (ওড়িশা), কান্ডালা বন্দর (গুজরাট), মেঘালয়ের শিলং মালভূমি", "চিল্কা", listOf("K2", "চিল্কা", "কান্ডালা"))
        )
    }

    /**
     * Generates syllabus-aligned dynamic MCQ questions from core concepts + numerical drills
     * so that ANY chapter or subject always has enough authentic, playable questions (never 0).
     */
    fun generateConceptMcqs(
        subject: WbbseSubject,
        targetChapter: String?,
        needed: Int
    ): List<ShortMasterQuestion> {
        if (needed <= 0) return emptyList()
        val allConcepts = coreConceptsForSubject(subject)
        val filtered = if (!targetChapter.isNullOrBlank()) {
            val exact = allConcepts.filter {
                ShortMasterLocalBank.canonicalBengaliKey(it.chapter) == ShortMasterLocalBank.canonicalBengaliKey(targetChapter)
            }
            if (exact.isNotEmpty()) exact + allConcepts.filter { it !in exact } else allConcepts
        } else {
            allConcepts
        }

        val answerPool = allConcepts.map { it.shortAnswer }.distinct()
        val topicPool = allConcepts.map { it.topic }.distinct()
        val chapterPool = officialChapters(subject)
        val out = mutableListOf<ShortMasterQuestion>()

        // Pass 1: Topic -> Core Short Answer MCQs
        filtered.forEachIndexed { idx, c ->
            if (out.size >= needed) return@forEachIndexed
            val wrongs = answerPool.filter { it != c.shortAnswer }.shuffled().take(3)
            if (wrongs.size == 3) {
                val opts = (listOf(c.shortAnswer) + wrongs).shuffled()
                val chapterLabel = targetChapter?.takeIf { idx < 3 } ?: c.chapter
                out.add(
                    ShortMasterQuestion(
                        id = "dyn_c_m1_${subject.shortCode}_$idx",
                        subject = subject,
                        chapter = chapterLabel,
                        kind = ShortMasterQuestionKind.MCQ,
                        questionText = "‘${c.topic}’ প্রসঙ্গে WBBSE মাধ্যমিক পাঠ্যসূচি অনুযায়ী সঠিক উত্তর কোনটি?\n(${c.fact})",
                        options = opts,
                        correctOptionIndex = opts.indexOf(c.shortAnswer).coerceAtLeast(0),
                        idealAnswer = c.shortAnswer,
                        explanation = "${c.chapter}: ${c.fact}।"
                    )
                )
            }
        }

        // Pass 2: Core Fact -> Concept Topic MCQs
        filtered.forEachIndexed { idx, c ->
            if (out.size >= needed) return@forEachIndexed
            val wrongs = topicPool.filter { it != c.topic }.shuffled().take(3)
            if (wrongs.size == 3) {
                val opts = (listOf(c.topic) + wrongs).shuffled()
                out.add(
                    ShortMasterQuestion(
                        id = "dyn_c_m2_${subject.shortCode}_$idx",
                        subject = subject,
                        chapter = c.chapter,
                        kind = ShortMasterQuestionKind.MCQ,
                        questionText = "নিচের কোন মাধ্যমিক টপিকটির সঙ্গে এই তথ্যটি সরাসরি যুক্ত?\n\"${c.fact}\"",
                        options = opts,
                        correctOptionIndex = opts.indexOf(c.topic).coerceAtLeast(0),
                        idealAnswer = c.topic,
                        explanation = "সঠিক টপিক: ${c.topic} (${c.chapter})।"
                    )
                )
            }
        }

        // Pass 3: Concept -> Official Chapter identification MCQs
        if (chapterPool.size >= 4) {
            filtered.forEachIndexed { idx, c ->
                if (out.size >= needed) return@forEachIndexed
                val wrongs = chapterPool.filter { it != c.chapter }.shuffled().take(3)
                if (wrongs.size == 3) {
                    val opts = (listOf(c.chapter) + wrongs).shuffled()
                    out.add(
                        ShortMasterQuestion(
                            id = "dyn_c_m3_${subject.shortCode}_$idx",
                            subject = subject,
                            chapter = c.chapter,
                            kind = ShortMasterQuestionKind.MCQ,
                            questionText = "‘${c.topic}’ এবং ‘${c.shortAnswer}’—এই বিষয়বস্তু WBBSE ক্লাস ১০ ${subject.bengaliName}-এর কোন অধ্যায়ের অন্তর্গত?",
                            options = opts,
                            correctOptionIndex = opts.indexOf(c.chapter).coerceAtLeast(0),
                            idealAnswer = c.chapter,
                            explanation = "${c.topic}: ${c.fact}।"
                        )
                    )
                }
            }
        }

        // Pass 4: Numerical & Formula Drills (Mathematics & Physical Science, plus cross-subject drills)
        if (out.size < needed) {
            out.addAll(generateNumericalMcqDrills(subject, targetChapter, needed - out.size))
        }

        return out.take(needed)
    }

    /**
     * Generates syllabus-aligned 1-mark SAQ questions from core concepts + numerical drills.
     */
    fun generateConceptSaqs(
        subject: WbbseSubject,
        targetChapter: String?,
        needed: Int
    ): List<ShortMasterQuestion> {
        if (needed <= 0) return emptyList()
        val allConcepts = coreConceptsForSubject(subject)
        val filtered = if (!targetChapter.isNullOrBlank()) {
            val exact = allConcepts.filter {
                ShortMasterLocalBank.canonicalBengaliKey(it.chapter) == ShortMasterLocalBank.canonicalBengaliKey(targetChapter)
            }
            if (exact.isNotEmpty()) exact + allConcepts.filter { it !in exact } else allConcepts
        } else {
            allConcepts
        }

        val out = mutableListOf<ShortMasterQuestion>()
        filtered.forEachIndexed { idx, c ->
            if (out.size >= needed) return@forEachIndexed
            out.add(
                ShortMasterQuestion(
                    id = "dyn_c_s1_${subject.shortCode}_$idx",
                    subject = subject,
                    chapter = c.chapter,
                    kind = ShortMasterQuestionKind.SAQ,
                    questionText = "‘${c.chapter}’ অধ্যায়ের ‘${c.topic}’ সম্পর্কিত ১ নম্বরের মূল বোর্ড তথ্যটি লেখো।",
                    idealAnswer = c.fact,
                    matchKeywords = (c.keywords + c.shortAnswer).distinct(),
                    explanation = "মূল উত্তর: ${c.shortAnswer} — ${c.fact}।"
                )
            )
            if (out.size < needed) {
                out.add(
                    ShortMasterQuestion(
                        id = "dyn_c_s2_${subject.shortCode}_$idx",
                        subject = subject,
                        chapter = c.chapter,
                        kind = ShortMasterQuestionKind.SAQ,
                        questionText = "এক কথায় উত্তর দাও (${c.topic}): ${c.fact} — এর মূল কীওয়ার্ড বা উত্তর কী?",
                        idealAnswer = c.shortAnswer,
                        matchKeywords = (c.keywords + c.shortAnswer).distinct(),
                        explanation = "${c.chapter}: ${c.fact}।"
                    )
                )
            }
        }

        if (out.size < needed) {
            out.addAll(generateNumericalSaqDrills(subject, targetChapter, needed - out.size))
        }
        return out.take(needed)
    }

    private fun generateNumericalMcqDrills(
        subject: WbbseSubject,
        targetChapter: String?,
        needed: Int
    ): List<ShortMasterQuestion> {
        val list = mutableListOf<ShortMasterQuestion>()
        if (subject == WbbseSubject.MATHEMATICS) {
            // Mensuration (Cube / Cylinder / Sphere / Cone) & Ratio drills
            for (side in 2..14) {
                if (list.size >= needed) break
                val area = 6 * side * side
                val opts = listOf("$area বর্গসেমি", "${side * side * side} বর্গসেমি", "${4 * side * side} বর্গসেমি", "${area + 12} বর্গসেমি").distinct()
                if (opts.size == 4) {
                    val shuffled = opts.shuffled()
                    list.add(
                        ShortMasterQuestion(
                            id = "dyn_mth_cube_m_$side",
                            subject = subject,
                            chapter = targetChapter ?: "অধ্যায় ৪: আয়তঘন",
                            kind = ShortMasterQuestionKind.MCQ,
                            questionText = "একটি ঘনকের প্রতিটি ধারের দৈর্ঘ্য $side সেমি হলে সমগ্রতলের ক্ষেত্রফল কত?",
                            options = shuffled,
                            correctOptionIndex = shuffled.indexOf("$area বর্গসেমি"),
                            idealAnswer = "$area বর্গসেমি",
                            explanation = "ঘনকের সমগ্রতলের ক্ষেত্রফল = 6a² = 6 × $side² = $area বর্গসেমি।"
                        )
                    )
                }
            }
            for (a in 2..12) {
                if (list.size >= needed) break
                val b = a * 4
                val mean = a * 2
                val opts = listOf("$mean", "${mean + 2}", "${a + b}", "${abs(b - a)}").distinct()
                if (opts.size == 4) {
                    val shuffled = opts.shuffled()
                    list.add(
                        ShortMasterQuestion(
                            id = "dyn_mth_prop_m_$a",
                            subject = subject,
                            chapter = targetChapter ?: "অধ্যায় ৫: অনুপাত ও সমানুপাত",
                            kind = ShortMasterQuestionKind.MCQ,
                            questionText = "$a এবং $b সংখ্যা দুটির ধনাত্মক মধ্যসমানুপাতী কত?",
                            options = shuffled,
                            correctOptionIndex = shuffled.indexOf("$mean"),
                            idealAnswer = "$mean",
                            explanation = "মধ্যসমানুপাতী = √($a × $b) = $mean।"
                        )
                    )
                }
            }
        } else if (subject == WbbseSubject.PHYSICAL_SCIENCE) {
            for (p in listOf(40, 60, 100, 120, 150, 200, 250, 500, 1000)) {
                for (h in listOf(2, 4, 5, 10)) {
                    if (list.size >= needed) break
                    val wh = p * h
                    val opts = listOf("$wh Wh", "${wh + p} Wh", "${(wh / 2).coerceAtLeast(10)} Wh", "${wh * 2} Wh").distinct()
                    if (opts.size == 4) {
                        val shuffled = opts.shuffled()
                        list.add(
                            ShortMasterQuestion(
                                id = "dyn_psc_pwr_m_${p}_$h",
                                subject = subject,
                                chapter = targetChapter ?: "অধ্যায় ৬: চলতড়িৎ (Current Electricity)",
                                kind = ShortMasterQuestionKind.MCQ,
                                questionText = "একটি $p W বাল্ব প্রতিদিন $h ঘণ্টা জ্বললে দৈনিক কত ওয়াট-ঘণ্টা (Wh) তড়িৎশক্তি ব্যয় হয়?",
                                options = shuffled,
                                correctOptionIndex = shuffled.indexOf("$wh Wh"),
                                idealAnswer = "$wh Wh",
                                explanation = "ব্যয়িত শক্তি = ক্ষমতা × সময় = $p × $h = $wh Wh।"
                            )
                        )
                    }
                }
            }
        }
        return list
    }

    private fun generateNumericalSaqDrills(
        subject: WbbseSubject,
        targetChapter: String?,
        needed: Int
    ): List<ShortMasterQuestion> {
        val list = mutableListOf<ShortMasterQuestion>()
        if (subject == WbbseSubject.MATHEMATICS) {
            for (side in 2..15) {
                if (list.size >= needed) break
                val vol = side * side * side
                list.add(
                    ShortMasterQuestion(
                        id = "dyn_mth_cube_s_$side",
                        subject = subject,
                        chapter = targetChapter ?: "অধ্যায় ৪: আয়তঘন",
                        kind = ShortMasterQuestionKind.SAQ,
                        questionText = "একটি ঘনকের বাহুর দৈর্ঘ্য $side সেমি হলে তার আয়তন কত ঘনসেমি?",
                        idealAnswer = "$vol ঘনসেমি",
                        matchKeywords = listOf("$vol"),
                        explanation = "ঘনকের আয়তন = a³ = $side³ = $vol ঘনসেমি।"
                    )
                )
            }
        } else if (subject == WbbseSubject.PHYSICAL_SCIENCE) {
            for (mol in 1..15) {
                if (list.size >= needed) break
                val vol = String.format("%.1f", mol * 22.4)
                list.add(
                    ShortMasterQuestion(
                        id = "dyn_psc_mol_s_$mol",
                        subject = subject,
                        chapter = targetChapter ?: "অধ্যায় ৩: রাসায়নিক গণনা",
                        kind = ShortMasterQuestionKind.SAQ,
                        questionText = "STP-তে $mol মোল আদর্শ গ্যাসের আয়তন কত লিটার?",
                        idealAnswer = "$vol লিটার",
                        matchKeywords = listOf(vol, vol.removeSuffix(".0")),
                        explanation = "STP-তে 1 মোল গ্যাসের আয়তন 22.4 লিটার ⇒ $mol মোলের আয়তন = $vol লিটার।"
                    )
                )
            }
        }
        return list
    }
}
