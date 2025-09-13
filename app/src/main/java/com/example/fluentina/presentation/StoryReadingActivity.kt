package com.example.fluentina.presentation
import android.annotation.SuppressLint
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.content.Context
import android.widget.ImageButton
import android.widget.TextView
import com.example.fluentina.R
import com.example.fluentina.audio.AudioRecorder
import com.example.fluentina.domain.Story
import com.example.fluentina.network.AudioUploader
import com.google.gson.Gson


class StoryReadingActivity : AppCompatActivity() {
    private lateinit var story: Story
    private var paginaActual = 0
    private lateinit var audioRecorder: AudioRecorder
    private lateinit var audioUploader:AudioUploader

    @SuppressLint("MissingInflatedId", "WrongViewCast")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_story_reading)

        story = cargarCuento(this) //Aqui ver la manera de generar cuentos con IA

        val titulo = findViewById<TextView>(R.id.tituloHola)
        val texto = findViewById<TextView>(R.id.textCuentoTimo)
        val btnSiguiente = findViewById<ImageButton>(R.id.btnSiguiente)
        val btnAnterior = findViewById<ImageButton>(R.id.btnAnterior)
        val sessionId = "luciano_" + System.currentTimeMillis() //Mofidicar cundo tenga Login
        audioRecorder = AudioRecorder(this, this, sessionId)
        audioUploader = AudioUploader(sessionId) // ←


        titulo.text = "PRÁCTICA DE LECTURA\n${story.titulo}"
        texto.text = story.paginas[paginaActual]

        btnSiguiente.setOnClickListener {
            if (paginaActual < story.paginas.size - 1) {
                paginaActual++
                texto.text = story.paginas[paginaActual]
            }
        }

        btnAnterior.setOnClickListener {
            if (paginaActual > 0) {
                paginaActual--
                texto.text = story.paginas[paginaActual]
            }
        }



        val btnGrabar: ImageButton = findViewById(R.id.buttonrecord)

        btnGrabar.setOnClickListener {
            if (!audioRecorder.isRecording()) {
                audioRecorder.startRecordingLoop()
            } else {
                audioRecorder.stopRecordingLoop()
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    audioUploader.finalizarSesion(this)
                }, 5000)
            }
        }
    }

    fun cargarCuento(context: Context): Story {
        val json = context.assets.open("cuento.json").bufferedReader().use { it.readText() }
        return Gson().fromJson(json, Story::class.java)
    }
}
