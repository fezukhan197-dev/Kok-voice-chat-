package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kok_session_prefs")

class SessionPreferences(private val context: Context) {
    private val keyCurrentUserId = stringPreferencesKey("current_user_id")
    private val keyNoiseGate = booleanPreferencesKey("noise_gate_enabled")
    private val keySystemNotifs = booleanPreferencesKey("system_notifications_enabled")
    private val keyHighQualityAudio = booleanPreferencesKey("high_quality_audio_enabled")

    val currentUserId: Flow<String?> = context.dataStore.data.map { it[keyCurrentUserId] }
    val noiseGateEnabled: Flow<Boolean> = context.dataStore.data.map { it[keyNoiseGate] ?: true }
    val systemNotificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[keySystemNotifs] ?: true }
    val highQualityAudioEnabled: Flow<Boolean> = context.dataStore.data.map { it[keyHighQualityAudio] ?: true }

    suspend fun setCurrentUserId(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId == null) prefs.remove(keyCurrentUserId)
            else prefs[keyCurrentUserId] = userId
        }
    }

    suspend fun setNoiseGateEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keyNoiseGate] = enabled }
    }

    suspend fun setSystemNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keySystemNotifs] = enabled }
    }

    suspend fun setHighQualityAudioEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keyHighQualityAudio] = enabled }
    }
}
