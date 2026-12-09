package com.example.nadiraresident

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import java.util.Calendar

class TambahPembayaranActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var listPenghuni: List<Penghuni>
    private lateinit var listKodeBulan: List<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_pembayaran)

        db = DatabaseHelper(this)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // === Spinner Penghuni ===
        listPenghuni = db.getPenghuni()
        val labelPenghuni = listPenghuni.map { "${it.nama} (${it.kamar})" }
        val spPenghuni = findViewById<Spinner>(R.id.spPenghuni)
        spPenghuni.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, labelPenghuni)

        // Pilih otomatis jika dibuka dari halaman pembayaran penghuni tertentu
        val preselectId = intent.getIntExtra("penghuni_id", -1)
        if (preselectId != -1) {
            val index = listPenghuni.indexOfFirst { it.id == preselectId }
            if (index >= 0) spPenghuni.setSelection(index)
        }

        // === Spinner Bulan (12 bulan terakhir) ===
        val kodeBulan = mutableListOf<String>()
        val labelBulan = mutableListOf<String>()
        val cal = Calendar.getInstance()
        repeat(12) {
            val kode = String.format("%d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
            kodeBulan.add(kode)
            labelBulan.add(PembayaranActivity.formatBulan(kode))
            cal.add(Calendar.MONTH, -1)
        }
        listKodeBulan = kodeBulan
        findViewById<Spinner>(R.id.spBulan).adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, labelBulan)

        // Jumlah default
        findViewById<EditText>(R.id.etJumlah).setText("250000")

        // Simpan
        findViewById<AppCompatButton>(R.id.btnSimpan).setOnClickListener { simpan() }
    }

    private fun simpan() {
        val spPenghuni = findViewById<Spinner>(R.id.spPenghuni)
        val spBulan = findViewById<Spinner>(R.id.spBulan)
        val etJumlah = findViewById<EditText>(R.id.etJumlah)
        val rgMetode = findViewById<RadioGroup>(R.id.rgMetode)

        if (listPenghuni.isEmpty()) {
            Toast.makeText(this, "Belum ada data penghuni!", Toast.LENGTH_SHORT).show()
            return
        }

        val penghuni = listPenghuni[spPenghuni.selectedItemPosition]
        val bulan = listKodeBulan[spBulan.selectedItemPosition]
        val jumlahStr = etJumlah.text.toString().trim()

        if (jumlahStr.isEmpty()) {
            etJumlah.error = "Jumlah tidak boleh kosong"
            return
        }
        val jumlah = jumlahStr.toIntOrNull() ?: 0
        if (jumlah <= 0) {
            etJumlah.error = "Jumlah harus lebih dari 0"
            return
        }

        if (db.sudahBayar(penghuni.id, bulan)) {
            Toast.makeText(this,
                "${penghuni.nama} sudah membayar untuk ${PembayaranActivity.formatBulan(bulan)}!",
                Toast.LENGTH_LONG).show()
            return
        }

        val metode = when (rgMetode.checkedRadioButtonId) {
            R.id.rbTransfer -> "Transfer"
            R.id.rbQris -> "QRIS"
            else -> "Tunai"
        }

        val sukses = db.tambahPembayaran(
            penghuni.id, bulan, jumlah, metode, PembayaranActivity.tanggalSekarang())

        if (sukses) {
            Toast.makeText(this,
                "Pembayaran ${penghuni.nama} berhasil disimpan!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Gagal menyimpan pembayaran", Toast.LENGTH_SHORT).show()
        }
    }
}