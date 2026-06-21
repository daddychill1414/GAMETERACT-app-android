package com.gameteract.app.ui.navigation

/**
 * Sealed class representing all navigation routes in the app.
 */
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object AuthLanding : Screen("auth_landing")
    object Auth : Screen("auth/{isSignUp}") {
        fun createRoute(isSignUp: Boolean) = "auth/$isSignUp"
    }
    object Onboarding : Screen("onboarding")
    object Stack : Screen("stack")
    object Lobby : Screen("lobby")
    object Profile : Screen("profile")
    
    object Chat : Screen("chat/{matchId}") {
        fun createRoute(matchId: String) = "chat/$matchId"
    }
}
