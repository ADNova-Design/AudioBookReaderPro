package audiobook.reader.pro.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import audiobook.reader.pro.data.model.Book
import audiobook.reader.pro.data.model.BookWithProgress
import audiobook.reader.pro.data.model.ReadingProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY addedTimestamp DESC")
    fun getAllBooks(): Flow<List<Book>>

    @Transaction
    @Query("SELECT * FROM books ORDER BY addedTimestamp DESC")
    fun getAllBooksWithProgress(): Flow<List<BookWithProgress>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBookById(bookId: String): Book?

    @Query("SELECT * FROM books WHERE filePath = :filePath")
    suspend fun getBookByPath(filePath: String): Book?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)

    // Marcadores
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: audiobook.reader.pro.data.model.Bookmark)

    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId ORDER BY charIndex ASC")
    fun getBookmarksForBook(bookId: String): Flow<List<audiobook.reader.pro.data.model.Bookmark>>

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmark(bookmarkId: String)

    @Query("SELECT * FROM reading_progress WHERE bookId = :bookId")
    fun getProgressForBook(bookId: String): Flow<ReadingProgress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProgress(progress: ReadingProgress)

    @Transaction
    @Query("""
        SELECT books.* FROM books
        INNER JOIN reading_progress ON books.id = reading_progress.bookId
        ORDER BY reading_progress.lastReadTimestamp DESC
    """)
    fun getRecentlyReadBooks(): Flow<List<Book>>

    @Transaction
    @Query("""
        SELECT books.* FROM books
        INNER JOIN reading_progress ON books.id = reading_progress.bookId
        ORDER BY reading_progress.lastReadTimestamp DESC
        LIMIT 1
    """)
    fun getMostRecentBookWithProgress(): Flow<BookWithProgress?>

    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteBook(bookId: String)

    @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%'")
    fun searchBooks(query: String): Flow<List<Book>>

    @Transaction
    @Query("""
        SELECT * FROM books 
        WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%'
        ORDER BY addedTimestamp DESC
    """)
    fun searchBooksWithProgress(query: String): Flow<List<BookWithProgress>>
}
