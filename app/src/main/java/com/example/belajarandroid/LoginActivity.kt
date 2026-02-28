package com.example.belajarandroid

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    // Tambahkan variabel session di sini
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi SessionManager
        session = SessionManager(this)

        // Cek jika sudah login sebelumnya, langsung ke Dashboard
        if (session.isLoggedIn()) {
            pindahKeDashboard()
            return
        }

        setContentView(R.layout.activity_login)

        val etUsername = findViewById<EditText>(R.id.et_username)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val btnLogin = findViewById<Button>(R.id.btn_login)

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan password tidak boleh kosong", Toast.LENGTH_SHORT).show()
            } else {
                loginProcess(username, password)
            }
        }
    }

    private fun loginProcess(user: String, pass: String) {
        Toast.makeText(this, "Menghubungkan ke server...", Toast.LENGTH_SHORT).show()

        ApiClient.apiService.login(user, pass).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.success) {

                        // ===========================================================
                        // BAGIAN PALING PENTING: SIMPAN SESSION
                        // ===========================================================
                        session.saveLoginStatus(true)
                        session.saveUser(body.username ?: user, body.level ?: "Santri_Pa")
                        // ===========================================================

                        Toast.makeText(this@LoginActivity, "Login Berhasil sebagai ${body.level}", Toast.LENGTH_SHORT).show()
                        pindahKeDashboard()

                    } else {
                        val errorMsg = body?.message ?: "Gagal Login"
                        Toast.makeText(this@LoginActivity, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@LoginActivity, "Error: ${response.code()}. Periksa connection.php!", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Toast.makeText(this@LoginActivity, "Koneksi Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun pindahKeDashboard() {
        // Pastikan nama DashboardActivity sesuai dengan nama file kamu (A besar atau a kecil)
        val intent = Intent(this@LoginActivity, DashboardActivity::class.java)
        startActivity(intent)
        finish() // Menutup LoginActivity agar tidak bisa balik pakai tombol back
    }
}