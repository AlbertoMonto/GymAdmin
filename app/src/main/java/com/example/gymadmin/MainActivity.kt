package com.example.gymadmin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.gymadmin.data.ThemePreferences
import com.example.gymadmin.ui.theme.GymAdminTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

/**
 * Actividad principal y único punto de entrada de la app.
 * Inicializa Firebase Auth, aplica el tema visual y lanza el árbol de Compose.
 */
class MainActivity : ComponentActivity() {

    private lateinit var navHostController: NavHostController
    private lateinit var auth: FirebaseAuth

    /**
     * Se llama al crear la Activity. Inicializa Firebase Auth, lee la preferencia
     * de tema guardada en DataStore y arranca la UI con GymAdminTheme + NavigationWrapper.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
        val themePreferences = ThemePreferences(this)

        enableEdgeToEdge()
        setContent {
            navHostController = rememberNavController()
            // Observa el modo de tema guardado ("dark", "light" o "system")
            val themeMode by themePreferences.themeMode.collectAsState(initial = "dark")
            val systemDark = isSystemInDarkTheme()
            // Decide si usar tema oscuro según la preferencia del usuario
            val isDark = when (themeMode) {
                "light" -> false
                "system" -> systemDark
                else -> true // "dark" por defecto
            }
            GymAdminTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavigationWrapper(navHostController, auth)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
    }
}
