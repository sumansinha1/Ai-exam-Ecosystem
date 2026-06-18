package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val questionJson: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey val id: String,
    val questionJson: String,
    val userAnswer: String,
    val subject: String,
    val topic: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mock_test_results")
data class MockTestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val testTitle: String,
    val examCategory: String,
    val totalDurationSeconds: Long,
    val timeTakenSeconds: Long,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val wrongAnswers: Int,
    val unattemptedQuestions: Int,
    val scoreObtained: Double,
    val maxScore: Double,
    val feedback: String,
    val answersJson: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "extracted_pdfs")
data class PDFEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val extractedQuestionsJson: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_plans")
data class StudyPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // "Daily", "Weekly", "Monthly", "AI"
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
