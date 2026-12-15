package com.example.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pinkoraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pinkora_preferences"
)

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    URDU("ur");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class UserPreferencesState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val userName: String = "",
    val monthlyBudgetLimit: Double = 0.0,
    val currencySymbol: String = "$",
    val dailyWaterGoal: Int = 8,
    val dailySleepGoalHours: Float = 8f,
    val diaryAutoLockMinutes: Int = 1,
    val diaryPinHash: String? = null,
    val diaryPinSalt: String? = null,
    val cycleTrackingEnabled: Boolean = false,
    val averageCycleLength: Int = 28
) {
    val hasDiaryPin: Boolean
        get() = !diaryPinHash.isNullOrBlank() && !diaryPinSalt.isNullOrBlank()
}

class PinkoraPreferencesRepository(private val context: Context) {

    val preferencesFlow: Flow<UserPreferencesState> = context.pinkoraDataStore.data.map { prefs ->
        UserPreferencesState(
            language = AppLanguage.fromCode(prefs[KEY_LANGUAGE]),
            userName = prefs[KEY_USER_NAME] ?: "",
            monthlyBudgetLimit = prefs[KEY_MONTHLY_BUDGET_LIMIT] ?: 0.0,
            currencySymbol = prefs[KEY_CURRENCY_SYMBOL] ?: "$",
            dailyWaterGoal = prefs[KEY_DAILY_WATER_GOAL] ?: 8,
            dailySleepGoalHours = prefs[KEY_DAILY_SLEEP_GOAL] ?: 8f,
            diaryAutoLockMinutes = prefs[KEY_DIARY_AUTOLOCK_MINUTES] ?: 1,
            diaryPinHash = prefs[KEY_DIARY_PIN_HASH],
            diaryPinSalt = prefs[KEY_DIARY_PIN_SALT],
            cycleTrackingEnabled = prefs[KEY_CYCLE_TRACKING_ENABLED] ?: false,
            averageCycleLength = prefs[KEY_AVG_CYCLE_LENGTH] ?: 28
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.pinkoraDataStore.edit { it[KEY_LANGUAGE] = language.code }
    }

    suspend fun setUserName(name: String) {
        context.pinkoraDataStore.edit { it[KEY_USER_NAME] = name.trim() }
    }

    suspend fun setMonthlyBudgetLimit(limit: Double, currencySymbol: String) {
        context.pinkoraDataStore.edit {
            it[KEY_MONTHLY_BUDGET_LIMIT] = limit.coerceAtLeast(0.0)
            it[KEY_CURRENCY_SYMBOL] = currencySymbol.ifBlank { "$" }
        }
    }

    suspend fun setWellnessGoals(waterGlasses: Int, sleepHours: Float) {
        context.pinkoraDataStore.edit {
            it[KEY_DAILY_WATER_GOAL] = waterGlasses.coerceIn(1, 20)
            it[KEY_DAILY_SLEEP_GOAL] = sleepHours.coerceIn(4f, 14f)
        }
    }

    suspend fun setCycleTracking(enabled: Boolean, cycleLength: Int) {
        context.pinkoraDataStore.edit {
            it[KEY_CYCLE_TRACKING_ENABLED] = enabled
            it[KEY_AVG_CYCLE_LENGTH] = cycleLength.coerceIn(20, 45)
        }
    }

    suspend fun setDiaryPin(hash: String, salt: String) {
        context.pinkoraDataStore.edit {
            it[KEY_DIARY_PIN_HASH] = hash
            it[KEY_DIARY_PIN_SALT] = salt
        }
    }

    suspend fun setDiaryAutoLockMinutes(minutes: Int) {
        context.pinkoraDataStore.edit {
            it[KEY_DIARY_AUTOLOCK_MINUTES] = minutes.coerceAtLeast(0)
        }
    }

    suspend fun clearAllPreferencesExceptLanguage() {
        context.pinkoraDataStore.edit { prefs ->
            val currentLang = prefs[KEY_LANGUAGE]
            prefs.clear()
            if (currentLang != null) prefs[KEY_LANGUAGE] = currentLang
        }
    }

    companion object {
        private val KEY_LANGUAGE = stringPreferencesKey("language")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_MONTHLY_BUDGET_LIMIT = doublePreferencesKey("monthly_budget_limit")
        private val KEY_CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        private val KEY_DAILY_WATER_GOAL = intPreferencesKey("daily_water_goal")
        private val KEY_DAILY_SLEEP_GOAL = floatPreferencesKey("daily_sleep_goal")
        private val KEY_DIARY_AUTOLOCK_MINUTES = intPreferencesKey("diary_autolock_minutes")
        private val KEY_DIARY_PIN_HASH = stringPreferencesKey("diary_pin_hash")
        private val KEY_DIARY_PIN_SALT = stringPreferencesKey("diary_pin_salt")
        private val KEY_CYCLE_TRACKING_ENABLED = booleanPreferencesKey("cycle_tracking_enabled")
        private val KEY_AVG_CYCLE_LENGTH = intPreferencesKey("average_cycle_length")
    }
}
