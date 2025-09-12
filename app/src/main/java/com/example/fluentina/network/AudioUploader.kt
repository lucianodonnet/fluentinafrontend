package com.example.fluentina.network

import android.content.Context
import android.widget.Toast
import com.example.fluentina.AudioConstant
import com.example.fluentina.navigation.NavigationManager
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.Response
import org.chromium.base.ThreadUtils.runOnUiThread
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit


class AudioUploader {
    fun uploadAudioToServer(context:Context) {
        val audioFilePath = AudioConstant.AudioConstants.getRuta(context)
        val file = File(audioFilePath)
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "audio", "grabacion.wav",
                file.asRequestBody("audio/wav".toMediaTypeOrNull())
            )
            .build()

        val request = Request.Builder()
            .url("http://192.168.1.3:5000/analizar") // IP PC o Servdor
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
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val json = response.body?.string()
                runOnUiThread {
                    NavigationManager.NavigationHelper.mostrarResultados(context, json)
                }
            }
        })
}}