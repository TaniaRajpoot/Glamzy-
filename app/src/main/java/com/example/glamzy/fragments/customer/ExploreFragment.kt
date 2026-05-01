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
import kotlinx.coroutines.launch

class ExploreFragment : Fragment() {

    private lateinit var adapter: SalonAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        inflater.inflate(R.layout.fragment_explore, container, false)!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvEmpty = view.findViewById<TextView>(R.id.tvExploreEmpty)
        val tvCount = view.findViewById<TextView>(R.id.tvResultCount)

        adapter = SalonAdapter { salon ->
            startActivity(Intent(requireContext(), SalonDetailActivity::class.java).apply {
                putExtra("SALON_ID", salon.id)
            })
        }
        view.findViewById<RecyclerView>(R.id.rvExploreSalons).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ExploreFragment.adapter
        }

        fun load(query: String = "") {
            lifecycleScope.launch {
                val db = AppDatabase.getDatabase(requireContext())
                val list = if (query.isEmpty()) db.salonDao().getAllSalons()
                else db.salonDao().searchSalons(query)
                activity?.runOnUiThread {
                    adapter.submitList(list)
                    tvCount.text = if (query.isEmpty()) "All Salons (${list.size})"
                    else "Results for \"$query\" (${list.size})"
                    tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }

        load()

        view.findViewById<EditText>(R.id.etExploreSearch).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = load(s.toString())
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
    }

    override fun onResume() { super.onResume() }
}