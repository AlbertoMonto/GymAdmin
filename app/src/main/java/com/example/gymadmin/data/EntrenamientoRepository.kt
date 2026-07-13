package com.example.gymadmin.data

import android.util.Log
import com.example.gymadmin.model.EjercicioSesion
import com.example.gymadmin.model.EntrenamientoItem
import com.example.gymadmin.model.EntrenamientoSerie
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Datos de una rutina necesarios para iniciar un entrenamiento */
data class RutinaInfo(val nombre: String, val color: String, val ejercicios: List<EjercicioSesion>)

/**
 * Repositorio que gestiona todas las operaciones de Firestore
 * relacionadas con los entrenamientos del alumno.
 */
class EntrenamientoRepository {
    private val db = Firebase.firestore

    /**
     * Obtiene de Firestore el documento de una rutina concreta del alumno.
     * Devuelve su nombre, color y lista de ejercicios con series vacías
     * listas para ser rellenadas durante el entrenamiento.
     * Si ocurre un error devuelve un RutinaInfo vacío en lugar de lanzar excepción.
     */
    suspend fun obtenerEjerciciosRutina(uid: String, rutinaId: String): RutinaInfo {
        return try {
            val doc = db.collection("usuarios")
                .document(uid)
                .collection("rutinas")
                .document(rutinaId)
                .get()
                .await()
            val nombre = doc.getString("nombre") ?: ""
            val color = doc.getString("color") ?: "#FF6B00"
            @Suppress("UNCHECKED_CAST")
            val ejerciciosRaw = doc.get("ejercicios") as? List<Map<String, Any>> ?: emptyList()
            val ejercicios = ejerciciosRaw.map { map ->
                val seriesCount = ((map["series"] as? Long)?.toInt() ?: 1).coerceAtLeast(1)
                val repsObj = (map["repeticiones"] as? Long)?.toInt() ?: 0
                EjercicioSesion(
                    nombre = map["nombre"] as? String ?: "",
                    // Crea N series vacías según las series programadas en la rutina
                    series = List(seriesCount) { EntrenamientoSerie(repsObjetivo = repsObj) }
                )
            }
            RutinaInfo(nombre, color, ejercicios)
        } catch (e: Exception) {
            RutinaInfo("", "#FF6B00", emptyList())
        }
    }

    /**
     * Crea un nuevo documento en la subcolección "entrenamientos" del alumno
     * con todos los datos de la sesión (ejercicios, series, duración, notas).
     * Devuelve true si se guardó correctamente, false si hubo algún error.
     */
    suspend fun guardarEntrenamiento(uid: String, data: Map<String, Any>): Boolean {
        return try {
            db.collection("usuarios")
                .document(uid)
                .collection("entrenamientos")
                .add(data)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Elimina un documento concreto de la subcolección "entrenamientos" del alumno.
     * Devuelve true si se eliminó correctamente, false si hubo algún error.
     */
    suspend fun borrarEntrenamiento(uid: String, id: String): Boolean {
        return try {
            db.collection("usuarios")
                .document(uid)
                .collection("entrenamientos")
                .document(id)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Abre un listener en tiempo real sobre la subcolección "entrenamientos"
     * ordenada por fecha descendente (más reciente primero).
     * Cada vez que hay un cambio en Firestore emite la lista completa actualizada.
     * Al cancelar el Flow elimina el listener automáticamente (awaitClose).
     */
    fun obtenerHistorialFlow(uid: String): Flow<List<EntrenamientoItem>> = callbackFlow {
        val listener = db.collection("usuarios")
            .document(uid)
            .collection("entrenamientos")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val lista = snapshot?.documents?.map { doc -> mapDocAEntrenamiento(doc) } ?: emptyList()
                trySend(lista)
            }
        // Elimina el listener de Firestore cuando el Flow se cancela
        awaitClose { listener.remove() }
    }

    /**
     * Obtiene la última sesión completada de una rutina concreta (una sola consulta,
     * ordenada por fecha desc con limit 1). Se usa para precargar los placeholders de
     * peso/reps con lo registrado la vez anterior. Devuelve null si no hay sesión previa
     * o si ocurre algún error.
     */
    suspend fun obtenerUltimaSesion(uid: String, rutinaId: String): EntrenamientoItem? {
        return try {
            val snapshot = db.collection("usuarios")
                .document(uid)
                .collection("entrenamientos")
                .whereEqualTo("rutinaId", rutinaId)
                .orderBy("fecha", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()
            snapshot.documents.firstOrNull()?.let { mapDocAEntrenamiento(it) }
        } catch (e: Exception) {
            Log.e("EntrenamientoRepository", "Error al obtener la última sesión de la rutina $rutinaId", e)
            null
        }
    }

    /** Convierte un documento de la subcolección "entrenamientos" en un EntrenamientoItem. */
    private fun mapDocAEntrenamiento(doc: DocumentSnapshot): EntrenamientoItem {
        @Suppress("UNCHECKED_CAST")
        val ejerciciosRaw = doc.get("ejercicios") as? List<Map<String, Any>> ?: emptyList()
        val ejercicios = ejerciciosRaw.map { ejMap ->
            @Suppress("UNCHECKED_CAST")
            val seriesRaw = ejMap["series"] as? List<Map<String, Any>> ?: emptyList()
            EjercicioSesion(
                nombre = ejMap["nombre"] as? String ?: "",
                series = seriesRaw.map { serieMap ->
                    EntrenamientoSerie(
                        peso = serieMap["peso"] as? String ?: "",
                        repeticiones = serieMap["repeticiones"] as? String ?: ""
                    )
                }
            )
        }
        return EntrenamientoItem(
            id = doc.id,
            rutinaId = doc.getString("rutinaId") ?: "",
            rutinaNombre = doc.getString("rutinaNombre") ?: "",
            fecha = doc.getTimestamp("fecha"),
            duracionSegundos = doc.getLong("duracionSegundos") ?: 0L,
            ejercicios = ejercicios,
            color = doc.getString("color") ?: "#FF6B00"
        )
    }
}
