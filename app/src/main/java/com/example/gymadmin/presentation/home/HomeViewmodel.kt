package com.example.gymadmin.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.util.SeedData
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class UltimoEntrenamientoResumen(
    val rutinaId: String,
    val rutinaNombre: String,
    val rutinaColor: String,
    val fecha: Timestamp?,
    val duracionSegundos: Long
)

/**
 * ViewModel de la pantalla de inicio (Home).
 * Muestra el saludo al alumno y el resumen del último entrenamiento por rutina.
 */
class HomeViewmodel : ViewModel() {

    private val db = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    /**
     * Nombre a mostrar en el saludo de la pantalla de inicio.
     * Prioridad: displayName de Firebase → parte del email antes del @ → "Atleta".
     */
    val nombreUsuario: String = auth.currentUser?.displayName?.ifBlank { null }
        ?: auth.currentUser?.email?.substringBefore("@")
        ?: "Atleta"

    private val _ultimosEntrenamientos = MutableStateFlow<List<UltimoEntrenamientoResumen>>(emptyList())
    /** Lista con el entrenamiento más reciente de cada rutina distinta */
    val ultimosEntrenamientos: StateFlow<List<UltimoEntrenamientoResumen>> = _ultimosEntrenamientos

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            viewModelScope.launch {
                // Puebla datos de prueba si el usuario es nuevo (solo la primera vez)
                //SeedData.seedIfNeeded(uid)
            }
        }
        cargarUltimosEntrenamientos()
    }

    /**
     * Consulta los últimos 50 entrenamientos del alumno ordenados por fecha descendente.
     * De todos ellos, se queda solo con el más reciente de cada rutina distinta,
     * para mostrar en el home el resumen de "última vez que entrenaste cada rutina".
     */
    private fun cargarUltimosEntrenamientos() {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: run { _isLoading.value = false; return@launch }
            try {
                val docs = withContext(Dispatchers.IO) {
                    db.collection("usuarios").document(uid)
                        .collection("entrenamientos")
                        .orderBy("fecha", Query.Direction.DESCENDING)
                        .limit(50)
                        .get()
                        .await()
                        .documents
                }
                // Agrupa por rutinaId y se queda solo con el primero de cada grupo (el más reciente)
                val byRutina = linkedMapOf<String, UltimoEntrenamientoResumen>()
                docs.forEach { doc ->
                    val rutinaId = doc.getString("rutinaId") ?: return@forEach
                    if (!byRutina.containsKey(rutinaId)) {
                        byRutina[rutinaId] = UltimoEntrenamientoResumen(
                            rutinaId = rutinaId,
                            rutinaNombre = doc.getString("rutinaNombre") ?: "",
                            rutinaColor = doc.getString("color") ?: "#FF6B00",
                            fecha = doc.getTimestamp("fecha"),
                            duracionSegundos = doc.getLong("duracionSegundos") ?: 0L
                        )
                    }
                }
                _ultimosEntrenamientos.value = byRutina.values.toList()
            } catch (_: Exception) {
                // Si falla, muestra estado vacío sin mostrar error al usuario
            }
            _isLoading.value = false
        }
    }
}
