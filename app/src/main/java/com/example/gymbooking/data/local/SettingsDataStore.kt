package com.example.gymbooking.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val SEARCH_HISTORY_KEY = stringPreferencesKey("search_history")
        val THEME_KEY = stringPreferencesKey("theme")
    }

    suspend fun saveSearchHistory(history: List<String>) {
        context.dataStore.edit { preferences ->
            preferences[SEARCH_HISTORY_KEY] = history.joinToString(separator = ",")
        }
    }

    fun getSearchHistory(): Flow<List<String>> {
        return context.dataStore.data.map { preferences ->
            val historyString = preferences[SEARCH_HISTORY_KEY] ?: ""
            if (historyString.isEmpty()) {
                emptyList()
            } else {
                historyString.split(",").take(10)
            }
        }
    }

    suspend fun saveTheme(isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = if (isDark) "dark" else "light"
        }
    }

    fun getTheme(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[THEME_KEY] != "light"
        }
    }
}