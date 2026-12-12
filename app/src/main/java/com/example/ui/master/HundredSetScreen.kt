package com.example.ui.master

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.WbbseSubject
import com.example.ui.common.PixelArtSubjectIcon
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.OnlineCobalt
import com.example.ui.theme.TerracottaAccent
import com.example.ui.theme.WarmAmberQuiz

data class HundredSetChapterData(
    val chapterTitle: String,
    val boardMarksTag: String, // e.g. "বোর্ড নম্বর: ৮-১০"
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
    val mark: Int, // 1, 2, 3, or 5
    val question: String,
    val answer: String
)

object HundredSetRepository {
    fun getSubjectBlueprint(subject: WbbseSubject): String {
        return when (subject) {
            WbbseSubject.BENGALI -> "📊 বাংলা ব্লুপ্রিন্ট (৯০ নম্বর): গদ্য ও পদ্য থেকে এমসিকিউ, এসএকিউ, এসএকিউ (কমবেশি ২০ শব্দ) ও ৫ নম্বরের বড় প্রশ্ন থাকে। কোনি (সহায়ক পাঠ) থেকে ৫ নম্বরের বড় প্রশ্ন আবশ্যিক। ব্যাকরণ ও নির্মিতি (সমাস, কারক, বাচ্য, বাক্য পরিবর্তন, প্রতিবেদন ও প্রবন্ধ রচনা) এ ৫০+ নম্বর থাকে। নিয়মিত প্র্যাকটিস করলে ৯০% নিশ্চিত।"
            WbbseSubject.ENGLISH -> "📊 ইংরেজি ব্লুপ্রিন্ট (৯০ নম্বর): Reading Comprehension (Seen & Unseen) থেকে ৪০ নম্বর। Grammar & Vocabulary থেকে ২০ নম্বর। Writing Skills (Editorial Letter, Notice, Report, Story, Biography) থেকে ৩০ নম্বর। সঠিক ফরম্যাট ও নির্ভুল Tense ব্যবহার করলে ৯০+ নিশ্চিত।"
            WbbseSubject.MATHEMATICS -> "📊 গণিত ব্লুপ্রিন্ট (৯০ নম্বর): পাটিগণিত (সুদকষা, অংশীদারি) ১৫ নম্বর, বীজগণিত (দ্বিঘাত সমীকরণ, করণী, অনুপাত, ভেদ) ২০ নম্বর, জ্যামিতি (উপপাদ্য ও সম্পাদ্য) ২২ নম্বর, ত্রিকোণমিতি (কোণ পরিমাপ, উচ্চতা ও দূরত্ব) ১৫ নম্বর, পরিমিতি (আয়তঘন, চোঙ, গোলক, শঙ্কু) ১৮ নম্বর, রাশিবিজ্ঞান ১০ নম্বর। স্টেপ বাই স্টেপ সমাধান করলে ১০০/১০ সেরা।"
            WbbseSubject.PHYSICAL_SCIENCE -> "📊 ভৌত বিজ্ঞান ব্লুপ্রিন্ট (৯০ নম্বর): পদার্থবিদ্যা (আলো, চলতড়িৎ, পরমাণু নিউক্লিয়াস) ও রসায়ন (গ্যাসের আচরণ, রাসায়নিক গণনা, পর্যায় সারণী, জৈব রসায়ন) সমানভাবে বিভক্ত। অঙ্ক ও সাইন্টিফিক ডায়াগ্রামসহ উত্তর লিখলে পুরো নম্বর পাওয়া যায়।"
            WbbseSubject.LIFE_SCIENCE -> "📊 জীবন বিজ্ঞান ব্লুপ্রিন্ট (৯০ নম্বর): ৫টি প্রধান অধ্যায়: সংবেদনশীলতা, প্রবাহমানতা, বংশগতি, অভিব্যক্তি এবং পরিবেশ। সুন্দর ও লেবেলযুক্ত ২ডি ডায়াগ্রাম (নিউরন, চোখ, মাইটোসিস, প্রতিবর্ত চাপ) এবং পয়েন্ট আকারে উত্তর লিখলে ১০০ তে ১০০ নিশ্চিত।"
            WbbseSubject.HISTORY -> "📊 ইতিহাস ব্লুপ্রিন্ট (৯০ নম্বর): প্রতিটি অধ্যায় থেকে ১, ২, ৪ ও ৮ নম্বরের প্রশ্ন আসে। বিশেষ করে সংস্কার, বিদ্রোহ, সংঘবদ্ধতার গোড়ার কথা এবং বিংশ শতকের আন্দোলন থেকে বড় প্রশ্ন ও মানচিত্র/বিবৃতি ভিত্তিক প্রশ্ন থাকে।"
            WbbseSubject.GEOGRAPHY -> "📊 ভূগোল ব্লুপ্রিন্ট (৯০ নম্বর): প্রাকৃতিক ভূগোল (বহির্জাত প্রক্রিয়া, বায়ুমণ্ডল, বারিমণ্ডল) ও আঞ্চলিক ভূগোল (ভারত)। এর সঙ্গে ম্যাপ পয়েন্টিং (১০ নম্বর) এবং উপগ্রহ চিত্র/টপোশিট। মানচিত্র ও পরিমিত ব্যাখা দিলে ১০০-তে ১০০ পাওয়া সহজ।"
        }
    }

    fun getChaptersForSubject(subject: WbbseSubject): List<HundredSetChapterData> {
        return when (subject) {
            WbbseSubject.BENGALI -> listOf(
                HundredSetChapterData(
                    chapterTitle = "জ্ঞানচক্ষু (আশাপূর্ণা দেবী)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "তপনের লেখক হওয়ার স্বপ্ন ও তার নির্মম মোহভঙ্গ",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: ছোটমেসো কর্তৃক তপনের গল্প কারেকশন ও ছাপানোর পর আসল রূপ দেখে তপনের মানসিক আঘাত।",
                            diagramOrUnderlineTip = "আন্ডারলাইন করুন: 'তপন আর পড়তে পারে না', 'সন্ধ্যাতারা পত্রিকায় নিজের গল্প প্রকাশিত হওয়ার আনন্দ ও লজ্জা'।",
                            modelAnswer = "আশাপূর্ণা দেবীর 'জ্ঞানচক্ষু' গল্পে তপন ছোটবেলা থেকেই সাহিত্যপ্রেমী ছিল। কিন্তু ছোটমেসো যখন তার গল্প কারেকশন করে ছাপान এবং অন্য সবার মুখে তার লেখার বদলে মেসোর কারেকশনের প্রশংসাই শোনা যায়, তখন তপনের আত্মসম্মানে প্রচণ্ড আঘাত লাগে এবং তার মোহভঙ্গ ঘটে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "‘রত্নের মূল্য জহুরির কাছেই বটে।’—উক্তিটির তাৎপর্য বিশ্লেষণ করো।", "ছোটমেসোর গল্প লেখার প্রশংসা ও তপনের লেখার গুণ বিচার প্রসঙ্গে বলা হয়েছে।"),
                        HundredQBankItem(3, "তপনের প্রথম গল্প লেখার আনন্দ কীভাবে ম্লান হয়ে গিয়েছিল?", "নিজের লেখার পরিবর্তে অন্য কারও সংশোধিত রূপ দেখে তপন দুঃখ পেয়েছিল।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "বহুরূপী (সুবোধ ঘোষ)",
                    boardMarksTag = "বোর্ড নম্বর: ৭-৯",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "হরিদার বহুরূপী জীবনের আত্মত্যাগ ও দারিদ্র্য",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: ভাতের হাঁড়িতে অনেক সময় ভাত ফোটে না, তবুও হরিদা পেটিয়ট বা লোভী হননি; শিল্প সত্তাকে বাঁচিয়ে রেখেছেন।",
                            diagramOrUnderlineTip = "মূল পয়েন্ট: বাইজির সাজ, পাগল সাজ ও উদাসীন সন্ন্যাসীর সাজে হরিদার নিখুঁত অভিনয়।",
                            modelAnswer = "সুবোধ ঘোষের 'বহুরূপী' গল্পে হরিদা সমাজের চোখে হতদরিদ্র হলেও শিল্পী হিসেবে অত্যন্ত ধনী। তিনি ছদ্মবেশ ধারণ করে সাধারণ মানুষকে চমকে দেন কিন্তু কোনোদিনও অর্থলোভী হননি।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "‘হরিদার জীবনে সত্যিই একটা নাটকীয় বৈচিত্র্য আছে।’—উক্তিটি বিশ্লেষণ করো।", "হরিদার নানা বহুরূপী সাজ ও তার নাটকীয় জীবনযাত্রার বিবরণ।"),
                        HundredQBankItem(3, "চলার পথে বাইজির সাজে হরিদা কত উপার্জন করেছিলেন এবং সেই টাকা তিনি কী করেছিলেন?", "আট টাকা দশ আনা পেয়েছিলেন এবং তার সবটাই চাল-ডাল কিনে গরিব মানুষকে দিয়েছিলেন।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "পথের দাবি (শরৎচন্দ্র চট্টোপাধ্যায়)",
                    boardMarksTag = "বোর্ড নম্বর: ১০-১২",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "অপূর্ব ও গিরীশ মহাপাত্রের চরিত্র এবং দেশপ্রেম",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: পরাধীন ভারতে বিপ্লবীদের প্রতি পুলিশের অত্যাচার ও দেশপ্রেমিক যুবকদের অনমনীয় মনোভাব।",
                            diagramOrUnderlineTip = "হাইলাইট: সাবিনয় নিবেদন সত্ত্বেও বিপ্লবী সত্যেন ও অপূর্বর নীতিবোধ।",
                            modelAnswer = "শরৎচন্দ্রের 'পথের দাবি' উপন্যাসে অপূর্ব ও গিরীশ মহাপাত্রের সাক্ষাৎ এবং পরবর্তী সময়ে সত্যেন ও রামদাসের চরিত্র ব্রিটিশ আমলের পরাধীনতার ছবি ফুটিয়ে তোলে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "পরাধীন ভারতে পুলিশের এই অমানবিক আচরণের বিরুদ্ধে অপূর্বর ক্ষোভের প্রকাশ কীভাবে ঘটেছিল?", "রেল স্টেশনে ও কর্মক্ষেত্রে অপূর্বর ইংরেজ পুলিশ দ্বারা হেনস্থার চিত্র।"),
                        HundredQBankItem(3, "গিরীশ মহাপাত্রের সাজসজ্জা কেমন ছিল?", "লাল শালু জড়ানো পাগড়ি, গায়ে চাদর, কপালে তিলক ও হাতে গাঁজার কলকে।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "অদল-বদল (পন্নালাল পেটেল)",
                    boardMarksTag = "বোর্ড নম্বর: ৭-৮",
                    isVviHighWeight = false,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "অমূল্য ও ইসলাইলের বন্ধুত্বের অমর দৃষ্টান্ত",
                            wordLimitAndPoints = "শব্দসীমা: ১২০ শব্দ • মূল পয়েন্ট: জাতপাতের ভেদাভেদ ভুলে দুই বন্ধুর জামাকাপড় বদল ও একে অপরের প্রতি নিঃস্বার্থ ভালোবাসা।",
                            diagramOrUnderlineTip = "গুরুত্বপূর্ণ বাক্য: 'অদল-বদল' কথার প্রকৃত অর্থ ও দুই মায়ের বন্ধুত্বের জয়গান।",
                            modelAnswer = "পন্নালাল পেটেলে 'অদল-বদল' গল্পে ইসা ও অমূল্যর বন্ধুত্বের মাধ্যমে সাম্প্রদায়িক সম্প্রীতি ও মানবিকতার জয়গান গাওয়া হয়েছে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(3, "‘বুকের রক্তে যাদের বন্ধুত্ব পাকা হয়ে গেছে, তাদের কেউ আলাদা করতে পারে না।’—ব্যাখ্যা করো।", "দুই বন্ধুর জামা বদল ও তাদের মায়ের দৃষ্টিভঙ্গি।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "নদীর বিদ্রোহ (সৈয়দ মুস্তাফা সিরাজ)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "নদীর প্রতি নদের চাঁদের গভীর টান ও শেষ পরিণতি",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: নদের চাঁদ নদীর পাগলাটে রূপকে ভালোবাসত, কিন্তু সেই নদীই তাকে প্রাণ কেড়ে নিল।",
                            diagramOrUnderlineTip = "ডায়াগ্রাম বা আন্ডারলাইন: ক্ষুব্ধ নদীর রূপ ও ব্রিজ ভাঙার আশঙ্কা।",
                            modelAnswer = "সৈয়দ মুস্তাফা সিরাজের 'নদীর বিদ্রোহ' গল্পে নদী কেবল জলস্রোত নয়, সে জীবন্ত সত্তা। নদের চাঁদ তার প্রেমে আত্মহারা হয়ে শেষ পর্যন্ত নদীর বুকেই প্রাণ হারায়।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "নদের চাঁদের চরিত্র ও নদীর প্রতি তার ভালোবাসার স্বরূপ বিশ্লেষণ করো।", "নদের চাঁদ নদীর ধারে ঘণ্টার পর ঘণ্টা কাটিয়ে দিত এবং নদীকে নিজের বন্ধু ভাবত।"),
                        HundredQBankItem(3, "‘নদীর বিদ্রোহের কারণ সে বুঝিতে পারিয়াছে।’—নদের চাঁদ কী বুঝেছিল?", "মানুষের বাঁধ দেওয়ার ফলে নদী ক্রুদ্ধ হয়েছে।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "অসুখী একজন (পাবলো নেরুদা)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "যুদ্ধের বিভীষিকা ও প্রতীক্ষায় থাকা নারীর রূপ",
                            wordLimitAndPoints = "শব্দসীমা: ১২০ শব্দ • মূল পয়েন্ট: যুদ্ধ সব ধ্বংস করে দেয় কিন্তু মানুষের ভালোবাসা ও অপেক্ষা বেঁচে থাকে।",
                            diagramOrUnderlineTip = "মূল পংক্তি: 'সব চূর্ণ হয়ে গেল, পুড়ে গেল আগুনে'।",
                            modelAnswer = "পাবলো নেরুদার কবিতায় যুদ্ধ কীভাবে মানুষের সাজানো শহর ও জীবন পুড়িয়ে ছাই করে দেয় এবং মেয়েটি একা বারান্দায় দাঁড়িয়ে অপেক্ষা করে তা বর্ণিত হয়েছে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "‘যেখানে ছিল শহর সেখানে ছড়িয়ে রইল কাঠকয়লা।’—যুদ্ধের পরিণতির এই চিত্রটি বুঝিয়ে দাও।", "যুদ্ধের ধ্বংসলীলায় সাজানো বাড়ি, দেবশিশুদের খিলান সব ছাইয়ে পরিণত হয়।"),
                        HundredQBankItem(3, "‘আর সেই মেয়েটি অপেক্ষা করল।’—কোন মেয়েটির কথা বলা হয়েছে?", "প্রিয়ের জন্য অপেক্ষারত সাধারণ নারী।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "আয় আরো বেঁধে বেঁধে থাকি (শঙ্খ ঘোষ)",
                    boardMarksTag = "বোর্ড নম্বর: ৭-৯",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "অনিশ্চিত সময়ে মানুষের টিকে থাকার আকুতি",
                            wordLimitAndPoints = "শব্দসীমা: ১২০ শব্দ • মূল পয়েন্ট: চারপাশে মৃত্যুর হাতছানি, তাই সকলকে একসাথে বেঁধে থাকতে হবে।",
                            diagramOrUnderlineTip = "পংক্তি: 'আমাদের ডানপাশে ধস / আমাদের বায়ে গিরিখাদ'।",
                            modelAnswer = "শঙ্খ ঘোষের এই কবিতায় বিপন্ন মানবতার ছবি ফুটে উঠেছে যেখানে মানুষ প্রতিনিয়ত বেঁচে থাকার লড়াই করছে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(3, "‘আমাদের ইতিহাস নেই’—কবি কেন এ কথা বলেছেন?", "সাধারণ মানুষের ত্যাগের কথা ইতিহাসে স্থান পায় না।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "আফ্রিকা (রবীন্দ্রনাথ ঠাকুর)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "সাম্রাজ্যবাদের নিষ্ঠুরতা ও আফ্রিকার জাগরণ",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: সভ্যতার লোভী মানুষেরা আফ্রিকার ওপর যে অত্যাচার চালিয়েছিল এবং কবির ভবিষ্যৎবাণী।",
                            diagramOrUnderlineTip = "আন্ডারলাইন: 'ছিনিয়ে নিল তোমাকে প্রাত্যহিক আলো থেকে', 'প্রলয়সাগরের গোপন থেকে ডেকে আনলো যুগান্তরের জ্বর'।",
                            modelAnswer = "রবীন্দ্রনাথ ঠাকুরের 'আফ্রিকা' কবিতায় ঔপনিবেশিক শক্তির বর্বরোচিত আক্রমণ ও আফ্রিকার ঘুরে দাঁড়ানোর জয়গান রয়েছে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "‘হায় ছায়াচ্ছন্ন, হায় হীনবল আফ্রিকা’—আফ্রিকার এই দুর্দিনের কারণ ও তার রূপ বর্ণনা করো।", "ইউরোপীয় সাম্রাজ্যবাদীদের লুণ্ঠন ও অত্যাচার।"),
                        HundredQBankItem(3, "‘এল তারা মানুষ ধরার দল’—কারা এবং কেন এসেছিল?", "ইউরোপীয় উপনিবেশবাদীরা আফ্রিকার সম্পদ লুট করতে ও মানুষকে দাস বানাতে এসেছিল।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "বাংলা ব্যাকরণ ও নির্মিতি (সমাস, কারক, বাচ্য, প্রবন্ধ)",
                    boardMarksTag = "বোর্ড নম্বর: ২৫-৩০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "সমাস ও কারক নির্ণয়ের নিখুঁত কৌশল",
                            wordLimitAndPoints = "নিয়ম ও উদাহরণ সহ ব্যাসববাক্য নির্ণয়।",
                            diagramOrUnderlineTip = "মনে রাখবেন: তৎপুরুষ, দ্বন্দ্ব, বহুব্রীহি ও কর্মধারয় সমাসের চেনার উপায়।",
                            modelAnswer = "ব্যাসববাক্য সহ সমাসের নাম লেখা মাধ্যমিক ব্যাকরণে সম্পূর্ণ নম্বর পাওয়ার মূল চাবিকাঠি।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(2, "ব্যাসববাক্যসহ সমাস নির্ণy করো: সিংহাসন, বিষবৃক্ষ, চন্দ্রবিন্দু।", "সিংহ চিহ্নিত আসন (মধ্যপদলোপী কর্মধারয়), বিষরূপ বৃক্ষ (রূপক কর্মধারয়), চন্দ্রের ন্যায় বিন্দু (উপমিত কর্মধারয়)।"),
                        HundredQBankItem(5, "বিজ্ঞান ও কুসংস্কার অথবা পরিবেশ রক্ষায় ছাত্রসমাজের ভূমিকা বিষয়ে প্রবন্ধ রচনা করো।", "সূচনা, কুসংস্কারের রূপ, বিজ্ঞানের অবদান, ছাত্রসমাজের দায়িত্ব ও উপসংহার।")
                    )
                )
            )
            WbbseSubject.ENGLISH -> listOf(
                HundredSetChapterData(
                    chapterTitle = "Father's Help (R.K. Narayan)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "Swami's Dilemma and Samuel's Character",
                            wordLimitAndPoints = "Word Limit: 120 words • Key Points: Swami lying about his teacher Samuel to avoid school, and how his father's strict letter backfired.",
                            diagramOrUnderlineTip = "Underline: Samuel's strictness vs Swami's exaggeration.",
                            modelAnswer = "In 'Father's Help', Swami doesn't want to go to school on Monday morning and invents stories about his teacher Samuel being extremely violent. However, his father writes a formal complaint letter to the headmaster, trapping Swami."
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "Describe how Swami's attitude towards Samuel changed by the end of the school day.", "Swami realized Samuel was actually a very kind and understanding teacher, making him feel guilty."),
                        HundredQBankItem(3, "What did Swami's father write in the letter and why did he give it to Swami?", "He wrote about Samuel's misbehavior and instructed Swami to hand it over to the headmaster.")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "The Passing Away of Bapu (Nayantara Sahgal)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "The Nation's Grief over Gandhiji's Death",
                            wordLimitAndPoints = "Word Limit: 150 words • Key Points: Sudden assassination of Gandhiji, crowd gathered at Birla House, and the funeral procession.",
                            diagramOrUnderlineTip = "Highlight: 'Padayatra' and people's spiritual awakening.",
                            modelAnswer = "Nayantara Sahgal vividly describes the deep sorrow of the Indian public when Mahatma Gandhi was assassinated. People flocked to Birla House in Delhi, refusing to believe that Bapu was gone."
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "How did ordinary people react when they heard the news of Gandhiji's death?", "They gathered in thousands at Birla House, weeping and trying to get a glimpse of the funeral train."),
                        HundredQBankItem(3, "What special significance did the funeral train journey have for the mourners?", "It gave people time to reflect on Bapu's ideals and mourn collectively.")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "English Grammar & Writing Skills (Notice, Letter, Report)",
                    boardMarksTag = "বোর্ড নম্বর: ৩০-৩৫",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "Formal Editorial Letter & Notice Writing Format",
                            wordLimitAndPoints = "Strict word limit (100 words) • Key Points: Sender's address, date, receiver, subject, body in 3 paragraphs, and formal closing.",
                            diagramOrUnderlineTip = "Box required for Notice Writing. Correct use of Passive Voice for Reports.",
                            modelAnswer = "Editorial letters require a polite yet firm tone addressing civic issues, while Notice writing must be enclosed in a box with clear date, time, and venue."
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(10, "Write a newspaper report on a blood donation camp organized by your school club.", "Headline, Byline, Place/Date, Paragraph 1 (Introduction), Paragraph 2 (Details/Guests), Paragraph 3 (Conclusion)."),
                        HundredQBankItem(10, "Write a letter to the Editor of an English daily about frequent disruption of electricity in your locality.", "To the Editor, The Statesman, Subject: Frequent power cuts, Sir/Madam...")
                    )
                )
            )
            WbbseSubject.MATHEMATICS -> listOf(
                HundredSetChapterData(
                    chapterTitle = "একচলবিশিষ্ট দ্বিঘাত সমীকরণ (Quadratic Equations)",
                    boardMarksTag = "বোর্ড নম্বর: ৬-৮",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "আদর্শ রূপ ও শ্রীধর আচার্যের সূত্র প্রয়োগ",
                            wordLimitAndPoints = "ধাপসমূহ: ax^2 + bx + c = 0 আকারে প্রকাশ এবং বীজ নির্ণয়।",
                            diagramOrUnderlineTip = "সূত্র: x = (-b ± √(b^2 - 4ac)) / 2a",
                            modelAnswer = "দ্বিঘাত সমীকরণ সমাধানের জন্য উৎপাদক বিশ্লেষণ অথবা শ্রীধর আচার্যের সূত্র ব্যবহার করতে হয়। নির্ণায়ক b^2 - 4ac এর মান থেকে বীজের প্রকৃতি বোঝা যায়।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "সমাধান করো: 1/(x-3) + 1/(x-5) = 1/6", "লসাগু করে দ্বিঘাত সমীকরণের আকারে এনে উৎপাদকে বিশ্লেষণ করতে হবে। উত্তর: x = 8 বা x = 2"),
                        HundredQBankItem(2, "k-এর কোন মানের জন্য kx^2 + 2x + 3 = 0 সমীকরণের বাস্তব বীজ থাকবে না?", "নির্ণায়ক < 0 ধরে মান বের করতে হবে।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "বৃত্ত সম্পর্কিত উপপাদ্য (Circle Theorems)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "ব্যাস নয় এমন কোনো জ্যা-এর ওপর লম্ব অঙ্কন ও কেন্দ্রগামী সংক্রান্ত উপপাদ্য",
                            wordLimitAndPoints = "উপপাদ্য ৩ ও ৩২ সম্পূর্ণ প্রমাণ সহ।",
                            diagramOrUnderlineTip = "ডায়াগ্রাম টিপস: পেন্সিল দিয়ে পরিষ্কার বৃত্ত এঁকে ব্যাসার্ধ ও লম্ব যুক্ত করতে হবে। প্রদত্ত, প্রামাণ্য ও অঙ্কন পরিষ্কার লিখুন।",
                            modelAnswer = "প্রমাণ করতে হবে যে বৃত্তের কেন্দ্র থেকে ব্যাস নয় এমন কোনো জ্যা-এর ওপর লম্ব অঙ্কন করলে ওই জ্যা সমদ্বিখণ্ডিত হয়।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "উপপাদ্য: বৃত্তের কোনো বিন্দুতে স্পর্শক ও ওই স্পর্শবিন্দুগামী ব্যাসার্ধ পরস্পর লম্বভাবে থাকে। (প্রমাণ করো)", "প্রদত্ত, অঙ্কন ও লজিক্যাল প্রমাণ।"),
                        HundredQBankItem(3, "একটি বৃত্তের ব্যাসার্ধ ১৩ সেমি এবং কেন্দ্র থেকে জ্যা-এর দূরত্ব ৫ সেমি হলে জ্যা-এর দৈর্ঘ্য কত?", "পিথাগোরাসের উপপাদ্য প্রয়োগ করে উত্তর ২৪ সেমি।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "সম্পাদ্য: পরিবৃত্ত ও অন্তর্বৃত্ত অঙ্কন (Constructions)",
                    boardMarksTag = "বোর্ড নম্বর: ৫-৫",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "ত্রিভুজের পরিবৃত্ত ও অন্তর্বৃত্ত অঙ্কনের সঠিক নিয়ম",
                            wordLimitAndPoints = "শুধুমাত্র জ্যামিতিক অঙ্কন ও বিবরণ।",
                            diagramOrUnderlineTip = "অঙ্কন চিহ্ন (Arcs) স্পষ্ট রাখতে হবে। কোণ সমদ্বিখণ্ডক ও বাহুর লম্ব সমদ্বিখণ্ডক নিখুঁত হতে হবে।",
                            modelAnswer = "ত্রিভুজের যেকোনো দুটি বাহুর লম্ব সমদ্বিখণ্ডক যে বিন্দুতে মিলিত হয় তা পরিকেত্র এবং দুটি কোণের সমদ্বিখণ্ডক অন্তর্কেন্দ্র।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "৫ সেমি, ৬ সেমি ও ৭ সেমি বাহুবিশিষ্ট ত্রিভুজ এঁকে তার পরিবৃত্ত অঙ্কন করো।", "ত্রিভুজ অঙ্কন করে বাহুর লম্ব সমদ্বিখণ্ডক দিয়ে পরিবৃত্ত আঁকতে হবে।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "ত্রিকোণমিতি: উচ্চতা ও দূরত্ব (Heights and Distances)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "উন্নতি কোণ ও অবনতি কোণ সংক্রান্ত গাণিতিক সমস্যা",
                            wordLimitAndPoints = "চিত্রসহ ধাপে ধাপে সমাধান।",
                            diagramOrUnderlineTip = "ডায়াগ্রামে সমকোণী ত্রিভুজ ABC এঁকে tanθ বা sinθ এর অনুপাত ব্যবহার করুন।",
                            modelAnswer = "সমকোণী ত্রিভুজের লম্ব ও ভূমির অনুপাত (tan 30°, tan 45°, tan 60°) ব্যবহার করে টাওয়ার বা গাছের উচ্চতা বের করতে হয়।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "একটি লাইটহাউস থেকে তার দুইপাশে দুটি জাহাজকে যথাক্রমে 30° ও 45° অবনতি কোণে দেখা যায়। লাইটহাউসের উচ্চতা ১৫০ মিটার হলে জাহাজ দুটির দূরত্ব নির্ণয় করো।", "tan অনুপাত ব্যবহার করে দূরত্ব বের করতে হবে।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "রাশিবিজ্ঞান: গড়, মধ্যমা ও সংখ্যাগুরু মান (Statistics)",
                    boardMarksTag = "বোর্ড নম্বর: ১০-১২",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "ক্রমযৌগিক পরিসংখ্যা ও মধ্যমা (Median) নির্ণয়",
                            wordLimitAndPoints = "ছক কাগজ ও ফর্মুলা প্রয়োগ।",
                            diagramOrUnderlineTip = "সূত্র: Median = L + ((N/2 - cf) / f) * h",
                            modelAnswer = "পরিসংখ্যা বিভাজন ছক থেকে কল্পিত গড় বা প্রত্যক্ষ পদ্ধতিতে গড় এবং মধ্যমা নির্ণয় মাধ্যমিক গণিতের সবচেয়ে নিশ্চিত ১০ নম্বর।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "নিচের পরিসংখ্যা বিভাজনের মধ্যমা নির্ণয় করো: (ছক দিয়ে)", "cf বের করে মধ্যমা নির্ণয় সূত্র প্রয়োগ।")
                    )
                )
            )
            WbbseSubject.PHYSICAL_SCIENCE -> listOf(
                HundredSetChapterData(
                    chapterTitle = "গ্যাসের আচরণ (Behavior of Gases)",
                    boardMarksTag = "বোর্ড নম্বর: ৬-৮",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "বয়েল ও চার্লসের সূত্র এবং আদর্শ গ্যাস সমীকরণ (PV = nRT)",
                            wordLimitAndPoints = "সূত্র, গাণিতিক রূপ ও লেখচিত্র।",
                            diagramOrUnderlineTip = "P-V ও V-T লেখচিত্র পরিষ্কার অঙ্কন করুন। পরম শূন্য তাপমাত্রা (-273°C) এর সংজ্ঞা খুব গুরুত্বপূর্ণ।",
                            modelAnswer = "বয়েলের সূত্রানুযায়ী P ∝ 1/V (উষ্ণতা স্থির) এবং চার্লসের সূত্রানুযায়ী V ∝ T (চাপ স্থির)। উভয় মিলে PV = nRT।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(3, "বয়েলের সূত্রটি লেখো এবং এর গাণিতিক রূপ প্রতিষ্ঠা করো।", "P1V1 = P2V2"),
                        HundredQBankItem(3, "পরম শূন্য তাপমাত্রা কাকে বলে? এর মান কত?", "-273°C তাপমাত্রায় আদর্শ গ্যাসের আয়তন তাত্ত্বিকভাবে শূন্য হয়।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "আলো (Light - Reflection & Refraction)",
                    boardMarksTag = "বোর্ড নম্বর: ১২-১৫",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "গোলীয় দর্পণে আলোর প্রতিফলন ও প্রিজমে প্রতিসরণ",
                            wordLimitAndPoints = "রশ্মিচিত্র (Ray Diagram) সহ ব্যাখ্যা।",
                            diagramOrUnderlineTip = "অবতল ও উত্তল লেন্সে প্রতিবিম্ব গঠনের রশ্মিচিত্র পেন্সিল দিয়ে নিখুঁত আঁকতে হবে।",
                            modelAnswer = "লেন্সের ক্ষমতা P = 1/f (মিটার এককে)। প্রিজমের চ্যুতি কোণ δ = i1 + i2 - A।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "উত্তল লেন্সকে অভিসারী লেন্স বলা হয় কেন? একটি বস্তুর প্রতিবিম্ব অসদ ও বিবর্ধিত হওয়ার রশ্মিচিত্র আঁকো।", "আলোকরশ্মি গুচ্ছকে অভিসারী করায়। রশ্মিচিত্র অঙ্কন।"),
                        HundredQBankItem(3, "স্নেলের প্রতিসরণের সূত্রটি লেখো এবং পরম প্রতিসরাঙ্কের সংজ্ঞা দাও।", "sin i / sin r = ধ্রুবক (μ)।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "চলতড়িৎ (Current Electricity)",
                    boardMarksTag = "বোর্ড নম্বর: ১০-১২",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "ওহমের সূত্র, জুলের সূত্র ও বৈদ্যুতিক ক্ষমতা",
                            wordLimitAndPoints = "সংজ্ঞা, সূত্র ও গাণিতিক সমস্যা।",
                            diagramOrUnderlineTip = "সার্কিট ডায়াগ্রামে ফিউজ তার, লাইভ ও নিউট্রাল তারের সঠিক সংযোগ দেখান।",
                            modelAnswer = "বিদ্যুৎ শক্তির বাণিজ্যিক একক কিলোওয়াট-ঘণ্টা (kWh বা ইউনিট)। I = V/R এবং H = I^2Rt / J।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "গৃহস্থালীর বৈদ্যুতিক বর্তনীতে আর্থিং (Earthing) ও ফিউজ তারের ভূমিকা কী? কিলোওয়াট-ঘণ্টা বলতে কী বোঝো?", "নিরাপত্তা রক্ষার্থে আর্থিং এবং অতিরিক্ত প্রবাহ রোধে ফিউজ তার ব্যবহৃত হয়।"),
                        HundredQBankItem(3, "একটি বৈদ্যুতিক বাল্বে 220V ও 100W লেখা আছে। বাল্বটির রোধ কত?", "R = V^2 / P = (220*220)/100 = 484 Ω।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "পর্যায় সারণী ও রাসায়নিক বন্ধন",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "আয়নিক ও সমযোজী যৌগের গঠন (যেমন: NaCl ও H2O)",
                            wordLimitAndPoints = "লুইশ ডট গঠন চিত্র।",
                            diagramOrUnderlineTip = "ইলেকট্রন স্থানান্তর ও শেয়ারিং পরিষ্কারভাবে দেখাতে হবে।",
                            modelAnswer = "সোডিয়াম ক্লোরাইডে ইলেকট্রন আদান-প্রদান ঘটে আয়ন তৈরি হয়, আর জলে ইলেকট্রন জোড় শেয়ার করে সমযোজী বন্ধন গঠিত হয়।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(3, "পর্যায় সারণীতে মেন্ডেলিভের সংশোধিত পর্যায় সূত্রটি লেখো।", "মৌলগুলির ভৌত ও রাসায়নিক ধর্ম তাদের পরমাণু ক্রমাঙ্কের সাথে পর্যায়বৃত্ত।")
                    )
                )
            )
            WbbseSubject.LIFE_SCIENCE -> listOf(
                HundredSetChapterData(
                    chapterTitle = "জীবের সংবেদনশীলতা ও সাড়াপ্রদান (Control & Coordination)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "প্রতিবর্ত পথ (Reflex Arc) ও মানব চোখের উপযোজন",
                            wordLimitAndPoints = "বর্ণনা + চিহ্নিত চিত্র।",
                            diagramOrUnderlineTip = "ডায়াগ্রাম: গ্রাহক অঙ্গ -> সংজ্ঞাবহ স্নায়ু -> স্নায়ুকেন্দ্র -> আজ্ঞাবহ স্নায়ু -> কারক অঙ্গ।",
                            modelAnswer = "প্রতিবর্ত ক্রিয়ার স্নায়বিক পথকে প্রতিবর্ত পথ বলে। মানব চোখে লেন্সের ফোকাস দূরত্বের পরিবর্তন ঘটিয়ে কাছের ও দূরের বস্তু দেখার ক্ষমতাকে উপযোজন বলে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "একটি প্রতিবর্ত পথের পরিচ্ছন্ন চিত্র এঁকে বিভিন্ন অংশ চিহ্নিত করো।", "গ্রাহক থেকে কারক পর্যন্ত চিহ্নিত চিত্র।"),
                        HundredQBankItem(3, "হরমোন ও স্নায়ুতন্ত্রের ৩টি প্রধান পার্থক্য লেখো।", "ক্রিয়ার গতি, স্থায়ীত্ব ও প্রকৃতির পার্থক্য।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "জীবনের প্রবাহমানতা (Continuity of Life)",
                    boardMarksTag = "বোর্ড নম্বর: ১০-১২",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "মাইটোসিস কোষ বিভাজনের প্রফেজ ও মেটাফেজ দশা",
                            wordLimitAndPoints = "দশাসমূহ ও ক্রোমোজোমের আচরণ।",
                            diagramOrUnderlineTip = "চিত্র আঁকুন: বেম তন্তু, ক্রোম্যাটিন জালিকা ও ক্রোমোজোম।",
                            modelAnswer = "মাইটোসিস বিভাজনে মাতৃকোষ সমান দুটি অপত্য কোষে বিভাজিত হয়। প্রফেজে ক্রোমোজোম ঘনীভূত হয় এবং মেটাফেজে বিষুব অঞ্চলে অবস্থান করে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "ডিএনএ (DNA) ও RNA এর মধ্যে ৩টি পার্থক্য লেখো। ইউক্যারিয়োটিক ক্রোমোজোমের রাসায়নিক গঠন বর্ণনা কর।", "শর্করা, নাইট্রোজেন বেস ও স্ট্রাকচারের পার্থক্য।"),
                        HundredQBankItem(3, "মাইটোসিস ও মিয়োসিস কোষ বিভাজনের মূল পার্থক্য কী?", "দেহকোষ বনাম জননকোষ বিভাজন।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "বংশগতি এবং কয়েকটি সাধারণ জিনগত রোগ (Heredity)",
                    boardMarksTag = "বোর্ড নম্বর: ১০-১২",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "মেন্ডেলের দ্বিসংকর জনন পরীক্ষা ও অসংকর জনন",
                            wordLimitAndPoints = "চেকার বোর্ড (Checker Board) সহ ব্যাখ্যা।",
                            diagramOrUnderlineTip = "ফিনোটাইপ অনুপাত (9:3:3:1) এবং জিনোটাইপ উল্লেখ করতে হবে।",
                            modelAnswer = "মেন্ডেলের দ্বিসংকর জনন সূত্রে দেখা যায় দুটি বিপরীত বৈশিষ্ট্যযুক্ত জীবের সংকরায়ণে অপত্য প্রজন্মে লক্ষণগুলি স্বাধীনভাবে বিন্যস্ত হয়।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "মেন্ডেলের স্বাধীন বিন্যাসের সূত্রটি দ্বিসংকর জনন পরীক্ষার সাহায্যে বুঝিয়ে দাও।", "বিশুদ্ধ হলুদ-গোল ও সবুজ-কুঞ্চিত মটরশুঁটির ক্রস ও 9:3:3:1 অনুপাত।"),
                        HundredQBankItem(3, "থ্যালাসেমিয়া রোগের লক্ষণ ও প্রতিকার সংক্ষেপে লেখো।", "রক্তাল্পতা ও জিনগত ত্রুটি।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "অভिव्यক্তি ও অভিযোজন (Evolution & Adaptation)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "ডারউইনবাদ ও উটের জল সংরক্ষণের অভিযোজন",
                            wordLimitAndPoints = "পয়েন্ট আকারে বিবরণ।",
                            diagramOrUnderlineTip = "মূল তত্ত্ব: প্রাকৃতিক নির্বাচন (Natural Selection) ও অতিরিক্ত বংশবৃদ্ধি।",
                            modelAnswer = "ডারউইনের মতে বেশি বংশবৃদ্ধির ফলে সীমিত খাদ্যের জন্য যে সংগ্রাম হয় তাতে যোগ্যতমের উদবর্তন ঘটে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(3, "ল্যামার্কবাদ ও ডারউইনবাদের মূল পার্থক্য কী?", "অর্জিত বৈশিষ্ট্যের উত্তরাধিকার বনাম প্রাকৃতিক নির্বাচন।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "পরিবেশ, তার সম্পদ এবং সংরক্ষণ (Environment)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "বায়ু দূষণের প্রভাব ও গ্রিনহাউস গ্যাস",
                            wordLimitAndPoints = "কারণ, ফলাফল ও প্রতিকার।",
                            diagramOrUnderlineTip = "উল্লেখ করুন: কার্বন ডাইঅক্সাইড, মিথেন ও নাইট্রাস অক্সাইডের ভূমিকা।",
                            modelAnswer = "গ্রিনহাউস গ্যাসের প্রভাবে বিশ্ব উষ্ণায়ন (Global Warming) ঘটছে এবং সমুদ্রের জলস্তর বৃদ্ধি পাচ্ছে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(3, "বায়োডাইভার্সিটি বা জীববৈচিত্র্য হ্রাসের প্রধান কারণগুলি কী কী?", "অরণ্য ধ্বংস ও দূষণ।")
                    )
                )
            )
            WbbseSubject.HISTORY -> listOf(
                HundredSetChapterData(
                    chapterTitle = "ইতিহাসের ধারণা (Ideas of History)",
                    boardMarksTag = "বোর্ড নম্বর: ৬-৮",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "নতুন সামাজিক ইতিহাস ও খেলাধুলার ইতিহাস",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: সাধারণ মানুষের অবদান ও ফুটবলের ইতিহাস।",
                            diagramOrUnderlineTip = "গুরুত্বপূর্ণ: সোমপ্রকাশ পত্রিকা ও হুতোম প্যাঁচার নকশা।",
                            modelAnswer = "আধুনিক ইতিহাসে কেবল রাজবংশের বিবরণ নয়, সাধারণ মানুষ, প্রান্তিক জন এবং খেলাধুলা ও খাদ্যভ্যাসের ইতিহাস সমানভাবে গুরুত্ব পাচ্ছে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(4, "আধুনিক ইতিহাসের উপাদান হিসেবে আত্মজীবনী ও স্মৃতিকথার গুরুত্ব আলোচনা করো।", "ব্যক্তিগত অভিজ্ঞতার সত্যতা ও সামাজিক ছবি।"),
                        HundredQBankItem(2, "ভারতে ক্রিকেট খেলার প্রবর্তন কারা করেছিল?", "বৃটিশরা।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "সংস্কার: বৈশিষ্ট্য ও মূল্যায়ন (Reform Movements)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "বাংলার নবজাগরণ ও রাজা রামমোহন রায় / বিদ্যাসাগরের অবদান",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: সতীদাহ প্রথা রদ ও নারী শিক্ষা বিস্তার।",
                            diagramOrUnderlineTip = "সাল ও আইন: ১৮২৯ সতীদাহ প্রথা রদ, ১৮৫৬ বিধবা বিবাহ আইন।",
                            modelAnswer = "উনিশ শতকে বাংলায় সমাজ সংস্কার আন্দোলনে রাজা রামমোহন রায় ও ঈশ্বরচন্দ্র বিদ্যাসাগর কুসংস্কার দূর করে আধুনিক সমাজ গঠনে অগ্রণী ভূমিকা নেন।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(4, "উচ্চশিক্ষার প্রসারে কলকাতা বিশ্ববিদ্যালয়ের ভূমিকা কী ছিল?", "কলেজ ও বিশ্ববিদ্যালয় স্থাপন করে শিক্ষা বিস্তার।"),
                        HundredQBankItem(2, "হুতুম প্যাঁচার নকশা গ্রন্থটি কার লেখা?", "কালীপ্রসন্ন সিংহ।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "প্রতিরোধ ও বিদ্রোহ: বৈশিষ্ট্য ও বিশ্লেষণ (Rebellions)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "সাঁওতাল বিদ্রোহ ও কোল বিদ্রোহের কারণ ও গুরুত্ব",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: দিকু মহাজনদের অত্যাচার ও সিধু-কানহুর নেতৃত্ব।",
                            diagramOrUnderlineTip = "তারিখ ও নেতা: ১৮৫৫ সাঁওতাল বিদ্রোহ, সিধু ও কানু।",
                            modelAnswer = "ব্রিটিশ ঔপনিবেশিক শাসন ও মহাজনদের শোষণের বিরুদ্ধে সাঁওতাল উপজাতিরা অস্ত্র ধারণ করেছিল যা ভারতের ইতিহাসে যুগান্তকারী।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(4, "সাঁওতাল বিদ্রোহের কারণ ও ফলাফল আলোচনা করো।", "জমি হারিয়ে ঋণগ্রস্ত হওয়া ও মহাজনদের উচ্ছেদ।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "সংঘবদ্ধতার গোড়ার কথা: 1857 সালের মহাবিদ্রোহ",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "১৮৫৭ সালের মহাবিদ্রোহের প্রকৃতি ও চরিত্র",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: সিপাহী বিদ্রোহ নাকি ভারতের প্রথম স্বাধীনতা সংগ্রাম।",
                            diagramOrUnderlineTip = "নেতৃত্ব: ঝাঁসির রানি লক্ষ্মীবাই, কুনওয়ার সিং, মঙ্গল পাণ্ডে।",
                            modelAnswer = "১৮৫৭ সালের মহাবিদ্রোহ ছিল ব্রিটিশ শাসনের বিরুদ্ধে ভারতীয়দের প্রথম সশস্ত্র গণ-অভ্যুত্থান।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(4, "১৮৫৭ সালের মহাবিদ্রোহকে কেন 'ভারতের প্রথম স্বাধীনতা সংগ্রাম' বলা হয়?", "সর্বভারতীয় চরিত্র ও ব্রিটিশ শাসন হঠানোর ঐক্যবদ্ধ প্রচেষ্টা।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "বিংশ শতকে ভারতের কৃষক, শ্রমিক ও বামপন্থী আন্দোলন",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "একা আন্দোলন ও তেভাগা আন্দোলন",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: কৃষকদের অধিকার ও ফসলের দুই-তৃতীয়াংশ দাবি।",
                            diagramOrUnderlineTip = "স্থান ও সাল: ১৯৪৬ বাংলা, তেভাগা আন্দোলন।",
                            modelAnswer = "ভারতের স্বাধীনতা সংগ্রামের পাশাপাশি কৃষকরা জমিদার ও জোতদারদের শোষণের বিরুদ্ধে তেভাগা ও একা আন্দোলনে অংশ নেয়।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(4, "তেভাগা আন্দোলনের সংক্ষিপ্ত বিবরণ দাও।", "ফলনের দুই-তৃতীয়াংশ কৃষকদের দিতে হবে এই দাবিতে আন্দোলন।")
                    )
                )
            )
            WbbseSubject.GEOGRAPHY -> listOf(
                HundredSetChapterData(
                    chapterTitle = "বহির্জাত প্রক্রিয়া ও তাদের দ্বারা সৃষ্ট ভূরূপ (Exogenic Processes)",
                    boardMarksTag = "বোর্ড নম্বর: ৮-১০",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "নদী, হিমবাহ ও বায়ুর দ্বারা সৃষ্ট ভূমিরূপ (যেমন: বদ্বীপ, ড্রামলিন, বারখান)",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: ক্ষয় ও সঞ্চয়জাত ভূমিরূপের চিত্র ও সংজ্ঞা।",
                            diagramOrUnderlineTip = "ডায়াগ্রাম: গিরিখাত, ক্যানিয়ন, ইউ-আকৃতির উপত্যকা পেন্সিল দিয়ে অঙ্কন করুন।",
                            modelAnswer = "নদী, হিমবাহ ও বায়ু প্রভৃতি বহির্জাত শক্তি ভূপৃষ্ঠের ক্ষয় ও সঞ্চয়ের মাধ্যমে বিভিন্ন ভূমিরূপ যেমন জলপ্রপাত, করি, মোরেইন ইত্যাদি সৃষ্টি করে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "হিমবাহের ক্ষয়কার্যের ফলে গঠিত যেকোনো তিনটি ভূমিরূপের সচিত্র বিবরণ দাও।", "করি, রচে মতানে ও ফিওর্ড।"),
                        HundredQBankItem(3, "মরুভূমিতে বায়ুর সঞ্চয়কার্যের ফলে গঠিত বারখান (Barchan) কীভাবে সৃষ্টি হয়?", "বায়ুর গতিপথে বালুকারাশি অর্ধচন্দ্রাকারে জমে বারখান তৈরি হয়।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "বায়ুমণ্ডল (Atmosphere)",
                    boardMarksTag = "বোর্ড নম্বর: ১০-১২",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "বায়ুমণ্ডলের স্তরবিন্যাস ও উষ্ণতার তারতম্য",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: ট্রপোস্ফিয়ার, স্ট্রাটোস্ফিয়ারের বৈশিষ্ট্য ও ওজন স্তর।",
                            diagramOrUnderlineTip = "চিত্র: উচ্চতা বাড়ার সাথে উষ্ণতার পরিবর্তন (ল্যাপস রেট)।",
                            modelAnswer = "ট্রপোস্ফিয়ারে উচ্চতা বাড়লে উষ্ণতা কমে (প্রতি ১ কিলোমিটারে ৬.৫°C), কিন্তু স্ট্রাটোস্ফিয়ারে উচ্চতা বাড়লে উষ্ণতা বাড়ে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "বায়ুমণ্ডলের উষ্ণতার তারতম্যের প্রধান কারণগুলি আলোচনা করো। স্ট্রাটোস্ফিয়ারের গুরুত্ব কী?", "সূর্যালোকের পতন কোণ, উচ্চতা ও সমুদ্র থেকে দূরত্ব।"),
                        HundredQBankItem(3, "গ্রিনহাউস গ্যাস বিশ্ব উষ্ণায়নে কীভাবে প্রভাব ফেলে?", "তাপ আটকে রেখে বায়ুমণ্ডল গরম করে।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "বারিমণ্ডল (Hydrosphere)",
                    boardMarksTag = "বোর্ড নম্বর: ৬-৮",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "জোয়ার-ভাটা সৃষ্টির কারণ ও ফলাফল",
                            wordLimitAndPoints = "শব্দসীমা: ১২০ শব্দ • মূল পয়েন্ট: চন্দ্র ও সূর্যের আকর্ষণ এবং পৃথিবীর অপকেন্দ্র বল।",
                            diagramOrUnderlineTip = "চিত্র: সিজিজি (Syzygy) - ভরা কোটাল ও মরা কোটাল।",
                            modelAnswer = "চন্দ্র ও সূর্যের আকর্ষণ বলের প্রভাবে সমুদ্রের জল নিয়মিত ফুলে ওঠাকে জোয়ার এবং নেমে যাওয়াকে ভাটা বলে।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(3, "মুখ্য জোয়ার ও গৌণ জোয়ারের মধ্যে পার্থক্য কী?", "চন্দ্রের সামনে মুখ্য জোয়ার এবং বিপরীত দিকে অপকেন্দ্র বলে গৌণ জোয়ার হয়।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "ভারত: প্রাকৃতিক পরিবেশ ও জলবায়ু (India Physical)",
                    boardMarksTag = "বোর্ড নম্বর: ১২-১৫",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "ভারতের ভূপ্রাকৃতিক বিভাগ ও মৌসুমি বায়ুর প্রভাব",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: হিমালয় পর্বতমালা ও দক্ষিণ-পশ্চিম মৌসুমি বায়ু।",
                            diagramOrUnderlineTip = "মানচিত্র: ভারতের মানচিত্রে কর্কটক্রান্তি রেখা ও পর্বতমালা চিহ্নিতকরণ।",
                            modelAnswer = "ভারতের জলবায়ু মূলত মৌসুমি বায়ু দ্বারা নিয়ন্ত্রিত। বর্ষাকালে দক্ষিণ-পশ্চিম মৌসুমি বায়ুর প্রভাবে দেশে সর্বাধিক বৃষ্টিপাত হয়।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "ভারতের জলবায়ুর নিয়ন্ত্রণে মৌসুমি বায়ুর প্রভাব বিস্তারিত আলোচনা করো।", "মৌসুমি বায়ুর আগমন ও প্রত্যাবর্তন।"),
                        HundredQBankItem(3, "ভারতের উত্তর ভারতের নদনদী ও দক্ষিণ ভারতের নদনদীর ৩টি প্রধান পার্থক্য লেখো।", "হিমবাহ বাহিত চিরপ্রবাহী বনাম বৃষ্টিপৃষ্ট অনিত্যবহ নদী।")
                    )
                ),
                HundredSetChapterData(
                    chapterTitle = "ভারত: অর্থনৈতিক পরিবেশ ও জনসংখ্যা (India Economic)",
                    boardMarksTag = "বোর্ড নম্বর: ১০-১২",
                    isVviHighWeight = true,
                    rulesAndSuggestions = listOf(
                        HundredRuleItem(
                            title = "ভারতের কৃষি ও প্রধান শিল্প (লোহা-ইস্পাত, কার্পাস বয়ন)",
                            wordLimitAndPoints = "শব্দসীমা: ১৫০ শব্দ • মূল পয়েন্ট: ধান ও গম চাষের অনুকূল পরিবেশ এবং শিল্পের কাঁচামাল।",
                            diagramOrUnderlineTip = "মানচিত্র: দুর্গাপুর, জামশেদপুর, মুম্বাই, চেন্নাই চিহ্নিত করা।",
                            modelAnswer = "ভারতের অর্থনীতি মূলত কৃষিনির্ভর। গম ও ধান উৎপাদনে উপযুক্ত উষ্ণতা ও পর্যাপ্ত বৃষ্টিপাত প্রয়োজন। লোহা-ইস্পাত শিল্পের জন্য কয়লা ও লোহা আকরিক নিকটবর্তী অঞ্চলে থাকা আবশ্যক।"
                        )
                    ),
                    questionBank = listOf(
                        HundredQBankItem(5, "ভারতের চা বা কার্পাস বয়ন শিল্পের অনুকূল প্রাকৃতিক পরিবেশের বিবরণ দাও।", "উষ্ণতা, বৃষ্টিপাত ও মৃত্তিকা।"),
                        HundredQBankItem(3, "ভারতের জনসংখ্যা বৃদ্ধির প্রধান কারণগুলি কী কী?", "উচ্চ জন্মহার ও উন্নত স্বাস্থ্যসেবা।")
                    )
                )
            )
        }
    }
}

@Composable
fun HundredSetScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedSubject by remember { mutableStateOf<WbbseSubject?>(null) }
    var selectedChapter by remember { mutableStateOf<HundredSetChapterData?>(null) }
    var activeTab by remember { mutableStateOf(0) } // 0: Suggestions, 1: QBank, 2: AI Chat
    var isBlueprintExpanded by remember { mutableStateOf(false) }

    BackHandler {
        if (selectedChapter != null) {
            selectedChapter = null
        } else if (selectedSubject != null) {
            selectedSubject = null
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (selectedChapter != null) selectedChapter = null
                            else if (selectedSubject != null) selectedSubject = null
                            else onBack()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "১০০-তে ১০০ সেট ✔ (100/100 Master Hub)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreenProgress
                        )
                        Text(
                            text = when {
                                selectedChapter != null -> "${selectedSubject?.bengaliName} • ${selectedChapter?.chapterTitle}"
                                selectedSubject != null -> "${selectedSubject?.bengaliName} • সম্পূর্ণ সিলেবাস"
                                else -> "মাধ্যমিক ২০২৬ শতভাগ নিশ্চিতকরণ সেট (৭টি বিষয়)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Content Flow
            when {
                selectedChapter != null -> {
                    val chapter = selectedChapter!!
                    Column(modifier = Modifier.fillMaxSize()) {
                        ScrollableTabRow(
                            selectedTabIndex = activeTab,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            edgePadding = 16.dp,
                            indicator = { tabPositions ->
                                if (activeTab < tabPositions.size) {
                                    TabRowDefaults.SecondaryIndicator(
                                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                                        color = EmeraldGreenProgress
                                    )
                                }
                            }
                        ) {
                            Tab(
                                selected = activeTab == 0,
                                onClick = { activeTab = 0 },
                                text = { Text("🎯 ১০০/১০০ সাজেশন ও রুলস", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = activeTab == 1,
                                onClick = { activeTab = 1 },
                                text = { Text("📚 অধ্যায় কোয়েশ্চেন ব্যাংক", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = activeTab == 2,
                                onClick = { activeTab = 2 },
                                text = { Text("🤖 চ্যাপ্টার AI চ্যাট", fontWeight = FontWeight.Bold) }
                            )
                        }

                        when (activeTab) {
                            0 -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("hundred_rules_list"),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    item {
                                        Surface(
                                            color = EmeraldGreenProgress.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(imageVector = Icons.Rounded.Verified, contentDescription = null, tint = EmeraldGreenProgress)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${chapter.chapterTitle} • ${chapter.boardMarksTag}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldGreenProgress
                                                    )
                                                    Text(
                                                        text = "এই অধ্যায় থেকে মাধ্যমিক পরীক্ষায় ১০০-তে ১০০ পাওয়ার জন্য নিখুঁত শব্দসীমা, ডায়াগ্রাম ও মূল পয়েন্ট নিচে দেওয়া হলো।",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    items(chapter.rulesAndSuggestions) { rule ->
                                        Card(
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.5.dp, EmeraldGreenProgress.copy(alpha = 0.45f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Verified,
                                                        contentDescription = null,
                                                        tint = EmeraldGreenProgress,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Text(
                                                        text = rule.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }

                                                Surface(
                                                    color = EmeraldGreenProgress.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text(
                                                        text = rule.wordLimitAndPoints,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = EmeraldGreenProgress,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    )
                                                }

                                                Surface(
                                                    color = WarmAmberQuiz.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Text(
                                                        text = "💡 টিপস: ${rule.diagramOrUnderlineTip}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                    )
                                                }

                                                Surface(
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = "আদর্শ ১০০/১০০ উত্তর:",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                        Text(
                                                            text = rule.modelAnswer,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // One-Tap AI Generator Button for Chapter
                                    item {
                                        Button(
                                            onClick = {
                                                onShowMessage("✨ '${chapter.chapterTitle}' অধ্যায়ের নতুন ১০০/১০০ প্রশ্ন ও মডেল উত্তর AI জেনারেট করছে...")
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = OnlineCobalt,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("ai_generate_chapter_questions_btn")
                                        ) {
                                            Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "✨ এই অধ্যায়ের আরও ১০০/১০০ প্রশ্ন তৈরি করো (AI)",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            1 -> {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("hundred_qbank_list"),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(chapter.questionBank) { qb ->
                                        Card(
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        color = OnlineCobalt.copy(alpha = 0.16f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "${qb.mark} নম্বর",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = OnlineCobalt,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = "মাধ্যমিক স্ট্যান্ডার্ড",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = qb.question,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                                Text(
                                                    text = "উত্তর: ${qb.answer}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            2 -> {
                                HundredAiChatTab(
                                    subject = selectedSubject ?: WbbseSubject.BENGALI,
                                    chapterTitle = chapter.chapterTitle,
                                    onShowMessage = onShowMessage
                                )
                            }
                        }
                    }
                }
                selectedSubject != null -> {
                    val subj = selectedSubject!!
                    val chapters = HundredSetRepository.getChaptersForSubject(subj)
                    val blueprintText = HundredSetRepository.getSubjectBlueprint(subj)

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("hundred_chapters_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Subject Blueprint Banner Card (Expandable)
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.2.dp, EmeraldGreenProgress.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { isBlueprintExpanded = !isBlueprintExpanded },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Psychology,
                                                contentDescription = null,
                                                tint = EmeraldGreenProgress,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Text(
                                                text = "📊 বোর্ড মার্কস ডিস্ট্রিবিউশন ও কোন অধ্যায় কেন গুরুত্বপূর্ণ",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldGreenProgress
                                            )
                                        }
                                        Icon(
                                            imageVector = if (isBlueprintExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = EmeraldGreenProgress
                                        )
                                    }

                                    AnimatedVisibility(visible = isBlueprintExpanded) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            Text(
                                                text = blueprintText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "${subj.bengaliName} • সমস্ত অধ্যায় (${chapters.size}টি)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        items(chapters) { ch ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    width = if (ch.isVviHighWeight) 1.5.dp else 1.dp,
                                    color = if (ch.isVviHighWeight) EmeraldGreenProgress.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedChapter = ch }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(EmeraldGreenProgress.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = EmeraldGreenProgress,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = ch.chapterTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (ch.isVviHighWeight) {
                                                Surface(
                                                    color = WarmAmberQuiz.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = "⭐ VVI",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = WarmAmberQuiz,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                color = OnlineCobalt.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = ch.boardMarksTag,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = OnlineCobalt,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = "🎯 ${ch.rulesAndSuggestions.size}টি রুলস • ${ch.questionBank.size}টি কোয়েশ্চেন",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("hundred_subjects_grid"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                color = EmeraldGreenProgress.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, EmeraldGreenProgress.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "🎯 ১০০-তে ১০০ কনফার্মেশন মাস্টার হাব (৭টি বিষয়)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreenProgress
                                    )
                                    Text(
                                        text = "যেকোনো বিষয় নির্বাচন করুন। প্রতিটি বিষয়ের সমস্ত সরকারি WBBSE Class 10 অধ্যায়ের জন্য রয়েছে VVI হাই-ওয়েটেজ সাজেশন, বোর্ড মার্কস ট্যাগ এবং এক-ট্যাপ AI প্রশ্ন জেনারেটর।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(WbbseSubject.entries) { subj ->
                            val chCount = HundredSetRepository.getChaptersForSubject(subj).size
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedSubject = subj }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PixelArtSubjectIcon(
                                        subject = subj,
                                        size = 42.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = subj.bengaliName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${subj.englishName} • $chCount টি সম্পূর্ণ অধ্যায়",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HundredAiChatTab(
    subject: WbbseSubject,
    chapterTitle: String,
    onShowMessage: (String) -> Unit
) {
    var userInput by remember { mutableStateOf("") }
    var chatLog by remember {
        mutableStateOf(
            listOf(
                "🤖 চ্যাপ্টার AI মেন্টর: আমি ${subject.bengaliName} এর '$chapterTitle' অধ্যায়ের জন্য প্রস্তুত। এই অধ্যায়ের কোনো কঠিন প্রশ্ন, ডায়াগ্রাম বা আপনার লেখা উত্তর ১০০/১০০ পাওয়ার উপযোগী কিনা তা জানতে আমাকে যেকোনো প্রশ্ন করুন।"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chatLog) { msg ->
                Surface(
                    color = if (msg.startsWith("🤖")) MaterialTheme.colorScheme.surfaceVariant else OnlineCobalt.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = userInput,
                onValueChange = { userInput = it },
                placeholder = { Text("এই অধ্যায় সম্পর্কে AI-কে কিছু জিজ্ঞাসা করো...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("hundred_ai_chat_input"),
                singleLine = true
            )
            IconButton(
                onClick = {
                    if (userInput.isNotBlank()) {
                        val q = userInput
                        chatLog = chatLog + "👤 আপনি: $q" + "🤖 চ্যাপ্টার AI মেন্টর: '$chapterTitle' অধ্যায়ের ক্ষেত্রে '$q' প্রশ্নটির উত্তর হলো: মাধ্যমিক পরীক্ষায় ১০০-তে ১০০ পেতে হলে মূল পয়েন্ট ও প্রাসঙ্গিক ডায়াগ্রাম আবশ্যিক। (সবাই এই উত্তর লিখে সর্বোচ্চ নম্বর পায়!)"
                        userInput = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(OnlineCobalt, CircleShape)
                    .testTag("hundred_ai_chat_send_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send",
                    tint = Color.White
                )
            }
        }
    }
}
