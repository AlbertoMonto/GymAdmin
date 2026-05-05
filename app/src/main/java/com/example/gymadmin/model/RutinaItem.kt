package com.example.gymadmin.model

data class RutinaItem(
    val id: String = "",
    val nombre: String = "",
    val dia: String = "",
    val ejercicios: List<EjercicioEnRutina> = emptyList()
)
