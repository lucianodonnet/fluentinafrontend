package com.example.fluentina

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson

class ActivityResultadosLectura:  AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resultados_lectura)
        val json = intent.getStringExtra("resultados_json")
        val resultados = Gson().fromJson(json, ResultadosLectura::class.java)
        Log.d("ResultadosJSON", json ?: "JSON nulo")

        findViewById<TextView>(R.id.PalabrasPorMinuto).text = "${resultados.wpm} WPM"
        findViewById<TextView>(R.id.PausaMaxima).text = "${resultados.pausa_maxima} seg"
        findViewById<TextView>(R.id.PausasLargas).text = "${resultados.pausas_largas.size}"
        findViewById<TextView>(R.id.Repeticiones).text = resultados.repeticiones.joinToString(", ")

    }
}