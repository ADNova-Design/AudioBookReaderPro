package audiobook.reader.pro.service.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

class TtsPlayer(
    context: Context,
    private val onInit: (Boolean) -> Unit,
    private val onProgress: (String, Int, Int) -> Unit = { _, _, _ -> }
) : UtteranceProgressListener() {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var currentTextQueue: List<String> = emptyList()
    private var currentQueueIndex = 0
    private var globalOffset = 0

    init {
        Log.d("TtsPlayer", "Iniciando motor TTS...")
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
                isInitialized = true
                tts?.setOnUtteranceProgressListener(this)
                onInit(true)
            } else {
                onInit(false)
            }
        }
    }

    fun speak(text: String, utteranceId: String) {
        if (!isInitialized) return

        // Dividir el texto en fragmentos manejables (Android tiene límites de ~4000 chars)
        val cleanText = cleanTextForSpeech(text)
        if (cleanText.isBlank()) return

        // Dividir por párrafos o puntos para que la lectura sea natural
        currentTextQueue = cleanText.split(Regex("(?<=[.!?])\\s+"))
            .filter { it.isNotBlank() }
        
        currentQueueIndex = 0
        globalOffset = 0
        
        playNextInQueue()
    }

    private fun playNextInQueue() {
        if (currentQueueIndex < currentTextQueue.size) {
            val chunk = currentTextQueue[currentQueueIndex]
            val params = android.os.Bundle()
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "chunk_$currentQueueIndex")
            
            Log.d("TtsPlayer", "Leyendo fragmento $currentQueueIndex/${currentTextQueue.size}")
            tts?.speak(chunk, TextToSpeech.QUEUE_FLUSH, params, "chunk_$currentQueueIndex")
        } else {
            Log.d("TtsPlayer", "Fin de la cola de lectura")
        }
    }

    private fun cleanTextForSpeech(input: String): String {
        return input
            .replace(Regex("\\[image:.*?\\]", RegexOption.IGNORE_CASE), "")
            .replace(Regex("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun stop() {
        tts?.stop()
        currentTextQueue = emptyList()
    }

    fun setSpeechRate(rate: Float) { tts?.setSpeechRate(rate) }
    fun setPitch(pitch: Float) { tts?.setPitch(pitch) }
    fun getAvailableVoices(): List<android.speech.tts.Voice> = tts?.voices?.toList() ?: emptyList()
    fun setVoice(voice: android.speech.tts.Voice) { tts?.voice = voice }
    fun getCurrentVoice(): android.speech.tts.Voice? = tts?.voice
    fun setLanguage(locale: Locale) { tts?.language = locale }

    fun release() {
        tts?.stop()
        tts?.shutdown()
    }

    override fun onStart(utteranceId: String?) {
        Log.d("TtsPlayer", "Iniciando chunk: $utteranceId")
    }

    override fun onDone(utteranceId: String?) {
        // Al terminar un fragmento, sumar su longitud al offset global y pasar al siguiente
        if (currentQueueIndex < currentTextQueue.size) {
            globalOffset += currentTextQueue[currentQueueIndex].length + 1 // +1 por el espacio del split
            currentQueueIndex++
            playNextInQueue()
        }
    }

    override fun onError(utteranceId: String?) {
        Log.e("TtsPlayer", "Error en chunk: $utteranceId. Intentando siguiente...")
        currentQueueIndex++
        playNextInQueue()
    }

    override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
        // Enviar progreso sumando el offset global del libro
        utteranceId?.let { onProgress(it, globalOffset + start, globalOffset + end) }
    }
}
