package com.example.kotline_pr.data_access.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.kotline_pr.data_access.remote.JwtDecoder
import com.example.kotline_pr.domain.model.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("auth_prefs")

@Singleton
class TokenManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val Context.dataStore by preferencesDataStore("auth_prefs")
    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ROLE = stringPreferencesKey("user_role")
    }

    val userRoleFlow: Flow<UserRole?> =
        context.dataStore.data.map { preferences ->
            preferences[USER_ROLE]?.let {
                runCatching { UserRole.valueOf(it) }.getOrNull()
            }
        }
    val accessTokenFlow: Flow<String?> = context.dataStore.data.map { it[ACCESS_TOKEN] }
    val refreshTokenFlow: Flow<String?> = context.dataStore.data.map { it[REFRESH_TOKEN] }

    suspend fun saveTokens(access: String, refresh: String): Boolean {
        val payload = JwtDecoder.decodePayload(access)
            ?: return false

        val role = runCatching {
            UserRole.valueOf(payload.role)
        }.getOrNull() ?: return false

        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = access
            preferences[REFRESH_TOKEN] = refresh
            preferences[USER_ROLE] = role.name
        }

        return true
    }

    suspend fun clearTokens() {
        context.dataStore.edit { it.clear() }
    }
}
