package com.invent.data.model

data class Machine(
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val location: String = "",
    var currentStatus: String = "IDLE", // This will hold the status
    var lastUpdated: Long = 0L
)