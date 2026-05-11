package audiobook.reader.pro.data.service

import android.content.Context
import android.os.Environment
import android.util.Log
import java.io.File

class StorageScanner(private val context: Context) {

    /**
     * Scans for PDF and EPUB files in common public directories.
     */
    fun scanForBooks(): List<File> {
        val books = mutableListOf<File>()
        val directoriesToScan = listOf(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        )

        for (dir in directoriesToScan) {
            if (dir.exists() && dir.isDirectory) {
                scanDirectory(dir, books)
            }
        }
        
        return books
    }

    private fun scanDirectory(directory: File, books: MutableList<File>) {
        val files = directory.listFiles() ?: return
        for (file in files) {
            if (file.isDirectory) {
                // Limit depth if needed, but for now we'll do simple recursion
                scanDirectory(file, books)
            } else {
                val extension = file.extension.lowercase()
                if (extension == "pdf" || extension == "epub") {
                    books.add(file)
                }
            }
        }
    }
}
