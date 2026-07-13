package com.example.gymadmin.presentation.resumen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.ResumenMensualRepository
import com.example.gymadmin.model.ResumenMensual
import com.example.gymadmin.util.MesUtil
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel de la pantalla de resumen mensual.
 * Al cambiar de mes (flechas del selector o navegación inicial desde el atajo del home),
 * pide al repositorio el resumen de ese mes junto con el histórico de meses previos
 * (usado para las tendencias) y, solo si el mes es el actual, la lista de ejercicios estancados.
 */
class ResumenMensualViewModel : ViewModel() {

    private val repository = ResumenMensualRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _mesSeleccionado = MutableStateFlow(MesUtil.yyyyMMActual())
    val mesSeleccionado: StateFlow<String> = _mesSeleccionado

    private val _resumen = MutableStateFlow<ResumenMensual?>(null)
    val resumen: StateFlow<ResumenMensual?> = _resumen

    /** Cronológico, meses estrictamente anteriores al seleccionado (para gráficas de tendencia). */
    private val _mesesPrevios = MutableStateFlow<List<ResumenMensual>>(emptyList())
    val mesesPrevios: StateFlow<List<ResumenMensual>> = _mesesPrevios

    /** Solo se rellena cuando el mes seleccionado es el actual; vacía en meses pasados. */
    private val _estancados = MutableStateFlow<List<String>>(emptyList())
    val estancados: StateFlow<List<String>> = _estancados

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private var inicializadoConArgumento = false

    init {
        cargarMes(_mesSeleccionado.value)
    }

    /** Se llama desde la pantalla si se navegó con un mes inicial distinto (atajo del día 1 del home). */
    fun inicializarCon(mesInicial: String?) {
        if (inicializadoConArgumento || mesInicial.isNullOrBlank() || mesInicial == _mesSeleccionado.value) return
        inicializadoConArgumento = true
        cargarMes(mesInicial)
    }

    fun mesAnterior() {
        cargarMes(MesUtil.mesAnteriorA(_mesSeleccionado.value))
    }

    fun mesSiguiente() {
        val siguiente = MesUtil.mesSiguienteA(_mesSeleccionado.value)
        if (siguiente > MesUtil.yyyyMMActual()) return // no se puede ver un mes futuro
        cargarMes(siguiente)
    }

    private fun cargarMes(yyyyMM: String) {
        val uid = auth.currentUser?.uid ?: return
        _mesSeleccionado.value = yyyyMM
        _isLoading.value = true
        viewModelScope.launch {
            val (resumenMes, previos) = withContext(Dispatchers.IO) {
                repository.obtenerResumenMesConHistorico(uid, yyyyMM)
            }
            _resumen.value = resumenMes
            _mesesPrevios.value = previos
            _estancados.value = if (yyyyMM == MesUtil.yyyyMMActual()) {
                withContext(Dispatchers.IO) { repository.obtenerEjerciciosEstancados(uid) }
            } else {
                emptyList()
            }
            _isLoading.value = false
        }
    }
}
