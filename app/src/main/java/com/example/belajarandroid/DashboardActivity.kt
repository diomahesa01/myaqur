package com.example.belajarandroid

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import java.text.SimpleDateFormat
import java.util.*

class DashboardActivity : AppCompatActivity() {

    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var session: SessionManager

    // --- UI Views ---
    private lateinit var loadingView  : View
    private lateinit var swipeRefresh : SwipeRefreshLayout
    private lateinit var errorView    : LinearLayout
    private lateinit var tvErrorMsg   : TextView
    private lateinit var btnRetry     : Button

    private lateinit var tvGreeting      : TextView
    private lateinit var tvUserName      : TextView
    private lateinit var tvAvatarInitial : TextView
    private lateinit var tvNis           : TextView
    private lateinit var tvKelas         : TextView
    private lateinit var tvAsrama        : TextView

    private lateinit var tvPersenKehadiran : TextView
    private lateinit var progressKehadiran : ProgressBar
    private lateinit var tvHariHadir       : TextView
    private lateinit var tvJumlahHadir     : TextView
    private lateinit var tvJumlahIzin      : TextView
    private lateinit var tvJumlahSakit     : TextView

    private lateinit var tvProgressHafalan : TextView
    private lateinit var progressHafalan   : ProgressBar
    private lateinit var tvProgressPersen  : TextView
    private lateinit var tvJuzAktif        : TextView
    private lateinit var tvJumlahSetoran   : TextView
    private lateinit var tvProgressDetail  : TextView
    private lateinit var tvHafalanTrend    : TextView

    private lateinit var rvQuickMenu      : RecyclerView
    private lateinit var rvPengumuman     : RecyclerView
    private lateinit var rvBarangLarangan : RecyclerView

    private lateinit var navBeranda    : LinearLayout
    private lateinit var navBW         : LinearLayout
    private lateinit var navQR         : LinearLayout
    private lateinit var navPortofolio : LinearLayout
    private lateinit var navProfil     : LinearLayout

    private lateinit var profileModal        : FrameLayout
    private lateinit var tvAvatarInitialModal: TextView
    private lateinit var tvModalNama         : TextView
    private lateinit var tvModalNis          : TextView
    private lateinit var btnCloseModal       : ImageButton
    private lateinit var menuLogout          : LinearLayout
    private lateinit var menuGantiSandi      : LinearLayout
    private lateinit var menuEditBiodata     : LinearLayout

    private lateinit var popupLarangan : FrameLayout
    private lateinit var btnClosePopup : ImageButton
    private lateinit var btnHeaderProfile : ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_dashboard)
        initViews()
        setupListeners()
        observeViewModel()
        loadDashboard()

        if (!session.isPopupShown()) {
            Handler(Looper.getMainLooper()).postDelayed({
                showOverlay(popupLarangan)
                session.markPopupShown(true)
            }, 1000)
        }
    }

    private fun initViews() {
        loadingView   = findViewById(R.id.loadingView)
        swipeRefresh  = findViewById(R.id.swipeRefresh)
        errorView     = findViewById(R.id.errorView)
        tvErrorMsg    = findViewById(R.id.tvErrorMsg)
        btnRetry      = findViewById(R.id.btnRetry)

        tvGreeting        = findViewById(R.id.tvGreeting)
        tvUserName        = findViewById(R.id.tvUserName)
        tvAvatarInitial   = findViewById(R.id.tvAvatarInitial)
        tvNis             = findViewById(R.id.tvNis)
        tvKelas           = findViewById(R.id.tvKelas)
        tvAsrama          = findViewById(R.id.tvAsrama)

        tvPersenKehadiran = findViewById(R.id.tvPersenKehadiran)
        progressKehadiran = findViewById(R.id.progressKehadiran)
        tvHariHadir       = findViewById(R.id.tvHariHadir)
        tvJumlahHadir     = findViewById(R.id.tvJumlahHadir)
        tvJumlahIzin      = findViewById(R.id.tvJumlahIzin)
        tvJumlahSakit     = findViewById(R.id.tvJumlahSakit)

        tvProgressHafalan = findViewById(R.id.tvProgressHafalan)
        progressHafalan   = findViewById(R.id.progressHafalan)
        tvProgressPersen  = findViewById(R.id.tvProgressPersen)
        tvJuzAktif        = findViewById(R.id.tvJuzAktif)
        tvJumlahSetoran   = findViewById(R.id.tvJumlahSetoran)
        tvProgressDetail  = findViewById(R.id.tvProgressDetail)
        tvHafalanTrend    = findViewById(R.id.tvHafalanTrend)

        rvQuickMenu      = findViewById(R.id.rvQuickMenu)
        rvPengumuman     = findViewById(R.id.rvPengumuman)
        rvBarangLarangan = findViewById(R.id.rvBarangLarangan)

        navBeranda    = findViewById(R.id.navBeranda)
        navBW         = findViewById(R.id.navBW)
        navQR         = findViewById(R.id.navQR)
        navPortofolio = findViewById(R.id.navPortofolio)
        navProfil     = findViewById(R.id.navProfil)

        profileModal         = findViewById(R.id.profileModal)
        tvAvatarInitialModal = findViewById(R.id.tvAvatarInitialModal)
        tvModalNama          = findViewById(R.id.tvModalNama)
        tvModalNis           = findViewById(R.id.tvModalNis)
        btnCloseModal        = findViewById(R.id.btnCloseModal)
        menuLogout           = findViewById(R.id.menuLogout)
        menuGantiSandi       = findViewById(R.id.menuGantiSandi)
        menuEditBiodata      = findViewById(R.id.menuEditBiodata)

        popupLarangan = findViewById(R.id.popupLarangan)
        btnClosePopup = findViewById(R.id.btnClosePopup)
        btnHeaderProfile = findViewById(R.id.btnHeaderProfile)

        swipeRefresh.setColorSchemeColors(getColor(R.color.primary))
        swipeRefresh.setOnRefreshListener { loadDashboard() }

        // Bulan Ini
        val bulan = SimpleDateFormat("MMMM yyyy", Locale("id")).format(Date())
        findViewById<TextView>(R.id.tvBulanIni)?.text = bulan
    }

    private fun loadDashboard() {
        viewModel.load(session.getUsername(), session.getLevel())
    }

    private fun observeViewModel() {
        viewModel.state.observe(this) { result ->
            when (result) {
                is Result.Loading -> showLoading()
                is Result.Success -> {
                    swipeRefresh.isRefreshing = false
                    bindData(result.data)
                    showContent()
                }
                is Result.Error -> {
                    swipeRefresh.isRefreshing = false
                    showError(result.message)
                }
            }
        }
    }

    private fun bindData(data: DashboardResponse) {
        val santri    = data.santri
        val hafalan   = data.hafalan
        val kehadiran = data.kehadiran

        // --- WELCOME CARD ---
        val nama = santri?.nama ?: session.getUsername()
        val initial = if (nama.isNotEmpty()) nama[0].uppercase().toString() else "S"

        // Panggil fungsi untuk setup menu cepat dan kirim angka setoran untuk badge
        val setoran = data.hafalan?.jumlahSetoran ?: 0
        setupQuickMenu(setoran)

        tvGreeting.text = "Assalamualaikum, $nama"
        tvUserName.text = nama
        tvAvatarInitial.text = initial
        tvNis.text = "NIS: ${santri?.nis ?: session.getUsername()}"
        tvKelas.text = santri?.kelas ?: "-"
        tvAsrama.text = santri?.asrama ?: "-"

        tvAvatarInitialModal.text = initial
        tvModalNama.text = nama
        tvModalNis.text = "NIS: ${santri?.nis ?: session.getUsername()}"

        // --- KEHADIRAN ---
        if (kehadiran != null) {
            tvPersenKehadiran.text = "${kehadiran.persenKehadiran}%"
            tvHariHadir.text = "${kehadiran.hadir} hari hadir"
            tvJumlahHadir.text = kehadiran.hadir.toString()
            tvJumlahIzin.text = kehadiran.izin.toString()
            tvJumlahSakit.text = kehadiran.sakit.toString()
            animateProgress(progressKehadiran, kehadiran.persenKehadiran)
        }

        // --- HAFALAN ---
        if (hafalan != null) {
            tvProgressHafalan.text = if (hafalan.juzTerakhir > 0) "Juz ${hafalan.juzTerakhir}" else "Belum Mulai"
            tvProgressPersen.text = "${hafalan.progressPersen}% tercapai"
            tvJuzAktif.text = if (hafalan.juzTerakhir > 0) hafalan.juzTerakhir.toString() else "-"
            tvJumlahSetoran.text = hafalan.jumlahSetoran.toString()
            tvProgressDetail.text = "${hafalan.progressPersen}%"
            animateProgress(progressHafalan, hafalan.progressPersen)
        }

        // --- PENGUMUMAN ---
        rvPengumuman.layoutManager = LinearLayoutManager(this)
        rvPengumuman.isNestedScrollingEnabled = false
        rvPengumuman.adapter = PengumumanAdapter(data.pengumuman ?: emptyList())

        // --- BARANG LARANGAN ---
        rvBarangLarangan.layoutManager = LinearLayoutManager(this)
        rvBarangLarangan.isNestedScrollingEnabled = false
        rvBarangLarangan.adapter = BarangLaranganAdapter(barangLaranganList())
    }

    private fun setupQuickMenu(setoranBadge: Int) {
        val items = listOf(
            QuickMenuItem("Jadwal", "Lihat jadwal harian", "📅"),
            QuickMenuItem("Hafalan", "Setoran & muroja'ah", "📖", setoranBadge),
            QuickMenuItem("Absensi", "Riwayat kehadiran", "✅"),
            QuickMenuItem("Perizinan", "Ajukan izin", "🪪"),
            QuickMenuItem("Keuangan", "Tagihan & pembayaran", "💳"),
            QuickMenuItem("Perpustakaan", "Pinjam buku", "📚"),
            QuickMenuItem("Nilai", "Lihat rapor", "⭐"),
            QuickMenuItem("Lainnya", "Menu tambahan", "⋯")
        )

        rvQuickMenu.layoutManager = GridLayoutManager(this, 4)
        rvQuickMenu.isNestedScrollingEnabled = false

        rvQuickMenu.adapter = QuickMenuAdapter(items) { item ->
            when (item.label) {
                "Hafalan" -> {
                    startActivity(Intent(this, HafalanActivity::class.java))
                }
                "Absensi" -> {
                    startActivity(Intent(this, AbsensiActivity::class.java))
                }
                "Perizinan" -> {
                    startActivity(Intent(this, PerizinanActivity::class.java))
                }
                else -> {
                    Toast.makeText(this, "Menu ${item.label} sedang dikembangkan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun barangLaranganList() = listOf(
        "💵" to "Uang tunai",
        "📱" to "Handphone & Elektronik",
        "🔌" to "Kipas, setrika, memory card",
        "🎸" to "Alat Musik",
        "🍜" to "Mie instan, minuman bersoda",
        "💍" to "Perhiasan berharga",
        "🌙" to "Jimat dalam bentuk apapun",
        "👕" to "Pakaian tidak syar'i",
        "📚" to "Komik atau novel merusak",
        "💄" to "Alat kosmetik berlebihan",
        "🖼️" to "Gambar tidak mendidik",
        "🔪" to "Senjata tajam, rokok, vape"
    )

    private fun animateProgress(bar: ProgressBar, target: Int) {
        ObjectAnimator.ofInt(bar, "progress", 0, target).apply { duration = 1500 }.start()
    }

    private fun showLoading() {
        loadingView.visibility = View.VISIBLE
        swipeRefresh.visibility = View.GONE
        errorView.visibility = View.GONE
    }

    private fun showContent() {
        loadingView.visibility = View.GONE
        swipeRefresh.visibility = View.VISIBLE
        errorView.visibility = View.GONE
    }

    private fun showError(msg: String) {
        loadingView.visibility = View.GONE
        swipeRefresh.visibility = View.GONE
        errorView.visibility = View.VISIBLE
        tvErrorMsg.text = msg
    }

    private fun setupListeners() {
        btnHeaderProfile.setOnClickListener { showOverlay(profileModal) }
        navProfil.setOnClickListener{ showOverlay(profileModal) }
        navBW.setOnClickListener { 
            startActivity(Intent(this, BwActivity::class.java))
        }
        navQR.setOnClickListener {
            startActivity(Intent(this, QrActivity::class.java))
        }
        navPortofolio.setOnClickListener {
            startActivity(Intent(this, PortofolioActivity::class.java))
        }
        btnCloseModal.setOnClickListener    { hideOverlay(profileModal) }
        btnClosePopup.setOnClickListener    { hideOverlay(popupLarangan) }
        btnRetry.setOnClickListener         { loadDashboard() }

        menuLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya") { _, _ ->
                    session.logout()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Tidak", null)
                .show()
        }
    }

    private fun showOverlay(view: View) {
        view.visibility = View.VISIBLE
        view.alpha = 0f
        view.animate().alpha(1f).setDuration(300).start()
    }

    private fun hideOverlay(view: View) {
        view.animate().alpha(0f).setDuration(300).withEndAction {
            view.visibility = View.GONE
        }.start()
    }

    override fun onBackPressed() {
        if (profileModal.visibility == View.VISIBLE) hideOverlay(profileModal)
        else if (popupLarangan.visibility == View.VISIBLE) hideOverlay(popupLarangan)
        else super.onBackPressed()
    }
}