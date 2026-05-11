package com.example.gymadmin.util

// ============================================================
// SeedData.kt  —  Datos de prueba para GymAdmin
//
// Cómo usar (una sola vez):
//   En HomeViewmodel.init ya está la llamada. Ejecuta la app,
//   espera "✅ Seed completo" en Logcat y ya puedes eliminar
//   las 4 líneas del init si lo prefieres.
//
// El flag "seeded" en Firestore impide re-ejecuciones.
// ============================================================

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.random.Random

object SeedData {

    // ── Modelos internos ────────────────────────────────────────────────────

    private data class Ej(
        val nombre: String,
        val series: Int,
        val repsTarget: Int,   // número entero (el repo lee repeticiones como Long)
        val pesoMin: Int,
        val pesoMax: Int
    )

    private data class Rutina(
        val nombre: String,
        val dia: String,
        val colorHex: String,
        val ejercicios: List<Ej>
    )

    // ── Tus rutinas originales ──────────────────────────────────────────────

    private val rutinas = listOf(

        // LUNES — Pecho · Hombros · Tríceps
        Rutina(
            nombre = "Pecho · Hombros · Tríceps",
            dia    = "Lunes",
            colorHex = "#E53935",
            ejercicios = listOf(
                Ej("Press Banca Plano",           3,  6, 50, 90),
                Ej("Press Inclinado Mancuerna",   3,  8, 20, 40),
                Ej("Press Militar Máquina",       3, 10, 30, 60),
                Ej("Elevaciones Laterales",       4, 12,  8, 16),
                Ej("Pájaros",                     3, 15,  6, 12),
                Ej("Tríceps Tras Nuca",           3, 12, 14, 30),
                Ej("Tríceps Cuerda",              3, 15, 20, 35)
            )
        ),

        // MARTES — Espalda · Bíceps
        Rutina(
            nombre = "Espalda · Bíceps",
            dia    = "Martes",
            colorHex = "#1E88E5",
            ejercicios = listOf(
                Ej("Jalón Pecho Ancho",           4,  8, 40, 70),
                Ej("Remo Máquina Apoyado",        3, 10, 35, 65),
                Ej("Remo Polea Baja",             3, 10, 30, 55),
                Ej("Jalón Neutro",                3, 12, 35, 60),
                Ej("Curl Barra Z Scott",          3, 10, 25, 45),
                Ej("Curl Martillo",               3, 12, 12, 22)
            )
        ),

        // MIÉRCOLES — Piernas · Glúteos
        Rutina(
            nombre = "Piernas · Glúteos",
            dia    = "Miércoles",
            colorHex = "#43A047",
            ejercicios = listOf(
                Ej("Prensa Inclinada",            4, 10, 80, 160),
                Ej("Hack Squat",                  3,  8, 50, 100),
                Ej("Aductores Máquina",           3, 12, 30,  55),
                Ej("Hip Thrust",                  3, 10, 60, 100),
                Ej("Curl Femoral",                4, 12, 30,  55),
                Ej("Gemelos",                     4, 12, 40,  80),
                Ej("Presión Lumbar",              3, 12, 20,  40),
                Ej("Bird-Dog",                    3, 10,  0,   0),  // peso corporal
                Ej("Plancha Lateral",             3, 10,  0,   0)   // peso corporal
            )
        ),

        // VIERNES — Pecho · Espalda Full
        Rutina(
            nombre = "Pecho · Espalda Full",
            dia    = "Viernes",
            colorHex = "#FB8C00",
            ejercicios = listOf(
                Ej("Press Inclinado Máquina",     3, 10, 30, 60),
                Ej("Jalón Neutro",                3, 10, 35, 60),
                Ej("Peck Deck",                   3, 12, 25, 45),
                Ej("Remo Polea Ancho",            3, 12, 30, 55),
                Ej("Cruce Poleas",                3, 15, 15, 30),
                Ej("Remo Unilateral",             3, 12, 20, 40)
            )
        ),

        // SÁBADO — Hombros · Bíceps · Tríceps
        Rutina(
            nombre = "Hombros · Bíceps · Tríceps",
            dia    = "Sábado",
            colorHex = "#8E24AA",
            ejercicios = listOf(
                Ej("Elevación Lateral Polea",     4, 15, 10, 20),
                Ej("Curl Barra Z",                3, 10, 25, 45),
                Ej("Extensión Tríceps",           3, 10, 20, 40),
                Ej("Curl Inclinado Mancuerna",    3, 12, 12, 22),
                Ej("Fondos",                      3,  8,  0,  0)    // peso corporal
            )
        )
    )

    // ── Punto de entrada ────────────────────────────────────────────────────

    suspend fun seedIfNeeded(uid: String) {
        val db = FirebaseFirestore.getInstance()
        val perfilRef = db.collection("usuarios").document(uid)
            .collection("perfil").document("datos")

        val snap = withContext(Dispatchers.IO) { perfilRef.get().await() }
        if (snap.getBoolean("seeded") == true) {
            println("ℹ️ Seed ya ejecutado, se omite.")
            return
        }

        println("⏳ Iniciando seed…")

        // 1. Crear rutinas y recoger sus IDs
        val rutinaIds = mutableMapOf<String, String>()
        for (rutina in rutinas) {
            val ejerciciosMap = rutina.ejercicios.map { ej ->
                mapOf(
                    "ejercicioId"  to "",
                    "nombre"       to ej.nombre,
                    "series"       to ej.series,
                    "repeticiones" to ej.repsTarget,
                    "imagenUrl"    to ""
                )
            }
            val data = mapOf(
                "nombre"        to rutina.nombre,
                "dia"           to rutina.dia,
                "color"         to rutina.colorHex,
                "ejercicios"    to ejerciciosMap,
                "fechaCreacion" to Timestamp.now()
            )
            val ref = withContext(Dispatchers.IO) {
                db.collection("usuarios").document(uid)
                    .collection("rutinas").add(data).await()
            }
            rutinaIds[rutina.nombre] = ref.id
            println("✅ Rutina '${rutina.nombre}' → ${ref.id}")
        }

        // 2. Generar 60 entrenamientos (5 rutinas × 12 semanas atrás)
        for (semanaAtras in 1..12) {
            for (rutina in rutinas) {
                val rutinaId = rutinaIds[rutina.nombre] ?: continue
                val fecha = fechaParaDia(rutina.dia, semanaAtras)

                val ejerciciosConSeries = rutina.ejercicios.map { ej ->
                    mapOf(
                        "nombre" to ej.nombre,
                        "series" to (1..ej.series).map {
                            val peso = if (ej.pesoMin == 0) "0"
                                       else Random.nextInt(ej.pesoMin, ej.pesoMax + 1).toString()
                            val reps = Random.nextInt(
                                maxOf(1, ej.repsTarget - 1),
                                ej.repsTarget + 2
                            ).toString()
                            mapOf("peso" to peso, "repeticiones" to reps)
                        }
                    )
                }

                val notasOpciones = listOf(
                    "", "", "",
                    "Buen entreno, me sentí fuerte.",
                    "Un poco cansado hoy.",
                    "Subí peso en el primer ejercicio.",
                    "Todo controlado.",
                    ""
                )

                val data = mapOf(
                    "rutinaId"         to rutinaId,
                    "rutinaNombre"     to rutina.nombre,
                    "color"            to rutina.colorHex,
                    "fecha"            to Timestamp(fecha.time / 1000, 0),
                    "duracionSegundos" to Random.nextLong(2400L, 5400L),
                    "notas"            to notasOpciones.random(),
                    "ejercicios"       to ejerciciosConSeries
                )

                withContext(Dispatchers.IO) {
                    db.collection("usuarios").document(uid)
                        .collection("entrenamientos").add(data).await()
                }
            }
        }
        println("✅ 60 entrenamientos creados.")

        // 3. Generar 14 registros de peso corporal (una vez por semana)
        var pesoActual = 76.0 + Random.nextDouble(-3.0, 3.0)
        val pesoRef = db.collection("usuarios").document(uid).collection("peso")
        for (semanaAtras in 14 downTo 1) {
            pesoActual = (pesoActual + Random.nextDouble(-0.4, 0.4)).coerceIn(50.0, 150.0)
            val fecha = fechaParaDia("Lunes", semanaAtras)
            val data = mapOf(
                "fecha" to Timestamp(fecha.time / 1000, 0),
                "peso"  to Math.round(pesoActual * 10) / 10.0
            )
            withContext(Dispatchers.IO) { pesoRef.add(data).await() }
        }
        println("✅ 14 registros de peso creados.")

        // 4. Marcar como ejecutado
        withContext(Dispatchers.IO) {
            try {
                perfilRef.update("seeded", true).await()
            } catch (_: Exception) {
                perfilRef.set(mapOf("seeded" to true)).await()
            }
        }
        println("✅ Seed completo.")
    }



    // ── Helper de fecha ─────────────────────────────────────────────────────

    private fun fechaParaDia(dia: String, semanasAtras: Int): java.util.Date {
        val cal = Calendar.getInstance()
        val diaSemana = when (dia) {
            "Lunes"     -> Calendar.MONDAY
            "Martes"    -> Calendar.TUESDAY
            "Miércoles" -> Calendar.WEDNESDAY
            "Jueves"    -> Calendar.THURSDAY
            "Viernes"   -> Calendar.FRIDAY
            "Sábado"    -> Calendar.SATURDAY
            "Domingo"   -> Calendar.SUNDAY
            else        -> Calendar.MONDAY
        }
        cal.add(Calendar.WEEK_OF_YEAR, -semanasAtras)
        cal.set(Calendar.DAY_OF_WEEK, diaSemana)
        cal.set(Calendar.HOUR_OF_DAY, Random.nextInt(8, 21))
        cal.set(Calendar.MINUTE, Random.nextInt(0, 60))
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }
}
