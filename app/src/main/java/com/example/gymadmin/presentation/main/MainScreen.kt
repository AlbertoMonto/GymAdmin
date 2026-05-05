package com.example.gymadmin.presentation.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gymadmin.presentation.crearrutina.CrearRutinaScreen
import com.example.gymadmin.presentation.cuenta.CuentaScreen
import com.example.gymadmin.presentation.home.HomeScreen
import com.example.gymadmin.presentation.rutinas.RutinasScreen
import com.example.gymadmin.ui.theme.Black
import com.example.gymadmin.ui.theme.logo

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home_tab", "Inicio", Icons.Default.Home)
    object Rutinas : BottomNavItem("rutinas_tab", "Mis Rutinas", Icons.Default.FitnessCenter)
    object CrearRutina : BottomNavItem("crear_rutina_tab", "Crear", Icons.Default.Add)
    object Cuenta : BottomNavItem("cuenta_tab", "Mi Cuenta", Icons.Default.Person)
}

private val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Rutinas,
    BottomNavItem.CrearRutina,
    BottomNavItem.Cuenta
)

@Composable
fun MainScreen(onSignOut: () -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = Black,
        bottomBar = {
            NavigationBar(containerColor = Black) {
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
                            selectedIconColor = logo,
                            selectedTextColor = logo,
                            indicatorColor = Color(0xFF1E1E1E),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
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
            composable(BottomNavItem.Home.route) { HomeScreen() }
            composable(BottomNavItem.Rutinas.route) { RutinasScreen() }
            composable(BottomNavItem.CrearRutina.route) { CrearRutinaScreen() }
            composable(BottomNavItem.Cuenta.route) { CuentaScreen(onSignOut = onSignOut) }
        }
    }
}
