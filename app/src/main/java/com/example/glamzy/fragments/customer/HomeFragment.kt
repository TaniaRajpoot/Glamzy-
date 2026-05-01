package com.example.glamzy.fragments.customer

import android.content.Intent
import android.os.Bundle
import android.text.*
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.activities.SalonDetailActivity
import com.example.glamzy.adapters.SalonAdapter
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.models.Salon
import com.example.glamzy.utilis.SessionManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private lateinit var adapter: SalonAdapter
    private lateinit var tvEmpty: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        inflater.inflate(R.layout.fragment_home, container, false)!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val session = SessionManager(requireContext())
        val firstName = session.getUserName().split(" ").first()

        view.findViewById<TextView>(R.id.tvWelcome).text = "Hello, $firstName! 👋"
        view.findViewById<TextView>(R.id.tvAvatar).text = firstName.first().uppercase()
        tvEmpty = view.findViewById(R.id.tvEmpty)

        adapter = SalonAdapter { salon ->
            startActivity(Intent(requireContext(), SalonDetailActivity::class.java).apply {
                putExtra("SALON_ID", salon.id)
            })
        }

        view.findViewById<RecyclerView>(R.id.rvSalons).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomeFragment.adapter
        }

        setupChips(view)
        loadSalons()

        view.findViewById<EditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = searchSalons(s.toString())
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
    }

    private fun setupChips(view: View) {
        val categories = listOf("All", "Hair", "Nails", "Spa", "Massage", "Makeup", "Skincare")
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroup)
        categories.forEachIndexed { index, cat ->
            val chip = Chip(requireContext()).apply {
                text = cat
                isCheckable = true
                isChecked = index == 0
                setChipBackgroundColorResource(android.R.color.white)
                setTextColor(resources.getColor(R.color.purple_primary, null))
                chipStrokeWidth = 2f
                chipStrokeColor = android.content.res.ColorStateList.valueOf(
                    resources.getColor(R.color.purple_primary, null))
            }
            chip.setOnCheckedChangeListener { _, checked ->
                if (checked) {
                    if (cat == "All") loadSalons() else loadSalons(cat.lowercase())
                }
            }
            chipGroup.addView(chip)
        }
    }

    private fun loadSalons(category: String? = null) {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            val salons = if (category != null) db.salonDao().getSalonsByCategory(category)
            else db.salonDao().getAllSalons()
            updateList(salons)
        }
    }

    private fun searchSalons(query: String) {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            val result = if (query.isEmpty()) db.salonDao().getAllSalons()
            else db.salonDao().searchSalons(query)
            updateList(result)
        }
    }

    private fun updateList(list: List<Salon>) {
        activity?.runOnUiThread {
            adapter.submitList(list)
            tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onResume() { super.onResume(); loadSalons() }
}