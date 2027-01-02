package com.hisaab.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

enum class ThemeChoice { SYSTEM, LIGHT, DARK }

data class AppSettings(val theme: ThemeChoice, val lock: Boolean, val lastBackup: Long? = null)

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private val themeKey = stringPreferencesKey("theme")
    private val lockKey = booleanPreferencesKey("app_lock")
    private val backupKey = longPreferencesKey("last_backup")

    val settings = context.dataStore.data.map { prefs ->
        AppSettings(
            theme = ThemeChoice.entries.find { it.name == prefs[themeKey] } ?: ThemeChoice.SYSTEM,
            lock = prefs[lockKey] ?: false,
            lastBackup = prefs[backupKey],
        )
    }

    suspend fun setLastBackup(day: Long) {
        context.dataStore.edit { it[backupKey] = day }
    }

    suspend fun setTheme(theme: ThemeChoice) {
        context.dataStore.edit { it[themeKey] = theme.name }
    }

    suspend fun setLock(enabled: Boolean) {
        context.dataStore.edit { it[lockKey] = enabled }
    }
}
