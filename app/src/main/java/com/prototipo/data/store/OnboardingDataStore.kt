package com.prototipo.data.store

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.onboardingDataStore by preferencesDataStore("onboarding_prefs")
private val SHOW_ONBOARDING_KEY = booleanPreferencesKey("show_onboarding")

object OnboardingDataStore {
    fun getShowOnboarding(context: Context): Flow<Boolean> =
        context.onboardingDataStore.data.map { prefs ->
            prefs[SHOW_ONBOARDING_KEY] ?: true
        }

    suspend fun setShowOnboarding(context: Context, value: Boolean) {
        context.onboardingDataStore.edit { prefs ->
            prefs[SHOW_ONBOARDING_KEY] = value
        }
    }
}