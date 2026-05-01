package com.example.glamzy.adapters

import android.graphics.Color
import android.view.*
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.models.Booking

class BookingAdapter(
    private val isOwnerView: Boolean = false,
    private val onStatusChange: (Booking, String) -> Unit = { _, _ -> }
) : ListAdapter<Booking, BookingAdapter.VH>(Diff()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        fun bind(booking: Booking) {
            itemView.findViewById<TextView>(R.id.tvSalonName).text = booking.salonName
            itemView.findViewById<TextView>(R.id.tvServiceName).text = booking.serviceName
            itemView.findViewById<TextView>(R.id.tvBookingDate).text = "📅 ${booking.date} at ${booking.time}"
            itemView.findViewById<TextView>(R.id.tvPrice).text = "Rs. ${booking.servicePrice.toInt()}"

            val tvStatus = itemView.findViewById<TextView>(R.id.tvStatus)
            tvStatus.text = booking.status
            tvStatus.setTextColor(Color.WHITE)
            tvStatus.setBackgroundColor(
                when (booking.status) {
                    "Pending"   -> Color.parseColor("#FF9800")
                    "Confirmed" -> Color.parseColor("#4CAF50")
                    "Completed" -> Color.parseColor("#6A0DAD")
                    "Cancelled" -> Color.parseColor("#F44336")
                    else        -> Color.parseColor("#9E9E9E")
                }
            )

            val btnConfirm = itemView.findViewById<Button>(R.id.btnConfirm)
            val btnComplete = itemView.findViewById<Button>(R.id.btnComplete)

            if (isOwnerView) {
                btnConfirm.visibility = if (booking.status == "Pending") View.VISIBLE else View.GONE
                btnComplete.visibility = if (booking.status == "Confirmed") View.VISIBLE else View.GONE
                btnConfirm.setOnClickListener { onStatusChange(booking, "Confirmed") }
                btnComplete.setOnClickListener { onStatusChange(booking, "Completed") }
            } else {
                btnConfirm.visibility = View.GONE
                btnComplete.visibility = View.GONE
            }
        }
    }

    class Diff : DiffUtil.ItemCallback<Booking>() {
        override fun areItemsTheSame(a: Booking, b: Booking) = a.id == b.id
        override fun areContentsTheSame(a: Booking, b: Booking) = a == b
    }
}