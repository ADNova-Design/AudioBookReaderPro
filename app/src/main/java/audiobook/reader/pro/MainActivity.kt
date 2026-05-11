package audiobook.reader.pro

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import audiobook.reader.pro.data.db.AppDatabase
import audiobook.reader.pro.data.repository.BookRepository
import audiobook.reader.pro.data.service.PdfService
import androidx.activity.result.contract.ActivityResultContracts
import audiobook.reader.pro.ui.home.HomeScreen
import audiobook.reader.pro.ui.home.HomeViewModel
import audiobook.reader.pro.ui.navigation.NavGraph
import audiobook.reader.pro.ui.navigation.Screen
import audiobook.reader.pro.ui.player.PlayerScreen
import audiobook.reader.pro.ui.player.PlayerViewModel
import audiobook.reader.pro.ui.reader.ReaderViewModel
import audiobook.reader.pro.ui.settings.SettingsViewModel
import audiobook.reader.pro.ui.theme.AudioBookReaderProTheme
import audiobook.reader.pro.ui.icons.AbIcons

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Manual DI for MVP
        val database = AppDatabase.getDatabase(this)
        val repository = BookRepository(database.bookDao())
        val pdfService = PdfService(this)
        val storageScanner = audiobook.reader.pro.data.service.StorageScanner(this)

        val homeViewModel = HomeViewModel(repository, pdfService, storageScanner)
        val playerViewModel = PlayerViewModel(repository, pdfService)
        val libraryViewModel = audiobook.reader.pro.ui.library.LibraryViewModel(repository)
        val bookDetailsViewModel = audiobook.reader.pro.ui.bookdetails.BookDetailsViewModel(repository)
        val addBookViewModel = audiobook.reader.pro.ui.addbook.AddBookViewModel(repository, pdfService)
        val readerViewModel = ReaderViewModel(repository, pdfService)
        val settingsViewModel = SettingsViewModel()

        enableEdgeToEdge()
        setContent {
            AudioBookReaderProTheme {
                val context = LocalContext.current
                val navController = rememberNavController()

                // Permission handling
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions(),
                    onResult = { permissions ->
                        val granted = permissions.entries.all { it.value }
                        if (granted) {
                            homeViewModel.scanLocalBooks()
                        }
                    }
                )

                LaunchedEffect(Unit) {
                    val permissions = mutableListOf<String>()
                    permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                    
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    
                    permissionLauncher.launch(permissions.toTypedArray())
                }

                val filePickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument(),
                    onResult = { uri ->
                        uri?.let { 
                            navController.navigate(Screen.AddBook.createRoute(it.toString()))
                        }
                    }
                )

                val navItems = listOf(
                    NavigationItem("Home", Screen.Home.route, AbIcons.Home),
                    NavigationItem("Biblioteca", Screen.Library.route, AbIcons.Books),
                    NavigationItem("Reproductor", Screen.Player.route, AbIcons.MusicNote),
                    NavigationItem("Ajustes", Screen.Settings.route, AbIcons.Settings)
                )

                Scaffold(
                    bottomBar = {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        val readerState by readerViewModel.uiState.collectAsState()
                        
                        val showBottomBar = (navItems.any { it.route == currentDestination?.route } || 
                                           currentDestination?.route?.startsWith("player") == true ||
                                           currentDestination?.route?.startsWith("reader") == true) &&
                                           !readerState.isConcentratedMode

                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                modifier = Modifier
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0f),
                                                Color.Black.copy(alpha = 0.8f)
                                            )
                                        )
                                    )
                                    .windowInsetsPadding(WindowInsets.navigationBars),
                                tonalElevation = 0.dp
                            ) {
                                navItems.forEach { item ->
                                    val isSelected = currentDestination?.hierarchy?.any { 
                                        it.route == item.route || (item.route == Screen.Player.route && it.route?.startsWith("player") == true)
                                    } == true
                                    
                                    NavigationBarItem(
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) },
                                        selected = isSelected,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedTextColor = Color.White.copy(alpha = 0.6f),
                                            indicatorColor = Color.Transparent
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavGraph(
                            navController = navController,
                            homeViewModel = homeViewModel,
                            playerViewModel = playerViewModel,
                            libraryViewModel = libraryViewModel,
                            bookDetailsViewModel = bookDetailsViewModel,
                            addBookViewModel = addBookViewModel,
                            readerViewModel = readerViewModel,
                            settingsViewModel = settingsViewModel,
                            onAddBookClick = {
                                filePickerLauncher.launch(arrayOf("application/pdf", "application/epub+zip"))
                            }
                        )
                    }
                }
            }
        }
    }
}

data class NavigationItem(val label: String, val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
