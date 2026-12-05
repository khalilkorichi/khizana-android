package com.khizana.app.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.khizanaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "khizana_preferences",
)

@Singleton
class PreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dataStore: DataStore<Preferences> get() = context.khizanaDataStore

    val darkThemeOverride: Flow<Boolean?> = dataStore.data.map { prefs ->
        prefs[KEY_DARK_THEME_OVERRIDE]
    }

    val isGuestMode: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_IS_GUEST_MODE] ?: false
    }

    val guestProfileJson: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_GUEST_PROFILE_JSON]
    }

    val guestMeasurementsJson: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_GUEST_MEASUREMENTS_JSON]
    }

    val guestWardrobeJson: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_GUEST_WARDROBE_JSON]
    }

    val guestOutfitsJson: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_GUEST_OUTFITS_JSON]
    }

    val laundryNotificationsEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_LAUNDRY_NOTIFS_ENABLED] ?: true
    }

    val autoUpdateCheckEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_AUTO_UPDATE_CHECK_ENABLED] ?: true
    }

    val availableUpdateTag: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_AVAILABLE_UPDATE_TAG]
    }

    val availableUpdateJson: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_AVAILABLE_UPDATE_JSON]
    }

    suspend fun setDarkThemeOverride(isDark: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_DARK_THEME_OVERRIDE] = isDark
        }
    }

    suspend fun setGuestMode(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_IS_GUEST_MODE] = enabled
        }
    }

    suspend fun saveGuestData(profileJson: String, measurementsJson: String) {
        dataStore.edit { prefs ->
            prefs[KEY_GUEST_PROFILE_JSON] = profileJson
            prefs[KEY_GUEST_MEASUREMENTS_JSON] = measurementsJson
        }
    }

    suspend fun saveGuestWardrobe(wardrobeJson: String) {
        dataStore.edit { prefs ->
            prefs[KEY_GUEST_WARDROBE_JSON] = wardrobeJson
        }
    }

    suspend fun saveGuestOutfits(outfitsJson: String) {
        dataStore.edit { prefs ->
            prefs[KEY_GUEST_OUTFITS_JSON] = outfitsJson
        }
    }

    suspend fun clearGuestSession() {
        dataStore.edit { prefs ->
            prefs[KEY_IS_GUEST_MODE] = false
        }
    }

    suspend fun setLaundryNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_LAUNDRY_NOTIFS_ENABLED] = enabled
        }
    }

    suspend fun setAutoUpdateCheckEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_AUTO_UPDATE_CHECK_ENABLED] = enabled
        }
    }

    suspend fun saveAvailableUpdate(tag: String?, payloadJson: String?) {
        dataStore.edit { prefs ->
            if (tag.isNullOrBlank() || payloadJson.isNullOrBlank()) {
                prefs.remove(KEY_AVAILABLE_UPDATE_TAG)
                prefs.remove(KEY_AVAILABLE_UPDATE_JSON)
            } else {
                prefs[KEY_AVAILABLE_UPDATE_TAG] = tag
                prefs[KEY_AVAILABLE_UPDATE_JSON] = payloadJson
            }
        }
    }

    companion object {
        private val KEY_DARK_THEME_OVERRIDE = booleanPreferencesKey("dark_theme_override")
        private val KEY_IS_GUEST_MODE = booleanPreferencesKey("is_guest_mode")
        private val KEY_GUEST_PROFILE_JSON = stringPreferencesKey("guest_profile_json")
        private val KEY_GUEST_MEASUREMENTS_JSON = stringPreferencesKey("guest_measurements_json")
        private val KEY_GUEST_WARDROBE_JSON = stringPreferencesKey("guest_wardrobe_json")
        private val KEY_GUEST_OUTFITS_JSON = stringPreferencesKey("guest_outfits_json")
        private val KEY_LAUNDRY_NOTIFS_ENABLED = booleanPreferencesKey("laundry_notifs_enabled")
        private val KEY_AUTO_UPDATE_CHECK_ENABLED = booleanPreferencesKey("auto_update_check_enabled")
        private val KEY_AVAILABLE_UPDATE_TAG = stringPreferencesKey("available_update_tag")
        private val KEY_AVAILABLE_UPDATE_JSON = stringPreferencesKey("available_update_json")
    }
}
