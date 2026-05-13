package com.example.gymadmin

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gymadmin.presentation.initial.InitialScreen
import com.example.gymadmin.presentation.login.LoginScreen
import com.example.gymadmin.presentation.main.MainScreen
import com.example.gymadmin.presentation.signup.SignUpScreen
import com.google.firebase.auth.FirebaseAuth

/**
 * Define el grafo de navegación completo de la app.
 * Gestiona las 4 rutas principales: initial, login, signUp y home.
 */
@Composable
fun NavigationWrapper(
    navHostController: NavHostController,
    auth: FirebaseAuth
) {
    NavHost(navController = navHostController, startDestination = "initial") {

        // Pantalla de bienvenida — punto de partida al abrir la app
        composable("initial") {
            InitialScreen(
                navigateToLogin = { navHostController.navigate("login") },
                navigateToSignUp = { navHostController.navigate("signUp") }
            )
        }

        // Pantalla de inicio de sesión con email y contraseña
        composable("login") {
            LoginScreen(
                auth = auth,
                navigateToHome = { navHostController.navigate("home") },
                navigateToSignUp = { navHostController.navigate("signUp") }
            )
        }

        // Pantalla de registro de nueva cuenta
        // Al registrarse con éxito limpia la pila de navegación para que
        // el botón atrás no vuelva a la pantalla de bienvenida
        composable("signUp") {
            SignUpScreen(
                auth = auth,
                navigateToHome = {
                    navHostController.navigate("home") {
                        popUpTo("initial") { inclusive = true }
                    }
                },
                navigateToLogin = { navHostController.popBackStack() }
            )
        }

        // Pantalla principal de la app (con barra de navegación inferior)
        // Al cerrar sesión limpia toda la pila y vuelve a "initial"
        composable("home") {
            MainScreen(
                onSignOut = {
                    navHostController.navigate("initial") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
