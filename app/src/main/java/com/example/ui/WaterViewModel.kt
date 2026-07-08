package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.WaterApplication
import com.example.worker.WaterReminderWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class WaterViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as WaterApplication
    private val waterRepository = app.waterRepository
    private val settingsRepository = app.settingsRepository
    private val workManager = WorkManager.getInstance(application)

    val uiState = combine(
        waterRepository.getTodayTotal(),
        settingsRepository.dailyGoalMl,
        settingsRepository.remindersEnabled,
        settingsRepository.reminderIntervalHours
    ) { total, goal, remindersEnabled, interval ->
        WaterUiState(total, goal, remindersEnabled, interval)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WaterUiState()
    )

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            waterRepository.addWater(amountMl)
        }
    }
    
    fun undoLastAdd() {
        viewModelScope.launch {
            waterRepository.deleteLastLog()
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateRemindersEnabled(enabled)
            updateWorkManager(enabled, uiState.value.reminderIntervalHours)
        }
    }
    
    fun setReminderInterval(hours: Int) {
        viewModelScope.launch {
            settingsRepository.updateReminderIntervalHours(hours)
            if (uiState.value.remindersEnabled) {
                updateWorkManager(true, hours)
            }
        }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch {
            settingsRepository.updateDailyGoal(goal)
        }
    }

    private fun updateWorkManager(enabled: Boolean, intervalHours: Int) {
        if (enabled) {
            val workRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(
                intervalHours.toLong(), TimeUnit.HOURS
            ).build()
            
            workManager.enqueueUniquePeriodicWork(
                "water_reminder_work",
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        } else {
            workManager.cancelUniqueWork("water_reminder_work")
        }
    }
}

data class WaterUiState(
    val todayTotalMl: Int = 0,
    val dailyGoalMl: Int = 2000,
    val remindersEnabled: Boolean = false,
    val reminderIntervalHours: Int = 2
) {
    val progress: Float
        get() = if (dailyGoalMl > 0) (todayTotalMl.toFloat() / dailyGoalMl).coerceIn(0f, 1f) else 0f
}
