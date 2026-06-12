package com.learnspark.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.learnspark.app.ui.home.HomeScreen
import com.learnspark.app.ui.home.HomeViewModel
import com.learnspark.app.ui.lesson.LessonScreen
import com.learnspark.app.ui.lesson.LessonViewModel
import com.learnspark.app.ui.onboarding.OnboardingScreen
import com.learnspark.app.ui.onboarding.OnboardingViewModel
import com.learnspark.app.ui.path.PathScreen
import com.learnspark.app.ui.path.PathViewModel
import com.learnspark.app.ui.profile.ProfileScreen
import com.learnspark.app.ui.profile.ProfileViewModel
import com.learnspark.app.ui.quiz.QuizScreen
import com.learnspark.app.ui.quiz.QuizViewModel
import com.learnspark.app.ui.results.ResultsScreen
import com.learnspark.app.ui.settings.SettingsScreen
import com.learnspark.app.ui.settings.SettingsViewModel
import com.learnspark.app.ui.topic.TopicScreen
import com.learnspark.app.ui.topic.TopicViewModel

@Composable
fun LearnSparkNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    // Always start at onboarding; OnboardingScreen will auto-skip to home
    // if a name is already stored. This avoids racing on prefs load.
    NavHost(
        navController = navController,
        startDestination = Routes.ONBOARDING,
        modifier = modifier
    ) {
        composable(Routes.ONBOARDING) {
            val vm: OnboardingViewModel = hiltViewModel()
            OnboardingScreen(
                vm = vm,
                onDone = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            val vm: HomeViewModel = hiltViewModel()
            HomeScreen(
                vm = vm,
                onNewTopic    = { navController.navigate(Routes.TOPIC) },
                onOpenPath    = { id -> navController.navigate(Routes.path(id)) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) }
            )
        }

        composable(Routes.TOPIC) {
            val vm: TopicViewModel = hiltViewModel()
            TopicScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onCreated = { pathId ->
                    navController.navigate(Routes.path(pathId)) {
                        popUpTo(Routes.HOME)
                    }
                }
            )
        }

        composable(
            route = Routes.PATH,
            arguments = listOf(navArgument("pathId") { type = NavType.LongType })
        ) { entry ->
            val pathId = entry.arguments?.getLong("pathId") ?: return@composable
            val vm: PathViewModel = hiltViewModel()
            PathScreen(
                vm = vm,
                pathId = pathId,
                onBack = { navController.popBackStack() },
                onOpenStep = { idx -> navController.navigate(Routes.lesson(pathId, idx)) },
                onStartQuiz = { navController.navigate(Routes.quiz(pathId)) }
            )
        }

        composable(
            route = Routes.LESSON,
            arguments = listOf(
                navArgument("pathId")    { type = NavType.LongType },
                navArgument("stepIndex") { type = NavType.IntType }
            )
        ) { entry ->
            val pathId = entry.arguments?.getLong("pathId") ?: return@composable
            val idx    = entry.arguments?.getInt("stepIndex") ?: 0
            val vm: LessonViewModel = hiltViewModel()
            LessonScreen(
                vm = vm,
                pathId = pathId,
                stepIndex = idx,
                onBack = { navController.popBackStack() },
                onNextStep = { next ->
                    navController.navigate(Routes.lesson(pathId, next)) {
                        popUpTo(Routes.path(pathId))
                    }
                },
                onStartQuiz = {
                    navController.navigate(Routes.quiz(pathId)) {
                        popUpTo(Routes.path(pathId))
                    }
                }
            )
        }

        composable(
            route = Routes.QUIZ,
            arguments = listOf(navArgument("pathId") { type = NavType.LongType })
        ) { entry ->
            val pathId = entry.arguments?.getLong("pathId") ?: return@composable
            val vm: QuizViewModel = hiltViewModel()
            QuizScreen(
                vm = vm,
                pathId = pathId,
                weakOnly = false,
                onBack = { navController.popBackStack() },
                onFinished = { c, t ->
                    navController.navigate(Routes.results(pathId, c, t)) {
                        popUpTo(Routes.path(pathId))
                    }
                }
            )
        }

        composable(
            route = Routes.QUIZ_REVIEW,
            arguments = listOf(navArgument("pathId") { type = NavType.LongType })
        ) { entry ->
            val pathId = entry.arguments?.getLong("pathId") ?: return@composable
            val vm: QuizViewModel = hiltViewModel()
            QuizScreen(
                vm = vm,
                pathId = pathId,
                weakOnly = true,
                onBack = { navController.popBackStack() },
                onFinished = { c, t ->
                    navController.navigate(Routes.results(pathId, c, t)) {
                        popUpTo(Routes.path(pathId))
                    }
                }
            )
        }

        composable(
            route = Routes.RESULTS,
            arguments = listOf(
                navArgument("pathId") { type = NavType.LongType },
                navArgument("correct") { type = NavType.IntType },
                navArgument("total")   { type = NavType.IntType }
            )
        ) { entry ->
            val pathId  = entry.arguments?.getLong("pathId") ?: return@composable
            val correct = entry.arguments?.getInt("correct") ?: 0
            val total   = entry.arguments?.getInt("total")   ?: 0
            ResultsScreen(
                pathId = pathId,
                correct = correct,
                total = total,
                onHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onReview = {
                    navController.navigate(Routes.quizReview(pathId))
                }
            )
        }

        composable(Routes.PROFILE) {
            val vm: ProfileViewModel = hiltViewModel()
            ProfileScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }

        composable(Routes.SETTINGS) {
            val vm: SettingsViewModel = hiltViewModel()
            SettingsScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
