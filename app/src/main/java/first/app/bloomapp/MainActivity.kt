package first.app.bloomapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import first.app.bloomapp.ui.screens.*
import first.app.bloomapp.ui.theme.BloomAppTheme
import first.app.bloomapp.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val authViewModel: AuthViewModel = viewModel()
            val themeViewModel: ThemeViewModel = viewModel()
            val discoveryViewModel: DiscoveryViewModel = viewModel()
            val isDarkMode by themeViewModel.isDarkMode.collectAsState()

            BloomAppTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val authState by authViewModel.authState.collectAsState()

                    NavHost(
                        navController = navController,
                        startDestination = if (authState is AuthState.Authenticated) "home" else "login"
                    ) {
                        composable("login") {
                            AuthScreen(authViewModel = authViewModel, onAuthSuccess = {
                                navController.navigate("home") { popUpTo("login") { inclusive = true } }
                            })
                        }
                        composable("home") {
                            JournalListScreen(
                                discoveryViewModel = discoveryViewModel,
                                authViewModel = authViewModel,
                                themeViewModel = themeViewModel,
                                onAddClick = { navController.navigate("capture") },
                                onItemClick = { /* navigation vers détails */ },
                                onLogout = { navController.navigate("login") }
                            )
                        }
                        composable("capture") {
                            val userId = (authState as? AuthState.Authenticated)?.userId ?: ""
                            DiscoveryCaptureScreen(
                                discoveryViewModel = discoveryViewModel,
                                userId = userId,
                                onDismiss = { navController.popBackStack() },
                                onSuccess = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}