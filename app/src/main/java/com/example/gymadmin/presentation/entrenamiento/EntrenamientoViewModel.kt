package com.example.gymadmin.presentation.entrenamiento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.EntrenamientoRepository
import com.example.gymadmin.model.EjercicioSesion
import com.example.gymadmin.model.EntrenamientoSerie
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EntrenamientoViewModel(private val rutinaId: String) : ViewModel() {

    private val repository = EntrenamientoRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _rutinaNombre = MutableStateFlow("")
    val rutinaNombre: StateFlow<String> = _rutinaNombre

    private val _rutinaColor = MutableStateFlow("#FF6B00")

    private val _ejercicios = MutableStateFlow<List<EjercicioSesion>>(emptyList())
    val ejercicios: StateFlow<List<EjercicioSesion>> = _ejercicios

    private val _segundos = MutableStateFlow(0L)
    val segundos: StateFlow<Long> = _segundos

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        startTimer()
        cargarEjercicios()
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _segundos.value++
            }
        }
    }

    private fun cargarEjercicios() {
        viewModelScope.launch {
            val uid = auth.currentUser?.uid ?: return@launch
            val info = withContext(Dispatchers.IO) {
                repository.obtenerEjerciciosRutina(uid, rutinaId)
            }
            _rutinaNombre.value = info.nombre
            _rutinaColor.value = info.color
            _ejercicios.value = info.ejercicios
            _isLoading.value = false
        }
    }

    fun onPesoChange(ejercicioIdx: Int, serieIdx: Int, valor: String) {
        _ejercicios.value = _ejercicios.value.mapIndexed { eIdx, ejercicio ->
            if (eIdx != ejercicioIdx) ejercicio
            else ejercicio.copy(
                series = ejercicio.series.mapIndexed { sIdx, serie ->
                    if (sIdx != serieIdx) serie else serie.copy(peso = valor)
                }
            )
        }
    }

    fun onRepsChange(ejercicioIdx: Int, serieIdx: Int, valor: String) {
        _ejercicios.value = _ejercicios.value.mapIndexed { eIdx, ejercicio ->
            if (eIdx != ejercicioIdx) ejercicio
            else ejercicio.copy(
                series = ejercicio.series.mapIndexed { sIdx, serie ->
                    if (sIdx != serieIdx) serie else serie.copy(repeticiones = valor)
                }
            )
        }
    }

    fun addSerie(ejercicioIdx: Int) {
        _ejercicios.value = _ejercicios.value.mapIndexed { eIdx, ejercicio ->
            if (eIdx != ejercicioIdx) ejercicio
            else ejercicio.copy(series = ejercicio.series + EntrenamientoSerie())
        }
    }

    fun guardarEntrenamiento() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val data = hashMapOf(
                "rutinaId" to rutinaId,
                "rutinaNombre" to _rutinaNombre.value,
                "color" to _rutinaColor.value,
                "fecha" to Timestamp.now(),
                "duracionSegundos" to _segundos.value,
                "ejercicios" to _ejercicios.value.map { ej ->
                    hashMapOf(
                        "nombre" to ej.nombre,
                        "series" to ej.series.map { serie ->
                            hashMapOf("peso" to serie.peso, "repeticiones" to serie.repeticiones)
                        }
                    )
                }
            )
            val exito = withContext(Dispatchers.IO) {
                repository.guardarEntrenamiento(uid, data)
            }
            _isLoading.value = false
            if (exito) _guardadoExitoso.value = true
            else _error.value = "Error al guardar el entrenamiento"
        }
    }

    fun clearError() { _error.value = null }

    companion object {
        fun provideFactory(rutinaId: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    EntrenamientoViewModel(rutinaId) as T
            }
    }
}
