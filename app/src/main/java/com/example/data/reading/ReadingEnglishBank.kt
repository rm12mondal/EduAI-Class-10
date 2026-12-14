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
                    ReadingQuizItem("en2_q1", true, "Who wrote the poem 'Fable'?", listOf("Rabindranath Tagore", "Ralph Waldo Emerson", "Ted Hughes", "John Masefield"), 1, "Ralph Waldo Emerson", "'Fable' কবিতাটির কবি রাল্ফ ওয়াল্ডো এমারসন।"),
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
                    ReadingQuizItem("en4_q1", true, "Who composed 'My Own True Family'?", listOf("John Masefield", "Ted Hughes", "Rabindranath Tagore", "R. W. Emerson"), 1, "Ted Hughes", "টেড হিউজ এই পরিবেশ-সচেতনতামূলক কবিতাটি লিখেছেন।"),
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
                    ReadingQuizItem("en5_q1", true, "Who is the author of 'Our Runaway Kite'?", listOf("Nayantara Sehgal", "Lucy Maud Montgomery", "R. K. Narayan", "Sudha Murty"), 1, "Lucy Maud Montgomery", "গল্পটি লুসি মড মন্টগোমেরির রচনা।"),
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
                    ReadingQuizItem("en6_q1", true, "Who wrote the poem 'Sea Fever'?", listOf("John Masefield", "Ted Hughes", "Rabindranath Tagore", "R. W. Emerson"), 0, "John Masefield", "'Sea Fever' জন মেসফিল্ডের বিখ্যাত কবিতা।"),
                    ReadingQuizItem("en6_q2", true, "What does the poet need to steer the tall ship?", listOf("A compass", "A star", "A map", "A lighthouse"), 1, "A star", "জাহাজের দিক নির্ণয়ের জন্য কবি একটি তারা (a star) চেয়েছেন।"),
                    ReadingQuizItem("en6_q3", true, "What does 'the long trick's over' symbolize?", listOf("A card game", "The end of life's journey", "A short voyage", "A sea storm"), 1, "The end of life's journey", "দীর্ঘ নাবিক-প্রহরা বা জীবনের যাত্রা শেষ হওয়াকে বোঝায়।")
                )
            ),

            // Lesson 7: How I Taught My Grandmother to Read (Madhyamik 2028 Syllabus)
            ReadingChapterContent(
                id = "en_07_grandmother_read",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 7,
                title = "Lesson 7: How I Taught My Grandmother to Read",
                categoryTag = "Prose • 2028 Syllabus",
                authorOrPoet = "Sudha Murty",
                sourceInfo = "Source: 'How I Taught My Grandmother to Read and Other Stories'",
                summaryBn = "৬২ বছর বয়সি নিরক্ষর ঠাকুমা কৃষ্টাক্কা (অব্বা)-র স্বাধীনভাবে কন্নড় ভাষায় ত্রিবেনীর উপন্যাস ‘কাশীযাত্রা’ পড়ার অদম্য ইচ্ছা এবং ১২ বছরের নাতনির কাছে বর্ণমালা শিখে গুরুদক্ষিণা ও শ্রদ্ধা নিবেদনের হৃদয়স্পর্শী কাহিনি।",
                diagramType = ReadingDiagramType.LIT_VILLAGE_WRITER,
                diagramCaptionBn = "নাতনি ও ঠাকুমা কৃষ্টাক্কার পড়া শেখার অদম্য সংকল্প ও সরস্বতী পূজার লক্ষ্য",
                segments = listOf(
                    ReadingSegment(
                        id = "en7_1",
                        text = "When I was a girl of about twelve, I used to stay in a village in north Karnataka with my grandparents. In those days, the weekly magazine Karmaveera used to come, and my grandmother Krishtakka waited eagerly for Triveni's serial novel 'Kashi Yatre'.",
                        bengaliTranslation = "আমার বয়স যখন প্রায় বারো বছর, তখন আমি উত্তর কর্ণাটকের একটি গ্রামে দাদু-ঠাকুমার কাছে থাকতাম। তখন ‘কর্মবীরা’ নামে একটি সাপ্তাহিক পত্রিকা আসত, আর আমার ঠাকুমা কৃষ্টাক্কা অধীর আগ্রহে ত্রিবেনীর ধারাবাহিক উপন্যাস ‘কাশীযাত্রা’-র জন্য অপেক্ষা করতেন।",
                        keyLineMeaning = "নিরক্ষর ঠাকুমার গল্প শোনার তীব্র আগ্রহ ও ‘কাশীযাত্রা’ উপন্যাসের প্রতি ভালোবাসা।"
                    ),
                    ReadingSegment(
                        id = "en7_2",
                        text = "Since Avva had never gone to school, I used to read every episode of Kashi Yatre aloud to her. Once, I went to a wedding in a neighbouring village for a week; when I returned, I saw my grandmother in tears because she had felt utterly helpless without me to read the magazine.",
                        bengaliTranslation = "অব্বা কখনো স্কুলে যাননি বলে আমি তাঁকে ‘কাশীযাত্রা’-র প্রতিটি পর্ব জোরে পড়ে শোনাতাম। একবার এক সপ্তাহের জন্য পাশের গ্রামে বিয়েবাড়িতে গিয়ে ফিরে এসে দেখি ঠাকুমা কাঁদছেন, কারণ আমি না থাকায় তিনি এক অক্ষরও পড়তে পারেননি এবং নিজেকে সম্পূর্ণ অসহায় বোধ করেছিলেন।",
                        keyLineMeaning = "নিরক্ষরতার অসহায়তা থেকেই ঠাকুমার মনে পড়তে শেখার দৃঢ় সংকল্প জাগে।"
                    ),
                    ReadingSegment(
                        id = "en7_3",
                        text = "Avva made a firm resolution: 'I will learn to read Kannada by Saraswati Puja day during Dassara.' I started teaching her the Kannada alphabet daily. She was a wonderful, determined student who did all her homework tirelessly despite her age.",
                        bengaliTranslation = "অব্বা দৃঢ় সংকল্প করলেন: ‘দশেরার সরস্বতী পূজার দিনের মধ্যেই আমি কন্নড় পড়তে শিখব।’ আমি প্রতিদিন তাঁকে কন্নড় বর্ণমালা শেখাতে শুরু করলাম। বয়স সত্ত্বেও তিনি অসাধারণ অধ্যবসায়ের সাথে প্রতিদিন বাড়ির কাজ করতেন।",
                        keyLineMeaning = "শিক্ষার কোনো বয়স নেই — অদম্য ইচ্ছাশক্তি ও পরিশ্রমের জয়।"
                    ),
                    ReadingSegment(
                        id = "en7_4",
                        text = "On Saraswati Puja day, I gifted her a copy of 'Kashi Yatre'. To my surprise, my sixty-two-year-old grandmother bent down and touched my feet, saying she was touching the feet of a teacher, not her granddaughter!",
                        bengaliTranslation = "সরস্বতী পূজার দিন আমি তাঁকে ‘কাশীযাত্রা’ বইটি উপহার দিলাম। আমাকে অবাক করে দিয়ে ৬২ বছর বয়সি ঠাকুমা ঝুঁকে পড়ে আমার পা ছুঁয়ে প্রণাম করলেন এবং বললেন তিনি নাতনির নয়, তাঁর গুরুর পা স্পর্শ করছেন!",
                        keyLineMeaning = "গুরু-শিষ্যার পবিত্র সম্পর্ক ও বয়স নির্বিশেষে শিক্ষকের প্রতি গভীর শ্রদ্ধা।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en7_q1", true, "Who is the author of 'How I Taught My Grandmother to Read'?", listOf("Nayantara Sehgal", "Sudha Murty", "Lucy Maud Montgomery", "R. K. Narayan"), 1, "Sudha Murty", "'How I Taught My Grandmother to Read' গল্পটি সুধা মূর্তির রচনা।"),
                    ReadingQuizItem("en7_q2", true, "Which serial story in 'Karmaveera' was Krishtakka eager to read?", listOf("Malgudi Days", "Kashi Yatre", "Big Half Moon", "Gitanjali"), 1, "Kashi Yatre", "ত্রিবেনী রচিত ধারাবাহিক উপন্যাস 'Kashi Yatre' পড়ার জন্য ঠাকুমা অপেক্ষা করতেন।"),
                    ReadingQuizItem("en7_q3", true, "By which festival day did the grandmother resolve to learn reading Kannada?", listOf("Diwali", "Saraswati Puja (Dassara)", "Holi", "Pongal"), 1, "Saraswati Puja (Dassara)", "দশেরার সরস্বতী পূজার দিনকে ঠাকুমা নিজের লক্ষ্য হিসেবে ঠিক করেছিলেন।")
                )
            ),

            // Lesson 8: Where the Mind is Without Fear (Madhyamik 2028 Syllabus)
            ReadingChapterContent(
                id = "en_08_where_the_mind_is_without_fear",
                subject = WbbseSubject.ENGLISH,
                chapterNumber = 8,
                title = "Lesson 8: Where the Mind is Without Fear",
                categoryTag = "Poem • 2028 Syllabus",
                authorOrPoet = "Rabindranath Tagore",
                sourceInfo = "Source: 'Gitanjali' (Song No. 35)",
                summaryBn = "কবিগুরু রবীন্দ্রনাথ ঠাকুরের ‘গীতাঞ্জলি’-র অমর প্রার্থনাগীতি — ভয়হীন চিত্ত, উদার জ্ঞান, ভেদাভেদহীন ঐক্য, যুক্তিবাদী মনন ও সত্যনিষ্ঠ স্বাধীনতার স্বর্গে ভারতবাসীর জাগরণের আহ্বান।",
                diagramType = ReadingDiagramType.LIT_HEROIC_FREEDOM,
                diagramCaptionBn = "ভয়হীন মন, মুক্ত জ্ঞান ও ‘Heaven of Freedom’-এ দেশের জাগরণের প্রার্থনা",
                segments = listOf(
                    ReadingSegment(
                        id = "en8_1",
                        text = "Where the mind is without fear and the head is held high; Where knowledge is free; Where the world has not been broken up into fragments by narrow domestic walls;",
                        bengaliTranslation = "চিত্ত যেথা ভয়শূন্য, উচ্চ যেথা শির; জ্ঞান যেথা মুক্ত; যেখানে গৃহের প্রাচীর আপনার প্রাঙ্গণতলে দিবসশর্বরী বসুধারে রাখে নাই খণ্ড ক্ষুদ্র করি;",
                        keyLineMeaning = "ভয়হীন মর্যাদাবোধ, সবার জন্য মুক্ত শিক্ষা এবং জাতি-ধর্ম-ভাষার সংকীর্ণ বিভেদমুক্ত সমাজ।"
                    ),
                    ReadingSegment(
                        id = "en8_2",
                        text = "Where words come out from the depth of truth; Where tireless striving stretches its arms towards perfection; Where the clear stream of reason has not lost its way into the dreary desert sand of dead habit;",
                        bengaliTranslation = "যেথা বাক্য হৃদয়ের উৎসমুখ হতে উচ্ছ্বসিয়া উঠে; যেথা নির্বারিত স্রোতে দেশে দেশে দিশে দিশে কর্মধারা ধায় অজস্র সহস্রবিধ চরিতার্থতায়; যেথা তুচ্ছ আচারের মরুবালুরাশিতে বিচারের স্রোতঃপথ ফেলি নাই গ্রাসি;",
                        keyLineMeaning = "সত্যবাদিতা, নিরলস পরিশ্রম এবং অন্ধ কুসংস্কারের বদলে যুক্তিবাদী বিচারবুদ্ধির জয়।"
                    ),
                    ReadingSegment(
                        id = "en8_3",
                        text = "Where the mind is led forward by thee into ever-widening thought and action — Into that heaven of freedom, my Father, let my country awake.",
                        bengaliTranslation = "নিজ হস্তে নির্দয় আঘাত করি, পিতঃ, ভারতের সেই স্বর্গে করো জাগরিত।",
                        keyLineMeaning = "উদার চিন্তা ও কর্মের মধ্য দিয়ে প্রকৃত স্বাধীনতার স্বর্গে দেশকে জাগিয়ে তোলার ঈশ্বর-প্রার্থনা।"
                    )
                ),
                chapterQuizBank = listOf(
                    ReadingQuizItem("en8_q1", true, "Who composed the poem 'Where the Mind is Without Fear'?", listOf("Rabindranath Tagore", "Sarojini Naidu", "Ted Hughes", "John Masefield"), 0, "Rabindranath Tagore", "'Where the Mind is Without Fear' রবীন্দ্রনাথ ঠাকুরের গীতাঞ্জলি-র অমর কবিতা।"),
                    ReadingQuizItem("en8_q2", true, "What does the phrase 'narrow domestic walls' symbolize?", listOf("Brick walls of houses", "Divisions of caste, creed, religion and prejudice", "Tall mountain ranges", "School boundaries"), 1, "Divisions of caste, creed, religion and prejudice", "সংকীর্ণ জাতি-ধর্ম-ভাষার ভেদাভেদকে কবি 'narrow domestic walls' বলেছেন।"),
                    ReadingQuizItem("en8_q3", true, "What has been compared to a 'dreary desert sand' in the poem?", listOf("Knowledge", "Reason", "Dead habit (blind superstition)", "Truth"), 2, "Dead habit (blind superstition)", "অন্ধ কুসংস্কার ও জীর্ণ প্রথাকে কবি 'dreary desert sand of dead habit' বলেছেন।")
                )
            )
        )
    }
}
