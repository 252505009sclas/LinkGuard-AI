package com.example.linkguard.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.linkguard.domain.model.ProtectionPreferences
import com.example.linkguard.domain.model.SensitivityMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.linkGuardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "linkguard_preferences"
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val SETUP_COMPLETE = booleanPreferencesKey("setup_complete")
        val MONITORING_ENABLED = booleanPreferencesKey("monitoring_enabled")
        val INSTANT_POPUP_ALERTS = booleanPreferencesKey("instant_popup_alerts")
        val AUTO_BLOCK_HIGH_RISK = booleanPreferencesKey("auto_block_high_risk")
        val SENSITIVITY_MODE = stringPreferencesKey("sensitivity_mode")
        val ACTIVE_USER_EMAIL = stringPreferencesKey("active_user_email")
        val ACTIVE_USER_NAME = stringPreferencesKey("active_user_name")
    }

    val preferencesFlow: Flow<ProtectionPreferences> = context.linkGuardDataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs ->
            val sensitivityName = prefs[Keys.SENSITIVITY_MODE] ?: SensitivityMode.STANDARD.name
            val sensitivity = SensitivityMode.entries.firstOrNull { it.name == sensitivityName }
                ?: SensitivityMode.STANDARD
            ProtectionPreferences(
                isOnboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
                isSetupComplete = prefs[Keys.SETUP_COMPLETE] ?: false,
                isMonitoringEnabled = prefs[Keys.MONITORING_ENABLED] ?: true,
                instantPopupAlerts = prefs[Keys.INSTANT_POPUP_ALERTS] ?: true,
                autoBlockHighRisk = prefs[Keys.AUTO_BLOCK_HIGH_RISK] ?: true,
                sensitivityMode = sensitivity,
                activeUserEmail = prefs[Keys.ACTIVE_USER_EMAIL],
                activeUserName = prefs[Keys.ACTIVE_USER_NAME]
            )
        }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.linkGuardDataStore.edit { it[Keys.ONBOARDING_COMPLETE] = complete }
    }

    suspend fun setSetupComplete(complete: Boolean) {
        context.linkGuardDataStore.edit { it[Keys.SETUP_COMPLETE] = complete }
    }

    suspend fun setMonitoringEnabled(enabled: Boolean) {
        context.linkGuardDataStore.edit { it[Keys.MONITORING_ENABLED] = enabled }
    }

    suspend fun setInstantPopupAlerts(enabled: Boolean) {
        context.linkGuardDataStore.edit { it[Keys.INSTANT_POPUP_ALERTS] = enabled }
    }

    suspend fun setAutoBlockHighRisk(enabled: Boolean) {
        context.linkGuardDataStore.edit { it[Keys.AUTO_BLOCK_HIGH_RISK] = enabled }
    }

    suspend fun setSensitivityMode(mode: SensitivityMode) {
        context.linkGuardDataStore.edit { it[Keys.SENSITIVITY_MODE] = mode.name }
    }

    suspend fun setActiveUser(email: String?, name: String?) {
        context.linkGuardDataStore.edit { prefs ->
            if (email == null) {
                prefs.remove(Keys.ACTIVE_USER_EMAIL)
                prefs.remove(Keys.ACTIVE_USER_NAME)
            } else {
                prefs[Keys.ACTIVE_USER_EMAIL] = email
                if (name != null) prefs[Keys.ACTIVE_USER_NAME] = name
            }
        }
    }

    suspend fun clearSession() {
        context.linkGuardDataStore.edit { prefs ->
            prefs.remove(Keys.ACTIVE_USER_EMAIL)
            prefs.remove(Keys.ACTIVE_USER_NAME)
        }
    }
}
