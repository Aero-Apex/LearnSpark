package com.learnspark.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "learning_paths")
data class LearningPathEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val topic: String,
    val language: String,
    val createdAt: Long = System.currentTimeMillis(),
    val masteryPct: Int = 0,
    val completed: Boolean = false,
    val difficultyRating: Int = 3,
    val difficultyExplanation: String? = null,
    val xpRewardedCompleted: Boolean = false,
)

@Entity(
    tableName = "lesson_steps",
    foreignKeys = [
        ForeignKey(
            entity = LearningPathEntity::class,
            parentColumns = ["id"],
            childColumns = ["pathId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pathId")]
)
data class LessonStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pathId: Long,
    val orderIndex: Int,
    val title: String,
    val content: String,
    val example: String? = null,
    val completed: Boolean = false,
)

@Entity(
    tableName = "quiz_questions",
    foreignKeys = [
        ForeignKey(
            entity = LearningPathEntity::class,
            parentColumns = ["id"],
            childColumns = ["pathId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pathId")]
)
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pathId: Long,
    val orderIndex: Int,
    val type: String,
    val prompt: String,
    /** Stored as a single string, options separated by "\u0001" (private control char). */
    val optionsCsv: String,
    val correctAnswer: String,
    val explanation: String? = null,
    val lastAnsweredCorrectly: Boolean? = null,
)
