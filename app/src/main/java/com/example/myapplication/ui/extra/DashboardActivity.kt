package com.example.myapplication.ui.home

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.ui.habits.HabitsFragment
import com.example.myapplication.ui.mood.MoodFragment
import com.example.myapplication.ui.profile.ProfileFragment
import com.example.myapplication.ui.settings.SettingsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val bottom = findViewById<BottomNavigationView>(R.id.bottomNav)

        bottom.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home     -> replaceRoot(DashboardFragment())
                R.id.nav_habits   -> replaceRoot(HabitsFragment())
                R.id.nav_mood     -> replaceRoot(MoodFragment())
                R.id.nav_settings -> replaceRoot(SettingsFragment())
                R.id.nav_profile  -> replaceRoot(ProfileFragment())
                else              -> false
            }
        }

        if (savedInstanceState == null) {
            bottom.selectedItemId = R.id.nav_home   // show Dashboard on first load
        }
    }

    private fun replaceRoot(fragment: Fragment): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
        return true
    }
}
