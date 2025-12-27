package com.reqeique.pu1se

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.reqeique.pu1se.navigation.Screen
import com.reqeique.pu1se.ui.components.BottomNavBar
import com.reqeique.pu1se.ui.screens.*
import com.reqeique.pu1se.ui.theme.PU1SETheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PU1SETheme {
                PU1SEApp()
            }
        }
    }
}

@Preview
@Composable
fun PU1SEApp() {
    var showSplash by remember { mutableStateOf(true) }
    
    AnimatedContent(
        targetState = showSplash,
        transitionSpec = {
            fadeIn(animationSpec = tween(500)) togetherWith 
            fadeOut(animationSpec = tween(500))
        },
        label = "splashTransition"
    ) { isSplashVisible ->
        if (isSplashVisible) {
            SplashScreen(
                onSplashComplete = { showSplash = false }
            )
        } else {
            MainApp()
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Today.route
    
    // Show bottom nav only on main screens
    val showBottomNav = currentRoute in listOf(
        Screen.Today.route,
        "plan",
        Screen.Insights.route,
        Screen.Settings.route
    )
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomNav,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Today.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (showBottomNav) Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                    else Modifier
                )
        ) {
            AppNavHost(navController = navController)
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = Screen.Today.route,
            modifier = modifier
        ) {
            composable(Screen.Today.route) { 
                TodayDashboardScreen(
                    onNavigateToFocusTimer = {
                        navController.navigate(Screen.FocusTimer.route)
                    },
                    onNavigateToHabitDetail = { habitId ->
                        navController.navigate(Screen.HabitDetail.createRoute(habitId))
                    },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }

            composable("plan") {
                PlanScreen(
                    onNavigateToHabitDetail = { habitId ->
                        navController.navigate(Screen.HabitDetail.createRoute(habitId))
                    }
                )
            }
            
            composable(
                route = Screen.FocusTimer.route,
                enterTransition = {
                     fadeIn(animationSpec = tween(400)) + scaleIn(
                        initialScale = 0.9f,
                        animationSpec = tween(400)
                    )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(300)) + scaleOut(
                        targetScale = 0.9f,
                        animationSpec = tween(300)
                    )
                }
            ) {
                FocusTimerScreen(
                    onBack = { navController.popBackStack() },
                )
            }
            
            composable(
                route = Screen.HabitDetail.route,
                enterTransition = {
                    fadeIn(animationSpec = tween(300))
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(300))
                }
            ) { backStackEntry ->
                val habitId = backStackEntry.arguments?.getString("habitId") ?: ""
                HabitDetailScreen(
                    habitId = habitId,
                    onBack = { navController.popBackStack() },
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
            
            composable(Screen.Insights.route) {
                InsightsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}