package com.example.glamzy.adapters

import android.net.Uri
import android.view.*
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.models.Salon

class SalonAdapter(
    private val onClick: (Salon) -> Unit
) : ListAdapter<Salon, SalonAdapter.VH>(Diff()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_salon, parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        fun bind(s: Salon) {
            itemView.findViewById<TextView>(R.id.tvSalonName).text = s.name
            itemView.findViewById<TextView>(R.id.tvSalonAddress).text = "📍 ${s.address}"
            itemView.findViewById<TextView>(R.id.tvSalonCategory).text =
                s.category.replaceFirstChar { it.uppercase() }
            itemView.findViewById<TextView>(R.id.tvSalonRating).text = "⭐ ${s.rating}"
            itemView.findViewById<TextView>(R.id.tvSalonPhone).text = if (s.phone.isNotEmpty()) "📞" else ""

            // Load salon image
            val iv = itemView.findViewById<ImageView>(R.id.ivSalonBanner)
            if (s.imageUri.isNotEmpty()) {
                try { iv.setImageURI(Uri.parse(s.imageUri)) }
                catch (e: Exception) { iv.setImageResource(R.drawable.ic_salon_placeholder) }
            } else {
                iv.setImageResource(R.drawable.ic_salon_placeholder)
            }

            itemView.setOnClickListener { onClick(s) }
        }
    }

    class Diff : DiffUtil.ItemCallback<Salon>() {
        override fun areItemsTheSame(a: Salon, b: Salon) = a.id == b.id
        override fun areContentsTheSame(a: Salon, b: Salon) = a == b
    }
}