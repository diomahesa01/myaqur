package com.example.belajarandroid

import android.os.Bundle
import android.view.View // Import yang tadinya hilang
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PerizinanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perizinan)

        // Tombol Kembali
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val session = SessionManager(this)
        fetchData(session.getUsername())

        // Tombol Izin Kunjungan
        findViewById<View>(R.id.btnIzinKunjungan).setOnClickListener {
            Toast.makeText(this, "Membuka Form Kunjungan", Toast.LENGTH_SHORT).show()
        }

        // Tombol Izin Pulang
        findViewById<View>(R.id.btnIzinPulang).setOnClickListener {
            Toast.makeText(this, "Membuka Form Pulang", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchData(username: String) {
        ApiClient.apiService.getPerizinan(username).enqueue(object : Callback<PerizinanResponse> {
            override fun onResponse(call: Call<PerizinanResponse>, response: Response<PerizinanResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    // Update data profil di UI
                    findViewById<TextView>(R.id.tvNamaPerizinan).text = data.santri?.nama ?: "Santri"
                    findViewById<TextView>(R.id.tvNisPerizinan).text = "NIS: ${data.santri?.nis ?: "-"}"

                    val nama = data.santri?.nama ?: ""
                    findViewById<TextView>(R.id.tvAvatarPerizinan).text = if (nama.isNotEmpty()) nama[0].toString() else "S"

                    // Update Statistik
                    updateStat(R.id.statKunjungan, data.statistik.kunjungan.toString(), "Kunjungan")
                    updateStat(R.id.statPulang, data.statistik.pulang.toString(), "Pulang")
                    updateStat(R.id.statPending, data.statistik.pending.toString(), "Pending")
                    updateStat(R.id.statSetuju, data.statistik.disetujui.toString(), "Disetujui")
                }
            }

            override fun onFailure(call: Call<PerizinanResponse>, t: Throwable) {
                Toast.makeText(this@PerizinanActivity, "Gagal koneksi: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateStat(layoutId: Int, value: String, label: String) {
        val view = findViewById<View>(layoutId)
        view.findViewById<TextView>(R.id.tvStatValue).text = value
        view.findViewById<TextView>(R.id.tvStatLabel).text = label
    }
}