package com.example.gymadmin.presentation.resumen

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymadmin.model.ResumenMensual
import com.example.gymadmin.model.ResumenRutina
import com.example.gymadmin.ui.theme.logo
import com.example.gymadmin.util.MesUtil
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberEndAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.chart.line.lineSpec
import com.patrykandpatrick.vico.compose.component.lineComponent
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.chart.composed.plus
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf
import com.patrykandpatrick.vico.core.entry.composed.ComposedChartEntryModelProducer

@Composable
fun ResumenMensualScreen(
    mesInicial: String? = null,
    onBack: () -> Unit = {},
    viewmodel: ResumenMensualViewModel = viewModel()
) {
    LaunchedEffect(mesInicial) { viewmodel.inicializarCon(mesInicial) }

    val mesSeleccionado by viewmodel.mesSeleccionado.collectAsState()
    val resumen by viewmodel.resumen.collectAsState()
    val mesesPrevios by viewmodel.mesesPrevios.collectAsState()
    val estancados by viewmodel.estancados.collectAsState()
    val isLoading by viewmodel.isLoading.collectAsState()

    val esMesActual = mesSeleccionado == MesUtil.yyyyMMActual()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                "Resumen mensual",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Selector de mes: flechas <- / ->, sin fecha futura
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewmodel.mesAnterior() }) {
                Text("‹", color = logo, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = MesUtil.formatoMes(mesSeleccionado).replaceFirstChar { it.uppercase() },
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            IconButton(onClick = { viewmodel.mesSiguiente() }, enabled = !esMesActual) {
                Text(
                    "›",
                    color = if (esMesActual) MaterialTheme.colorScheme.outlineVariant else logo,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        when {
            isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = logo)
            }

            resumen == null || resumen!!.diasEntrenados == 0 -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Sin entrenamientos registrados este mes",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 15.sp
                )
            }

            else -> {
                val mesesTendencia = remember(mesesPrevios, resumen) {
                    (mesesPrevios.takeLast(5) + resumen!!)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    item { DiasEntrenadosCard(resumen!!) }
                    item { VolumenCard(resumen!!, mesesTendencia) }
                    item { E1RMCard(resumen!!, mesesTendencia) }
                    item { PrsCard(resumen!!) }
                    if (esMesActual) {
                        item { EstancadosCard(estancados) }
                    }
                    item { PesoYVolumenCard(resumen!!, mesesTendencia) }
                    item { DuracionCard(resumen!!) }
                }
            }
        }
    }
}

/** Eje inferior que muestra [etiquetas] por índice (nombre de mes o de rutina) en vez de 0,1,2... */
@Composable
private fun etiquetaBottomAxis(etiquetas: List<String>) = rememberBottomAxis(
    valueFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
        etiquetas.getOrNull(value.toInt()) ?: ""
    }
)

@Composable
private fun ResumenCardContainer(titulo: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(titulo, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        content()
    }
}

@Composable
private fun DiasEntrenadosCard(resumen: ResumenMensual) {
    ResumenCardContainer("Días entrenados") {
        Text(
            "${resumen.diasEntrenados} días",
            color = logo,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        if (resumen.diasEntrenadosPorRutina.size >= 2) {
            val entryProducer = remember(resumen.diasEntrenadosPorRutina) {
                ChartEntryModelProducer(
                    resumen.diasEntrenadosPorRutina.mapIndexed { idx, r -> entryOf(idx.toFloat(), r.valor.toFloat()) }
                )
            }
            Chart(
                chart = columnChart(columns = listOf(lineComponent(color = logo, thickness = 20.dp))),
                chartModelProducer = entryProducer,
                startAxis = rememberStartAxis(),
                bottomAxis = etiquetaBottomAxis(resumen.diasEntrenadosPorRutina.map { it.nombre.ifBlank { "?" }.take(10) }),
                modifier = Modifier.fillMaxWidth().height(160.dp)
            )
        }
        resumen.diasEntrenadosPorRutina.sortedByDescending { it.valor }.forEach { r ->
            EstadisticaRutinaRow(r, sufijo = "días")
        }
    }
}

@Composable
private fun VolumenCard(resumen: ResumenMensual, mesesTendencia: List<ResumenMensual>) {
    ResumenCardContainer("Volumen total") {
        Text(
            "${"%,.0f".format(resumen.volumenTotal)} kg",
            color = logo,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        if (mesesTendencia.size >= 2) {
            Text(
                "Tendencia (últimos ${mesesTendencia.size} meses)",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
            val entryProducer = remember(mesesTendencia) {
                ChartEntryModelProducer(
                    mesesTendencia.mapIndexed { idx, m -> entryOf(idx.toFloat(), m.volumenTotal.toFloat()) }
                )
            }
            Chart(
                chart = lineChart(lines = listOf(lineSpec(lineColor = logo))),
                chartModelProducer = entryProducer,
                startAxis = rememberStartAxis(),
                bottomAxis = etiquetaBottomAxis(mesesTendencia.map { MesUtil.formatoMes(it.yyyyMM).take(3) }),
                modifier = Modifier.fillMaxWidth().height(140.dp)
            )
        }
        if (resumen.volumenPorRutina.isNotEmpty()) {
            Text(
                "Por rutina (no comparable entre sí)",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
            resumen.volumenPorRutina.sortedByDescending { it.valor }.forEach { r ->
                EstadisticaRutinaRow(r, sufijo = "kg", formato = "%,.0f")
            }
        }
    }
}

@Composable
private fun E1RMCard(resumen: ResumenMensual, mesesTendencia: List<ResumenMensual>) {
    if (resumen.mejorE1RMPorEjercicio.isEmpty()) return
    ResumenCardContainer("e1RM (mejor set) por ejercicio") {
        resumen.mejorE1RMPorEjercicio.sortedByDescending { it.e1RM }.forEach { mejor ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(mejor.nombre, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("${"%.1f".format(mejor.e1RM)} kg", color = logo, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                val puntos = mesesTendencia
                    .mapNotNull { mes -> mes.mejorE1RMPorEjercicio.find { it.nombreNormalizado == mejor.nombreNormalizado }?.let { mes to it } }
                if (puntos.size >= 2) {
                    val entryProducer = remember(puntos) {
                        ChartEntryModelProducer(
                            puntos.mapIndexed { idx, (_, e1rm) -> entryOf(idx.toFloat(), e1rm.e1RM.toFloat()) }
                        )
                    }
                    Chart(
                        chart = lineChart(lines = listOf(lineSpec(lineColor = logo))),
                        chartModelProducer = entryProducer,
                        startAxis = rememberStartAxis(),
                        bottomAxis = etiquetaBottomAxis(puntos.map { (mes, _) -> MesUtil.formatoMes(mes.yyyyMM).take(3) }),
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrsCard(resumen: ResumenMensual) {
    val titulo = if (resumen.esPrimerMesConDatos) "Primeros registros" else "PRs del mes"
    ResumenCardContainer(titulo) {
        if (resumen.prsDelMes.isEmpty()) {
            Text("Sin marcas nuevas este mes", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        } else {
            resumen.prsDelMes.forEach { nombre ->
                Text("• $nombre", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun EstancadosCard(estancados: List<String>) {
    ResumenCardContainer("Ejercicios estancados (últimas 4 semanas)") {
        if (estancados.isEmpty()) {
            Text("Ninguno — progresando en todos", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        } else {
            estancados.forEach { nombre ->
                Text("• $nombre", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun PesoYVolumenCard(resumen: ResumenMensual, mesesTendencia: List<ResumenMensual>) {
    val pesoMedio = resumen.pesoCorporalMedio
    ResumenCardContainer("Peso corporal y volumen") {
        Text(
            if (pesoMedio != null) "Peso medio: ${"%.1f".format(pesoMedio)} kg" else "Peso medio: sin registros este mes",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp
        )
        Text(
            "Volumen total: ${"%,.0f".format(resumen.volumenTotal)} kg",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp
        )

        val pesoSerie = remember(mesesTendencia) {
            mesesTendencia.mapIndexedNotNull { idx, m -> m.pesoCorporalMedio?.let { idx to it } }
        }
        val volumenSerie = remember(mesesTendencia) {
            mesesTendencia.mapIndexed { idx, m -> idx to m.volumenTotal }
        }

        if (pesoSerie.size >= 2) {
            Text(
                "Tendencia (${mesesTendencia.size} meses) — eje izquierdo: peso (kg); eje derecho: volumen (kg)",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
            val secundario = MaterialTheme.colorScheme.secondary
            val pesoChart = lineChart(
                lines = listOf(lineSpec(lineColor = logo)),
                targetVerticalAxisPosition = AxisPosition.Vertical.Start
            )
            val volumenChart = lineChart(
                lines = listOf(lineSpec(lineColor = secundario)),
                targetVerticalAxisPosition = AxisPosition.Vertical.End
            )
            val composedProducer = remember(pesoSerie, volumenSerie) {
                ComposedChartEntryModelProducer.build {
                    add(pesoSerie.map { (idx, v) -> entryOf(idx.toFloat(), v.toFloat()) })
                    add(volumenSerie.map { (idx, v) -> entryOf(idx.toFloat(), v.toFloat()) })
                }
            }
            Chart(
                chart = pesoChart + volumenChart,
                chartModelProducer = composedProducer,
                startAxis = rememberStartAxis(),
                endAxis = rememberEndAxis(),
                bottomAxis = etiquetaBottomAxis(mesesTendencia.map { MesUtil.formatoMes(it.yyyyMM).take(3) }),
                modifier = Modifier.fillMaxWidth().height(140.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("● Peso", color = logo, fontSize = 11.sp)
                Text("● Volumen", color = secundario, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun DuracionCard(resumen: ResumenMensual) {
    ResumenCardContainer("Duración media de sesión") {
        Text(
            "${"%.0f".format(resumen.duracionMediaMinutos)} min",
            color = logo,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EstadisticaRutinaRow(r: ResumenRutina, sufijo: String, formato: String = "%.0f") {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            r.nombre.ifBlank { "(sin nombre)" },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Text(
            "${formato.format(r.valor)} $sufijo",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
