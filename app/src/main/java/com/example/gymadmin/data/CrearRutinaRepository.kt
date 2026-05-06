package com.example.gymadmin.data

import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.model.EjercicioResultado
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class CrearRutinaRepository {
    private val db: FirebaseFirestore = Firebase.firestore

    // Propaga excepciones para que el ViewModel pueda mostrar el error real
    suspend fun obtenerTodosLosEjercicios(): List<EjercicioResultado> {
        return db.collection("ejercicios")
            .get()
            .await()
            .documents
            .map { doc ->
                EjercicioResultado(
                    id = doc.id,
                    nombre = doc.getString("nombre") ?: "",
                    musculo = doc.getString("musculoPrincipal") ?: "",
                    equipamiento = doc.getString("equipamiento") ?: "",
                    parteCuerpo = doc.getString("parteCuerpo") ?: "",
                    nombreOriginal = doc.getString("nombreOriginal") ?: ""
                )
            }
            .filter { it.nombre.isNotBlank() }
    }

    suspend fun guardarRutina(
        uid: String,
        nombre: String,
        dia: String,
        color: String,
        ejercicios: List<EjercicioEnRutina>
    ): Boolean {
        return try {
            val rutinaData = hashMapOf(
                "nombre" to nombre,
                "dia" to dia,
                "color" to color,
                "ejercicios" to ejercicios.map { ej ->
                    hashMapOf(
                        "ejercicioId" to ej.ejercicioId,
                        "nombre" to ej.nombre,
                        "series" to ej.series,
                        "repeticiones" to ej.repeticiones,
                        "imagenUrl" to ej.imagenUrl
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
