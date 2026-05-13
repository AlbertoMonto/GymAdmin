package com.example.gymadmin.model

data class RutinaItem(
    val id: String = "",
    val nombre: String = "",
    val dia: String = "",
    val color: String = "#FF6B00",
    val ejercicios: List<EjercicioEnRutina> = emptyList()
)
