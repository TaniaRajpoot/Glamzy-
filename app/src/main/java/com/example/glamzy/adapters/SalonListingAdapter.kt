package com.example.glamzy.adapters

import android.net.Uri
import android.view.*
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.models.Salon
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SalonListingAdapter(
    private val db: AppDatabase,
    private val onEditClick: (Salon) -> Unit
) : ListAdapter<Salon, SalonListingAdapter.VH>(Diff()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_salon_listing, parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        fun bind(salon: Salon) {
            itemView.findViewById<TextView>(R.id.tvListingName).text    = salon.name
            itemView.findViewById<TextView>(R.id.tvListingAddress).text = "📍 ${salon.address}, ${salon.city}"
            itemView.findViewById<TextView>(R.id.tvListingCategory).text =
                salon.category.replaceFirstChar { it.uppercase() }

            // Load service count
            CoroutineScope(Dispatchers.IO).launch {
                val count = db.serviceDao().getServicesBySalon(salon.id).size
                withContext(Dispatchers.Main) {
                    itemView.findViewById<TextView>(R.id.tvListingServiceCount).text =
                        "$count service${if (count != 1) "s" else ""}"
                }
            }

            // Image
            val iv = itemView.findViewById<ImageView>(R.id.ivListingBanner)
            if (salon.imageUri.isNotEmpty()) {
                try { iv.setImageURI(Uri.parse(salon.imageUri)) }
                catch (e: Exception) { iv.setImageResource(R.drawable.ic_salon_placeholder) }
            } else {
                iv.setImageResource(R.drawable.ic_salon_placeholder)
            }

            itemView.findViewById<TextView>(R.id.btnEditListing).setOnClickListener {
                onEditClick(salon)
            }
        }
    }

    class Diff : DiffUtil.ItemCallback<Salon>() {
        override fun areItemsTheSame(a: Salon, b: Salon) = a.id == b.id
        override fun areContentsTheSame(a: Salon, b: Salon) = a == b
    }
}