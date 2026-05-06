package com.example.gymadmin.data

import com.example.gymadmin.model.EjercicioSesion
import com.example.gymadmin.model.EntrenamientoItem
import com.example.gymadmin.model.EntrenamientoSerie
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

data class RutinaInfo(val nombre: String, val color: String, val ejercicios: List<EjercicioSesion>)

class EntrenamientoRepository {
    private val db = Firebase.firestore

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
                    series = List(seriesCount) { EntrenamientoSerie(repsObjetivo = repsObj) }
                )
            }
            RutinaInfo(nombre, color, ejercicios)
        } catch (e: Exception) {
            RutinaInfo("", "#FF6B00", emptyList())
        }
    }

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
                val lista = snapshot?.documents?.map { doc ->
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
                    EntrenamientoItem(
                        id = doc.id,
                        rutinaId = doc.getString("rutinaId") ?: "",
                        rutinaNombre = doc.getString("rutinaNombre") ?: "",
                        fecha = doc.getTimestamp("fecha"),
                        duracionSegundos = doc.getLong("duracionSegundos") ?: 0L,
                        ejercicios = ejercicios,
                        color = doc.getString("color") ?: "#FF6B00"
                    )
                } ?: emptyList()
                trySend(lista)
            }
        awaitClose { listener.remove() }
    }
}
