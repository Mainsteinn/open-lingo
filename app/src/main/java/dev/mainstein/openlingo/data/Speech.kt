package dev.mainstein.openlingo.data

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Offline pronunciation through the device's own text-to-speech engine. */
class Speech(ctx: Context) {
    private var ready = false
    private val tts: TextToSpeech = TextToSpeech(ctx.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, accent: String, rate: Float, queue: Boolean = false) {
        if (!ready || text.isBlank()) return
        tts.language = if (accent == "UK") Locale.UK else Locale.US
        tts.setSpeechRate(rate)
        tts.speak(text, if (queue) TextToSpeech.QUEUE_ADD else TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun stop() { if (ready) tts.stop() }
    fun shutdown() = tts.shutdown()
}
