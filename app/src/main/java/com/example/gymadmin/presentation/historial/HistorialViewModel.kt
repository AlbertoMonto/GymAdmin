package com.example.gymadmin.presentation.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.EntrenamientoRepository
import com.example.gymadmin.model.EntrenamientoItem
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistorialViewModel : ViewModel() {

    private val repository = EntrenamientoRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _entrenamientos = MutableStateFlow<List<EntrenamientoItem>>(emptyList())
    val entrenamientos: StateFlow<List<EntrenamientoItem>> = _entrenamientos

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: return@launch
            repository.obtenerHistorialFlow(uid)
                .catch { _error.value = "Error al cargar el historial" }
                .collect { lista ->
                    _entrenamientos.value = lista
                    _isLoading.value = false
                }
        }
    }

    fun borrarEntrenamiento(id: String) {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: return@launch
            try {
                withContext(Dispatchers.IO) {
                    repository.borrarEntrenamiento(uid, id)
                }
            } catch (_: Exception) {
                _error.value = "Error al eliminar el entrenamiento"
            }
        }
    }

    fun clearError() { _error.value = null }
}
