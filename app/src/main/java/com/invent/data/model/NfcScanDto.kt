package com.invent.data.model

import com.google.gson.annotations.SerializedName

data class NfcScanDto(
    @SerializedName("tagId")
    val nfcTagId: String
)