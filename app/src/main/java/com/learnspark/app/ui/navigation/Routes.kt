package com.learnspark.app.ui.navigation

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME       = "home"
    const val TOPIC      = "topic"
    const val PATH       = "path/{pathId}"
    const val LESSON     = "lesson/{pathId}/{stepIndex}"
    const val QUIZ       = "quiz/{pathId}"
    const val QUIZ_REVIEW = "quiz/{pathId}/review"
    const val RESULTS    = "results/{pathId}/{correct}/{total}/{xp}/{coins}/{isReplay}/{isRepeated}/{diff}"
    const val PROFILE    = "profile"
    const val SETTINGS   = "settings"
    const val SHOP       = "shop"
    const val PRACTICE   = "practice/{pathId}"
    const val STUDY_TIPS = "studyTips/{pathId}"
    const val AI_TUTOR   = "aiTutor"
    const val QUESTS     = "quests"

    fun path(pathId: Long)               = "path/$pathId"
    fun lesson(pathId: Long, step: Int)  = "lesson/$pathId/$step"
    fun quiz(pathId: Long)               = "quiz/$pathId"
    fun quizReview(pathId: Long)         = "quiz/$pathId/review"
    fun results(pathId: Long, c: Int, t: Int, xp: Int, coins: Int, isReplay: Boolean, isRepeated: Boolean, diff: Int) = "results/$pathId/$c/$t/$xp/$coins/$isReplay/$isRepeated/$diff"
    fun practice(pathId: Long)           = "practice/$pathId"
    fun studyTips(pathId: Long)          = "studyTips/$pathId"
}
