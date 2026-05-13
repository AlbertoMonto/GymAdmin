package com.example.gymadmin.model

/**
 * Representa un grupo muscular con su nombre y la zona del cuerpo a la que pertenece.
 * Usado para clasificar los ejercicios del catálogo por músculo trabajado.
 */
data class Musculo(
    val nombre: String, // Nombre del músculo (ej: "Bíceps", "Pecho")
    val zona: String    // Zona del cuerpo (ej: "Tren superior", "Tren inferior")
)

