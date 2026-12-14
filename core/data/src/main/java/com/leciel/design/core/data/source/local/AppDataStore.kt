package com.leciel.design.core.data.source.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.leciel.design.core.data.model.auth.AuthSession
import com.leciel.design.core.data.model.auth.AuthUser
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "app_data_store")

class AppDataStore @Inject constructor(context: Context) {
    private val dataStore = context.dataStore

    val onboardingCompleted: Flow<Boolean> =
        dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }

    val authSession: Flow<AuthSession> = dataStore.data.map { prefs ->
        val signedIn = prefs[AUTH_SIGNED_IN] ?: false
        val id = prefs[AUTH_USER_ID]?.takeIf(String::isNotBlank)
        val name = prefs[AUTH_USER_NAME]?.takeIf(String::isNotBlank)
        val email = prefs[AUTH_USER_EMAIL]?.takeIf(String::isNotBlank)
        if (signedIn && id != null && name != null && email != null) {
            AuthSession.SignedIn(AuthUser(id = id, displayName = name, email = email))
        } else {
            AuthSession.Guest
        }
    }

    suspend fun completeOnboarding() {
        dataStore.edit { it[ONBOARDING_COMPLETED] = true }
    }

    suspend fun saveSignedInUser(user: AuthUser) {
        dataStore.edit { prefs ->
            prefs[AUTH_SIGNED_IN] = true
            prefs[AUTH_USER_ID] = user.id
            prefs[AUTH_USER_NAME] = user.displayName
            prefs[AUTH_USER_EMAIL] = user.email
        }
    }

    suspend fun clearSignedInUser() {
        dataStore.edit { prefs ->
            prefs.remove(AUTH_SIGNED_IN)
            prefs.remove(AUTH_USER_ID)
            prefs.remove(AUTH_USER_NAME)
            prefs.remove(AUTH_USER_EMAIL)
        }
    }

    private companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val AUTH_SIGNED_IN = booleanPreferencesKey("auth_signed_in")
        val AUTH_USER_ID = stringPreferencesKey("auth_user_id")
        val AUTH_USER_NAME = stringPreferencesKey("auth_user_name")
        val AUTH_USER_EMAIL = stringPreferencesKey("auth_user_email")
    }
}
