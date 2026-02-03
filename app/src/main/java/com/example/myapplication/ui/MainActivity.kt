package com.example.myapplication.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.ui.habits.HabitsFragment
import com.example.myapplication.ui.mood.MoodFragment
import com.example.myapplication.ui.profile.ProfileFragment
import com.example.myapplication.ui.settings.SettingsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottom = findViewById<BottomNavigationView>(R.id.bottomNav)

        // Handle all tabs
        bottom.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_habits   -> replaceRoot(HabitsFragment())
                R.id.nav_mood     -> replaceRoot(MoodFragment())
                R.id.nav_settings -> replaceRoot(SettingsFragment())
                R.id.nav_profile  -> replaceRoot(ProfileFragment())
                else              -> false
            }
        }

        // Pick initial tab (default to Habits). SignUp passes "start_destination".
        if (savedInstanceState == null) {
            val startId = intent.getIntExtra("start_destination", R.id.nav_habits)
            bottom.selectedItemId = startId  // triggers listener → opens fragment
        }
    }

    private fun replaceRoot(fragment: Fragment): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment) // FrameLayout in activity_main.xml
            .commit()
        return true
    }
}
