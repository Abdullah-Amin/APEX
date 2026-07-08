package com.graduate.gamingapp.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore("session_prefs")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_TOKEN = stringPreferencesKey("access_token")
        private val KEY_ROLE = stringPreferencesKey("user_role")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_SESSION = stringPreferencesKey("session_id")
    }

    val accessToken: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }
    val userRole: Flow<String?> = context.dataStore.data.map { it[KEY_ROLE] }
    val userId: Flow<String?> = context.dataStore.data.map { it[KEY_USER_ID] }
    val sessionId: Flow<String?> = context.dataStore.data.map { it[KEY_SESSION] }

    init {
        // Ensure sessionId exists on first launch
        runBlocking {
            val prefs = context.dataStore.data.first()
            if (prefs[KEY_SESSION] == null) {
                context.dataStore.edit { it[KEY_SESSION] = UUID.randomUUID().toString() }
            }
        }
    }

    suspend fun saveSession(accessToken: String, role: String, userId: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = accessToken
            prefs[KEY_ROLE] = role
            prefs[KEY_USER_ID] = userId
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_ROLE)
            prefs.remove(KEY_USER_ID)
        }
    }
}
