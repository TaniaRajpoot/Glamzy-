package com.example.glamzy.activities

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.glamzy.R
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.models.User
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnSignup: Button
    private lateinit var tvLogin: TextView
    private lateinit var rbCustomer: RadioButton
    private lateinit var rbSalon: RadioButton
    private lateinit var rgRole: RadioGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnSignup = findViewById(R.id.btnSignup)
        tvLogin = findViewById(R.id.tvLogin)
        rbCustomer = findViewById(R.id.rbCustomer)
        rbSalon = findViewById(R.id.rbSalon)
        rgRole = findViewById(R.id.rgRole)

        // Update radio text colors when selection changes
        updateRadioColors()
        rgRole.setOnCheckedChangeListener { _, _ -> updateRadioColors() }

        btnSignup.setOnClickListener { validateAndSignup() }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    /** Make selected radio white text, unselected purple text */
    private fun updateRadioColors() {
        val selectedColor = android.graphics.Color.WHITE
        val unselectedColor = android.graphics.Color.parseColor("#6A0DAD")

        if (rbCustomer.isChecked) {
            rbCustomer.setTextColor(selectedColor)
            rbSalon.setTextColor(unselectedColor)
        } else {
            rbSalon.setTextColor(selectedColor)
            rbCustomer.setTextColor(unselectedColor)
        }
    }

    private fun validateAndSignup() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPass = etConfirmPassword.text.toString().trim()
        val role = if (rbSalon.isChecked) "salon_owner" else "customer"

        if (name.isEmpty()) { etName.error = "Name is required"; return }
        if (email.isEmpty()) { etEmail.error = "Email is required"; return }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter a valid email"; return
        }
        if (phone.isEmpty()) { etPhone.error = "Phone is required"; return }
        if (phone.length < 10) { etPhone.error = "Enter a valid phone number"; return }
        if (password.length < 6) { etPassword.error = "Minimum 6 characters"; return }
        if (password != confirmPass) { etConfirmPassword.error = "Passwords do not match"; return }

        val db = AppDatabase.getDatabase(this)

        lifecycleScope.launch {
            val existingUser = db.userDao().getUserByEmail(email)
            if (existingUser != null) {
                runOnUiThread { etEmail.error = "Email already registered" }
                return@launch
            }

            val newUser = User(
                name = name,
                email = email,
                phone = phone,
                password = password,
                role = role
            )
            db.userDao().insertUser(newUser)

            runOnUiThread {
                Toast.makeText(
                    this@SignupActivity,
                    "Account created! Please login 🎉",
                    Toast.LENGTH_SHORT
                ).show()
                startActivity(Intent(this@SignupActivity, LoginActivity::class.java))
                finish()
            }
        }
    }
}