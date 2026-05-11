package audiobook.reader.pro.ui.addbook

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import audiobook.reader.pro.data.model.Book
import audiobook.reader.pro.data.repository.BookRepository
import audiobook.reader.pro.data.service.PdfService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

sealed class AddBookState {
    object Idle : AddBookState()
    data class Processing(val progress: Float) : AddBookState()
    data class Preview(
        val uri: Uri,
        val title: String,
        val author: String,
        val pageCount: Int,
        val coverPath: String?
    ) : AddBookState()
    object Success : AddBookState()
    data class Error(val message: String) : AddBookState()
}

class AddBookViewModel(
    private val repository: BookRepository,
    private val pdfService: PdfService
) : ViewModel() {

    private val _uiState = MutableStateFlow<AddBookState>(AddBookState.Idle)
    val uiState: StateFlow<AddBookState> = _uiState.asStateFlow()

    fun preparePreview(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = AddBookState.Processing(0.1f)
            
            try {
                // Copy to temp file to process
                val tempFile = File(context.cacheDir, "temp_import.pdf")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                
                _uiState.value = AddBookState.Processing(0.4f)
                
                val bookId = UUID.randomUUID().toString()
                val pageCount = pdfService.getPageCount(tempFile.absolutePath)
                val coverPath = pdfService.extractCover(tempFile.absolutePath, bookId)
                
                // Try to get title from filename as fallback
                val fileName = uri.path?.substringAfterLast("/")?.substringBeforeLast(".") ?: "Nuevo Libro"
                
                _uiState.value = AddBookState.Preview(
                    uri = uri,
                    title = fileName,
                    author = "Desconocido",
                    pageCount = pageCount,
                    coverPath = coverPath
                )
            } catch (e: Exception) {
                _uiState.value = AddBookState.Error("Error al procesar el archivo: ${e.message}")
            }
        }
    }

    fun importBook(context: Context, preview: AddBookState.Preview, finalTitle: String, finalAuthor: String) {
        viewModelScope.launch {
            _uiState.value = AddBookState.Processing(0.8f)
            
            try {
                val bookId = UUID.randomUUID().toString()
                val fileName = "book_${bookId}.pdf"
                val destFile = File(context.filesDir, fileName)
                
                context.contentResolver.openInputStream(preview.uri)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                
                val book = Book(
                    id = bookId,
                    title = finalTitle,
                    author = finalAuthor,
                    filePath = destFile.absolutePath,
                    coverPath = preview.coverPath,
                    format = "PDF", // Default for manual import for now
                    totalPages = preview.pageCount
                )
                
                repository.insertBook(book)
                _uiState.value = AddBookState.Success
            } catch (e: Exception) {
                _uiState.value = AddBookState.Error("Error al importar: ${e.message}")
            }
        }
    }
}
