package com.smartnotes.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.smartNotesSettings by preferencesDataStore(name = "smartnotes_settings")
private val DARK_THEME = booleanPreferencesKey("dark_theme")

val Context.darkThemeFlow: Flow<Boolean>
    get() = smartNotesSettings.data.map { preferences -> preferences[DARK_THEME] ?: true }

suspend fun Context.setDarkTheme(enabled: Boolean) {
    smartNotesSettings.edit { preferences -> preferences[DARK_THEME] = enabled }
}
