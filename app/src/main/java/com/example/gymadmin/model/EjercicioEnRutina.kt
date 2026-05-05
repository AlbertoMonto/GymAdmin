package com.example.gymadmin.model

data class EjercicioEnRutina(
    val ejercicioId: String = "",
    val nombre: String = "",
    val series: Int = 0,
    val repeticiones: Int = 0,
    val imagenUrl: String = ""
)