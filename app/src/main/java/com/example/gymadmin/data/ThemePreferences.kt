package com.example.gymadmin.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Gestiona la preferencia de tema visual (dark/light/system) usando DataStore,
 * que es el almacenamiento local persistente recomendado por Google en Android.
 */
class ThemePreferences(private val context: Context) {

    companion object {
        /** Clave usada para guardar y leer el modo de tema en DataStore */
        val THEME_KEY = stringPreferencesKey("theme_mode")
    }

    /**
     * Flow que emite el modo de tema guardado ("dark", "light" o "system").
     * Si no hay ningún valor guardado, devuelve "dark" por defecto.
     * La UI puede observar este Flow para reaccionar automáticamente a los cambios.
     */
    val themeMode: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[THEME_KEY] ?: "dark" }

    /**
     * Guarda el nuevo modo de tema en DataStore de forma persistente.
     * Es una función suspendida porque DataStore usa coroutines internamente.
     */
    suspend fun setTheme(mode: String) {
        context.dataStore.edit { prefs ->
            prefs[THEME_KEY] = mode
        }
    }
}
