package com.example.gymadmin.presentation.cuenta

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymadmin.data.ThemePreferences
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CuentaViewmodel(application: Application) : AndroidViewModel(application) {

    private val themePreferences = ThemePreferences(application)
    private val auth = FirebaseAuth.getInstance()

    val isDarkMode = themePreferences.isDarkMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            themePreferences.setDarkMode(enabled)
        }
    }

    fun resetPassword(onResult: (Boolean) -> Unit) {
        val email = auth.currentUser?.email ?: return
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun signOut(onSignOut: () -> Unit) {
        auth.signOut()
        onSignOut()
    }
}
