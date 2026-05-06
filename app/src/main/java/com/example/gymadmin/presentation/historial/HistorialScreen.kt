package com.example.gymadmin.presentation.historial

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.model.EntrenamientoItem
import com.example.gymadmin.ui.theme.logo
import java.util.Calendar

// ─── Helpers ─────────────────────────────────────────────────────────────────

private data class CalMonth(val year: Int, val month: Int) {
    companion object {
        fun now(): CalMonth {
            val c = Calendar.getInstance()
            return CalMonth(c.get(Calendar.YEAR), c.get(Calendar.MONTH))
        }
    }

    fun prev(): CalMonth = if (month == 0) CalMonth(year - 1, 11) else CalMonth(year, month - 1)
    fun next(): CalMonth = if (month == 11) CalMonth(year + 1, 0) else CalMonth(year, month + 1)

    val daysInMonth: Int
        get() {
            val c = Calendar.getInstance()
            c.set(year, month, 1)
            return c.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

    val startOffset: Int
        get() {
            val c = Calendar.getInstance()
            c.set(year, month, 1)
            val dow = c.get(Calendar.DAY_OF_WEEK)
            return if (dow == Calendar.SUNDAY) 6 else dow - 2
        }
}

private data class SimpleDate(val year: Int, val month: Int, val day: Int)

private fun calToSimple(c: Calendar) =
    SimpleDate(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))

private fun todaySimple(): SimpleDate = calToSimple(Calendar.getInstance())

private fun parseHexColor(hex: String): Color {
    if (hex.isBlank()) return logo
    return try {
        val argb = 0xFF000000L or hex.removePrefix("#").toLong(16)
        Color(argb)
    } catch (_: Exception) {
        logo
    }
}

// ─── Root screen ─────────────────────────────────────────────────────────────

@Composable
fun HistorialScreen(vm: HistorialViewModel = viewModel()) {
    val entrenamientos by vm.entrenamientos.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    var seleccionado by remember { mutableStateOf<EntrenamientoItem?>(null) }

    if (seleccionado != null) BackHandler { seleccionado = null }

    if (error != null) {
        AlertDialog(
            onDismissRequest = { vm.clearError() },
            title = { Text("Error", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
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

    if (seleccionado != null) {
        DetalleEntrenamientoScreen(entrenamiento = seleccionado!!, onBack = { seleccionado = null })
    } else {
        HistorialCalendarioScreen(
            entrenamientos = entrenamientos,
            isLoading = isLoading,
            onSelect = { seleccionado = it },
            onDelete = { id -> vm.borrarEntrenamiento(id) }
        )
    }
}

// ─── Calendario + lista ───────────────────────────────────────────────────────

@Composable
private fun HistorialCalendarioScreen(
    entrenamientos: List<EntrenamientoItem>,
    isLoading: Boolean,
    onSelect: (EntrenamientoItem) -> Unit,
    onDelete: (String) -> Unit
) {
    var currentMonth by remember { mutableStateOf(CalMonth.now()) }
    var dragAccum by remember { mutableStateOf(0f) }
    var entrenamientoABorrar by remember { mutableStateOf<EntrenamientoItem?>(null) }
    val swipeThreshold = 80f

    val fechaColorMap = remember(entrenamientos) {
        val result = mutableMapOf<SimpleDate, String>()
        entrenamientos
            .sortedBy { it.fecha?.seconds ?: 0L }
            .forEach { item ->
                val ts = item.fecha ?: return@forEach
                val c = Calendar.getInstance().also { it.time = ts.toDate() }
                result[calToSimple(c)] = item.color.ifBlank { "#FF6B00" }
            }
        result
    }

    val entrenamientosMes = remember(entrenamientos, currentMonth) {
        entrenamientos.filter { item ->
            val ts = item.fecha ?: return@filter false
            val c = Calendar.getInstance().also { it.time = ts.toDate() }
            c.get(Calendar.YEAR) == currentMonth.year && c.get(Calendar.MONTH) == currentMonth.month
        }.sortedBy { it.fecha?.seconds ?: 0L }
    }

    if (entrenamientoABorrar != null) {
        AlertDialog(
            onDismissRequest = { entrenamientoABorrar = null },
            title = {
                Text(
                    "Eliminar entrenamiento",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "¿Eliminar este entrenamiento? Esta acción no se puede deshacer.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(entrenamientoABorrar!!.id)
                        entrenamientoABorrar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4444)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { entrenamientoABorrar = null }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Text(
                "Historial",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                when {
                                    dragAccum > swipeThreshold -> currentMonth = currentMonth.prev()
                                    dragAccum < -swipeThreshold -> currentMonth = currentMonth.next()
                                }
                                dragAccum = 0f
                            },
                            onDragCancel = { dragAccum = 0f },
                            onHorizontalDrag = { _, delta -> dragAccum += delta }
                        )
                    }
            ) {
                CalendarioMes(
                    calMonth = currentMonth,
                    fechaColorMap = fechaColorMap,
                    onPrevMonth = { currentMonth = currentMonth.prev() },
                    onNextMonth = { currentMonth = currentMonth.next() }
                )
            }
        }

        item {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        when {
            isLoading -> item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = logo) }
            }

            entrenamientosMes.isEmpty() -> item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            "Sin entrenamientos este mes",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            else -> items(entrenamientosMes, key = { it.id }) { entrenamiento ->
                EntrenamientoCard(
                    entrenamiento = entrenamiento,
                    onClick = { onSelect(entrenamiento) },
                    onDelete = { entrenamientoABorrar = entrenamiento },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

// ─── Rejilla del mes ──────────────────────────────────────────────────────────

@Composable
private fun CalendarioMes(
    calMonth: CalMonth,
    fechaColorMap: Map<SimpleDate, String>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val today = todaySimple()
    val todayCircleColor = MaterialTheme.colorScheme.outlineVariant
    val onBackground = MaterialTheme.colorScheme.onBackground
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val cells = buildList<Int?> {
        repeat(calMonth.startOffset) { add(null) }
        for (d in 1..calMonth.daysInMonth) add(d)
        while (size % 7 != 0) add(null)
    }
    val weeks = cells.chunked(7)

    val monthNames = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevMonth) {
                Icon(
                    Icons.Default.KeyboardArrowLeft,
                    contentDescription = "Mes anterior",
                    tint = onBackground,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "${monthNames[calMonth.month]} ${calMonth.year}",
                color = onBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            IconButton(onClick = onNextMonth) {
                Icon(
                    Icons.Default.KeyboardArrowRight,
                    contentDescription = "Mes siguiente",
                    tint = onBackground,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("L", "M", "X", "J", "V", "S", "D").forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (day != null) {
                            val cellDate = SimpleDate(calMonth.year, calMonth.month, day)
                            val workoutColor = fechaColorMap[cellDate]
                            val isToday = cellDate == today
                            val bgColor = when {
                                workoutColor != null -> parseHexColor(workoutColor)
                                isToday -> todayCircleColor
                                else -> Color.Transparent
                            }
                            val textColor = when {
                                workoutColor != null -> Color.White
                                isToday -> onSurface
                                else -> onBackground
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    color = textColor,
                                    fontSize = 13.sp,
                                    fontWeight = if (workoutColor != null || isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// ─── Tarjeta de entrenamiento ─────────────────────────────────────────────────

@Composable
private fun EntrenamientoCard(
    entrenamiento: EntrenamientoItem,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = parseHexColor(entrenamiento.color)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onClick() }
            .padding(start = 14.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = entrenamiento.rutinaNombre,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = formatFechaEspanol(entrenamiento),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = 18.dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(start = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.AccessTime, null, tint = accentColor, modifier = Modifier.size(13.dp))
                Text(
                    formatDuracion(entrenamiento.duracionSegundos),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.FitnessCenter, null, tint = accentColor, modifier = Modifier.size(13.dp))
                val n = entrenamiento.ejercicios.size
                Text(
                    "$n ejercicio${if (n != 1) "s" else ""}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ─── Detalle entrenamiento ────────────────────────────────────────────────────

@Composable
private fun DetalleEntrenamientoScreen(
    entrenamiento: EntrenamientoItem,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        "Volver",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = entrenamiento.rutinaNombre,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatFechaEspanol(entrenamiento),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.AccessTime, null, tint = logo, modifier = Modifier.size(14.dp))
                    Text(
                        formatDuracion(entrenamiento.duracionSegundos),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(entrenamiento.ejercicios) { ejercicio ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.FitnessCenter, null, tint = logo, modifier = Modifier.size(16.dp))
                            Text(
                                ejercicio.nombre,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Serie",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                modifier = Modifier.width(44.dp)
                            )
                            Text(
                                "Peso",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "Reps",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        ejercicio.series.forEachIndexed { i, serie ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${i + 1}",
                                    color = logo,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(44.dp)
                                )
                                Text(
                                    if (serie.peso.isBlank()) "—" else "${serie.peso} kg",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    if (serie.repeticiones.isBlank()) "—" else "${serie.repeticiones} reps",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (ejercicio.series.isEmpty()) {
                            Text(
                                "Sin series registradas",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Formatters ──────────────────────────────────────────────────────────────

private fun formatFechaEspanol(entrenamiento: EntrenamientoItem): String {
    val timestamp = entrenamiento.fecha ?: return "Fecha desconocida"
    val c = Calendar.getInstance().also { it.time = timestamp.toDate() }
    val dias = arrayOf("Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
    val meses = arrayOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    )
    return "${dias[c.get(Calendar.DAY_OF_WEEK) - 1]}, ${c.get(Calendar.DAY_OF_MONTH)} de ${meses[c.get(Calendar.MONTH)]}"
}

private fun formatDuracion(segundos: Long): String {
    val m = segundos / 60
    val s = segundos % 60
    return if (m > 0) "${m}min ${s}s" else "${s}s"
}
