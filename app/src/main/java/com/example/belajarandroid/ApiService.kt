package com.example.belajarandroid

import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @FormUrlEncoded
    @POST("api_login.php")
    fun login(
        @Field("username") user: String,
        @Field("password") pass: String
    ): Call<LoginResponse>

    // Menggunakan GET untuk mengambil data dashboard berdasarkan username
    @GET("get_dashboard.php")
    fun getDashboard(
        @Query("username") username: String
    ): Call<DashboardResponse>

    @GET("api_hafalan.php")
    fun getHafalan(
        @Query("username") username: String
    ): Call<HafalanResponse>

    @GET("api_absensi.php")
    fun getAbsensi(
        @Query("username") username: String,
        @Query("bulan") bulan: String,
        @Query("tahun") tahun: String
    ): Call<AbsensiResponse>

    @GET("api_perizinan.php")
    fun getPerizinan(
        @Query("username") username: String
    ): Call<PerizinanResponse>

    @GET("api_bw.php")
    fun getBw(
        @Query("username") username: String
    ): Call<BwResponse>

    @GET("api_portofolio.php")
    fun getPortofolio(
        @Query("username") username: String
    ): Call<PortofolioResponse>
}