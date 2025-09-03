package com.example.fluentina

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.Response
import java.io.File
import java.io.IOException
import android.Manifest
import android.content.Context
import android.content.Intent
import android.widget.ImageButton
import android.widget.TextView

import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import okhttp3.*
import java.util.concurrent.TimeUnit

class Lectura : AppCompatActivity() {
    private var recorder: MediaRecorder? = null
    private var audioFilePath: String = ""
    private lateinit var cuento: Cuento
    private var paginaActual = 0

    @SuppressLint("MissingInflatedId", "WrongViewCast")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lectura)

        cuento = cargarCuento(this)

        val titulo = findViewById<TextView>(R.id.tituloHola)
        val texto = findViewById<TextView>(R.id.textCuentoTimo)
        val btnSiguiente = findViewById<ImageButton>(R.id.btnSiguiente)
        val btnAnterior = findViewById<ImageButton>(R.id.btnAnterior)

        titulo.text = "PRÁCTICA DE LECTURA\n${cuento.titulo}"
        texto.text = cuento.paginas[paginaActual]

        btnSiguiente.setOnClickListener {
            if (paginaActual < cuento.paginas.size - 1) {
                paginaActual++
                texto.text = cuento.paginas[paginaActual]
            }
        }

        btnAnterior.setOnClickListener {
            if (paginaActual > 0) {
                paginaActual--
                texto.text = cuento.paginas[paginaActual]
            }
        }

        audioFilePath = "${externalCacheDir?.absolutePath}/grabacion.wav"

        val btnGrabar: ImageButton = findViewById(R.id.buttonrecord)

        btnGrabar.setOnClickListener {
            if (recorder == null) {
                startRecording()
            } else {
                stopRecording()
                uploadAudioToServer()
            }
        }
    }

    private fun startRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 123)
            Toast.makeText(this, "Permiso de grabación requerido", Toast.LENGTH_SHORT).show()
            return
        }

        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(this)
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

        Toast.makeText(this, "Grabando...", Toast.LENGTH_SHORT).show()
    }

    private fun stopRecording() {
        recorder?.apply {
            stop()
            release()
        }
        recorder = null
        Toast.makeText(this, "Grabación finalizada", Toast.LENGTH_SHORT).show()
    }

    private fun uploadAudioToServer() {
        val file = File(audioFilePath)
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "audio", "grabacion.wav",
                file.asRequestBody("audio/wav".toMediaTypeOrNull())
            )
            .build()

        val request = Request.Builder()
            .url("http://192.168.1.3:5000/analizar") // ⚠️ CAMBIÁ POR LA IP DE TU PC REAL
            .post(requestBody)
            .build()

        val client = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.MINUTES)   // tiempo para conectar con el servidor
            .writeTimeout(2, TimeUnit.MINUTES)     // tiempo para enviar el audio
            .readTimeout(2, TimeUnit.MINUTES)      // tiempo para esperar la respuesta
            .callTimeout(3, TimeUnit.MINUTES)      // tiempo total de la llamada
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@Lectura, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                runOnUiThread {
                    mostrarResultados(json) // ← mantiene tu flujo actual
                }
            }
        })

    }

    private fun mostrarResultados(json: String?) {
        val intent = Intent(this, ActivityResultadosLectura::class.java) // si la clase todavía se llama así
        intent.putExtra("resultados_json",json)
        startActivity(intent)
    }

    fun cargarCuento(context: Context): Cuento {
        val json = context.assets.open("cuento.json").bufferedReader().use { it.readText() }
        return Gson().fromJson(json, Cuento::class.java)
    }
}
