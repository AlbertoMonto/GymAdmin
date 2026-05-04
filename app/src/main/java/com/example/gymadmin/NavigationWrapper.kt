package com.example.gymadmin

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gymadmin.presentation.home.HomeScreen
import com.example.gymadmin.presentation.initial.InitialScreen
import com.example.gymadmin.presentation.login.LoginScreen
import com.example.gymadmin.presentation.signup.SignUpScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun NavigationWrapper(
    navHostController: NavHostController,
    auth: FirebaseAuth
) {
    NavHost(navController = navHostController, startDestination = "initial"){
        composable("initial"){
            InitialScreen(
                navigateToLogin = {navHostController.navigate("login")},
                navigateToSignUp = {navHostController.navigate("signUp")}
            )
        }
        composable("login"){
            LoginScreen(auth){navHostController.navigate("home")}
        }
        composable("signUp"){
            SignUpScreen(auth)
        }
        composable("home"){
            HomeScreen()
        }
    }
}