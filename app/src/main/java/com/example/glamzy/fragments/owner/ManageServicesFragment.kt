package com.example.glamzy.fragments.owner

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.glamzy.R
import com.example.glamzy.activities.AddServiceActivity
import com.example.glamzy.adapters.ServiceAdapter
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.utils.SessionManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class ManageServicesFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        inflater.inflate(R.layout.fragment_manage_services, container, false)!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val session = SessionManager(requireContext())
        val tvNoSalon = view.findViewById<TextView>(R.id.tvNoSalonWarning)
        val tvNoServices = view.findViewById<TextView>(R.id.tvNoServicesYet)
        val rv = view.findViewById<RecyclerView>(R.id.rvManageServices)
        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddService)

        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            val salon = db.salonDao().getSalonByOwner(session.getUserId())

            activity?.runOnUiThread {
                if (salon == null) {
                    tvNoSalon.visibility = View.VISIBLE
                    fab.hide()
                    return@runOnUiThread
                }

                fab.show()
                fab.setOnClickListener {
                    startActivity(Intent(requireContext(), AddServiceActivity::class.java).apply {
                        putExtra("SALON_ID", salon.id)
                    })
                }

                lifecycleScope.launch {
                    val services = db.serviceDao().getServicesBySalon(salon.id)
                    activity?.runOnUiThread {
                        tvNoServices.visibility = if (services.isEmpty()) View.VISIBLE else View.GONE
                        val adapter = ServiceAdapter(
                            isOwnerView = true,
                            onEditClick = { service ->
                                startActivity(Intent(requireContext(), AddServiceActivity::class.java).apply {
                                    putExtra("SALON_ID", salon.id)
                                    putExtra("SERVICE_ID", service.id)
                                })
                            },
                            onDeleteClick = { service ->
                                lifecycleScope.launch {
                                    db.serviceDao().deleteService(service)
                                    onViewCreated(view, null)
                                }
                            }
                        )
                        rv.layoutManager = LinearLayoutManager(requireContext())
                        rv.adapter = adapter
                        adapter.submitList(services)
                    }
                }
            }
        }
    }

    override fun onResume() { super.onResume(); view?.let { onViewCreated(it, null) } }
}