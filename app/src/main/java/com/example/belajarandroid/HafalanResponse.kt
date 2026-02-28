package com.example.belajarandroid class HafalanResponse(
    val success: Boolean,
    val message: String?,
    val total_setoran: Int,
    val rata_nilai: Double,
    val total_halaman: Int,
    val juz_terakhir: Int,
    val riwayat: List<RiwayatHafalan>?
)

data class RiwayatHafalan(
    val tanggal: String,
    val total_hafalan: String,
    val nilai: String,
    val keterangan: String?
)