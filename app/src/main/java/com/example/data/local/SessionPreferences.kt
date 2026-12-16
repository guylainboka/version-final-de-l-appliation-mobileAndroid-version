package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pncDataStore by preferencesDataStore(name = "pnc_alerte_prefs")

class SessionPreferences(private val context: Context) {
    private object Keys {
        val AUTH_USER_ID = stringPreferencesKey("auth_user_id")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val QUICK_GUIDE_SEEN = booleanPreferencesKey("quick_guide_seen")
        val OFFLINE_SAVED = booleanPreferencesKey("offline_saved")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    val authUserId: Flow<String?> = context.pncDataStore.data.map { prefs ->
        prefs[Keys.AUTH_USER_ID]?.takeIf { it.isNotBlank() }
    }

    val darkMode: Flow<Boolean> = context.pncDataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: false
    }

    val quickGuideSeen: Flow<Boolean> = context.pncDataStore.data.map { prefs ->
        prefs[Keys.QUICK_GUIDE_SEEN] ?: false
    }

    val offlineSaved: Flow<Boolean> = context.pncDataStore.data.map { prefs ->
        prefs[Keys.OFFLINE_SAVED] ?: true
    }

    val onboardingDone: Flow<Boolean> = context.pncDataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_DONE] ?: false
    }

    suspend fun setAuthUserId(userId: String?) {
        context.pncDataStore.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(Keys.AUTH_USER_ID)
            } else {
                prefs[Keys.AUTH_USER_ID] = userId
            }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.pncDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setQuickGuideSeen(seen: Boolean) {
        context.pncDataStore.edit { prefs ->
            prefs[Keys.QUICK_GUIDE_SEEN] = seen
        }
    }

    suspend fun setOfflineSaved(saved: Boolean) {
        context.pncDataStore.edit { prefs ->
            prefs[Keys.OFFLINE_SAVED] = saved
        }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.pncDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = done
        }
    }
}
