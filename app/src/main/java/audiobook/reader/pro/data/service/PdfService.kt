package audiobook.reader.pro.data.service

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import audiobook.reader.pro.data.model.Book
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.rendering.PDFRenderer
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

class PdfService(private val context: Context) {

    init {
        PDFBoxResourceLoader.init(context)
    }

    // ─────────────────────────────────────────────────────────────────
    // Extracción de texto — punto de entrada principal
    // ─────────────────────────────────────────────────────────────────

    suspend fun extractTextFromBook(book: Book): String = withContext(Dispatchers.IO) {
        return@withContext when (book.format.uppercase()) {
            "EPUB" -> extractEpubText(book.filePath)
            else   -> extractText(book.filePath)
        }
    }

    /** Extrae texto de un PDF dado su ruta en disco */
    suspend fun extractText(filePath: String): String = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) return@withContext ""
        try {
            PDDocument.load(file).use { doc ->
                PDFTextStripper().getText(doc)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    /** Extrae texto de un PDF dado su URI de contenido (SAF / picker) */
    suspend fun extractTextFromUri(uri: Uri): String = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                PDDocument.load(input).use { doc ->
                    PDFTextStripper().getText(doc)
                }
            } ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // EPUB básico: descomprime el ZIP y extrae texto de los HTML
    // ─────────────────────────────────────────────────────────────────

    suspend fun extractEpubText(filePath: String): String = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) return@withContext ""
        val sb = StringBuilder()
        try {
            ZipInputStream(FileInputStream(file)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val name = entry.name.lowercase()
                    if (!entry.isDirectory && (name.endsWith(".html") || name.endsWith(".htm") || name.endsWith(".xhtml"))) {
                        val raw = zip.readBytes().toString(Charsets.UTF_8)
                        // Eliminar etiquetas HTML
                        val plain = raw
                            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), "")
                            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), "")
                            .replace(Regex("<[^>]+>"), " ")
                            .replace(Regex("&nbsp;"), " ")
                            .replace(Regex("&amp;"), "&")
                            .replace(Regex("&lt;"), "<")
                            .replace(Regex("&gt;"), ">")
                            .replace(Regex("\\s{2,}"), " ")
                            .trim()
                        if (plain.isNotEmpty()) {
                            sb.append(plain)
                            sb.append("\n\n")
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        sb.toString().trim()
    }

    // ─────────────────────────────────────────────────────────────────
    // Conteo de páginas
    // ─────────────────────────────────────────────────────────────────

    suspend fun getPageCount(filePath: String): Int = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) return@withContext 0
        try {
            PDDocument.load(file).use { doc -> doc.numberOfPages }
        } catch (e: Exception) {
            0
        }
    }

    suspend fun getPageCountFromUri(uri: Uri): Int = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                PDDocument.load(input).use { doc -> doc.numberOfPages }
            } ?: 0
        } catch (e: Exception) {
            0
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Extracción de portada (thumbnail de la primera página)
    // ─────────────────────────────────────────────────────────────────

    suspend fun extractCover(filePath: String, bookId: String): String? = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists()) return@withContext null
        try {
            PDDocument.load(file).use { doc ->
                if (doc.numberOfPages > 0) {
                    val bitmap = PDFRenderer(doc).renderImage(0, 1.5f)
                    saveCoverBitmap(bitmap, bookId)
                } else null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun extractCoverFromUri(uri: Uri, bookId: String): String? = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                PDDocument.load(input).use { doc ->
                    if (doc.numberOfPages > 0) {
                        val bitmap = PDFRenderer(doc).renderImage(0, 1.5f)
                        saveCoverBitmap(bitmap, bookId)
                    } else null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun saveCoverBitmap(bitmap: android.graphics.Bitmap, bookId: String): String {
        val coversDir = File(context.filesDir, "covers").also { it.mkdirs() }
        val coverFile = File(coversDir, "$bookId.png")
        FileOutputStream(coverFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 85, out)
        }
        return coverFile.absolutePath
    }
}
