package com.example

import com.example.data.exam.ShortMasterLocalBank
import com.example.model.ShortMasterQuestionKind
import com.example.model.ShortMasterTestMode
import com.example.model.WbbseSubject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortMasterLocalBankTest {

    @Test
    fun allSevenSubjectsScaleTo1000AndEveryChapterHasRealQuestions() {
        val stats = ShortMasterLocalBank.getHubSubjectStats()
        assertEquals(7, stats.size)

        for (subject in WbbseSubject.entries) {
            val st = stats[subject]!!
            assertEquals(1000, st.bankCapacity)
            assertTrue(st.loadedMcqCount >= 500)
            assertTrue(st.loadedSaqCount >= 500)

            // Verify 1,000-question scaling per subject
            val expanded1000 = ShortMasterLocalBank.getExpandedSubjectBank(subject, 1000)
            assertEquals("Expected 1000 questions for ${subject.id}", 1000, expanded1000.size)

            // Verify every single official chapter has >= 30 available questions & playable 30-Q paper
            val chapters = ShortMasterLocalBank.getChaptersForSubject(subject)
            assertTrue("${subject.id} chapters must not be empty", chapters.isNotEmpty())
            for (ch in chapters) {
                assertTrue("${ch.chapterName} must show >= 30 questions", ch.taggedBankCount >= 30)
                val chapterPaper = ShortMasterLocalBank.buildChapterTestPaper(
                    subject = subject,
                    chapterName = ch.chapterName,
                    mode = ShortMasterTestMode.MIXED,
                    requestedCount = 30
                )
                assertEquals("Chapter ${ch.chapterName} must return 30 questions", 30, chapterPaper.size)
                chapterPaper.forEach { q ->
                    assertTrue(q.questionText.isNotBlank())
                    if (q.kind == ShortMasterQuestionKind.MCQ) {
                        assertTrue(q.options.size >= 2)
                    } else {
                        assertTrue(q.idealAnswer.isNotBlank())
                    }
                }
            }

            // Verify Full Syllabus 100-question tests across MCQ, SAQ, MIXED
            for (mode in ShortMasterTestMode.entries) {
                val full100 = ShortMasterLocalBank.buildTestPaper(subject, mode, 100)
                assertEquals("${subject.id} $mode must return 100 questions", 100, full100.size)
            }
        }
    }
}
