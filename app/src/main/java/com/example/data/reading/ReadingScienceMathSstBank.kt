package com.example.data.reading

import com.example.model.ReadingChapterContent
import com.example.model.WbbseSubject

/**
 * Unified zero-lag repository facade for "রিডিং লার্নিং (Reading Learning)".
 * Exposes ALL individual WBBSE Class 10 chapters across all 7 subjects (77 total chapters):
 * - বাংলা: 16 individual chapters (গল্প, কবিতা, প্রবন্ধ, নাটক সিরাজদ্দৌলা, সহায়ক পাঠ কোনি)
 * - ইংরেজি: 8 individual Bliss lessons
 * - গণিত: 21 individual chapters (each with 6–7 solved easy-to-hard WBBSE board sums)
 * - ভৌত বিজ্ঞান: 13 individual chapters
 * - জীবন বিজ্ঞান: 5 individual chapters
 * - ইতিহাস: 8 individual chapters
 * - ভূগোল: 6 individual chapters
 */
object ReadingScienceMathSstBank {

    private val mathChapters: List<ReadingChapterContent> by lazy {
        ReadingMathBankPart1.chapters + ReadingMathBankPart2.chapters
    }

    fun getChaptersForSubject(subject: WbbseSubject): List<ReadingChapterContent> = when (subject) {
        WbbseSubject.BENGALI -> ReadingBengaliBank.chapters
        WbbseSubject.ENGLISH -> ReadingEnglishBank.chapters
        WbbseSubject.MATHEMATICS -> mathChapters
        WbbseSubject.PHYSICAL_SCIENCE -> ReadingPhysicalScienceBank.chapters
        WbbseSubject.LIFE_SCIENCE -> ReadingLifeScienceBank.chapters
        WbbseSubject.HISTORY -> ReadingHistoryGeographyBank.historyChapters
        WbbseSubject.GEOGRAPHY -> ReadingHistoryGeographyBank.geographyChapters
    }

    fun chapterCountLabelBn(subject: WbbseSubject): String = when (subject) {
        WbbseSubject.BENGALI -> "১৬ অধ্যায়"
        WbbseSubject.ENGLISH -> "৮ পাঠ"
        WbbseSubject.MATHEMATICS -> "২১ অধ্যায়"
        WbbseSubject.PHYSICAL_SCIENCE -> "১৩ অধ্যায়"
        WbbseSubject.LIFE_SCIENCE -> "৫ অধ্যায়"
        WbbseSubject.HISTORY -> "৮ অধ্যায়"
        WbbseSubject.GEOGRAPHY -> "৬ অধ্যায়"
    }

    fun chapterCount(subject: WbbseSubject): Int = when (subject) {
        WbbseSubject.BENGALI -> 16
        WbbseSubject.ENGLISH -> 8
        WbbseSubject.MATHEMATICS -> 21
        WbbseSubject.PHYSICAL_SCIENCE -> 13
        WbbseSubject.LIFE_SCIENCE -> 5
        WbbseSubject.HISTORY -> 8
        WbbseSubject.GEOGRAPHY -> 6
    }

    const val TOTAL_CHAPTER_COUNT: Int = 77
}
