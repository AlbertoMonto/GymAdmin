package com.example.gymadmin.presentation.crearrutina

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.CrearRutinaRepository
import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.model.EjercicioResultado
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

    private val _colorSeleccionado = MutableStateFlow("#FF6B00")
    val colorSeleccionado: StateFlow<String> = _colorSeleccionado

    private val _ejerciciosEnRutina = MutableStateFlow<List<EjercicioEnRutina>>(emptyList())
    val ejerciciosEnRutina: StateFlow<List<EjercicioEnRutina>> = _ejerciciosEnRutina

    private val _todosLosEjercicios = MutableStateFlow<List<EjercicioResultado>>(emptyList())

    private val _queryBusqueda = MutableStateFlow("")
    val queryBusqueda: StateFlow<String> = _queryBusqueda

    private val _muscloFiltro = MutableStateFlow("Todos")
    val muscloFiltro: StateFlow<String> = _muscloFiltro

    private val _resultadosBusqueda = MutableStateFlow<List<EjercicioResultado>>(emptyList())
    val resultadosBusqueda: StateFlow<List<EjercicioResultado>> = _resultadosBusqueda

    private val _isLoadingEjercicios = MutableStateFlow(false)
    val isLoadingEjercicios: StateFlow<Boolean> = _isLoadingEjercicios

    private val _ejerciciosCargados = MutableStateFlow(0)
    val ejerciciosCargados: StateFlow<Int> = _ejerciciosCargados

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        cargarEjercicios()
    }

    private fun cargarEjercicios() {
        viewModelScope.launch {
            _isLoadingEjercicios.value = true
            try {
                val lista = withContext(Dispatchers.IO) {
                    repository.obtenerTodosLosEjercicios()
                }
                _todosLosEjercicios.value = lista
                _ejerciciosCargados.value = lista.size
            } catch (e: Exception) {
                _error.value = "Error al cargar ejercicios: ${e.message}"
            }
            _isLoadingEjercicios.value = false
            aplicarFiltros()
        }
    }

    fun onNombreChange(value: String) { _nombreRutina.value = value }
    fun onDiaChange(value: String) { _diaSeleccionado.value = value }
    fun onColorChange(hex: String) { _colorSeleccionado.value = hex }

    fun onQueryChange(value: String) {
        _queryBusqueda.value = value
        aplicarFiltros()
    }

    fun onMuscloFiltroChange(musculo: String) {
        _muscloFiltro.value = musculo
        aplicarFiltros()
    }

    private fun aplicarFiltros() {
        val query = _queryBusqueda.value.trim()
        val musculo = _muscloFiltro.value
        val todos = _todosLosEjercicios.value

        if (query.length < 2 && musculo == "Todos") {
            _resultadosBusqueda.value = emptyList()
            return
        }

        val porNombre = if (query.length >= 2)
            todos.filter { it.nombre.contains(query, ignoreCase = true) }
        else todos

        val resultado = if (musculo == "Todos") {
            porNombre
        } else {
            val keywords = MUSCULO_KEYWORDS[musculo] ?: listOf(musculo.lowercase())
            porNombre.filter { ej ->
                keywords.any { kw ->
                    ej.musculo.contains(kw, ignoreCase = true) ||
                    ej.parteCuerpo.contains(kw, ignoreCase = true)
                }
            }
        }

        _resultadosBusqueda.value = resultado.take(20)
    }

    companion object {
        private val MUSCULO_KEYWORDS = mapOf(
            "Pecho"    to listOf("pecho", "pectoral"),
            "Espalda"  to listOf("espalda", "dorsal", "lat", "trapecio", "romboid"),
            "Bíceps"   to listOf("bíceps", "bicep"),
            "Tríceps"  to listOf("tríceps", "tricep"),
            "Hombros"  to listOf("hombro", "deltoid"),
            "Piernas"  to listOf("cuádr", "isquio", "pantorr", "pierna", "femor", "tibial", "gemelo"),
            "Glúteos"  to listOf("glút", "glute"),
            "Core"     to listOf("abdomin", "cintura", "oblicuo", "lumbar", "core", "transvers")
        )
    }

    fun agregarEjercicio(ejercicio: EjercicioResultado, series: Int, repeticiones: Int) {
        _ejerciciosEnRutina.value = _ejerciciosEnRutina.value + EjercicioEnRutina(
            ejercicioId = ejercicio.id,
            nombre = ejercicio.nombre,
            series = series,
            repeticiones = repeticiones,
            imagenUrl = ejercicio.imagenUrl
        )
        _queryBusqueda.value = ""
        aplicarFiltros()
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
                    color = _colorSeleccionado.value,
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
        _colorSeleccionado.value = "#FF6B00"
        _ejerciciosEnRutina.value = emptyList()
        _queryBusqueda.value = ""
        _muscloFiltro.value = "Todos"
        _resultadosBusqueda.value = emptyList()
    }
}
