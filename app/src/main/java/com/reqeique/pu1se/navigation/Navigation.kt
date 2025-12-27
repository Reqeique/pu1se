package com.reqeique.pu1se.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Today : Screen("today")
    data object FocusTimer : Screen("focus_timer")
    data object HabitDetail : Screen("habit_detail/{habitId}") {
        fun createRoute(habitId: String) = "habit_detail/$habitId"
    }
    data object Insights : Screen("insights")
    data object Settings : Screen("settings")
}

enum class BottomNavItem(
    val route: String,
    val title: String,
    val icon: String
) {
    TODAY("today", "Today", "dashboard"),
    PLAN("plan", "Plan", "calendar_month"),
    STATS("insights", "Stats", "bar_chart"),
    PROFILE("settings", "Profile", "person")
}
