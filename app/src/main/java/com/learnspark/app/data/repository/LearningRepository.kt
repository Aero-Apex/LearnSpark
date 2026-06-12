package com.learnspark.app.data.repository

import com.learnspark.app.data.local.dao.PathDao
import com.learnspark.app.data.local.entity.LearningPathEntity
import com.learnspark.app.data.local.entity.LessonStepEntity
import com.learnspark.app.data.local.entity.QuizQuestionEntity
import com.learnspark.app.data.prefs.UserPrefs
import com.learnspark.app.data.remote.AiService
import com.learnspark.app.data.remote.dto.PracticeProblemDto
import com.learnspark.app.data.remote.dto.StudyTipsDto
import com.learnspark.app.domain.model.LearningPath
import com.learnspark.app.domain.model.LessonStep
import com.learnspark.app.domain.model.QuestionType
import com.learnspark.app.domain.model.QuizQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearningRepository @Inject constructor(
    private val dao: PathDao,
    private val ai: AiService,
    private val prefs: UserPrefs,
) {

    private val sep = "\u0001"

    /* ---------- read paths ---------- */

    fun observePaths(): Flow<List<LearningPath>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getPath(id: Long): LearningPath? =
        dao.getPath(id)?.toDomain()

    suspend fun getSteps(pathId: Long): List<LessonStep> =
        dao.getSteps(pathId).map { it.toDomain() }

    fun observeSteps(pathId: Long): Flow<List<LessonStep>> =
        dao.observeSteps(pathId).map { l -> l.map { it.toDomain() } }

    suspend fun getQuestions(pathId: Long, weakOnly: Boolean = false): List<QuizQuestion> {
        val raw = if (weakOnly) dao.getWeakQuestions(pathId) else dao.getQuestions(pathId)
        return raw.map { it.toDomain() }
    }

    suspend fun markStepCompleted(stepId: Long, pathId: Long) {
        val steps = dao.getSteps(pathId)
        steps.firstOrNull { it.id == stepId }?.let {
            dao.updateStep(it.copy(completed = true))
        }
    }

    suspend fun recordAnswer(questionId: Long, pathId: Long, wasCorrect: Boolean) {
        val all = dao.getQuestions(pathId)
        all.firstOrNull { it.id == questionId }?.let {
            dao.updateQuestion(it.copy(lastAnsweredCorrectly = wasCorrect))
        }
    }

    suspend fun updateMastery(pathId: Long, pct: Int, completed: Boolean) {
        dao.getPath(pathId)?.let {
            dao.updatePath(it.copy(masteryPct = pct, completed = completed))
        }
    }

    suspend fun deletePath(id: Long) = dao.deletePath(id)

    /* ---------- generate from AI ---------- */

    suspend fun createPathFromAi(topic: String, imageDataUri: String?): Long {
        val existing = dao.getAllPaths().firstOrNull {
            it.topic.equals(topic.trim(), ignoreCase = true) || it.title.equals(topic.trim(), ignoreCase = true)
        }
        if (existing != null) {
            return existing.id
        }

        val allPrevious = dao.getAllPaths().map { "${it.topic} (${it.title})" }
        val forcedLang = prefs.teachingLanguage.first().ifBlank { null }
        val plan = ai.plan(
            topic = topic,
            imageDataUri = imageDataUri,
            forcedLanguage = forcedLang,
            previousTopics = allPrevious
        )

        val pathId = dao.insertPath(
            LearningPathEntity(
                title    = plan.title,
                topic    = topic,
                language = plan.language,
                difficultyRating = plan.difficultyRating,
                difficultyExplanation = plan.difficultyExplanation,
                isRepeatedTopic = plan.isRepeatedTopic,
                repeatExplanation = plan.repeatExplanation,
            )
        )
        val steps = plan.steps.mapIndexed { idx, s ->
            LessonStepEntity(
                pathId     = pathId,
                orderIndex = idx,
                title      = s.title,
                content    = s.content,
                example    = s.example,
            )
        }
        dao.insertSteps(steps)
        return pathId
    }

    suspend fun explainDifferently(pathId: Long, stepId: Long): LessonStep {
        val path = dao.getPath(pathId) ?: error("path missing")
        val steps = dao.getSteps(pathId)
        val step = steps.firstOrNull { it.id == stepId } ?: error("step missing")

        val rewritten = ai.explainDifferently(
            topicTitle      = path.title,
            stepTitle       = step.title,
            originalContent = step.content,
            language        = path.language,
        )
        return step.copy(
            title   = rewritten.title.ifBlank { step.title },
            content = rewritten.content,
            example = rewritten.example ?: step.example
        ).toDomain()
    }

    suspend fun generateQuiz(pathId: Long, numQuestions: Int = 5): List<QuizQuestion> {
        val path = dao.getPath(pathId) ?: error("path missing")
        val steps = dao.getSteps(pathId)
        val context = steps.joinToString("\n\n") { "• ${it.title}\n${it.content}" }

        val quiz = ai.quiz(
            topicTitle     = path.title,
            stepsAsContext = context,
            language       = path.language,
            numQuestions   = numQuestions,
        )

        dao.deleteQuestions(pathId)
        val entities = quiz.questions.mapIndexed { idx, q ->
            QuizQuestionEntity(
                pathId        = pathId,
                orderIndex    = idx,
                type          = q.type,
                prompt        = q.prompt,
                optionsCsv    = q.options.joinToString(sep),
                correctAnswer = q.correctAnswer,
                explanation   = q.explanation,
            )
        }
        dao.insertQuestions(entities)
        return dao.getQuestions(pathId).map { it.toDomain() }
    }

    suspend fun generatePracticeProblem(pathId: Long): PracticeProblemDto {
        val path = dao.getPath(pathId) ?: error("path missing")
        val steps = dao.getSteps(pathId)
        val context = steps.joinToString("\n\n") { "• ${it.title}\n${it.content}" }

        return ai.generatePracticeProblem(
            topicTitle     = path.title,
            stepsAsContext = context,
            language       = path.language,
        )
    }

    suspend fun generateStudyTips(pathId: Long): StudyTipsDto {
        val path = dao.getPath(pathId) ?: error("path missing")
        val steps = dao.getSteps(pathId)
        val context = steps.joinToString("\n\n") { "• ${it.title}\n${it.content}" }

        return ai.generateStudyTips(
            topicTitle     = path.title,
            stepsAsContext = context,
            language       = path.language,
        )
    }

    suspend fun markXpRewarded(pathId: Long) {
        dao.getPath(pathId)?.let {
            dao.updatePath(it.copy(xpRewardedCompleted = true))
        }
    }

    /* ---------- mappers ---------- */

    private fun LearningPathEntity.toDomain() = LearningPath(
        id = id, title = title, topic = topic, language = language,
        masteryPct = masteryPct, completed = completed,
        difficultyRating = difficultyRating,
        difficultyExplanation = difficultyExplanation,
        xpRewardedCompleted = xpRewardedCompleted,
        isRepeatedTopic = isRepeatedTopic,
        repeatExplanation = repeatExplanation,
    )

    private fun LessonStepEntity.toDomain() = LessonStep(
        id = id, pathId = pathId, orderIndex = orderIndex,
        title = title, content = content, example = example, completed = completed
    )

    private fun QuizQuestionEntity.toDomain(): QuizQuestion {
        val opts = if (optionsCsv.isBlank()) emptyList() else optionsCsv.split(sep)
        return QuizQuestion(
            id = id, pathId = pathId, orderIndex = orderIndex,
            type = QuestionType.fromApi(type),
            prompt = prompt, options = opts,
            correctAnswer = correctAnswer, explanation = explanation
        )
    }
}
