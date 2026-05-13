package com.example.gymadmin.presentation.crearrutina

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.model.EjercicioResultado
import com.example.gymadmin.ui.theme.logo

val COLORES_RUTINA = listOf(
    "#FF3B30", "#FF6B00", "#FF9500", "#FFD60A",
    "#34C759", "#30D158", "#00C7BE", "#32ADE6",
    "#007AFF", "#5856D6", "#BF5AF2", "#FF2D55",
    "#E91E63", "#9C27B0", "#673AB7", "#2196F3",
    "#FF5722", "#FF9800", "#CDDC39", "#00BCD4",
    "#009688", "#4CAF50", "#8BC34A", "#03A9F4",
    "#B71C1C", "#E65100", "#1B5E20", "#0D47A1",
    "#4A148C", "#880E4F", "#827717", "#37474F"
)

val DIAS = listOf(
    "Lunes", "Martes", "Miércoles", "Jueves",
    "Viernes", "Sábado", "Domingo", "Sin día fijo"
)

val MUSCULOS_FILTRO = listOf(
    "Todos", "Pecho", "Espalda", "Bíceps", "Tríceps",
    "Hombros", "Piernas", "Glúteos", "Core"
)

fun parseHexColor(hex: String): Color {
    if (hex.isBlank()) return logo
    return try {
        val argb = 0xFF000000L or hex.removePrefix("#").toLong(16)
        Color(argb)
    } catch (_: Exception) {
        logo
    }
}

@Composable
fun gymTextFieldColors() = OutlinedTextFieldDefaults.colors(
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

@Composable
fun ColorCircle(hex: String, isSelected: Boolean, onClick: () -> Unit) {
    val color = remember(hex) { parseHexColor(hex) }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .then(if (isSelected) Modifier.border(2.5.dp, Color.White, CircleShape) else Modifier)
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
fun EjercicioImagen(url: String, size: Dp) {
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
fun EjercicioResultadoItem(ejercicio: EjercicioResultado, onClick: () -> Unit) {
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
                Text(ejercicio.musculo, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
            if (ejercicio.equipamiento.isNotBlank()) {
                Text(ejercicio.equipamiento, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }
        }
        Text("+ Añadir", color = logo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun EjercicioEnRutinaItem(
    ejercicio: EjercicioEnRutina,
    onDelete: () -> Unit,
    onEdit: (() -> Unit)? = null
) {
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
        if (onEdit != null) {
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = logo)
            }
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFFF4444))
        }
    }
}

@Composable
fun SeriesRepeticionesDialog(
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
                        Text(ejercicio.musculo, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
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
                    onValueChange = { seriesText = it.filter { c -> c.isDigit() }; seriesError = false },
                    label = { Text("Nº de series") },
                    singleLine = true,
                    isError = seriesError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = gymTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = repeticionesText,
                    onValueChange = { repeticionesText = it.filter { c -> c.isDigit() }; repeticionesError = false },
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
fun EditarSeriesRepeticionesDialog(
    ejercicio: EjercicioEnRutina,
    onConfirm: (series: Int, repeticiones: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var seriesText by remember { mutableStateOf(ejercicio.series.toString()) }
    var repeticionesText by remember { mutableStateOf(ejercicio.repeticiones.toString()) }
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
                    Text(
                        "Editar series y repeticiones",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = seriesText,
                    onValueChange = { seriesText = it.filter { c -> c.isDigit() }; seriesError = false },
                    label = { Text("Nº de series") },
                    singleLine = true,
                    isError = seriesError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = gymTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = repeticionesText,
                    onValueChange = { repeticionesText = it.filter { c -> c.isDigit() }; repeticionesError = false },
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
                Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
