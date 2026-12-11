package dev.mainstein.openlingo.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** Offline pronunciation through the device's own text-to-speech engine. */
class Speech(ctx: Context) {
    @Volatile private var ready = false
    /** True while anything is being spoken, so play/stop buttons can follow the real state. */
    var speaking by mutableStateOf(false)
        private set
    private lateinit var tts: TextToSpeech

    init { tts = TextToSpeech(ctx.applicationContext) { status -> onInit(status) } }

    private fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) { speaking = true }
            override fun onDone(id: String?) { speaking = tts.isSpeaking }
            @Deprecated("Deprecated in Java") override fun onError(id: String?) { speaking = false }
            override fun onStop(id: String?, interrupted: Boolean) { speaking = false }
        })
    }

    fun speak(text: String, accent: String, rate: Float, queue: Boolean = false) {
        if (!ready || text.isBlank()) return
        tts.language = if (accent == "UK") Locale.UK else Locale.US
        tts.setSpeechRate(rate)
        tts.speak(text, if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun stop() { if (ready) tts.stop(); speaking = false }
    fun shutdown() = tts.shutdown()
}
