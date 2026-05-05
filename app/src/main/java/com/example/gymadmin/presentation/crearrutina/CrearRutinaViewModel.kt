package com.example.gymadmin.presentation.crearrutina

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.CrearRutinaRepository
import com.example.gymadmin.model.EjercicioEnRutina
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CrearRutinaViewModel : ViewModel() {

    private val repository = CrearRutinaRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _nombreRutina = MutableStateFlow("")
    val nombreRutina: StateFlow<String> = _nombreRutina

    private val _diaSeleccionado = MutableStateFlow("Sin día fijo")
    val diaSeleccionado: StateFlow<String> = _diaSeleccionado

    private val _ejerciciosEnRutina = MutableStateFlow<List<EjercicioEnRutina>>(emptyList())
    val ejerciciosEnRutina: StateFlow<List<EjercicioEnRutina>> = _ejerciciosEnRutina

    private val _queryBusqueda = MutableStateFlow("")
    val queryBusqueda: StateFlow<String> = _queryBusqueda

    private val _resultadosBusqueda = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val resultadosBusqueda: StateFlow<List<Pair<String, String>>> = _resultadosBusqueda

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun onNombreChange(value: String) { _nombreRutina.value = value }
    fun onDiaChange(value: String) { _diaSeleccionado.value = value }
    fun onQueryChange(value: String) { _queryBusqueda.value = value }

    fun buscarEjercicios() {
        val query = _queryBusqueda.value.trim()
        if (query.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            _resultadosBusqueda.value = withContext(Dispatchers.IO) {
                repository.buscarEjercicios(query)
            }
            _isLoading.value = false
        }
    }

    fun agregarEjercicio(ejercicioId: String, nombre: String, series: Int, repeticiones: Int) {
        _ejerciciosEnRutina.value = _ejerciciosEnRutina.value + EjercicioEnRutina(
            ejercicioId = ejercicioId,
            nombre = nombre,
            series = series,
            repeticiones = repeticiones
        )
        _resultadosBusqueda.value = emptyList()
        _queryBusqueda.value = ""
    }

    fun eliminarEjercicio(ejercicio: EjercicioEnRutina) {
        _ejerciciosEnRutina.value = _ejerciciosEnRutina.value - ejercicio
    }

    fun guardarRutina() {
        val uid = auth.currentUser?.uid ?: run {
            _error.value = "Usuario no autenticado"
            return
        }
        val nombre = _nombreRutina.value.trim()
        if (nombre.isBlank()) {
            _error.value = "El nombre de la rutina no puede estar vacío"
            return
        }
        if (_ejerciciosEnRutina.value.isEmpty()) {
            _error.value = "Añade al menos un ejercicio"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val exito = withContext(Dispatchers.IO) {
                repository.guardarRutina(
                    uid = uid,
                    nombre = nombre,
                    dia = _diaSeleccionado.value,
                    ejercicios = _ejerciciosEnRutina.value
                )
            }
            _isLoading.value = false
            if (exito) {
                limpiarFormulario()
                _guardadoExitoso.value = true
            } else {
                _error.value = "Error al guardar la rutina. Inténtalo de nuevo"
            }
        }
    }

    fun clearError() { _error.value = null }
    fun clearGuardadoExitoso() { _guardadoExitoso.value = false }

    private fun limpiarFormulario() {
        _nombreRutina.value = ""
        _diaSeleccionado.value = "Sin día fijo"
        _ejerciciosEnRutina.value = emptyList()
        _queryBusqueda.value = ""
        _resultadosBusqueda.value = emptyList()
    }
}