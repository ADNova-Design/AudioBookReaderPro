package audiobook.reader.pro.ui.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import audiobook.reader.pro.data.model.Bookmark
import audiobook.reader.pro.data.repository.BookRepository
import audiobook.reader.pro.data.service.PdfService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ReaderTheme {
    LIGHT, SEPIA, DARK
}

data class ReaderUiState(
    val bookTitle: String = "",
    val bookContent: String = "",
    val isLoading: Boolean = false,
    val lastCharIndex: Int = 0,
    val fontSize: Int = 18,
    val theme: ReaderTheme = ReaderTheme.SEPIA,
    val bookmarks: List<Bookmark> = emptyList(),
    val isConcentratedMode: Boolean = false
)

class ReaderViewModel(
    private val repository: BookRepository,
    private val pdfService: PdfService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    fun toggleConcentratedMode(enabled: Boolean) {
        _uiState.update { it.copy(isConcentratedMode = enabled) }
    }

    fun loadBook(bookId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val book = repository.getBookById(bookId)
                if (book != null) {
                    val progress = repository.getProgressForBook(bookId).firstOrNull()
                    val content = pdfService.extractTextFromBook(book)
                    
                    // Cargar marcadores de forma reactiva
                    repository.getBookmarksForBook(bookId).collectLatest { bookmarks ->
                        _uiState.update { 
                            it.copy(
                                bookTitle = book.title,
                                bookContent = content,
                                lastCharIndex = progress?.lastCharIndex ?: 0,
                                bookmarks = bookmarks,
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isLoading = false, bookTitle = "Error al cargar") }
            }
        }
    }

    fun saveProgress(bookId: String, charIndex: Int) {
        viewModelScope.launch {
            val content = _uiState.value.bookContent
            if (content.isNotEmpty()) {
                val percentage = (charIndex.toFloat() / content.length).coerceIn(0f, 1f)
                repository.updateProgress(
                    audiobook.reader.pro.data.model.ReadingProgress(
                        bookId = bookId,
                        lastCharIndex = charIndex,
                        completionPercentage = percentage,
                        lastReadTimestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun setFontSize(size: Int) {
        _uiState.update { it.copy(fontSize = size.coerceIn(12, 32)) }
    }

    fun setTheme(theme: ReaderTheme) {
        _uiState.update { it.copy(theme = theme) }
    }

    fun addBookmark(bookId: String, charIndex: Int) {
        viewModelScope.launch {
            val content = _uiState.value.bookContent
            val snippet = if (content.isNotEmpty()) {
                content.substring(charIndex, (charIndex + 40).coerceAtMost(content.length))
                    .replace("\n", " ") + "..."
            } else null

            repository.addBookmark(
                Bookmark(
                    bookId = bookId,
                    charIndex = charIndex,
                    snippet = snippet
                )
            )
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        viewModelScope.launch {
            repository.deleteBookmark(bookmarkId)
        }
    }
}
