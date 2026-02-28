package com.example.belajarandroid

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// 1. Portfolio Data Helper
data class PortfolioItemData(val title: String, val subtitle: String, val extra: String?)

// 2. Menu Cepat Item
data class QuickMenuItem(
    val label: String,
    val desc: String,
    val emoji: String,
    val badge: Int = 0
)

// 3. Adapter Menu Cepat
class QuickMenuAdapter(
    private val items: List<QuickMenuItem>,
    private val onClick: (QuickMenuItem) -> Unit
) : RecyclerView.Adapter<QuickMenuAdapter.VH>() {
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvMenuIcon)
        val tvLabel: TextView = view.findViewById(R.id.tvMenuLabel)
        val tvDesc: TextView = view.findViewById(R.id.tvMenuDesc)
        val tvBadge: TextView = view.findViewById(R.id.tvMenuBadge)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_quick_menu, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvIcon.text = item.emoji
        holder.tvLabel.text = item.label
        holder.tvDesc.text = item.desc
        if (item.badge > 0) {
            holder.tvBadge.visibility = View.VISIBLE
            holder.tvBadge.text = item.badge.toString()
        } else {
            holder.tvBadge.visibility = View.GONE
        }
        holder.itemView.setOnClickListener { onClick(item) }
    }
}

// 4. Adapter Pengumuman
class PengumumanAdapter(private val items: List<PengumumanResponse>) :
    RecyclerView.Adapter<PengumumanAdapter.VH>() {
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvJudul: TextView = view.findViewById(R.id.tvPengumumanJudul)
        val tvIsi: TextView = view.findViewById(R.id.tvPengumumanIsi)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_pengumuman, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.tvJudul.text = items[position].judul ?: ""
        holder.tvIsi.text = items[position].isi ?: ""
    }
}

// 5. Adapter Barang Larangan
class BarangLaranganAdapter(private val items: List<Pair<String, String>>) :
    RecyclerView.Adapter<BarangLaranganAdapter.VH>() {
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvLaranganIcon)
        val tvText: TextView = view.findViewById(R.id.tvLaranganText)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_barang_larangan, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.tvIcon.text = items[position].first
        holder.tvText.text = items[position].second
    }
}

// 6. Adapter Riwayat Hafalan
class RiwayatHafalanAdapter(private val items: List<RiwayatHafalan>) :
    RecyclerView.Adapter<RiwayatHafalanAdapter.VH>() {
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTanggal: TextView = view.findViewById(R.id.tvItemTanggal)
        val tvDetail: TextView = view.findViewById(R.id.tvItemDetail)
        val tvNilai: TextView = view.findViewById(R.id.tvItemNilai)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_riwayat_hafalan, parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvTanggal.text = item.tanggal
        holder.tvDetail.text = item.total_hafalan
        holder.tvNilai.text = "Nilai ${item.nilai}"

        when(item.nilai) {
            "A" -> holder.tvNilai.setBackgroundResource(R.drawable.bg_badge_green)
            else -> holder.tvNilai.setBackgroundResource(R.drawable.badge_bg)
        }
    }
}

// 7. Adapter Riwayat Absensi
class AbsensiAdapter(private val items: List<RiwayatAbsen>) :
    RecyclerView.Adapter<AbsensiAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggalAbsen)
        val tvJenis: TextView = view.findViewById(R.id.tvJenisAbsen)
        val tvStatus: TextView = view.findViewById(R.id.tvStatusAbsen)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_absensi, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvTanggal.text = "${item.tanggal} (${item.jam})"
        holder.tvJenis.text = item.jenis_absen
        holder.tvStatus.text = item.status

        when(item.status) {
            "Hadir" -> holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green)
            "Izin" -> holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_amber)
            "Sakit" -> holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_red)
            else -> holder.tvStatus.setBackgroundResource(R.drawable.bg_circle_gray)
        }
    }

    override fun getItemCount() = items.size
}

// 8. Adapter Laporan BW
class BwAdapter(
    private val items: List<BwItem>,
    private val onClick: (BwItem) -> Unit
) : RecyclerView.Adapter<BwAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvActivityIcon)
        val tvName: TextView = view.findViewById(R.id.tvActivityName)
        val progress: ProgressBar = view.findViewById(R.id.progressActivity)
        val tvPercent: TextView = view.findViewById(R.id.tvActivityPercent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_bw, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvName.text = item.nama
        holder.progress.progress = item.persen
        holder.tvPercent.text = "${item.persen}%"

        holder.tvIcon.text = when {
            item.nama.contains("Sholat", true) -> "🕌"
            item.nama.contains("Quran", true) -> "📖"
            item.nama.contains("Mencuci", true) -> "🧺"
            item.nama.contains("Membersihkan", true) -> "🧹"
            else -> "📝"
        }

        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size
}

// 9. Portfolio Generic Adapter
class PortfolioGenericAdapter<T>(
    private val items: List<T>,
    private val mapper: (T) -> PortfolioItemData
) : RecyclerView.Adapter<PortfolioGenericAdapter<T>.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvSubtitle: TextView = view.findViewById(R.id.tvSubtitle)
        val tvExtra: TextView = view.findViewById(R.id.tvExtra)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_portfolio_list, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val data = mapper(items[position])
        holder.tvTitle.text = data.title
        holder.tvSubtitle.text = data.subtitle
        if (data.extra != null) {
            holder.tvExtra.text = data.extra
            holder.tvExtra.visibility = View.VISIBLE
        } else {
            holder.tvExtra.visibility = View.GONE
        }
    }

    override fun getItemCount() = items.size
}
