package com.example.gymadmin.data

import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.model.EjercicioResultado
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

/**
 * Repositorio que gestiona las operaciones de Firestore
 * relacionadas con la creación de rutinas y el catálogo de ejercicios.
 */
class CrearRutinaRepository {
    private val db: FirebaseFirestore = Firebase.firestore

    /**
     * Descarga la colección global "ejercicios" de Firestore (catálogo compartido).
     * Mapea cada documento a EjercicioResultado y filtra los que no tengan nombre.
     * Propaga excepciones para que el ViewModel pueda mostrar el error real.
     */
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

    /**
     * Crea un nuevo documento en la subcolección "rutinas" del alumno con
     * nombre, día de la semana, color y la lista de ejercicios con sus
     * series y repeticiones programadas.
     * Devuelve true si se guardó correctamente, false si hubo algún error.
     */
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
