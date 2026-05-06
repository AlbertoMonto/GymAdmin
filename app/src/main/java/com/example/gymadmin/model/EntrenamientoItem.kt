package com.example.gymadmin.model

import com.google.firebase.Timestamp

data class EntrenamientoItem(
    val id: String = "",
    val rutinaId: String = "",
    val rutinaNombre: String = "",
    val fecha: Timestamp? = null,
    val duracionSegundos: Long = 0L,
    val ejercicios: List<EjercicioSesion> = emptyList(),
    val color: String = "#FF6B00"
)
