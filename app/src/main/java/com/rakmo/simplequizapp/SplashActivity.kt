package com.rakmo.simplequizapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AlphaAnimation
import androidx.appcompat.app.AppCompatActivity
import com.rakmo.simplequizapp.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Setup Animation (Fade In)
        val fadeIn = AlphaAnimation(0f, 1f)
        fadeIn.duration = 1500 // 1.5 seconds
        binding.ivLogo.startAnimation(fadeIn)
        binding.tvTitle.startAnimation(fadeIn)

        // 2. Delay for 3 seconds, then move to Main Activity
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, CategoryActivity::class.java)
            startActivity(intent)
            finish() // Destroys Splash so user can't go back to it
        }, 3000)
    }
}