package com.example.glamzy.activities

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.adapters.DateAdapter
import com.example.glamzy.adapters.TimeSlotAdapter
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.models.Booking
import com.example.glamzy.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*


class BookingActivity : AppCompatActivity() {

    private var selectedDate = ""
    private var selectedTime = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking)

        val salonId     = intent.getIntExtra("SALON_ID", -1)
        val serviceId   = intent.getIntExtra("SERVICE_ID", -1)
        val serviceName = intent.getStringExtra("SERVICE_NAME") ?: ""
        val price       = intent.getDoubleExtra("SERVICE_PRICE", 0.0)
        val duration    = intent.getIntExtra("SERVICE_DURATION", 30)
        val salonName   = intent.getStringExtra("SALON_NAME") ?: ""

        findViewById<TextView>(R.id.btnBackBooking).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvServiceName).text = serviceName
        findViewById<TextView>(R.id.tvSalonName).text = salonName
        findViewById<TextView>(R.id.tvPrice).text = "Rs. ${price.toInt()}"
        findViewById<TextView>(R.id.tvDuration).text = "⏱ $duration min"

        // Dates
        val dates = generateDates()
        selectedDate = dates.firstOrNull() ?: ""

        val dateAdapter = DateAdapter { selectedDate = it }
        findViewById<RecyclerView>(R.id.rvDates).apply {
            layoutManager = LinearLayoutManager(this@BookingActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = dateAdapter
        }
        dateAdapter.submitList(dates)

        // Time slots
        val timeAdapter = TimeSlotAdapter { selectedTime = it }
        findViewById<RecyclerView>(R.id.rvTimeSlots).apply {
            layoutManager = GridLayoutManager(this@BookingActivity, 3)
            adapter = timeAdapter
        }
        timeAdapter.submitList(generateTimeSlots())

        // Confirm
        val session = SessionManager(this)
        findViewById<Button>(R.id.btnConfirm).setOnClickListener {
            if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Select a date", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            if (selectedTime.isEmpty()) {
                Toast.makeText(this, "Select a time slot", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            val booking = Booking(
                customerId = session.getUserId(), salonId = salonId, serviceId = serviceId,
                salonName = salonName, serviceName = serviceName, servicePrice = price,
                date = selectedDate, time = selectedTime
            )
            lifecycleScope.launch {
                AppDatabase.getDatabase(this@BookingActivity).bookingDao().insertBooking(booking)
                runOnUiThread {
                    Toast.makeText(this@BookingActivity, "Booking confirmed! 🎉", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }
    }

    private fun generateDates(): List<String> {
        val sdf = SimpleDateFormat("dd MMM, EEE", Locale.getDefault())
        val cal = Calendar.getInstance()
        return (0 until 14).map { sdf.format(cal.time).also { cal.add(Calendar.DAY_OF_MONTH, 1) } }
    }

    private fun generateTimeSlots(): List<String> {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val cal = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0) }
        val slots = mutableListOf<String>()
        while (cal.get(Calendar.HOUR_OF_DAY) < 20) {
            slots.add(sdf.format(cal.time))
            cal.add(Calendar.MINUTE, 30)
        }
        return slots
    }
}