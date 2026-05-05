package com.example.gymadmin.data

import com.example.gymadmin.model.EjercicioEnRutina
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class CrearRutinaRepository {
    private val db: FirebaseFirestore = Firebase.firestore

    suspend fun buscarEjercicios(query: String): List<Pair<String, String>> {
        return try {
            db.collection("Ejercicios")
                .get()
                .await()
                .documents
                .filter { doc ->
                    (doc.getString("nombre") ?: "").contains(query, ignoreCase = true)
                }
                .map { doc -> doc.id to (doc.getString("nombre") ?: "") }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun guardarRutina(
        uid: String,
        nombre: String,
        dia: String,
        ejercicios: List<EjercicioEnRutina>
    ): Boolean {
        return try {
            val rutinaData = hashMapOf(
                "nombre" to nombre,
                "dia" to dia,
                "ejercicios" to ejercicios.map { ej ->
                    hashMapOf(
                        "ejercicioId" to ej.ejercicioId,
                        "nombre" to ej.nombre,
                        "series" to ej.series,
                        "repeticiones" to ej.repeticiones
                    )
                },
                "fechaCreacion" to Timestamp.now()
            )
            db.collection("usuarios")
                .document(uid)
                .collection("rutinas")
                .add(rutinaData)
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
}