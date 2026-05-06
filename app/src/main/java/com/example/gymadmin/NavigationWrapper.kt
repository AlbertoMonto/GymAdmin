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

@Composable
fun NavigationWrapper(
    navHostController: NavHostController,
    auth: FirebaseAuth
) {
    NavHost(navController = navHostController, startDestination = "initial") {
        composable("initial") {
            InitialScreen(
                navigateToLogin = { navHostController.navigate("login") },
                navigateToSignUp = { navHostController.navigate("signUp") }
            )
        }
        composable("login") {
            LoginScreen(
                auth = auth,
                navigateToHome = { navHostController.navigate("home") },
                navigateToSignUp = { navHostController.navigate("signUp") }
            )
        }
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
