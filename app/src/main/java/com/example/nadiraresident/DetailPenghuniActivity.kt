package com.example.nadiraresident

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import java.util.Calendar

class DetailPenghuniActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var currentPenghuni: Penghuni

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_penghuni)

        db = DatabaseHelper(this)
        val id = intent.getIntExtra("penghuni_id", -1)

        // Ambil data penghuni
        currentPenghuni = db.getPenghuniById(id) ?: run {
            Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Tombol kembali
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Tampilkan data awal
        tampilkanData(currentPenghuni)

        // Tombol Lihat Riwayat Pembayaran
        findViewById<AppCompatButton>(R.id.btnRiwayat).setOnClickListener {
            val i = Intent(this, PembayaranActivity::class.java)
            i.putExtra("penghuni_id", currentPenghuni.id)
            startActivity(i)
        }

        // === INI YANG SEBELUMNYA HILANG ===
        // Tombol Edit Data Penghuni
        findViewById<AppCompatButton>(R.id.btnEdit).setOnClickListener {
            tampilkanFormEdit(currentPenghuni)
        }

        // Tombol Hapus Penghuni
        findViewById<AppCompatButton>(R.id.btnHapus).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Penghuni")
                .setMessage("Yakin ingin menghapus ${currentPenghuni.nama}? Semua riwayat pembayaran juga akan terhapus permanen.")
                .setPositiveButton("Ya, Hapus") { _, _ ->
                    db.hapusPenghuni(currentPenghuni.id)
                    Toast.makeText(this, "Penghuni berhasil dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    /** Menampilkan data penghuni ke UI */
    private fun tampilkanData(p: Penghuni) {
        findViewById<TextView>(R.id.tvNama).text = p.nama
        findViewById<TextView>(R.id.tvKamar).text = p.kamar
        findViewById<TextView>(R.id.tvNoHp).text = "No. HP\t\t\t: ${p.noHp}"
        findViewById<TextView>(R.id.tvTanggalMasuk).text =
            "Tanggal Masuk\t: ${p.tanggalMasuk.split("-").reversed().joinToString("-")}"

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val imgStatus = findViewById<ImageView>(R.id.imgStatus)
        val cardStatus = findViewById<LinearLayout>(R.id.cardStatus)
        val tvInfoBayar = findViewById<TextView>(R.id.tvInfoBayar)

        tvStatus.text = p.status
        when (p.status) {
            "Lunas" -> {
                cardStatus.setBackgroundResource(R.drawable.bg_badge_lunas)
                tvStatus.setTextColor(getColor(R.color.status_lunas))
                imgStatus.setColorFilter(getColor(R.color.status_lunas))
                imgStatus.setImageResource(R.drawable.ic_check_circle)
                tvInfoBayar.text = "Pembayaran Terakhir: 01-11-2025"
            }
            "Belum Bayar" -> {
                cardStatus.setBackgroundResource(R.drawable.bg_badge_belum)
                tvStatus.setTextColor(getColor(R.color.status_belum))
                imgStatus.setColorFilter(getColor(R.color.status_belum))
                imgStatus.setImageResource(R.drawable.ic_schedule)
                tvInfoBayar.text = "Menunggu pembayaran bulan ini"
            }
            else -> {
                cardStatus.setBackgroundResource(R.drawable.bg_badge_terlambat)
                tvStatus.setTextColor(getColor(R.color.status_terlambat))
                imgStatus.setColorFilter(getColor(R.color.status_terlambat))
                imgStatus.setImageResource(R.drawable.ic_warning)
                tvInfoBayar.text = "Sudah melewati jatuh tempo!"
            }
        }
    }

    /** Menampilkan dialog form Edit Penghuni */
    private fun tampilkanFormEdit(p: Penghuni) {
        val view = layoutInflater.inflate(R.layout.dialog_tambah_penghuni, null)
        val etNama = view.findViewById<EditText>(R.id.etNama)
        val etKamar = view.findViewById<EditText>(R.id.etKamar)
        val etHp = view.findViewById<EditText>(R.id.etHp)
        val etTanggal = view.findViewById<EditText>(R.id.etTanggal)

        // Isi form dengan data existing
        etNama.setText(p.nama)
        etKamar.setText(p.kamar)
        etHp.setText(p.noHp)
        etTanggal.setText(p.tanggalMasuk)

        // Date Picker saat klik field tanggal
        etTanggal.setOnClickListener {
            val cal = Calendar.getInstance()
            try {
                val parts = p.tanggalMasuk.split("-")
                cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
            } catch (_: Exception) {}

            DatePickerDialog(this, { _, year, month, day ->
                etTanggal.setText(String.format("%d-%02d-%02d", year, month + 1, day))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Data Penghuni")
            .setView(view)
            .setPositiveButton("Update") { _, _ ->
                val nama = etNama.text.toString().trim()
                val kamar = etKamar.text.toString().trim()
                val hp = etHp.text.toString().trim()
                val tgl = etTanggal.text.toString().trim()

                if (nama.isEmpty() || kamar.isEmpty() || tgl.isEmpty()) {
                    Toast.makeText(this, "Nama, Kamar, dan Tanggal wajib diisi!", Toast.LENGTH_SHORT).show()
                } else {
                    db.updatePenghuni(p.id, nama, kamar, hp, tgl)
                    Toast.makeText(this, "Data berhasil diupdate!", Toast.LENGTH_SHORT).show()

                    // Refresh tampilan detail dengan data baru
                    val updated = db.getPenghuniById(p.id)
                    if (updated != null) {
                        currentPenghuni = updated
                        tampilkanData(updated)
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}