package com.example.gymadmin.presentation.editarrutina

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.CrearRutinaRepository
import com.example.gymadmin.data.RutinasRepository
import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.model.EjercicioResultado
import com.example.gymadmin.model.RutinaItem
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditarRutinaViewModel(
    private val rutinaId: String,
    initialNombre: String,
    initialDia: String,
    initialColor: String,
    initialEjercicios: List<EjercicioEnRutina>
) : ViewModel() {

    private val crearRepo = CrearRutinaRepository()
    private val rutinasRepo = RutinasRepository()
    private val auth = FirebaseAuth.getInstance()

    private var originalNombre = initialNombre
    private var originalDia = initialDia
    private var originalColor = initialColor
    private var originalEjercicios = initialEjercicios

    private val _nombreRutina = MutableStateFlow(initialNombre)
    val nombreRutina: StateFlow<String> = _nombreRutina

    private val _diaSeleccionado = MutableStateFlow(initialDia)
    val diaSeleccionado: StateFlow<String> = _diaSeleccionado

    private val _colorSeleccionado = MutableStateFlow(initialColor)
    val colorSeleccionado: StateFlow<String> = _colorSeleccionado

    private val _ejerciciosEnRutina = MutableStateFlow(initialEjercicios)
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

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _actualizadoExitoso = MutableStateFlow(false)
    val actualizadoExitoso: StateFlow<Boolean> = _actualizadoExitoso

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        cargarEjercicios()
    }

    fun resetearDesde(rutina: RutinaItem) {
        val color = rutina.color.ifBlank { "#FF6B00" }
        originalNombre = rutina.nombre
        originalDia = rutina.dia
        originalColor = color
        originalEjercicios = rutina.ejercicios
        _nombreRutina.value = rutina.nombre
        _diaSeleccionado.value = rutina.dia
        _colorSeleccionado.value = color
        _ejerciciosEnRutina.value = rutina.ejercicios
        _queryBusqueda.value = ""
        _muscloFiltro.value = "Todos"
        _resultadosBusqueda.value = emptyList()
    }

    private fun cargarEjercicios() {
        viewModelScope.launch {
            _isLoadingEjercicios.value = true
            try {
                val lista = withContext(Dispatchers.IO) { crearRepo.obtenerTodosLosEjercicios() }
                _todosLosEjercicios.value = lista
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

    fun editarEjercicio(ejercicio: EjercicioEnRutina, series: Int, repeticiones: Int) {
        val idx = _ejerciciosEnRutina.value.indexOf(ejercicio)
        if (idx >= 0) {
            val updated = _ejerciciosEnRutina.value.toMutableList()
            updated[idx] = ejercicio.copy(series = series, repeticiones = repeticiones)
            _ejerciciosEnRutina.value = updated
        }
    }

    fun hayCambios(): Boolean =
        _nombreRutina.value != originalNombre ||
        _diaSeleccionado.value != originalDia ||
        _colorSeleccionado.value != originalColor ||
        _ejerciciosEnRutina.value != originalEjercicios

    fun actualizarRutina() {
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
            _error.value = "La rutina debe tener al menos un ejercicio"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            val exito = withContext(Dispatchers.IO) {
                rutinasRepo.actualizarRutina(
                    uid = uid,
                    rutinaId = rutinaId,
                    nombre = nombre,
                    dia = _diaSeleccionado.value,
                    color = _colorSeleccionado.value,
                    ejercicios = _ejerciciosEnRutina.value
                )
            }
            _isLoading.value = false
            if (exito) _actualizadoExitoso.value = true
            else _error.value = "Error al guardar los cambios. Inténtalo de nuevo"
        }
    }

    fun clearError() { _error.value = null }
    fun clearActualizadoExitoso() { _actualizadoExitoso.value = false }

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

        fun factory(rutina: RutinaItem) = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return EditarRutinaViewModel(
                    rutinaId = rutina.id,
                    initialNombre = rutina.nombre,
                    initialDia = rutina.dia,
                    initialColor = rutina.color.ifBlank { "#FF6B00" },
                    initialEjercicios = rutina.ejercicios
                ) as T
            }
        }
    }
}
