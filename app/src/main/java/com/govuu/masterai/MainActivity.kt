package com.govuu.masterai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var recognizer: SpeechRecognizer? = null
    private var flashOn = false
    private var lastText by mutableStateOf("Namaste bhai, main Govuu hoon. Orb par tap karke bolo.")
    private var listening by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        }
        setContent {
            val infinite = rememberInfiniteTransition(label = "orb")
            val pulse by infinite.animateFloat(
                initialValue = 0.85f, targetValue = 1.1f,
                animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "pulse"
            )
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xFF0A0A1A)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(
                        modifier = Modifier.size((220 * pulse).dp).clip(CircleShape)
                            .clickable { startListening() }
                    ) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF7B2FF7), Color(0xFF00C6FF), Color.Transparent),
                                center = Offset(size.width / 2, size.height / 2),
                                radius = size.minDimension / 2
                            )
                        )
                    }
                    Spacer(Modifier.height(30.dp))
                    Text("GOVUU MASTER AI", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text(if (listening) "Sun raha hoon..." else "Orb par tap karke bolo", color = Color(0xFF00C6FF), fontSize = 16.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(lastText, color = Color.LightGray, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 24.dp))
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val hindi = Locale("hi", "IN")
            if (tts.isLanguageAvailable(hindi) >= TextToSpeech.LANG_AVAILABLE) tts.language = hindi
            else tts.language = Locale.US
        }
    }

    private fun speak(text: String) {
        lastText = text
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "govuu")
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Bhai, is phone me voice recognition available nahi hai.")
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(p: Bundle?) { listening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(v: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }
            override fun onError(e: Int) { listening = false; speak("Samajh nahi aaya bhai, dobara bolo.") }
            override fun onResults(results: Bundle?) {
                listening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spoken = matches?.firstOrNull()?.lowercase() ?: ""
                handleCommand(spoken)
            }
            override fun onPartialResults(p: Bundle?) {}
            override fun onEvent(t: Int, p: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
        }
        recognizer?.startListening(intent)
    }

    private fun handleCommand(cmd: String) {
        when {
            cmd.contains("torch") || cmd.contains("flash") || cmd.contains("light") -> toggleFlash()
            cmd.contains("time") || cmd.contains("samay") || cmd.contains("baje") -> {
                val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                speak("Bhai, abhi $time baje hain.")
            }
            cmd.contains("date") || cmd.contains("tarikh") || cmd.contains("din") -> {
                val date = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date())
                speak("Aaj $date hai.")
            }
            cmd.contains("youtube") -> {
                val query = cmd.replace("youtube", "").replace("chalao", "").replace("play", "").trim()
                val url = if (query.isEmpty()) "https://www.youtube.com"
                    else "https://www.youtube.com/results?search_query=" + Uri.encode(query)
                speak("YouTube khol raha hoon bhai.")
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            cmd.contains("whatsapp") -> openApp("com.whatsapp", "WhatsApp")
            cmd.contains("instagram") -> openApp("com.instagram.android", "Instagram")
            cmd.contains("camera") -> {
                speak("Camera khol raha hoon.")
                startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
            }
            cmd.contains("setting") -> {
                speak("Settings khol raha hoon.")
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
            cmd.contains("weather") || cmd.contains("mausam") -> fetchWeather()
            cmd.contains("joke") || cmd.contains("chutkula") -> {
                val jokes = listOf(
                    "Teacher: Homework kahan hai? Student: Sir, dog ne kha liya. Teacher: Dog to vegetarian hai. Student: Isliye to sirf homework khaya.",
                    "Doctor: Tumhe roz exercise karni chahiye. Patient: Main roz phone uthata hoon, ye bhi to exercise hai.",
                    "Pappu: Mummy, aaj school me sabne mujhe genius kaha. Mummy: Kyun? Pappu: Kyunki maine teacher ko hi homework de diya."
                )
                speak(jokes.random())
            }
            cmd.contains("namaste") || cmd.contains("hello") || cmd.contains("hi") ->
                speak("Namaste bhai. Main Govuu hoon, tumhara personal AI dost. Kya hukum hai?")
            cmd.contains("kaun ho") || cmd.contains("tumhara naam") ->
                speak("Main Govuu Master AI hoon, Kanuja bhai ne mujhe banaya hai.")
            else -> speak("Bhai, ye command abhi seekh raha hoon. Torch, time, YouTube, WhatsApp, camera, weather ya joke bolke try karo.")
        }
    }

    private fun toggleFlash() {
        try {
            val cm = getSystemService(CAMERA_SERVICE) as CameraManager
            val id = cm.cameraIdList.firstOrNull() ?: return
            flashOn = !flashOn
            cm.setTorchMode(id, flashOn)
            speak(if (flashOn) "Torch on kar di bhai." else "Torch band kar di bhai.")
        } catch (e: Exception) {
            speak("Torch nahi chali bhai.")
        }
    }

    private fun openApp(pkg: String, name: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) {
            speak("$name khol raha hoon bhai.")
            startActivity(intent)
        } else speak("Bhai, $name is phone me nahi mila.")
    }

    private fun fetchWeather() {
        speak("Ahmedabad ka mausam dekh raha hoon bhai.")
        Thread {
            try {
                val text = URL("https://api.open-meteo.com/v1/forecast?latitude=23.03&longitude=72.58&current_weather=true").readText()
                val temp = Regex("\"temperature\":([0-9.]+)").find(text)?.groupValues?.get(1) ?: "?"
                runOnUiThread { speak("Ahmedabad me abhi $temp degree temperature hai bhai.") }
            } catch (e: Exception) {
                runOnUiThread { speak("Mausam nahi mila bhai, internet check karo.") }
            }
        }.start()
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts.shutdown()
        super.onDestroy()
    }
}
