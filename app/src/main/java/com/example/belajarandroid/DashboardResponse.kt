package com.example.belajarandroid

import com.google.gson.annotations.SerializedName

data class DashboardResponse(
    val success: Boolean,
    val message: String?,
    val santri: SantriData?, // Ubah ini jadi Object tunggal, bukan List
    val hafalan: HafalanData?,
    val kehadiran: KehadiranData?,
    val pengumuman: List<PengumumanResponse>?
)

data class SantriData(
    val nama: String?,
    val nis: String?,
    val kelas: String?,
    val asrama: String?
)

data class HafalanData(
    @SerializedName("juz_terakhir") val juzTerakhir: Int,
    @SerializedName("progress_persen") val progressPersen: Int,
    @SerializedName("jumlah_setoran") val jumlahSetoran: Int
)

data class KehadiranData(
    @SerializedName("persen_kehadiran") val persenKehadiran: Int,
    val hadir: Int,
    val izin: Int,
    val sakit: Int
)

data class PengumumanResponse(
    val id: Int?,
    val judul: String?,
    val isi: String?,
    val tanggal: String?,
    val tag: String?
)