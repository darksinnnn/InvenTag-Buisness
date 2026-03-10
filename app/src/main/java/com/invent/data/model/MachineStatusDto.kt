package com.invent.data.model

import com.google.gson.annotations.SerializedName

data class MachineStatusDto(
    @SerializedName("machineId")
    val machineId: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("timestamp")
    val timestamp: String
)