package dev.mainstein.openlingo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.mainstein.openlingo.data.Speech
import dev.mainstein.openlingo.data.Store
import dev.mainstein.openlingo.ui.App

class MainActivity : ComponentActivity() {
    private lateinit var speech: Speech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = Store(this)
        speech = Speech(this)
        setContent { App(store, speech) }
    }

    override fun onDestroy() {
        speech.shutdown()
        super.onDestroy()
    }
}
