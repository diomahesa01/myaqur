package com.example.belajarandroid

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PortofolioActivity : AppCompatActivity() {

    private lateinit var tvAvatarPorto: TextView
    private lateinit var tvNamaPorto: TextView
    private lateinit var tvNisPorto: TextView
    private lateinit var tvTotalPoin: TextView
    private lateinit var tvTotalPelanggaran: TextView
    private lateinit var tvStatusDisiplin: TextView
    private lateinit var tlBiodata: TableLayout
    private lateinit var rvKesehatan: RecyclerView
    private lateinit var rvMinatBakat: RecyclerView
    private lateinit var rvOrganisasi: RecyclerView
    private lateinit var rvPelanggaran: RecyclerView
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_portofolio)

        session = SessionManager(this)
        initViews()
        fetchData()
    }

    private fun initViews() {
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        tvAvatarPorto = findViewById(R.id.tvAvatarPorto)
        tvNamaPorto = findViewById(R.id.tvNamaPorto)
        tvNisPorto = findViewById(R.id.tvNisPorto)
        tvTotalPoin = findViewById(R.id.tvTotalPoin)
        tvTotalPelanggaran = findViewById(R.id.tvTotalPelanggaran)
        tvStatusDisiplin = findViewById(R.id.tvStatusDisiplin)
        tlBiodata = findViewById(R.id.tlBiodata)
        
        rvKesehatan = findViewById(R.id.rvKesehatan)
        rvMinatBakat = findViewById(R.id.rvMinatBakat)
        rvOrganisasi = findViewById(R.id.rvOrganisasi)
        rvPelanggaran = findViewById(R.id.rvPelanggaran)

        rvKesehatan.layoutManager = LinearLayoutManager(this)
        rvMinatBakat.layoutManager = LinearLayoutManager(this)
        rvOrganisasi.layoutManager = LinearLayoutManager(this)
        rvPelanggaran.layoutManager = LinearLayoutManager(this)
    }

    private fun fetchData() {
        val username = session.getUsername()
        ApiClient.apiService.getPortofolio(username).enqueue(object : Callback<PortofolioResponse> {
            override fun onResponse(call: Call<PortofolioResponse>, response: Response<PortofolioResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    if (data.success) {
                        bindData(data)
                    } else {
                        Toast.makeText(this@PortofolioActivity, data.message ?: "Gagal memuat data", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<PortofolioResponse>, t: Throwable) {
                Toast.makeText(this@PortofolioActivity, "Koneksi Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun bindData(data: PortofolioResponse) {
        // Profil
        data.santri?.let {
            tvNamaPorto.text = it.nama
            tvNisPorto.text = "NIS: ${it.nis}"
            tvAvatarPorto.text = if (!it.nama.isNullOrEmpty()) it.nama[0].uppercase().toString() else "S"
            
            setupBiodata(it)
        }

        // Summary
        data.kedisiplinan?.let {
            tvTotalPoin.text = it.total_poin.toString()
            tvTotalPelanggaran.text = it.total_pelanggaran.toString()
            tvStatusDisiplin.text = it.status
            
            val bgRes = when(it.badge_type) {
                "success" -> R.drawable.bg_badge_green
                "warning" -> R.drawable.bg_badge_amber
                "danger" -> R.drawable.bg_badge_red
                else -> R.drawable.bg_badge
            }
            tvStatusDisiplin.setBackgroundResource(bgRes)
        }

        // RecyclerViews
        rvKesehatan.adapter = PortfolioGenericAdapter(data.riwayat_kesehatan ?: emptyList()) { item ->
            PortfolioItemData(item.tanggal, item.riwayat_penyakit, "Alergi: ${item.alergi}")
        }

        rvMinatBakat.adapter = PortfolioGenericAdapter(data.minat_bakat ?: emptyList()) { item ->
            PortfolioItemData(item.peminatan, item.jenis, null)
        }

        rvOrganisasi.adapter = PortfolioGenericAdapter(data.organisasi ?: emptyList()) { item ->
            PortfolioItemData(item.organisasi, "${item.jabatan} (${item.periode})", "Tingkat: ${item.tingkat}")
        }

        rvPelanggaran.adapter = PortfolioGenericAdapter(data.list_pelanggaran ?: emptyList()) { item ->
            PortfolioItemData(item.pelanggaran, "Poin: ${item.poin} | Klasifikasi: ${item.klasifikasi}", "Hukuman: ${item.hukuman}")
        }
    }

    private fun setupBiodata(santri: SantriData) {
        tlBiodata.removeAllViews()
        val fields = linkedMapOf(
            "Nama Lengkap" to (santri.nama ?: "-"),
            "NIS" to (santri.nis ?: "-"),
            "Kelas" to (santri.kelas ?: "-"),
            "Asrama" to (santri.asrama ?: "-")
        )

        for ((label, value) in fields) {
            val tr = TableRow(this)
            tr.layoutParams = TableLayout.LayoutParams(TableLayout.LayoutParams.MATCH_PARENT, TableLayout.LayoutParams.WRAP_CONTENT)
            tr.setPadding(0, 8, 0, 8)

            val tvLabel = TextView(this)
            tvLabel.text = label
            tvLabel.setTextColor(Color.parseColor("#7C8B9A"))
            tvLabel.textSize = 14f
            
            val tvValue = TextView(this)
            tvValue.text = value
            tvValue.setTextColor(Color.parseColor("#2C3E4F"))
            tvValue.textSize = 14f
            tvValue.setPadding(16, 0, 0, 0)

            tr.addView(tvLabel)
            tr.addView(tvValue)
            tlBiodata.addView(tr)
        }
    }
}
