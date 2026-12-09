package com.example.nadiraresident

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NotifikasiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifikasi)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val db = DatabaseHelper(this)
        val list = mutableListOf<NotifikasiItem>()

        // Penghuni terlambat
        db.getPenghuni().filter { it.status == "Terlambat" }.forEach { p ->
            list.add(NotifikasiItem("terlambat", "Tagihan Terlambat",
                "${p.nama} (${p.kamar})\nSudah melewati jatuh tempo", "Baru saja"))
        }

        // Pembayaran berhasil
        db.getPenghuni().forEach { p ->
            val riwayat = db.getRiwayat(p.id)
            if (riwayat.isNotEmpty()) {
                val r = riwayat.first()
                list.add(NotifikasiItem("berhasil", "Pembayaran Berhasil",
                    "${p.nama} (${p.kamar})\n${PembayaranActivity.formatRupiah(r.jumlah)}",
                    PembayaranActivity.formatBulan(r.bulan)))
            }
        }

        // Penghuni baru
        db.getPenghuni().sortedByDescending { it.tanggalMasuk }.take(2).forEach { p ->
            list.add(NotifikasiItem("baru", "Penghuni Baru",
                "${p.nama} (${p.kamar})", "Baru bergabung"))
        }

        if (list.isEmpty()) {
            list.add(NotifikasiItem("berhasil", "Tidak ada notifikasi", "Semua berjalan lancar!", "-"))
        }

        val rv = findViewById<RecyclerView>(R.id.rvNotifikasi)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = NotifikasiAdapter(list)
    }
}