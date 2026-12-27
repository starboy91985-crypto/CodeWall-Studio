package com.codewall.studio.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "codewall_app_settings"
)

data class AppSettingsState(
    val onboardingAccepted: Boolean = false,
    val darkTheme: Boolean = true,
    val defaultTargetFps: Int = 60,
    val defaultTouchEnabled: Boolean = true,
    val allowExternalNetwork: Boolean = false
)

class AppPreferences(private val context: Context) {

    private val KEY_ONBOARDING_ACCEPTED = booleanPreferencesKey("onboarding_accepted")
    private val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
    private val KEY_DEFAULT_FPS = intPreferencesKey("default_fps")
    private val KEY_DEFAULT_TOUCH = booleanPreferencesKey("default_touch")
    private val KEY_ALLOW_NETWORK = booleanPreferencesKey("allow_network")

    val settingsFlow: Flow<AppSettingsState> = context.appSettingsDataStore.data.map { prefs ->
        AppSettingsState(
            onboardingAccepted = prefs[KEY_ONBOARDING_ACCEPTED] ?: false,
            darkTheme = prefs[KEY_DARK_THEME] ?: true,
            defaultTargetFps = prefs[KEY_DEFAULT_FPS] ?: 60,
            defaultTouchEnabled = prefs[KEY_DEFAULT_TOUCH] ?: true,
            allowExternalNetwork = prefs[KEY_ALLOW_NETWORK] ?: false
        )
    }

    suspend fun acceptOnboarding() {
        context.appSettingsDataStore.edit { it[KEY_ONBOARDING_ACCEPTED] = true }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_DARK_THEME] = enabled }
    }

    suspend fun setDefaultFps(fps: Int) {
        context.appSettingsDataStore.edit { it[KEY_DEFAULT_FPS] = fps }
    }

    suspend fun setDefaultTouch(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_DEFAULT_TOUCH] = enabled }
    }

    suspend fun setAllowExternalNetwork(allowed: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_ALLOW_NETWORK] = allowed }
    }
}
