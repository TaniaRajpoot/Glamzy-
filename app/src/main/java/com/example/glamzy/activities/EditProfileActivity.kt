package com.example.glamzy.activities

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.glamzy.R
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.utilis.SessionManager
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val session = SessionManager(this)
        val userId = session.getUserId()
        val db = AppDatabase.getDatabase(this)

        val etName = findViewById<EditText>(R.id.etEditName)
        val etPhone = findViewById<EditText>(R.id.etEditPhone)
        val btnSave = findViewById<Button>(R.id.btnSaveProfile)
        val btnBack = findViewById<TextView>(R.id.btnBackEditProfile)

        btnBack.setOnClickListener { finish() }

        lifecycleScope.launch {
            val user = db.userDao().getUserById(userId)
            runOnUiThread {
                user?.let {
                    etName.setText(it.name)
                    etPhone.setText(it.phone)
                }
            }
        }

        btnSave.setOnClickListener {
            val newName = etName.text.toString().trim()
            val newPhone = etPhone.text.toString().trim()

            if (newName.isEmpty() || newPhone.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = db.userDao().getUserById(userId)
                user?.let {
                    val updatedUser = it.copy(name = newName, phone = newPhone)
                    db.userDao().updateUser(updatedUser)
                    // Update session name if it changed
                    session.saveSession(updatedUser.id, updatedUser.name, updatedUser.role)
                    runOnUiThread {
                        Toast.makeText(this@EditProfileActivity, "Profile updated! ✅", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }
        }
    }
}