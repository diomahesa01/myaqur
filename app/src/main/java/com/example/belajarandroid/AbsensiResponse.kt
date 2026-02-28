package com.example.belajarandroid

import com.google.gson.annotations.SerializedName

data class AbsensiResponse(
    val success: Boolean,
    val message: String?,
    val santri: SantriData?,
    val statistik: StatistikAbsen?,
    val riwayat: List<RiwayatAbsen>?
)

data class StatistikAbsen(
    val hadir: Int,
    val izin: Int,
    val sakit: Int,
    val alpa: Int,
    val total: Int
)

data class RiwayatAbsen(
    val tanggal: String,
    val jam: String,
    @SerializedName("jenis_absen") val jenis_absen: String,
    val status: String
)