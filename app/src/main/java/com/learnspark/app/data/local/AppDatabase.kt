package com.learnspark.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.learnspark.app.data.local.dao.PathDao
import com.learnspark.app.data.local.entity.LearningPathEntity
import com.learnspark.app.data.local.entity.LessonStepEntity
import com.learnspark.app.data.local.entity.QuizQuestionEntity

@Database(
    entities = [
        LearningPathEntity::class,
        LessonStepEntity::class,
        QuizQuestionEntity::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pathDao(): PathDao
}
