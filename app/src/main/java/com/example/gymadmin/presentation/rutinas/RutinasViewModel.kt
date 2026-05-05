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

class RutinasViewModel : ViewModel() {

    private val repository = RutinasRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _rutinas = MutableStateFlow<List<RutinaItem>>(emptyList())
    val rutinas: StateFlow<List<RutinaItem>> = _rutinas

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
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

    fun eliminarRutina(rutinaId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val exito = withContext(Dispatchers.IO) {
                repository.eliminarRutina(uid, rutinaId)
            }
            if (!exito) {
                _error.value = "Error al eliminar la rutina"
            }
            // La lista se actualiza sola por el snapshot listener
        }
    }

    fun clearError() { _error.value = null }
}
