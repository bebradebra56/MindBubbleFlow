package com.mindbf.bubblesflow.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Welcome : Screen("welcome")
    data object Onboarding : Screen("onboarding")
    data object Dashboard : Screen("dashboard")
    data object BubbleBoard : Screen("bubble_board")
    data object AddBubble : Screen("add_bubble")
    data object BubbleDetails : Screen("bubble_details/{taskId}") {
        fun createRoute(taskId: Long) = "bubble_details/$taskId"
    }
    data object Categories : Screen("categories")
    data object AddCategory : Screen("add_category")
    data object FocusMode : Screen("focus_mode")
    data object BubbleMerge : Screen("bubble_merge")
    data object BubbleSplit : Screen("bubble_split/{taskId}") {
        fun createRoute(taskId: Long) = "bubble_split/$taskId"
    }
    data object Timeline : Screen("timeline")
    data object Calendar : Screen("calendar")
    data object Projects : Screen("projects")
    data object ProjectDetails : Screen("project_details/{projectId}") {
        fun createRoute(projectId: Long) = "project_details/$projectId"
    }
    data object CompletedTasks : Screen("completed_tasks")
    data object Analytics : Screen("analytics")
    data object ProductivityScore : Screen("productivity_score")
    data object Settings : Screen("settings")
    data object MotionSettings : Screen("motion_settings")
    data object InteractionSettings : Screen("interaction_settings")
    data object PrioritySystem : Screen("priority_system")
    data object Profile : Screen("profile")
    data object ActivityHistory : Screen("activity_history")
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screen: Screen
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Default.Dashboard, Screen.Dashboard),
    BottomNavItem("Bubbles", Icons.Default.BubbleChart, Screen.BubbleBoard),
    BottomNavItem("Projects", Icons.Default.Folder, Screen.Projects),
    BottomNavItem("Analytics", Icons.Default.Analytics, Screen.Analytics),
    BottomNavItem("Settings", Icons.Default.Settings, Screen.Settings)
)

val mainRoutes = bottomNavItems.map { it.screen.route }
