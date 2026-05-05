package com.example.gymadmin.model

data class EjercicioResultado(
    val id: String = "",
    val nombre: String = "",
    val musculo: String = "",
    val equipamiento: String = "",
    val parteCuerpo: String = "",
    val nombreOriginal: String = ""
) {
    val imagenUrl: String
        get() = if (nombreOriginal.isNotBlank()) {
            val path = nombreOriginal.split(" ").joinToString("_") { word ->
                val i = word.indexOfFirst { it.isLetter() }
                if (i < 0) word
                else word.substring(0, i) + word[i].uppercaseChar() + word.substring(i + 1)
            }
            "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/$path/0.jpg"
        } else ""
}
