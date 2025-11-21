package com.adam.flightsearchapp.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property to access DataStore
val Context.dataStore by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        private val SEARCH_TEXT_KEY = stringPreferencesKey("search_text")
    }

    // Flow that emits the current search text
    val searchTextFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[SEARCH_TEXT_KEY] ?: ""
        }

    // Save search text
    suspend fun saveSearchText(text: String) {
        context.dataStore.edit { preferences ->
            preferences[SEARCH_TEXT_KEY] = text
        }
    }
}