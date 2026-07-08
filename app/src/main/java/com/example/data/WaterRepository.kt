package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class WaterRepository(private val waterDao: WaterDao) {

    fun getTodayTotal(): Flow<Int> {
        val (start, end) = getTodayRange()
        return waterDao.getTotalForDay(start, end).map { it ?: 0 }
    }

    fun getTodayLogs(): Flow<List<WaterLog>> {
        val (start, end) = getTodayRange()
        return waterDao.getLogsForDay(start, end)
    }

    suspend fun addWater(amountMl: Int) {
        waterDao.insert(WaterLog(amountMl = amountMl))
    }

    suspend fun deleteLastLog() {
        waterDao.deleteLastLog()
    }

    private fun getTodayRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val end = calendar.timeInMillis
        
        return Pair(start, end)
    }
}
