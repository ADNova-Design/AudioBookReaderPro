package audiobook.reader.pro.data.repository

import audiobook.reader.pro.data.db.BookDao
import audiobook.reader.pro.data.model.Book
import audiobook.reader.pro.data.model.BookWithProgress
import audiobook.reader.pro.data.model.Bookmark
import audiobook.reader.pro.data.model.ReadingProgress
import kotlinx.coroutines.flow.Flow

class BookRepository(private val bookDao: BookDao) {
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()
    val allBooksWithProgress: Flow<List<BookWithProgress>> = bookDao.getAllBooksWithProgress()
    val recentlyReadBooks: Flow<List<Book>> = bookDao.getRecentlyReadBooks()

    fun getMostRecentBookWithProgress(): Flow<BookWithProgress?> {
        return bookDao.getMostRecentBookWithProgress()
    }

    suspend fun insertBook(book: Book) {
        bookDao.insertBook(book)
    }

    suspend fun getBookById(id: String): Book? {
        return bookDao.getBookById(id)
    }

    suspend fun getBookByPath(path: String): Book? {
        return bookDao.getBookByPath(path)
    }

    fun getProgressForBook(bookId: String): Flow<ReadingProgress?> {
        return bookDao.getProgressForBook(bookId)
    }

    suspend fun updateProgress(progress: ReadingProgress) {
        bookDao.updateProgress(progress)
    }

    suspend fun deleteBook(bookId: String) {
        bookDao.deleteBook(bookId)
    }

    fun searchBooks(query: String): Flow<List<Book>> {
        return bookDao.searchBooks(query)
    }

    fun searchBooksWithProgress(query: String): Flow<List<BookWithProgress>> {
        return bookDao.searchBooksWithProgress(query)
    }

    // Marcadores
    suspend fun addBookmark(bookmark: Bookmark) {
        bookDao.insertBookmark(bookmark)
    }

    fun getBookmarksForBook(bookId: String): Flow<List<Bookmark>> {
        return bookDao.getBookmarksForBook(bookId)
    }

    suspend fun deleteBookmark(bookmarkId: String) {
        bookDao.deleteBookmark(bookmarkId)
    }
}
