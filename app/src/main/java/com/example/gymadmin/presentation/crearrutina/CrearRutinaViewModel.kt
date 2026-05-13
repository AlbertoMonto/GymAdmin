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

/**
 * ViewModel de la pantalla de creación de rutinas.
 * Gestiona el formulario (nombre, día, color), el buscador de ejercicios
 * con filtros por nombre y músculo, y el guardado de la rutina en Firestore.
 */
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
    /** Lista de ejercicios que el alumno ha añadido a la rutina que está creando */
    val ejerciciosEnRutina: StateFlow<List<EjercicioEnRutina>> = _ejerciciosEnRutina

    /** Catálogo completo descargado de Firestore. No se expone a la UI directamente. */
    private val _todosLosEjercicios = MutableStateFlow<List<EjercicioResultado>>(emptyList())

    private val _queryBusqueda = MutableStateFlow("")
    val queryBusqueda: StateFlow<String> = _queryBusqueda

    private val _muscloFiltro = MutableStateFlow("Todos")
    val muscloFiltro: StateFlow<String> = _muscloFiltro

    private val _resultadosBusqueda = MutableStateFlow<List<EjercicioResultado>>(emptyList())
    /** Resultados filtrados del buscador (máximo 20 resultados) */
    val resultadosBusqueda: StateFlow<List<EjercicioResultado>> = _resultadosBusqueda

    private val _isLoadingEjercicios = MutableStateFlow(false)
    /** true mientras se descarga el catálogo de ejercicios de Firestore */
    val isLoadingEjercicios: StateFlow<Boolean> = _isLoadingEjercicios

    private val _ejerciciosCargados = MutableStateFlow(0)
    /** Número total de ejercicios descargados del catálogo */
    val ejerciciosCargados: StateFlow<Int> = _ejerciciosCargados

    private val _isLoading = MutableStateFlow(false)
    /** true mientras se guarda la rutina en Firestore */
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        cargarEjercicios()
    }

    /**
     * Descarga el catálogo completo de ejercicios de Firestore al crearse el ViewModel.
     * Los guarda en _todosLosEjercicios para poder filtrarlos localmente sin más peticiones.
     */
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

    /** Actualiza el nombre de la rutina mientras el alumno escribe */
    fun onNombreChange(value: String) { _nombreRutina.value = value }

    /** Actualiza el día seleccionado (Lunes, Martes... o "Sin día fijo") */
    fun onDiaChange(value: String) { _diaSeleccionado.value = value }

    /** Actualiza el color de la rutina en formato hexadecimal */
    fun onColorChange(hex: String) { _colorSeleccionado.value = hex }

    /** Actualiza el texto del buscador y aplica los filtros inmediatamente */
    fun onQueryChange(value: String) {
        _queryBusqueda.value = value
        aplicarFiltros()
    }

    /** Actualiza el filtro de grupo muscular y aplica los filtros inmediatamente */
    fun onMuscloFiltroChange(musculo: String) {
        _muscloFiltro.value = musculo
        aplicarFiltros()
    }

    /**
     * Filtra el catálogo local por nombre (si hay 2+ caracteres escritos)
     * y por músculo usando el mapa de keywords MUSCULO_KEYWORDS.
     * Si no hay query ni filtro activo, vacía los resultados para no mostrar nada.
     * Limita el resultado a 20 ejercicios para no sobrecargar la UI.
     */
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
        /**
         * Mapa de palabras clave por grupo muscular para el filtro de búsqueda.
         * Permite buscar ejercicios aunque el campo musculo en Firestore esté en inglés.
         */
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

    /**
     * Añade un ejercicio del catálogo a la lista de la rutina en construcción
     * con las series y repeticiones indicadas. Limpia el buscador tras añadirlo.
     */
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

    /**
     * Quita un ejercicio de la lista de la rutina en construcción.
     */
    fun eliminarEjercicio(ejercicio: EjercicioEnRutina) {
        _ejerciciosEnRutina.value = _ejerciciosEnRutina.value - ejercicio
    }

    /**
     * Valida el formulario y guarda la rutina en Firestore si todo es correcto.
     * Validaciones: nombre no vacío y al menos un ejercicio añadido.
     * Si tiene éxito limpia el formulario y activa _guardadoExitoso.
     */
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

    /** Limpia el mensaje de error actual */
    fun clearError() { _error.value = null }

    /** Resetea el flag de guardado exitoso */
    fun clearGuardadoExitoso() { _guardadoExitoso.value = false }

    /**
     * Resetea todos los campos del formulario a sus valores iniciales.
     * Se llama automáticamente tras guardar la rutina con éxito.
     */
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
