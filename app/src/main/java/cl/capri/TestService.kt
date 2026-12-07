package cl.capri

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.IBinder
import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale

class TestService : Service() {
    companion object {
        @Volatile var bytes: Long = 0
        val lines = ArrayDeque<String>()
        fun log(s: String) {
            val t = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
            synchronized(lines) {
                lines.addLast("$t $s")
                if (lines.size > 40) lines.removeFirst()
            }
        }
    }

    private var thread: Thread? = null
    @Volatile private var running = false

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(1, Notification.Builder(this)
            .setContentTitle("Capri test")
            .setContentText("capturando audio")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build())
        running = true
        thread = Thread {
            try {
                val rate = 16000
                val min = AudioRecord.getMinBufferSize(rate,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
                log("minBuffer=$min")
                val ar = AudioRecord(MediaRecorder.AudioSource.MIC, rate,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, min * 2)
                log("state=${ar.state} (3=OK)")
                ar.startRecording()
                val buf = ByteArray(min)
                while (running) {
                    val n = ar.read(buf, 0, buf.size)
                    if (n > 0) bytes += n
                }
                ar.stop()
                ar.release()
                log("detenido")
            } catch (e: Exception) {
                log("ERROR ${e.javaClass.simpleName}: ${e.message}")
            }
        }.also { it.start() }
    }

    override fun onStartCommand(i: Intent?, f: Int, s: Int) = START_STICKY

    override fun onDestroy() {
        running = false
        thread?.join(500)
        super.onDestroy()
    }
}
