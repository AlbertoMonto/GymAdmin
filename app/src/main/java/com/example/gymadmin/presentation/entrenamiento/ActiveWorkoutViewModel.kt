package com.example.gymadmin.presentation.entrenamiento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.EntrenamientoRepository
import com.example.gymadmin.model.EjercicioSesion
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Activity-scoped ViewModel that persists across tab navigation.
 * Obtain via: viewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
 */
class ActiveWorkoutViewModel : ViewModel() {

    private val repository = EntrenamientoRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive

    private val _rutinaNombre = MutableStateFlow("")
    val rutinaNombre: StateFlow<String> = _rutinaNombre

    private val _rutinaId = MutableStateFlow("")
    val rutinaId: StateFlow<String> = _rutinaId

    private val _rutinaColor = MutableStateFlow("#FF6B00")
    val rutinaColor: StateFlow<String> = _rutinaColor

    private val _segundos = MutableStateFlow(0L)
    val segundos: StateFlow<Long> = _segundos

    private val _ejercicios = MutableStateFlow<List<EjercicioSesion>>(emptyList())
    val ejercicios: StateFlow<List<EjercicioSesion>> = _ejercicios

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _notas = MutableStateFlow("")
    val notas: StateFlow<String> = _notas

    private var timerJob: Job? = null

    fun iniciarEntrenamiento(id: String) {
        if (_isActive.value) return  // already running, do nothing
        viewModelScope.launch {
            _isLoading.value = true
            val uid = auth.currentUser?.uid ?: run { _isLoading.value = false; return@launch }
            val info = withContext(Dispatchers.IO) {
                repository.obtenerEjerciciosRutina(uid, id)
            }
            _rutinaId.value = id
            _rutinaNombre.value = info.nombre
            _rutinaColor.value = info.color
            _ejercicios.value = info.ejercicios
            _segundos.value = 0L
            _isActive.value = true
            _isLoading.value = false
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _segundos.value++
            }
        }
    }

    fun onPesoChange(eIdx: Int, sIdx: Int, value: String) {
        _ejercicios.value = _ejercicios.value.mapIndexed { i, ej ->
            if (i != eIdx) ej
            else ej.copy(series = ej.series.mapIndexed { j, s ->
                if (j != sIdx) s else s.copy(peso = value)
            })
        }
    }

    fun onRepsChange(eIdx: Int, sIdx: Int, value: String) {
        _ejercicios.value = _ejercicios.value.mapIndexed { i, ej ->
            if (i != eIdx) ej
            else ej.copy(series = ej.series.mapIndexed { j, s ->
                if (j != sIdx) s else s.copy(repeticiones = value)
            })
        }
    }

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

    fun onNotasChange(value: String) { _notas.value = value }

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

    fun clearError() { _error.value = null }
    fun clearGuardadoExitoso() { _guardadoExitoso.value = false }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
