package audiobook.reader.pro.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "reading_progress",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ReadingProgress(
    @PrimaryKey val bookId: String,
    val currentChapter: Int = 0,
    val currentPage: Int = 0,
    val lastCharIndex: Int = 0,
    val lastReadTimestamp: Long = System.currentTimeMillis(),
    val completionPercentage: Float = 0f
)

/**
 * POJO to hold Book with its ReadingProgress using Room @Relation
 */
data class BookWithProgress(
    @Embedded val book: Book,
    @Relation(
        parentColumn = "id",
        entityColumn = "bookId"
    )
    val progress: ReadingProgress?
)
