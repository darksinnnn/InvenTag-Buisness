// File: app/src/main/java/com/invent/repository/MachineRepository.kt
package com.invent.repository

import com.invent.data.local.MaintenanceLogDao
import com.invent.data.model.Machine
import com.invent.data.model.MaintenanceLog
import com.invent.data.model.MachineStatusDto
import com.invent.data.remote.Esp32ApiClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MachineRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val logDao: MaintenanceLogDao,
    private val retrofitBuilder: Retrofit.Builder,
    private val settingsRepository: SettingsRepository
) {
    private val machineCollection = firestore.collection("machines")
    private fun maintenanceLogCollection(machineId: String) = machineCollection.document(machineId).collection("maintenanceLogs")

    // --- ADDED: Helper function to get the dynamic API client ---
    private suspend fun getApiClient(): Esp32ApiClient {
        val ipAddress = settingsRepository.esp32IpAddress.first()
        return retrofitBuilder
            .baseUrl("http://$ipAddress/")
            .build()
            .create(Esp32ApiClient::class.java)
    }

    // --- Firestore Operations ---
    suspend fun getMachines(): Result<List<Machine>> = try {
        val snapshot = machineCollection.get().await()
        val machines = snapshot.toObjects(Machine::class.java)
        Result.success(machines)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getMachineDetails(machineId: String): Result<Machine> = try {
        val snapshot = machineCollection.document(machineId).get().await()
        val machine = snapshot.toObject(Machine::class.java)
        if (machine != null) Result.success(machine) else Result.failure(Exception("Machine not found"))
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- ADDED: Function to add a machine manually ---
    suspend fun addMachine(machine: Machine): Result<Unit> = try {
        machineCollection.document(machine.id).set(machine).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- ESP32 Operations ---
    // --- ADDED: Function to scan for a machine tag ---
    suspend fun scanForMachine(): Result<MachineStatusDto> = try {
        val response = getApiClient().scanForMachine()
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            Result.failure(Exception("Scan failed or no tag found. Error: ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- CORRECTED: This function now uses the dynamic getApiClient() helper ---
    suspend fun fetchMachineStatusFromEsp(machineId: String): Result<Unit> = try {
        val response = getApiClient().getMachineStatus(machineId)
        if (response.isSuccessful && response.body() != null) {
            val statusDto = response.body()!!
            // Update the machine's status in Firestore
            machineCollection.document(statusDto.machineId).update(
                mapOf(
                    "currentStatus" to statusDto.status,
                    "lastUpdated" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } else {
            Result.failure(Exception("API Error: ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    // --- Room Database Operations ---
    suspend fun saveMaintenanceLogLocally(description: String, type: String, machineId: String): Result<Unit> {
        try {
            val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))
            val log = MaintenanceLog(
                machineId = machineId,
                description = description,
                maintenanceType = type,
                performedBy = user.email ?: "Unknown User"
            )
            logDao.insertLog(log)
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    fun getLocalLogsForMachine(machineId: String): Flow<List<MaintenanceLog>> {
        return logDao.getLogsForMachine(machineId)
    }

    // --- Sync Operations ---
    suspend fun syncLocalLogsToFirestore(): Result<Int> {
        try {
            val unsyncedLogs = logDao.getUnsyncedLogs()
            if (unsyncedLogs.isEmpty()) {
                return Result.success(0) // Nothing to sync
            }

            val firestoreBatch = firestore.batch()

            unsyncedLogs.forEach { log ->
                val docRef = maintenanceLogCollection(log.machineId).document()
                firestoreBatch.set(docRef, log)
            }

            firestoreBatch.commit().await()

            // After successful commit, update local records
            unsyncedLogs.forEach { log ->
                // Mark the local log as synced
                logDao.updateLog(log.copy(synced = true))
            }

            return Result.success(unsyncedLogs.size)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
}