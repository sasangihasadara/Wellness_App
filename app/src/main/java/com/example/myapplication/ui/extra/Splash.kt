package com.example.myapplication.ui.extra

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R

class Splash : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // (Optional) If you set a splash theme, call super then immediately setContentView or skip it.
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash) // reuse your existing layout

        // Wait 2 seconds, then go to Onboarding1Activity
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, Onboarding1::class.java))
            finish() // don’t return to splash on back press
        }, 2000)
    }
}
