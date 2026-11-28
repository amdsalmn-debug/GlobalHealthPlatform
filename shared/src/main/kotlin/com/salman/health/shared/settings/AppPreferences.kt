package com.salman.health.shared.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Tek, küçük tercihler katmanı: tıbbi sorumluluk reddi onayı ve Material You dinamik renk
 * tercihi gibi uygulama genelinde kalıcı, boolean düzeyinde ayarlar için.
 */
class AppPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private val medicalDisclaimerAcceptedKey = booleanPreferencesKey("medical_disclaimer_accepted")
    private val dynamicColorEnabledKey = booleanPreferencesKey("dynamic_color_enabled")

    val isMedicalDisclaimerAccepted: Flow<Boolean> =
        dataStore.data.map { it[medicalDisclaimerAcceptedKey] ?: false }

    suspend fun setMedicalDisclaimerAccepted(accepted: Boolean) {
        dataStore.edit { it[medicalDisclaimerAcceptedKey] = accepted }
    }

    val isDynamicColorEnabled: Flow<Boolean> =
        dataStore.data.map { it[dynamicColorEnabledKey] ?: false }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        dataStore.edit { it[dynamicColorEnabledKey] = enabled }
    }
}
