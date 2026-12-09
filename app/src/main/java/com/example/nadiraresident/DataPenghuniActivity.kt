package com.example.nadiraresident

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class DataPenghuniActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: PenghuniAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_penghuni)

        db = DatabaseHelper(this)

        // Inisialisasi RecyclerView & Adapter
        val rv = findViewById<RecyclerView>(R.id.rvPenghuni)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = PenghuniAdapter(db.getPenghuni()) { penghuni ->
            // Klik item -> Buka Detail
            val intent = Intent(this, DetailPenghuniActivity::class.java)
            intent.putExtra("penghuni_id", penghuni.id)
            startActivity(intent)
        }
        rv.adapter = adapter

        // Fitur Pencarian Real-time
        findViewById<EditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {
                adapter.updateData(db.getPenghuni(s.toString()))
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Tombol Kembali
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Tombol Notifikasi
        findViewById<ImageView>(R.id.btnNotif).setOnClickListener {
            startActivity(Intent(this, NotifikasiActivity::class.java))
        }

        // Tombol Tambah Penghuni (+)
        findViewById<ImageView>(R.id.btnTambah).setOnClickListener {
            tampilkanFormTambah(null)
        }

        // Bottom Navigation Manual (Tab Aktif: Penghuni)
        setupBottomNav()
    }

    // Refresh data otomatis saat kembali dari halaman lain (misal setelah hapus/edit)
    override fun onResume() {
        super.onResume()
        adapter.updateData(db.getPenghuni(
            findViewById<EditText>(R.id.etSearch).text.toString()))
    }

    /** Setup Bottom Navigation Manual */
    private fun setupBottomNav() {
        // Set warna tab Penghuni jadi ungu (aktif)
        findViewById<ImageView>(R.id.iconPenghuni).setColorFilter(getColor(R.color.purple_primary))
        findViewById<TextView>(R.id.labelPenghuni).setTextColor(getColor(R.color.purple_primary))

        // Set warna tab lain jadi abu-abu
        findViewById<ImageView>(R.id.iconBeranda).setColorFilter(getColor(R.color.grey_text))
        findViewById<TextView>(R.id.labelBeranda).setTextColor(getColor(R.color.grey_text))
        findViewById<ImageView>(R.id.iconPembayaran).setColorFilter(getColor(R.color.grey_text))
        findViewById<TextView>(R.id.labelPembayaran).setTextColor(getColor(R.color.grey_text))
        findViewById<ImageView>(R.id.iconLaporan).setColorFilter(getColor(R.color.grey_text))
        findViewById<TextView>(R.id.labelLaporan).setTextColor(getColor(R.color.grey_text))

        // Listener klik tab
        findViewById<LinearLayout>(R.id.tabBeranda).setOnClickListener { finish() }
        findViewById<LinearLayout>(R.id.tabPembayaran).setOnClickListener {
            Toast.makeText(this, "Pilih penghuni dulu untuk melihat tagihannya", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, DataPenghuniActivity::class.java)) // Refresh ke list
        }
        findViewById<LinearLayout>(R.id.tabLaporan).setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java))
        }
    }

    /** Menampilkan Dialog Form Tambah/Edit Penghuni */
    private fun tampilkanFormTambah(penghuniEdit: Penghuni?) {
        val view = layoutInflater.inflate(R.layout.dialog_tambah_penghuni, null)
        val etNama = view.findViewById<EditText>(R.id.etNama)
        val etKamar = view.findViewById<EditText>(R.id.etKamar)
        val etHp = view.findViewById<EditText>(R.id.etHp)
        val etTanggal = view.findViewById<EditText>(R.id.etTanggal)

        // Jika mode edit, isi form dengan data existing
        if (penghuniEdit != null) {
            etNama.setText(penghuniEdit.nama)
            etKamar.setText(penghuniEdit.kamar)
            etHp.setText(penghuniEdit.noHp)
            etTanggal.setText(penghuniEdit.tanggalMasuk)
        }

        // Date Picker saat klik field tanggal
        etTanggal.setOnClickListener {
            val cal = Calendar.getInstance()
            // Parse tanggal existing kalau ada
            if (etTanggal.text.isNotEmpty()) {
                try {
                    val parts = etTanggal.text.toString().split("-")
                    cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                } catch (_: Exception) {}
            }

            DatePickerDialog(this, { _, year, month, day ->
                etTanggal.setText(String.format("%d-%02d-%02d", year, month + 1, day))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        val judul = if (penghuniEdit == null) "Tambah Penghuni Baru" else "Edit Data Penghuni"
        val teksTombol = if (penghuniEdit == null) "Simpan" else "Update"

        AlertDialog.Builder(this)
            .setTitle(judul)
            .setView(view)
            .setPositiveButton(teksTombol) { _, _ ->
                val nama = etNama.text.toString().trim()
                val kamar = etKamar.text.toString().trim()
                val hp = etHp.text.toString().trim()
                val tgl = etTanggal.text.toString().trim()

                when {
                    nama.isEmpty() || kamar.isEmpty() || tgl.isEmpty() ->
                        Toast.makeText(this, "Nama, Kamar, dan Tanggal wajib diisi!", Toast.LENGTH_SHORT).show()
                    else -> {
                        if (penghuniEdit == null) {
                            // Mode Tambah
                            db.tambahPenghuni(nama, kamar, hp, tgl)
                            Toast.makeText(this, "Penghuni berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                        } else {
                            // Mode Edit
                            db.updatePenghuni(penghuniEdit.id, nama, kamar, hp, tgl)
                            Toast.makeText(this, "Data berhasil diupdate!", Toast.LENGTH_SHORT).show()
                        }
                        // Refresh list otomatis
                        adapter.updateData(db.getPenghuni(
                            findViewById<EditText>(R.id.etSearch).text.toString()))
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}