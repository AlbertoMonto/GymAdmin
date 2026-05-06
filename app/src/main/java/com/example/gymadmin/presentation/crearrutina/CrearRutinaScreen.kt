package com.example.gymadmin.presentation.crearrutina

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.model.EjercicioResultado
import com.example.gymadmin.ui.theme.logo

private val COLORES_RUTINA = listOf(
    "#FF3B30", "#FF6B00", "#FF9500", "#FFD60A",
    "#34C759", "#30D158", "#00C7BE", "#32ADE6",
    "#007AFF", "#5856D6", "#BF5AF2", "#FF2D55",
    "#E91E63", "#9C27B0", "#673AB7", "#2196F3",
    "#FF5722", "#FF9800", "#CDDC39", "#00BCD4",
    "#009688", "#4CAF50", "#8BC34A", "#03A9F4",
    "#B71C1C", "#E65100", "#1B5E20", "#0D47A1",
    "#4A148C", "#880E4F", "#827717", "#37474F"
)

private fun parseHexColor(hex: String): Color {
    if (hex.isBlank()) return logo
    return try {
        val argb = 0xFF000000L or hex.removePrefix("#").toLong(16)
        Color(argb)
    } catch (_: Exception) {
        logo
    }
}

private val DIAS = listOf(
    "Lunes", "Martes", "Miércoles", "Jueves",
    "Viernes", "Sábado", "Domingo", "Sin día fijo"
)

private val MUSCULOS_FILTRO = listOf(
    "Todos", "Pecho", "Espalda", "Bíceps", "Tríceps",
    "Hombros", "Piernas", "Glúteos", "Core"
)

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
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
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
            val colorRows = COLORES_RUTINA.chunked(8)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                colorRows.forEach { fila ->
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
                modifier = Modifier.fillMaxWidth().height(54.dp),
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
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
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

@Composable
private fun ColorCircle(hex: String, isSelected: Boolean, onClick: () -> Unit) {
    val color = remember(hex) { parseHexColor(hex) }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .then(
                if (isSelected) Modifier.border(2.5.dp, Color.White, CircleShape) else Modifier
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 27.dp else 32.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun EjercicioResultadoItem(ejercicio: EjercicioResultado, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EjercicioImagen(url = ejercicio.imagenUrl, size = 60.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ejercicio.nombre,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (ejercicio.musculo.isNotBlank()) {
                Text(
                    ejercicio.musculo,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            if (ejercicio.equipamiento.isNotBlank()) {
                Text(
                    ejercicio.equipamiento,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
            }
        }
        Text("+ Añadir", color = logo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EjercicioEnRutinaItem(ejercicio: EjercicioEnRutina, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EjercicioImagen(url = ejercicio.imagenUrl, size = 48.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ejercicio.nombre,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${ejercicio.series} series × ${ejercicio.repeticiones} reps",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFFF4444))
        }
    }
}

@Composable
private fun EjercicioImagen(url: String, size: Dp) {
    var error by remember(url) { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!error && url.isNotBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onError = { error = true },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.Default.FitnessCenter,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(size * 0.45f)
            )
        }
    }
}

@Composable
private fun SeriesRepeticionesDialog(
    ejercicio: EjercicioResultado,
    onConfirm: (series: Int, repeticiones: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var seriesText by remember { mutableStateOf("") }
    var repeticionesText by remember { mutableStateOf("") }
    var seriesError by remember { mutableStateOf(false) }
    var repeticionesError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EjercicioImagen(url = ejercicio.imagenUrl, size = 44.dp)
                Column {
                    Text(
                        ejercicio.nombre,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    if (ejercicio.musculo.isNotBlank()) {
                        Text(
                            ejercicio.musculo,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Configura las series y repeticiones:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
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
                    if (!seriesError && !repeticionesError) onConfirm(series!!, reps!!)
                },
                colors = ButtonDefaults.buttonColors(containerColor = logo),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Añadir", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
private fun gymTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedBorderColor = logo,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedLabelColor = logo,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = logo,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    errorBorderColor = Color(0xFFFF4444),
    errorLabelColor = Color(0xFFFF4444)
)
