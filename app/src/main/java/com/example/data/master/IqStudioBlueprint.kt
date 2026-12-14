package com.example.data.master

import androidx.compose.runtime.Immutable
import com.example.model.IqBoardQuestion
import com.example.model.IqBoardQuestionFormat
import com.example.model.WbbseSubject
import com.example.ui.master.HundredSetRepository

@Immutable
data class IqBlueprintStatus(
    val subject: WbbseSubject,
    val selectedChapter: String?,
    val chapterCount: Int,
    val allowedFormats: Set<IqBoardQuestionFormat>,
    val restrictionBadgeBn: String?,
    val allowedFormatsSummaryBn: String,
    val marksSummaryBn: String
)

/**
 * Single source of truth for strict WBBSE Class 10 Madhyamik blueprint enforcement
 * across all 83 official chapters in the IQ Studio.
 */
object IqStudioBlueprint {

    const val GEO_NO_FIVE_MARK_BADGE =
        "এই অধ্যায় থেকে বোর্ডে ৫ নম্বরের বড় প্রশ্ন আসে না — ১, ২ ও ৩ নম্বরের প্রশ্ন তৈরি হচ্ছে"

    const val HIST_NO_EIGHT_MARK_BADGE =
        "এই অধ্যায় থেকে বোর্ডে ৮ নম্বরের বড় প্রশ্ন আসে না — ১, ২ ও ৪ নম্বরের প্রশ্ন তৈরি হচ্ছে"

    private val mathFiveMarkChapters = setOf(2, 3, 6, 7, 10, 11, 14, 15, 17, 18, 21, 22, 25)
    private val mathFourMarkChapters = setOf(4, 8, 12, 16, 19, 26)
    private val mathThreeMarkChapters = setOf(1, 5, 9, 13, 20, 23, 24)

    private val geoFiveMarkChapters = setOf(1, 5)
    private val geoNoFiveMarkChapters = setOf(2, 3, 4, 6)

    private val histEightMarkChapters = (2..7).toSet()
    private val histNoEightMarkChapters = setOf(1, 8)

    fun getAllowedFormats(subject: WbbseSubject): Set<IqBoardQuestionFormat> = when (subject) {
        WbbseSubject.BENGALI -> setOf(
            IqBoardQuestionFormat.MCQ,
            IqBoardQuestionFormat.SAQ,
            IqBoardQuestionFormat.LAQ
        )
        WbbseSubject.ENGLISH -> setOf(
            IqBoardQuestionFormat.MCQ,
            IqBoardQuestionFormat.ENGLISH_UNSEEN_TF_SS,
            IqBoardQuestionFormat.FILL_IN_BLANK,
            IqBoardQuestionFormat.SAQ,
            IqBoardQuestionFormat.LAQ
        )
        WbbseSubject.MATHEMATICS -> setOf(
            IqBoardQuestionFormat.MCQ,
            IqBoardQuestionFormat.FILL_IN_BLANK,
            IqBoardQuestionFormat.TRUE_FALSE,
            IqBoardQuestionFormat.SAQ,
            IqBoardQuestionFormat.LAQ
        )
        WbbseSubject.PHYSICAL_SCIENCE -> setOf(
            IqBoardQuestionFormat.MCQ,
            IqBoardQuestionFormat.TRUE_FALSE,
            IqBoardQuestionFormat.FILL_IN_BLANK,
            IqBoardQuestionFormat.COLUMN_MATCH,
            IqBoardQuestionFormat.SAQ,
            IqBoardQuestionFormat.LAQ
        )
        WbbseSubject.LIFE_SCIENCE -> setOf(
            IqBoardQuestionFormat.MCQ,
            IqBoardQuestionFormat.TRUE_FALSE,
            IqBoardQuestionFormat.FILL_IN_BLANK,
            IqBoardQuestionFormat.COLUMN_MATCH,
            IqBoardQuestionFormat.SAQ,
            IqBoardQuestionFormat.LAQ
        )
        WbbseSubject.HISTORY -> setOf(
            IqBoardQuestionFormat.MCQ,
            IqBoardQuestionFormat.TRUE_FALSE,
            IqBoardQuestionFormat.FILL_IN_BLANK,
            IqBoardQuestionFormat.COLUMN_MATCH,
            IqBoardQuestionFormat.ASSERTION_REASON,
            IqBoardQuestionFormat.SAQ,
            IqBoardQuestionFormat.LAQ
        )
        WbbseSubject.GEOGRAPHY -> setOf(
            IqBoardQuestionFormat.MCQ,
            IqBoardQuestionFormat.TRUE_FALSE,
            IqBoardQuestionFormat.FILL_IN_BLANK,
            IqBoardQuestionFormat.COLUMN_MATCH,
            IqBoardQuestionFormat.SAQ,
            IqBoardQuestionFormat.LAQ
        )
    }

    fun getChapterNumber(subject: WbbseSubject, chapterName: String?): Int? {
        if (chapterName.isNullOrBlank()) return null
        val chapters = HundredSetRepository.getChapterTitlesForSubject(subject)
        val exactIdx = chapters.indexOfFirst { it.equals(chapterName.trim(), ignoreCase = true) }
        if (exactIdx >= 0) return exactIdx + 1

        val stripped = chapterName.substringAfter(". ").trim()
        if (stripped.length >= 2) {
            val matchIdx = chapters.indexOfFirst { ch ->
                val chStripped = ch.substringAfter(". ").trim()
                ch.equals(chapterName, ignoreCase = true) ||
                    chStripped.equals(stripped, ignoreCase = true) ||
                    chStripped.contains(stripped, ignoreCase = true) ||
                    stripped.contains(chStripped, ignoreCase = true)
            }
            if (matchIdx >= 0) return matchIdx + 1
        }
        return parseLeadingChapterDigits(chapterName)
    }

    private fun parseLeadingChapterDigits(text: String): Int? {
        val leading = text.trim().takeWhile { it.isDigit() || it in '০'..'৯' }
        if (leading.isBlank()) return null
        val ascii = leading.map { ch ->
            when (ch) {
                '০' -> '0'; '১' -> '1'; '২' -> '2'; '৩' -> '3'; '৪' -> '4'
                '৫' -> '5'; '৬' -> '6'; '৭' -> '7'; '৮' -> '8'; '৯' -> '9'
                else -> ch
            }
        }.joinToString("")
        return ascii.toIntOrNull()
    }

    fun getMathLaqMark(chapterName: String?): Int {
        val chNum = getChapterNumber(WbbseSubject.MATHEMATICS, chapterName)
        if (chNum != null) {
            return when (chNum) {
                in mathFiveMarkChapters -> 5
                in mathFourMarkChapters -> 4
                in mathThreeMarkChapters -> 3
                else -> 3
            }
        }
        val lower = chapterName.orEmpty().lowercase()
        return when {
            lower.contains("সুদ") || lower.contains("অংশীদারি") ||
                lower.contains("উপপাদ্য") || lower.contains("সম্পাদ্য") ||
                lower.contains("সদৃশতা") || lower.contains("উচ্চতা") -> 5
            lower.contains("আয়তঘন") || lower.contains("চোঙ") ||
                lower.contains("গোলক") || lower.contains("শঙ্কু") ||
                lower.contains("ঘনবস্তু") || lower.contains("রাশিবিজ্ঞান") ||
                lower.contains("পরিমিতি") -> 4
            else -> 3
        }
    }

    fun isGeographyFiveMarkAllowed(chapterName: String?): Boolean {
        if (chapterName.isNullOrBlank()) return true
        val chNum = getChapterNumber(WbbseSubject.GEOGRAPHY, chapterName)
        if (chNum != null) return chNum in geoFiveMarkChapters
        val lower = chapterName.lowercase()
        return lower.contains("বহির্জাত") || lower.contains("ভারত")
    }

    fun isHistoryEightMarkAllowed(chapterName: String?): Boolean {
        if (chapterName.isNullOrBlank()) return true
        val chNum = getChapterNumber(WbbseSubject.HISTORY, chapterName)
        if (chNum != null) return chNum in histEightMarkChapters
        val lower = chapterName.lowercase()
        return !(lower.contains("ইতিহাসের ধারণা") || lower.contains("উত্তর-ঔপনিবেশিক"))
    }

    fun getBlueprintStatus(subject: WbbseSubject, selectedChapter: String?): IqBlueprintStatus {
        val chapters = HundredSetRepository.getChapterTitlesForSubject(subject)
        val allowed = getAllowedFormats(subject)
        val chNum = getChapterNumber(subject, selectedChapter)

        val restrictionBadge = when {
            subject == WbbseSubject.GEOGRAPHY && chNum in geoNoFiveMarkChapters -> GEO_NO_FIVE_MARK_BADGE
            subject == WbbseSubject.HISTORY && chNum in histNoEightMarkChapters -> HIST_NO_EIGHT_MARK_BADGE
            else -> null
        }

        val allowedFormatsSummary = when (subject) {
            WbbseSubject.BENGALI ->
                "অনুমোদিত ফরম্যাট: MCQ (১), VSAQ (১), ব্যাখ্যামূলক (৩), মেবার পতন [2028] / সিরাজদ্দৌলা (৪), বঙ্গানুবাদ (৪), গদ্য/পদ্য (শিবাজী উৎসব [2028] সহ)/কোনি/সংলাপ/প্রতিবেদন (৫), প্রবন্ধ রচনা (১০) • [স্তম্ভ মেলানো ও সত্য/মিথ্যা বাদ]"
            WbbseSubject.ENGLISH ->
                "Allowed Formats: Seen MCQ/Complete/SAQ, Unseen MCQ, Unseen T/F + Supporting Statement (2m), Unseen SAQ (2m), Grammar (1m), Vocabulary (8m), Writing Skills (10m) • [No Column Match]"
            WbbseSubject.MATHEMATICS ->
                "অনুমোদিত ফরম্যাট: MCQ (১), শূন্যস্থান পূরণ (১), সত্য/মিথ্যা (১), SAQ (২), এবং অধ্যায়-নির্ধারিত LAQ (৩ / ৪ / ৫ নম্বর) • [স্তম্ভ মেলানো বাদ]"
            WbbseSubject.PHYSICAL_SCIENCE ->
                "অনুমোদিত ফরম্যাট: MCQ (১), VSAQ (১), সত্য/মিথ্যা (১), শূন্যস্থান (১), ক-খ স্তম্ভ মেলানো, SAQ (২) এবং বড় প্রশ্ন (strictly ৩ নম্বর)"
            WbbseSubject.LIFE_SCIENCE ->
                "অনুমোদিত ফরম্যাট: MCQ (১), VSAQ (১), সত্য/মিথ্যা (১), শূন্যস্থান (১), ক-খ স্তম্ভ মেলানো, SAQ (২) এবং চিত্রসহ বড় প্রশ্ন (৫ নম্বর)"
            WbbseSubject.HISTORY ->
                "অনুমোদিত ফরম্যাট: MCQ (১), VSAQ (১), সত্য/মিথ্যা (১), ক-খ স্তম্ভ মেলানো, বিবৃতি-ব্যাখ্যা (১), SAQ (২), ৪ নম্বরের বিশ্লেষণ ও ৮ নম্বরের বড় প্রশ্ন (অধ্যায় ২–৭)"
            WbbseSubject.GEOGRAPHY ->
                "অনুমোদিত ফরম্যাট: MCQ (১), VSAQ (১), শুদ্ধ/অশুদ্ধ (১), ক-খ স্তম্ভ মেলানো, SAQ (২), ৩ নম্বরের ব্যাখ্যামূলক ও ৫ নম্বরের বড় প্রশ্ন (অধ্যায় ১ ও ৫)"
        }

        val marksSummary = when (subject) {
            WbbseSubject.MATHEMATICS -> if (chNum != null) {
                val laqM = getMathLaqMark(selectedChapter)
                val catLabel = when (laqM) {
                    5 -> "পাটিগণিত / উপপাদ্য / সম্পাদ্য / উচ্চতা ও দূরত্ব"
                    4 -> "পরিমিতি / রাশিবিজ্ঞান"
                    else -> "বীজগণিত / ত্রিকোণমিতি"
                }
                "অধ্যায়-$chNum ($catLabel): বড় প্রশ্ন strictly $laqM নম্বর • SAQ strictly ২ নম্বর"
            } else {
                "পাটিগণিত/উপপাদ্য/সম্পাদ্য/উচ্চতা ও দূরত্ব = ৫ • পরিমিতি/রাশিবিজ্ঞান = ৪ • বীজগণিত/ত্রিকোণমিতি = ৩"
            }
            WbbseSubject.GEOGRAPHY -> if (chNum in geoNoFiveMarkChapters) {
                "অধ্যায়-$chNum: কেবল ১, ২ ও ৩ নম্বরের প্রশ্ন অনুমোদিত"
            } else {
                "অধ্যায় ১ ও ৫: ৩ ও ৫ নম্বর • অধ্যায় ২, ৩, ৪, ৬: কেবল ১, ২ ও ৩ নম্বর"
            }
            WbbseSubject.HISTORY -> if (chNum in histNoEightMarkChapters) {
                "অধ্যায়-$chNum: কেবল ১, ২ ও ৪ নম্বরের প্রশ্ন অনুমোদিত"
            } else {
                "অধ্যায় ২–৭: ৪ ও ৮ নম্বর • অধ্যায় ১ ও ৮: কেবল ১, ২ ও ৪ নম্বর"
            }
            WbbseSubject.BENGALI -> when (chNum) {
                in 14..16 -> "ব্যাকরণ অধ্যায়: কেবল ১ নম্বরের MCQ ও ১ নম্বরের VSAQ"
                17 -> "বঙ্গানুবাদ (৪ নম্বর) ও সংলাপ/প্রতিবেদন (৫ নম্বর)"
                18 -> "প্রবন্ধ রচনা (১০ নম্বর) ও নির্মিতি"
                19 -> "কবিতা: শিবাজী উৎসব [2028 সিলেবাস]: ১, ৩ ও ৫ নম্বর"
                20 -> "নাটক: মেবার পতন [2028 সিলেবাস]: ১, ২ ও strictly ৪ নম্বর"
                13 -> "সহায়ক পাঠ ‘কোনি’: ১ নম্বরের প্রশ্ন ও ৫ নম্বরের বড় প্রশ্ন"
                else -> "গদ্য/পদ্য (শিবাজী উৎসব সহ) ১, ৩ ও ৫ নম্বর • মেবার পতন/সিরাজ/বঙ্গানুবাদ ৪ নম্বর • প্রবন্ধ ১০ নম্বর"
            }
            WbbseSubject.ENGLISH -> when (chNum) {
                10 -> "Unseen: MCQ (1) + T/F with Supporting Statement (2) + SAQ (2) + Vocabulary (8)"
                11 -> "English Grammar: strictly 1-mark questions"
                12 -> "Writing Skills: strictly 10-mark tasks"
                else -> "Seen (1–2m) • Unseen T/F+SS (2m) • Grammar (1m) • Vocab (8m) • Writing (10m)"
            }
            WbbseSubject.PHYSICAL_SCIENCE -> "ভৌত বিজ্ঞান: ১, ২ ও ৩ নম্বরের বোর্ড কাঠামো (৫ নম্বর নেই)"
            WbbseSubject.LIFE_SCIENCE -> "জীবন বিজ্ঞান: ১, ২ ও ৫ নম্বরের বোর্ড কাঠামো (চিত্রসহ ৩+২)"
        }

        return IqBlueprintStatus(
            subject = subject,
            selectedChapter = selectedChapter,
            chapterCount = chapters.size,
            allowedFormats = allowed,
            restrictionBadgeBn = restrictionBadge,
            allowedFormatsSummaryBn = allowedFormatsSummary,
            marksSummaryBn = marksSummary
        )
    }

    /**
     * Validates and normalizes any candidate question against strict subject format locks
     * and chapter-wise LAQ rules. Returns null if the question is disallowed.
     */
    fun enforceQuestion(
        question: IqBoardQuestion,
        activeChapterFilter: String?
    ): IqBoardQuestion? {
        val subject = question.subject
        if (question.format !in getAllowedFormats(subject)) return null

        val effectiveChapter = activeChapterFilter ?: question.chapter
        val qChapterNum = getChapterNumber(subject, question.chapter)
        val filterChapterNum = getChapterNumber(subject, activeChapterFilter)

        return when (subject) {
            WbbseSubject.BENGALI -> {
                if (question.format == IqBoardQuestionFormat.SAQ) {
                    val m = if (question.marks >= 3) 3 else 1
                    question.copy(marks = m)
                } else if (question.format == IqBoardQuestionFormat.LAQ) {
                    val lower = "${question.chapter} ${question.prompt}".lowercase()
                    val m = when {
                        filterChapterNum in 14..16 -> return null
                        lower.contains("সিরাজ") || lower.contains("মেবার পতন") || filterChapterNum == 20 || lower.contains("বঙ্গানুবাদ") -> 4
                        lower.contains("প্রবন্ধ রচনা") || lower.contains("রচনা করো (কমবেশি ৪০০") || filterChapterNum == 18 -> 10
                        else -> 5
                    }
                    question.copy(marks = m)
                } else {
                    question.copy(marks = 1)
                }
            }

            WbbseSubject.ENGLISH -> {
                when (question.format) {
                    IqBoardQuestionFormat.MCQ -> question.copy(marks = 1)
                    IqBoardQuestionFormat.FILL_IN_BLANK -> question.copy(marks = 1)
                    IqBoardQuestionFormat.ENGLISH_UNSEEN_TF_SS -> question.copy(marks = 2)
                    IqBoardQuestionFormat.SAQ -> {
                        val isGrammarOnly = filterChapterNum == 11 ||
                            question.chapter.contains("Grammar", ignoreCase = true)
                        question.copy(marks = if (isGrammarOnly) 1 else question.marks.coerceIn(1, 2))
                    }
                    IqBoardQuestionFormat.LAQ -> {
                        val lower = "${question.chapter} ${question.prompt}".lowercase()
                        val m = if (lower.contains("vocabulary") || lower.contains("synonym") || lower.contains("unseen")) 8 else 10
                        question.copy(marks = m)
                    }
                    else -> null
                }
            }

            WbbseSubject.MATHEMATICS -> {
                when (question.format) {
                    IqBoardQuestionFormat.MCQ,
                    IqBoardQuestionFormat.TRUE_FALSE,
                    IqBoardQuestionFormat.FILL_IN_BLANK -> question.copy(marks = 1)
                    IqBoardQuestionFormat.SAQ -> question.copy(marks = 2)
                    IqBoardQuestionFormat.LAQ -> {
                        val lockChapter = activeChapterFilter ?: question.chapter
                        question.copy(marks = getMathLaqMark(lockChapter))
                    }
                    else -> null
                }
            }

            WbbseSubject.PHYSICAL_SCIENCE -> {
                when (question.format) {
                    IqBoardQuestionFormat.LAQ -> question.copy(marks = 3)
                    IqBoardQuestionFormat.SAQ -> question.copy(marks = question.marks.coerceIn(1, 2))
                    IqBoardQuestionFormat.COLUMN_MATCH -> question.copy(marks = question.matchPairs.size.coerceAtLeast(1))
                    else -> question.copy(marks = 1)
                }
            }

            WbbseSubject.LIFE_SCIENCE -> {
                when (question.format) {
                    IqBoardQuestionFormat.LAQ -> question.copy(marks = 5)
                    IqBoardQuestionFormat.SAQ -> question.copy(marks = question.marks.coerceIn(1, 2))
                    IqBoardQuestionFormat.COLUMN_MATCH -> question.copy(marks = question.matchPairs.size.coerceAtLeast(1))
                    else -> question.copy(marks = 1)
                }
            }

            WbbseSubject.HISTORY -> {
                val targetChNum = filterChapterNum ?: qChapterNum
                when (question.format) {
                    IqBoardQuestionFormat.LAQ -> {
                        val eightAllowed = targetChNum == null || targetChNum in histEightMarkChapters
                        if (question.marks >= 6) {
                            if (!eightAllowed) {
                                // Strictly disallow 8-mark LAQs for Ch 1 and Ch 8
                                if (filterChapterNum in histNoEightMarkChapters || qChapterNum in histNoEightMarkChapters) {
                                    return null
                                }
                                question.copy(marks = 4)
                            } else {
                                question.copy(marks = 8)
                            }
                        } else {
                            question.copy(marks = 4)
                        }
                    }
                    IqBoardQuestionFormat.SAQ -> question.copy(marks = question.marks.coerceIn(1, 2))
                    IqBoardQuestionFormat.COLUMN_MATCH -> question.copy(marks = question.matchPairs.size.coerceAtLeast(1))
                    else -> question.copy(marks = 1)
                }
            }

            WbbseSubject.GEOGRAPHY -> {
                val targetChNum = filterChapterNum ?: qChapterNum
                when (question.format) {
                    IqBoardQuestionFormat.LAQ -> {
                        val fiveAllowed = targetChNum == null || targetChNum in geoFiveMarkChapters
                        if (question.marks >= 4) {
                            if (!fiveAllowed) {
                                // Strictly disallow 5-mark LAQs for Ch 2, 3, 4, and 6
                                if (filterChapterNum in geoNoFiveMarkChapters || qChapterNum in geoNoFiveMarkChapters) {
                                    return null
                                }
                                question.copy(marks = 3)
                            } else {
                                question.copy(marks = 5)
                            }
                        } else {
                            question.copy(marks = 3)
                        }
                    }
                    IqBoardQuestionFormat.SAQ -> question.copy(marks = question.marks.coerceIn(1, 2))
                    IqBoardQuestionFormat.COLUMN_MATCH -> question.copy(marks = question.matchPairs.size.coerceAtLeast(1))
                    else -> question.copy(marks = 1)
                }
            }
        }
    }
}
