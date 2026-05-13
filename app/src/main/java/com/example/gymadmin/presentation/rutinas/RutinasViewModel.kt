package com.example.gymadmin.presentation.rutinas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.RutinasRepository
import com.example.gymadmin.model.RutinaItem
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel de la pantalla de rutinas.
 * Mantiene en tiempo real la lista de rutinas del alumno escuchando Firestore.
 */
class RutinasViewModel : ViewModel() {

    private val repository = RutinasRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _rutinas = MutableStateFlow<List<RutinaItem>>(emptyList())
    /** Lista de rutinas del alumno actualizada en tiempo real */
    val rutinas: StateFlow<List<RutinaItem>> = _rutinas

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        // Inicia la escucha en tiempo real del Flow de rutinas del alumno.
        // Cada vez que cambia algo en Firestore, _rutinas se actualiza automáticamente.
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: return@launch
            repository.obtenerRutinasFlow(uid)
                .catch { _error.value = "Error al cargar las rutinas" }
                .collect { rutinas ->
                    _rutinas.value = rutinas
                    _isLoading.value = false
                }
        }
    }

    /**
     * Elimina una rutina de Firestore por su ID.
     * No necesita actualizar la lista manualmente porque el snapshot listener
     * detecta el cambio y emite la lista actualizada automáticamente.
     */
    fun eliminarRutina(rutinaId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val exito = withContext(Dispatchers.IO) {
                repository.eliminarRutina(uid, rutinaId)
            }
            if (!exito) {
                _error.value = "Error al eliminar la rutina"
            }
        }
    }

    /** Limpia el mensaje de error actual */
    fun clearError() { _error.value = null }
}
