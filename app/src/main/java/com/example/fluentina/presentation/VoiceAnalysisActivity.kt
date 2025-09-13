package com.example.fluentina.presentation

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fluentina.R
import com.example.fluentina.domain.metrics
import com.google.gson.Gson

class VoiceAnalysisActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_voice_analysis)

        val json = intent.getStringExtra("resultados_json")
        Log.d("ResultadosJSON", json ?: "JSON nulo")

        if (json.isNullOrBlank()) {
            mostrarError("No se recibió el análisis de voz.")
            return
        }

        val resultados: metrics? = try {
            Gson().fromJson(json, metrics::class.java)
        } catch (e: Exception) {
            Log.e("VoiceAnalysis", "Error al parsear JSON: ${e.message}")
            null
        }

        if (resultados == null) {
            mostrarError("Error al interpretar los resultados.")
            return
        }

        findViewById<TextView>(R.id.PalabrasPorMinuto).text = "${resultados.wpm} WPM"
        findViewById<TextView>(R.id.PausaMaxima).text = "${resultados.pausa_maxima} seg"
        findViewById<TextView>(R.id.PausasLargas).text = resultados.pausas_largas?.joinToString(", ") ?: "Sin pausas"
        findViewById<TextView>(R.id.Repeticiones).text = resultados.repeticiones?.joinToString(", ") ?: "Sin repeticiones"
    }

    private fun mostrarError(mensaje: String) {
        findViewById<TextView>(R.id.PalabrasPorMinuto).text = mensaje
        findViewById<TextView>(R.id.PausaMaxima).text = ""
        findViewById<TextView>(R.id.PausasLargas).text = ""
        findViewById<TextView>(R.id.Repeticiones).text = ""
    }
}