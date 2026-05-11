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

class HomeViewmodel : ViewModel() {

    private val db = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    val nombreUsuario: String = auth.currentUser?.displayName?.ifBlank { null }
        ?: auth.currentUser?.email?.substringBefore("@")
        ?: "Atleta"

    private val _ultimosEntrenamientos = MutableStateFlow<List<UltimoEntrenamientoResumen>>(emptyList())
    val ultimosEntrenamientos: StateFlow<List<UltimoEntrenamientoResumen>> = _ultimosEntrenamientos

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            viewModelScope.launch {
                SeedData.seedIfNeeded(uid)
            }
        }
        cargarUltimosEntrenamientos()
    }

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
                // Keep only the most recent workout per routine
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
                // show empty state silently
            }
            _isLoading.value = false
        }
    }
}
