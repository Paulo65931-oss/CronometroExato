package br.com.cronometroexato

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

class VoiceService : Service(), RecognitionListener {
    private var recognizer: SpeechRecognizer? = null
    private var restarting = false

    override fun onCreate() {
        super.onCreate()
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { stopSelf(); return }
        val channel = NotificationChannel("voice", "Escuta por voz", NotificationManager.IMPORTANCE_LOW)
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "voice") else Notification.Builder(this)
        startForeground(1, builder.setContentTitle("Cronômetro Exato")
            .setContentText("Escutando comando de voz").setSmallIcon(android.R.drawable.ic_btn_speak_now).build())
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { it.setRecognitionListener(this) }
        listen()
    }

    private fun listen() {
        if (restarting) return
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        try { recognizer?.startListening(i) } catch (_: Exception) { }
    }

    override fun onResults(results: Bundle?) {
        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.lowercase(Locale("pt", "BR")) ?: ""
        val seconds = parseSeconds(text)
        if (seconds != null) {
            val i = Intent(this, TimerService::class.java).putExtra("seconds", seconds)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        } else if (text.contains("cancelar") || text.contains("parar cronômetro")) {
            stopService(Intent(this, TimerService::class.java))
        }
        listen()
    }

    private fun parseSeconds(s: String): Long? {
        if (!s.contains("cronômetro") && !s.contains("cronometro")) return null
        val n = Regex("\\d+").find(s)?.value?.toLongOrNull() ?: return null
        val seconds: Long = when {
            s.contains("hora") -> n * 3600L
            s.contains("minuto") -> n * 60L
            s.contains("segundo") -> n
            else -> return null
        }
        return seconds.takeIf { it in 1L..86400L }
    }

    override fun onError(error: Int) {
        // O serviço tenta reabrir a sessão; Android/serviço de reconhecimento podem limitar isso.
        try { recognizer?.cancel(); listen() } catch (_: Exception) { }
    }
    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}
    override fun onDestroy() { restarting = true; recognizer?.destroy(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
