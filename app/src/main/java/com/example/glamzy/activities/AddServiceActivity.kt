package com.example.glamzy.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.glamzy.R
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.models.Service
import kotlinx.coroutines.launch

class AddServiceActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private var isEditMode = false
    private var serviceId = -1

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedImageUri = it
            try {
                // Take persistable permission to access the image after reboot
                contentResolver.takePersistableUriPermission(
                    it, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {}
            findViewById<ImageView>(R.id.ivServicePreview).setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_service)

        val salonId = intent.getIntExtra("SALON_ID", -1)
        serviceId = intent.getIntExtra("SERVICE_ID", -1)
        isEditMode = serviceId != -1

        if (salonId == -1 && !isEditMode) { finish(); return }

        val tvTitle = findViewById<TextView>(R.id.tvAddServiceTitle)
        val etName     = findViewById<EditText>(R.id.etServiceName)
        val etDesc     = findViewById<EditText>(R.id.etServiceDescription)
        val etPrice    = findViewById<EditText>(R.id.etServicePrice)
        val etDur      = findViewById<EditText>(R.id.etServiceDuration)
        val spinner    = findViewById<Spinner>(R.id.spinnerServiceCategory)
        val btnSave    = findViewById<Button>(R.id.btnSaveService)
        val ivPreview  = findViewById<ImageView>(R.id.ivServicePreview)
        val btnPick    = findViewById<View>(R.id.btnPickImage)

        findViewById<TextView>(R.id.btnBackAdd).setOnClickListener { finish() }

        // Category spinner
        val categories = listOf("Hair", "Nails", "Spa", "Massage", "Makeup", "Skincare", "Other")
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        if (isEditMode) {
            tvTitle.text = "Edit Service"
            btnSave.text = "Update Service"
            loadServiceData(serviceId, etName, etDesc, etPrice, etDur, spinner, ivPreview, categories)
        }

        btnPick.setOnClickListener {
            pickImage.launch("image/*")
        }

        btnSave.setOnClickListener {
            val name     = etName.text.toString().trim()
            val desc     = etDesc.text.toString().trim()
            val priceStr = etPrice.text.toString().trim()
            val durStr   = etDur.text.toString().trim()
            val category = spinner.selectedItem.toString().lowercase()

            if (name.isEmpty())     { toast("Service name required"); return@setOnClickListener }
            if (priceStr.isEmpty()) { toast("Price required"); return@setOnClickListener }
            if (durStr.isEmpty())   { toast("Duration required"); return@setOnClickListener }

            lifecycleScope.launch {
                val db = AppDatabase.getDatabase(this@AddServiceActivity)
                if (isEditMode) {
                    val existing = db.serviceDao().getServiceById(serviceId)
                    existing?.let {
                        val updated = it.copy(
                            name = name,
                            description = desc,
                            price = priceStr.toDouble(),
                            durationMinutes = durStr.toInt(),
                            category = category,
                            imageUri = selectedImageUri?.toString() ?: it.imageUri
                        )
                        db.serviceDao().updateService(updated)
                    }
                } else {
                    val service = Service(
                        salonId          = salonId,
                        name             = name,
                        description      = desc,
                        price            = priceStr.toDouble(),
                        durationMinutes  = durStr.toInt(),
                        category         = category,
                        imageUri         = selectedImageUri?.toString() ?: ""
                    )
                    db.serviceDao().insertService(service)
                }
                runOnUiThread {
                    toast(if (isEditMode) "Service updated! ✅" else "Service added! ✅")
                    finish()
                }
            }
        }
    }

    private fun loadServiceData(
        id: Int, etName: EditText, etDesc: EditText, etPrice: EditText, 
        etDur: EditText, spinner: Spinner, ivPreview: ImageView, categories: List<String>
    ) {
        lifecycleScope.launch {
            val svc = AppDatabase.getDatabase(this@AddServiceActivity).serviceDao().getServiceById(id)
            runOnUiThread {
                svc?.let {
                    etName.setText(it.name)
                    etDesc.setText(it.description)
                    etPrice.setText(it.price.toString())
                    etDur.setText(it.durationMinutes.toString())
                    val catIndex = categories.indexOfFirst { c -> c.lowercase() == it.category }
                    if (catIndex != -1) spinner.setSelection(catIndex)
                    
                    if (it.imageUri.isNotEmpty()) {
                        try {
                            ivPreview.setImageURI(Uri.parse(it.imageUri))
                        } catch (e: Exception) {
                            ivPreview.setImageResource(R.drawable.ic_service_placeholder)
                        }
                    }
                }
            }
        }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
