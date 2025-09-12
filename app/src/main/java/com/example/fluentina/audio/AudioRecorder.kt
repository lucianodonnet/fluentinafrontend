package com.example.fluentina.audio

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.fluentina.AudioConstant

class AudioRecorder(private val context:Context,private val activity: Activity) {
    private var recorder: MediaRecorder? = null
    private var audioFilePath=AudioConstant.AudioConstants.getRuta(context)

     fun startRecording() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.RECORD_AUDIO), 123)
            Toast.makeText(context, "Permiso de grabación requerido", Toast.LENGTH_SHORT).show()
            return
        }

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

        Toast.makeText(context, "Grabando...", Toast.LENGTH_SHORT).show()
    }

    fun stopRecording() {
        recorder?.apply {
            stop()
            release()
        }
        recorder = null
        Toast.makeText(context, "Grabación finalizada", Toast.LENGTH_SHORT).show()
    }

    fun getFilePath(): String = audioFilePath
    fun getAudioPath(): MediaRecorder? =recorder
    fun estaGrabando(): Boolean = recorder != null

}