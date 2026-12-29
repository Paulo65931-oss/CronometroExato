package br.com.cronometroexato

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 60, 36, 36)
        }
        layout.addView(TextView(this).apply {
            text = "Cronômetro Exato"
            textSize = 28f
        })
        layout.addView(TextView(this).apply {
            text = "Ative a escuta e diga: “Cronômetro, 30 segundos”."
            textSize = 17f
            setPadding(0, 24, 0, 24)
        })
        status = TextView(this).apply {
            text = "A escuta ainda não foi iniciada."
            textSize = 16f
        }
        layout.addView(status)
        layout.addView(Button(this).apply {
            text = "Ativar comando de voz"
            setOnClickListener { requestAndStart() }
        })
        layout.addView(Button(this).apply {
            text = "Parar escuta"
            setOnClickListener {
                stopService(Intent(this@MainActivity, VoiceService::class.java))
                status.text = "Escuta desligada."
            }
        })
        setContentView(layout)
    }

    private fun requestAndStart() {
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        val missing = permissions.filter {
            checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), 10)
        } else startVoice()
    }

    override fun onRequestPermissionsResult(requestCode: Int, p: Array<out String>, r: IntArray) {
        super.onRequestPermissionsResult(requestCode, p, r)
        if (requestCode == 10 && r.isNotEmpty() && r.all { it == PackageManager.PERMISSION_GRANTED }) {
            startVoice()
        } else Toast.makeText(this, "É necessária a permissão do microfone.", Toast.LENGTH_LONG).show()
    }

    private fun startVoice() {
        val i = Intent(this, VoiceService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            status.text = "Escuta ativa. Diga: “Cronômetro, 30 segundos”."
        } catch (e: Exception) {
            status.text = "Não foi possível iniciar a escuta: ${e.localizedMessage}"
        }
    }
}
