package com.example.gymadmin.presentation.rutinas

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.model.EjercicioEnRutina
import com.example.gymadmin.model.RutinaItem
import com.example.gymadmin.ui.theme.Black
import com.example.gymadmin.ui.theme.Gray
import com.example.gymadmin.ui.theme.logo

@Composable
fun RutinasScreen(vm: RutinasViewModel = viewModel()) {
    val rutinas by vm.rutinas.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    var rutinaSeleccionada by remember { mutableStateOf<RutinaItem?>(null) }
    var rutinaAEliminar by remember { mutableStateOf<RutinaItem?>(null) }

    // Intercept hardware back when in detail view
    if (rutinaSeleccionada != null) {
        BackHandler { rutinaSeleccionada = null }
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

    if (rutinaAEliminar != null) {
        ConfirmarEliminarDialog(
            nombreRutina = rutinaAEliminar!!.nombre,
            onConfirm = {
                vm.eliminarRutina(rutinaAEliminar!!.id)
                if (rutinaSeleccionada?.id == rutinaAEliminar!!.id) {
                    rutinaSeleccionada = null
                }
                rutinaAEliminar = null
            },
            onDismiss = { rutinaAEliminar = null }
        )
    }

    if (rutinaSeleccionada != null) {
        DetalleRutinaScreen(
            rutina = rutinaSeleccionada!!,
            onBack = { rutinaSeleccionada = null },
            onEliminar = { rutinaAEliminar = rutinaSeleccionada }
        )
    } else {
        RutinasListScreen(
            rutinas = rutinas,
            isLoading = isLoading,
            onSelectRutina = { rutinaSeleccionada = it },
            onEliminarRutina = { rutinaAEliminar = it }
        )
    }
}

@Composable
private fun RutinasListScreen(
    rutinas: List<RutinaItem>,
    isLoading: Boolean,
    onSelectRutina: (RutinaItem) -> Unit,
    onEliminarRutina: (RutinaItem) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Cabecera
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mis Rutinas",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                if (!isLoading) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "(${rutinas.size})",
                        color = Color.Gray,
                        fontSize = 18.sp
                    )
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = logo)
                    }
                }

                rutinas.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = Color(0xFF3E3E3E),
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "Todavía no tienes rutinas",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Crea una desde la pestaña \"Crear\"",
                                color = Color(0xFF555555),
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(rutinas, key = { it.id }) { rutina ->
                            RutinaCard(
                                rutina = rutina,
                                onClick = { onSelectRutina(rutina) },
                                onEliminar = { onEliminarRutina(rutina) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RutinaCard(
    rutina: RutinaItem,
    onClick: () -> Unit,
    onEliminar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Gray)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rutina.nombre,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = logo,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = rutina.dia,
                    color = Color(0xFFAAAAAA),
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${rutina.ejercicios.size} ejercicio${if (rutina.ejercicios.size != 1) "s" else ""}",
                color = Color(0xFF777777),
                fontSize = 12.sp
            )
        }
        IconButton(onClick = onEliminar) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Eliminar rutina",
                tint = Color(0xFFFF4444)
            )
        }
    }
}

@Composable
private fun DetalleRutinaScreen(
    rutina: RutinaItem,
    onBack: () -> Unit,
    onEliminar: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var mostrarSnackbar by remember { mutableStateOf(false) }

    LaunchedEffect(mostrarSnackbar) {
        if (mostrarSnackbar) {
            snackbarHostState.showSnackbar("Próximamente")
            mostrarSnackbar = false
        }
    }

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
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
                Text(
                    text = rutina.nombre,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEliminar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar rutina",
                        tint = Color(0xFFFF4444)
                    )
                }
            }

            HorizontalDivider(color = Color(0xFF2E2E2E))

            // Info del día
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = logo,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = rutina.dia,
                    color = Color(0xFFAAAAAA),
                    fontSize = 14.sp
                )
            }

            // Lista de ejercicios
            if (rutina.ejercicios.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Esta rutina no tiene ejercicios",
                        color = Color.Gray,
                        fontSize = 15.sp
                    )
                }
            } else {
                Text(
                    text = "Ejercicios (${rutina.ejercicios.size})",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(rutina.ejercicios) { ejercicio ->
                        EjercicioDetalleItem(ejercicio)
                    }
                }
            }

            // Botón iniciar entrenamiento
            Button(
                onClick = { mostrarSnackbar = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = logo),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Iniciar Entrenamiento",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Composable
private fun EjercicioDetalleItem(ejercicio: EjercicioEnRutina) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Gray)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.FitnessCenter,
            contentDescription = null,
            tint = logo,
            modifier = Modifier
                .size(18.dp)
                .padding(end = 0.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ejercicio.nombre,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${ejercicio.series} series  ×  ${ejercicio.repeticiones} reps",
                color = Color(0xFF999999),
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun ConfirmarEliminarDialog(
    nombreRutina: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gray,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Eliminar rutina",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "¿Estás seguro de que quieres eliminar \"$nombreRutina\"? Esta acción no se puede deshacer.",
                color = Color(0xFFCCCCCC),
                fontSize = 14.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4444)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = Color.Gray)
            }
        }
    )
}
