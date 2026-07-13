package com.example.gymadmin.model

/** Agregado de una rutina dentro de un resumen mensual (días entrenados o volumen, según la lista donde se use). */
data class ResumenRutina(
    val rutinaId: String = "",
    val nombre: String = "",
    val valor: Double = 0.0
)

/** Mejor e1RM alcanzada en un ejercicio concreto durante un mes. */
data class MejorE1RM(
    val nombreNormalizado: String = "",
    val nombre: String = "",
    val e1RM: Double = 0.0
)

/**
 * Resumen agregado de un mes concreto (yyyyMM, ej. "202607").
 * Los meses ya cerrados se cachean tal cual en Firestore; el mes en curso se recalcula
 * en vivo cada vez y nunca se persiste.
 */
data class ResumenMensual(
    val yyyyMM: String = "",
    val diasEntrenados: Int = 0,
    val diasEntrenadosPorRutina: List<ResumenRutina> = emptyList(),
    val volumenTotal: Double = 0.0,
    val volumenPorRutina: List<ResumenRutina> = emptyList(),
    val mejorE1RMPorEjercicio: List<MejorE1RM> = emptyList(),
    val duracionMediaMinutos: Double = 0.0,
    val pesoCorporalMedio: Double? = null,
    val prsDelMes: List<String> = emptyList(),
    /** true si este es el mes más antiguo con entrenamientos registrados: prsDelMes no son "mejoras", son primeros registros. */
    val esPrimerMesConDatos: Boolean = false
)
