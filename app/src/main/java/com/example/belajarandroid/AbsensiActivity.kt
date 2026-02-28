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
import java.util.*

class AbsensiActivity : AppCompatActivity() {

    private lateinit var tvAvatar: TextView
    private lateinit var tvNamaSantri: TextView
    private lateinit var tvNisSantri: TextView
    private lateinit var spinnerBulan: Spinner
    private lateinit var spinnerTahun: Spinner

    // Pastikan variabel ini konsisten
    private lateinit var tvTotalHadir: TextView
    private lateinit var tvTotalIzin: TextView
    private lateinit var tvTotalSakit: TextView
    private lateinit var tvTotalAlpa: TextView

    private lateinit var rvRiwayatAbsensi: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var btnBack: ImageButton

    private lateinit var session: SessionManager
    private val apiService = ApiClient.apiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_absensi)

        session = SessionManager(this)
        initViews()
        setupSpinners()

        // Load data pertama kali
        loadData()
    }

    private fun initViews() {
        tvAvatar = findViewById(R.id.tvAvatar)
        tvNamaSantri = findViewById(R.id.tvNamaSantri)
        tvNisSantri = findViewById(R.id.tvNisSantri)
        spinnerBulan = findViewById(R.id.spinnerBulan)
        spinnerTahun = findViewById(R.id.spinnerTahun)

        // Inisialisasi ID Statistik (Sesuaikan dengan ID di layout kamu)
        tvTotalHadir = findViewById(R.id.tvTotalHadir)
        tvTotalIzin = findViewById(R.id.tvTotalIzin)
        tvTotalSakit = findViewById(R.id.tvTotalSakit)
        tvTotalAlpa = findViewById(R.id.tvTotalAlpa)

        rvRiwayatAbsensi = findViewById(R.id.rvRiwayatAbsensi)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        rvRiwayatAbsensi.layoutManager = LinearLayoutManager(this)
    }

    private fun setupSpinners() {
        val bulanArr = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        val adapterBulan = ArrayAdapter(this, android.R.layout.simple_spinner_item, bulanArr)
        adapterBulan.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerBulan.adapter = adapterBulan

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val tahunList = mutableListOf<String>()
        for (i in 0..2) {
            tahunList.add((currentYear - i).toString())
        }
        val adapterTahun = ArrayAdapter(this, android.R.layout.simple_spinner_item, tahunList)
        adapterTahun.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTahun.adapter = adapterTahun

        // Set default selection ke bulan sekarang
        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        spinnerBulan.setSelection(currentMonth)

        val itemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                loadData()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerBulan.onItemSelectedListener = itemSelectedListener
        spinnerTahun.onItemSelectedListener = itemSelectedListener
    }

    private fun loadData() {
        val username = session.getUsername()
        val bulan = (spinnerBulan.selectedItemPosition + 1).toString().padStart(2, '0')
        val tahun = spinnerTahun.selectedItem.toString()

        apiService.getAbsensi(username, bulan, tahun).enqueue(object : Callback<AbsensiResponse> {
            override fun onResponse(call: Call<AbsensiResponse>, response: Response<AbsensiResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    if (data.success) {
                        bindData(data)
                    } else {
                        Toast.makeText(this@AbsensiActivity, "Gagal mengambil data", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<AbsensiResponse>, t: Throwable) {
                Toast.makeText(this@AbsensiActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun bindData(data: AbsensiResponse) {
        // 1. Set Profil Santri
        val santri = data.santri
        if (santri != null) {
            tvNamaSantri.text = santri.nama
            tvNisSantri.text = "NIS: ${santri.nis}"
            tvAvatar.text = if (!santri.nama.isNullOrEmpty()) santri.nama[0].uppercase().toString() else "S"
        }

        // 2. Set Statistik (Gunakan ?. untuk menghindari null pointer)
        val stat = data.statistik
        tvTotalHadir.text = stat?.hadir?.toString() ?: "0"
        tvTotalIzin.text = stat?.izin?.toString() ?: "0"
        tvTotalSakit.text = stat?.sakit?.toString() ?: "0"
        tvTotalAlpa.text = stat?.alpa?.toString() ?: "0"

        // 3. Set Riwayat List
        val listRiwayat = data.riwayat ?: emptyList()
        if (listRiwayat.isEmpty()) {
            rvRiwayatAbsensi.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE
        } else {
            rvRiwayatAbsensi.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
            rvRiwayatAbsensi.adapter = AbsensiAdapter(listRiwayat)
        }
    }
}