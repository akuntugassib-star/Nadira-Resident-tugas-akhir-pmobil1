package com.example.nadiraresident

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NotifikasiAdapter(private val list: List<NotifikasiItem>) :
    RecyclerView.Adapter<NotifikasiAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val bgIcon: View = view.findViewById(R.id.bgIcon)
        val imgIcon: ImageView = view.findViewById(R.id.imgIcon)
        val tvJudul: TextView = view.findViewById(R.id.tvJudul)
        val tvPesan: TextView = view.findViewById(R.id.tvPesan)
        val tvWaktu: TextView = view.findViewById(R.id.tvWaktu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notifikasi, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val n = list[position]
        holder.tvJudul.text = n.judul
        holder.tvPesan.text = n.pesan
        holder.tvWaktu.text = n.waktu

        when (n.tipe) {
            "terlambat" -> {
                holder.bgIcon.setBackgroundResource(R.drawable.bg_notif_terlambat)
                holder.imgIcon.setImageResource(R.drawable.ic_error_outline)
                holder.imgIcon.setColorFilter(holder.itemView.context.getColor(R.color.status_terlambat))
            }
            else -> {
                holder.bgIcon.setBackgroundResource(R.drawable.bg_notif_berhasil)
                holder.imgIcon.setImageResource(R.drawable.ic_info_outline)
                holder.imgIcon.setColorFilter(holder.itemView.context.getColor(R.color.status_info))
            }
        }
    }

    override fun getItemCount(): Int = list.size
}