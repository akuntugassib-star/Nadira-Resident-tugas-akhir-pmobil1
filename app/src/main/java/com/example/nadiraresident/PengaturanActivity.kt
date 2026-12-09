package com.example.nadiraresident

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PengaturanActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan)

        db = DatabaseHelper(this)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Profil Admin
        findViewById<LinearLayout>(R.id.menuProfil).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Profil Admin")
                .setMessage("Nama : Administrator\nUsername : admin\nRole : Pengelola Kos")
                .setPositiveButton("OK", null)
                .show()
        }

        // Ubah Password
        findViewById<LinearLayout>(R.id.menuPassword).setOnClickListener { ubahPassword() }

        // Backup
        findViewById<LinearLayout>(R.id.menuBackup).setOnClickListener { backup() }

        // Restore
        findViewById<LinearLayout>(R.id.menuRestore).setOnClickListener { restore() }

        // Tentang
        findViewById<LinearLayout>(R.id.menuTentang).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tentang Aplikasi")
                .setMessage("Nadira Resident v1.0\n\nAplikasi Manajemen Pembayaran dan Monitoring Tagihan Kos.\n\n© 2026 Nadira Resident")
                .setPositiveButton("OK", null)
                .show()
        }

        // Keluar
        findViewById<LinearLayout>(R.id.menuKeluar).setOnClickListener { keluar() }
    }

    private fun ubahPassword() {
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(60, 40, 60, 20)
        }
        val etLama = EditText(this).apply { hint = "Password lama" }
        val etBaru = EditText(this).apply { hint = "Password baru" }
        layout.addView(etLama)
        layout.addView(etBaru)

        AlertDialog.Builder(this)
            .setTitle("Ubah Password")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val lama = etLama.text.toString().trim()
                val baru = etBaru.text.toString().trim()
                val sekarang = AdminSession.getPassword(this)

                when {
                    lama.isEmpty() || baru.isEmpty() ->
                        Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
                    lama != sekarang ->
                        Toast.makeText(this, "Password lama salah!", Toast.LENGTH_SHORT).show()
                    baru.length < 6 ->
                        Toast.makeText(this, "Password baru minimal 6 karakter", Toast.LENGTH_SHORT).show()
                    else -> {
                        AdminSession.setPassword(this, baru)
                        Toast.makeText(this, "Password berhasil diubah!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun backup() {
        try {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val folder = getExternalFilesDir(null)
            val path = "$folder/backup_nadira_$stamp.db"
            val hasil = db.backupDatabase(path)
            Toast.makeText(this, "Backup berhasil:\n$hasil", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Backup gagal: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun restore() {
        val folder = getExternalFilesDir(null)
        val files = folder?.listFiles { f -> f.name.startsWith("backup_nadira_") && f.name.endsWith(".db") }
            ?.sortedByDescending { it.lastModified() }

        if (files.isNullOrEmpty()) {
            Toast.makeText(this, "Belum ada file backup", Toast.LENGTH_SHORT).show()
            return
        }

        val nama = files.map { it.name }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Pilih file backup")
            .setItems(nama) { _, which ->
                try {
                    db.restoreDatabase(files[which].absolutePath)
                    Toast.makeText(this,
                        "Restore berhasil! Aplikasi akan dimuat ulang.", Toast.LENGTH_LONG).show()
                    // Muat ulang aplikasi agar database baru terbaca
                    val i = packageManager.getLaunchIntentForPackage(packageName)
                    i?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    finishAffinity()
                    startActivity(i)
                } catch (e: Exception) {
                    Toast.makeText(this, "Restore gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun keluar() {
        AlertDialog.Builder(this)
            .setTitle("Keluar")
            .setMessage("Yakin ingin keluar dari aplikasi?")
            .setPositiveButton("Ya") { _, _ ->
                AdminSession.logout(this)
                val i = Intent(this, LoginActivity::class.java)
                i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(i)
                finish()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}