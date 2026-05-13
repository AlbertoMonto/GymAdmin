package com.example.gymadmin.model

/**
 * Representa un ejercicio tal como está programado dentro de una rutina.
 * Contiene los datos planificados (cuántas series y repeticiones debe hacer el alumno).
 */
data class EjercicioEnRutina(
    val ejercicioId: String = "",   // ID del ejercicio en el catálogo global
    val nombre: String = "",        // Nombre del ejercicio
    val series: Int = 0,            // Número de series programadas
    val repeticiones: Int = 0,      // Número de repeticiones por serie
    val imagenUrl: String = ""      // URL de la imagen ilustrativa del ejercicio
)