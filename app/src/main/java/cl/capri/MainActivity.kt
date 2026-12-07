package cl.capri

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var status: TextView
    private lateinit var logView: TextView

    private val tick = object : Runnable {
        override fun run() {
            status.text = "Bytes capturados: ${TestService.bytes}"
            val sb = StringBuilder()
            synchronized(TestService.lines) {
                for (l in TestService.lines) sb.appendLine(l)
            }
            logView.text = sb.toString()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(R.layout.activity_main)
        status = findViewById(R.id.status)
        logView = findViewById(R.id.log)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
        } else {
            start()
        }
        handler.post(tick)
    }

    override fun onRequestPermissionsResult(r: Int, p: Array<String>, g: IntArray) {
        if (g.isNotEmpty() && g[0] == PackageManager.PERMISSION_GRANTED) start()
        else status.text = "SIN PERMISO DE MICROFONO"
    }

    private fun start() {
        startService(Intent(this, TestService::class.java))
        TestService.log("servicio iniciado")
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        super.onDestroy()
    }
}
