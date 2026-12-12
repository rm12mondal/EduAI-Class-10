package com.example.data.exam

import android.content.Context
import com.example.model.ExamVaultQuestionItem
import com.example.model.ExamVaultRecord
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExamVaultManager {
    private const val PREFS_NAME = "eduai_exam_vault_prefs"
    private const val KEY_RECORDS = "exam_vault_records_json"

    fun saveExamRecord(
        context: Context,
        examTitle: String,
        sourceChannel: String,
        subjectNameBn: String,
        chapterName: String,
        score: Float,
        maxMarks: Float,
        correctCount: Int,
        wrongCount: Int,
        questions: List<ExamVaultQuestionItem>
    ) {
        val accuracy = if (maxMarks > 0f) ((score / maxMarks) * 100f).toInt().coerceIn(0, 100) else 0
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("bn", "IN")).format(Date())
        val record = ExamVaultRecord(
            id = "vault_${System.currentTimeMillis()}",
            examTitle = examTitle,
            sourceChannel = sourceChannel,
            subjectNameBn = subjectNameBn,
            chapterName = chapterName,
            dateTimeStr = dateStr,
            totalScore = score,
            maxMarks = maxMarks,
            accuracyPercent = accuracy,
            correctCount = correctCount,
            wrongCount = wrongCount,
            isFavorite = false,
            questions = questions
        )

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = getAllRecords(context).toMutableList()
        existing.add(0, record) // newest first

        // Keep up to 100 records max
        val limited = existing.take(100)
        prefs.edit().putString(KEY_RECORDS, encodeRecords(limited)).apply()
    }

    fun getAllRecords(context: Context): List<ExamVaultRecord> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = prefs.getString(KEY_RECORDS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(jsonStr)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(parseRecord(obj))
                }
            }
        }.getOrElse { emptyList() }
    }

    fun toggleFavorite(context: Context, recordId: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val list = getAllRecords(context).map {
            if (it.id == recordId) it.copy(isFavorite = !it.isFavorite) else it
        }
        prefs.edit().putString(KEY_RECORDS, encodeRecords(list)).apply()
    }

    fun deleteRecord(context: Context, recordId: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val list = getAllRecords(context).filter { it.id != recordId }
        prefs.edit().putString(KEY_RECORDS, encodeRecords(list)).apply()
    }

    private fun parseRecord(obj: JSONObject): ExamVaultRecord {
        val qArr = obj.optJSONArray("questions") ?: JSONArray()
        val questions = buildList {
            for (i in 0 until qArr.length()) {
                val qObj = qArr.optJSONObject(i) ?: continue
                val optArr = qObj.optJSONArray("options") ?: JSONArray()
                val options = buildList {
                    for (j in 0 until optArr.length()) {
                        add(optArr.optString(j))
                    }
                }
                add(
                    ExamVaultQuestionItem(
                        questionText = qObj.optString("questionText"),
                        options = options,
                        userSelectedAnswer = qObj.optString("userSelectedAnswer"),
                        correctAnswer = qObj.optString("correctAnswer"),
                        isCorrect = qObj.optBoolean("isCorrect"),
                        explanation = qObj.optString("explanation"),
                        mapPinId = qObj.optString("mapPinId").takeIf { !it.isNullOrBlank() },
                        userTapNormX = qObj.optDouble("userTapNormX", -1.0).toFloat().takeIf { it >= 0f },
                        userTapNormY = qObj.optDouble("userTapNormY", -1.0).toFloat().takeIf { it >= 0f },
                        targetNormX = qObj.optDouble("targetNormX", -1.0).toFloat().takeIf { it >= 0f },
                        targetNormY = qObj.optDouble("targetNormY", -1.0).toFloat().takeIf { it >= 0f }
                    )
                )
            }
        }
        return ExamVaultRecord(
            id = obj.optString("id", "${System.currentTimeMillis()}"),
            examTitle = obj.optString("examTitle"),
            sourceChannel = obj.optString("sourceChannel"),
            subjectNameBn = obj.optString("subjectNameBn"),
            chapterName = obj.optString("chapterName"),
            dateTimeStr = obj.optString("dateTimeStr"),
            totalScore = obj.optDouble("totalScore", 0.0).toFloat(),
            maxMarks = obj.optDouble("maxMarks", 0.0).toFloat(),
            accuracyPercent = obj.optInt("accuracyPercent", 0),
            correctCount = obj.optInt("correctCount", 0),
            wrongCount = obj.optInt("wrongCount", 0),
            isFavorite = obj.optBoolean("isFavorite", false),
            questions = questions
        )
    }

    private fun encodeRecords(records: List<ExamVaultRecord>): String {
        val arr = JSONArray()
        records.forEach { rec ->
            val obj = JSONObject().apply {
                put("id", rec.id)
                put("examTitle", rec.examTitle)
                put("sourceChannel", rec.sourceChannel)
                put("subjectNameBn", rec.subjectNameBn)
                put("chapterName", rec.chapterName)
                put("dateTimeStr", rec.dateTimeStr)
                put("totalScore", rec.totalScore.toDouble())
                put("maxMarks", rec.maxMarks.toDouble())
                put("accuracyPercent", rec.accuracyPercent)
                put("correctCount", rec.correctCount)
                put("wrongCount", rec.wrongCount)
                put("isFavorite", rec.isFavorite)

                val qArr = JSONArray()
                rec.questions.forEach { q ->
                    val qObj = JSONObject().apply {
                        put("questionText", q.questionText)
                        val optArr = JSONArray()
                        q.options.forEach { optArr.put(it) }
                        put("options", optArr)
                        put("userSelectedAnswer", q.userSelectedAnswer)
                        put("correctAnswer", q.correctAnswer)
                        put("isCorrect", q.isCorrect)
                        put("explanation", q.explanation)
                        q.mapPinId?.let { put("mapPinId", it) }
                        q.userTapNormX?.let { put("userTapNormX", it.toDouble()) }
                        q.userTapNormY?.let { put("userTapNormY", it.toDouble()) }
                        q.targetNormX?.let { put("targetNormX", it.toDouble()) }
                        q.targetNormY?.let { put("targetNormY", it.toDouble()) }
                    }
                    qArr.put(qObj)
                }
                put("questions", qArr)
            }
            arr.put(obj)
        }
        return arr.toString()
    }
}
