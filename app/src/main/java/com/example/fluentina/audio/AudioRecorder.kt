package com.example.fluentina.audio

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.fluentina.network.AudioUploader
import java.io.File

class AudioRecorder(private val context: Context, private val activity: Activity, private val sessionId: String
) {
    private var recorder: MediaRecorder? = null
    private var audioFilePath: String = ""
    private val handler = Handler(Looper.getMainLooper())
    private var isLooping = false
    private val audioUploader = AudioUploader(sessionId)


    fun startRecordingLoop() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                123
            )
            Toast.makeText(context, "Se requiere permiso de grabación", Toast.LENGTH_SHORT).show()
            return
        }

        isLooping = true
        recordNextFragment()
    }

    private fun recordNextFragment() {
        if (!isLooping) return

        val fragmentName = generateFragmentName()
        audioFilePath = "${context.getExternalFilesDir(null)?.absolutePath}/$fragmentName"

        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }

        recorder?.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFilePath)
            prepare()
            start()
        }

        Toast.makeText(context, "🎙️ Grabando fragmento...", Toast.LENGTH_SHORT).show()

        handler.postDelayed({
            stopRecording()

            // ⏳ Esperar 500ms antes de enviar
            handler.postDelayed({
                val file = File(audioFilePath)
                if (file.exists() && file.length() > 1000) {
                    audioUploader.uploadAudioFragment(context, audioFilePath)
                } else {
                    Toast.makeText(context, "⚠️ Fragmento vacío o corrupto, no se enviará", Toast.LENGTH_LONG).show()
                }

                recordNextFragment()
            }, 500)

        }, 10_000)
    }

    fun stopRecordingLoop() {
        isLooping = false
        handler.removeCallbacksAndMessages(null)
        stopRecording()
    }

    fun stopRecording() {
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error al detener grabación: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            recorder = null
            Toast.makeText(context, "⏹️ Grabación detenida", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateFragmentName(): String {
        val timestamp = System.currentTimeMillis()
        return "fragment_$timestamp.3gp"
    }

    fun getFilePath(): String = audioFilePath
    fun getRecorder(): MediaRecorder? = recorder
    fun isRecording(): Boolean = recorder != null
}