package com.example.fluentina.navigation
import android.content.Context
import android.content.Intent
import com.example.fluentina.presentation.VoiceAnalysisActivity

class NavigationManager {
    object NavigationHelper  {
        fun mostrarResultados(context: Context, json: String?) {
            val intent = Intent(context, VoiceAnalysisActivity::class.java)
            intent.putExtra("resultados_json", json)
            context.startActivity(intent)
        }
    }
}