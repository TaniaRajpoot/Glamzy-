package com.example.glamzy

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.glamzy.fragments.customer.*
import com.example.glamzy.fragments.owner.*
import com.example.glamzy.utilis.NotificationHelper
import com.example.glamzy.utilis.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        NotificationHelper.createChannels(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val session = SessionManager(this)
        val role = session.getUserRole()
        bottomNav = findViewById(R.id.bottomNav)

        if (role == "salon_owner") {
            bottomNav.inflateMenu(R.menu.bottom_nav_owner)
            loadFragment(DashboardFragment(), false)
            bottomNav.setOnItemSelectedListener {
                when (it.itemId) {
                    R.id.nav_dashboard -> loadFragment(DashboardFragment(), false)
                    R.id.nav_services  -> loadFragment(ManageServicesFragment(), false)
                    R.id.nav_bookings  -> loadFragment(MyBookingsFragment(), false)
                    R.id.nav_profile   -> loadFragment(ProfileFragment(), false)
                }
                true
            }
        } else {
            bottomNav.inflateMenu(R.menu.bottom_nav_customer)
            loadFragment(HomeFragment(), false)
            bottomNav.setOnItemSelectedListener {
                when (it.itemId) {
                    R.id.nav_home     -> loadFragment(HomeFragment(), false)
                    R.id.nav_explore  -> loadFragment(ExploreFragment(), false)
                    R.id.nav_bookings -> loadFragment(MyBookingsFragment(), false)
                    R.id.nav_profile  -> loadFragment(ProfileFragment(), false)
                }
                true
            }
        }

        // Handle back press — show exit dialog on home fragment
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val count = supportFragmentManager.backStackEntryCount
                if (count == 0) {
                    // At root — ask to exit
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Exit Glamzy?")
                        .setMessage("Are you sure you want to exit?")
                        .setPositiveButton("Exit") { _, _ -> finish() }
                        .setNegativeButton("Stay", null)
                        .show()
                } else {
                    supportFragmentManager.popBackStack()
                }
            }
        })
    }

    fun loadFragment(fragment: Fragment, addToBack: Boolean = true) {
        val tx = supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
        if (addToBack) tx.addToBackStack(null)
        tx.commit()
    }
}