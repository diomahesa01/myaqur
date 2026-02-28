package com.example.belajarandroid

data class BwResponse(
    val success: Boolean,
    val message: String?,
    val santri: SantriData?,
    val statistik: BwStatistik,
    val riwayat: List<BwItem>
)

data class BwStatistik(
    val total_aktivitas: Int,
    val rata_rata: Int,
    val hari_ini: Int
)

data class BwItem(
    val nama: String,
    val persen: Int
)