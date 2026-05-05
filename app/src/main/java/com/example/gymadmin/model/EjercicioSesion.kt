package com.example.gymadmin.model

data class EjercicioSesion(
    val nombre: String = "",
    val series: List<EntrenamientoSerie> = listOf(EntrenamientoSerie())
)
