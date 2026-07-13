package com.example.gymadmin.util

import android.util.Log
import com.example.gymadmin.model.EntrenamientoSerie

/** Resultado de parsear una serie con datos numéricos válidos (peso y repeticiones ya convertidos). */
data class SerieValida(val peso: Double, val reps: Int)

/**
 * Único punto de parseo de peso/repeticiones de una serie (se guardan como String en Firestore).
 * - Serie en blanco (peso o reps vacíos): se descarta en silencio, es el caso normal de una
 *   serie no completada.
 * - Valores no numéricos o fuera de rango (reps<=0, peso<0): se descartan pero se registran con
 *   Log.w para poder detectar datos corruptos, nunca se ignoran en silencio.
 * - peso=0 es válido (ejercicios a peso corporal) y se incluye.
 *
 * [contexto] identifica el dato de origen (ejercicio, fecha, índice de serie) para poder
 * localizar el documento de Firestore si aparece en el log.
 */
fun EntrenamientoSerie.aSerieValida(contexto: String): SerieValida? {
    val pesoStr = peso.trim()
    val repsStr = repeticiones.trim()

    if (pesoStr.isEmpty() || repsStr.isEmpty()) return null

    // Normaliza la coma decimal (habitual en España) antes de parsear, ej. "72,5" -> "72.5"
    val pesoNum = pesoStr.replace(',', '.').toDoubleOrNull()
    val repsNum = repsStr.toIntOrNull()
    if (pesoNum == null || repsNum == null) {
        Log.w("EntrenamientoCalculos", "Serie no parseable ($contexto): peso='$pesoStr' reps='$repsStr'")
        return null
    }
    if (pesoNum < 0 || repsNum <= 0) {
        Log.w("EntrenamientoCalculos", "Serie con valores fuera de rango ($contexto): peso=$pesoNum reps=$repsNum")
        return null
    }
    return SerieValida(pesoNum, repsNum)
}

/** Volumen de una serie (peso x repeticiones). */
fun SerieValida.volumen(): Double = peso * reps

/**
 * 1RM estimada con la fórmula de Epley: peso x (1 + reps/30).
 * Con reps=1 devuelve el propio peso.
 */
fun SerieValida.e1RM(): Double = peso * (1 + reps / 30.0)
