package com.example.myapplication.ui.extra

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R

class Onboarding2 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding2) // must match file name

        // ✅ Match the XML id
        findViewById<Button>(R.id.btnNextBottom).setOnClickListener {
            startActivity(Intent(this, Onboarding3::class.java))
            // no finish(), so Back returns to Onboarding2
        }
    }
}
