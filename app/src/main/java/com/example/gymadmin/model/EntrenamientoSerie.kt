package com.example.gymadmin.model

data class EntrenamientoSerie(
    val peso: String = "",
    val repeticiones: String = "",
    val repsObjetivo: Int = 0  // reps target from routine config, not persisted
)
