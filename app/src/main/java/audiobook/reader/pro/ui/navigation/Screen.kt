package audiobook.reader.pro.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Library : Screen("library")
    object Player : Screen("player/{bookId}") {
        fun createRoute(bookId: String) = "player/$bookId"
    }
    object Settings : Screen("settings")
    object Reader : Screen("reader/{bookId}") {
        fun createRoute(bookId: String) = "reader/$bookId"
    }
    object BookDetails : Screen("book_details/{bookId}") {
        fun createRoute(bookId: String) = "book_details/$bookId"
    }
    object AddBook : Screen("add_book/{uri}") {
        fun createRoute(uri: String) = "add_book/${android.net.Uri.encode(uri)}"
    }
    object Statistics : Screen("statistics")
}
