package com.example.gymadmin.presentation.main

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gymadmin.presentation.crearrutina.CrearRutinaScreen
import com.example.gymadmin.presentation.cuenta.CuentaScreen
import com.example.gymadmin.presentation.entrenamiento.ActiveWorkoutViewModel
import com.example.gymadmin.presentation.entrenamiento.EntrenamientoScreen
import com.example.gymadmin.presentation.entrenamiento.formatTiempo
import com.example.gymadmin.presentation.historial.HistorialScreen
import com.example.gymadmin.presentation.home.HomeScreen
import com.example.gymadmin.presentation.peso.PesoScreen
import com.example.gymadmin.presentation.resumen.ResumenMensualScreen
import com.example.gymadmin.presentation.rutinas.RutinasScreen
import com.example.gymadmin.ui.theme.logo

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home_tab", "Inicio", Icons.Default.Home)
    object Rutinas : BottomNavItem("rutinas_tab", "Mis Rutinas", Icons.Default.FitnessCenter)
    object Historial : BottomNavItem("historial_tab", "Historial", Icons.Default.History)
    object CrearRutina : BottomNavItem("crear_rutina_tab", "Crear", Icons.Default.Add)
    object Cuenta : BottomNavItem("cuenta_tab", "Mi Cuenta", Icons.Default.Person)
}

private val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Rutinas,
    BottomNavItem.Historial,
    BottomNavItem.CrearRutina,
    BottomNavItem.Cuenta
)

@SuppressLint("ContextCastToActivity")
@Composable
fun MainScreen(onSignOut: () -> Unit) {
    val activity = LocalContext.current as ComponentActivity
    val activeVm: ActiveWorkoutViewModel = viewModel(viewModelStoreOwner = activity)

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route ?: ""

    val isWorkoutActive by activeVm.isActive.collectAsState()
    val wRutinaNombre by activeVm.rutinaNombre.collectAsState()
    val wRutinaColor by activeVm.rutinaColor.collectAsState()
    val wSegundos by activeVm.segundos.collectAsState()

    val showBanner = isWorkoutActive && !currentRoute.startsWith("entrenamiento")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (showBanner) {
                ActiveWorkoutBanner(
                    rutinaNombre = wRutinaNombre,
                    segundos = wSegundos,
                    rutinaColor = wRutinaColor,
                    onVolver = {
                        navController.navigate("entrenamiento") {
                            launchSingleTop = true
                        }
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
                bottomNavItems.forEach { item ->
                    val selected = currentDestination?.hierarchy
                        ?.any { it.route == item.route } == true
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(BottomNavItem.Home.route) {
                HomeScreen(
                    onComenzarEntrenamiento = {
                        navController.navigate(BottomNavItem.Rutinas.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onVerHistorial = {
                        navController.navigate(BottomNavItem.Historial.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onVerRutinas = {
                        navController.navigate(BottomNavItem.Rutinas.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onVerPeso = { navController.navigate("peso") },
                    onVerResumenMensual = { mesInicial ->
                        val ruta = if (mesInicial != null) "resumen_mensual?mes=$mesInicial" else "resumen_mensual"
                        navController.navigate(ruta)
                    }
                )
            }
            composable(BottomNavItem.Rutinas.route) {
                RutinasScreen(
                    onIniciarEntrenamiento = { rutinaId ->
                        if (!activeVm.isActive.value) {
                            activeVm.iniciarEntrenamiento(rutinaId)
                        }
                        navController.navigate("entrenamiento") {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable("peso") { PesoScreen(onBack = { navController.popBackStack() }) }
            composable(BottomNavItem.Historial.route) { HistorialScreen() }
            composable(BottomNavItem.CrearRutina.route) { CrearRutinaScreen() }
            composable(BottomNavItem.Cuenta.route) { CuentaScreen(onSignOut = onSignOut) }

            composable("entrenamiento") {
                EntrenamientoScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = "resumen_mensual?mes={mes}",
                arguments = listOf(navArgument("mes") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { backStackEntry ->
                ResumenMensualScreen(
                    mesInicial = backStackEntry.arguments?.getString("mes"),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun ActiveWorkoutBanner(
    rutinaNombre: String,
    segundos: Long,
    rutinaColor: String,
    onVolver: () -> Unit
) {
    val accentColor = parseHexColor(rutinaColor)

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rutinaNombre.ifBlank { "Entrenamiento en curso" },
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("EN CURSO", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    Text(
                        text = formatTiempo(segundos),
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            TextButton(onClick = onVolver) {
                Text(
                    "Volver",
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}

private fun parseHexColor(hex: String): androidx.compose.ui.graphics.Color {
    if (hex.isBlank()) return logo
    return try {
        val argb = 0xFF000000L or hex.removePrefix("#").toLong(16)
        androidx.compose.ui.graphics.Color(argb)
    } catch (_: Exception) {
        logo
    }
}
