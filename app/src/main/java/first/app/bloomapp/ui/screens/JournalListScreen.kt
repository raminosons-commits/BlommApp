package first.app.bloomapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import first.app.bloomapp.data.model.Discovery
import first.app.bloomapp.ui.components.DiscoveryCard
import first.app.bloomapp.ui.theme.BrandPrimary
import first.app.bloomapp.viewmodel.AuthViewModel
import first.app.bloomapp.viewmodel.DiscoveryViewModel
import first.app.bloomapp.viewmodel.ThemeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalListScreen(
    discoveryViewModel: DiscoveryViewModel,
    authViewModel: AuthViewModel,
    themeViewModel: ThemeViewModel, // <-- AJOUTÉ ICI POUR CORRIGER L'ERREUR
    onAddClick: () -> Unit,
    onItemClick: (Discovery) -> Unit,
    onLogout: () -> Unit
) {
    val discoveries by discoveryViewModel.discoveries.collectAsState()
    val isLoading by discoveryViewModel.isLoading.collectAsState()
    val isDarkMode by themeViewModel.isDarkMode.collectAsState() // Utilisation du themeViewModel

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val filteredList = remember(discoveries, searchQuery) {
        discoveries.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    if (!isSearchActive) {
                        Column {
                            Text("Smart Scanner", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                            Text("Historique de vos analyses", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    } else {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Rechercher...") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                    }
                },
                actions = {
                    // Bouton pour changer le thème (Mode Sombre/Clair)
                    IconButton(onClick = { themeViewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Changer le thème"
                        )
                    }
                    IconButton(onClick = { isSearchActive = !isSearchActive }) {
                        Icon(if (isSearchActive) Icons.Default.Close else Icons.Default.Search, contentDescription = null)
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                containerColor = BrandPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Scanner") }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = BrandPrimary)
                }
                filteredList.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Aucun historique trouvé", color = Color.Gray)
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(filteredList) { discovery ->
                            DiscoveryCard(
                                discovery = discovery,
                                onClick = { onItemClick(discovery) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Déconnexion") },
            text = { Text("Voulez-vous quitter votre session ?") },
            confirmButton = {
                Button(onClick = {
                    authViewModel.signOut()
                    showLogoutDialog = false
                    onLogout()
                }, colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)) {
                    Text("Oui, quitter", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}