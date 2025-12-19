package com.samad.critical.domain.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private object PreferencesKeys {
        val IS_FINGERPRINT_ENABLED = booleanPreferencesKey("is_fingerprint_enabled")
    }

    val isFingerprintEnabled: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.IS_FINGERPRINT_ENABLED] ?: false
        }

    suspend fun updateFingerprintPreference(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_FINGERPRINT_ENABLED] = enabled
        }
    }
}