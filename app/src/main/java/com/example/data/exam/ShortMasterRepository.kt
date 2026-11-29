package com.example.data.exam

import android.content.Context
import com.example.data.local.MasterDataEntity
import com.example.model.ShortMasterChapterMeta
import com.example.model.ShortMasterQuestion
import com.example.model.ShortMasterSubjectStats
import com.example.model.ShortMasterTestMode
import com.example.model.WbbseSubject

/**
 * Lightweight zero-I/O facade delegating 100% directly to the self-contained
 * pure-Kotlin [ShortMasterLocalBank] (external JSON asset loading completely bypassed).
 */
@Suppress("UNUSED_PARAMETER")
class ShortMasterRepository(
    appContext: Context? = null
) {
    fun getHubSubjectStats(): Map<WbbseSubject, ShortMasterSubjectStats> =
        ShortMasterLocalBank.getHubSubjectStats()

    fun getChaptersForSubject(
        subject: WbbseSubject,
        masterNotes: List<MasterDataEntity> = emptyList()
    ): List<ShortMasterChapterMeta> =
        ShortMasterLocalBank.getChaptersForSubject(subject, masterNotes)

    fun buildTestPaper(
        subject: WbbseSubject,
        mode: ShortMasterTestMode,
        requestedCount: Int,
        masterNotes: List<MasterDataEntity> = emptyList()
    ): List<ShortMasterQuestion> =
        ShortMasterLocalBank.buildTestPaper(subject, mode, requestedCount, masterNotes)

    fun buildChapterTestPaper(
        subject: WbbseSubject,
        chapterName: String,
        mode: ShortMasterTestMode,
        requestedCount: Int,
        masterNotes: List<MasterDataEntity> = emptyList()
    ): List<ShortMasterQuestion> =
        ShortMasterLocalBank.buildChapterTestPaper(subject, chapterName, mode, requestedCount, masterNotes)

    companion object {
        fun canonicalBengaliKey(text: String): String =
            ShortMasterLocalBank.canonicalBengaliKey(text)

        fun evaluateSaqKeywordMatch(userAnswer: String, question: ShortMasterQuestion): Boolean =
            ShortMasterLocalBank.evaluateSaqKeywordMatch(userAnswer, question)
    }
}
