package com.example.gymadmin.data

import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.model.RutinaItem
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class RutinasRepository {
    private val db = Firebase.firestore

    fun obtenerRutinasFlow(uid: String): Flow<List<RutinaItem>> = callbackFlow {
        val listener = db.collection("usuarios")
            .document(uid)
            .collection("rutinas")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val rutinas = snapshot?.documents?.map { doc ->
                    @Suppress("UNCHECKED_CAST")
                    val ejerciciosRaw = doc.get("ejercicios") as? List<Map<String, Any>> ?: emptyList()
                    val ejercicios = ejerciciosRaw.map { map ->
                        EjercicioEnRutina(
                            ejercicioId = map["ejercicioId"] as? String ?: "",
                            nombre = map["nombre"] as? String ?: "",
                            series = (map["series"] as? Long)?.toInt() ?: 0,
                            repeticiones = (map["repeticiones"] as? Long)?.toInt() ?: 0
                        )
                    }
                    RutinaItem(
                        id = doc.id,
                        nombre = doc.getString("nombre") ?: "",
                        dia = doc.getString("dia") ?: "",
                        ejercicios = ejercicios
                    )
                } ?: emptyList()
                trySend(rutinas)
            }
        awaitClose { listener.remove() }
    }

    suspend fun eliminarRutina(uid: String, rutinaId: String): Boolean {
        return try {
            db.collection("usuarios")
                .document(uid)
                .collection("rutinas")
                .document(rutinaId)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
}
