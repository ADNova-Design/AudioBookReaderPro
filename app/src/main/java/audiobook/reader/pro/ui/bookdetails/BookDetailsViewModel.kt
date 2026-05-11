package audiobook.reader.pro.ui.bookdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import audiobook.reader.pro.data.model.BookWithProgress
import audiobook.reader.pro.data.repository.BookRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class BookDetailsState {
    object Loading : BookDetailsState()
    data class Success(val bookWithProgress: BookWithProgress) : BookDetailsState()
    data class Error(val message: String) : BookDetailsState()
    object Deleted : BookDetailsState()
}

class BookDetailsViewModel(private val repository: BookRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<BookDetailsState>(BookDetailsState.Loading)
    val uiState: StateFlow<BookDetailsState> = _uiState.asStateFlow()

    fun loadBookDetails(bookId: String) {
        viewModelScope.launch {
            _uiState.value = BookDetailsState.Loading
            repository.allBooksWithProgress.collect { list ->
                val book = list.find { it.book.id == bookId }
                if (book != null) {
                    _uiState.value = BookDetailsState.Success(book)
                } else {
                    _uiState.value = BookDetailsState.Error("Libro no encontrado")
                }
            }
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            repository.deleteBook(bookId)
            _uiState.value = BookDetailsState.Deleted
        }
    }
}
