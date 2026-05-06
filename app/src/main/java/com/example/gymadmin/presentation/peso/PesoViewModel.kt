package com.example.gymadmin.presentation.peso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

data class RegistroPeso(
    val id: String,
    val fecha: Timestamp,
    val peso: Double
)

class PesoViewModel : ViewModel() {

    private val db = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    private val _registros = MutableStateFlow<List<RegistroPeso>>(emptyList())
    val registros: StateFlow<List<RegistroPeso>> = _registros

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso

    init { cargarRegistros() }

    private fun cargarRegistros() {
        val uid = auth.currentUser?.uid ?: run { _isLoading.value = false; return }
        db.collection("usuarios").document(uid).collection("peso")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, err ->
                if (err != null) { _isLoading.value = false; return@addSnapshotListener }
                _registros.value = snapshot?.documents?.mapNotNull { doc ->
                    val fecha = doc.getTimestamp("fecha") ?: return@mapNotNull null
                    val peso = doc.getDouble("peso") ?: return@mapNotNull null
                    RegistroPeso(id = doc.id, fecha = fecha, peso = peso)
                } ?: emptyList()
                _isLoading.value = false
            }
    }

    fun guardarPeso(pesoKg: Double) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val data = mapOf(
                    "fecha" to Timestamp.now(),
                    "peso" to pesoKg
                )
                withContext(Dispatchers.IO) {
                    db.collection("usuarios").document(uid)
                        .collection("peso")
                        .add(data)
                        .await()
                }
                _guardadoExitoso.value = true
            } catch (e: Exception) {
                _error.value = "Error al guardar el peso"
            }
        }
    }

    fun eliminarRegistro(id: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    db.collection("usuarios").document(uid)
                        .collection("peso").document(id)
                        .delete().await()
                }
            } catch (e: Exception) {
                _error.value = "Error al eliminar el registro"
            }
        }
    }

    fun clearGuardadoExitoso() { _guardadoExitoso.value = false }
    fun clearError() { _error.value = null }
}
