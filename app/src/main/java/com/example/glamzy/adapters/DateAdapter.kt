package com.example.glamzy.adapters

import android.graphics.Color
import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R

class DateAdapter(
    private val onDateSelected: (String) -> Unit
) : ListAdapter<String, DateAdapter.VH>(Diff()) {

    private var selectedPos = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_date, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position), position == selectedPos)

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        fun bind(date: String, selected: Boolean) {
            // date format: "28 Apr, Mon"
            val parts = date.split(", ")
            val dayParts = parts[0].split(" ")
            itemView.findViewById<TextView>(R.id.tvDayNum).text = dayParts.getOrElse(0) { "" }
            itemView.findViewById<TextView>(R.id.tvMonth).text = dayParts.getOrElse(1) { "" }
            itemView.findViewById<TextView>(R.id.tvDayName).text = parts.getOrElse(1) { "" }

            val white = Color.WHITE
            val purple = Color.parseColor("#6A0DAD")
            val gray = Color.parseColor("#757575")

            if (selected) {
                itemView.setBackgroundResource(R.drawable.date_selected_bg)
                itemView.findViewById<TextView>(R.id.tvDayNum).setTextColor(white)
                itemView.findViewById<TextView>(R.id.tvMonth).setTextColor(white)
                itemView.findViewById<TextView>(R.id.tvDayName).setTextColor(white)
            } else {
                itemView.setBackgroundResource(R.drawable.date_unselected_bg)
                itemView.findViewById<TextView>(R.id.tvDayNum).setTextColor(purple)
                itemView.findViewById<TextView>(R.id.tvMonth).setTextColor(gray)
                itemView.findViewById<TextView>(R.id.tvDayName).setTextColor(gray)
            }

            itemView.setOnClickListener {
                val prev = selectedPos
                selectedPos = adapterPosition
                notifyItemChanged(prev)
                notifyItemChanged(selectedPos)
                onDateSelected(date)
            }
        }
    }

    class Diff : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(a: String, b: String) = a == b
        override fun areContentsTheSame(a: String, b: String) = a == b
    }
}