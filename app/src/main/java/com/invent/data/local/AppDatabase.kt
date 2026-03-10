package com.invent.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.invent.data.model.MaintenanceLog

@Database(entities = [MaintenanceLog::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun maintenanceLogDao(): MaintenanceLogDao
}