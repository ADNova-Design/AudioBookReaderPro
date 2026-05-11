package audiobook.reader.pro.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import audiobook.reader.pro.data.model.BookWithProgress
import audiobook.reader.pro.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class LibraryUiState(
    val searchQuery: String = "",
    val categorizedBooks: Map<String, List<BookWithProgress>> = emptyMap(),
    val isLoading: Boolean = true
)

class LibraryViewModel(private val repository: BookRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val uiState: StateFlow<LibraryUiState> = _searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                repository.allBooksWithProgress
            } else {
                repository.searchBooksWithProgress(query)
            }
        }
        .combine(_searchQuery) { books, query ->
            LibraryUiState(
                searchQuery = query,
                categorizedBooks = categorizeBooks(books),
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LibraryUiState()
        )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    private fun categorizeBooks(books: List<BookWithProgress>): Map<String, List<BookWithProgress>> {
        val inProgress = mutableListOf<BookWithProgress>()
        val completed = mutableListOf<BookWithProgress>()
        val notStarted = mutableListOf<BookWithProgress>()

        books.forEach { bookWithProgress ->
            val progress = bookWithProgress.progress
            when {
                progress == null || progress.completionPercentage == 0f -> notStarted.add(bookWithProgress)
                progress.completionPercentage >= 1f -> completed.add(bookWithProgress)
                else -> inProgress.add(bookWithProgress)
            }
        }

        return buildMap {
            if (inProgress.isNotEmpty()) put("En curso", inProgress)
            if (notStarted.isNotEmpty()) put("Sin empezar", notStarted)
            if (completed.isNotEmpty()) put("Completados", completed)
        }
    }
}
