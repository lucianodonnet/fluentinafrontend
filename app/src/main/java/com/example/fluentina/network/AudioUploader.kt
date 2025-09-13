package com.example.fluentina.network

import android.content.Context
import android.widget.Toast
import com.example.fluentina.navigation.NavigationManager
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import org.chromium.base.ThreadUtils.runOnUiThread
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class AudioUploader(private val sessionId: String) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.MINUTES)
        .writeTimeout(2, TimeUnit.MINUTES)
        .readTimeout(2, TimeUnit.MINUTES)
        .callTimeout(3, TimeUnit.MINUTES)
        .build()

    fun uploadAudioFragment(context: Context, audioFilePath: String) {
        val file = File(audioFilePath)
        if (!file.exists()) {
            Toast.makeText(context, "Archivo de audio no encontrado", Toast.LENGTH_SHORT).show()
            return
        }

        if (file.length() < 1000) {
            Toast.makeText(context, "⚠️ El fragmento parece estar vacío o mal grabado", Toast.LENGTH_LONG).show()
            return
        }

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("session_id", sessionId)
            .addFormDataPart("audio", file.name, file.asRequestBody("audio/wav".toMediaTypeOrNull()))
            .build()

        val request = Request.Builder()
            .url("http://192.168.1.3:5000/fragmento")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(context, "Error al enviar fragmento: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                val json = JSONObject(body ?: "{}")
                val status = json.optString("status")
                val mensaje = json.optString("mensaje", json.optString("motivo", "Sin mensaje"))

                runOnUiThread {
                    if (status == "rechazado") {
                        Toast.makeText(context, "⚠️ Fragmento rechazado: $mensaje", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "✅ $mensaje", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    fun finalizarSesion(context: Context, onComplete: ((String?) -> Unit)? = null) {
        val requestBody = FormBody.Builder()
            .add("session_id", sessionId)
            .build()

        val request = Request.Builder()
            .url("http://192.168.1.3:5000/finalizar")
            .post(requestBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(context, "Error al finalizar sesión: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                runOnUiThread {
                    NavigationManager.NavigationHelper.mostrarResultados(context, json)
                    onComplete?.invoke(json)
                }
            }
        })
    }
}