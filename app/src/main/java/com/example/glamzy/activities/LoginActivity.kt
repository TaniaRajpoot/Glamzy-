package com.example.glamzy.activities

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.glamzy.MainActivity
import com.example.glamzy.R
import com.example.glamzy.database.AppDatabase
import com.example.glamzy.utilis.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvSignup: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvSignup = findViewById(R.id.tvSignup)

        btnLogin.setOnClickListener { validateAndLogin() }
        tvSignup.setOnClickListener { startActivity(Intent(this, SignupActivity::class.java)) }
        tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Password reset coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateAndLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty()) { etEmail.error = "Email is required"; return }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter a valid email"; return
        }
        if (password.isEmpty()) { etPassword.error = "Password is required"; return }
        if (password.length < 6) { etPassword.error = "Min 6 characters"; return }

        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@LoginActivity)
            val user = db.userDao().loginUser(email, password)
            runOnUiThread {
                if (user != null) {
                    // Save session
                    SessionManager(this@LoginActivity).saveSession(user.id, user.name, user.role)
                    Toast.makeText(this@LoginActivity, "Welcome, ${user.name}! 👋", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, "Invalid email or password", Toast.LENGTH_SHORT).show()
                    etPassword.error = "Incorrect credentials"
                }
            }
        }
    }
}