package com.example.glamzy.fragments.customer

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.glamzy.R
import com.example.glamzy.activities.EditProfileActivity
import com.example.glamzy.activities.LoginActivity
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.utilis.SessionManager
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        inflater.inflate(R.layout.fragment_profile, container, false)!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val session = SessionManager(requireContext())
        val userId = session.getUserId()

        loadProfile(view, userId)

        view.findViewById<TextView>(R.id.btnEditProfile).setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        view.findViewById<Button>(R.id.btnLogout).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout") { _, _ ->
                    session.clearSession()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    requireActivity().finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun loadProfile(view: View, userId: Int) {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            val user = db.userDao().getUserById(userId)

            activity?.runOnUiThread {
                user?.let {
                    val initial = it.name.first().uppercase()
                    view.findViewById<TextView>(R.id.tvProfileAvatar).text = initial
                    view.findViewById<TextView>(R.id.tvProfileName).text = it.name
                    view.findViewById<TextView>(R.id.tvProfileEmail).text = it.email
                    view.findViewById<TextView>(R.id.tvProfilePhone).text = it.phone
                    view.findViewById<TextView>(R.id.tvProfileRole).text =
                        if (it.role == "salon_owner") "Salon Owner" else "Customer"
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        view?.let { loadProfile(it, SessionManager(requireContext()).getUserId()) }
    }
}