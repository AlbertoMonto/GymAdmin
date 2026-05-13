package com.example.gymadmin.presentation.cuenta

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.ThemePreferences
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de cuenta del alumno.
 * Gestiona el cambio de tema visual, el restablecimiento de contraseña y el cierre de sesión.
 * Extiende AndroidViewModel en lugar de ViewModel porque necesita el contexto de la
 * Application para acceder a DataStore a través de ThemePreferences.
 */
class CuentaViewmodel(application: Application) : AndroidViewModel(application) {

    private val themePreferences = ThemePreferences(application)
    private val auth = FirebaseAuth.getInstance()

    /**
     * StateFlow con el modo de tema actual ("dark", "light" o "system").
     * Se convierte de Flow a StateFlow para que la UI pueda observarlo eficientemente.
     * Se suscribe mientras haya suscriptores y mantiene el valor 5 segundos tras quedarse sin ellos.
     */
    val themeMode = themePreferences.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = "dark"
    )

    /**
     * Guarda el nuevo modo de tema en DataStore.
     * El cambio se aplica inmediatamente en toda la app gracias al Flow de ThemePreferences.
     */
    fun setTheme(mode: String) {
        viewModelScope.launch {
            themePreferences.setTheme(mode)
        }
    }

    /**
     * Envía un email de restablecimiento de contraseña al correo del usuario autenticado.
     * Llama al callback con true si el email se envió correctamente, false si hubo error.
     */
    fun resetPassword(onResult: (Boolean) -> Unit) {
        val email = auth.currentUser?.email ?: return
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    /**
     * Cierra la sesión del usuario en Firebase Auth y ejecuta el callback
     * para que la UI navegue de vuelta a la pantalla inicial.
     */
    fun signOut(onSignOut: () -> Unit) {
        auth.signOut()
        onSignOut()
    }
}
