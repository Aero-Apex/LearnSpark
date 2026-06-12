package com.learnspark.app.data.local.dao

import androidx.room.*
import com.learnspark.app.data.local.entity.LearningPathEntity
import com.learnspark.app.data.local.entity.LessonStepEntity
import com.learnspark.app.data.local.entity.QuizQuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PathDao {
    @Query("SELECT * FROM learning_paths ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<LearningPathEntity>>

    @Query("SELECT * FROM learning_paths WHERE id = :id")
    suspend fun getPath(id: Long): LearningPathEntity?

    @Query("SELECT * FROM learning_paths")
    suspend fun getAllPaths(): List<LearningPathEntity>

    @Insert
    suspend fun insertPath(path: LearningPathEntity): Long

    @Update
    suspend fun updatePath(path: LearningPathEntity)

    @Query("DELETE FROM learning_paths WHERE id = :id")
    suspend fun deletePath(id: Long)

    /* ---- steps ---- */

    @Insert
    suspend fun insertSteps(steps: List<LessonStepEntity>)

    @Query("SELECT * FROM lesson_steps WHERE pathId = :pathId ORDER BY orderIndex ASC")
    suspend fun getSteps(pathId: Long): List<LessonStepEntity>

    @Query("SELECT * FROM lesson_steps WHERE pathId = :pathId ORDER BY orderIndex ASC")
    fun observeSteps(pathId: Long): Flow<List<LessonStepEntity>>

    @Update
    suspend fun updateStep(step: LessonStepEntity)

    /* ---- quiz ---- */

    @Insert
    suspend fun insertQuestions(qs: List<QuizQuestionEntity>)

    @Query("DELETE FROM quiz_questions WHERE pathId = :pathId")
    suspend fun deleteQuestions(pathId: Long)

    @Query("SELECT * FROM quiz_questions WHERE pathId = :pathId ORDER BY orderIndex ASC")
    suspend fun getQuestions(pathId: Long): List<QuizQuestionEntity>

    @Query("SELECT * FROM quiz_questions WHERE pathId = :pathId AND lastAnsweredCorrectly = 0 ORDER BY orderIndex ASC")
    suspend fun getWeakQuestions(pathId: Long): List<QuizQuestionEntity>

    @Update
    suspend fun updateQuestion(q: QuizQuestionEntity)
}
