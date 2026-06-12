package com.learnspark.app.ui.navigation

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME       = "home"
    const val TOPIC      = "topic"
    const val PATH       = "path/{pathId}"
    const val LESSON     = "lesson/{pathId}/{stepIndex}"
    const val QUIZ       = "quiz/{pathId}"
    const val QUIZ_REVIEW = "quiz/{pathId}/review"
    const val RESULTS    = "results/{pathId}/{correct}/{total}"
    const val PROFILE    = "profile"
    const val SETTINGS   = "settings"

    fun path(pathId: Long)               = "path/$pathId"
    fun lesson(pathId: Long, step: Int)  = "lesson/$pathId/$step"
    fun quiz(pathId: Long)               = "quiz/$pathId"
    fun quizReview(pathId: Long)         = "quiz/$pathId/review"
    fun results(pathId: Long, c: Int, t: Int) = "results/$pathId/$c/$t"
}
