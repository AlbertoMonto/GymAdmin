package com.example.gymadmin.model

/**
 * Representa una serie individual dentro de un ejercicio durante el entrenamiento.
 * El peso y las repeticiones son String para admitir valores parciales mientras
 * el alumno está escribiendo en el campo de texto.
 */
data class EntrenamientoSerie(
    val peso: String = "",          // Peso levantado en esta serie (ej: "80.5")
    val repeticiones: String = "",  // Repeticiones realizadas en esta serie (ej: "10")
    val repsObjetivo: Int = 0,      // Reps programadas en la rutina (solo orientativo, no se guarda)
    val pesoAnterior: String? = null,  // Peso de la última vez que se hizo esta serie (solo placeholder, no se guarda)
    val repsAnterior: String? = null   // Reps de la última vez que se hizo esta serie (solo placeholder, no se guarda)
)
