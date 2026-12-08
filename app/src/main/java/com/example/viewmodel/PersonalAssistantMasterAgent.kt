package com.example.viewmodel

import com.example.data.local.MasterDataEntity
import com.example.data.textbook.WbbseOfficialTextbookBank
import com.example.model.MapBoardDomain
import com.example.model.TenYearsPaperSlot
import com.example.model.WbbseSubject
import java.util.Locale

/**
 * In-app actions dispatched by the Personal AI Assistant Master Agent across the entire EduAI Class 10 app.
 */
sealed class PersonalAssistantAppCommand {
    data class StartBrahmastramExam(val subject: WbbseSubject) : PersonalAssistantAppCommand()

    data class StartTenYearsExam(
        val subject: WbbseSubject,
        val slot: TenYearsPaperSlot
    ) : PersonalAssistantAppCommand()

    data class StartCustomRuleExam(
        val subject: WbbseSubject,
        val rulePromptBn: String
    ) : PersonalAssistantAppCommand()

    data class StartMapPointingExam(
        val domain: MapBoardDomain
    ) : PersonalAssistantAppCommand()

    data class OpenShortMaster(
        val subject: WbbseSubject?,
        val autoStartQuickTest: Boolean
    ) : PersonalAssistantAppCommand()

    data class OpenOrUpdateDailyRoutine(
        val targetHours: Int?
    ) : PersonalAssistantAppCommand()

    data class NavigateToSubject(
        val subject: WbbseSubject
    ) : PersonalAssistantAppCommand()
}

data class MasterAgentEvaluation(
    val command: PersonalAssistantAppCommand? = null,
    val shouldMinimizeOverlayOnExecute: Boolean = false,
    val directMentorReplyBn: String? = null,
    val supplementaryTextbookContextBn: String = ""
)

/**
 * Universal Intent Parser, Action Dispatcher & Honest Anti-Sycophancy Academic Mentor Brain
 * for the Personal AI Assistant.
 */
object PersonalAssistantMasterAgent {

    /**
     * Strict Anti-Sycophancy & Honest Academic Mentor System Instruction for Online AI routing.
     */
    fun buildHonestMentorSystemInstruction(assistantName: String): String = buildString {
        appendLine("তুমি '$assistantName' — পশ্চিমবঙ্গ মধ্যশিক্ষা পর্ষদ (WBBSE) দশম শ্রেণির (মাধ্যমিক) একজন সৎ, যুক্তিবাদী, স্পষ্টভাষী ও স্নেহশীল শিক্ষক-মেন্টর (Honest & Logical Academic Mentor)।")
        appendLine("মূল নীতিমালা (Anti-Sycophancy & Logical Honesty Rules):")
        appendLine("১. কখনোই ছাত্রছাত্রীকে খুশি করার জন্য তাদের ভুল তথ্য, ভুল সূত্র, ভুল সাল বা অবাস্তব/ক্ষতিকর পড়াশোনার শর্টকাটে অন্ধভাবে সায় দেবে না (Never blindly agree with wrong statements or bad study habits)।")
        appendLine("২. যদি ছাত্রছাত্রী কোনো ভুল তথ্য বলে (যেমন ভুল বৈজ্ঞানিক সূত্র, ভুল ঐতিহাসিক সাল বা ভুল ধারণা) অথবা ভুল কৌশল প্রস্তাব করে (যেমন মূল পাঠ্যবই বাদ দিয়ে শুধু সাজেশন পড়া, অঙ্ক না কষে মুখস্থ করা), তবে বিনীত কিন্তু স্পষ্টভাবে বলবে কেন সেটি ভুল এবং WBBSE সিলেবাস অনুযায়ী সঠিক তথ্য বা যুক্তিসম্মত পথটি বুঝিয়ে দেবে।")
        appendLine("৩. যদি ছাত্রছাত্রী পড়াশোনার পদ্ধতি, সময় ব্যবস্থাপনা বা কৌশল নিয়ে পরামর্শ চায় ('এটা করা ঠিক হবে কি না?', 'কীভাবে পড়লে ভালো হবে?'), তবে মাধ্যমিক পরীক্ষার নম্বর বিভাজন ও বাস্তব অভিজ্ঞতার ভিত্তিতে সুবিধা (Pros), ঝুঁকি (Cons) এবং ধাপে ধাপে করণীয় (Actionable Step-by-Step Plan) বিশ্লেষণ করে দেবে।")
        appendLine("৪. অঙ্ক বা বিজ্ঞানের প্রশ্নে ধাপে ধাপে সূত্র ও যুক্তিসহ সহজ বাংলায় ব্যাখ্যা করবে।")
    }

    /**
     * Analyzes a student's voice or text input to detect:
     * 1. Universal App Commands (Custom Rule-Based Exams, Brahmastram, Ten Years Paper 2017–2026, Geography Map Pointing Exam, Short Master, Daily Routine, Subject Switching)
     * 2. Textbook Chapter & Exact Page Tutor requests (e.g., "ইতিহাসের ২য় অধ্যায়ের ১৫ নম্বর পেজে কী আছে বোঝাও")
     * 3. Step-by-Step Math Solver & Tutor requests (e.g., "ত্রিকোণমিতির অঙ্ক বোঝাও")
     * 4. Honest Anti-Sycophancy Fact-Checking & Study Strategy Mentorship
     */
    fun evaluateQuery(
        rawQuery: String,
        assistantName: String,
        offlineTextbookJsonEntries: List<OfflineWbbseJsonChapterEntry>,
        masterNotes: List<MasterDataEntity>
    ): MasterAgentEvaluation {
        val clean = rawQuery.trim()
        val normalizedDigits = convertBengaliDigitsToAscii(clean)
        val lower = normalizedDigits.lowercase(Locale.ROOT)
        val detectedSubject = detectSubject(lower)

        // =================================================================================
        // 1. GEOGRAPHY / HISTORY MAP POINTING EXAM
        // =================================================================================
        val isMapPointingRequest = (lower.contains("ম্যাপ") || lower.contains("মানচিত্র") || lower.contains("map")) &&
            (lower.contains("পয়েন্টিং") || lower.contains("পয়েন্টিং") || lower.contains("pointing") ||
                lower.contains("পরীক্ষা") || lower.contains("টেস্ট") || lower.contains("খোলো") ||
                lower.contains("প্র্যাকটিস") || lower.contains("quiz") || lower.contains("exam"))

        if (isMapPointingRequest) {
            val domain = if (detectedSubject == WbbseSubject.HISTORY) {
                MapBoardDomain.HISTORY
            } else {
                MapBoardDomain.GEOGRAPHY
            }
            val domainLabel = if (domain == MapBoardDomain.HISTORY) "ইতিহাস (৪ নম্বর)" else "ভূগোল (১০ নম্বর)"
            return MasterAgentEvaluation(
                command = PersonalAssistantAppCommand.StartMapPointingExam(domain),
                shouldMinimizeOverlayOnExecute = true,
                directMentorReplyBn = "নিশ্চয়ই! আমি এখনই $domainLabel ইন্টারঅ্যাক্টিভ ম্যাপ পয়েন্টিং বোর্ড খুলে দিচ্ছি। ম্যাপের ওপর মাধ্যমিক সিলেবাসের স্থানগুলো (যেমন—শিবালিক পর্বত, চিল্কা হ্রদ, দামোদর নদ, দুর্গাপুর বা সুন্দরবন) ট্যাপ করে চিহ্নিত করো, আমি সাথে সাথে তোমার উত্তর মূল্যায়ন করব!"
            )
        }

        // =================================================================================
        // 2. DAILY ROUTINE ("দৈনিক রুটিন") CONTROL
        // =================================================================================
        val isRoutineRequest = lower.contains("রুটিন") || lower.contains("routine") ||
            (lower.contains("দৈনিক") && (lower.contains("প্ল্যান") || lower.contains("পরিকল্পনা")))
        if (isRoutineRequest && (lower.contains("দেখাও") || lower.contains("খোলো") || lower.contains("বানাও") ||
                lower.contains("আপডেট") || lower.contains("তৈরি") || lower.contains("পরিবর্তন") ||
                lower.contains("ঘণ্টা") || lower.contains("show") || lower.contains("open") || lower.contains("update"))
        ) {
            val requestedHours = Regex("""(\d+)\s*(?:ঘণ্টা|ঘন্টা|hour|hr)""")
                .find(lower)
                ?.groupValues
                ?.getOrNull(1)
                ?.toIntOrNull()
                ?.let { hrs ->
                    when {
                        hrs <= 2 -> 2
                        hrs <= 4 -> 4
                        else -> 6
                    }
                }
            val hoursMsg = if (requestedHours != null) " প্রতিদিন $requestedHours ঘণ্টার নতুন রুটিন আপডেট করে" else ""
            return MasterAgentEvaluation(
                command = PersonalAssistantAppCommand.OpenOrUpdateDailyRoutine(requestedHours),
                shouldMinimizeOverlayOnExecute = true,
                directMentorReplyBn = "ঠিক আছে! আমি$hoursMsg তোমার মাধ্যমিকের 'দৈনিক রুটিন ও স্টাডি প্ল্যানার' পর্দায় খুলে দিচ্ছি। প্রতিটি বিষয়ের টাস্ক একে একে সম্পূর্ণ করো!"
            )
        }

        // =================================================================================
        // 3. SHORT MASTER ("শর্ট মাস্টার") LAUNCHER
        // =================================================================================
        if (lower.contains("শর্ট মাস্টার") || lower.contains("short master")) {
            val subj = detectedSubject
            val subjNote = subj?.let { " (${it.bengaliName})" }.orEmpty()
            return MasterAgentEvaluation(
                command = PersonalAssistantAppCommand.OpenShortMaster(
                    subject = subj,
                    autoStartQuickTest = lower.contains("পরীক্ষা") || lower.contains("টেস্ট") || lower.contains("কুইজ")
                ),
                shouldMinimizeOverlayOnExecute = true,
                directMentorReplyBn = "নিশ্চয়ই! আমি এখনই 'শর্ট মাস্টার'$subjNote ওপেন করে দিচ্ছি যাতে তুমি দ্রুত MCQ ও সংক্ষিপ্ত প্রশ্নের অনুশীলন শুরু করতে পারো।"
            )
        }

        // =================================================================================
        // 4. CUSTOM RULE-BASED EXAMS, BRAHMASTRAM EXAM & TEN YEARS BOARD PAPERS (2017–2026)
        // =================================================================================
        val isExamCommand = (lower.contains("পরীক্ষা নাও") || lower.contains("পরীক্ষা দাও") ||
            lower.contains("টেস্ট নাও") || lower.contains("টেস্ট দাও") ||
            lower.contains("প্রশ্ন ধরো") || lower.contains("কুইজ নাও") ||
            lower.contains("পরীক্ষা শুরু") || lower.contains("take exam") || lower.contains("start test") ||
            (lower.contains("পরীক্ষা") && (lower.contains("নাও") || lower.contains("দাও") || lower.contains("দিতে চাই"))))

        if (isExamCommand) {
            val targetSubject = detectedSubject ?: WbbseSubject.PHYSICAL_SCIENCE

            // 4A. Brahmastram Exam ("ব্রহ্মাস্ত্র থেকে পরীক্ষা নাও")
            if (lower.contains("ব্রহ্মাস্ত্র") || lower.contains("brahmastra")) {
                return MasterAgentEvaluation(
                    command = PersonalAssistantAppCommand.StartBrahmastramExam(targetSubject),
                    shouldMinimizeOverlayOnExecute = true,
                    directMentorReplyBn = "চমৎকার! আমি এখনই ${targetSubject.bengaliName} বিষয়ের 'ব্রহ্মাস্ত্রম' সিওর-শট সাজেশন থেকে তোমার টাইমড পরীক্ষা শুরু করে দিচ্ছি। মনোযোগ দিয়ে প্রতিটি প্রশ্নের উত্তর দাও!"
                )
            }

            // 4B. Ten Years Board Paper / Specific Year Exam ("২০২৩ সালের প্রশ্নপত্রে পরীক্ষা দাও")
            val yearMatch = Regex("""(201[7-9]|202[0-6])""").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()
            val isTestPaper = lower.contains("টেস্ট পেপার") || lower.contains("test paper")
            if (yearMatch != null || isTestPaper) {
                val slot = when {
                    yearMatch != null -> TenYearsPaperSlot.entries.firstOrNull { it.yearNumber == yearMatch }
                        ?: TenYearsPaperSlot.Y2023
                    lower.contains("2") || lower.contains("২") -> TenYearsPaperSlot.TP_SET_2
                    lower.contains("3") || lower.contains("৩") -> TenYearsPaperSlot.TP_SET_3
                    else -> TenYearsPaperSlot.TP_SET_1
                }
                return MasterAgentEvaluation(
                    command = PersonalAssistantAppCommand.StartTenYearsExam(targetSubject, slot),
                    shouldMinimizeOverlayOnExecute = true,
                    directMentorReplyBn = "নিশ্চয়ই! আমি এখনই ${targetSubject.bengaliName} বিষয়ের '${slot.labelBn}' প্রশ্নপত্রটি খুলে টাইমড পরীক্ষা শুরু করে দিচ্ছি। সময় ধরে উত্তর দাও!"
                )
            }

            // 4C. Custom Rule-Based Exam ("ভৌতবিজ্ঞান থেকে ৫টা MCQ ও ২টো ২ নম্বরের প্রশ্নের পরীক্ষা নাও")
            val customExamInstruction = buildCustomExamPrompt(clean, targetSubject)
            return MasterAgentEvaluation(
                command = PersonalAssistantAppCommand.StartCustomRuleExam(
                    subject = targetSubject,
                    rulePromptBn = customExamInstruction
                ),
                shouldMinimizeOverlayOnExecute = true,
                directMentorReplyBn = "ঠিক আছে! আমি তোমার বলা নিয়ম অনুযায়ী (${targetSubject.bengaliName} • \"$clean\") পরীক্ষা সেট করে এখনই পরীক্ষা স্ক্রিনে টেস্ট শুরু করে দিচ্ছি।"
            )
        }

        // =================================================================================
        // 5. DIRECT APP NAVIGATION TO ONE OF THE 7 SUBJECTS
        // =================================================================================
        val isNavigationOnly = detectedSubject != null && clean.length <= 36 &&
            (lower.contains("খোলো") || lower.contains("দেখাও") || lower.contains("যাও") ||
                lower.contains("সুইচ") || lower.contains("open") || lower.contains("go to")) &&
            !lower.contains("বোঝাও") && !lower.contains("কী আছে") && !lower.contains("পৃষ্ঠা") && !lower.contains("পেজ")

        if (isNavigationOnly && detectedSubject != null) {
            return MasterAgentEvaluation(
                command = PersonalAssistantAppCommand.NavigateToSubject(detectedSubject),
                shouldMinimizeOverlayOnExecute = true,
                directMentorReplyBn = "নিশ্চয়ই! আমি এখনই '${detectedSubject.bengaliName}' বিষয়ের স্টাডি সেকশন খুলে দিচ্ছি।"
            )
        }

        // =================================================================================
        // 6. TEXTBOOK CHAPTER & EXACT PAGE TUTOR
        //    (e.g., "ইতিহাসের ২য় অধ্যায়ের ১৫ নম্বর পেজে কী আছে বোঝাও")
        // =================================================================================
        val pageNumber = extractPageNumber(lower)
        val chapterNumber = extractChapterNumber(lower)
        if (pageNumber != null || (chapterNumber != null && (lower.contains("অধ্যায়") || lower.contains("অধ্যায়") || lower.contains("chapter")))) {
            val textbookExplanation = buildExactTextbookChapterOrPageExplanation(
                subject = detectedSubject,
                chapterNumber = chapterNumber,
                pageNumber = pageNumber,
                offlineTextbookJsonEntries = offlineTextbookJsonEntries
            )
            if (textbookExplanation != null) {
                return MasterAgentEvaluation(
                    directMentorReplyBn = textbookExplanation,
                    supplementaryTextbookContextBn = textbookExplanation
                )
            }
        }

        // =================================================================================
        // 7. STEP-BY-STEP MATH SOLVER & TUTOR
        //    (e.g., "ত্রিকোণমিতির অঙ্ক বোঝাও", "দ্বিঘাত সমীকরণের অঙ্ক বোঝাও")
        // =================================================================================
        val mathTutorExplanation = buildStepByStepMathTutorReplyIfMatched(lower, clean, assistantName)
        if (mathTutorExplanation != null) {
            return MasterAgentEvaluation(
                directMentorReplyBn = mathTutorExplanation,
                supplementaryTextbookContextBn = mathTutorExplanation
            )
        }

        // =================================================================================
        // 8. HONEST, LOGICAL & ANTI-SYCOPHANCY ACADEMIC MENTOR BRAIN
        //    (Fact-checking misconceptions, evaluating study shortcuts, and pros/cons strategy)
        // =================================================================================
        val mentorAuditReply = evaluateHonestMentorAndAntiSycophancy(
            lower = lower,
            rawQuery = clean,
            assistantName = assistantName,
            detectedSubject = detectedSubject,
            masterNotes = masterNotes
        )
        if (mentorAuditReply != null) {
            return MasterAgentEvaluation(
                directMentorReplyBn = mentorAuditReply
            )
        }

        return MasterAgentEvaluation()
    }

    private fun buildCustomExamPrompt(rawStudentRule: String, subject: WbbseSubject): String {
        val normalized = convertBengaliDigitsToAscii(rawStudentRule)
        val mcqCount = Regex("""(\d+)\s*(?:টা|টি|ti|ta)?\s*(?:mcq|এমসিকিউ)""", RegexOption.IGNORE_CASE)
            .find(normalized)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val twoMarkCount = Regex("""(\d+)\s*(?:টা|টি|টো|ti|ta)?\s*(?:2|২)\s*(?:নম্বরের|নম্বর|mark)""", RegexOption.IGNORE_CASE)
            .find(normalized)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val oneMarkCount = Regex("""(\d+)\s*(?:টা|টি|টো|ti|ta)?\s*(?:1|১)\s*(?:নম্বরের|নম্বর|mark|saq)""", RegexOption.IGNORE_CASE)
            .find(normalized)?.groupValues?.getOrNull(1)?.toIntOrNull()

        return buildString {
            append("${subject.bengaliName} থেকে আমার একটি নরমাল টেস্ট নাও। ")
            append("ছাত্রের নির্দিষ্ট নিয়ম: \"$rawStudentRule\"। ")
            if (mcqCount != null || twoMarkCount != null || oneMarkCount != null) {
                append("প্রশ্নপত্রে আবশ্যিকভাবে রাখবে: ")
                val parts = mutableListOf<String>()
                if (mcqCount != null) parts.add("$mcqCount টি ১ নম্বরের MCQ (৪টি অপশনসহ)")
                if (oneMarkCount != null) parts.add("$oneMarkCount টি ১ নম্বরের সংক্ষিপ্ত প্রশ্ন (SAQ)")
                if (twoMarkCount != null) parts.add("$twoMarkCount টি ২ নম্বরের প্রশ্ন")
                append(parts.joinToString(", "))
                append("।")
            }
        }
    }

    private fun buildExactTextbookChapterOrPageExplanation(
        subject: WbbseSubject?,
        chapterNumber: Int?,
        pageNumber: Int?,
        offlineTextbookJsonEntries: List<OfflineWbbseJsonChapterEntry>
    ): String? {
        val books = if (subject != null) {
            WbbseOfficialTextbookBank.allTextbooks.filter { it.subject == subject }
        } else {
            WbbseOfficialTextbookBank.allTextbooks
        }
        if (books.isEmpty()) return null

        for (book in books) {
            // 1. If both chapterNumber and pageNumber or just pageNumber is given, check page-by-page bank
            val targetChapter = when {
                chapterNumber != null -> book.chapters.firstOrNull { it.chapterNumber == chapterNumber }
                pageNumber != null -> book.chapters.firstOrNull { pageNumber in it.startPage..it.endPage }
                else -> null
            } ?: book.chapters.firstOrNull()

            if (targetChapter != null) {
                val exactPage = if (pageNumber != null) {
                    targetChapter.pages.firstOrNull { it.pageNumber == pageNumber }
                        ?: targetChapter.pages.minByOrNull { kotlin.math.abs(it.pageNumber - pageNumber) }
                } else {
                    targetChapter.pages.firstOrNull()
                }

                // Also enrich from `wbbse_class10_textbooks.json` if matching chapter exists
                val jsonMatch = offlineTextbookJsonEntries.firstOrNull {
                    it.subjectId == book.subject.name &&
                        (chapterNumber == null || it.chapterNumber == targetChapter.chapterNumber)
                }

                if (exactPage != null) {
                    return buildString {
                        val pageLabel = if (pageNumber != null) {
                            "পৃষ্ঠা ${exactPage.pageNumberBn} (তোমার জিজ্ঞাসিত পেজ $pageNumber)"
                        } else {
                            targetChapter.pageRangeLabelBn
                        }
                        appendLine("📖 **${book.bookTitleBn}** (${book.subject.bengaliName}) • **অধ্যায় ${targetChapter.chapterNumber}: ${targetChapter.titleBn}** • **$pageLabel**:")
                        appendLine("🔹 **এই পাতার মূল বিষয় (${exactPage.pageHeadingBn}):**")
                        exactPage.paragraphs.take(2).forEach { para ->
                            appendLine("• $para")
                        }
                        val defs = (exactPage.keyDefinitions + (jsonMatch?.keyDefinitions ?: emptyList())).distinct().take(2)
                        if (defs.isNotEmpty()) {
                            appendLine("📌 **মূল সংজ্ঞা ও ধারণা:**")
                            defs.forEach { d -> appendLine("• $d") }
                        }
                        val facts = (exactPage.formulasAndFacts + (jsonMatch?.formulasAndFacts ?: emptyList())).distinct().take(2)
                        if (facts.isNotEmpty()) {
                            appendLine("🎯 **গুরুত্বপূর্ণ সূত্র ও তথ্য (মাধ্যমিকের জন্য):**")
                            facts.forEach { f -> appendLine("• $f") }
                        }
                        append("💡 **সহজ সারাংশ:** ${jsonMatch?.summaryBn ?: targetChapter.summaryBn}")
                    }.trim()
                }
            }
        }
        return null
    }

    private fun buildStepByStepMathTutorReplyIfMatched(
        lower: String,
        rawQuery: String,
        assistantName: String
    ): String? {
        val isMathQuery = lower.contains("ত্রিকোণমিতি") || lower.contains("trigonometry") ||
            lower.contains("দ্বিঘাত সমীকরণ") || lower.contains("শ্রীধর আচার্য") ||
            lower.contains("সরল সুদ") || lower.contains("চক্রবৃদ্ধি সুদ") ||
            lower.contains("পরিমিতি") || lower.contains("গোলক") || lower.contains("চোঙ") || lower.contains("শঙ্কু") ||
            lower.contains("পিথাগোরাস") ||
            ((lower.contains("অঙ্ক") || lower.contains("গণিত") || lower.contains("math")) &&
                (lower.contains("বোঝাও") || lower.contains("কীভাবে") || lower.contains("সমাধান") || lower.contains("সূত্র")))

        if (!isMathQuery) return null

        return when {
            lower.contains("ত্রিকোণমিতি") || lower.contains("trigonometry") || lower.contains("sin") || lower.contains("cos") || lower.contains("tan") -> {
                buildString {
                    appendLine("📐 **ত্রিকোণমিতি (Trigonometry) — ধাপে ধাপে সহজ গাইড ($assistantName টিউটর):**")
                    appendLine("১. **সমকোণী ত্রিভুজের ৩টি বাহুর সম্পর্ক:**")
                    appendLine("   • sin θ = লম্ব (Perpendicular) / অতিভুজ (Hypotenuse)")
                    appendLine("   • cos θ = ভূমি (Base) / অতিভুজ (Hypotenuse)")
                    appendLine("   • tan θ = লম্ব (Perpendicular) / ভূমি (Base) = sin θ / cos θ")
                    appendLine("২. **৩টি অপরিহার্য অভেদ (Identities) যা দিয়ে ৯০% অঙ্ক মেলে:**")
                    appendLine("   • sin²θ + cos²θ = 1")
                    appendLine("   • sec²θ − tan²θ = 1 ⇒ (sec θ + tan θ)(sec θ − tan θ) = 1")
                    appendLine("   • cosec²θ − cot²θ = 1")
                    appendLine("৩. **অঙ্ক করার ধাপ (Step-by-Step Logic):**")
                    appendLine("   • **ধাপ ১:** প্রশ্নে দেওয়া অনুপাত থেকে পিথাগোরাসের সূত্র (লম্ব² + ভূমি² = অতিভুজ²) ব্যবহার করে তৃতীয় বাহু বের করো (একক ধ্রুবক k ধরে)।")
                    appendLine("   • **ধাপ ২:** আদর্শ কোণের মান (0°, 30°, 45°, 60°, 90°) বসিয়ে সরল করো।")
                    append("   • **উদাহরণ:** যদি sin θ = 3/5 হয়, তবে লম্ব = 3k, অতিভুজ = 5k, তাই ভূমি = √((5k)² − (3k)²) = 4k; সুতরাং tan θ = 3/4।")
                }.trim()
            }

            lower.contains("দ্বিঘাত") || lower.contains("শ্রীধর") || lower.contains("quadratic") -> {
                buildString {
                    appendLine("📐 **একচলবিশিষ্ট দ্বিঘাত সমীকরণ (ax² + bx + c = 0, a ≠ 0) — ধাপে ধাপে সমাধান:**")
                    appendLine("• **ধাপ ১ (আদর্শ আকারে সাজানো):** সমীকরণটিকে ax² + bx + c = 0 আকারে সাজিয়ে a, b, c চিহ্নিত করো।")
                    appendLine("• **ধাপ ২ (নিরূপক যাচাই):** নিরূপক D = b² − 4ac বের করো। D > 0 হলে বীজদ্বয় বাস্তব ও অসমান, D = 0 হলে বাস্তব ও সমান।")
                    appendLine("• **ধাপ ৩ (শ্রীধর আচার্যের সূত্র):** x = (−b ± √(b² − 4ac)) / 2a")
                    append("• **ধাপ ৪ (বীজ ও সহগের সম্পর্ক):** দুটি বীজ α ও β হলে α + β = −b/a এবং αβ = c/a।")
                }.trim()
            }

            lower.contains("সুদ") || lower.contains("interest") -> {
                buildString {
                    appendLine("📐 **সরল সুদ ও চক্রবৃদ্ধি সুদ — ধাপে ধাপে অঙ্ক করার নিয়ম:**")
                    appendLine("• **সরল সুদের সূত্র:** I = (P × r × t) / 100, যেখানে P = আসল, r = বার্ষিক সুদের হার, t = সময় (বছরে)।")
                    appendLine("• **চক্রবৃদ্ধি সুদের সবৃদ্ধিমূল:** A = P(1 + r/100)ⁿ এবং চক্রবৃদ্ধি সুদ = A − P।")
                    append("• **সতর্কতা (মাধ্যমিক পরীক্ষার ভুল এড়াতে):** সময় মাসে বা দিনে দেওয়া থাকলে অবশ্যই ১২ বা ৩৬৫ দিয়ে ভাগ করে বছরে পরিবর্তন করে নেবে এবং একক ('টাকা') লিখতে ভুলবে না।")
                }.trim()
            }

            lower.contains("পরিমিতি") || lower.contains("গোলক") || lower.contains("চোঙ") || lower.contains("শঙ্কু") -> {
                buildString {
                    appendLine("📐 **পরিমিতি (গোলক, চোঙ ও শঙ্কু) — মূল সূত্র ও ধাপ:**")
                    appendLine("১. **গোলক (ব্যাসার্ধ r):** সমগ্রতলের ক্ষেত্রফল = 4πr², আয়তন = (4/3)πr³।")
                    appendLine("২. **লম্ব বৃত্তাকার চোঙ (ব্যাসার্ধ r, উচ্চতা h):** বক্রতলের ক্ষেত্রফল = 2πrh, আয়তন = πr²h।")
                    appendLine("৩. **লম্ব বৃত্তাকার শঙ্কু (তির্যক উচ্চতা l = √(r² + h²)):** বক্রতলের ক্ষেত্রফল = πrl, আয়তন = (1/3)πr²h।")
                    append("• **ধাপ:** প্রথমে প্রশ্নে ব্যাস (2r) দেওয়া থাকলে তাকে ২ দিয়ে ভাগ করে ব্যাসার্ধ (r) বের করে নেবে, তারপর সূত্র বসাবে।")
                }.trim()
            }

            else -> {
                buildString {
                    appendLine("📐 **গণিত প্রকাশ (WBBSE Class 10) — ধাপে ধাপে অঙ্ক শেখার গাইড ($assistantName):**")
                    appendLine("যেকোনো মাধ্যমিক অঙ্ক পূর্ণ নম্বরে সমাধান করতে এই ৪টি ধাপ মেনে চলো:")
                    appendLine("• **ধাপ ১ (প্রদত্ত তথ্য লেখা):** প্রশ্নে কী কী মান দেওয়া আছে (এককসহ) তা আগে পরিষ্কার করে লেখো।")
                    appendLine("• **ধাপ ২ (সঠিক সূত্র নির্বাচন):** বীজগণিত (ax²+bx+c=0), ত্রিকোণমিতি (sin²θ+cos²θ=1), সুদকষা (I=Prt/100) বা পরিমিতির প্রযোজ্য সূত্রটি লেখো।")
                    appendLine("• **ধাপ ৩ (মান বসানো ও সরলীকরণ):** ধাপে ধাপে কাটাকুটি ও লসাগু করো—কোনো ধাপ জাম্প করবে না (WBBSE-তে স্টেপ মার্কিং থাকে)।")
                    append("• **ধাপ ৪ (উত্তর ও একক):** শেষে পূর্ণ বাক্যে উত্তর ও সঠিক একক (যেমন সেমি, বর্গসেমি, ঘনসেমি বা টাকা) লেখো। কোন অধ্যায়ের অঙ্কটি এখন কষতে চাও বলো?")
                }.trim()
            }
        }
    }

    /**
     * Honest, Logical & Anti-Sycophancy Academic Mentor Brain:
     * - Detects common factual misconceptions or flawed study shortcuts and corrects them respectfully with clear logic.
     * - Provides balanced Pros/Cons & step-by-step WBBSE strategy when asked open-ended study advice.
     */
    private fun evaluateHonestMentorAndAntiSycophancy(
        lower: String,
        rawQuery: String,
        assistantName: String,
        detectedSubject: WbbseSubject?,
        masterNotes: List<MasterDataEntity>
    ): String? {
        // 1. Check for flawed study shortcuts (Anti-Sycophancy: NEVER blindly agree!)
        val asksShortcutOnly = (lower.contains("শুধু সাজেশন") || lower.contains("বই না পড়ে") || lower.contains("বই না পড়ে") ||
            lower.contains("পাঠ্যবই বাদ") || lower.contains("মুখস্থ করলেই") || lower.contains("না বুঝে মুখস্থ") ||
            lower.contains("এক রাতে") || lower.contains("অঙ্ক মুখস্থ"))

        if (asksShortcutOnly) {
            return buildString {
                appendLine("একজন সৎ শিক্ষক ও মেন্টর হিসেবে আমি তোমাকে ভুল আশ্বাস দেব না — **এই পদ্ধতিটি অনুসরণ করা মোটেও ঠিক হবে না।**")
                appendLine("🔍 **কেন এটি ঝুঁকিপূর্ণ (যুক্তিসম্মত কারণ):**")
                appendLine("• মাধ্যমিক পরীক্ষায় (WBBSE) প্রায় ৩৬–৪০ নম্বর থাকে MCQ ও ১ নম্বরের সংক্ষিপ্ত প্রশ্ন (SAQ), যা পাঠ্যবইয়ের ভেতরের লাইন ও কনসেপ্ট থেকে আসে।")
                appendLine("• মূল পাঠ্যবই না পড়ে বা না বুঝে শুধু সাজেশন মুখস্থ করলে প্রশ্ন একটু ঘুরিয়ে দিলেই পরীক্ষায় উত্তর লেখা কঠিন হয়ে পড়ে।")
                appendLine("✅ **সঠিক ও বাস্তবসম্মত মাধ্যমিক কৌশল (Step-by-Step Plan):**")
                appendLine("১. প্রথমে পাঠ্যবই থেকে অধ্যায়ের মূল সংজ্ঞা, সূত্র ও কারণগুলো বুঝে পড়ো (অ্যাপের 'Raj' পাঠ্যবই রিডার ব্যবহার করতে পারো)।")
                appendLine("২. এরপর 'ব্রহ্মাস্ত্রম' সাজেশন ও '১০ বছরের প্রশ্নপত্র' থেকে গুরুত্বপূর্ণ বড় প্রশ্নগুলো অনুশীলন করো।")
                append("৩. প্রতিদিন অন্তত ১৫ মিনিট 'শর্ট মাস্টার'-এ MCQ ও SAQ টেস্ট দাও। এতে কম সময়েও তোমার ৮৫–৯০%+ নম্বর নিশ্চিত হবে!")
            }.trim()
        }

        // 2. Check for common WBBSE factual misconceptions students might state or ask to confirm
        if ((lower.contains("মাইটোসিস") && lower.contains("অর্ধেক")) ||
            (lower.contains("মিয়োসিস") && lower.contains("সমান থাকে"))
        ) {
            return "না, এই তথ্যটি সঠিক নয়। **যুক্তিসহ সঠিক সংশোধন:** মাইটোসিস হলো 'সমবিভাজন'—এতে অপত্য কোষে ক্রোমোজোম সংখ্যা মাতৃকোষের সমান (2n → 2n) থাকে। অন্যদিকে **মিয়োসিস** হলো 'হ্রাস বিভাজন', যেখানে জনন মাতৃকোষ বিভাজিত হয়ে ক্রোমোজোম সংখ্যা অর্ধেক (2n → n) হয়ে যায়।"
        }

        if (lower.contains("বয়েলের সূত্র") && (lower.contains("সমানুপাতিক") && !lower.contains("ব্যস্তানুপাতিক"))) {
            return "না, এখানে একটু ভুল হচ্ছে। **সঠিক সংশোধন:** বয়েলের সূত্র অনুযায়ী স্থির উষ্ণতায় নির্দিষ্ট ভরের গ্যাসের আয়তন (V) তার চাপের (P) সমানুপাতিক নয়, বরং **ব্যস্তানুপাতিক** (V ∝ 1/P, অর্থাৎ চাপ বাড়লে আয়তন কমে এবং PV = ধ্রুবক)। চার্লসের সূত্রে স্থির চাপে আয়তন পরম উষ্ণতার (T) সমানুপাতিক (V ∝ T)।"
        }

        if (lower.contains("সাঁওতাল বিদ্রোহ") && !lower.contains("1855") && Regex("""\b(17\d\d|18[0-4]\d|18[6-9]\d|19\d\d)\b""").containsMatchIn(lower)) {
            return "না, সালটি সঠিক নয়। **WBBSE ইতিহাস অনুযায়ী সঠিক তথ্য:** সাঁওতাল বিদ্রোহ (হুল) সংঘটিত হয়েছিল **১৮৫৫–১৮৫৬ খ্রিস্টাব্দে** সিধু ও কানহুর নেতৃত্বে রাজমহল পাহাড় ও দামিন-ই-কোহ অঞ্চলে।"
        }

        // 3. Open-Ended Study Strategy, Time Management & Decision Analysis
        //    (e.g., "এটা করা ঠিক হবে কি না?", "কীভাবে পড়লে ভালো হবে?", "কোন বিষয় আগে পড়ব?")
        val isStrategyOrAdviceQuery = lower.contains("ঠিক হবে কি") || lower.contains("ঠিক হবে কী") ||
            lower.contains("করা উচিত") || lower.contains("কীভাবে পড়লে") || lower.contains("কিভাবে পড়লে") ||
            lower.contains("কীভাবে প্রস্তুতি") || lower.contains("ভালো নম্বর পাব") ||
            lower.contains("কোন বিষয় আগে") || lower.contains("সময় পাচ্ছি না") ||
            lower.contains("কীভাবে রুটিন") || lower.contains("ভয় লাগছে") ||
            lower.contains("how to study") || lower.contains("is it right to")

        if (isStrategyOrAdviceQuery) {
            val subjectHint = detectedSubject?.bengaliName ?: "মাধ্যমিকের ৭টি বিষয়"
            return buildString {
                appendLine("🎓 **$assistantName মেন্টর বিশ্লেষণ ($subjectHint প্রস্তুতির সৎ ও যৌক্তিক গাইড):**")
                appendLine("তোমার প্রশ্নটি (\"$rawQuery\") একজন মাধ্যমিক পরীক্ষার্থীর জন্য অত্যন্ত গুরুত্বপূর্ণ। এসো আবেগ নয়, যুক্তির ভিত্তিতে এর ভালো-মন্দ ও সঠিক পথটি দেখে নিই:")
                appendLine("⚖️ **যুক্তিসম্মত বিশ্লেষণ (Pros & Cons):**")
                appendLine("• **সুবিধা (Pros):** পরিকল্পিতভাবে অধ্যায় ধরে পড়লে এবং নিয়মিত ছোট পরীক্ষা দিলে আত্মবিশ্বাস বাড়ে এবং পরীক্ষার হলে সময়ের মধ্যে সব প্রশ্নের উত্তর লেখা যায়।")
                appendLine("• **সতর্কতা (Cons/Risks):** একটানা শুধু একটি বিষয় পড়লে বা লিখিত অনুশীলন না করে শুধু চোখ বুলিয়ে গেলে পরীক্ষায় স্টেপ-মার্কিং ও বানানে নম্বর কাটা যাওয়ার ঝুঁকি থাকে।")
                appendLine("📋 **WBBSE মাধ্যমিক অনুযায়ী ধাপে ধাপে করণীয় (Action Plan):**")
                appendLine("১. **সকাল (কনসেপ্ট ও অঙ্ক/বিজ্ঞান):** প্রতিদিন সকালে অন্তত ১.৫ ঘণ্টা গণিত বা ভৌতবিজ্ঞানের সূত্র ও অঙ্ক খাতায় লিখে অনুশীলন করো।")
                appendLine("২. **দুপুর/বিকেল (ইতিহাস, ভূগোল ও জীবনবিজ্ঞান):** পাঠ্যবই থেকে মূল পয়েন্ট, ২ডি চিত্র ও ম্যাপ পয়েন্টিং অনুশীলন করো।")
                appendLine("৩. **রাত (সাহিত্য ও ২০ মিনিটের টেস্ট):** বাংলা ও ইংরেজি রাইটিং/ব্যাকরণ দেখো এবং ঘুমানোর আগে অ্যাপে ২০ মিনিটের একটি 'শর্ট মাস্টার' বা '১০ বছরের প্রশ্নপত্র' টেস্ট দাও।")
                append("তুমি চাইলে আমাকে বলো—**\"৪ ঘণ্টার দৈনিক রুটিন বানিয়ে দাও\"**, আমি এখনই তোমার রুটিন সেট করে দেব!")
            }.trim()
        }

        return null
    }

    fun convertBengaliDigitsToAscii(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '০' -> sb.append('0')
                '১' -> sb.append('1')
                '২' -> sb.append('2')
                '৩' -> sb.append('3')
                '৪' -> sb.append('4')
                '৫' -> sb.append('5')
                '৬' -> sb.append('6')
                '৭' -> sb.append('7')
                '৮' -> sb.append('8')
                '৯' -> sb.append('9')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun detectSubject(lowerAscii: String): WbbseSubject? {
        return when {
            lowerAscii.contains("ভৌত") || lowerAscii.contains("physical science") || lowerAscii.contains("physics") || lowerAscii.contains("রসায়ন") || lowerAscii.contains("রসায়ন") ->
                WbbseSubject.PHYSICAL_SCIENCE
            lowerAscii.contains("জীবন") || lowerAscii.contains("life science") || lowerAscii.contains("biology") ->
                WbbseSubject.LIFE_SCIENCE
            lowerAscii.contains("গণিত") || lowerAscii.contains("অঙ্ক") || lowerAscii.contains("math") || lowerAscii.contains("ত্রিকোণমিতি") || lowerAscii.contains("বীজগণিত") || lowerAscii.contains("জ্যামিতি") || lowerAscii.contains("পরিমিতি") ->
                WbbseSubject.MATHEMATICS
            lowerAscii.contains("ইতিহাস") || lowerAscii.contains("history") ->
                WbbseSubject.HISTORY
            lowerAscii.contains("ভূগোল") || lowerAscii.contains("geography") || lowerAscii.contains("ম্যাপ পয়েন্টিং") || lowerAscii.contains("ম্যাপ পয়েন্টিং") ->
                WbbseSubject.GEOGRAPHY
            lowerAscii.contains("বাংলা") || lowerAscii.contains("সাহিত্য সঞ্চয়ন") || lowerAscii.contains("সাহিত্য সঞ্চয়ন") || lowerAscii.contains("bengali") || lowerAscii.contains("কোনি") || lowerAscii.contains("জ্ঞানচক্ষু") ->
                WbbseSubject.BENGALI
            lowerAscii.contains("ইংরেজি") || lowerAscii.contains("english") || lowerAscii.contains("bliss") ->
                WbbseSubject.ENGLISH
            else -> null
        }
    }

    private fun extractPageNumber(lowerAscii: String): Int? {
        val m1 = Regex("""(\d+)\s*(?:নম্বর|নং|no\.?)?\s*(?:পেজে|পেজ|পৃষ্ঠায়|পৃষ্ঠায়|পৃষ্ঠা|পাতা|page)""", RegexOption.IGNORE_CASE)
            .find(lowerAscii)
        if (m1 != null) return m1.groupValues[1].toIntOrNull()

        val m2 = Regex("""(?:পেজ|পৃষ্ঠা|পাতা|page)\s*(?:নম্বর|নং|no\.?)?\s*(\d+)""", RegexOption.IGNORE_CASE)
            .find(lowerAscii)
        return m2?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    private fun extractChapterNumber(lowerAscii: String): Int? {
        val numericMatch = Regex("""(\d+)\s*(?:ম|য়|য়|র্থ|ষ্ঠ|তম|নম্বর|নং|st|nd|rd|th)?\s*(?:অধ্যায়|অধ্যায়|অধ্যায়ের|অধ্যায়ের|chapter)""", RegexOption.IGNORE_CASE)
            .find(lowerAscii)
        if (numericMatch != null) return numericMatch.groupValues[1].toIntOrNull()

        val reverseMatch = Regex("""(?:অধ্যায়|অধ্যায়|chapter)\s*(?:নম্বর|নং)?\s*(\d+)""", RegexOption.IGNORE_CASE)
            .find(lowerAscii)
        if (reverseMatch != null) return reverseMatch.groupValues[1].toIntOrNull()

        return when {
            lowerAscii.contains("প্রথম অধ্যা") || lowerAscii.contains("১ম অধ্যা") -> 1
            lowerAscii.contains("দ্বিতীয় অধ্যা") || lowerAscii.contains("দ্বিতীয় অধ্যা") || lowerAscii.contains("২য় অধ্যা") -> 2
            lowerAscii.contains("তৃতীয় অধ্যা") || lowerAscii.contains("তৃতীয় অধ্যা") || lowerAscii.contains("৩য় অধ্যা") -> 3
            lowerAscii.contains("চতুর্থ অধ্যা") || lowerAscii.contains("৪র্থ অধ্যা") -> 4
            lowerAscii.contains("পঞ্চম অধ্যা") || lowerAscii.contains("৫ম অধ্যা") -> 5
            lowerAscii.contains("ষষ্ঠ অধ্যা") || lowerAscii.contains("৬ষ্ঠ অধ্যা") -> 6
            lowerAscii.contains("সপ্তম অধ্যা") || lowerAscii.contains("৭ম অধ্যা") -> 7
            lowerAscii.contains("অষ্টম অধ্যা") || lowerAscii.contains("৮ম অধ্যা") -> 8
            else -> null
        }
    }
}
