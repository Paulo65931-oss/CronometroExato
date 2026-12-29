package br.com.cronometroexato

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import java.util.Locale

class TimerService : Service() {
    private var timer: CountDownTimer? = null
    private var tts: TextToSpeech? = null
    private var endAt = 0L

    override fun onCreate() {
        super.onCreate()
        createChannel()
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale("pt", "BR") }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val seconds = intent?.getLongExtra("seconds", 30L) ?: 30L
        if (seconds <= 0L) { stopSelf(); return START_NOT_STICKY }
        startForeground(2, notification("Contagem em andamento: ${seconds}s"))
        timer?.cancel()
        endAt = SystemClock.elapsedRealtime() + seconds * 1000L
        timer = object : CountDownTimer(seconds * 1000L, 200L) {
            override fun onTick(millisUntilFinished: Long) {
                // O prazo usa relógio monotônico; a tela não precisa ficar ligada.
            }
            override fun onFinish() {
                val tone = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 1200)
                tts?.speak("Tempo encerrado. ${seconds} segundos.", TextToSpeech.QUEUE_FLUSH, null, "fim")
                getSystemService(NotificationManager::class.java).notify(2, notification("Tempo encerrado: ${seconds}s"))
                stopSelf()
            }
        }.start()
        return START_NOT_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("timer", "Cronômetro", NotificationManager.IMPORTANCE_HIGH)
            )
        }
    }

    private fun notification(message: String): Notification {
        val b = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "timer") else Notification.Builder(this)
        return b.setContentTitle("Cronômetro Exato").setContentText(message)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setOngoing(true).build()
    }

    override fun onDestroy() { timer?.cancel(); tts?.shutdown(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
