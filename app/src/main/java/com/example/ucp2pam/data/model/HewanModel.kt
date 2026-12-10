package com.example.ucp2pam.data.model

data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggal_lahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Int,
    val status: String
)