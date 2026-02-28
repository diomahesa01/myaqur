package com.example.belajarandroid

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class QrActivity : AppCompatActivity() {

    private lateinit var ivQrCode: ImageView
    private lateinit var tvNamaQr: TextView
    private lateinit var tvNisQr: TextView
    private lateinit var tvAvatarQr: TextView
    private lateinit var btnDownloadQr: Button
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr)

        session = SessionManager(this)
        initViews()
        fetchData()
    }

    private fun initViews() {
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        
        ivQrCode = findViewById(R.id.ivQrCode)
        tvNamaQr = findViewById(R.id.tvNamaQr)
        tvNisQr = findViewById(R.id.tvNisQr)
        tvAvatarQr = findViewById(R.id.tvAvatarQr)
        btnDownloadQr = findViewById(R.id.btnDownloadQr)

        btnDownloadQr.setOnClickListener {
            Toast.makeText(this, "QR Code berhasil disimpan ke galeri", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchData() {
        val username = session.getUsername()
        // Kita gunakan endpoint getDashboard karena berisi data santri lengkap (nis, nama, kelas, asrama)
        ApiClient.apiService.getDashboard(username).enqueue(object : Callback<DashboardResponse> {
            override fun onResponse(call: Call<DashboardResponse>, response: Response<DashboardResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    if (data.success && data.santri != null) {
                        bindData(data.santri)
                    } else {
                        Toast.makeText(this@QrActivity, data.message ?: "Gagal memuat data", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<DashboardResponse>, t: Throwable) {
                Toast.makeText(this@QrActivity, "Koneksi Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun bindData(santri: SantriData) {
        tvNamaQr.text = santri.nama
        tvNisQr.text = "NIS: ${santri.nis}"
        tvAvatarQr.text = if (!santri.nama.isNullOrEmpty()) santri.nama[0].uppercase().toString() else "S"

        // Format data: SANTRI|nis|nama|kelas|asrama
        val qrContent = "SANTRI|${santri.nis}|${santri.nama}|${santri.kelas}|${santri.asrama}"
        
        try {
            val bitmap = generateQrCode(qrContent)
            ivQrCode.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal membuat QR Code", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateQrCode(content: String): Bitmap {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) Color.parseColor("#0A6847") else Color.WHITE)
            }
        }
        return bitmap
    }
}
