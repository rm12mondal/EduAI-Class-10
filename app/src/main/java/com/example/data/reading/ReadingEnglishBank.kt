package com.example.data.reading

import com.example.model.ReadingChapterContent
import com.example.model.ReadingDiagramType
import com.example.model.ReadingQuizItem
import com.example.model.ReadingSegment
import com.example.model.VoiceSpeakerRole
import com.example.model.WbbseSubject

/**
 * Complete Official WBBSE Class 10 English (Bliss) Reading Bank.
 * ALL 8 lessons listed individually (Lesson 1 through Lesson 8 — zero merged lessons!)
 * with English audio text, 1-tap line-by-line Bengali translation + Bengali audio,
 * key line meanings, chapter quizzes, and 2D scene illustrations.
 */
internal object ReadingEnglishBank {

    val chapters: List<ReadingChapterContent> by lazy {
        listOf(
            // Lesson 1: Father's Help
            ReadingChapterContent(
                id = "en_01_fathers_help",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 1,
                title = "Lesson 1: Father's Help",
                categoryTag = "Prose • Unit 1–3",
                authorOrPoet = "R. K. Narayan",
                sourceInfo = "Source: 'Malgudi Days'",
                summaryBn = "সোমবার স্কুলে না যাওয়ার জন্য স্বামীর মাথাব্যথার অজুহাত, বাবার কড়া চিঠি এবং শিক্ষক স্যামুয়েলের প্রতি স্বামীর বিবেকদংশনের হাস্যরসাত্মক ও মানবিক গল্প।",
                diagramType = ReadingDiagramType.LIT_VILLAGE_WRITER,
                diagramCaptionBn = "মালগুড়ি শহরের স্কুলের দিন, বাবার চিঠি ও স্বামীর উপলব্ধি",
                segments = listOf(
                    ReadingSegment(
                        id = "en1_1",
                        text = "Lying in bed, Swami realized with a shudder that it was Monday morning. At nine o'clock Swaminathan wailed, 'I have a headache.'",
                        bengaliTranslation = "বিছানায় শুয়ে স্বামী কেঁপে উঠে বুঝল যে আজ সোমবার সকাল। সকাল ন'টায় স্বামীনাথন কঁকিয়ে উঠল, 'আমার মাথা ব্যথা করছে।'",
                        keyLineMeaning = "সোমবার স্কুলের ভয়ে স্বামীর অজুহাত তৈরির শুরু।"
                    ),
                    ReadingSegment(
                        id = "en1_2",
                        text = "Father's behaviour took an unexpected turn. He proposed to send a letter with Swami to the headmaster, describing Samuel as a very angry teacher.",
                        bengaliTranslation = "বাবার আচরণ অপ্রত্যাশিত মোড় নিল। তিনি স্বামীর হাতে প্রধানশিক্ষকের কাছে একটি চিঠি পাঠানোর প্রস্তাব দিলেন, যেখানে স্যামুয়েলকে খুব রাগী শিক্ষক হিসেবে বর্ণনা করা হলো।",
                        keyLineMeaning = "মিথ্যা অজুহাতের ফলস্বরূপ স্বামী বিপদে পড়ে যায়।"
                    ),
                    ReadingSegment(
                        id = "en1_3",
                        text = "As he approached the yellow building, Swami felt dizzy with confusion. He felt he was the worst boy on earth because Samuel was actually very friendly and gentle.",
                        bengaliTranslation = "হলুদ স্কুলবাড়িটির কাছে পৌঁছাতেই স্বামী বিভ্রান্তিতে মাথা ঘুরে গেল। সে নিজেকে পৃথিবীর সবচেয়ে খারাপ ছেলে ভাবল, কারণ স্যামুয়েল আসলে অত্যন্ত বন্ধুত্বপূর্ণ ও ভদ্র ছিলেন।",
                        keyLineMeaning = "স্বামীর বিবেকদংশন — নির্দোষ শিক্ষক স্যামুয়েলের বিরুদ্ধে মিথ্যা অভিযোগের অনুতাপ।"
                    ),
                    ReadingSegment(
                        id = "en1_4",
                        text = "When Swami reached the headmaster's room at the end of the day, the peon told him the headmaster was on a week's leave. Father snatched the letter away and tore it up.",
                        bengaliTranslation = "দিনের শেষে স্বামী প্রধানশিক্ষকের ঘরে পৌঁছালে পিওন জানাল প্রধানশিক্ষক এক সপ্তাহের ছুটিতে আছেন। বাবা চিঠিটি ছিনিয়ে নিয়ে ছিঁড়ে ফেললেন।",
                        keyLineMeaning = "গল্পের চমকপ্রদ সমাপ্তি — 'You deserve your Samuel'!"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en1_q1", true, "Who is the author of 'Father's Help'?", listOf("Ruskin Bond", "R. K. Narayan", "Ted Hughes", "John Masefield"), 1, "R. K. Narayan", "'Father's Help' গল্পটি আর. কে. নারায়ণের 'Malgudi Days' থেকে গৃহীত।"),
                    ReadingQuizItem("en1_q2", true, "At what time did Swami complain of a headache?", listOf("Eight o'clock", "Nine o'clock", "Nine-thirty", "Ten o'clock"), 1, "Nine o'clock", "সকাল ৯টায় স্বামী মাথাব্যথার অজুহাত দিয়েছিল।"),
                    ReadingQuizItem("en1_q3", true, "Why could Swami not deliver the letter to the headmaster?", listOf("He lost it", "The headmaster was on a week's leave", "Samuel took it", "School was closed"), 1, "The headmaster was on a week's leave", "প্রধানশিক্ষক এক সপ্তাহের ছুটিতে ছিলেন।")
                )
            ),

            // Lesson 2: Fable
            ReadingChapterContent(
                id = "en_02_fable",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 2,
                title = "Lesson 2: Fable",
                categoryTag = "Poem",
                authorOrPoet = "Ralph Waldo Emerson",
                sourceInfo = "Source: Emerson's Poems",
                summaryBn = "বিশাল পাহাড় ও ছোট্ট কাঠবিড়ালির তর্কের মাধ্যমে পৃথিবীর প্রতিটি প্রাণীর নিজস্ব গুরুত্ব ও প্রতিভার অপূর্ব বার্তা।",
                diagramType = ReadingDiagramType.LIT_VILLAGE_WRITER,
                diagramCaptionBn = "পর্বত ও ছোট্ট কাঠবিড়ালি (Bun) — 'Talents differ; all is well and wisely put'",
                segments = listOf(
                    ReadingSegment(
                        id = "en2_1",
                        text = "The mountain and the squirrel had a quarrel: And the former called the latter 'Little Prig'.",
                        bengaliTranslation = "পাহাড় আর কাঠবিড়ালির মধ্যে ঝগড়া হলো: আর প্রথমজন (পাহাড়) দ্বিতীয়জনকে (কাঠবিড়ালিকে) বলল 'ছোট্ট নীতিবাগীশ'।",
                        keyLineMeaning = "বিশাল পাহাড়ের অহংকার ও তুচ্ছতাচ্ছিল্য।"
                    ),
                    ReadingSegment(
                        id = "en2_2",
                        text = "Bun replied, 'You are doubtless very big; But all sorts of things and weather must be taken in together, to make up a year and a sphere.'",
                        bengaliTranslation = "কাঠবিড়ালি (বান) উত্তর দিল, 'তুমি নিঃসন্দেহে অনেক বড়; কিন্তু একটা বছর ও পৃথিবী গড়ে তুলতে সব ধরনের জিনিস ও আবহাওয়াকে একসঙ্গে নিতে হয়।'",
                        keyLineMeaning = "পৃথিবীতে ছোটো-বড় সবকিছুরই সমান প্রয়োজন রয়েছে।"
                    ),
                    ReadingSegment(
                        id = "en2_3",
                        text = "'If I am not so large as you, you are not so small as I, and not half so spry. Talents differ; all is well and wisely put; If I cannot carry forests on my back, neither can you crack a nut.'",
                        bengaliTranslation = "'আমি যদি তোমার মতো বড় না হই, তুমিও তো আমার মতো ছোটো নও, আর আমার অর্ধেক চটপটেও নও। প্রতিভা ভিন্ন হয়; সবকিছুই সুন্দর ও বুদ্ধিমত্তার সাথে সাজানো; আমি যদি পিঠে অরণ্য বইতে না পারি, তুমিও তো একটা বাদাম ভাঙতে পারো না।'",
                        keyLineMeaning = "প্রত্যেকের প্রতিভা আলাদা — কাউকে ছোটো করে দেখা উচিত নয়।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en2_q1", true, "Who wrote the poem 'Fable'?", listOf("William Cowper", "Ralph Waldo Emerson", "Ted Hughes", "John Masefield"), 1, "Ralph Waldo Emerson", "'Fable' কবিতাটির কবি রাল্ফ ওয়াল্ডো এমারসন।"),
                    ReadingQuizItem("en2_q2", true, "What did the mountain call the squirrel?", listOf("Little Nut", "Little Prig", "Little Bun", "Small Forest"), 1, "Little Prig", "পাহাড় কাঠবিড়ালিকে 'Little Prig' বলেছিল।"),
                    ReadingQuizItem("en2_q3", true, "What can the squirrel do that the mountain cannot?", listOf("Carry forests", "Make a track", "Crack a nut", "Control weather"), 2, "Crack a nut", "কাঠবিড়ালি বাদাম ভাঙতে পারে, যা বিশাল পাহাড় পারে না।")
                )
            ),

            // Lesson 3: The Passing Away of Bapu
            ReadingChapterContent(
                id = "en_03_passing_away_bapu",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 3,
                title = "Lesson 3: The Passing Away of Bapu",
                categoryTag = "Prose • Memoir",
                authorOrPoet = "Nayantara Sehgal",
                sourceInfo = "Source: 'Prison and Chocolate Cake'",
                summaryBn = "১৯৪৮ সালের ৩০ জানুয়ারি মহাত্মা গান্ধী (বাপু)-র প্রয়াণে সমগ্র ভারতের শোক, পদযাত্রা, এলাহাবাদে চিতাভস্ম বিসর্জন এবং বাপুর আদর্শে নতুন শপথ।",
                diagramType = ReadingDiagramType.LIT_HEROIC_FREEDOM,
                diagramCaptionBn = "মহাত্মা গান্ধী (বাপু)-র মহাপ্রয়াণ ও ভারতের শোকযাত্রার স্মৃতিকথা",
                segments = listOf(
                    ReadingSegment(
                        id = "en3_1",
                        text = "I was having tea at home on the evening of 30th January, 1948, when I was called to Birla House by an urgent telephone. Gandhiji had been shot on his way to a prayer meeting.",
                        bengaliTranslation = "১৯৪৮ সালের ৩০শে জানুয়ারি সন্ধ্যায় আমি বাড়িতে চা খাচ্ছিলাম, তখন একটি জরুরি টেলিফোনে আমাকে বিড়লা হাউসে ডাকা হলো। প্রার্থনা সভায় যাওয়ার পথে গান্ধীজিকে গুলি করা হয়েছে।",
                        keyLineMeaning = "বাপুর প্রয়াণের আকস্মিক ও মর্মান্তিক সংবাদ।"
                    ),
                    ReadingSegment(
                        id = "en3_2",
                        text = "To walk is to make slow progress. It is to think with clarity and closely look at all that is around you. For the average Indian, walking was often the only way open.",
                        bengaliTranslation = "হাঁটা মানে ধীরে ধীরে এগোনো। এর অর্থ স্পষ্টভাবে চিন্তা করা এবং চারপাশের সবকিছু কাছ থেকে দেখা। সাধারণ ভারতীয়দের কাছে হাঁটাই ছিল একমাত্র উপায়।",
                        keyLineMeaning = "বাপুর সাথে হাঁটার গভীর অর্থ ও সাধারণ মানুষের সাথে তাঁর একাত্মতা।"
                    ),
                    ReadingSegment(
                        id = "en3_3",
                        text = "The ashes were immersed in the Ganges at Allahabad. Back in Delhi, I felt at sea — yet I knew Bapu's India would continue to live in his children.",
                        bengaliTranslation = "এলাহাবাদে গঙ্গায় চিতাভস্ম বিসর্জন দেওয়া হলো। দিল্লিতে ফিরে নিজেকে অসহায় মনে হলেও আমি জানতাম বাপুর ভারত তাঁর সন্তানদের মধ্যেই চিরকাল বেঁচে থাকবে।",
                        keyLineMeaning = "বাপুর আদর্শ ও মূল্যবোধের অমরত্ব।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en3_q1", true, "Who is the author of 'The Passing Away of Bapu'?", listOf("Sarojini Naidu", "Nayantara Sehgal", "Lucy Maud Montgomery", "Arundhati Roy"), 1, "Nayantara Sehgal", "নয়নতারা সায়গল তাঁর স্মৃতিকথা 'Prison and Chocolate Cake'-এ এটি লিখেছেন।"),
                    ReadingQuizItem("en3_q2", true, "On which date was Gandhiji shot?", listOf("15th August, 1947", "30th January, 1948", "26th January, 1950", "2nd October, 1948"), 1, "30th January, 1948", "৩০ জানুয়ারি ১৯৪৮ সন্ধ্যায় বিড়লা হাউসে গান্ধীজি গুলিবিদ্ধ হন।"),
                    ReadingQuizItem("en3_q3", true, "Where were Gandhiji's ashes immersed?", listOf("Varanasi", "Haridwar", "Allahabad", "Kolkata"), 2, "Allahabad", "এলাহাবাদে গঙ্গায় বাপুর চিতাভস্ম বিসর্জন দেওয়া হয়েছিল।")
                )
            ),

            // Lesson 4: My Own True Family
            ReadingChapterContent(
                id = "en_04_my_own_true_family",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 4,
                title = "Lesson 4: My Own True Family",
                categoryTag = "Poem",
                authorOrPoet = "Ted Hughes",
                sourceInfo = "Ecological Awareness Poem",
                summaryBn = "ওক অরণ্যে এক বৃদ্ধার জাদু-ব্যাগে কবির স্বপ্নদর্শন, ওক গাছদের শপথ ('একটি ওক কাটলে দুটি চারা লাগাও') এবং অরণ্যের সাথে মানুষের গভীর আত্মীয়তা।",
                diagramType = ReadingDiagramType.LIT_RIVER_SEA_NATURE,
                diagramCaptionBn = "ওক অরণ্যের স্বপ্নদর্শন — 'Unless you make a promise now — whenever you see an oak-tree felled, swear now you will plant two'",
                segments = listOf(
                    ReadingSegment(
                        id = "en4_1",
                        text = "Once I crept in an oakwood — I was looking for a stag. I met an old woman there — all knobbly stick and rag.",
                        bengaliTranslation = "একবার আমি চুপিচুপি এক ওক বনে ঢুকলাম — আমি একটি হরিণ খুঁজছিলাম। সেখানে এক বৃদ্ধার সাথে দেখা হলো — হাতে গাঁটওয়ালা লাঠি আর পরনে ছেঁড়া কাপড়।",
                        keyLineMeaning = "প্রকৃতির রহস্যময় জগতে কবির প্রবেশ।"
                    ),
                    ReadingSegment(
                        id = "en4_2",
                        text = "She opened up her little bag and I came twice awake — surrounded by a staring tribe and me tied to a stake. They said: 'We are the oak-trees and your own true family.'",
                        bengaliTranslation = "তিনি তাঁর ছোট্ট ব্যাগ খুললেন আর আমি যেন দ্বিতীয়বার জেগে উঠলাম — চারদিকে তাকিয়ে থাকা ওক গাছের গোষ্ঠী আর আমি খুঁটিতে বাঁধা। তারা বলল: 'আমরা ওক গাছ, আর আমরাই তোমার আসল পরিবার।'",
                        keyLineMeaning = "গাছপালার প্রতি মানুষের নির্মম উদাসীনতা ও প্রকৃতির সাথে প্রকৃত বন্ধন।"
                    ),
                    ReadingSegment(
                        id = "en4_3",
                        text = "'Whenever you see an oak-tree felled, swear now you will plant two.' When I came out of the oakwood, my walk was the walk of a human child, but my heart was a tree.",
                        bengaliTranslation = "'যখনই কোনো ওক গাছ কাটতে দেখবে, শপথ করো তুমি দুটি চারা লাগাবে।' যখন ওক বন থেকে বেরোলাম, আমার হাঁটা ছিল মানবশিশুর, কিন্তু আমার হৃদয় হয়ে গিয়েছিল একটি বৃক্ষ।",
                        keyLineMeaning = "বৃক্ষরোপণ ও পরিবেশ রক্ষার চিরন্তন অঙ্গীকার।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en4_q1", true, "Who composed 'My Own True Family'?", listOf("John Masefield", "Ted Hughes", "William Cowper", "R. W. Emerson"), 1, "Ted Hughes", "টেড হিউজ এই পরিবেশ-সচেতনতামূলক কবিতাটি লিখেছেন।"),
                    ReadingQuizItem("en4_q2", true, "What was the poet looking for in the oakwood?", listOf("A squirrel", "A stag", "A snail", "A cat"), 1, "A stag", "কবি ওক বনে একটি পুরুষ হরিণ (stag) খুঁজছিলেন।"),
                    ReadingQuizItem("en4_q3", true, "How many oak trees did the poet swear to plant whenever one is felled?", listOf("One", "Two", "Three", "Five"), 1, "Two", "একটি ওক গাছ কাটা হলে দুটি চারা লাগানোর শপথ নিতে হয়েছিল।")
                )
            ),

            // Lesson 5: Our Runaway Kite
            ReadingChapterContent(
                id = "en_05_our_runaway_kite",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 5,
                title = "Lesson 5: Our Runaway Kite",
                categoryTag = "Prose • Story",
                authorOrPoet = "Lucy Maud Montgomery",
                sourceInfo = "Adapted Story (Big Half Moon Island)",
                summaryBn = "বিগ হাফ মুন দ্বীপের লাইটহাউস রক্ষকের সন্তান ফিলিপা ও ক্লডের একটি পুরোনো চিঠি সাঁটা ঘুড়ি উড়ে গিয়ে হারিয়ে যাওয়া পিসি এস্থার ও কাজিনদের সাথে মিলিয়ে দেওয়ার হৃদয়স্পর্শী কাহিনি।",
                diagramType = ReadingDiagramType.LIT_RIVER_SEA_NATURE,
                diagramCaptionBn = "বিগ হাফ মুন দ্বীপের লাইটহাউস ও পুরোনো চিঠি সাঁটা লাল ঘুড়ির উড়ান",
                segments = listOf(
                    ReadingSegment(
                        id = "en5_1",
                        text = "Of course, there was nobody for us to play with on the Big Half Moon. Father is the keeper of the Big Half Moon lighthouse. I am eleven years old. Claude is twelve.",
                        bengaliTranslation = "অবশ্য বিগ হাফ মুন দ্বীপে আমাদের সাথে খেলার মতো কেউ ছিল না। বাবা বিগ হাফ মুন লাইটহাউসের রক্ষক। আমার বয়স এগারো বছর, আর ক্লডের বারো।",
                        keyLineMeaning = "নির্জন দ্বীপে ফিলিপা ও ক্লডের একাকী শৈশব।"
                    ),
                    ReadingSegment(
                        id = "en5_2",
                        text = "One day Claude and I made a big red kite and pasted gold tinsel stars on it. When I fell through the kite, we patched it with an old letter found in the bookcase.",
                        bengaliTranslation = "একদিন ক্লড আর আমি একটা বড় লাল ঘুড়ি বানিয়ে তাতে সোনালি তারা আঁটলাম। ঘুড়িটা ছিঁড়ে গেলে বইয়ের তাক থেকে পাওয়া একটা পুরোনো চিঠি সাঁটিয়ে মেরামত করলাম।",
                        keyLineMeaning = "পুরোনো পারিবারিক চিঠি দিয়ে ঘুড়ি জোড়া দেওয়ার ঘটনা।"
                    ),
                    ReadingSegment(
                        id = "en5_3",
                        text = "The cord snapped and the kite sailed away over to the mainland. A month later, Aunt Esther wrote back — she had recognized her own old letter on the kite! Now we have Aunt Esther, Dick, and Mimi with us.",
                        bengaliTranslation = "সুতো ছিঁড়ে ঘুড়িটা মূল ভূখণ্ডে উড়ে গেল। এক মাস পর পিসি এস্থার চিঠি লিখলেন — ঘুড়িতে নিজের পুরোনো চিঠি দেখে তিনি ভাইকে খুঁজে পেয়েছেন! এখন পিসি এস্থার, ডিক আর মিমি আমাদের সাথেই আছে।",
                        keyLineMeaning = "হারিয়ে যাওয়া পরিবারের পুনর্মিলন।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en5_q1", true, "Who is the author of 'Our Runaway Kite'?", listOf("Nayantara Sehgal", "Lucy Maud Montgomery", "R. K. Narayan", "A. B. Paterson"), 1, "Lucy Maud Montgomery", "গল্পটি লুসি মড মন্টগোমেরির রচনা।"),
                    ReadingQuizItem("en5_q2", true, "Where did Philippa, Claude, and their father live?", listOf("Malgudi", "Big Half Moon Island", "Allahabad", "England"), 1, "Big Half Moon Island", "তাঁরা বিগ হাফ মুন দ্বীপের লাইটহাউসে থাকতেন।"),
                    ReadingQuizItem("en5_q3", true, "Who were Aunt Esther's children?", listOf("Swami and Samuel", "Dick and Mimi", "Claude and Philippa", "Tom and Jerry"), 1, "Dick and Mimi", "পিসি এস্থারের দুই সন্তান ছিল ডিক ও মিমি।")
                )
            ),

            // Lesson 6: Sea Fever
            ReadingChapterContent(
                id = "en_06_sea_fever",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 6,
                title = "Lesson 6: Sea Fever",
                categoryTag = "Poem",
                authorOrPoet = "John Masefield",
                sourceInfo = "Source: 'Salt-Water Ballads'",
                summaryBn = "সমুদ্রের অমোঘ আহ্বানে এক নাবিকের পুনরায় নির্জন সাগরে পাড়ি জমানো, তারাভরা আকাশ, সাদা পাল আর যাযাবর জীবনের রোমাঞ্চকর আকাঙ্ক্ষা।",
                diagramType = ReadingDiagramType.LIT_RIVER_SEA_NATURE,
                diagramCaptionBn = "পালতোলা জাহাজ, ধ্রুবতারা ও অসীম সমুদ্রের হাতছানি — 'Sea Fever'",
                segments = listOf(
                    ReadingSegment(
                        id = "en6_1",
                        text = "I must go down to the seas again, to the lonely sea and the sky, And all I ask is a tall ship and a star to steer her by;",
                        bengaliTranslation = "আমাকে আবার সাগরে যেতেই হবে, সেই নির্জন সমুদ্র আর আকাশের বুকে, আর আমি শুধু চাই একটি উঁচু জাহাজ আর পথ দেখানোর জন্য একটি তারা;",
                        keyLineMeaning = "সমুদ্রযাত্রার প্রতি কবির অদম্য আকর্ষণ।"
                    ),
                    ReadingSegment(
                        id = "en6_2",
                        text = "I must go down to the seas again, for the call of the running tide is a wild call and a clear call that may not be denied;",
                        bengaliTranslation = "আমাকে আবার সাগরে যেতেই হবে, কারণ ছুটে চলা জোয়ারের ডাক এক বন্য ও স্পষ্ট ডাক যা কিছুতেই উপেক্ষা করা যায় না;",
                        keyLineMeaning = "জোয়ারের অপ্রতিরোধ্য আহ্বান।"
                    ),
                    ReadingSegment(
                        id = "en6_3",
                        text = "And all I ask is a merry yarn from a laughing fellow-rover, And quiet sleep and a sweet dream when the long trick's over.",
                        bengaliTranslation = "আর আমি শুধু চাই হাসিখুশি সহযাত্রী নাবিকের কাছ থেকে একটি আনন্দময় গল্প, আর দীর্ঘ যাত্রা শেষে শান্ত ঘুম ও মিষ্টি স্বপ্ন।",
                        keyLineMeaning = "জীবনের দীর্ঘ যাত্রা শেষে শান্তির বিশ্রামের কামনা।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en6_q1", true, "Who wrote the poem 'Sea Fever'?", listOf("John Masefield", "Ted Hughes", "William Cowper", "R. W. Emerson"), 0, "John Masefield", "'Sea Fever' জন মেসফিল্ডের বিখ্যাত কবিতা।"),
                    ReadingQuizItem("en6_q2", true, "What does the poet need to steer the tall ship?", listOf("A compass", "A star", "A map", "A lighthouse"), 1, "A star", "জাহাজের দিক নির্ণয়ের জন্য কবি একটি তারা (a star) চেয়েছেন।"),
                    ReadingQuizItem("en6_q3", true, "What does 'the long trick's over' symbolize?", listOf("A card game", "The end of life's journey", "A short voyage", "A sea storm"), 1, "The end of life's journey", "দীর্ঘ নাবিক-প্রহরা বা জীবনের যাত্রা শেষ হওয়াকে বোঝায়।")
                )
            ),

            // Lesson 7: The Cat (UNMERGED!)
            ReadingChapterContent(
                id = "en_07_the_cat",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 7,
                title = "Lesson 7: The Cat",
                categoryTag = "Prose • Essay",
                authorOrPoet = "Andrew Barton Paterson",
                sourceInfo = "Humorous Character Study",
                summaryBn = "বিড়াল শুধু অলস ও দুধ-প্রেমী পোষা প্রাণী নয় — তার রয়েছে তীক্ষ্ণ বুদ্ধি, মর্যাদাবোধ, পারিবারিক কূটনীতি এবং রাতের ছাদে রোমাঞ্চকর স্বাধীন জীবন।",
                diagramType = ReadingDiagramType.LIT_RIVER_SEA_NATURE,
                diagramCaptionBn = "বিড়ালের দ্বৈত চরিত্র: দিনের অলস ভঙ্গি বনাম রাতের সাহসী যোদ্ধা",
                segments = listOf(
                    ReadingSegment(
                        id = "en7_1",
                        text = "Most people think that the cat is an unintelligent animal, fond of ease and caring little for anything but mice and milk. But a cat has really more character than most human beings.",
                        bengaliTranslation = "বেশিরভাগ মানুষ মনে করে বিড়াল একটি নির্বোধ প্রাণী, আরামপ্রিয় এবং ইঁদুর আর দুধ ছাড়া আর কিছুরই পরোয়া করে না। কিন্তু বাস্তবে বেশিরভাগ মানুষের চেয়ে বিড়ালের চরিত্র অনেক বেশি বৈচিত্র্যময়।",
                        keyLineMeaning = "বিড়াল সম্পর্কে মানুষের প্রচলিত ভুল ধারণা ভাঙা।"
                    ),
                    ReadingSegment(
                        id = "en7_2",
                        text = "All day long the cat loafers about the house, takes things easy and allows himself to be pestered by the attentions of the people in the house. Watch him as the shades of evening fall — you can see the cat as he really is.",
                        bengaliTranslation = "সারাদিন বিড়াল বাড়ির মধ্যে অলসভাবে ঘুরে বেড়ায়, আরাম করে এবং বাড়ির লোকজনের আদর-বিরক্তি সহ্য করে। সন্ধ্যার ছায়া নামলে তাকে লক্ষ্য করো — তখনই আসল বিড়ালকে দেখতে পাবে।",
                        keyLineMeaning = "দিনের বেলা ও সন্ধ্যার পর বিড়ালের আচরণের দারুণ পরিবর্তন।"
                    ),
                    ReadingSegment(
                        id = "en7_3",
                        text = "When the family sits down to tea, the cat puts in an appearance to get his share. If a guest gives him a kick instead of food, the cat rakes him gently with his claws.",
                        bengaliTranslation = "পরিবার যখন চায়ের টেবিলে বসে, বিড়াল নিজের ভাগ নিতে হাজির হয়। কোনো অতিথি খাবারের বদলে তাকে ধাক্কা দিলে বিড়াল নখ দিয়ে আঁচড়ে কড়া জবাব দেয়।",
                        keyLineMeaning = "বিড়ালের আত্মমর্যাদাবোধ ও চতুর বুদ্ধিমত্তা।"
                    ),
                    ReadingSegment(
                        id = "en7_4",
                        text = "At night, the cat drops smoothly to the backyard and becomes a grim fighter on the roof-tops, like King Arthur's knights. Yet cats stay attached to the house rather than moving away with the family.",
                        bengaliTranslation = "রাতে বিড়াল নিঃশব্দে উঠোনে নেমে আসে এবং বাড়ির ছাদে রাজা আর্থারের নাইটদের মতো দুর্ধর্ষ যোদ্ধায় পরিণত হয়। তবুও বিড়াল মানুষের চেয়ে নিজের পুরোনো বাড়ি ও এলাকাকেই বেশি ভালোবাসে।",
                        keyLineMeaning = "বিড়ালের স্বাধীনচেতা স্বভাব ও নিজস্ব এলাকার প্রতি টান।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en7_q1", true, "Who is the author of 'The Cat'?", listOf("R. K. Narayan", "Andrew Barton Paterson", "William Cowper", "Ted Hughes"), 1, "Andrew Barton Paterson", "'The Cat' গদ্যটি অস্ট্রেলীয় লেখক অ্যান্ড্রু বার্টন প্যাটারসনের লেখা।"),
                    ReadingQuizItem("en7_q2", true, "When can we see the cat as he really is?", listOf("In the morning", "At noon", "As the shades of evening fall", "During tea time"), 2, "As the shades of evening fall", "সন্ধ্যার ছায়া নামলে বিড়ালের আসল রূপ প্রকাশ পায়।"),
                    ReadingQuizItem("en7_q3", true, "Who are the fighting cats on the roof compared to?", listOf("Roman soldiers", "King Arthur's knights", "Wild tigers", "Sailors"), 1, "King Arthur's knights", "ছাদে লড়াই করা বিড়ালদের রাজা আর্থারের নাইটদের সঙ্গে তুলনা করা হয়েছে।")
                )
            ),

            // Lesson 8: The Snail (UNMERGED!)
            ReadingChapterContent(
                id = "en_08_the_snail",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 8,
                title = "Lesson 8: The Snail",
                categoryTag = "Poem",
                authorOrPoet = "William Cowper",
                sourceInfo = "Nature & Self-Sufficiency Poem",
                summaryBn = "ছোট্ট শামুকের আত্মনির্ভরশীল জীবন — নিজের খোলসই যার নিরাপদ বাড়ি, বিপদ এলেই ভেতরে লুকিয়ে পড়ে এবং একাই নিজের জগতে তৃপ্ত থাকে।",
                diagramType = ReadingDiagramType.LIT_RIVER_SEA_NATURE,
                diagramCaptionBn = "পাতা ও দেওয়ালের গায়ে লেগে থাকা আত্মনির্ভরশীল শামুক ('The Snail')",
                segments = listOf(
                    ReadingSegment(
                        id = "en8_1",
                        text = "To grass, or leaf, or fruit, or wall, The snail sticks close, nor fears to fall, As if he grew there, house and all, Together.",
                        bengaliTranslation = "ঘাস, পাতা, ফল কিংবা দেওয়ালে শামুক শক্ত হয়ে লেগে থাকে, পড়ে যাওয়ার কোনো ভয় পায় না, যেন সে তার বাড়িসুদ্ধু ওখানেই জন্মেছে একসাথে।",
                        keyLineMeaning = "শামুকের অবিচল স্থিরতা ও নিজের খোলসের সাথে অবিচ্ছেদ্য বন্ধন।"
                    ),
                    ReadingSegment(
                        id = "en8_2",
                        text = "Within that house secure he hides When danger imminent betides Of storm, or other harm besides Of weather.",
                        bengaliTranslation = "সেই ঘরের ভেতর নিরাপদে সে লুকিয়ে পড়ে, যখন ঝড় কিংবা আবহাওয়ার অন্য কোনো আসন্ন বিপদ ঘনিয়ে আসে।",
                        keyLineMeaning = "বিপদের সময় শামুকের আত্মরক্ষার কৌশল।"
                    ),
                    ReadingSegment(
                        id = "en8_3",
                        text = "Give but his horns the slightest touch, His self-collecting pow'r is such, He shrinks into his house with much Displeasure.",
                        bengaliTranslation = "তার শুঁড়ে সামান্য স্পর্শ করলেই, তার আত্মসংবরণের ক্ষমতা এতটাই প্রবল যে, সে অত্যন্ত অসন্তুষ্টি নিয়ে নিজের খোলসের ভেতর গুটিয়ে যায়।",
                        keyLineMeaning = "শামুকের সংবেদনশীলতা ও বিরক্তি।"
                    ),
                    ReadingSegment(
                        id = "en8_4",
                        text = "Where'er he dwells, he dwells alone, Except himself has chatells none, Well satisfied to be his own Whole treasure.",
                        bengaliTranslation = "সে যেখানেই থাকুক, একাই থাকে, নিজেকে ছাড়া তার কোনো সম্পত্তি নেই, তবু সে নিজেই নিজের সমগ্র সম্পদ ভেবে পরম তৃপ্ত থাকে।",
                        keyLineMeaning = "অল্পে তুষ্ট ও আত্মনির্ভরশীল জীবনের গভীর দর্শন।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en8_q1", true, "Who is the poet of 'The Snail'?", listOf("John Masefield", "William Cowper", "Ted Hughes", "Ralph Waldo Emerson"), 1, "William Cowper", "'The Snail' কবিতাটির কবি উইলিয়াম কাউপার।"),
                    ReadingQuizItem("en8_q2", true, "What happens when the snail's horns receive the slightest touch?", listOf("It runs fast", "It shrinks into its house with displeasure", "It falls down", "It attacks"), 1, "It shrinks into its house with displeasure", "শুঁড়ে সামান্য স্পর্শ লাগলেই শামুক বিরক্তি নিয়ে খোলসের ভেতর গুটিয়ে যায়।"),
                    ReadingQuizItem("en8_q3", true, "What does the snail consider its 'whole treasure'?", listOf("Leaves and fruits", "Its own self", "The garden wall", "Other snails"), 1, "Its own self", "শামুক নিজেকেই নিজের সমগ্র সম্পদ মনে করে তৃপ্ত থাকে।")
                )
            )
        )
    }
}
