package com.example.myapplication.ui.extra

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
//import com.example.myapplication.ui.main.TabsActivity // if you want to go to home after sign out (optional)

class Profile : AppCompatActivity() {  // keep same class name if you like; it's an Activity now

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_fragment) // uses the XML you pasted

        val etName  = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etPlace = findViewById<EditText>(R.id.etPlace)

        // Load saved profile
        val sp = getSharedPreferences("habitflow_prefs", MODE_PRIVATE)
        etName .setText(sp.getString("profile_name",  "Guest User"))
        etEmail.setText(sp.getString("profile_email", "guest@habitflow.app"))
        etPhone.setText(sp.getString("profile_phone", ""))
        etPlace.setText(sp.getString("profile_place", ""))

        // Save
        findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
            sp.edit()
                .putString("profile_name",  etName.text.toString())
                .putString("profile_email", etEmail.text.toString())
                .putString("profile_phone", etPhone.text.toString())
                .putString("profile_place", etPlace.text.toString())
                .apply()
            Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show()
        }

        // Change password → open ChangePassword Activity
        findViewById<Button>(R.id.btnChangePassword).setOnClickListener {
            startActivity(Intent(this, ChangePassword::class.java))
        }

        // Sign out (demo) → go to GetStartedActivity (or LoginActivity)
        findViewById<Button>(R.id.btnSignOut).setOnClickListener {
            Toast.makeText(this, "Signed out (demo)", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, GetStarted::class.java))
            finishAffinity() // clear back stack so user can’t return to Profile with Back
        }
    }
}
