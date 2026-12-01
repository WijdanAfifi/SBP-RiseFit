package com.risefit.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.risefit.app.ui.screens.auth.BodyGoalSetupScreen
import com.risefit.app.ui.screens.auth.LoginScreen
import com.risefit.app.ui.screens.auth.RegisterScreen
import com.risefit.app.ui.screens.dashboard.DashboardScreen
import com.risefit.app.ui.screens.profile.ProfileScreen
import com.risefit.app.ui.screens.program.PoseDetectionScreen
import com.risefit.app.ui.screens.program.ProgramScreen
import com.risefit.app.ui.screens.progress.ProgressScreen
import com.risefit.app.ui.theme.RiseFitEmeraldLight
import com.risefit.app.ui.theme.RiseFitTealHeader
import com.risefit.app.ui.viewmodel.AuthViewModel
import com.risefit.app.ui.viewmodel.MainViewModel

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object BodyGoalSetup : Screen("body_goal_setup")
    data object Dashboard : Screen("dashboard")
    data object Program : Screen("program")
    data object PoseDetection : Screen("pose_detection")
    data object Progress : Screen("progress")
    data object Profile : Screen("profile")
}

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Dashboard", Icons.Default.GridView),
    BottomNavItem(Screen.Program, "Program", Icons.Default.MenuBook),
    BottomNavItem(Screen.Progress, "Progress", Icons.Default.ShowChart),
    BottomNavItem(Screen.Profile, "Profil", Icons.Default.PersonOutline)
)

@Composable
fun RiseFitNavGraph(
    isLoggedIn: Boolean,
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomNavItems.map { it.screen.route }
    val startDestination = if (isLoggedIn) Screen.Dashboard.route else Screen.Login.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = RiseFitTealHeader,
                    contentColor = Color.White
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                unselectedIconColor = Color.White,
                                unselectedTextColor = Color.White,
                                indicatorColor = RiseFitEmeraldLight.copy(alpha = 0.28f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToSetup = {
                        navController.navigate(Screen.BodyGoalSetup.route)
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.BodyGoalSetup.route) {
                BodyGoalSetupScreen(
                    viewModel = authViewModel,
                    onSetupComplete = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = mainViewModel,
                    onNavigateToProgram = {
                        navController.navigate(Screen.Program.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Program.route) {
                ProgramScreen(
                    viewModel = mainViewModel,
                    onOpenPoseDetection = {
                        navController.navigate(Screen.PoseDetection.route)
                    },
                    onNavigateToProfile = {
                        navController.navigate(Screen.Profile.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.PoseDetection.route) {
                PoseDetectionScreen(
                    viewModel = mainViewModel,
                    onSaveRepsAndBack = { reps, exerciseName ->
                        mainViewModel.saveAiWorkoutSession(exerciseName, reps)
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Progress.route) {
                ProgressScreen(viewModel = mainViewModel)
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = mainViewModel,
                    onLoggedOut = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
