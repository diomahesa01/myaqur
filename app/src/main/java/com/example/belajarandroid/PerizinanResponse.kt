package com.example.belajarandroid

data class PerizinanResponse(
    val success: Boolean,
    val message: String?,
    val santri: SantriData?,
    val statistik: PerizinanStatistik
)

data class PerizinanStatistik(
    val kunjungan: Int,
    val pulang: Int,
    val pending: Int,
    val disetujui: Int
)