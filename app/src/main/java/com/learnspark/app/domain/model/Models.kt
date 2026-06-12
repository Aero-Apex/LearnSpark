package com.learnspark.app.domain.model

data class LearningPath(
    val id: Long,
    val title: String,
    val topic: String,
    val language: String,
    val masteryPct: Int,
    val completed: Boolean,
    val difficultyRating: Int = 3,
    val difficultyExplanation: String? = null,
    val xpRewardedCompleted: Boolean = false,
)

data class LessonStep(
    val id: Long,
    val pathId: Long,
    val orderIndex: Int,
    val title: String,
    val content: String,
    val example: String?,
    val completed: Boolean,
)

enum class QuestionType {
    MULTIPLE_CHOICE, TRUE_FALSE, FILL_BLANK;

    companion object {
        fun fromApi(raw: String): QuestionType = when (raw.lowercase()) {
            "true_false", "truefalse", "tf"          -> TRUE_FALSE
            "fill_blank", "fillblank", "fill_in_the_blank" -> FILL_BLANK
            else                                     -> MULTIPLE_CHOICE
        }
    }
}

data class QuizQuestion(
    val id: Long,
    val pathId: Long,
    val orderIndex: Int,
    val type: QuestionType,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String?,
)
