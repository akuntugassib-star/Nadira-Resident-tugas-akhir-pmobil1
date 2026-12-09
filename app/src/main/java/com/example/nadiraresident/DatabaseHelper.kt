package com.example.nadiraresident

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class DatabaseHelper(private val context: Context) :
    SQLiteOpenHelper(context, "nadira.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE penghuni (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                kamar TEXT NOT NULL,
                no_hp TEXT,
                tanggal_masuk TEXT,
                status TEXT DEFAULT 'Belum Bayar'
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE pembayaran (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                penghuni_id INTEGER,
                bulan TEXT,
                jumlah INTEGER,
                metode TEXT,
                tanggal_bayar TEXT,
                FOREIGN KEY(penghuni_id) REFERENCES penghuni(id)
            )
        """.trimIndent())

        // Data awal sesuai mockup
        insertPenghuni(db, "Siti Nurhaliza", "Kamar 101", "0812 3456 7890", "2025-08-01", "Lunas")
        insertPenghuni(db, "Ahmad Fauzi", "Kamar 102", "0813 1111 2222", "2025-08-01", "Belum Bayar")
        insertPenghuni(db, "Dewi Anggraini", "Kamar 103", "0857 3333 4444", "2025-10-01", "Lunas")
        insertPenghuni(db, "Rizky Pratama", "Kamar 104", "0821 5555 6666", "2025-09-01", "Terlambat")
        insertPenghuni(db, "Putri Maharani", "Kamar 105", "0896 7777 8888", "2025-09-01", "Lunas")
    }

    private fun insertPenghuni(db: SQLiteDatabase, nama: String, kamar: String,
                               hp: String, masuk: String, status: String) {
        val cv = ContentValues().apply {
            put("nama", nama)
            put("kamar", kamar)
            put("no_hp", hp)
            put("tanggal_masuk", masuk)
            put("status", status)
        }
        db.insert("penghuni", null, cv)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS pembayaran")
        db.execSQL("DROP TABLE IF EXISTS penghuni")
        onCreate(db)
    }

    // ==================== PENGHUNI ====================

    fun getPenghuni(keyword: String = ""): List<Penghuni> {
        val list = mutableListOf<Penghuni>()
        val cursor = if (keyword.isEmpty()) {
            readableDatabase.rawQuery("SELECT * FROM penghuni ORDER BY kamar ASC", null)
        } else {
            readableDatabase.rawQuery(
                "SELECT * FROM penghuni WHERE nama LIKE ? ORDER BY kamar ASC",
                arrayOf("%$keyword%"))
        }
        cursor.use {
            while (it.moveToNext()) {
                list.add(Penghuni(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    nama = it.getString(it.getColumnIndexOrThrow("nama")),
                    kamar = it.getString(it.getColumnIndexOrThrow("kamar")),
                    noHp = it.getString(it.getColumnIndexOrThrow("no_hp")),
                    tanggalMasuk = it.getString(it.getColumnIndexOrThrow("tanggal_masuk")),
                    status = it.getString(it.getColumnIndexOrThrow("status"))
                ))
            }
        }
        return list
    }

    fun getPenghuniById(id: Int): Penghuni? {
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM penghuni WHERE id = ?", arrayOf(id.toString()))
        cursor.use {
            if (it.moveToFirst()) {
                return Penghuni(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    nama = it.getString(it.getColumnIndexOrThrow("nama")),
                    kamar = it.getString(it.getColumnIndexOrThrow("kamar")),
                    noHp = it.getString(it.getColumnIndexOrThrow("no_hp")),
                    tanggalMasuk = it.getString(it.getColumnIndexOrThrow("tanggal_masuk")),
                    status = it.getString(it.getColumnIndexOrThrow("status"))
                )
            }
        }
        return null
    }

    // ==================== STATISTIK DASHBOARD ====================

    fun getTotalKamar(): Int = 12
    fun getTotalPenghuni(): Int = hitung("SELECT COUNT(*) FROM penghuni")
    fun getJumlahLunas(): Int = hitung("SELECT COUNT(*) FROM penghuni WHERE status = 'Lunas'")
    fun getJumlahBelumBayar(): Int = hitung("SELECT COUNT(*) FROM penghuni WHERE status != 'Lunas'")
    fun getJumlahTerlambat(): Int = hitung("SELECT COUNT(*) FROM penghuni WHERE status = 'Terlambat'")

    private fun hitung(query: String): Int {
        val cursor = readableDatabase.rawQuery(query, null)
        cursor.use { if (it.moveToFirst()) return it.getInt(0) }
        return 0
    }

    // ==================== PEMBAYARAN ====================

    fun tambahPembayaran(penghuniId: Int, bulan: String, jumlah: Int,
                         metode: String, tanggalBayar: String): Boolean {
        val cv = ContentValues().apply {
            put("penghuni_id", penghuniId)
            put("bulan", bulan)
            put("jumlah", jumlah)
            put("metode", metode)
            put("tanggal_bayar", tanggalBayar)
        }
        val hasil = writableDatabase.insert("pembayaran", null, cv)
        if (hasil != -1L) {
            val update = ContentValues().apply { put("status", "Lunas") }
            writableDatabase.update("penghuni", update, "id = ?",
                arrayOf(penghuniId.toString()))
        }
        return hasil != -1L
    }

    fun getRiwayat(penghuniId: Int): List<Pembayaran> {
        val list = mutableListOf<Pembayaran>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM pembayaran WHERE penghuni_id = ? ORDER BY bulan DESC",
            arrayOf(penghuniId.toString()))
        cursor.use {
            while (it.moveToNext()) {
                list.add(Pembayaran(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    penghuniId = it.getInt(it.getColumnIndexOrThrow("penghuni_id")),
                    bulan = it.getString(it.getColumnIndexOrThrow("bulan")),
                    jumlah = it.getInt(it.getColumnIndexOrThrow("jumlah")),
                    metode = it.getString(it.getColumnIndexOrThrow("metode")),
                    tanggalBayar = it.getString(it.getColumnIndexOrThrow("tanggal_bayar"))
                ))
            }
        }
        return list
    }

    fun sudahBayar(penghuniId: Int, bulan: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM pembayaran WHERE penghuni_id = ? AND bulan = ?",
            arrayOf(penghuniId.toString(), bulan))
        cursor.use { if (it.moveToFirst()) return it.getInt(0) > 0 }
        return false
    }

    fun getTotalPembayaranBulan(bulan: String): Int {
        val cursor = readableDatabase.rawQuery(
            "SELECT SUM(jumlah) FROM pembayaran WHERE bulan = ?", arrayOf(bulan))
        cursor.use { if (it.moveToFirst()) return it.getInt(0) }
        return 0
    }
    // ==================== LAPORAN ====================

    /** Total semua pembayaran yang pernah tercatat (semua bulan) */
    fun getTotalSemuaPembayaran(): Int {
        val cursor = readableDatabase.rawQuery("SELECT SUM(jumlah) FROM pembayaran", null)
        cursor.use { if (it.moveToFirst()) return it.getInt(0) }
        return 0
    }
    // ==================== BACKUP & RESTORE ====================

    /** Menyalin file database ke lokasi backup. Mengembalikan path file backup. */
    fun backupDatabase(targetPath: String): String {
        val dbPath = File(context.getDatabasePath("nadira.db").absolutePath)
        val target = File(targetPath)
        FileInputStream(dbPath).use { input ->
            FileOutputStream(target).use { output ->
                input.copyTo(output)
            }
        }
        return target.absolutePath
    }

    /** Mengganti database aktif dengan file backup. */
    fun restoreDatabase(sourcePath: String) {
        val dbPath = File(context.getDatabasePath("nadira.db").absolutePath)
        val source = File(sourcePath)
        if (!source.exists()) throw Exception("File backup tidak ditemukan")
        FileInputStream(source).use { input ->
            FileOutputStream(dbPath).use { output ->
                input.copyTo(output)
            }
        }
    }
    // ==================== CRUD PENGHUNI ====================

    /** Menambah penghuni baru ke database */
    fun tambahPenghuni(nama: String, kamar: String, hp: String, tanggalMasuk: String): Long {
        val cv = ContentValues().apply {
            put("nama", nama)
            put("kamar", kamar)
            put("no_hp", hp)
            put("tanggal_masuk", tanggalMasuk)
            put("status", "Belum Bayar") // Status default saat baru masuk
        }
        return writableDatabase.insert("penghuni", null, cv)
    }

    /** Mengupdate data penghuni berdasarkan ID */
    fun updatePenghuni(id: Int, nama: String, kamar: String, hp: String, tanggalMasuk: String): Int {
        val cv = ContentValues().apply {
            put("nama", nama)
            put("kamar", kamar)
            put("no_hp", hp)
            put("tanggal_masuk", tanggalMasuk)
        }
        // Update hanya baris yang ID-nya cocok
        return writableDatabase.update("penghuni", cv, "id = ?", arrayOf(id.toString()))
    }

    /** Menghapus penghuni beserta riwayat pembayarannya */
    fun hapusPenghuni(id: Int): Int {
        // Hapus riwayat pembayaran dulu agar tidak error foreign key
        writableDatabase.delete("pembayaran", "penghuni_id = ?", arrayOf(id.toString()))
        // Baru hapus data penghuninya
        return writableDatabase.delete("penghuni", "id = ?", arrayOf(id.toString()))
    }
}