package com.leciel.design.core.data.source.local

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore(name = "app_data_store")

class AppDataStore @Inject constructor(context: Context) {
    private val dataStore = context.dataStore

    val onboardingCompleted = dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }

    suspend fun completeOnboarding() {
        dataStore.edit { it[ONBOARDING_COMPLETED] = true }
    }

    private companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }
}
