package com.example.nadiraresident

data class Pembayaran(
    val id: Int = 0,
    val penghuniId: Int,
    val bulan: String,
    val jumlah: Int,
    val metode: String,
    val tanggalBayar: String
)