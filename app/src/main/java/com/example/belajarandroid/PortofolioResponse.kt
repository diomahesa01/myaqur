package com.example.belajarandroid

import com.google.gson.annotations.SerializedName

data class PortofolioResponse(
    val success: Boolean,
    val message: String?,
    val santri: SantriData?,
    val kedisiplinan: KedisiplinanSummary?,
    val riwayat_kesehatan: List<KesehatanItem>?,
    val minat_bakat: List<MinatBakatItem>?,
    val organisasi: List<OrganisasiItem>?,
    val perizinan_kunjungan: List<IzinKunjunganItem>?,
    val perizinan_pulang: List<IzinPulangItem>?,
    val list_pelanggaran: List<PelanggaranItem>?
)

data class KedisiplinanSummary(
    val total_poin: Int,
    val total_pelanggaran: Int,
    val status: String,
    val badge_type: String // success, warning, danger
)

data class KesehatanItem(
    val tanggal: String,
    val riwayat_penyakit: String,
    val alergi: String
)

data class MinatBakatItem(
    val peminatan: String,
    val jenis: String
)

data class OrganisasiItem(
    val organisasi: String,
    val jabatan: String,
    val periode: String,
    val tingkat: String
)

data class IzinKunjunganItem(
    val tanggal: String,
    val nama_wali: String,
    val hubungan: String,
    val tujuan: String,
    val waktu: String,
    val keterangan: String?
)

data class IzinPulangItem(
    val tanggal_pulang: String,
    val tanggal_kembali: String?,
    val tujuan_pulang: String,
    val hubungan: String,
    val asrama: String,
    val nama_wali: String,
    val keterangan: String?
)

data class PelanggaranItem(
    val pelanggaran: String,
    val klasifikasi: String,
    val poin: Int,
    val hukuman: String,
    val penginput: String
)