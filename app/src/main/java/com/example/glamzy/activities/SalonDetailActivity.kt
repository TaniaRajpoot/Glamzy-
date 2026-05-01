package com.example.glamzy.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.adapters.ServiceAdapter
import com.example.glamzy.database.AppDatabase
import kotlinx.coroutines.launch


class SalonDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_salon_detail)

        val salonId = intent.getIntExtra("SALON_ID", -1)
        if (salonId == -1) { finish(); return }

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        val tvName = findViewById<TextView>(R.id.tvSalonName)
        val tvAddress = findViewById<TextView>(R.id.tvSalonAddress)
        val tvRating = findViewById<TextView>(R.id.tvRating)
        val tvCategory = findViewById<TextView>(R.id.tvCategory)
        val tvNoServices = findViewById<TextView>(R.id.tvNoServices)
        val rv = findViewById<RecyclerView>(R.id.rvServices)

        val db = AppDatabase.getDatabase(this)

        val serviceAdapter = ServiceAdapter(onBookClick = { service ->
            startActivity(Intent(this, BookingActivity::class.java).apply {
                putExtra("SALON_ID", salonId)
                putExtra("SERVICE_ID", service.id)
                putExtra("SERVICE_NAME", service.name)
                putExtra("SERVICE_PRICE", service.price)
                putExtra("SERVICE_DURATION", service.durationMinutes)
                putExtra("SALON_NAME", tvName.text.toString())
            })
        })

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = serviceAdapter

        lifecycleScope.launch {
            val salon = db.salonDao().getSalonById(salonId)
            val services = db.serviceDao().getServicesBySalon(salonId)
            runOnUiThread {
                salon?.let {
                    tvName.text = it.name
                    tvAddress.text = "📍 ${it.address}"
                    tvRating.text = "⭐ ${it.rating}"
                    tvCategory.text = it.category.replaceFirstChar { c -> c.uppercase() }
                }
                serviceAdapter.submitList(services)
                tvNoServices.visibility = if (services.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }
}