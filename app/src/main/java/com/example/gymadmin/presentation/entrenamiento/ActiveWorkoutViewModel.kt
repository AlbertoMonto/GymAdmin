package com.example.gymadmin.presentation.entrenamiento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.EntrenamientoRepository
import com.example.gymadmin.model.EjercicioSesion
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel de ámbito Activity (activity-scoped) que gestiona el entrenamiento activo.
 * Al estar vinculado a la Activity y no a la pantalla, persiste mientras el alumno
 * navega entre pestañas, evitando que el cronómetro se reinicie.
 * Se obtiene con: viewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
 */
class ActiveWorkoutViewModel : ViewModel() {

    private val repository = EntrenamientoRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _isActive = MutableStateFlow(false)
    /** true si hay un entrenamiento en curso actualmente */
    val isActive: StateFlow<Boolean> = _isActive

    private val _rutinaNombre = MutableStateFlow("")
    val rutinaNombre: StateFlow<String> = _rutinaNombre

    private val _rutinaId = MutableStateFlow("")
    val rutinaId: StateFlow<String> = _rutinaId

    private val _rutinaColor = MutableStateFlow("#FF6B00")
    val rutinaColor: StateFlow<String> = _rutinaColor

    private val _segundos = MutableStateFlow(0L)
    /** Segundos transcurridos desde que se inició el entrenamiento activo */
    val segundos: StateFlow<Long> = _segundos

    private val _ejercicios = MutableStateFlow<List<EjercicioSesion>>(emptyList())
    /** Lista de ejercicios con sus series, actualizada en tiempo real por el alumno */
    val ejercicios: StateFlow<List<EjercicioSesion>> = _ejercicios

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _notas = MutableStateFlow("")
    val notas: StateFlow<String> = _notas

    /** Referencia al Job del cronómetro para poder cancelarlo cuando sea necesario */
    private var timerJob: Job? = null

    /**
     * Inicia un nuevo entrenamiento con la rutina indicada.
     * Carga los ejercicios desde Firestore, inicializa el estado y arranca el cronómetro.
     * Si ya hay un entrenamiento activo, no hace nada (evita doble inicio).
     */
    fun iniciarEntrenamiento(id: String) {
        if (_isActive.value) return
        viewModelScope.launch {
            _isLoading.value = true
            val uid = auth.currentUser?.uid ?: run { _isLoading.value = false; return@launch }
            val (info, ultimaSesion) = withContext(Dispatchers.IO) {
                coroutineScope {
                    val infoDeferred = async { repository.obtenerEjerciciosRutina(uid, id) }
                    val sesionDeferred = async { repository.obtenerUltimaSesion(uid, id) }
                    infoDeferred.await() to sesionDeferred.await()
                }
            }
            // Ejercicios de la sesión anterior, agrupados por nombre normalizado (trim + lowercase).
            // Si un nombre se repite en la rutina, se consume en orden de aparición (1ª con 1ª, 2ª con 2ª...)
            // en vez de colapsar todas las ocurrencias en una sola entrada.
            val previoPorNombre: Map<String, MutableList<EjercicioSesion>> = ultimaSesion?.ejercicios
                ?.groupBy { it.nombre.trim().lowercase() }
                ?.mapValues { (_, lista) -> lista.toMutableList() }
                ?: emptyMap()
            _rutinaId.value = id
            _rutinaNombre.value = info.nombre
            _rutinaColor.value = info.color
            _ejercicios.value = info.ejercicios.map { ejercicio ->
                val cola = previoPorNombre[ejercicio.nombre.trim().lowercase()]
                val previo = cola?.removeFirstOrNull() ?: return@map ejercicio
                ejercicio.copy(series = ejercicio.series.mapIndexed { sIdx, serie ->
                    val serieAnterior = previo.series.getOrNull(sIdx)
                    serie.copy(
                        pesoAnterior = serieAnterior?.peso?.takeIf { it.isNotBlank() },
                        repsAnterior = serieAnterior?.repeticiones?.takeIf { it.isNotBlank() }
                    )
                })
            }
            _segundos.value = 0L
            _isActive.value = true
            _isLoading.value = false
            startTimer()
        }
    }

    /**
     * Cancela el timer anterior si existe y lanza uno nuevo que
     * incrementa _segundos cada segundo con una coroutine independiente.
     */
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _segundos.value++
            }
        }
    }

    /**
     * Actualiza el peso de una serie concreta de un ejercicio.
     * Usa copy() para garantizar la inmutabilidad del StateFlow.
     */
    fun onPesoChange(eIdx: Int, sIdx: Int, value: String) {
        _ejercicios.value = _ejercicios.value.mapIndexed { i, ej ->
            if (i != eIdx) ej
            else ej.copy(series = ej.series.mapIndexed { j, s ->
                if (j != sIdx) s else s.copy(peso = value)
            })
        }
    }

    /**
     * Actualiza las repeticiones de una serie concreta de un ejercicio.
     * Usa copy() para garantizar la inmutabilidad del StateFlow.
     */
    fun onRepsChange(eIdx: Int, sIdx: Int, value: String) {
        _ejercicios.value = _ejercicios.value.mapIndexed { i, ej ->
            if (i != eIdx) ej
            else ej.copy(series = ej.series.mapIndexed { j, s ->
                if (j != sIdx) s else s.copy(repeticiones = value)
            })
        }
    }

    /**
     * Guarda el entrenamiento completo en Firestore con todos sus datos
     * (rutinaId, nombre, color, fecha actual, duración, notas y ejercicios realizados).
     * Si tiene éxito: cancela el cronómetro, desactiva el entrenamiento y limpia las notas.
     * Si falla: actualiza _error con el mensaje correspondiente.
     */
    fun guardarEntrenamiento() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val data = mapOf(
                "rutinaId" to _rutinaId.value,
                "rutinaNombre" to _rutinaNombre.value,
                "color" to _rutinaColor.value,
                "fecha" to Timestamp.now(),
                "duracionSegundos" to _segundos.value,
                "notas" to _notas.value,
                "ejercicios" to _ejercicios.value.map { ej ->
                    mapOf(
                        "nombre" to ej.nombre,
                        "series" to ej.series.map { serie ->
                            mapOf("peso" to serie.peso, "repeticiones" to serie.repeticiones)
                        }
                    )
                }
            )
            val exito = withContext(Dispatchers.IO) {
                repository.guardarEntrenamiento(uid, data)
            }
            _isLoading.value = false
            if (exito) {
                timerJob?.cancel()
                _isActive.value = false
                _notas.value = ""
                _guardadoExitoso.value = true
            } else {
                _error.value = "Error al guardar el entrenamiento"
            }
        }
    }

    /** Actualiza el texto de las notas opcionales del entrenamiento */
    fun onNotasChange(value: String) { _notas.value = value }

    /**
     * Cancela el entrenamiento en curso sin guardar nada.
     * Detiene el cronómetro y resetea todo el estado al valor inicial.
     */
    fun cancelarEntrenamiento() {
        timerJob?.cancel()
        _isActive.value = false
        _rutinaNombre.value = ""
        _rutinaId.value = ""
        _rutinaColor.value = "#FF6B00"
        _segundos.value = 0L
        _ejercicios.value = emptyList()
        _notas.value = ""
    }

    /** Limpia el mensaje de error actual */
    fun clearError() { _error.value = null }

    /** Resetea el flag de guardado exitoso para evitar navegaciones duplicadas */
    fun clearGuardadoExitoso() { _guardadoExitoso.value = false }

    /**
     * Se llama automáticamente cuando el ViewModel se destruye.
     * Cancela el cronómetro para no dejar coroutines huérfanas en memoria.
     */
    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
