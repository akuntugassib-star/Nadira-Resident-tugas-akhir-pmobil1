package com.example.nadiraresident

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)

        // === HEADER ===
        findViewById<ImageView>(R.id.btnMenu).setOnClickListener {
            Toast.makeText(this, "Menu samping (coming soon)", Toast.LENGTH_SHORT).show()
        }
        findViewById<ImageView>(R.id.btnNotif).setOnClickListener {
            Toast.makeText(this, "Halaman Notifikasi (tahap berikutnya)", Toast.LENGTH_SHORT).show()
        }
        findViewById<TextView>(R.id.tvLihatSemua).setOnClickListener {
            Toast.makeText(this, "Daftar tagihan terlambat (tahap berikutnya)", Toast.LENGTH_SHORT).show()
        }

        // === MENU UTAMA ===
        findViewById<LinearLayout>(R.id.menuPenghuni).setOnClickListener {
            startActivity(Intent(this, DataPenghuniActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.menuPembayaran).setOnClickListener {
            Toast.makeText(this, "Pilih penghuni dulu untuk melihat tagihannya", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, DataPenghuniActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.menuLaporan).setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.menuPengaturan).setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
        }

        // === BOTTOM NAVIGATION MANUAL ===
        findViewById<LinearLayout>(R.id.tabPenghuni).setOnClickListener {
            startActivity(Intent(this, DataPenghuniActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabPembayaran).setOnClickListener {
            Toast.makeText(this, "Pilih penghuni dulu untuk melihat tagihannya", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, DataPenghuniActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabLaporan).setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java))
        }
        // tabBeranda tidak perlu aksi karena sudah berada di Beranda
    }

    // Statistik dibaca ulang setiap kali halaman muncul,
    // sehingga angka otomatis ter-update setelah ada pembayaran baru.
    override fun onResume() {
        super.onResume()
        refreshStatistik()
    }

    private fun refreshStatistik() {
        findViewById<TextView>(R.id.tvTotalKamar).text = db.getTotalKamar().toString()
        findViewById<TextView>(R.id.tvTotalPenghuni).text = db.getTotalPenghuni().toString()
        findViewById<TextView>(R.id.tvLunas).text = db.getJumlahLunas().toString()
        findViewById<TextView>(R.id.tvBelumBayar).text = db.getJumlahBelumBayar().toString()
        findViewById<TextView>(R.id.tvTerlambat).text = "${db.getJumlahTerlambat()} Penghuni"
    }
}