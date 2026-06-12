package com.learnspark.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/* ------- JSON shapes the AI returns inside ChatChoiceMessage.content ------- */

@Serializable
data class PlanDto(
    val title: String,
    val language: String,
    val isRepeatedTopic: Boolean = false,
    val repeatExplanation: String? = null,
    val difficultyRating: Int = 3,
    val difficultyExplanation: String? = null,
    val steps: List<PlanStepDto>
)

@Serializable
data class PlanStepDto(
    val title: String,
    val content: String,
    val example: String? = null
)

@Serializable
data class TeachDto(
    val title: String,
    val content: String,
    val example: String? = null
)

@Serializable
data class QuizDto(
    val questions: List<QuestionDto>
)

@Serializable
data class QuestionDto(
    val type: String,                       // "multiple_choice" | "true_false" | "fill_blank"
    val prompt: String,
    val options: List<String> = emptyList(),
    @SerialName("correct_answer") val correctAnswer: String,
    val explanation: String? = null
)

@Serializable
data class PracticeProblemDto(
    val prompt: String,
    @SerialName("correct_answer") val correctAnswer: String,
    val hint: String,
    val explanation: String,
)

@Serializable
data class StudyTipsDto(
    val mnemonics: List<String>,
    val studyShortcuts: List<String>,
)
