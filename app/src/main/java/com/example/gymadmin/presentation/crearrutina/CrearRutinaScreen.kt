package com.example.gymadmin.presentation.crearrutina

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.ui.theme.Black
import com.example.gymadmin.ui.theme.Gray
import com.example.gymadmin.ui.theme.logo

private val DIAS = listOf(
    "Lunes", "Martes", "Miércoles", "Jueves",
    "Viernes", "Sábado", "Domingo", "Sin día fijo"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearRutinaScreen(vm: CrearRutinaViewModel = viewModel()) {
    val nombreRutina by vm.nombreRutina.collectAsState()
    val diaSeleccionado by vm.diaSeleccionado.collectAsState()
    val ejerciciosEnRutina by vm.ejerciciosEnRutina.collectAsState()
    val queryBusqueda by vm.queryBusqueda.collectAsState()
    val resultadosBusqueda by vm.resultadosBusqueda.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val guardadoExitoso by vm.guardadoExitoso.collectAsState()
    val error by vm.error.collectAsState()

    var diaDropdownExpanded by remember { mutableStateOf(false) }
    var showSeriesDialog by remember { mutableStateOf(false) }
    var ejercicioSeleccionado by remember { mutableStateOf<Pair<String, String>?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(guardadoExitoso) {
        if (guardadoExitoso) {
            snackbarHostState.showSnackbar("¡Rutina guardada correctamente!")
            vm.clearGuardadoExitoso()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Black)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Crear Rutina",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            // Nombre de la rutina
            OutlinedTextField(
                value = nombreRutina,
                onValueChange = vm::onNombreChange,
                label = { Text("Nombre de la rutina") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = gymTextFieldColors()
            )

            // Selector de día
            ExposedDropdownMenuBox(
                expanded = diaDropdownExpanded,
                onExpandedChange = { diaDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = diaSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Día de la semana") },
                    trailingIcon = {
                        Icon(
                            Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = if (diaDropdownExpanded) logo else Color.Gray
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = gymTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = diaDropdownExpanded,
                    onDismissRequest = { diaDropdownExpanded = false },
                    modifier = Modifier.background(Gray)
                ) {
                    DIAS.forEach { dia ->
                        DropdownMenuItem(
                            text = { Text(dia, color = Color.White) },
                            onClick = {
                                vm.onDiaChange(dia)
                                diaDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF2E2E2E))

            // Buscar ejercicio
            Text(
                text = "Añadir ejercicio",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = queryBusqueda,
                    onValueChange = vm::onQueryChange,
                    label = { Text("Buscar ejercicio") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = gymTextFieldColors()
                )
                Button(
                    onClick = { vm.buscarEjercicios() },
                    colors = ButtonDefaults.buttonColors(containerColor = logo),
                    shape = RoundedCornerShape(10.dp),
                    enabled = !isLoading
                ) {
                    Text("Buscar", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }

            // Resultados de búsqueda
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = logo, modifier = Modifier.size(32.dp))
                }
            } else if (resultadosBusqueda.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Gray),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    resultadosBusqueda.forEachIndexed { index, (id, nombre) ->
                        EjercicioResultadoItem(
                            nombre = nombre,
                            onClick = {
                                ejercicioSeleccionado = id to nombre
                                showSeriesDialog = true
                            }
                        )
                        if (index < resultadosBusqueda.lastIndex) {
                            HorizontalDivider(color = Color(0xFF555555), modifier = Modifier.padding(horizontal = 12.dp))
                        }
                    }
                }
            } else if (queryBusqueda.isNotBlank() && resultadosBusqueda.isEmpty() && !isLoading) {
                Text(
                    text = "No se encontraron ejercicios",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // Ejercicios añadidos a la rutina
            if (ejerciciosEnRutina.isNotEmpty()) {
                HorizontalDivider(color = Color(0xFF2E2E2E))
                Text(
                    text = "Ejercicios en la rutina (${ejerciciosEnRutina.size})",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ejerciciosEnRutina.forEach { ej ->
                        EjercicioEnRutinaItem(
                            ejercicio = ej,
                            onDelete = { vm.eliminarEjercicio(ej) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón guardar
            Button(
                onClick = { vm.guardarRutina() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = logo),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                } else {
                    Text(
                        "Guardar Rutina",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    // Diálogo: introducir series y repeticiones
    if (showSeriesDialog && ejercicioSeleccionado != null) {
        SeriesRepeticionesDialog(
            ejercicioNombre = ejercicioSeleccionado!!.second,
            onConfirm = { series, repeticiones ->
                vm.agregarEjercicio(
                    ejercicioId = ejercicioSeleccionado!!.first,
                    nombre = ejercicioSeleccionado!!.second,
                    series = series,
                    repeticiones = repeticiones
                )
                showSeriesDialog = false
                ejercicioSeleccionado = null
            },
            onDismiss = {
                showSeriesDialog = false
                ejercicioSeleccionado = null
            }
        )
    }

    // Diálogo de error
    if (error != null) {
        AlertDialog(
            onDismissRequest = { vm.clearError() },
            title = { Text("Atención", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text(error!!, color = Color(0xFFCCCCCC)) },
            confirmButton = {
                TextButton(onClick = { vm.clearError() }) {
                    Text("OK", color = logo, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Gray,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun EjercicioResultadoItem(nombre: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = nombre,
            color = Color.White,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "+ Añadir",
            color = logo,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EjercicioEnRutinaItem(ejercicio: EjercicioEnRutina, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Gray)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ejercicio.nombre,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${ejercicio.series} series × ${ejercicio.repeticiones} reps",
                color = Color.Gray,
                fontSize = 13.sp
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Eliminar ejercicio",
                tint = Color(0xFFFF4444)
            )
        }
    }
}

@Composable
private fun SeriesRepeticionesDialog(
    ejercicioNombre: String,
    onConfirm: (series: Int, repeticiones: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var seriesText by remember { mutableStateOf("") }
    var repeticionesText by remember { mutableStateOf("") }
    var seriesError by remember { mutableStateOf(false) }
    var repeticionesError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gray,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = ejercicioNombre,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Configura las series y repeticiones:", color = Color(0xFFCCCCCC), fontSize = 14.sp)
                OutlinedTextField(
                    value = seriesText,
                    onValueChange = {
                        seriesText = it.filter { c -> c.isDigit() }
                        seriesError = false
                    },
                    label = { Text("Nº de series") },
                    singleLine = true,
                    isError = seriesError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = gymTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = repeticionesText,
                    onValueChange = {
                        repeticionesText = it.filter { c -> c.isDigit() }
                        repeticionesError = false
                    },
                    label = { Text("Nº de repeticiones") },
                    singleLine = true,
                    isError = repeticionesError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = gymTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val series = seriesText.toIntOrNull()
                    val reps = repeticionesText.toIntOrNull()
                    seriesError = series == null || series <= 0
                    repeticionesError = reps == null || reps <= 0
                    if (!seriesError && !repeticionesError) {
                        onConfirm(series!!, reps!!)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = logo),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Añadir", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}

@Composable
private fun gymTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = logo,
    unfocusedBorderColor = Color(0xFF4a4a4a),
    focusedLabelColor = logo,
    unfocusedLabelColor = Color.Gray,
    cursorColor = logo,
    errorBorderColor = Color(0xFFFF4444),
    errorLabelColor = Color(0xFFFF4444)
)
