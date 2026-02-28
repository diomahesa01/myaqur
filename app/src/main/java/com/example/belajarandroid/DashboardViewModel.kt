package com.example.belajarandroid

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DashboardViewModel : ViewModel() {

    // Menggunakan Result yang sudah kita buat sebelumnya
    private val _state = MutableLiveData<Result<DashboardResponse>>()
    val state: LiveData<Result<DashboardResponse>> = _state

    fun load(username: String, level: String) {
        // 1. Set state ke Loading saat fungsi dipanggil
        _state.value = Result.Loading

        // 2. Panggil API yang sesungguhnya menggunakan Retrofit
        ApiClient.apiService.getDashboard(username).enqueue(object : Callback<DashboardResponse> {

            // 3. Jika API berhasil merespon
            override fun onResponse(call: Call<DashboardResponse>, response: Response<DashboardResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val dashboardData = response.body()!!
                    if (dashboardData.success) {
                        // Jika success dari PHP adalah true, kirim data ke Activity
                        _state.value = Result.Success(dashboardData)
                    } else {
                        // Jika success dari PHP adalah false (misal: data tidak ditemukan)
                        _state.value = Result.Error(dashboardData.message ?: "Data santri tidak ditemukan.")
                    }
                } else {
                    // Jika server merespon tapi dengan kode error (404, 500, dll)
                    _state.value = Result.Error("Gagal memuat data. Kode: ${response.code()}")
                }
            }

            // 4. Jika koneksi ke server gagal total (misal: tidak ada internet)
            override fun onFailure(call: Call<DashboardResponse>, t: Throwable) {
                _state.value = Result.Error(t.message ?: "Koneksi ke server gagal.")
            }
        })
    }
}
