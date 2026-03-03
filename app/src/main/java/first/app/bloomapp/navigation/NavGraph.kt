package first.app.bloomapp.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import first.app.bloomapp.ui.screens.*
import first.app.bloomapp.viewmodel.AuthState
import first.app.bloomapp.viewmodel.AuthViewModel
import first.app.bloomapp.viewmodel.DiscoveryViewModel
import first.app.bloomapp.viewmodel.ThemeViewModel

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object JournalList : Screen("journal_list")
    object Capture : Screen("capture")
    object Detail : Screen("detail/{discoveryId}") {
        fun createRoute(discoveryId: String) = "detail/$discoveryId"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel,
    discoveryViewModel: DiscoveryViewModel,
    themeViewModel: ThemeViewModel
) {
    val authState by authViewModel.authState.collectAsState()

    val startDestination = when (authState) {
        is AuthState.Authenticated -> Screen.JournalList.route
        is AuthState.Loading -> Screen.Auth.route
        else -> Screen.Auth.route
    }

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Authenticated -> {
                discoveryViewModel.setUserId(state.userId)
            }
            is AuthState.Unauthenticated -> {
                if (navController.currentDestination?.route != Screen.Auth.route) {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            else -> { }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                authViewModel = authViewModel,
                onAuthSuccess = {
                    navController.navigate(Screen.JournalList.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.JournalList.route) {
            JournalListScreen(
                discoveryViewModel = discoveryViewModel,
                authViewModel = authViewModel,
                themeViewModel = themeViewModel,
                onAddClick = {
                    navController.navigate(Screen.Capture.route)
                },
                onItemClick = { discovery ->
                    navController.navigate(Screen.Detail.createRoute(discovery.id))
                },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Capture.route) {
            val userId = (authState as? AuthState.Authenticated)?.userId ?: ""

            DiscoveryCaptureScreen(
                discoveryViewModel = discoveryViewModel,
                userId = userId,
                onDismiss = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("discoveryId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val discoveryId = backStackEntry.arguments?.getString("discoveryId") ?: ""
            val discoveries by discoveryViewModel.discoveries.collectAsState()

            val discovery = discoveries.find { it.id == discoveryId }

            discovery?.let {
                DiscoveryDetailScreen(
                    discovery = it,
                    discoveryViewModel = discoveryViewModel,
                    onBack = { navController.popBackStack() },
                    onDelete = { navController.popBackStack() }
                )
            }
        }
    }
}
