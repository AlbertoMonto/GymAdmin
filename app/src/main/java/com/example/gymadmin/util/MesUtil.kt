package com.example.gymadmin.util

import java.util.Calendar
import java.util.Date

/**
 * Utilidades para trabajar con meses identificados como "yyyyMM" (ej. "202607" = julio 2026).
 * Al ser cadenas de longitud fija, la comparación lexicográfica (<, >) coincide con el
 * orden cronológico, lo que se aprovecha en ResumenMensualRepository para el backfill.
 */
object MesUtil {

    private val nombresMes = arrayOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    )

    fun yyyyMMDe(date: Date): String {
        val c = Calendar.getInstance().apply { time = date }
        return "%04d%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1)
    }

    fun yyyyMMActual(): String = yyyyMMDe(Date())

    /** Rango [inicio, finExclusive) del mes, como Date, en la zona horaria local del dispositivo. */
    fun rangoMes(yyyyMM: String): Pair<Date, Date> {
        val (year, month) = anioYMes(yyyyMM)
        val inicio = Calendar.getInstance().apply { clear(); set(year, month, 1) }.time
        val fin = Calendar.getInstance().apply { clear(); set(year, month, 1); add(Calendar.MONTH, 1) }.time
        return inicio to fin
    }

    fun mesAnteriorA(yyyyMM: String): String {
        val (year, month) = anioYMes(yyyyMM)
        val c = Calendar.getInstance().apply { clear(); set(year, month, 1); add(Calendar.MONTH, -1) }
        return yyyyMMDe(c.time)
    }

    fun mesSiguienteA(yyyyMM: String): String {
        val (year, month) = anioYMes(yyyyMM)
        val c = Calendar.getInstance().apply { clear(); set(year, month, 1); add(Calendar.MONTH, 1) }
        return yyyyMMDe(c.time)
    }

    /** Lista cronológica de meses [desde, hasta] (ambos incluidos). Vacía si desde > hasta. */
    fun listaMesesEntre(desde: String, hasta: String): List<String> {
        if (desde > hasta) return emptyList()
        val lista = mutableListOf<String>()
        var actual = desde
        while (true) {
            lista += actual
            if (actual == hasta) break
            actual = mesSiguienteA(actual)
        }
        return lista
    }

    /** Texto legible para mostrar en la UI, ej. "Julio 2026". */
    fun formatoMes(yyyyMM: String): String {
        val (year, month) = anioYMes(yyyyMM)
        val nombre = nombresMes[month].replaceFirstChar { it.uppercase() }
        return "$nombre $year"
    }

    private fun anioYMes(yyyyMM: String): Pair<Int, Int> {
        val year = yyyyMM.substring(0, 4).toInt()
        val month = yyyyMM.substring(4, 6).toInt() - 1
        return year to month
    }
}
