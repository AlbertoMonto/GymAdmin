package com.example.gymadmin.presentation.entrenamiento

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.model.EjercicioSesion
import com.example.gymadmin.ui.theme.Black
import com.example.gymadmin.ui.theme.Gray
import com.example.gymadmin.ui.theme.logo

@Composable
fun EntrenamientoScreen(
    rutinaId: String,
    onBack: () -> Unit,
    vm: EntrenamientoViewModel = viewModel(factory = EntrenamientoViewModel.provideFactory(rutinaId))
) {
    val rutinaNombre by vm.rutinaNombre.collectAsState()
    val ejercicios by vm.ejercicios.collectAsState()
    val segundos by vm.segundos.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val guardadoExitoso by vm.guardadoExitoso.collectAsState()
    val error by vm.error.collectAsState()

    LaunchedEffect(guardadoExitoso) {
        if (guardadoExitoso) onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        // Barra superior fija
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
            }
            Text(
                text = rutinaNombre.ifBlank { "Entrenamiento" },
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatTiempo(segundos),
                color = logo,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 16.dp)
            )
        }

        HorizontalDivider(color = Color(0xFF2E2E2E))

        if (isLoading && ejercicios.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = logo)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(ejercicios.size) { eIdx ->
                    EjercicioSesionCard(
                        ejercicio = ejercicios[eIdx],
                        onPesoChange = { sIdx, v -> vm.onPesoChange(eIdx, sIdx, v) },
                        onRepsChange = { sIdx, v -> vm.onRepsChange(eIdx, sIdx, v) },
                        onAddSerie = { vm.addSerie(eIdx) }
                    )
                }
            }
        }

        // Botón finalizar fijo en el fondo
        Button(
            onClick = { vm.guardarEntrenamiento() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = logo),
            shape = RoundedCornerShape(12.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
            } else {
                Icon(
                    Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Finalizar Entrenamiento",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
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
}

@Composable
private fun EjercicioSesionCard(
    ejercicio: EjercicioSesion,
    onPesoChange: (serieIdx: Int, valor: String) -> Unit,
    onRepsChange: (serieIdx: Int, valor: String) -> Unit,
    onAddSerie: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Gray)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = ejercicio.nombre,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        HorizontalDivider(color = Color(0xFF555555))

        // Cabecera de columnas
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Serie",
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier.width(48.dp)
            )
            Text(
                "Peso (kg)",
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Reps",
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
        }

        ejercicio.series.forEachIndexed { sIdx, serie ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${sIdx + 1}",
                    color = logo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(48.dp)
                )
                OutlinedTextField(
                    value = serie.peso,
                    onValueChange = { v ->
                        onPesoChange(sIdx, v.filter { it.isDigit() || it == '.' })
                    },
                    placeholder = { Text("0", color = Color(0xFF666666), fontSize = 13.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = LocalTextStyle.current.copy(
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    ),
                    colors = serieFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                )
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(
                    value = serie.repeticiones,
                    onValueChange = { v ->
                        onRepsChange(sIdx, v.filter { it.isDigit() })
                    },
                    placeholder = { Text("0", color = Color(0xFF666666), fontSize = 13.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = LocalTextStyle.current.copy(
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    ),
                    colors = serieFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                )
            }
        }

        TextButton(
            onClick = onAddSerie,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("+ Añadir serie", color = logo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun serieFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = logo,
    unfocusedBorderColor = Color(0xFF555555),
    cursorColor = logo
)

private fun formatTiempo(segundos: Long): String {
    val h = segundos / 3600
    val m = (segundos % 3600) / 60
    val s = segundos % 60
    return if (h > 0) "%02d:%02d:%02d".format(h, m, s)
    else "%02d:%02d".format(m, s)
}
