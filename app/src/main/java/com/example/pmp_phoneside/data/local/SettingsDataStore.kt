package com.example.pmp_phoneside.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "server_settings")

data class ServerSettings(
    val serverUrl: String = "",
    val musicFolderPath: String = ""
)

class SettingsDataStore(
    private val context: Context
) {
    private val serverUrlKey = stringPreferencesKey("server_url")
    private val musicFolderPathKey = stringPreferencesKey("music_folder_path")

    val settings: Flow<ServerSettings> = context.settingsDataStore.data.map { preferences ->
        ServerSettings(
            serverUrl = preferences[serverUrlKey].orEmpty(),
            musicFolderPath = preferences[musicFolderPathKey].orEmpty()
        )
    }

    suspend fun save(serverUrl: String, musicFolderPath: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[serverUrlKey] = serverUrl.trim().trimEnd('/')
            preferences[musicFolderPathKey] = musicFolderPath.trim()
        }
    }
}