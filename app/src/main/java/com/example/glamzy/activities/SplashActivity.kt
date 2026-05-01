package com.example.glamzy.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.glamzy.MainActivity
import com.example.glamzy.R
import com.example.glamzy.utilis.SessionManager

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val logoContainer = findViewById<LinearLayout>(R.id.logoContainer)
        val animSet = AnimationSet(true).apply {
            addAnimation(AlphaAnimation(0f, 1f).apply { duration = 800 })
            addAnimation(ScaleAnimation(0.8f, 1f, 0.8f, 1f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f).apply { duration = 800 })
            fillAfter = true
        }
        logoContainer?.startAnimation(animSet)

        Handler(Looper.getMainLooper()).postDelayed({
            val session = SessionManager(this)
            val dest = if (session.isLoggedIn()) MainActivity::class.java
            else LoginActivity::class.java
            startActivity(Intent(this, dest))
            finish()
        }, 2500)
    }
}