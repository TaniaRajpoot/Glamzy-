package com.example.glamzy.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.glamzy.R
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.models.Salon
import com.google.android.gms.location.*
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class SalonMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private lateinit var fusedLocation: FusedLocationProviderClient
    private val LOCATION_REQ = 101
    private val markerSalonMap = HashMap<Marker, Salon>()

    // Pakistan city coordinates for demo
    private val cityCoords = mapOf(
        "lahore"     to LatLng(31.5204, 74.3587),
        "karachi"    to LatLng(24.8607, 67.0011),
        "islamabad"  to LatLng(33.6844, 73.0479),
        "rawalpindi" to LatLng(33.5651, 73.0169),
        "faisalabad" to LatLng(31.4504, 73.1350),
        "peshawar"   to LatLng(34.0151, 71.5249),
        "multan"     to LatLng(30.1575, 71.5249),
        "quetta"     to LatLng(30.1798, 66.9750)
    )

    private var currentSalon: Salon? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_salon_map)

        fusedLocation = LocationServices.getFusedLocationProviderClient(this)

        val mapFrag = supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFrag.getMapAsync(this)

        // Back button
        findViewById<TextView>(R.id.btnBackMap).setOnClickListener { finish() }

        // My location FAB
        findViewById<FloatingActionButton>(R.id.fabMyLocation).setOnClickListener {
            moveToMyLocation()
        }

        // Search bar
        val etSearch = findViewById<EditText>(R.id.etMapSearch)
        findViewById<TextView>(R.id.btnSearch).setOnClickListener {
            performSearch(etSearch.text.toString().trim())
        }
        etSearch.setOnEditorActionListener { v, _, _ ->
            performSearch(v.text.toString().trim()); true
        }

        // View salon button in info panel
        findViewById<Button>(R.id.btnViewSalon).setOnClickListener {
            currentSalon?.let { salon ->
                startActivity(Intent(this, SalonDetailActivity::class.java)
                    .putExtra("SALON_ID", salon.id))
            }
        }

        // Build category filter chips
        setupCategoryChips()
    }

    private fun setupCategoryChips() {
        val container = findViewById<LinearLayout>(R.id.llCategoryChips)
        val categories = listOf("All", "Hair", "Nails", "Spa", "Massage", "Makeup", "Skincare")

        categories.forEach { cat ->
            val chip = TextView(this).apply {
                text = cat
                textSize = 12f
                setTextColor(if (cat == "All") Color.WHITE else Color.parseColor("#6A0DAD"))
                background = if (cat == "All")
                    ContextCompat.getDrawable(this@SalonMapActivity, R.drawable.badge_purple)
                else
                    ContextCompat.getDrawable(this@SalonMapActivity, R.drawable.badge_white)
                setPadding(24, 12, 24, 12)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 8, 0) }
            }
            chip.setOnClickListener {
                // Reset all chips
                for (i in 0 until container.childCount) {
                    val c = container.getChildAt(i) as TextView
                    c.setTextColor(Color.parseColor("#6A0DAD"))
                    c.background = ContextCompat.getDrawable(this@SalonMapActivity, R.drawable.badge_white)
                }
                // Highlight selected
                chip.setTextColor(Color.WHITE)
                chip.background = ContextCompat.getDrawable(this@SalonMapActivity, R.drawable.badge_purple)

                // Filter salons
                if (cat == "All") loadSalonMarkers()
                else filterByCategory(cat.lowercase())
            }
            container.addView(chip)
        }
    }

    override fun onMapReady(gMap: GoogleMap) {
        map = gMap
        map.uiSettings.apply {
            isZoomControlsEnabled     = true
            isCompassEnabled          = true
            isMyLocationButtonEnabled = false
        }

        // Center on Pakistan
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(30.37, 69.34), 5f))

        requestLocationPermission()
        loadSalonMarkers()

        // Marker click — show info panel
        map.setOnMarkerClickListener { marker ->
            markerSalonMap[marker]?.let { salon ->
                currentSalon = salon
                showInfoPanel(salon)
            }
            false
        }

        // Map click — hide info panel
        map.setOnMapClickListener {
            hideInfoPanel()
        }
    }

    private fun loadSalonMarkers(filter: String? = null) {
        lifecycleScope.launch {
            val db     = AppDatabase.getDatabase(this@SalonMapActivity)
            val salons = if (filter != null) db.salonDao().getSalonsByCategory(filter)
                         else db.salonDao().getAllSalons()
            runOnUiThread { plotMarkers(salons) }
        }
    }

    private fun filterByCategory(category: String) = loadSalonMarkers(category)

    private fun performSearch(query: String) {
        if (query.isEmpty()) { loadSalonMarkers(); return }

        lifecycleScope.launch {
            val db     = AppDatabase.getDatabase(this@SalonMapActivity)
            val salons = db.salonDao().searchSalons(query)

            runOnUiThread {
                if (salons.isEmpty()) {
                    Toast.makeText(this@SalonMapActivity,
                        "No salons found for \"$query\"", Toast.LENGTH_SHORT).show()
                } else {
                    plotMarkers(salons)
                    // Try to navigate to the city if searched
                    val cityKey = query.lowercase()
                    cityCoords[cityKey]?.let { coords ->
                        map.animateCamera(CameraUpdateFactory.newLatLngZoom(coords, 12f))
                    }
                }
            }
        }
    }

    private fun plotMarkers(salons: List<Salon>) {
        map.clear()
        markerSalonMap.clear()

        salons.forEachIndexed { index, salon ->
            val position = if (salon.latitude != 0.0 && salon.longitude != 0.0) {
                // Use real coordinates if available
                LatLng(salon.latitude, salon.longitude)
            } else {
                // Fallback: place near the salon's city
                val cityKey  = salon.city.lowercase()
                val baseCoord = cityCoords[cityKey]
                    ?: cityCoords.values.elementAt(index % cityCoords.size)
                LatLng(
                    baseCoord.latitude  + (index * 0.005),
                    baseCoord.longitude + (index * 0.005)
                )
            }

            val marker = map.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(salon.name)
                    .snippet("${salon.address} · ⭐ ${salon.rating}")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET))
            )
            if (marker != null) markerSalonMap[marker] = salon
        }

        // Zoom to first result
        if (salons.isNotEmpty()) {
            val first = salons.first()
            val target = cityCoords[first.city.lowercase()] ?: LatLng(31.5204, 74.3587)
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 11f))
        }
    }

    private fun showInfoPanel(salon: Salon) {
        val panel = findViewById<View>(R.id.cardSalonInfo)
        panel.visibility = View.VISIBLE
        panel.animate().translationY(0f).alpha(1f).setDuration(200).start()
        findViewById<TextView>(R.id.tvInfoSalonName).text  = salon.name
        findViewById<TextView>(R.id.tvInfoAddress).text    = "📍 ${salon.address}, ${salon.city}"
        findViewById<TextView>(R.id.tvInfoRating).text     =
            "⭐ ${salon.rating} · ${salon.category.replaceFirstChar { it.uppercase() }}"
    }

    private fun hideInfoPanel() {
        currentSalon = null
        val panel = findViewById<View>(R.id.cardSalonInfo)
        panel.animate().translationY(100f).alpha(0f).setDuration(150).withEndAction {
            panel.visibility = View.GONE
        }.start()
    }

    private fun requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        } else {
            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_REQ)
        }
    }

    private fun enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) return
        map.isMyLocationEnabled = true
        moveToMyLocation()
    }

    private fun moveToMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show()
            return
        }
        fusedLocation.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    LatLng(loc.latitude, loc.longitude), 14f))
            } else {
                Toast.makeText(this, "Could not get location. Showing Lahore.", Toast.LENGTH_SHORT).show()
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    LatLng(31.5204, 74.3587), 12f))
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_REQ && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation()
        }
    }
}