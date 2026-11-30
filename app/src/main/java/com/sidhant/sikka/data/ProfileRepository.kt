package com.sidhant.sikka.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.dataStore by preferencesDataStore(name = "sikka_prefs")

class ProfileRepository(private val context: Context) {
    private val keyProfiles = stringPreferencesKey("profiles_json")
    private val keyActiveProfileId = stringPreferencesKey("active_profile_id")
    private val keyBrightnessBoost = booleanPreferencesKey("brightness_boost")

    val profilesFlow: Flow<List<UpiProfile>> = context.dataStore.data.map { preferences ->
        val jsonString = preferences[keyProfiles] ?: "[]"
        parseProfiles(jsonString)
    }

    val activeProfileIdFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[keyActiveProfileId]
    }

    val brightnessBoostFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[keyBrightnessBoost] ?: false
    }

    suspend fun saveProfile(profile: UpiProfile) {
        context.dataStore.edit { preferences ->
            val jsonString = preferences[keyProfiles] ?: "[]"
            val list = parseProfiles(jsonString).toMutableList()
            val existingIndex = list.indexOfFirst { it.id == profile.id }
            if (existingIndex >= 0) {
                list[existingIndex] = profile
            } else {
                list.add(profile)
            }
            preferences[keyProfiles] = serializeProfiles(list)
            if (preferences[keyActiveProfileId].isNullOrEmpty()) {
                preferences[keyActiveProfileId] = profile.id
            }
        }
    }

    suspend fun deleteProfile(profileId: String) {
        context.dataStore.edit { preferences ->
            val jsonString = preferences[keyProfiles] ?: "[]"
            val list = parseProfiles(jsonString).filterNot { it.id == profileId }
            preferences[keyProfiles] = serializeProfiles(list)
            if (preferences[keyActiveProfileId] == profileId) {
                preferences[keyActiveProfileId] = list.firstOrNull()?.id ?: ""
            }
        }
    }

    suspend fun setActiveProfileId(profileId: String) {
        context.dataStore.edit { preferences ->
            preferences[keyActiveProfileId] = profileId
        }
    }

    suspend fun setBrightnessBoost(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[keyBrightnessBoost] = enabled
        }
    }

    private fun parseProfiles(jsonString: String): List<UpiProfile> {
        return try {
            val array = JSONArray(jsonString)
            val list = ArrayList<UpiProfile>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(UpiProfile.fromJson(obj))
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serializeProfiles(profiles: List<UpiProfile>): String {
        val array = JSONArray()
        profiles.forEach { array.put(it.toJson()) }
        return array.toString()
    }
}
