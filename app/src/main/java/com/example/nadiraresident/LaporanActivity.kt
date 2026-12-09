package com.example.nadiraresident

import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.graphics.Paint
import android.graphics.Canvas
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import java.io.File
import java.io.FileOutputStream

class LaporanActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laporan)

        db = DatabaseHelper(this)

        findViewById<ImageView>(R.id.btnMenu).setOnClickListener {
            Toast.makeText(this, "Menu samping (coming soon)", Toast.LENGTH_SHORT).show()
        }
        findViewById<ImageView>(R.id.btnNotif).setOnClickListener {
            Toast.makeText(this, "Notifikasi (tahap berikutnya)", Toast.LENGTH_SHORT).show()
        }

        // Tab Ringkasan / Detail (visual saja)
        val tabRingkasan = findViewById<TextView>(R.id.tabRingkasan)
        val tabDetail = findViewById<TextView>(R.id.tabDetail)
        tabRingkasan.setOnClickListener {
            tabRingkasan.setBackgroundResource(R.drawable.bg_tab_active)
            tabRingkasan.setTextColor(getColor(R.color.white))
            tabDetail.setBackgroundResource(R.drawable.bg_tab_inactive)
            tabDetail.setTextColor(getColor(R.color.grey_text))
        }
        tabDetail.setOnClickListener {
            tabDetail.setBackgroundResource(R.drawable.bg_tab_active)
            tabDetail.setTextColor(getColor(R.color.white))
            tabRingkasan.setBackgroundResource(R.drawable.bg_tab_inactive)
            tabRingkasan.setTextColor(getColor(R.color.grey_text))
            Toast.makeText(this, "Tampilan detail menyusul", Toast.LENGTH_SHORT).show()
        }

        // Export PDF
        findViewById<AppCompatButton>(R.id.btnExport).setOnClickListener { exportPdf() }

        // Bottom nav: tab Laporan aktif
        findViewById<LinearLayout>(R.id.tabBeranda).setOnClickListener { finish() }
        findViewById<LinearLayout>(R.id.tabPenghuni).setOnClickListener {
            startActivity(Intent(this, DataPenghuniActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabPembayaran).setOnClickListener {
            Toast.makeText(this, "Pilih penghuni dulu", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, DataPenghuniActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanLaporan()
    }

    private fun tampilkanLaporan() {
        val total = db.getTotalSemuaPembayaran()
        val lunas = db.getJumlahLunas()
        val belum = db.getJumlahBelumBayar()
        val terlambat = db.getJumlahTerlambat()

        findViewById<TextView>(R.id.tvTotalPembayaran).text =
            PembayaranActivity.formatRupiah(total)
        findViewById<TextView>(R.id.tvLegLunas).text = lunas.toString()
        findViewById<TextView>(R.id.tvLegBelum).text = belum.toString()
        findViewById<TextView>(R.id.tvLegTerlambat).text = terlambat.toString()

        // Warna donat mengikuti status dominan
        val donut = findViewById<android.view.View>(R.id.donutLuar)
        val warna = when {
            terlambat > 0 -> R.color.status_terlambat
            belum > 0 -> R.color.status_belum
            else -> R.color.status_lunas
        }
        donut.backgroundTintList =
            android.content.res.ColorStateList.valueOf(getColor(warna))
    }

    private fun exportPdf() {
        try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            val page = doc.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            val paint = Paint().apply { color = android.graphics.Color.BLACK; textSize = 24f }

            val total = db.getTotalSemuaPembayaran()
            val lunas = db.getJumlahLunas()
            val belum = db.getJumlahBelumBayar()
            val terlambat = db.getJumlahTerlambat()

            canvas.drawText("LAPORAN NADIRA RESIDENT", 60f, 80f,
                Paint().apply { color = android.graphics.Color.BLACK; textSize = 32f })
            canvas.drawText("Total Pembayaran : ${PembayaranActivity.formatRupiah(total)}", 60f, 140f, paint)
            canvas.drawText("Lunas            : $lunas penghuni", 60f, 180f, paint)
            canvas.drawText("Belum Bayar      : $belum penghuni", 60f, 220f, paint)
            canvas.drawText("Terlambat        : $terlambat penghuni", 60f, 260f, paint)
            canvas.drawText("Dicetak: ${PembayaranActivity.tanggalSekarang()}", 60f, 320f,
                Paint().apply { color = android.graphics.Color.GRAY; textSize = 18f })

            doc.finishPage(page)

            val folder = getExternalFilesDir(null)
            val file = File(folder, "Laporan_Nadira_Resident.pdf")
            doc.writeTo(FileOutputStream(file))
            doc.close()

            Toast.makeText(this,
                "PDF tersimpan di:\n${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal membuat PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}