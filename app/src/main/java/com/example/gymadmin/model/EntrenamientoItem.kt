package com.example.gymadmin.model

import com.google.firebase.Timestamp

/**
 * Representa un entrenamiento completo guardado en el historial del alumno.
 * Contiene todos los datos de una sesión: rutina realizada, fecha, duración
 * y la lista completa de ejercicios con las series realmente ejecutadas.
 */
data class EntrenamientoItem(
    val id: String = "",                              // ID del documento en Firestore
    val rutinaId: String = "",                        // ID de la rutina que se entrenó
    val rutinaNombre: String = "",                    // Nombre de la rutina (guardado por si cambia)
    val fecha: Timestamp? = null,                     // Fecha y hora de la sesión
    val duracionSegundos: Long = 0L,                  // Duración total del entrenamiento en segundos
    val ejercicios: List<EjercicioSesion> = emptyList(), // Ejercicios realizados con sus series
    val color: String = "#FF6B00"                     // Color de la rutina para mostrar en la UI
)
