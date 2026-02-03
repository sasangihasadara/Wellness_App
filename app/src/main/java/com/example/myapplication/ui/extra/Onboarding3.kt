package com.example.myapplication.ui.extra

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R

class Onboarding3 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding3) // must match file name

        // ✅ Match the XML id
        findViewById<Button>(R.id.btnNext).setOnClickListener {
            startActivity(Intent(this, GetStarted::class.java))
            // no finish(), so Back returns to Onboarding2
        }
    }
}
