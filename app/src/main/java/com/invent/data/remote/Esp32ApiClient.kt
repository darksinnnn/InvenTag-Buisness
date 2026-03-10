// File: app/src/main/java/com/invent/data/remote/Esp32ApiClient.kt
package com.invent.data.remote

import com.invent.data.model.MachineStatusDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface Esp32ApiClient {
    // This is a generic endpoint for scanning.
    @GET("/nfc/read")
    suspend fun scanForMachine(): Response<MachineStatusDto>

    @GET("/machine/{id}/read")
    suspend fun getMachineStatus(@Path("id") machineId: String): Response<MachineStatusDto>
}