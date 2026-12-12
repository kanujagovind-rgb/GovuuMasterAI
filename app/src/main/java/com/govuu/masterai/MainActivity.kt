
package com.govuu.masterai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import java.util.Locale

data class ChatMessage(val text: String, val user: Boolean)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var recognizer: SpeechRecognizer? = null
    private val messages = mutableStateListOf<ChatMessage>()
    private var listening by mutableStateOf(false)
    private var language by mutableStateOf("hi-IN")
    private var specialist by mutableStateOf("JARVIS")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        messages.add(
            ChatMessage(
                "Namaste Govind! Main JARVIS hoon. Aaj kya kaam karna hai?",
                false
            )
        )

        setContent {
            JarvisScreen()
        }
    }

    @Composable
    private fun JarvisScreen() {
        var input by remember { mutableStateOf("") }
        val navy = Color(0xFF07111F)
        val cyan = Color(0xFF00D9FF)

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) startListening()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(navy)
                .padding(14.dp)
        ) {
            Text(
                "GOVUU MASTER AI",
                color = cyan,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "PERSONAL AI COMMAND CENTER",
                color = Color.LightGray,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF10253B), RoundedCornerShape(18.dp))
                    .padding(15.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(90.dp),
                        shape = CircleShape,
                        color = Color(0xFF075078),
                        onClick = {
                            if (ContextCompat.checkSelfPermission(
                                    this@MainActivity,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                startListening()
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🎙", fontSize = 38.sp)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        if (listening) "LISTENING..." else "TAP TO SPEAK",
                        color = cyan,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        specialist,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            Text("AI SPECIALISTS", color = cyan, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf("JARVIS", "SPORT", "ANALYSIS", "COMMENT", "HOOK").forEach {
                    FilterChip(
                        selected = specialist == it,
                        onClick = { specialist = it },
                        label = { Text(it, fontSize = 9.sp) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text("LANGUAGE", color = cyan, fontSize = 12.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("hi-IN" to "Hindi", "gu-IN" to "Gujarati", "en-IN" to "English")
                    .forEach { (code, name) ->
                        FilterChip(
                            selected = language == code,
                            onClick = { language = code },
                            label = { Text(name) }
                        )
                    }
            }

            Spacer(Modifier.height(12.dp))

            Text("CHAT WITH JARVIS", color = cyan, fontWeight = FontWeight.Bold)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(messages) { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (message.user)
                            Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (message.user)
                                Color(0xFF075078) else Color(0xFF17283B),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                message.text,
                                color = Color.White,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Message JARVIS...") },
                    singleLine = true,
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (input.isNotBlank()) {
                                sendMessage(input)
                                input = ""
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = cyan,
                        unfocusedBorderColor = Color.Gray
                    )
                )

                Button(
                    onClick = {
                        if (input.isNotBlank()) {
                            sendMessage(input)
                            input = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF007FA8)
                    )
                ) {
                    Text("SEND")
                }
            }
        }
    }

    private fun sendMessage(text: String) {
        messages.add(ChatMessage(text, true))
        val reply = generateReply(text)
        messages.add(ChatMessage(reply, false))
        speak(reply)
    }

    private fun generateReply(text: String): String {
        val cmd = text.lowercase(Locale.ROOT)

        if (cmd.contains("hello") || cmd.contains("namaste") ||
            cmd.contains("kem cho")) {
            return "Namaste Govind! Main JARVIS hoon. Batao kya madad karun?"
        }

        if (cmd.contains("youtube") || cmd.contains("instagram")) {
            return "Main $specialist mode mein hoon. Social media analysis feature abhi development mein hai."
        }

        return when (specialist) {
            "SPORT" -> "SPORT: Social media management module abhi development mein hai."
            "ANALYSIS" -> "ANALYSIS: Real account data connect hone ke baad detailed analysis milega."
            "COMMENT" -> "COMMENT: Comments management module abhi development mein hai."
            "HOOK" -> "HOOK: Content hooks aur viral ideas module abhi development mein hai."
            else -> "Main tumhari baat samajhne ki koshish kar raha hoon. Real AI brain agle development phase mein connect hoga."
        }
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Voice recognition available nahi hai.")
            return
        }

        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)

        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                listening = true
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                listening = false
            }

            override fun onError(error: Int) {
                listening = false
                speak("Dobara bolkar dekho bhai.")
            }

            override fun onResults(results: Bundle?) {
                listening = false
                val result = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )?.firstOrNull()

                if (!result.isNullOrBlank()) sendMessage(result)
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
        }

        recognizer?.startListening(intent)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    private fun speak(text: String) {
        if (::tts.isInitialized) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "govuu")
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
