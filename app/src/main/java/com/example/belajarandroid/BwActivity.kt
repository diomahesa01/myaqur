package com.example.belajarandroid

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BwActivity : AppCompatActivity() {

    private lateinit var rvBw: RecyclerView
    private lateinit var tvNamaBw: TextView
    private lateinit var tvNisBw: TextView
    private lateinit var tvAvatarBw: TextView
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bw)

        session = SessionManager(this)
        initViews()
        fetchData()
    }

    private fun initViews() {
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        
        rvBw = findViewById(R.id.rvBw)
        tvNamaBw = findViewById(R.id.tvNamaBw)
        tvNisBw = findViewById(R.id.tvNisBw)
        tvAvatarBw = findViewById(R.id.tvAvatarBw)

        rvBw.layoutManager = LinearLayoutManager(this)
    }

    private fun fetchData() {
        val username = session.getUsername()
        ApiClient.apiService.getBw(username).enqueue(object : Callback<BwResponse> {
            override fun onResponse(call: Call<BwResponse>, response: Response<BwResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    if (data.success) {
                        bindData(data)
                    } else {
                        Toast.makeText(this@BwActivity, data.message ?: "Gagal memuat data", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<BwResponse>, t: Throwable) {
                Toast.makeText(this@BwActivity, "Koneksi Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun bindData(data: BwResponse) {
        val santri = data.santri
        if (santri != null) {
            tvNamaBw.text = santri.nama
            tvNisBw.text = "NIS: ${santri.nis}"
            tvAvatarBw.text = if (!santri.nama.isNullOrEmpty()) santri.nama[0].uppercase().toString() else "S"
        }

        // Update Statistik
        updateStat(R.id.statTotal, data.statistik.total_aktivitas.toString(), "Total Aktivitas")
        updateStat(R.id.statRataRata, "${data.statistik.rata_rata}%", "Rata-rata")
        updateStat(R.id.statHariIni, data.statistik.hari_ini.toString(), "Hari Ini")

        rvBw.adapter = BwAdapter(data.riwayat) { item ->
            Toast.makeText(this, "Aktivitas: ${item.nama}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateStat(layoutId: Int, value: String, label: String) {
        val view = findViewById<View>(layoutId)
        view.findViewById<TextView>(R.id.tvStatValue).text = value
        view.findViewById<TextView>(R.id.tvStatLabel).text = label
    }
}
