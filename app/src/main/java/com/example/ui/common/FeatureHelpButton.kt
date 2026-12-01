package com.example.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DeepNavyBackground
import com.example.ui.theme.EmeraldGreenProgress
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.OffWhiteText
import com.example.ui.theme.RoyalBlueStudy
import com.example.ui.theme.WarmAmberQuiz

@Immutable
data class FeatureHelpGuide(
    val id: String,
    val title: String,
    val purpose: String,
    val howToUseSteps: List<String>
)

/**
 * Lightweight 20.dp circular "?" help icon badge.
 * Consumes its own tap via Modifier.clickable so it opens the Bengali AlertDialog guide
 * WITHOUT triggering any parent card/button onClick handler.
 */
@Composable
fun FeatureHelpButton(
    title: String,
    purpose: String,
    howToUseSteps: List<String>,
    modifier: Modifier = Modifier,
    accentColor: Color = WarmAmberQuiz,
    testTag: String? = null
) {
    var showGuide by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(DeepNavyBackground.copy(alpha = 0.85f))
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.85f),
                shape = CircleShape
            )
            .semantics {
                contentDescription = "$title সহায়িকা"
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, radius = 12.dp, color = accentColor),
                role = Role.Button,
                onClick = { showGuide = true }
            )
            .then(
                if (!testTag.isNullOrBlank()) Modifier.testTag(testTag) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "?",
            fontSize = 11.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
            textAlign = TextAlign.Center
        )
    }

    if (showGuide) {
        val bnDigits = remember { listOf("১", "২", "৩") }
        AlertDialog(
            onDismissRequest = { showGuide = false },
            containerColor = DarkSlateCard,
            titleContentColor = OffWhiteText,
            textContentColor = MutedSlateText,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = OffWhiteText
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "কাজ কী:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        )
                        Text(
                            text = purpose,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhiteText
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "কীভাবে ব্যবহার করবে:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldGreenProgress
                        )
                        howToUseSteps.forEachIndexed { index, step ->
                            val num = bnDigits.getOrElse(index) { (index + 1).toString() }
                            Text(
                                text = "$num. $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlateText,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showGuide = false },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlueStudy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("feature_help_got_it_btn")
                ) {
                    Text(
                        text = "বুঝেছি",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            modifier = Modifier.testTag("feature_help_guide_dialog")
        )
    }
}

@Composable
fun FeatureHelpButton(
    guide: FeatureHelpGuide,
    modifier: Modifier = Modifier,
    accentColor: Color = WarmAmberQuiz,
    testTag: String? = "help_btn_${guide.id}"
) {
    FeatureHelpButton(
        title = guide.title,
        purpose = guide.purpose,
        howToUseSteps = guide.howToUseSteps,
        modifier = modifier,
        accentColor = accentColor,
        testTag = testTag
    )
}

/**
 * Lightweight Bengali guides strictly for the 5 major, complex features.
 */
object FeatureHelpGuides {

    val SHORT_MASTER = FeatureHelpGuide(
        id = "short_master",
        title = "শর্ট মাস্টার (Short Master)",
        purpose = "মাধ্যমিকের ৭টি বিষয়ের ৭,০০০+ MCQ ও ১ নম্বরের SAQ প্রশ্নের অফলাইন প্র্যাকটিস ব্যাংক।",
        howToUseSteps = listOf(
            "পছন্দের বিষয় বেছে 'অধ্যায়ভিত্তিক' বা 'সম্পূর্ণ সিলেবাস' মোড নির্বাচন করো।",
            "প্রশ্নের ধরন (MCQ/SAQ/মিক্সড) ও সংখ্যা (১০–১০০) ঠিক করে পরীক্ষা শুরু করো।",
            "শেষে উত্তর মিলিয়ে নাও—ভুল প্রশ্নগুলো নিজে থেকেই অটো-রিভিশনে যুক্ত হবে।"
        )
    )

    val CRAFTING = FeatureHelpGuide(
        id = "crafting",
        title = "ক্রাফটিং (Crafting)",
        purpose = "নিজের ভাষায় বড় উত্তর বানিয়ে লেখার কৌশল, খাতার ছবি যাচাই এবং ২–৪টি প্রশ্ন মিলিয়ে ১টি মাস্টার উত্তর তৈরির টুল।",
        howToUseSteps = listOf(
            "উপরে 'অনলাইন AI' বা 'অফলাইন AI' বেছে নাও।",
            "১ম ট্যাবে প্রশ্ন লিখে বানিয়ে লেখার ফর্মুলা দেখো ও হাতে লেখা খাতার ছবি যাচাই করো।",
            "২য় ট্যাবে ২–৪টি সম্পর্কিত বড় প্রশ্ন লিখে একটি অল-ইন-ওয়ান মাস্টার উত্তর বানাও।"
        )
    )

    val FAST_LEARNING = FeatureHelpGuide(
        id = "fast_learning",
        title = "ফাস্ট লার্নিং (Fast Learning)",
        purpose = "কম সময়ে বেশি নম্বর তোলার জন্য ওয়েটেজ-ভিত্তিক VVI সিলেবাস, বিগত বছরের প্রশ্ন ও সেলফ-রিপোর্ট।",
        howToUseSteps = listOf(
            "বিষয় বাছাই করে বেশি নম্বর আসা VVI অধ্যায়গুলো আগে পড়ে নাও।",
            "বিগত মাধ্যমিকের প্রশ্নোত্তর ও অধ্যায়ভিত্তিক চ্যাট দিয়ে সন্দেহ দূর করো।",
            "পড়া শেষ হলে সেলফ-রিপোর্ট আপডেট করে প্রস্তুতির অগ্রগতি দেখো।"
        )
    )

    val BRAHMASTRAM = FeatureHelpGuide(
        id = "brahmastram",
        title = "ব্রহ্মাস্ত্র ও পরীক্ষা",
        purpose = "মাধ্যমিকের নিশ্চিত কমন (VVI) সাজেশন নোটস ও সময়-নির্ধারিত বোর্ড মক টেস্টের প্রস্তুতি কেন্দ্র।",
        howToUseSteps = listOf(
            "যেকোনো বিষয় খুলে বাছাইকৃত নিশ্চিত কমন (VVI) সাজেশন নোটস পড়ে নাও।",
            "প্রয়োজনীয় নোটস এক ট্যাপে PDF হিসেবে অফলাইনে সেভ করো।",
            "টাইমড মক টেস্ট দিয়ে পরীক্ষার হলের মতো নিজের প্রস্তুতি যাচাই করো।"
        )
    )

    val OFFLINE_MODEL_SETTINGS = FeatureHelpGuide(
        id = "offline_model_settings",
        title = "স্মার্ট সেটিংস (অফলাইন ও অনলাইন)",
        purpose = "অফলাইন GGUF ও অনলাইন Gemini/ChatGPT/Claude মডেলের বিস্তারিত তথ্য, API Key, ভয়েস ও অ্যাপ লক নিয়ন্ত্রণ।",
        howToUseSteps = listOf(
            "অনলাইন AI-এর জন্য API Key পেস্ট করে 'সেভ ও যাচাই করুন' চাপো — মডেল ও টোকেন লিমিট অটো-ডিটেক্ট হবে।",
            "অফলাইন GGUF ফাইল যুক্ত করতে 'GGUF ফাইল ইম্পোর্ট করো' চাপো এবং টেকনিক্যাল টুলের জন্য 'অ্যাডভান্সড GGUF সেটিংস' খোলো।",
            "নিচ থেকেই বাংলা/ইংরেজি ভয়েস, ৪-সংখ্যার PIN অ্যাপ লক এবং প্রোগ্রেস ব্যাকআপ সেট করতে পারবে।"
        )
    )

    val ONLINE_EXAM_STUDIO = FeatureHelpGuide(
        id = "online_exam_studio",
        title = "অনলাইন MCQ, SAQ ও বড় প্রশ্ন",
        purpose = "চ্যাটিং ছাড়াই বিষয়, অধ্যায় ও প্রশ্ন সংখ্যা বেছে প্রতিবার ১০০% নতুন ও রিপিট-মুক্ত অনলাইন পরীক্ষা দেওয়া এবং AI দিয়ে খাতা যাচাই করা।",
        howToUseSteps = listOf(
            "বিষয়, নির্দিষ্ট অধ্যায় (বা সম্পূর্ণ সিলেবাস), MCQ/SAQ/বড় প্রশ্ন ও সংখ্যা (১০–১২০) বেছে 'পরীক্ষা শুরু করুন' চাপো।",
            "MCQ সরাসরি ট্যাপ করো এবং SAQ বা বড় প্রশ্নের উত্তর টাইপ করো অথবা খাতার ছবি ক্যামেরা/গ্যালারি থেকে আপলোড করো।",
            "জমা দিলেই AI মূল্যায়ন, ভুল সংশোধন ও মডেল উত্তর 'ফলাফল' ও 'ভুলের খাতায়' সেভ হবে এবং XP বাড়বে।"
        )
    )

    val READING_LEARNING = FeatureHelpGuide(
        id = "reading_learning",
        title = "স্মার্ট রিডিং ও লার্নিং",
        purpose = "এক জায়গাতেই ৭টি বিষয়ের ৭৭টি অধ্যায়ের রিডিং, অডিও, ২ডি ডায়াগ্রাম, সহজ বুলেট নোট, AI ডিপ-ডাইভ, ফেইনম্যান চেক ও কুইক টেস্ট।",
        howToUseSteps = listOf(
            "১ম ট্যাব 'রিডিং ও অডিও'-তে ২ডি ডায়াগ্রামসহ গল্প/কবিতা/অনুবাদ/অঙ্ক পড়ো ও পুরুষ-নারী কণ্ঠে শোনো।",
            "২য় ট্যাব 'স্মার্ট লার্নিং ও ফেইনম্যান'-এ সহজ পয়েন্ট পড়ো, 'AI দিয়ে আরও বিস্তারিত পড়ো' চাপো ও নিজের ভাষায় বুঝিয়ে দিয়ে ফেইনম্যান চেক দাও।",
            "শেষে 'পড়া শেষ — কুইক টেস্ট দাও' চেপে অধ্যায় কুইজ দাও অথবা অঙ্ক খাতায় কষে ছবি দিয়ে ধাপে ধাপে যাচাই করাও।"
        )
    )

    val TEN_YEARS_EXAM = FeatureHelpGuide(
        id = "ten_years_exam",
        title = "Ten Years Exam (২০১৭–২০২৬ ও টেস্ট পেপার)",
        purpose = "মাধ্যমিকের ৭টি বিষয়ের বিগত ১০ বছরের (২০১৭–২০২৬) বোর্ড প্রশ্নপত্র এবং টেস্ট পেপার সেট ১, ২, ৩ আগে পড়ে-মুখস্থ করে সরাসরি টাইমড পরীক্ষা দেওয়ার ব্যবস্থা।",
        howToUseSteps = listOf(
            "উপরে ৭টি বিষয়ের যেকোনো একটি বেছে নাও এবং ২০১৭–২০২৬ সাল অথবা টেস্ট পেপার সেট (১, ২, ৩) নির্বাচন করো।",
            "প্রথমে প্রশ্ন ও মডেল উত্তরগুলো মনোযোগ দিয়ে পড়ো (অনলাইন থাকলে আরও নতুন বোর্ড-প্যাটার্ন সেটও বানাতে পারবে)।",
            "পড়া শেষ হলে নিচের 'স্টার্ট টেস্ট' বাটনে চাপো—পরীক্ষা শেষেই নম্বর, বিস্তারিত বিশ্লেষণ ও ফলাফল ট্যাবে স্কোর সেভ হবে।"
        )
    )
}
