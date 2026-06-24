package com.safewifi.app.core.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.safeWifiSettingsDataStore by preferencesDataStore(name = "safe_wifi_settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val largeText = booleanPreferencesKey("large_text")
        val easyExplanation = booleanPreferencesKey("easy_explanation")
        val highContrast = booleanPreferencesKey("high_contrast")
        val voiceGuide = booleanPreferencesKey("voice_guide")
    }

    val settings: Flow<BarrierFreeSettings> = context.safeWifiSettingsDataStore.data.map { preferences ->
        BarrierFreeSettings(
            largeText = preferences[Keys.largeText] ?: false,
            easyExplanation = preferences[Keys.easyExplanation] ?: false,
            highContrast = preferences[Keys.highContrast] ?: false,
            voiceGuide = preferences[Keys.voiceGuide] ?: false
        )
    }

    suspend fun setLargeText(enabled: Boolean) {
        context.safeWifiSettingsDataStore.edit { it[Keys.largeText] = enabled }
    }

    suspend fun setEasyExplanation(enabled: Boolean) {
        context.safeWifiSettingsDataStore.edit { it[Keys.easyExplanation] = enabled }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.safeWifiSettingsDataStore.edit { it[Keys.highContrast] = enabled }
    }

    suspend fun setVoiceGuide(enabled: Boolean) {
        context.safeWifiSettingsDataStore.edit { it[Keys.voiceGuide] = enabled }
    }
}
