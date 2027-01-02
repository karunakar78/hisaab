package com.hisaab.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

data class AppSettings(val theme: ThemeChoice, val lock: Boolean)

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private val themeKey = stringPreferencesKey("theme")
    private val lockKey = booleanPreferencesKey("app_lock")

    val settings = context.dataStore.data.map { prefs ->
        AppSettings(
            theme = ThemeChoice.entries.find { it.name == prefs[themeKey] } ?: ThemeChoice.SYSTEM,
            lock = prefs[lockKey] ?: false,
        )
    }

    suspend fun setTheme(theme: ThemeChoice) {
        context.dataStore.edit { it[themeKey] = theme.name }
    }

    suspend fun setLock(enabled: Boolean) {
        context.dataStore.edit { it[lockKey] = enabled }
    }
}
