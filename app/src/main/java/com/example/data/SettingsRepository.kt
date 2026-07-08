package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    companion object {
        val DAILY_GOAL_ML = intPreferencesKey("daily_goal_ml")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_INTERVAL_HOURS = intPreferencesKey("reminder_interval_hours")
    }

    val dailyGoalMl: Flow<Int> = dataStore.data.map { preferences ->
        preferences[DAILY_GOAL_ML] ?: 2000
    }

    val remindersEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[REMINDERS_ENABLED] ?: false
    }

    val reminderIntervalHours: Flow<Int> = dataStore.data.map { preferences ->
        preferences[REMINDER_INTERVAL_HOURS] ?: 2
    }

    suspend fun updateDailyGoal(goal: Int) {
        dataStore.edit { preferences ->
            preferences[DAILY_GOAL_ML] = goal
        }
    }

    suspend fun updateRemindersEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[REMINDERS_ENABLED] = enabled
        }
    }

    suspend fun updateReminderIntervalHours(hours: Int) {
        dataStore.edit { preferences ->
            preferences[REMINDER_INTERVAL_HOURS] = hours
        }
    }
}
