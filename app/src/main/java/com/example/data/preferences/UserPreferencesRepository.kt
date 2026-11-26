package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.YemenLocations
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.jashDataStore: DataStore<Preferences> by preferencesDataStore(name = "jash_marketplace_prefs")

data class UserPreferences(
    val darkMode: Boolean = false,
    val selectedGovernorate: String = YemenLocations.ALL_GOV,
    val selectedCity: String = YemenLocations.ALL_CITIES,
    val guestMode: Boolean = false
)

class UserPreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.jashDataStore

    val preferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            darkMode = prefs[KEY_DARK_MODE] ?: false,
            selectedGovernorate = prefs[KEY_GOVERNORATE] ?: YemenLocations.ALL_GOV,
            selectedCity = prefs[KEY_CITY] ?: YemenLocations.ALL_CITIES,
            guestMode = prefs[KEY_GUEST_MODE] ?: false
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    suspend fun setLocationFilter(governorate: String, city: String) {
        dataStore.edit {
            it[KEY_GOVERNORATE] = governorate
            it[KEY_CITY] = city
        }
    }

    suspend fun setGuestMode(enabled: Boolean) {
        dataStore.edit { it[KEY_GUEST_MODE] = enabled }
    }

    private companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_GOVERNORATE = stringPreferencesKey("selected_governorate")
        val KEY_CITY = stringPreferencesKey("selected_city")
        val KEY_GUEST_MODE = booleanPreferencesKey("guest_mode")
    }
}
