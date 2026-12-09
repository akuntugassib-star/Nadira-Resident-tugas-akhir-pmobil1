package com.example.nadiraresident

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PenghuniAdapter(
    private var list: List<Penghuni>,
    private val onClick: (Penghuni) -> Unit
) : RecyclerView.Adapter<PenghuniAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNama)
        val tvKamar: TextView = view.findViewById(R.id.tvKamar)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggalMasuk)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_penghuni, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = list[position]
        holder.tvNama.text = p.nama
        holder.tvKamar.text = p.kamar
        holder.tvTanggal.text = p.tanggalMasuk.split("-").reversed().joinToString("-")
        holder.tvStatus.text = "Status: ${p.status}"

        when (p.status) {
            "Lunas" -> {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_lunas)
                holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.status_lunas))
            }
            "Belum Bayar" -> {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_belum)
                holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.status_belum))
            }
            else -> {
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_terlambat)
                holder.tvStatus.setTextColor(holder.itemView.context.getColor(R.color.status_terlambat))
            }
        }
        holder.itemView.setOnClickListener { onClick(p) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Penghuni>) {
        list = newList
        notifyDataSetChanged()
    }
}