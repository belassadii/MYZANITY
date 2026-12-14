package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mizaniyati_prefs")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val userName: String = "My Household",
    val currencyCode: String = "MAD",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val budgetCycleStartDay: Int = 1
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_NAME = stringPreferencesKey("user_name")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BUDGET_CYCLE_DAY = intPreferencesKey("budget_cycle_start_day")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "My Household",
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: "MAD",
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            budgetCycleStartDay = prefs[Keys.BUDGET_CYCLE_DAY] ?: 1
        )
    }

    suspend fun completeOnboarding(userName: String, currencyCode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.USER_NAME] = userName.ifBlank { "My Household" }
            prefs[Keys.CURRENCY_CODE] = currencyCode
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun updateUserName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.ifBlank { "My Household" }
        }
    }

    suspend fun updateCurrencyCode(code: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = code
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun updateBudgetCycleStartDay(day: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BUDGET_CYCLE_DAY] = day.coerceIn(1, 28)
        }
    }
}
