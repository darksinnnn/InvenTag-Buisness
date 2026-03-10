package com.invent.data.local

import androidx.room.*
import com.invent.data.model.MaintenanceLog
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MaintenanceLog)

    @Query("SELECT * FROM maintenance_logs WHERE machineId = :machineId ORDER BY timestamp DESC")
    fun getLogsForMachine(machineId: String): Flow<List<MaintenanceLog>>

    @Query("SELECT * FROM maintenance_logs WHERE synced = 0")
    suspend fun getUnsyncedLogs(): List<MaintenanceLog>

    @Update
    suspend fun updateLog(log: MaintenanceLog)

    @Query("UPDATE maintenance_logs SET synced = 1, firestoreId = :firestoreId WHERE id = :localId")
    suspend fun markLogAsSynced(localId: Int, firestoreId: String)
}