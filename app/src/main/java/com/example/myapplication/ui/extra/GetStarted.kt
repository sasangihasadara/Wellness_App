package com.example.myapplication.ui.extra

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R

class GetStarted : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Reuse the same layout you already have
        setContentView(R.layout.activity_get_started)

        // "Get Started" → go to Login screen
        findViewById<Button>(R.id.btnGetStarted)?.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
            // finish() // uncomment if you don't want to come back here with Back
        }

        // If your XML also has a Skip button (e.g., @+id/btnSkip), wire it like this:
        // findViewById<Button>(R.id.btnSkip)?.setOnClickListener {
        //     startActivity(Intent(this, com.example.myapplication.ui.main.TabsActivity::class.java))
        //     finish()
        // }
    }
}
