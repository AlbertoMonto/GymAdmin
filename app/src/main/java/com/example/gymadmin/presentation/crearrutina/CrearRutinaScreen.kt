package com.example.gymadmin.presentation.crearrutina

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.model.EjercicioResultado
import com.example.gymadmin.ui.theme.logo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearRutinaScreen(vm: CrearRutinaViewModel = viewModel()) {
    val nombreRutina by vm.nombreRutina.collectAsState()
    val diaSeleccionado by vm.diaSeleccionado.collectAsState()
    val colorSeleccionado by vm.colorSeleccionado.collectAsState()
    val ejerciciosEnRutina by vm.ejerciciosEnRutina.collectAsState()
    val queryBusqueda by vm.queryBusqueda.collectAsState()
    val muscloFiltro by vm.muscloFiltro.collectAsState()
    val resultadosBusqueda by vm.resultadosBusqueda.collectAsState()
    val isLoadingEjercicios by vm.isLoadingEjercicios.collectAsState()
    val ejerciciosCargados by vm.ejerciciosCargados.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val guardadoExitoso by vm.guardadoExitoso.collectAsState()
    val error by vm.error.collectAsState()

    var diaDropdownExpanded by remember { mutableStateOf(false) }
    var ejercicioSeleccionado by remember { mutableStateOf<EjercicioResultado?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(guardadoExitoso) {
        if (guardadoExitoso) {
            snackbarHostState.showSnackbar("¡Rutina guardada correctamente!")
            vm.clearGuardadoExitoso()
        }
    }

    val showResultados = queryBusqueda.length >= 2 || muscloFiltro != "Todos"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Crear Rutina",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = nombreRutina,
                onValueChange = vm::onNombreChange,
                label = { Text("Nombre de la rutina") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = gymTextFieldColors()
            )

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
                            tint = if (diaDropdownExpanded) logo else MaterialTheme.colorScheme.onSurfaceVariant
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
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    DIAS.forEach { dia ->
                        DropdownMenuItem(
                            text = { Text(dia, color = MaterialTheme.colorScheme.onSurface) },
                            onClick = {
                                vm.onDiaChange(dia)
                                diaDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Text(
                "Color de la rutina",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                COLORES_RUTINA.chunked(8).forEach { fila ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        fila.forEach { hex ->
                            ColorCircle(
                                hex = hex,
                                isSelected = hex == colorSeleccionado,
                                onClick = { vm.onColorChange(hex) }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Text(
                "Añadir ejercicio",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = queryBusqueda,
                onValueChange = vm::onQueryChange,
                label = { Text("Buscar ejercicio") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = gymTextFieldColors()
            )

            if (!isLoadingEjercicios) {
                Text(
                    text = if (ejerciciosCargados > 0)
                        "$ejerciciosCargados ejercicios disponibles"
                    else
                        "⚠ 0 ejercicios cargados — verifica la colección en Firestore",
                    color = if (ejerciciosCargados > 0)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        Color(0xFFFF9800),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ) {
                items(MUSCULOS_FILTRO) { musculo ->
                    val selected = muscloFiltro == musculo
                    FilterChip(
                        selected = selected,
                        onClick = { vm.onMuscloFiltroChange(musculo) },
                        label = { Text(musculo, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = logo,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = logo
                        )
                    )
                }
            }

            when {
                isLoadingEjercicios -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = logo,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        "Cargando ejercicios...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                showResultados && resultadosBusqueda.isNotEmpty() -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    resultadosBusqueda.forEachIndexed { index, ejercicio ->
                        EjercicioResultadoItem(
                            ejercicio = ejercicio,
                            onClick = { ejercicioSeleccionado = ejercicio }
                        )
                        if (index < resultadosBusqueda.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }

                showResultados && resultadosBusqueda.isEmpty() && !isLoadingEjercicios -> Text(
                    "No se encontraron ejercicios",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }

            if (ejerciciosEnRutina.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Text(
                    "Ejercicios en la rutina (${ejerciciosEnRutina.size})",
                    color = MaterialTheme.colorScheme.onBackground,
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

            Button(
                onClick = { vm.guardarRutina() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = parseHexColor(colorSeleccionado)),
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

    if (ejercicioSeleccionado != null) {
        SeriesRepeticionesDialog(
            ejercicio = ejercicioSeleccionado!!,
            onConfirm = { series, repeticiones ->
                vm.agregarEjercicio(ejercicioSeleccionado!!, series, repeticiones)
                ejercicioSeleccionado = null
            },
            onDismiss = { ejercicioSeleccionado = null }
        )
    }

    if (error != null) {
        AlertDialog(
            onDismissRequest = { vm.clearError() },
            title = {
                Text("Atención", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
            },
            text = { Text(error!!, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = { vm.clearError() }) {
                    Text("OK", color = logo, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
