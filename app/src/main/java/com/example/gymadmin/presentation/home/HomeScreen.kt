package com.example.gymadmin.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.ui.theme.Black
import com.example.gymadmin.ui.theme.ShapeButton
import com.example.gymadmin.ui.theme.logo
import java.util.Calendar

@Composable
fun HomeScreen(
    viewmodel: HomeViewmodel = viewModel(),
    onComenzarEntrenamiento: () -> Unit = {},
    onVerHistorial: () -> Unit = {},
    onVerRutinas: () -> Unit = {}
) {
    val ultimosEntrenamientos by viewmodel.ultimosEntrenamientos.collectAsState()
    val isLoading by viewmodel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Hola, Atleta",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        HomeActionButton(
            label = "Comenzar entrenamiento",
            containerColor = logo,
            onClick = onComenzarEntrenamiento
        )
        HomeActionButton(
            label = "Ver mis entrenamientos",
            containerColor = ShapeButton,
            onClick = onVerHistorial
        )
        HomeActionButton(
            label = "Ver mis rutinas",
            containerColor = ShapeButton,
            onClick = onVerRutinas
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Últimos entrenamientos",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        when {
            isLoading -> Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = logo, modifier = Modifier.size(28.dp))
            }

            ultimosEntrenamientos.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = Color(0xFF3E3E3E),
                        modifier = Modifier.size(52.dp)
                    )
                    Text(
                        "¡Empieza tu primer entrenamiento!",
                        color = Color.Gray,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ultimosEntrenamientos.forEach { entrenamiento ->
                    UltimoEntrenamientoCard(entrenamiento)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun UltimoEntrenamientoCard(entrenamiento: UltimoEntrenamientoResumen) {
    val accentColor = parseHexColor(entrenamiento.rutinaColor)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF393939))
    ) {
        // Barra lateral de color
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(accentColor)
        )

        // Contenido
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = entrenamiento.rutinaNombre,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = formatFechaHome(entrenamiento),
                color = Color(0xFFAAAAAA),
                fontSize = 13.sp
            )
            Text(
                text = formatDuracionHome(entrenamiento.duracionSegundos),
                color = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HomeActionButton(label: String, containerColor: Color, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(label, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

private fun parseHexColor(hex: String): Color {
    if (hex.isBlank()) return logo
    return try {
        val argb = 0xFF000000L or hex.removePrefix("#").toLong(16)
        Color(argb)
    } catch (_: Exception) {
        logo
    }
}

private fun formatFechaHome(entrenamiento: UltimoEntrenamientoResumen): String {
    val ts = entrenamiento.fecha ?: return "Sin fecha"
    val c = Calendar.getInstance().also { it.time = ts.toDate() }
    val dias = arrayOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")
    val meses = arrayOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    return "${dias[c.get(Calendar.DAY_OF_WEEK) - 1]} ${c.get(Calendar.DAY_OF_MONTH)} ${meses[c.get(Calendar.MONTH)]}"
}

private fun formatDuracionHome(segundos: Long): String {
    val m = segundos / 60
    val s = segundos % 60
    return if (m > 0) "${m}min ${s}s" else "${s}s"
}
