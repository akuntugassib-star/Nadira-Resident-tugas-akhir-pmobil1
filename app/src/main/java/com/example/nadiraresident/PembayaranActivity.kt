package com.example.nadiraresident

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PembayaranActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var penghuniId: Int = -1

    companion object {
        // Nama bulan dalam Bahasa Indonesia
        private val namaBulan = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )

        /** Mengubah kode "2025-12" menjadi "Desember 2025" */
        fun formatBulan(kode: String): String {
            return try {
                val parts = kode.split("-")
                "${namaBulan[parts[1].toInt() - 1]} ${parts[0]}"
            } catch (e: Exception) {
                kode
            }
        }

        /** Memformat angka jadi Rupiah, misal 250000 -> "Rp 250.000" */
        fun formatRupiah(angka: Int): String {
            val formatted = NumberFormat.getNumberInstance(Locale("id", "ID")).format(angka)
            return "Rp $formatted"
        }

        /** Bulan sekarang dalam format "yyyy-MM", misal "2026-12" */
        fun bulanSekarang(): String =
            SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

        /** Tanggal hari ini dalam format "yyyy-MM-dd", misal "2026-12-09" */
        fun tanggalSekarang(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pembayaran)

        db = DatabaseHelper(this)
        penghuniId = intent.getIntExtra("penghuni_id", -1)

        // Tombol kembali
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Tombol Bayar Sekarang -> buka form Tambah Pembayaran
        findViewById<AppCompatButton>(R.id.btnBayarSekarang).setOnClickListener {
            val intent = Intent(this, TambahPembayaranActivity::class.java)
            intent.putExtra("penghuni_id", penghuniId)
            startActivity(intent)
        }
    }

    // Dipanggil setiap kali halaman muncul (termasuk setelah kembali dari form bayar),
    // sehingga status & riwayat otomatis ter-update.
    override fun onResume() {
        super.onResume()
        tampilkanData()
    }

    private fun tampilkanData() {
        val p = db.getPenghuniById(penghuniId) ?: run { finish(); return }

        // Info penghuni
        findViewById<TextView>(R.id.tvNama).text = p.nama
        findViewById<TextView>(R.id.tvKamar).text = p.kamar

        // Bulan ini
        val bulanIni = bulanSekarang()
        findViewById<TextView>(R.id.tvBulanIni).text = formatBulan(bulanIni)

        // Status tagihan bulan ini
        val banner = findViewById<TextView>(R.id.tvStatusBanner)
        val btnBayar = findViewById<AppCompatButton>(R.id.btnBayarSekarang)
        val sudah = db.sudahBayar(penghuniId, bulanIni)

        if (sudah) {
            banner.text = "Status : Lunas"
            banner.setBackgroundResource(R.drawable.bg_status_lunas_banner)
            banner.setTextColor(getColor(R.color.status_lunas))
            btnBayar.visibility = View.GONE
        } else {
            val teksStatus = if (p.status == "Terlambat") "Terlambat" else "Belum Bayar"
            banner.text = "Status : $teksStatus"
            if (p.status == "Terlambat") {
                banner.setBackgroundResource(R.drawable.bg_alert_red)
                banner.setTextColor(getColor(R.color.status_terlambat))
            } else {
                banner.setBackgroundResource(R.drawable.bg_status_belum_banner)
                banner.setTextColor(getColor(R.color.status_belum))
            }
            btnBayar.visibility = View.VISIBLE
        }

        // Riwayat pembayaran (diisi dinamis ke dalam LinearLayout)
        val container = findViewById<LinearLayout>(R.id.containerRiwayat)
        val tvKosong = findViewById<TextView>(R.id.tvRiwayatKosong)
        container.removeAllViews()

        val riwayat = db.getRiwayat(penghuniId)
        if (riwayat.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
        } else {
            tvKosong.visibility = View.GONE
            for (r in riwayat) {
                val item = LayoutInflater.from(this)
                    .inflate(R.layout.item_riwayat, container, false)
                item.findViewById<TextView>(R.id.tvBulanRiwayat).text = formatBulan(r.bulan)
                item.findViewById<TextView>(R.id.tvJumlahRiwayat).text = formatRupiah(r.jumlah)
                item.findViewById<TextView>(R.id.tvStatusRiwayat).text = "(Lunas)"
                container.addView(item)
            }
        }
    }
}