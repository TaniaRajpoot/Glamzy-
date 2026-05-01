package com.example.glamzy.adapters

import android.graphics.Color
import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R

class TimeSlotAdapter(
    private val onTimeSelected: (String) -> Unit
) : ListAdapter<String, TimeSlotAdapter.VH>(Diff()) {

    private var selectedPos = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_time_slot, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(getItem(position), position == selectedPos)

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        fun bind(time: String, selected: Boolean) {
            val tv = itemView.findViewById<TextView>(R.id.tvTimeSlot)
            tv.text = time
            if (selected) {
                itemView.setBackgroundResource(R.drawable.time_selected_bg)
                tv.setTextColor(Color.WHITE)
            } else {
                itemView.setBackgroundResource(R.drawable.time_unselected_bg)
                tv.setTextColor(Color.parseColor("#6A0DAD"))
            }
            itemView.setOnClickListener {
                val prev = selectedPos
                selectedPos = adapterPosition
                notifyItemChanged(prev)
                notifyItemChanged(selectedPos)
                onTimeSelected(time)
            }
        }
    }

    class Diff : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(a: String, b: String) = a == b
        override fun areContentsTheSame(a: String, b: String) = a == b
    }
}