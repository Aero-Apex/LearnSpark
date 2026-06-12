package com.learnspark.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.learnspark.app.ui.aitutor.AiTutorScreen
import com.learnspark.app.ui.aitutor.AiTutorViewModel
import com.learnspark.app.ui.components.BottomTab
import com.learnspark.app.ui.home.HomeScreen
import com.learnspark.app.ui.home.HomeViewModel
import com.learnspark.app.ui.lesson.LessonScreen
import com.learnspark.app.ui.lesson.LessonViewModel
import com.learnspark.app.ui.onboarding.OnboardingScreen
import com.learnspark.app.ui.onboarding.OnboardingViewModel
import com.learnspark.app.ui.path.PathScreen
import com.learnspark.app.ui.path.PathViewModel
import com.learnspark.app.ui.practice.PracticeScreen
import com.learnspark.app.ui.practice.PracticeViewModel
import com.learnspark.app.ui.profile.ProfileScreen
import com.learnspark.app.ui.profile.ProfileViewModel
import com.learnspark.app.ui.quests.QuestsScreen
import com.learnspark.app.ui.quests.QuestsViewModel
import com.learnspark.app.ui.quiz.QuizScreen
import com.learnspark.app.ui.quiz.QuizViewModel
import com.learnspark.app.ui.results.ResultsScreen
import com.learnspark.app.ui.results.ResultsViewModel
import com.learnspark.app.ui.settings.SettingsScreen
import com.learnspark.app.ui.settings.SettingsViewModel
import com.learnspark.app.ui.shop.ShopScreen
import com.learnspark.app.ui.shop.ShopViewModel
import com.learnspark.app.ui.studytips.StudyTipsScreen
import com.learnspark.app.ui.studytips.StudyTipsViewModel
import com.learnspark.app.ui.topic.TopicScreen
import com.learnspark.app.ui.topic.TopicViewModel

@Composable
fun LearnSparkNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val onTabSelect: (BottomTab) -> Unit = { tab ->
        val route = when (tab) {
            BottomTab.HOME     -> Routes.HOME
            BottomTab.SHOP     -> Routes.SHOP
            BottomTab.AI_TUTOR -> Routes.AI_TUTOR
            BottomTab.QUESTS   -> Routes.QUESTS
            BottomTab.PROFILE  -> Routes.PROFILE
        }
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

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
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenShop    = { navController.navigate(Routes.SHOP) },
                onTabSelect   = onTabSelect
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
                onStartQuiz = { navController.navigate(Routes.quiz(pathId)) },
                onStartPractice = { navController.navigate(Routes.practice(pathId)) },
                onOpenStudyTips = { navController.navigate(Routes.studyTips(pathId)) }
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
                onFinished = { c, t, xp, coins, isReplay, isRepeated, diff ->
                    navController.navigate(Routes.results(pathId, c, t, xp, coins, isReplay, isRepeated, diff)) {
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
                onFinished = { c, t, xp, coins, isReplay, isRepeated, diff ->
                    navController.navigate(Routes.results(pathId, c, t, xp, coins, isReplay, isRepeated, diff)) {
                        popUpTo(Routes.path(pathId))
                    }
                }
            )
        }

        composable(
            route = Routes.PRACTICE,
            arguments = listOf(navArgument("pathId") { type = NavType.LongType })
        ) { entry ->
            val pathId = entry.arguments?.getLong("pathId") ?: return@composable
            val vm: PracticeViewModel = hiltViewModel()
            PracticeScreen(
                vm = vm,
                pathId = pathId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.STUDY_TIPS,
            arguments = listOf(navArgument("pathId") { type = NavType.LongType })
        ) { entry ->
            val pathId = entry.arguments?.getLong("pathId") ?: return@composable
            val vm: StudyTipsViewModel = hiltViewModel()
            StudyTipsScreen(
                vm = vm,
                pathId = pathId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.RESULTS,
            arguments = listOf(
                navArgument("pathId") { type = NavType.LongType },
                navArgument("correct") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType },
                navArgument("xp") { type = NavType.IntType },
                navArgument("coins") { type = NavType.IntType },
                navArgument("isReplay") { type = NavType.BoolType },
                navArgument("isRepeated") { type = NavType.BoolType },
                navArgument("diff") { type = NavType.IntType }
            )
        ) { entry ->
            val pathId = entry.arguments?.getLong("pathId") ?: return@composable
            val correct = entry.arguments?.getInt("correct") ?: 0
            val total = entry.arguments?.getInt("total") ?: 0
            val xp = entry.arguments?.getInt("xp") ?: 0
            val coins = entry.arguments?.getInt("coins") ?: 0
            val isReplay = entry.arguments?.getBoolean("isReplay") ?: false
            val isRepeated = entry.arguments?.getBoolean("isRepeated") ?: false
            val diff = entry.arguments?.getInt("diff") ?: 3

            ResultsScreen(
                pathId = pathId,
                correct = correct,
                total = total,
                xpEarned = xp,
                coinsEarned = coins,
                isReplay = isReplay,
                isRepeated = isRepeated,
                diffRating = diff,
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
                onOpenShop = { navController.navigate(Routes.SHOP) },
                onTabSelect = onTabSelect
            )
        }

        composable(Routes.SHOP) {
            val vm: ShopViewModel = hiltViewModel()
            ShopScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onTabSelect = onTabSelect
            )
        }

        composable(Routes.AI_TUTOR) {
            val vm: AiTutorViewModel = hiltViewModel()
            AiTutorScreen(
                vm = vm,
                onTabSelect = onTabSelect
            )
        }

        composable(Routes.QUESTS) {
            val vm: QuestsViewModel = hiltViewModel()
            QuestsScreen(
                vm = vm,
                onTabSelect = onTabSelect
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
