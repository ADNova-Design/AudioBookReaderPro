package audiobook.reader.pro.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "books")
data class Book(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val author: String,
    val coverPath: String? = null,
    val filePath: String,
    val format: String, // PDF, EPUB
    val totalPages: Int = 0,
    val totalChapters: Int = 0,
    val durationEstimatedMinutes: Int = 0,
    val addedTimestamp: Long = System.currentTimeMillis()
)
