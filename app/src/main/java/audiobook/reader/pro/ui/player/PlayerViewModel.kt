package audiobook.reader.pro.ui.player

import android.content.ComponentName
import android.content.Context
import android.speech.tts.Voice
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import audiobook.reader.pro.data.model.Book
import audiobook.reader.pro.data.repository.BookRepository
import audiobook.reader.pro.data.service.PdfService
import audiobook.reader.pro.service.audio.PlaybackService
import audiobook.reader.pro.service.audio.TtsPlayer
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Locale

sealed class PlayerState {
    object Loading : PlayerState()
    data class Success(
        val book: Book,
        val content: String,
        val isPlaying: Boolean = false,
        val progress: Float = 0f,
        val textSnippet: String = "",
        val currentWordIndex: Int = 0,
        val currentWordEnd: Int = 0,
        val currentTimeFormatted: String = "00:00",
        val totalTimeFormatted: String = "00:00",
        val availableVoices: List<Voice> = emptyList(),
        val currentVoice: Voice? = null,
        val currentLocale: Locale = Locale.getDefault(),
        val playbackSpeed: Float = 1.0f,
        val pitch: Float = 1.0f,
        val isTtsReady: Boolean = false,
        val sleepTimerMinutes: Int = 0,
        val sleepTimerRemainingSeconds: Int = 0
    ) : PlayerState()
    data class Error(val message: String) : PlayerState()
}

class PlayerViewModel(
    private val repository: BookRepository,
    private val pdfService: PdfService
) : ViewModel() {

    private val _uiState = MutableStateFlow<PlayerState>(PlayerState.Loading)
    val uiState: StateFlow<PlayerState> = _uiState.asStateFlow()

    private var ttsPlayer: TtsPlayer? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val controller: MediaController? get() = if (controllerFuture?.isDone == true) controllerFuture?.get() else null

    private var sleepTimerJob: Job? = null
    
    // Mantenemos el índice de inicio de la sesión de lectura actual para el offset del TTS
    private var sessionStartCharIndex = 0

    fun initTts(context: Context) {
        if (ttsPlayer != null) {
            updateVoicesInState()
            return
        }
        
        ttsPlayer = TtsPlayer(
            context = context,
            onInit = { success ->
                if (success) {
                    updateVoicesInState()
                }
            },
            onProgress = { utteranceId, relativeStart, relativeEnd ->
                updateProgress(relativeStart, relativeEnd)
            }
        )
    }

    private fun updateVoicesInState() {
        val voices = ttsPlayer?.getAvailableVoices() ?: emptyList()
        val defaultVoice = ttsPlayer?.getCurrentVoice()
        val currentState = _uiState.value
        if (currentState is PlayerState.Success) {
            _uiState.value = currentState.copy(
                availableVoices = voices,
                currentVoice = defaultVoice,
                isTtsReady = true
            )
        }
    }

    private fun updateProgress(relativeStartChar: Int, relativeEndChar: Int) {
        val currentState = _uiState.value
        if (currentState is PlayerState.Success) {
            // El TtsPlayer ahora nos envía el progreso relativo al fragmento enviado
            // Pero nosotros lo manejamos de forma absoluta sumando sessionStartCharIndex
            val absoluteStartChar = sessionStartCharIndex + relativeStartChar
            val absoluteEndChar = sessionStartCharIndex + relativeEndChar
            
            val totalLength = currentState.content.length.toFloat()
            if (totalLength > 0) {
                val progress = (absoluteStartChar / totalLength).coerceIn(0f, 1f)
                val snippet = getTextSnippet(currentState.content, absoluteStartChar)
                
                val currentSeconds = (absoluteStartChar / 5 / 2.5f).toInt()
                val totalSeconds = (totalLength / 5 / 2.5f).toInt()
                
                _uiState.value = currentState.copy(
                    progress = progress,
                    textSnippet = snippet,
                    currentWordIndex = absoluteStartChar,
                    currentWordEnd = absoluteEndChar,
                    currentTimeFormatted = formatTime(currentSeconds),
                    totalTimeFormatted = formatTime(totalSeconds)
                )

                // Persistir posición
                viewModelScope.launch {
                    repository.updateProgress(
                        audiobook.reader.pro.data.model.ReadingProgress(
                            bookId = currentState.book.id,
                            lastCharIndex = absoluteStartChar,
                            completionPercentage = progress,
                            lastReadTimestamp = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    private fun formatTime(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) String.format("%02d:%02d:%02d", h, m, s) 
               else String.format("%02d:%02d", m, s)
    }

    fun initializeController(context: Context) {
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
    }

    fun loadBook(bookId: String) {
        viewModelScope.launch {
            _uiState.value = PlayerState.Loading
            
            val book = if (bookId.isEmpty()) {
                // Si no hay ID, buscamos el libro más reciente en la DB
                repository.getMostRecentBookWithProgress().firstOrNull()?.book
            } else {
                repository.getBookById(bookId)
            }

            if (book != null) {
                val savedProgress = repository.getProgressForBook(book.id).firstOrNull()
                val charIndex = savedProgress?.lastCharIndex ?: 0
                val progressValue = savedProgress?.completionPercentage ?: 0f

                val content = pdfService.extractTextFromBook(book)
                val snippet = getTextSnippet(content, charIndex)
                
                val totalSeconds = (content.length / 5 / 2.5f).toInt()
                val currentSeconds = (charIndex / 5 / 2.5f).toInt()

                _uiState.value = PlayerState.Success(
                    book = book,
                    content = content,
                    textSnippet = snippet,
                    currentWordIndex = charIndex,
                    currentWordEnd = charIndex,
                    progress = progressValue,
                    currentTimeFormatted = formatTime(currentSeconds),
                    totalTimeFormatted = formatTime(totalSeconds)
                )
                
                if (ttsPlayer != null) {
                    updateVoicesInState()
                }
            } else {
                _uiState.value = PlayerState.Error("No hay libros recientes para reproducir. ¡Agrega uno a tu biblioteca!")
            }
        }
    }

    private fun getTextSnippet(content: String, currentIdx: Int): String {
        if (content.isEmpty()) return "Sin contenido"
        val startIndex = (currentIdx - 50).coerceIn(0, content.length - 1)
        val endIndex = (startIndex + 400).coerceAtMost(content.length)
        return content.substring(startIndex, endIndex)
    }

    fun togglePlayback() {
        val currentState = _uiState.value
        if (currentState is PlayerState.Success) {
            val isPlaying = !currentState.isPlaying
            _uiState.value = currentState.copy(isPlaying = isPlaying)
            
            if (isPlaying) {
                // Sincronizamos el inicio de la sesión con la posición visual actual
                sessionStartCharIndex = currentState.currentWordIndex
                val remainingText = currentState.content.substring(sessionStartCharIndex)
                ttsPlayer?.speak(remainingText, "book_speech")
                controller?.play()
            } else {
                ttsPlayer?.stop()
                controller?.pause()
            }
        }
    }

    fun seekRelative(seconds: Int) {
        val currentState = _uiState.value
        if (currentState is PlayerState.Success) {
            // Estimación: 150 palabras por minuto = 2.5 palabras por segundo.
            // Promedio de 5 caracteres por palabra = 12.5 caracteres por segundo.
            val charOffset = (seconds * 12.5f).toInt()
            val newIndex = (currentState.currentWordIndex + charOffset).coerceIn(0, currentState.content.length - 1)
            
            _uiState.value = currentState.copy(
                currentWordIndex = newIndex,
                currentWordEnd = newIndex,
                isPlaying = false // Detener para reiniciar el TTS en la nueva posición
            )
            
            ttsPlayer?.stop()
            // Si estaba sonando, reanudamos automáticamente en la nueva posición
            if (currentState.isPlaying) {
                togglePlayback()
            }
        }
    }

    fun setVoice(voice: Voice) {
        ttsPlayer?.setVoice(voice)
        val currentState = _uiState.value
        if (currentState is PlayerState.Success) {
            _uiState.value = currentState.copy(currentVoice = voice)
        }
    }

    fun setSpeed(speed: Float) {
        ttsPlayer?.setSpeechRate(speed)
        val currentState = _uiState.value
        if (currentState is PlayerState.Success) {
            _uiState.value = currentState.copy(playbackSpeed = speed)
        }
    }

    fun setPitch(pitch: Float) {
        ttsPlayer?.setPitch(pitch)
        val currentState = _uiState.value
        if (currentState is PlayerState.Success) {
            _uiState.value = currentState.copy(pitch = pitch)
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        val currentState = _uiState.value
        if (currentState is PlayerState.Success) {
            _uiState.value = currentState.copy(
                sleepTimerMinutes = minutes,
                sleepTimerRemainingSeconds = minutes * 60
            )

            if (minutes > 0) {
                sleepTimerJob = viewModelScope.launch {
                    var remaining = minutes * 60
                    while (remaining > 0) {
                        delay(1000)
                        remaining--
                        val state = _uiState.value
                        if (state is PlayerState.Success) {
                            _uiState.value = state.copy(sleepTimerRemainingSeconds = remaining)
                        }
                    }
                    if (isPlaying()) togglePlayback()
                    _uiState.value = (_uiState.value as? PlayerState.Success)?.copy(
                        sleepTimerMinutes = 0,
                        sleepTimerRemainingSeconds = 0
                    ) ?: _uiState.value
                }
            }
        }
    }

    private fun isPlaying(): Boolean {
        return (_uiState.value as? PlayerState.Success)?.isPlaying ?: false
    }

    override fun onCleared() {
        super.onCleared()
        ttsPlayer?.release()
        sleepTimerJob?.cancel()
    }
}
