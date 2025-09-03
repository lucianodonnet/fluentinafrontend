package com.example.fluentina

data class ResultadosLectura(
    val wpm:Float,
    val pausas_largas:List<Float>,
    val pausa_maxima:Float,
    val repeticiones:List<String>


)
