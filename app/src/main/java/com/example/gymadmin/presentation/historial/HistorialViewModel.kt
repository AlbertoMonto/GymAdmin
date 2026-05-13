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

/**
 * ViewModel de la pantalla de historial de entrenamientos.
 * Mantiene en tiempo real la lista de entrenamientos del alumno
 * escuchando los cambios en Firestore mediante un Flow.
 */
class HistorialViewModel : ViewModel() {

    private val repository = EntrenamientoRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _entrenamientos = MutableStateFlow<List<EntrenamientoItem>>(emptyList())
    /** Lista de entrenamientos ordenada por fecha descendente (más reciente primero) */
    val entrenamientos: StateFlow<List<EntrenamientoItem>> = _entrenamientos

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        // Inicia la escucha en tiempo real del historial de entrenamientos.
        // Cada vez que el alumno guarda un nuevo entrenamiento, la lista se actualiza sola.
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

    /**
     * Elimina un entrenamiento del historial en Firestore por su ID.
     * La lista se actualiza automáticamente gracias al snapshot listener activo.
     */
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

    /** Limpia el mensaje de error actual */
    fun clearError() { _error.value = null }
}
