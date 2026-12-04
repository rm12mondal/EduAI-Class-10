package com.example

import com.example.data.ai.MissingOnlineApiKeyException
import com.example.data.ai.MultiProviderOnlineAiClient
import com.example.data.ai.OnlineAiProvider
import com.example.data.exam.TenYearsBoardBank
import com.example.data.exam.WbbseExamBank
import com.example.data.local.WbbseMasterDataSeed
import com.example.data.map.MapPointingBank
import com.example.data.master.ScienceDiagramLabBank
import com.example.data.reading.ReadingScienceMathSstBank
import com.example.model.TenYearsPaperSlot
import com.example.model.TenYearsQuestionKind
import com.example.model.WbbseSubject
import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Comprehensive JVM Audit Integrity Test verifying:
 * 1. All 7 WBBSE subjects in Reading & Learning Hub have valid non-empty chapters, text, math steps, and diagrams.
 * 2. All 7 subjects × all 13 Ten Years Exam slots (২০১৭–২০২৬ + Test Papers ১–৩) have valid questions and answers.
 * 3. All 7 subjects in WbbseExamBank & WbbseMasterDataSeed are complete and non-empty.
 * 4. All 2D Canvas diagram callout coordinates and India Map coordinates stay strictly in finite [0..1] bounds.
 * 5. Network/API error sanitizer returns clean Bengali messages with ZERO raw English stack traces.
 * 6. API key auto-detection accurately maps Gemini, ChatGPT, and Claude prefixes.
 */
class EduAiAuditIntegrityTest {

    @Test
    fun allSevenSubjectsInReadingHubHaveValidNonEmptyChaptersAndDiagrams() {
        for (subject in WbbseSubject.entries) {
            val chapters = ReadingScienceMathSstBank.getChaptersForSubject(subject)
            assertTrue("Subject ${subject.id} must have reading chapters", chapters.isNotEmpty())
            val ids = HashSet<String>()
            for (chapter in chapters) {
                assertTrue("Duplicate chapter id ${chapter.id}", ids.add(chapter.id))
                assertTrue("${chapter.id} title must be non-blank", chapter.title.isNotBlank())
                assertTrue("${chapter.id} summaryBn must be non-blank", chapter.summaryBn.isNotBlank())
                assertNotNull("${chapter.id} diagramType must be non-null", chapter.diagramType)

                val hasContent = chapter.segments.isNotEmpty() || chapter.mathProblems.isNotEmpty()
                assertTrue("${chapter.id} must have segments or mathProblems", hasContent)

                chapter.segments.forEachIndexed { idx, seg ->
                    assertTrue(
                        "${chapter.id} segment[$idx] text must be non-blank",
                        seg.text.isNotBlank()
                    )
                }

                chapter.mathProblems.forEachIndexed { idx, prob ->
                    assertTrue(
                        "${chapter.id} mathProblem[$idx] question must be non-blank",
                        prob.problemStatement.isNotBlank()
                    )
                    assertTrue(
                        "${chapter.id} mathProblem[$idx] steps must be non-empty",
                        prob.steps.isNotEmpty() && prob.steps.all { it.isNotBlank() }
                    )
                    assertTrue(
                        "${chapter.id} mathProblem[$idx] finalAnswer must be non-blank",
                        prob.finalAnswer.isNotBlank()
                    )
                }
            }
        }
    }

    @Test
    fun allSevenSubjectsAndAllThirteenTenYearsSlotsProduceValidPapers() {
        assertEquals(7, WbbseSubject.entries.size)
        assertEquals(13, TenYearsPaperSlot.entries.size)

        for (subject in WbbseSubject.entries) {
            for (slot in TenYearsPaperSlot.entries) {
                val paper = TenYearsBoardBank.getOfflineBoardPaper(subject, slot)
                assertEquals(subject, paper.subject)
                assertEquals(slot, paper.slot)
                assertTrue("${subject.id} ${slot.id} paper must have questions", paper.questions.isNotEmpty())
                assertTrue("${subject.id} ${slot.id} totalMarks must be > 0", paper.totalMarks > 0)
                assertTrue("${subject.id} ${slot.id} durationMinutes must be > 0", paper.durationMinutes > 0)

                paper.questions.forEach { q ->
                    assertTrue("${q.id} questionText must be non-blank", q.questionText.isNotBlank())
                    assertTrue("${q.id} modelAnswerBn must be non-blank", q.modelAnswerBn.isNotBlank())
                    if (q.kind == TenYearsQuestionKind.MCQ) {
                        assertTrue("${q.id} MCQ must have >= 2 options", q.options.size >= 2)
                        assertTrue(
                            "${q.id} correctOptionIndex ${q.correctOptionIndex} out of bounds for ${q.options.size}",
                            q.correctOptionIndex in q.options.indices
                        )
                    }
                }
            }
        }
    }

    @Test
    fun wbbseExamBankAndMasterDataSeedCoverAllSevenSubjectsCleanly() {
        val masterNotes = WbbseMasterDataSeed.createInitialRecords()
        assertTrue("Master data seed must not be empty", masterNotes.isNotEmpty())
        val bySubject = masterNotes.groupBy { it.subjectId }

        for (subject in WbbseSubject.entries) {
            val notes = bySubject[subject.id].orEmpty()
            assertTrue("MasterDataSeed missing notes for ${subject.id}", notes.isNotEmpty())
            notes.forEach { n ->
                assertTrue("Note title blank for ${subject.id}", n.topicTitle.isNotBlank())
                assertTrue("Note content blank for ${subject.id}", n.content.isNotBlank())
            }

            val mcqs = WbbseExamBank.getMcqs(subject)
            val saqs = WbbseExamBank.getSaqs(subject)
            val longs = WbbseExamBank.getLongQuestions(subject)
            assertTrue("WbbseExamBank MCQs empty for ${subject.id}", mcqs.isNotEmpty())
            assertTrue("WbbseExamBank SAQs empty for ${subject.id}", saqs.isNotEmpty())
            assertTrue("WbbseExamBank Longs empty for ${subject.id}", longs.isNotEmpty())

            mcqs.forEach { m ->
                assertTrue("${m.id} question blank", m.question.isNotBlank())
                assertTrue("${m.id} options invalid", m.options.size >= 2)
                assertTrue("${m.id} correctIndex out of range", m.correctIndex in m.options.indices)
            }
            saqs.forEach { s ->
                assertTrue("${s.id} question blank", s.question.isNotBlank())
                assertTrue("${s.id} modelAnswer blank", s.modelAnswer.isNotBlank())
            }
            longs.forEach { l ->
                assertTrue("${l.id} question blank", l.question.isNotBlank())
                assertTrue("${l.id} modelOutline blank", l.modelOutline.isNotBlank())
            }
        }
    }

    @Test
    fun all2dDiagramCalloutsAndMapCoordinatesAreStrictlyInSafeBounds() {
        assertTrue(ScienceDiagramLabBank.allDiagrams.isNotEmpty())
        ScienceDiagramLabBank.allDiagrams.forEach { spec ->
            assertTrue("${spec.id} titleBn blank", spec.titleBn.isNotBlank())
            assertTrue("${spec.id} callouts empty", spec.callouts.isNotEmpty())
            spec.callouts.forEach { pt ->
                assertTrue("${spec.id}/${pt.id} anchorX out of [0,1]", pt.anchorX in 0f..1f && pt.anchorX.isFinite())
                assertTrue("${spec.id}/${pt.id} anchorY out of [0,1]", pt.anchorY in 0f..1f && pt.anchorY.isFinite())
                assertTrue("${spec.id}/${pt.id} boxX out of [0,1]", pt.boxX in 0f..1f && pt.boxX.isFinite())
                assertTrue("${spec.id}/${pt.id} boxY out of [0,1]", pt.boxY in 0f..1f && pt.boxY.isFinite())
                assertTrue("${spec.id}/${pt.id} labelBn blank", pt.labelBn.isNotBlank())
            }
        }

        assertTrue(MapPointingBank.allLocations.isNotEmpty())
        MapPointingBank.allLocations.forEach { loc ->
            assertTrue("${loc.id} normX out of [0,1]", loc.normX in 0f..1f && loc.normX.isFinite())
            assertTrue("${loc.id} normY out of [0,1]", loc.normY in 0f..1f && loc.normY.isFinite())
            assertTrue("${loc.id} toleranceRadius must be > 0", loc.toleranceRadius > 0f && loc.toleranceRadius <= 0.5f)
            assertTrue("${loc.id} nameBn blank", loc.nameBn.isNotBlank())
        }
    }

    @Test
    fun networkErrorSanitizerProducesCleanBengaliWithZeroRawEnglishStackTraces() {
        val rawExceptions = listOf(
            UnknownHostException("Unable to resolve host \"generativelanguage.googleapis.com\": No address associated with hostname"),
            SocketTimeoutException("failed to connect to api.openai.com/104.18.7.192 (port 443) from /10.0.2.16 after 20000ms"),
            MissingOnlineApiKeyException(OnlineAiProvider.GEMINI),
            JSONException("Value <html> of type java.lang.String cannot be converted to JSONObject"),
            RuntimeException("java.lang.NullPointerException: Attempt to invoke virtual method on null object reference"),
            IllegalStateException("HTTP 429 Too Many Requests: You exceeded your current quota")
        )

        val forbiddenTokens = listOf(
            "Unable to resolve host",
            "NullPointerException",
            "java.lang.",
            "JSONException",
            "SocketTimeoutException",
            "failed to connect"
        )

        rawExceptions.forEach { ex ->
            val cleanBn = MultiProviderOnlineAiClient.toCleanBengaliErrorMessage(ex, OnlineAiProvider.GEMINI)
            assertTrue("Message must contain Bengali text: $cleanBn", cleanBn.any { it in '\u0980'..'\u09FF' })
            forbiddenTokens.forEach { token ->
                assertFalse("Leaked raw technical token '$token' in: $cleanBn", cleanBn.contains(token, ignoreCase = true))
            }
        }
    }

    @Test
    fun apiKeyAutoDetectionIdentifiesAllThreeProvidersAndFourKeySlots() {
        assertEquals(OnlineAiProvider.GEMINI, OnlineAiProvider.detectFromApiKey("AIzaSyD1234567890abcdef"))
        assertEquals(OnlineAiProvider.CLAUDE, OnlineAiProvider.detectFromApiKey("sk-ant-api03-1234567890"))
        assertEquals(OnlineAiProvider.OPENAI, OnlineAiProvider.detectFromApiKey("sk-proj-1234567890abcdef"))

        val defaultConfig = com.example.data.ai.OnlineAiConfigState()
        assertEquals(4, defaultConfig.keySlots.size)
        assertEquals("Key 1", defaultConfig.keySlots[0].slotLabel)
        assertEquals("Key 2", defaultConfig.keySlots[1].slotLabel)
        assertEquals("Key 3", defaultConfig.keySlots[2].slotLabel)
        assertEquals("Key 4", defaultConfig.keySlots[3].slotLabel)
    }

    @Test
    fun rajOfficialTextbookBankProvidesAllSevenWbbseTextbooksWithPageByPageContent() {
        val textbooks = com.example.data.textbook.WbbseOfficialTextbookBank.allTextbooks
        assertEquals(7, textbooks.size)

        val expectedBookTitles = listOf(
            "সাহিত্য সঞ্চয়ন",
            "Bliss",
            "গণিত প্রকাশ",
            "ইতিহাস ও পরিবেশ",
            "ভূগোল ও পরিবেশ",
            "ভৌতবিজ্ঞান ও পরিবেশ",
            "জীবনবিজ্ঞান ও পরিবেশ"
        )
        assertEquals(expectedBookTitles, textbooks.map { it.bookTitleBn })

        textbooks.forEach { book ->
            assertTrue("${book.bookTitleBn} must have chapters", book.chapters.isNotEmpty())
            assertEquals("পৃষ্ঠা ১–১১", book.chapters[0].pageRangeLabelBn)
            if (book.chapters.size >= 2) {
                assertEquals("পৃষ্ঠা ১২–২৪", book.chapters[1].pageRangeLabelBn)
            }
            book.chapters.forEach { ch ->
                assertTrue("${ch.id} must have pages", ch.pages.isNotEmpty())
                assertEquals(ch.endPage - ch.startPage + 1, ch.pages.size)
                ch.pages.forEach { page ->
                    assertTrue("Page ${page.pageNumber} paragraphs empty", page.paragraphs.isNotEmpty())
                    assertTrue("Page ${page.pageNumber} keyDefinitions empty", page.keyDefinitions.isNotEmpty())
                    assertTrue("Page ${page.pageNumber} formulasAndFacts empty", page.formulasAndFacts.isNotEmpty())
                    assertTrue("Page ${page.pageNumber} fullPageText blank", page.fullPageText().isNotBlank())
                }
            }
        }
    }
}
