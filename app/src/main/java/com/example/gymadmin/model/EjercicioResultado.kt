package com.example.gymadmin.model

/**
 * Representa un ejercicio del catálogo global de Firestore,
 * usado como resultado al buscar ejercicios para añadir a una rutina.
 */
data class EjercicioResultado(
    val id: String = "",             // ID del documento en la colección "ejercicios"
    val nombre: String = "",         // Nombre traducido al español
    val musculo: String = "",        // Músculo principal que trabaja
    val equipamiento: String = "",   // Equipamiento necesario (barra, mancuerna, etc.)
    val parteCuerpo: String = "",    // Parte del cuerpo (pecho, espalda, piernas...)
    val nombreOriginal: String = ""  // Nombre original en inglés (usado para construir la URL de imagen)
) {
    /**
     * Genera la URL de la imagen del ejercicio a partir de su nombre original en inglés.
     * Usa el repositorio público free-exercise-db de GitHub como fuente de imágenes.
     * Convierte el nombre a formato CamelCase con guiones bajos (ej: "bench press" → "Bench_Press").
     */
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
