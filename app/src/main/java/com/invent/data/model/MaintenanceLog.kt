package com.invent.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@Entity(tableName = "maintenance_logs")
data class MaintenanceLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val machineId: String,
    val description: String,
    val maintenanceType: String, // e.g., "Routine Check", "Repair", "Oil Change"
    val performedBy: String, // User email or ID
    val timestamp: Long = System.currentTimeMillis(),
    var synced: Boolean = false,
    // Firestore specific fields (will be null for local-only logs)
    var firestoreId: String? = null
)