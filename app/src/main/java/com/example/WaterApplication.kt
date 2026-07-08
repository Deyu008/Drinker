package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.data.WaterRepository
import com.example.data.dataStore

class WaterApplication : Application() {
    
    lateinit var database: AppDatabase
        private set
        
    lateinit var waterRepository: WaterRepository
        private set
        
    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        
        database = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "water_database"
        ).build()
        
        waterRepository = WaterRepository(database.waterDao())
        settingsRepository = SettingsRepository(dataStore)
    }
}
