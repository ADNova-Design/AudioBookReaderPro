package audiobook.reader.pro.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import audiobook.reader.pro.ui.home.HomeScreen
import audiobook.reader.pro.ui.home.HomeViewModel
import audiobook.reader.pro.ui.player.PlayerScreen
import audiobook.reader.pro.ui.player.PlayerViewModel
import audiobook.reader.pro.ui.reader.ReaderScreen
import audiobook.reader.pro.ui.reader.ReaderViewModel
import audiobook.reader.pro.ui.settings.SettingsScreen
import audiobook.reader.pro.ui.settings.SettingsViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    playerViewModel: PlayerViewModel,
    libraryViewModel: audiobook.reader.pro.ui.library.LibraryViewModel,
    bookDetailsViewModel: audiobook.reader.pro.ui.bookdetails.BookDetailsViewModel,
    addBookViewModel: audiobook.reader.pro.ui.addbook.AddBookViewModel,
    readerViewModel: ReaderViewModel,
    settingsViewModel: SettingsViewModel,
    onAddBookClick: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = homeViewModel,
                onBookClick = { bookId ->
                    navController.navigate(Screen.BookDetails.createRoute(bookId))
                },
                onAddBookClick = onAddBookClick,
                onScanFolderClick = {
                    homeViewModel.scanLocalBooks()
                }
            )
        }

        composable(Screen.Library.route) {
            audiobook.reader.pro.ui.library.LibraryScreen(
                viewModel = libraryViewModel,
                onBookClick = { bookId ->
                    navController.navigate(Screen.BookDetails.createRoute(bookId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.BookDetails.route,
            arguments = listOf(navArgument("bookId") { defaultValue = "" })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            audiobook.reader.pro.ui.bookdetails.BookDetailsScreen(
                bookId = bookId,
                viewModel = bookDetailsViewModel,
                onBack = { navController.popBackStack() },
                onContinueReading = { id ->
                    navController.navigate(Screen.Reader.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.Reader.route,
            arguments = listOf(navArgument("bookId") { defaultValue = "" })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            ReaderScreen(
                bookId = bookId,
                viewModel = readerViewModel,
                onBack = { navController.popBackStack() },
                onPlayClick = { id ->
                    navController.navigate(Screen.Player.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.Player.route,
            arguments = listOf(navArgument("bookId") { defaultValue = "" })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            PlayerScreen(
                bookId = bookId,
                viewModel = playerViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AddBook.route,
            arguments = listOf(navArgument("uri") { defaultValue = "" })
        ) { backStackEntry ->
            val uri = backStackEntry.arguments?.getString("uri") ?: ""
            audiobook.reader.pro.ui.addbook.AddBookScreen(
                uriString = uri,
                viewModel = addBookViewModel,
                onSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}
