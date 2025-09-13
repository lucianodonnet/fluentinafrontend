package com.example.fluentina.presentation
import android.content.Context
class AudioConstant {

    object AudioConstants {
        private const val FILE_NAME = "grabacion.wav"

        fun getRuta(context: Context): String {
            return "${context.getExternalFilesDir(null)?.absolutePath}/$FILE_NAME"
        }
    }
}