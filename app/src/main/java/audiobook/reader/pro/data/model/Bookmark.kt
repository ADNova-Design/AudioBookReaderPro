package audiobook.reader.pro.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Bookmark(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val bookId: String,
    val charIndex: Int,
    val snippet: String? = null,
    val note: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
