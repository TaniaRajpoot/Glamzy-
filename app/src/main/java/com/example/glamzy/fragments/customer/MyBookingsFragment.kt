package com.example.glamzy.fragments.customer

import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.adapters.BookingAdapter
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.utilis.SessionManager
import kotlinx.coroutines.launch

class MyBookingsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        inflater.inflate(R.layout.fragment_my_bookings, container, false)!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val session = SessionManager(requireContext())
        val role = session.getUserRole()
        val userId = session.getUserId()
        val tvTitle = view.findViewById<TextView>(R.id.tvBookingsTitle)
        val tvEmpty = view.findViewById<TextView>(R.id.tvNoBookings)
        val rv = view.findViewById<RecyclerView>(R.id.rvBookings)

        val isOwner = role == "salon_owner"
        tvTitle.text = if (isOwner) "Salon Bookings" else "My Bookings"

        val adapter = BookingAdapter(isOwnerView = isOwner) { booking, newStatus ->
            lifecycleScope.launch {
                val db = AppDatabase.getDatabase(requireContext())
                db.bookingDao().updateBooking(booking.copy(status = newStatus))
                loadBookings(rv, tvEmpty, isOwner, userId)
            }
        }

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        loadBookings(rv, tvEmpty, isOwner, userId)
    }

    private fun loadBookings(rv: RecyclerView, tvEmpty: TextView, isOwner: Boolean, userId: Int) {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            val bookings = if (isOwner) {
                val salon = db.salonDao().getSalonByOwner(userId)
                if (salon != null) db.bookingDao().getBookingsBySalon(salon.id) else emptyList()
            } else {
                db.bookingDao().getBookingsByCustomer(userId)
            }
            activity?.runOnUiThread {
                (rv.adapter as BookingAdapter).submitList(bookings)
                tvEmpty.visibility = if (bookings.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        view?.let { onViewCreated(it, null) }
    }
}