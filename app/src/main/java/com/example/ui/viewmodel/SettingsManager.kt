package com.example.ui.viewmodel

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore by preferencesDataStore(name = "settings")

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

@Singleton
class SettingsManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val THEME_KEY = intPreferencesKey("theme_mode")
    private val NOTIFICATIONS_KEY = booleanPreferencesKey("notifications_enabled")
    private val BACKUP_FOLDER_URI_KEY = stringPreferencesKey("backup_folder_uri")
    private val AUTO_BACKUP_ENABLED_KEY = booleanPreferencesKey("auto_backup_enabled")
    private val LAST_BACKUP_TIME_KEY = longPreferencesKey("last_backup_time")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { preferences ->
        when (preferences[THEME_KEY] ?: ThemeMode.SYSTEM.ordinal) {
            ThemeMode.LIGHT.ordinal -> ThemeMode.LIGHT
            ThemeMode.DARK.ordinal -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_KEY] ?: true
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = mode.ordinal
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_KEY] = enabled
        }
    }

    // --- Automated backup (SAF folder, works with Google Drive when the user picks it) ---

    val backupFolderUri: Flow<String?> = context.dataStore.data.map { it[BACKUP_FOLDER_URI_KEY] }
    val autoBackupEnabled: Flow<Boolean> = context.dataStore.data.map { it[AUTO_BACKUP_ENABLED_KEY] ?: false }
    val lastBackupTime: Flow<Long?> = context.dataStore.data.map { it[LAST_BACKUP_TIME_KEY] }

    suspend fun setBackupFolderUri(uri: String?) {
        context.dataStore.edit { preferences ->
            if (uri == null) preferences.remove(BACKUP_FOLDER_URI_KEY) else preferences[BACKUP_FOLDER_URI_KEY] = uri
        }
    }

    suspend fun setAutoBackupEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences -> preferences[AUTO_BACKUP_ENABLED_KEY] = enabled }
    }

    suspend fun setLastBackupTime(time: Long) {
        context.dataStore.edit { preferences -> preferences[LAST_BACKUP_TIME_KEY] = time }
    }

    /** Synchronous-style read for use inside a Worker, which has no Compose lifecycle to collect from. */
    suspend fun getBackupFolderUriOnce(): String? = backupFolderUri.first()
    suspend fun isAutoBackupEnabledOnce(): Boolean = autoBackupEnabled.first()
}
