package com.example.gymadmin.data

import com.example.gymadmin.model.EntrenamientoSerie
import com.example.gymadmin.model.MejorE1RM
import com.example.gymadmin.model.ResumenMensual
import com.example.gymadmin.model.ResumenRutina
import com.example.gymadmin.util.MesUtil
import com.example.gymadmin.util.aSerieValida
import com.example.gymadmin.util.e1RM
import com.example.gymadmin.util.volumen
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date

/**
 * Repositorio del resumen mensual de progreso.
 * Un mes ya cerrado (anterior al actual) es inmutable -ningún entrenamiento se guarda con
 * fecha pasada- así que su resumen se calcula una sola vez y se cachea en
 * usuarios/{uid}/resumenesMensuales/{yyyyMM}. El mes en curso se recalcula siempre en vivo.
 *
 * Los PRs de un mes M se calculan comparando contra el máximo histórico de los meses
 * estrictamente anteriores a M, leído de sus resúmenes ya cacheados (nunca de una colección
 * de récords aparte, para que el resultado no dependa del orden en que se pidan los meses).
 * Si al pedir M faltan resúmenes de meses anteriores, se generan primero en orden cronológico.
 */
class ResumenMensualRepository {
    private val db = Firebase.firestore

    /**
     * Devuelve el resumen del mes pedido junto con la lista cronológica completa de resúmenes
     * de los meses estrictamente anteriores (ya sea recuperados de caché o recién generados por
     * el backfill). El llamador reutiliza esa lista para tendencias y para la métrica de
     * ejercicios estancados, sin tener que volver a leer Firestore.
     */
    suspend fun obtenerResumenMesConHistorico(uid: String, yyyyMM: String): Pair<ResumenMensual, List<ResumenMensual>> {
        val actual = MesUtil.yyyyMMActual()

        if (yyyyMM < actual) {
            obtenerCache(uid, yyyyMM)?.let { cache ->
                val previos = obtenerHistoricoCacheado(uid, yyyyMM)
                return cache to previos
            }
        }

        val primerMes = obtenerPrimerMesConDatos(uid)
            ?: return ResumenMensual(yyyyMM = yyyyMM) to emptyList()

        if (yyyyMM < primerMes) {
            return ResumenMensual(yyyyMM = yyyyMM) to emptyList()
        }

        // Backfill cronológico: genera (o recupera de caché) todos los meses previos al pedido
        val mesesPrevios = MesUtil.listaMesesEntre(primerMes, yyyyMM).dropLast(1)
        val resumenesPrevios = mutableListOf<ResumenMensual>()
        for (mes in mesesPrevios) {
            val resumen = obtenerCache(uid, mes)
                ?: calcularResumenMes(uid, mes, resumenesPrevios).also { guardarCache(uid, it) }
            resumenesPrevios += resumen
        }

        val resumenObjetivo = calcularResumenMes(uid, yyyyMM, resumenesPrevios)
        if (yyyyMM < actual) {
            guardarCache(uid, resumenObjetivo)
        }
        return resumenObjetivo to resumenesPrevios
    }

    /** Recupera de caché los meses estrictamente anteriores a [yyyyMM] (asume que ya existen). */
    private suspend fun obtenerHistoricoCacheado(uid: String, yyyyMM: String): List<ResumenMensual> {
        val primerMes = obtenerPrimerMesConDatos(uid) ?: return emptyList()
        if (yyyyMM <= primerMes) return emptyList()
        val meses = MesUtil.listaMesesEntre(primerMes, yyyyMM).dropLast(1)
        return meses.mapNotNull { obtenerCache(uid, it) }
    }

    /**
     * Ejercicios entrenados en los últimos 28 días cuyo mejor e1RM en esa ventana NO supera
     * su mejor e1RM en la ventana anterior (días 29-56). Es una comparación ventana-contra-ventana,
     * no contra el récord histórico: un ejercicio puede tener su e1RM histórico más alto de hace
     * un año y aun así contar como estancado si las últimas 4 semanas no mejoraron sobre las 4
     * anteriores. Una sola query cubre ambas ventanas (56 días) y se particiona en memoria por fecha.
     */
    suspend fun obtenerEjerciciosEstancados(uid: String): List<String> {
        val hace28Dias = Timestamp(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -28) }.time)
        val hace56Dias = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -56) }.time

        val docs = db.collection("usuarios").document(uid).collection("entrenamientos")
            .whereGreaterThanOrEqualTo("fecha", Timestamp(hace56Dias))
            .get()
            .await()
            .documents

        val mejorVentanaReciente = linkedMapOf<String, MejorE1RM>()
        val mejorVentanaAnterior = linkedMapOf<String, MejorE1RM>()

        docs.forEach { doc ->
            val fecha = doc.getTimestamp("fecha") ?: return@forEach
            val destino = if (fecha >= hace28Dias) mejorVentanaReciente else mejorVentanaAnterior

            val ejerciciosRaw = doc.get("ejercicios") as? List<Map<String, Any>> ?: emptyList()
            ejerciciosRaw.forEach { ejMap ->
                val nombreEjercicio = (ejMap["nombre"] as? String ?: "").trim()
                val nombreNormalizado = nombreEjercicio.lowercase()
                val seriesRaw = ejMap["series"] as? List<Map<String, Any>> ?: emptyList()
                seriesRaw.forEachIndexed { sIdx, serieMap ->
                    val serie = EntrenamientoSerie(
                        peso = serieMap["peso"] as? String ?: "",
                        repeticiones = serieMap["repeticiones"] as? String ?: ""
                    )
                    val valida = serie.aSerieValida("estancados/${doc.id}/$nombreEjercicio/serie$sIdx") ?: return@forEachIndexed
                    val e1rm = valida.e1RM()
                    val mejorActual = destino[nombreNormalizado]
                    if (mejorActual == null || e1rm > mejorActual.e1RM) {
                        destino[nombreNormalizado] = MejorE1RM(nombreNormalizado, nombreEjercicio, e1rm)
                    }
                }
            }
        }

        // Solo se marca estancado si hay dato en AMBAS ventanas: sin ventana anterior no hay
        // "mejora" que juzgar (podría ser la primera vez que se entrena, no un estancamiento).
        return mejorVentanaReciente.values.filter { reciente ->
            val anterior = mejorVentanaAnterior[reciente.nombreNormalizado] ?: return@filter false
            reciente.e1RM <= anterior.e1RM
        }.map { it.nombre }
    }

    /** Fecha (yyyyMM) del entrenamiento más antiguo de la cuenta, o null si nunca ha entrenado. */
    private suspend fun obtenerPrimerMesConDatos(uid: String): String? {
        val doc = db.collection("usuarios").document(uid).collection("entrenamientos")
            .orderBy("fecha", Query.Direction.ASCENDING)
            .limit(1)
            .get()
            .await()
            .documents
            .firstOrNull() ?: return null
        val fecha = doc.getTimestamp("fecha")?.toDate() ?: return null
        return MesUtil.yyyyMMDe(fecha)
    }

    private suspend fun obtenerCache(uid: String, yyyyMM: String): ResumenMensual? {
        val doc = db.collection("usuarios").document(uid)
            .collection("resumenesMensuales").document(yyyyMM)
            .get()
            .await()
        if (!doc.exists()) return null
        return parseResumen(doc)
    }

    private suspend fun guardarCache(uid: String, resumen: ResumenMensual) {
        val data = mapOf(
            "diasEntrenados" to resumen.diasEntrenados,
            "diasEntrenadosPorRutina" to resumen.diasEntrenadosPorRutina.associate { r ->
                r.rutinaId to mapOf("nombre" to r.nombre, "dias" to r.valor)
            },
            "volumenTotal" to resumen.volumenTotal,
            "volumenPorRutina" to resumen.volumenPorRutina.associate { r ->
                r.rutinaId to mapOf("nombre" to r.nombre, "volumen" to r.valor)
            },
            "mejorE1RMPorEjercicio" to resumen.mejorE1RMPorEjercicio.map { m ->
                mapOf("nombreNormalizado" to m.nombreNormalizado, "nombre" to m.nombre, "e1RM" to m.e1RM)
            },
            "duracionMediaMinutos" to resumen.duracionMediaMinutos,
            "pesoCorporalMedio" to resumen.pesoCorporalMedio,
            "prsDelMes" to resumen.prsDelMes,
            "esPrimerMesConDatos" to resumen.esPrimerMesConDatos
        )
        db.collection("usuarios").document(uid)
            .collection("resumenesMensuales").document(resumen.yyyyMM)
            .set(data)
            .await()
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseResumen(doc: DocumentSnapshot): ResumenMensual {
        val diasPorRutinaRaw = doc.get("diasEntrenadosPorRutina") as? Map<String, Map<String, Any>> ?: emptyMap()
        val diasEntrenadosPorRutina = diasPorRutinaRaw.map { (rutinaId, m) ->
            ResumenRutina(rutinaId, m["nombre"] as? String ?: "", (m["dias"] as? Number)?.toDouble() ?: 0.0)
        }
        val volumenPorRutinaRaw = doc.get("volumenPorRutina") as? Map<String, Map<String, Any>> ?: emptyMap()
        val volumenPorRutina = volumenPorRutinaRaw.map { (rutinaId, m) ->
            ResumenRutina(rutinaId, m["nombre"] as? String ?: "", (m["volumen"] as? Number)?.toDouble() ?: 0.0)
        }
        val mejorE1RMRaw = doc.get("mejorE1RMPorEjercicio") as? List<Map<String, Any>> ?: emptyList()
        val mejorE1RMPorEjercicio = mejorE1RMRaw.map { m ->
            MejorE1RM(
                nombreNormalizado = m["nombreNormalizado"] as? String ?: "",
                nombre = m["nombre"] as? String ?: "",
                e1RM = (m["e1RM"] as? Number)?.toDouble() ?: 0.0
            )
        }
        val prsDelMes = doc.get("prsDelMes") as? List<String> ?: emptyList()

        return ResumenMensual(
            yyyyMM = doc.id,
            diasEntrenados = (doc.getLong("diasEntrenados") ?: 0L).toInt(),
            diasEntrenadosPorRutina = diasEntrenadosPorRutina,
            volumenTotal = doc.getDouble("volumenTotal") ?: 0.0,
            volumenPorRutina = volumenPorRutina,
            mejorE1RMPorEjercicio = mejorE1RMPorEjercicio,
            duracionMediaMinutos = doc.getDouble("duracionMediaMinutos") ?: 0.0,
            pesoCorporalMedio = doc.getDouble("pesoCorporalMedio"),
            prsDelMes = prsDelMes,
            esPrimerMesConDatos = doc.getBoolean("esPrimerMesConDatos") ?: false
        )
    }

    /**
     * Calcula el resumen de un mes a partir de los datos en bruto de Firestore (una query de
     * rango sobre "entrenamientos" y otra sobre "peso"). [resumenesPrevios] es la lista
     * cronológica completa de resúmenes de los meses estrictamente anteriores, ya resueltos
     * (de caché o recién calculados), usada para decidir los PRs de este mes.
     */
    @Suppress("UNCHECKED_CAST")
    private suspend fun calcularResumenMes(
        uid: String,
        yyyyMM: String,
        resumenesPrevios: List<ResumenMensual>
    ): ResumenMensual {
        val (inicio, fin) = MesUtil.rangoMes(yyyyMM)
        val inicioTs = Timestamp(inicio)
        val finTs = Timestamp(fin)

        val entrenamientosDocs = db.collection("usuarios").document(uid).collection("entrenamientos")
            .whereGreaterThanOrEqualTo("fecha", inicioTs)
            .whereLessThan("fecha", finTs)
            .get()
            .await()
            .documents

        val pesoDocs = db.collection("usuarios").document(uid).collection("peso")
            .whereGreaterThanOrEqualTo("fecha", inicioTs)
            .whereLessThan("fecha", finTs)
            .get()
            .await()
            .documents

        val diasUnicos = mutableSetOf<String>()
        val diasPorRutina = linkedMapOf<String, MutableSet<String>>()
        val nombresRutina = mutableMapOf<String, String>()
        val volumenPorRutinaAcc = linkedMapOf<String, Double>()
        val mejorE1RMAcc = linkedMapOf<String, MejorE1RM>()
        var volumenTotal = 0.0
        var duracionTotalSegundos = 0L
        var duracionCount = 0

        entrenamientosDocs.forEach { doc ->
            val fecha = doc.getTimestamp("fecha")?.toDate() ?: return@forEach
            val diaKey = diaKeyDe(fecha)
            val rutinaId = doc.getString("rutinaId") ?: ""
            val rutinaNombre = doc.getString("rutinaNombre") ?: ""

            diasUnicos += diaKey
            if (rutinaId.isNotBlank()) {
                diasPorRutina.getOrPut(rutinaId) { mutableSetOf() }.add(diaKey)
                nombresRutina[rutinaId] = rutinaNombre
            }
            duracionTotalSegundos += doc.getLong("duracionSegundos") ?: 0L
            duracionCount++

            val ejerciciosRaw = doc.get("ejercicios") as? List<Map<String, Any>> ?: emptyList()
            ejerciciosRaw.forEach { ejMap ->
                val nombreEjercicio = (ejMap["nombre"] as? String ?: "").trim()
                val nombreNormalizado = nombreEjercicio.lowercase()
                val seriesRaw = ejMap["series"] as? List<Map<String, Any>> ?: emptyList()
                seriesRaw.forEachIndexed { sIdx, serieMap ->
                    val serie = EntrenamientoSerie(
                        peso = serieMap["peso"] as? String ?: "",
                        repeticiones = serieMap["repeticiones"] as? String ?: ""
                    )
                    val valida = serie.aSerieValida("$yyyyMM/${doc.id}/$nombreEjercicio/serie$sIdx") ?: return@forEachIndexed

                    val vol = valida.volumen()
                    volumenTotal += vol
                    if (rutinaId.isNotBlank()) {
                        volumenPorRutinaAcc[rutinaId] = (volumenPorRutinaAcc[rutinaId] ?: 0.0) + vol
                    }
                    if (nombreNormalizado.isNotBlank()) {
                        val e1rm = valida.e1RM()
                        val mejorActual = mejorE1RMAcc[nombreNormalizado]
                        if (mejorActual == null || e1rm > mejorActual.e1RM) {
                            mejorE1RMAcc[nombreNormalizado] = MejorE1RM(nombreNormalizado, nombreEjercicio, e1rm)
                        }
                    }
                }
            }
        }

        val pesosValidos = pesoDocs.mapNotNull { it.getDouble("peso") }
        val pesoCorporalMedio = if (pesosValidos.isNotEmpty()) pesosValidos.average() else null

        val diasEntrenadosPorRutina = diasPorRutina.map { (rutinaId, dias) ->
            ResumenRutina(rutinaId, nombresRutina[rutinaId] ?: "", dias.size.toDouble())
        }
        val volumenPorRutina = volumenPorRutinaAcc.map { (rutinaId, vol) ->
            ResumenRutina(rutinaId, nombresRutina[rutinaId] ?: "", vol)
        }

        // PR = supera el máximo de todos los meses anteriores para ese mismo ejercicio.
        // Sin meses anteriores (primer mes con datos de toda la cuenta) todo cuenta como PR,
        // pero la UI debe presentarlo como "primeros registros", no como mejoras (esPrimerMesConDatos).
        val esPrimerMes = resumenesPrevios.isEmpty()
        val prsDelMes = mejorE1RMAcc.values.filter { mejor ->
            val maxPrevio = resumenesPrevios
                .asSequence()
                .flatMap { it.mejorE1RMPorEjercicio.asSequence() }
                .filter { it.nombreNormalizado == mejor.nombreNormalizado }
                .maxOfOrNull { it.e1RM }
            maxPrevio == null || mejor.e1RM > maxPrevio
        }.map { it.nombre }

        return ResumenMensual(
            yyyyMM = yyyyMM,
            diasEntrenados = diasUnicos.size,
            diasEntrenadosPorRutina = diasEntrenadosPorRutina,
            volumenTotal = volumenTotal,
            volumenPorRutina = volumenPorRutina,
            mejorE1RMPorEjercicio = mejorE1RMAcc.values.toList(),
            duracionMediaMinutos = if (duracionCount > 0) (duracionTotalSegundos.toDouble() / duracionCount) / 60.0 else 0.0,
            pesoCorporalMedio = pesoCorporalMedio,
            prsDelMes = prsDelMes,
            esPrimerMesConDatos = esPrimerMes
        )
    }

    private fun diaKeyDe(date: Date): String {
        val c = Calendar.getInstance().apply { time = date }
        return "%04d%02d%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
    }
}
