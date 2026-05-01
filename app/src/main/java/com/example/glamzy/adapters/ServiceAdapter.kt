package com.example.glamzy.adapters

import android.net.Uri
import android.view.*
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.models.Service

class ServiceAdapter(
    private val onBookClick: (Service) -> Unit = {},
    private val isOwnerView: Boolean = false,
    private val onEditClick: (Service) -> Unit = {},
    private val onDeleteClick: (Service) -> Unit = {}
) : ListAdapter<Service, ServiceAdapter.VH>(Diff()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_service, parent, false))

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(getItem(pos))

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        fun bind(svc: Service) {
            itemView.findViewById<TextView>(R.id.tvServiceName).text = svc.name
            itemView.findViewById<TextView>(R.id.tvServiceDescription).text = svc.description
            itemView.findViewById<TextView>(R.id.tvServicePrice).text = "Rs. ${svc.price.toInt()}"
            itemView.findViewById<TextView>(R.id.tvServiceDuration).text = "⏱ ${svc.durationMinutes} min"
            itemView.findViewById<TextView>(R.id.tvServiceCategory).text =
                svc.category.replaceFirstChar { it.uppercase() }

            // Load service image
            val iv = itemView.findViewById<ImageView>(R.id.ivServiceImage)
            if (svc.imageUri.isNotEmpty()) {
                try { iv.setImageURI(Uri.parse(svc.imageUri)) }
                catch (e: Exception) { iv.setImageResource(R.drawable.ic_service_placeholder) }
            } else {
                iv.setImageResource(R.drawable.ic_service_placeholder)
            }

            val btnBook   = itemView.findViewById<Button>(R.id.btnBook)
            val layoutOwner = itemView.findViewById<LinearLayout>(R.id.layoutOwnerActions)
            val btnEdit = itemView.findViewById<Button>(R.id.btnEditService)
            val btnDelete = itemView.findViewById<Button>(R.id.btnDelete)

            if (isOwnerView) {
                btnBook.visibility   = View.GONE
                layoutOwner.visibility = View.VISIBLE
                btnEdit.setOnClickListener { onEditClick(svc) }
                btnDelete.setOnClickListener { onDeleteClick(svc) }
            } else {
                btnBook.visibility   = View.VISIBLE
                layoutOwner.visibility = View.GONE
                btnBook.setOnClickListener { onBookClick(svc) }
            }
        }
    }

    class Diff : DiffUtil.ItemCallback<Service>() {
        override fun areItemsTheSame(a: Service, b: Service) = a.id == b.id
        override fun areContentsTheSame(a: Service, b: Service) = a == b
    }
}