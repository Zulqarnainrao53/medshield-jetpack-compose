package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.MedShieldPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "medshield_theme_prefs")

data class ThemeChoice(
    val palette: MedShieldPalette = MedShieldPalette.CLINICAL_BLUE,
    val darkMode: Boolean = false
)

class ThemePreferenceStore(private val context: Context) {
    private val keyPalette = stringPreferencesKey("theme_palette_id")
    private val keyDark = booleanPreferencesKey("theme_dark_mode")

    val themeFlow: Flow<ThemeChoice> = context.themeDataStore.data.map { prefs ->
        ThemeChoice(
            palette = MedShieldPalette.fromId(prefs[keyPalette] ?: MedShieldPalette.CLINICAL_BLUE.id),
            darkMode = prefs[keyDark] ?: false
        )
    }

    suspend fun save(palette: MedShieldPalette, darkMode: Boolean) {
        context.themeDataStore.edit { prefs ->
            prefs[keyPalette] = palette.id
            prefs[keyDark] = darkMode
        }
    }
}
