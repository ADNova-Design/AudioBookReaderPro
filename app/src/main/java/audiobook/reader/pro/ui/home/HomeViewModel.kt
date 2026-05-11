package audiobook.reader.pro.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import audiobook.reader.pro.data.model.Book
import audiobook.reader.pro.data.model.BookWithProgress
import audiobook.reader.pro.data.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import android.net.Uri
import audiobook.reader.pro.data.service.PdfService
import audiobook.reader.pro.data.service.StorageScanner
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class HomeViewModel(
    private val repository: BookRepository,
    private val pdfService: PdfService,
    private val storageScanner: StorageScanner
) : ViewModel() {

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    init {
        // Automatically scan for books on initialization
        scanLocalBooks()
    }

    val allBooks: StateFlow<List<Book>> = repository.allBooks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recentlyReadBooks: StateFlow<List<Book>> = repository.recentlyReadBooks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val mostRecentBookWithProgress: StateFlow<BookWithProgress?> = repository.getMostRecentBookWithProgress()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val greeting: StateFlow<String> = recentlyReadBooks.map { books ->
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 6..11 -> "Buenos días"
            in 12..19 -> "Buenas tardes"
            else -> "Buenas noches"
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Hola"
    )

    fun scanLocalBooks() {
        viewModelScope.launch {
            if (_isScanning.value) return@launch
            _isScanning.value = true
            try {
                val foundFiles = storageScanner.scanForBooks()
                for (file in foundFiles) {
                    val existing = repository.getBookByPath(file.absolutePath)
                    if (existing == null) {
                        val title = file.nameWithoutExtension.replace("_", " ")
                        val format = file.extension.uppercase()
                        
                        val pageCount = if (format == "PDF") pdfService.getPageCount(file.absolutePath) else 0
                        
                        val newBook = Book(
                            title = title,
                            author = "Local Storage",
                            filePath = file.absolutePath,
                            format = format,
                            totalPages = pageCount
                        )
                        repository.insertBook(newBook)
                        
                        if (format == "PDF") {
                            val coverPath = pdfService.extractCover(file.absolutePath, newBook.id)
                            if (coverPath != null) {
                                repository.insertBook(newBook.copy(coverPath = coverPath))
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun importBook(uri: Uri, context: android.content.Context) {
        viewModelScope.launch {
            try {
                val fileName = "book_${System.currentTimeMillis()}.pdf"
                val destFile = File(context.filesDir, fileName)

                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }

                val title = destFile.nameWithoutExtension.replace("_", " ")
                val pageCount = pdfService.getPageCount(destFile.absolutePath)

                val newBook = Book(
                    title = title,
                    author = "Desconocido",
                    filePath = destFile.absolutePath,
                    format = "PDF",
                    totalPages = pageCount
                )

                repository.insertBook(newBook)

                val coverPath = pdfService.extractCover(destFile.absolutePath, newBook.id)
                if (coverPath != null) {
                    repository.insertBook(newBook.copy(coverPath = coverPath))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addBook(book: Book) {
        viewModelScope.launch {
            repository.insertBook(book)
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            repository.deleteBook(bookId)
        }
    }
}
