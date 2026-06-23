package com.gameteract.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gameteract.app.di.AppContainer
import com.gameteract.app.ui.auth.AuthScreen
import com.gameteract.app.ui.lobby.ChatScreen
import com.gameteract.app.ui.lobby.LobbyScreen
import com.gameteract.app.ui.onboarding.OnboardingScreen
import com.gameteract.app.ui.stack.StackScreen
import com.gameteract.app.ui.splash.SplashScreen
import com.gameteract.app.ui.theme.DeepVoid
import com.gameteract.app.ui.theme.ElectricViolet
import com.gameteract.app.ui.theme.MidnightSlate
import com.gameteract.app.ui.theme.TextMuted
import com.gameteract.app.ui.theme.cyberBackground
import kotlinx.coroutines.launch

/**
 * Main navigation graph for the app.
 * Handles the auth gating logic and bottom navigation bar for main screens.
 */
@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController()
) {
    val authRepository = remember { AppContainer.authRepository }
    val profileRepository = remember { AppContainer.profileRepository }
    val unreadMessageRepository = remember { AppContainer.unreadMessageRepository }
    val scope = rememberCoroutineScope()

    var startDestination by remember { mutableStateOf<String?>(null) }

    // Always start on the landing page
    LaunchedEffect(Unit) {
        startDestination = Screen.Splash.route
    }

    if (startDestination == null) {
        // Loading state while checking auth/profile
        return
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute == Screen.Stack.route || currentRoute == Screen.Lobby.route || currentRoute == Screen.Profile.route

    // Observe unread message count for the badge
    val currentUserId = authRepository.currentUserId ?: ""
    val unreadCount by unreadMessageRepository.observeUnreadCount(currentUserId).collectAsState(initial = 0)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(navController, currentRoute, unreadCount)
            }
        },
        containerColor = DeepVoid
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).cyberBackground()) {
            NavHost(
                navController = navController,
                startDestination = startDestination!!,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Up, 
                        animationSpec = tween(300), 
                        initialOffset = { it / 8 }
                    )
                },
                exitTransition = { fadeOut(animationSpec = tween(300)) },
                popEnterTransition = { fadeIn(animationSpec = tween(300)) },
                popExitTransition = { 
                    fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Down, 
                        animationSpec = tween(300), 
                        targetOffset = { it / 8 }
                    )
                }
            ) {
                composable(Screen.Splash.route) {
                    SplashScreen(
                        onAnimationComplete = {
                            navController.navigate(Screen.AuthLanding.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.AuthLanding.route) {
                    com.gameteract.app.ui.auth.AuthLandingScreen(
                        onNavigateToSignIn = { navController.navigate(Screen.Auth.createRoute(false)) },
                        onNavigateToSignUp = { navController.navigate(Screen.Auth.createRoute(true)) }
                    )
                }

                composable(
                    route = Screen.Auth.route,
                    arguments = listOf(navArgument("isSignUp") { type = NavType.BoolType })
                ) { backStackEntry ->
                    val isSignUp = backStackEntry.arguments?.getBoolean("isSignUp") ?: false
                    AuthScreen(
                        initialIsSignUp = isSignUp,
                        onAuthSuccess = {
                            // Always check if profile exists to decide destination
                            scope.launch {
                                val uid = authRepository.currentUserId
                                if (uid != null) {
                                    profileRepository.getProfile(uid).fold(
                                        onSuccess = {
                                            // Profile exists and is complete → go to main app
                                            navController.navigate(Screen.Stack.route) {
                                                popUpTo(Screen.AuthLanding.route) { inclusive = true }
                                            }
                                        },
                                        onFailure = {
                                            // No profile or incomplete → onboarding
                                            navController.navigate(Screen.Onboarding.route) {
                                                popUpTo(Screen.AuthLanding.route) { inclusive = true }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    )
                }

                composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        onComplete = {
                            navController.navigate(Screen.Stack.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Stack.route) {
                    StackScreen(
                        onNavigateToLobby = {
                            navController.navigate(Screen.Lobby.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(Screen.Lobby.route) {
                    LobbyScreen(
                        onNavigateToChat = { matchId ->
                            navController.navigate(Screen.Chat.createRoute(matchId))
                        }
                    )
                }

                composable(Screen.Profile.route) {
                    com.gameteract.app.ui.profile.ProfileScreen(
                        onNavigateToAuth = {
                            navController.navigate(Screen.AuthLanding.route) {
                                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    route = Screen.Chat.route,
                    arguments = listOf(navArgument("matchId") { type = NavType.StringType }),
                    enterTransition = {
                        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300))
                    },
                    popExitTransition = {
                        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300))
                    }
                ) { backStackEntry ->
                    val matchId = backStackEntry.arguments?.getString("matchId") ?: return@composable
                    ChatScreen(
                        matchId = matchId,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavigationBar(
    navController: NavHostController,
    currentRoute: String?,
    unreadCount: Int = 0
) {
    NavigationBar(
        containerColor = MidnightSlate,
        contentColor = ElectricViolet
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.SwapHoriz, contentDescription = "Stack") },
            label = { Text("Stack") },
            selected = currentRoute == Screen.Stack.route,
            onClick = {
                navController.navigate(Screen.Stack.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricViolet,
                selectedTextColor = ElectricViolet,
                indicatorColor = DeepVoid,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )
        
        NavigationBarItem(
            icon = {
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge(
                                containerColor = Color.Red,
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = if (unreadCount > 99) "99+" else unreadCount.toString()
                                )
                            }
                        }
                    }
                ) {
                    Icon(Icons.Default.ChatBubble, contentDescription = "Lobby")
                }
            },
            label = { Text("Lobby") },
            selected = currentRoute == Screen.Lobby.route,
            onClick = {
                navController.navigate(Screen.Lobby.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricViolet,
                selectedTextColor = ElectricViolet,
                indicatorColor = DeepVoid,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )
        
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = currentRoute == Screen.Profile.route,
            onClick = {
                navController.navigate(Screen.Profile.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricViolet,
                selectedTextColor = ElectricViolet,
                indicatorColor = DeepVoid,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted
            )
        )
    }
}
