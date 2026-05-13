package com.example.gymadmin.model

/**
 * Modelo básico de una rutina de entrenamiento.
 * Usado internamente; en Firestore se persiste con RutinaItem.
 */
data class Rutina(
    val nombre: String,      // Nombre descriptivo de la rutina
    val dias: Int,           // Número de días que incluye la rutina
    val img: String,         // URL o recurso de imagen representativa
    val ejercicios: List<Ejercicio> // Lista de ejercicios que componen la rutina
)