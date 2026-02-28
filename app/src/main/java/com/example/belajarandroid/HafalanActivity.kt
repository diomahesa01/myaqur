package com.example.belajarandroid

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HafalanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hafalan)

        // Tombol Back
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val session = SessionManager(this)
        fetchHafalanData(session.getUsername())
    }

    private fun fetchHafalanData(username: String) {
        ApiClient.apiService.getHafalan(username).enqueue(object : Callback<HafalanResponse> {
            override fun onResponse(call: Call<HafalanResponse>, response: Response<HafalanResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!

                    if (data.success) {
                        // 1. Update Statistik
                        findViewById<TextView>(R.id.tvTotalSetoran).text = data.total_setoran.toString()
                        findViewById<TextView>(R.id.tvRataNilai).text = data.rata_nilai.toString()
                        findViewById<TextView>(R.id.tvTotalHalaman).text = data.total_halaman.toString()

                        // 2. Update Progress Bar
                        val progress = findViewById<ProgressBar>(R.id.progressHafalan)
                        val tvPersen = findViewById<TextView>(R.id.tvPersenHafalan)
                        val persen = if (data.total_halaman > 0) (data.total_halaman * 100) / 600 else 0
                        progress.progress = persen
                        tvPersen.text = "$persen% Tercapai"

                        // 3. Update List Riwayat menggunakan Adapter yang baru dibuat
                        val rv = findViewById<RecyclerView>(R.id.rvRiwayatHafalan)
                        rv.layoutManager = LinearLayoutManager(this@HafalanActivity)
                        rv.adapter = RiwayatHafalanAdapter(data.riwayat ?: emptyList())
                    }
                }
            }

            override fun onFailure(call: Call<HafalanResponse>, t: Throwable) {
                Toast.makeText(this@HafalanActivity, "Gagal memuat data: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}