package com.example.gymadmin.model

/**
 * Representa un ejercicio durante una sesión de entrenamiento activa.
 * Contiene el nombre del ejercicio y la lista de series que el alumno
 * va rellenando en tiempo real (peso y repeticiones realizadas).
 */
data class EjercicioSesion(
    val nombre: String = "",                                         // Nombre del ejercicio
    val series: List<EntrenamientoSerie> = listOf(EntrenamientoSerie()) // Series a completar
)
