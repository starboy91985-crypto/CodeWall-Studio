package com.codewall.studio.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "codewall_app_settings"
)

data class AppSettingsState(
    val onboardingAccepted: Boolean = false,
    val darkTheme: Boolean = true,
    val defaultTargetFps: Int = 120,
    val defaultTouchEnabled: Boolean = true,
    val allowExternalNetwork: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val autoSyncEnabled: Boolean = true,
    val autoDailyChangeEnabled: Boolean = false,
    val dailyChangeCategory: String = "All",
    val lastDailyChangeAtMs: Long = 0L,
    val lastAdRewardAtMs: Long = 0L,
    val premiumUnlockUntilMs: Long = 0L,
    val customBannerUnitId: String = "",
    val customRewardedUnitId: String = ""
)

class AppPreferences(private val context: Context) {

    companion object {
        const val AD_REWARD_COOLDOWN_MS = 5 * 60 * 1000L // 5 minutes
        const val PREMIUM_UNLOCK_DURATION_MS = 15 * 60 * 1000L // 15 minutes
    }

    private val KEY_ONBOARDING_ACCEPTED = booleanPreferencesKey("onboarding_accepted")
    private val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
    private val KEY_DEFAULT_FPS = intPreferencesKey("default_fps")
    private val KEY_DEFAULT_TOUCH = booleanPreferencesKey("default_touch")
    private val KEY_ALLOW_NETWORK = booleanPreferencesKey("allow_network")
    private val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    private val KEY_AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
    private val KEY_AUTO_DAILY_CHANGE = booleanPreferencesKey("auto_daily_change")
    private val KEY_DAILY_CHANGE_CATEGORY = stringPreferencesKey("daily_change_category")
    private val KEY_LAST_DAILY_CHANGE_MS = longPreferencesKey("last_daily_change_ms")
    private val KEY_LAST_AD_REWARD_MS = longPreferencesKey("last_ad_reward_ms")
    private val KEY_PREMIUM_UNLOCK_UNTIL_MS = longPreferencesKey("premium_unlock_until_ms")
    private val KEY_CUSTOM_BANNER_ID = stringPreferencesKey("custom_banner_unit_id")
    private val KEY_CUSTOM_REWARDED_ID = stringPreferencesKey("custom_rewarded_unit_id")

    val settingsFlow: Flow<AppSettingsState> = context.appSettingsDataStore.data.map { prefs ->
        AppSettingsState(
            onboardingAccepted = prefs[KEY_ONBOARDING_ACCEPTED] ?: false,
            darkTheme = prefs[KEY_DARK_THEME] ?: true,
            defaultTargetFps = prefs[KEY_DEFAULT_FPS] ?: 120,
            defaultTouchEnabled = prefs[KEY_DEFAULT_TOUCH] ?: true,
            allowExternalNetwork = prefs[KEY_ALLOW_NETWORK] ?: false,
            notificationsEnabled = prefs[KEY_NOTIFICATIONS_ENABLED] ?: true,
            autoSyncEnabled = prefs[KEY_AUTO_SYNC_ENABLED] ?: true,
            autoDailyChangeEnabled = prefs[KEY_AUTO_DAILY_CHANGE] ?: false,
            dailyChangeCategory = prefs[KEY_DAILY_CHANGE_CATEGORY] ?: "All",
            lastDailyChangeAtMs = prefs[KEY_LAST_DAILY_CHANGE_MS] ?: 0L,
            lastAdRewardAtMs = prefs[KEY_LAST_AD_REWARD_MS] ?: 0L,
            premiumUnlockUntilMs = prefs[KEY_PREMIUM_UNLOCK_UNTIL_MS] ?: 0L,
            customBannerUnitId = prefs[KEY_CUSTOM_BANNER_ID] ?: "",
            customRewardedUnitId = prefs[KEY_CUSTOM_REWARDED_ID] ?: ""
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

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_AUTO_SYNC_ENABLED] = enabled }
    }

    suspend fun setAutoDailyChangeEnabled(enabled: Boolean) {
        context.appSettingsDataStore.edit { it[KEY_AUTO_DAILY_CHANGE] = enabled }
    }

    suspend fun setDailyChangeCategory(category: String) {
        context.appSettingsDataStore.edit { it[KEY_DAILY_CHANGE_CATEGORY] = category }
    }

    suspend fun recordDailyChangeTimestamp(timestampMs: Long = System.currentTimeMillis()) {
        context.appSettingsDataStore.edit { it[KEY_LAST_DAILY_CHANGE_MS] = timestampMs }
    }

    suspend fun recordAdRewardTimestamp(timestampMs: Long = System.currentTimeMillis()) {
        context.appSettingsDataStore.edit { it[KEY_LAST_AD_REWARD_MS] = timestampMs }
    }

    suspend fun recordPremiumUnlock(nowMs: Long = System.currentTimeMillis()) {
        context.appSettingsDataStore.edit {
            it[KEY_PREMIUM_UNLOCK_UNTIL_MS] = nowMs + PREMIUM_UNLOCK_DURATION_MS
            it[KEY_LAST_AD_REWARD_MS] = nowMs
        }
    }

    suspend fun setAdmobUnitIds(bannerId: String, rewardedId: String) {
        context.appSettingsDataStore.edit {
            it[KEY_CUSTOM_BANNER_ID] = bannerId.trim()
            it[KEY_CUSTOM_REWARDED_ID] = rewardedId.trim()
        }
    }
}
