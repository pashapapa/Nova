package com.nova.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.nova.android.ui.screens.apod.ApodScreen
import com.nova.android.ui.screens.auth.LoginScreen
import com.nova.android.ui.screens.journal.JournalScreen
import com.nova.android.ui.screens.mars.MarsScreen
import com.nova.android.ui.screens.neo.NeoScreen
import com.nova.android.ui.screens.profile.ProfileScreen
import com.nova.presentation.auth.AuthViewModel
import org.koin.compose.koinInject

sealed class Screen(val route: String) {
    data object Login   : Screen("login")
    data object Home    : Screen("home")
    data object Apod    : Screen("apod")
    data object Mars    : Screen("mars")
    data object Neo     : Screen("neo")
    data object Journal : Screen("journal")
    data object Profile : Screen("profile")
}

@Composable
fun NovaNavGraph(navController: NavHostController) {
    val authViewModel: AuthViewModel = koinInject()
    val authState by authViewModel.state.collectAsStateWithLifecycle()

    val startDestination = if (authState.isAuthenticated) Screen.Home.route else Screen.Login.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToHome = { navController.navigate(Screen.Home.route) { popUpTo(0) } }
            )
        }
        composable(Screen.Home.route) {
            ApodScreen(
                onNavigateToMars    = { navController.navigate(Screen.Mars.route) },
                onNavigateToNeo     = { navController.navigate(Screen.Neo.route) },
                onNavigateToJournal = { navController.navigate(Screen.Journal.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
            )
        }
        composable(Screen.Mars.route) {
            MarsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Neo.route) {
            NeoScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Journal.route) {
            val user = authState.currentUser
            if (user != null) {
                JournalScreen(userId = user.id, onBack = { navController.popBackStack() })
            }
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                viewModel = authViewModel,
                onLogout = { navController.navigate(Screen.Login.route) { popUpTo(0) } },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
