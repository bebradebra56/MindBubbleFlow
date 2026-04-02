package com.mindbf.bubblesflow.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mindbf.bubblesflow.ui.screens.ActivityHistoryScreen
import com.mindbf.bubblesflow.ui.screens.AddBubbleScreen
import com.mindbf.bubblesflow.ui.screens.AddCategoryScreen
import com.mindbf.bubblesflow.ui.screens.AnalyticsScreen
import com.mindbf.bubblesflow.ui.screens.BubbleBoardScreen
import com.mindbf.bubblesflow.ui.screens.BubbleDetailsScreen
import com.mindbf.bubblesflow.ui.screens.BubbleMergeScreen
import com.mindbf.bubblesflow.ui.screens.BubbleSplitScreen
import com.mindbf.bubblesflow.ui.screens.CalendarScreen
import com.mindbf.bubblesflow.ui.screens.CategoriesScreen
import com.mindbf.bubblesflow.ui.screens.CompletedTasksScreen
import com.mindbf.bubblesflow.ui.screens.DashboardScreen
import com.mindbf.bubblesflow.ui.screens.FocusModeScreen
import com.mindbf.bubblesflow.ui.screens.InteractionSettingsScreen
import com.mindbf.bubblesflow.ui.screens.MotionSettingsScreen
import com.mindbf.bubblesflow.ui.screens.OnboardingScreen
import com.mindbf.bubblesflow.ui.screens.PrioritySystemScreen
import com.mindbf.bubblesflow.ui.screens.ProductivityScoreScreen
import com.mindbf.bubblesflow.ui.screens.ProfileScreen
import com.mindbf.bubblesflow.ui.screens.ProjectDetailsScreen
import com.mindbf.bubblesflow.ui.screens.ProjectsScreen
import com.mindbf.bubblesflow.ui.screens.SettingsScreen
import com.mindbf.bubblesflow.ui.screens.SplashScreen
import com.mindbf.bubblesflow.ui.screens.TimelineScreen
import com.mindbf.bubblesflow.ui.screens.WelcomeScreen
import com.mindbf.bubblesflow.ui.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn(tween(300)) },
        exitTransition = { fadeOut(tween(300)) }
    ) {
        composable(Screen.Splash.route) {
            val settingsVm: SettingsViewModel = koinViewModel()
            val onboardingDone by settingsVm.onboardingCompleted.collectAsStateWithLifecycle()
            SplashScreen(onNavigate = {
                val target = if (onboardingDone) Screen.Dashboard.route else Screen.Welcome.route
                navController.navigate(target) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Welcome.route) {
            val settingsVm: SettingsViewModel = koinViewModel()
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onSkip = {
                    settingsVm.completeOnboarding()
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            val settingsVm: SettingsViewModel = koinViewModel()
            OnboardingScreen(onComplete = {
                settingsVm.completeOnboarding()
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToFocus = { navController.navigate(Screen.FocusMode.route) },
                onNavigateToTimeline = { navController.navigate(Screen.Timeline.route) },
                onNavigateToCalendar = { navController.navigate(Screen.Calendar.route) },
                onNavigateToTask = { navController.navigate(Screen.BubbleDetails.createRoute(it)) }
            )
        }

        composable(Screen.BubbleBoard.route) {
            BubbleBoardScreen(
                onNavigateToAdd = { navController.navigate(Screen.AddBubble.route) },
                onNavigateToDetails = { navController.navigate(Screen.BubbleDetails.createRoute(it)) },
                onNavigateToMerge = { navController.navigate(Screen.BubbleMerge.route) }
            )
        }

        composable(Screen.AddBubble.route) {
            AddBubbleScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.BubbleDetails.route,
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: return@composable
            BubbleDetailsScreen(
                taskId = taskId,
                onBack = { navController.popBackStack() },
                onSplit = { navController.navigate(Screen.BubbleSplit.createRoute(it)) }
            )
        }

        composable(Screen.Categories.route) {
            CategoriesScreen(
                onBack = { navController.popBackStack() },
                onAddCategory = { navController.navigate(Screen.AddCategory.route) }
            )
        }

        composable(Screen.AddCategory.route) {
            AddCategoryScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.FocusMode.route) {
            FocusModeScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.BubbleMerge.route) {
            BubbleMergeScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.BubbleSplit.route,
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: return@composable
            BubbleSplitScreen(
                taskId = taskId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Timeline.route) {
            TimelineScreen(
                onBack = { navController.popBackStack() },
                onTaskClick = { navController.navigate(Screen.BubbleDetails.createRoute(it)) }
            )
        }

        composable(Screen.Calendar.route) {
            CalendarScreen(
                onBack = { navController.popBackStack() },
                onTaskClick = { navController.navigate(Screen.BubbleDetails.createRoute(it)) }
            )
        }

        composable(Screen.Projects.route) {
            ProjectsScreen(
                onProjectClick = { navController.navigate(Screen.ProjectDetails.createRoute(it)) }
            )
        }

        composable(
            route = Screen.ProjectDetails.route,
            arguments = listOf(navArgument("projectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: return@composable
            ProjectDetailsScreen(
                projectId = projectId,
                onBack = { navController.popBackStack() },
                onTaskClick = { navController.navigate(Screen.BubbleDetails.createRoute(it)) }
            )
        }

        composable(Screen.CompletedTasks.route) {
            CompletedTasksScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                onNavigateToProductivity = { navController.navigate(Screen.ProductivityScore.route) }
            )
        }

        composable(Screen.ProductivityScore.route) {
            ProductivityScoreScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateToMotion = { navController.navigate(Screen.MotionSettings.route) },
                onNavigateToInteraction = { navController.navigate(Screen.InteractionSettings.route) },
                onNavigateToPriority = { navController.navigate(Screen.PrioritySystem.route) },
                onNavigateToCategories = { navController.navigate(Screen.Categories.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToHistory = { navController.navigate(Screen.ActivityHistory.route) },
                onNavigateToCompleted = { navController.navigate(Screen.CompletedTasks.route) }
            )
        }

        composable(Screen.MotionSettings.route) {
            MotionSettingsScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.InteractionSettings.route) {
            InteractionSettingsScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.PrioritySystem.route) {
            PrioritySystemScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }

        composable(Screen.ActivityHistory.route) {
            ActivityHistoryScreen(onBack = { navController.popBackStack() })
        }
    }
}
