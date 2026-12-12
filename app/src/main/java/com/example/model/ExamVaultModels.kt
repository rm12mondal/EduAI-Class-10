package com.example.model

data class ExamVaultRecord(
    val id: String = System.currentTimeMillis().toString(),
    val examTitle: String,
    val sourceChannel: String, // e.g. "টপার মক টেস্ট", "কাস্টম জেনারেটর", "ম্যাপ পয়েন্টিং", "১৫-মিনিট ক্যাপসুল", "১০০-তে ১০০ সেট"
    val subjectNameBn: String,
    val chapterName: String,
    val dateTimeStr: String,
    val totalScore: Float,
    val maxMarks: Float,
    val accuracyPercent: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val isFavorite: Boolean = false,
    val questions: List<ExamVaultQuestionItem> = emptyList()
)

data class ExamVaultQuestionItem(
    val questionText: String,
    val options: List<String> = emptyList(),
    val userSelectedAnswer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val explanation: String,
    val mapPinId: String? = null,
    val userTapNormX: Float? = null,
    val userTapNormY: Float? = null,
    val targetNormX: Float? = null,
    val targetNormY: Float? = null
)
