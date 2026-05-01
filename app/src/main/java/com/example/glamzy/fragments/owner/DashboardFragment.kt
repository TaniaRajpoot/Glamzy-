package com.example.glamzy.fragments.owner

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.adapters.BookingAdapter
import com.example.glamzy.adapters.SalonListingAdapter
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.models.Salon
import com.example.glamzy.utilis.SessionManager
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var selectedSalonImageUri: Uri? = null
    private var ivPreview: ImageView? = null

    private val pickSalonImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedSalonImageUri = it
            try {
                requireContext().contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {}
            ivPreview?.setImageURI(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = inflater.inflate(R.layout.fragment_dashboard, container, false)!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val session   = SessionManager(requireContext())
        val userId    = session.getUserId()
        val firstName = session.getUserName().split(" ").first()

        view.findViewById<TextView>(R.id.tvDashGreeting).text = "Welcome, $firstName! 👋"
        view.findViewById<TextView>(R.id.tvOwnerAvatar).text  = firstName.first().uppercase()

        // Setup tabs
        val tabs        = view.findViewById<TabLayout>(R.id.tabsDashboard)
        val frameLayout = view.findViewById<FrameLayout>(R.id.dashFrameLayout)
        val inflater2   = LayoutInflater.from(requireContext())

        if (tabs.tabCount == 0) {
            tabs.addTab(tabs.newTab().setText("📊 Overview"))
            tabs.addTab(tabs.newTab().setText("🏪 My Listings"))
        }

        // Initial load — Overview
        showOverview(frameLayout, inflater2, userId)

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                frameLayout.removeAllViews()
                when (tab.position) {
                    0 -> showOverview(frameLayout, inflater2, userId)
                    1 -> showListings(frameLayout, inflater2, userId)
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    // ──────────── OVERVIEW TAB ────────────
    private fun showOverview(frame: FrameLayout, inflater: LayoutInflater, userId: Int) {
        val tabView = inflater.inflate(R.layout.tab_stats, frame, false)
        frame.addView(tabView)

        val cardSetup   = tabView.findViewById<View>(R.id.cardSetupSalon)
        val layoutStats = tabView.findViewById<View>(R.id.layoutStats)
        val db          = AppDatabase.getDatabase(requireContext())

        lifecycleScope.launch {
            val salon = db.salonDao().getSalonByOwner(userId)
            activity?.runOnUiThread {
                if (salon == null) {
                    cardSetup.visibility   = View.VISIBLE
                    layoutStats.visibility = View.GONE
                    setupSalonForm(tabView, db, userId)
                } else {
                    cardSetup.visibility   = View.GONE
                    layoutStats.visibility = View.VISIBLE
                    loadStats(tabView, salon, db)
                }
            }
        }
    }

    private fun setupSalonForm(view: View, db: AppDatabase, userId: Int) {
        val categories = listOf("Hair", "Nails", "Spa", "Massage", "Makeup", "Skincare")
        val spinner = view.findViewById<Spinner>(R.id.spinnerCategory)
        spinner.adapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_dropdown_item, categories)

        ivPreview = view.findViewById(R.id.ivSalonSetupPreview)
        val btnPick = view.findViewById<Button>(R.id.btnPickSalonImage)

        btnPick.setOnClickListener {
            pickSalonImage.launch("image/*")
        }

        view.findViewById<Button>(R.id.btnCreateSalon).setOnClickListener {
            val name  = view.findViewById<EditText>(R.id.etSetupName).text.toString().trim()
            val addr  = view.findViewById<EditText>(R.id.etSetupAddress).text.toString().trim()
            val city  = view.findViewById<EditText>(R.id.etSetupCity).text.toString().trim()
            val phone = view.findViewById<EditText>(R.id.etSetupPhone).text.toString().trim()
            val desc  = view.findViewById<EditText>(R.id.etSetupDescription).text.toString().trim()
            val cat   = spinner.selectedItem.toString().lowercase()

            if (name.isEmpty() || addr.isEmpty() || city.isEmpty()) {
                Toast.makeText(requireContext(), "Name, address and city are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val salon = Salon(
                ownerId = userId,
                name = name,
                description = desc,
                address = addr,
                city = city,
                phone = phone,
                category = cat,
                imageUri = selectedSalonImageUri?.toString() ?: ""
            )

            lifecycleScope.launch {
                db.salonDao().insertSalon(salon)
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(), "Salon created! 🎉", Toast.LENGTH_SHORT).show()
                    // Refresh view
                    onViewCreated(requireView(), null)
                }
            }
        }
    }

    private fun loadStats(view: View, salon: Salon, db: AppDatabase) {
        // tvSalonNameDash is in fragment_dashboard.xml, not in tab_stats.xml (view)
        view.rootView.findViewById<TextView>(R.id.tvSalonNameDash)?.text = "🏪 ${salon.name}"

        lifecycleScope.launch {
            val total   = db.bookingDao().getTotalBookingsForSalon(salon.id)
            val pending = db.bookingDao().getPendingBookingsForSalon(salon.id)
            val revenue = db.bookingDao().getTotalRevenueForSalon(salon.id)
            val recent  = db.bookingDao().getBookingsBySalon(salon.id).take(8)

            activity?.runOnUiThread {
                view.findViewById<TextView>(R.id.tvTotalBookings)?.text   = total.toString()
                view.findViewById<TextView>(R.id.tvPendingBookings)?.text = pending.toString()
                view.findViewById<TextView>(R.id.tvRevenue)?.text         = "Rs.${revenue.toInt()}"

                val tvNoRecent = view.findViewById<TextView>(R.id.tvNoRecentBookings)
                val rv         = view.findViewById<RecyclerView>(R.id.rvRecentBookings)

                if (recent.isEmpty()) {
                    tvNoRecent?.visibility = View.VISIBLE
                    rv?.visibility         = View.GONE
                } else {
                    tvNoRecent?.visibility = View.GONE
                    rv?.visibility         = View.VISIBLE

                    val adapter = BookingAdapter(isOwnerView = true) { booking, status ->
                        lifecycleScope.launch {
                            db.bookingDao().updateBooking(booking.copy(status = status))
                            loadStats(view, salon, db)
                        }
                    }
                    rv?.layoutManager = LinearLayoutManager(requireContext())
                    rv?.adapter       = adapter
                    adapter.submitList(recent)
                }
            }
        }
    }

    // ──────────── LISTINGS TAB ────────────
    private fun showListings(frame: FrameLayout, inflater: LayoutInflater, userId: Int) {
        val tabView  = inflater.inflate(R.layout.tab_listings, frame, false)
        frame.addView(tabView)

        val tvCount   = tabView.findViewById<TextView>(R.id.tvListingCount)
        val tvEmpty   = tabView.findViewById<TextView>(R.id.tvNoListings)
        val rv        = tabView.findViewById<RecyclerView>(R.id.rvListings)
        val db        = AppDatabase.getDatabase(requireContext())

        lifecycleScope.launch {
            val allSalons = db.salonDao().getAllSalons()
                .filter { it.ownerId == userId }

            activity?.runOnUiThread {
                tvCount?.text = "${allSalons.size} salon(s)"

                if (allSalons.isEmpty()) {
                    tvEmpty?.visibility = View.VISIBLE
                    rv?.visibility      = View.GONE
                } else {
                    tvEmpty?.visibility = View.GONE
                    rv?.visibility      = View.VISIBLE

                    val adapter = SalonListingAdapter(db) { salon ->
                        Toast.makeText(requireContext(), "Editing ${salon.name} — coming soon!", Toast.LENGTH_SHORT).show()
                    }
                    rv?.layoutManager = LinearLayoutManager(requireContext())
                    rv?.adapter       = adapter
                    adapter.submitList(allSalons)
                }
            }
        }
    }

    override fun onResume() { super.onResume(); view?.let { onViewCreated(it, null) } }
}
