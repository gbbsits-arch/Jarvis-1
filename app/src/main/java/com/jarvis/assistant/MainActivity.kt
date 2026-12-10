
package com.jarvis.assistant

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.speech.RecognizerIntent
import android.content.Intent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private lateinit var speechRecognizer: SpeechRecognizer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)

        status = TextView(this)
        status.text = "JARVIS ONLINE"
        status.textSize = 26f
        status.gravity = Gravity.CENTER

        val button = Button(this)
        button.text = "TALK TO JARVIS"

        layout.addView(status)
        layout.addView(button)

        setContentView(layout)

        speechRecognizer =
            SpeechRecognizer.createSpeechRecognizer(this)

        button.setOnClickListener {
            listen()
        }
    }

    private fun listen() {
        status.text = "Listening..."

        val intent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        )

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )

        speechRecognizer.setRecognitionListener(
            object : RecognitionListener {
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    val command = matches?.firstOrNull()
                        ?: "I didn't understand."

                    respond(command)
                }

                override fun onError(error: Int) {
                    status.text = "Try again"
                }

                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            }
        )

        speechRecognizer.startListening(intent)
    }

    private fun respond(command: String) {
        val reply = when {
            command.contains("hello", true) ->
                "Hello sir. JARVIS is online."

            command.contains("your name", true) ->
                "I am JARVIS, your personal assistant."

            command.contains("time", true) ->
                "The current time is ${
                    java.text.SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                    ).format(java.util.Date())
                }"

            else ->
                "I heard you say $command. My intelligence module is coming soon."
        }

        status.text = reply
        tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        if (::speechRecognizer.isInitialized) speechRecognizer.destroy()
        super.onDestroy()
    }
}
