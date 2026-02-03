package com.example.myapplication.ui.extra

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R

class Onboarding1 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding1) // uses your XML above

        // Click → go to Onboarding2Activity
        findViewById<Button>(R.id.btnNextBottom).setOnClickListener {
            startActivity(Intent(this, Onboarding2::class.java))
            // no finish() so user can go Back if they want
        }
    }
}
