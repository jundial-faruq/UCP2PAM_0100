package com.example.ucp2pam.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int = 0,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String = "tersedia"
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)