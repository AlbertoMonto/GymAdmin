package com.example.gymadmin.presentation.historial

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.model.EntrenamientoItem
import com.example.gymadmin.ui.theme.Black
import com.example.gymadmin.ui.theme.Gray
import com.example.gymadmin.ui.theme.logo
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HistorialScreen(vm: HistorialViewModel = viewModel()) {
    val entrenamientos by vm.entrenamientos.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    var seleccionado by remember { mutableStateOf<EntrenamientoItem?>(null) }

    if (seleccionado != null) {
        BackHandler { seleccionado = null }
    }

    if (error != null) {
        AlertDialog(
            onDismissRequest = { vm.clearError() },
            title = { Text("Error", color = Color.White, fontWeight = FontWeight.Bold) },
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

    if (seleccionado != null) {
        DetalleEntrenamientoScreen(
            entrenamiento = seleccionado!!,
            onBack = { seleccionado = null }
        )
    } else {
        HistorialListScreen(
            entrenamientos = entrenamientos,
            isLoading = isLoading,
            onSelect = { seleccionado = it }
        )
    }
}

@Composable
private fun HistorialListScreen(
    entrenamientos: List<EntrenamientoItem>,
    isLoading: Boolean,
    onSelect: (EntrenamientoItem) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Historial",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                if (!isLoading && entrenamientos.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Text("(${entrenamientos.size})", color = Color.Gray, fontSize = 18.sp)
                }
            }

            when {
                isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = logo)
                }

                entrenamientos.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = Color(0xFF3E3E3E),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            "Todavía no has completado entrenamientos",
                            color = Color.Gray,
                            fontSize = 15.sp
                        )
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(entrenamientos, key = { it.id }) { entrenamiento ->
                        EntrenamientoCard(entrenamiento = entrenamiento, onClick = { onSelect(entrenamiento) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EntrenamientoCard(entrenamiento: EntrenamientoItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Gray)
            .clickable { onClick() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = entrenamiento.rutinaNombre,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = formatFecha(entrenamiento),
            color = Color(0xFFAAAAAA),
            fontSize = 13.sp
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.AccessTime, null, tint = logo, modifier = Modifier.size(13.dp))
                Text(formatDuracion(entrenamiento.duracionSegundos), color = Color.Gray, fontSize = 12.sp)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.FitnessCenter, null, tint = logo, modifier = Modifier.size(13.dp))
                val n = entrenamiento.ejercicios.size
                Text(
                    "$n ejercicio${if (n != 1) "s" else ""}",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun DetalleEntrenamientoScreen(
    entrenamiento: EntrenamientoItem,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Barra superior
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White)
                }
                Text(
                    text = entrenamiento.rutinaNombre,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = Color(0xFF2E2E2E))

            // Fecha y duración
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatFecha(entrenamiento),
                    color = Color(0xFFAAAAAA),
                    fontSize = 13.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.AccessTime, null, tint = logo, modifier = Modifier.size(14.dp))
                    Text(
                        formatDuracion(entrenamiento.duracionSegundos),
                        color = Color(0xFFAAAAAA),
                        fontSize = 13.sp
                    )
                }
            }

            HorizontalDivider(color = Color(0xFF2E2E2E))

            // Lista de ejercicios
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
                            .background(Gray)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.FitnessCenter,
                                null,
                                tint = logo,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                ejercicio.nombre,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        HorizontalDivider(color = Color(0xFF555555))

                        // Cabecera
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Serie", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.width(44.dp))
                            Text("Peso", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text("Reps", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.weight(1f))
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
                                    text = if (serie.peso.isBlank()) "—" else "${serie.peso} kg",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (serie.repeticiones.isBlank()) "—" else "${serie.repeticiones} reps",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (ejercicio.series.isEmpty()) {
                            Text("Sin series registradas", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun formatFecha(entrenamiento: EntrenamientoItem): String {
    val timestamp = entrenamiento.fecha ?: return "Fecha desconocida"
    return SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(timestamp.toDate())
}

private fun formatDuracion(segundos: Long): String {
    val m = segundos / 60
    val s = segundos % 60
    return if (m > 0) "${m}min ${s}s" else "${s}s"
}
