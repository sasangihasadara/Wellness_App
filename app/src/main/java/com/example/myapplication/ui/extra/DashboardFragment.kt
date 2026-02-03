package com.example.myapplication.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.ui.habits.HabitsFragment
import com.example.myapplication.ui.mood.MoodFragment
import com.example.myapplication.ui.profile.ProfileFragment
import com.example.myapplication.ui.settings.SettingsFragment

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.activity_dashboard_fragment, container, false)

        v.findViewById<LinearLayout>(R.id.tileHabits).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HabitsFragment())
                .addToBackStack(null)
                .commit()
        }

        v.findViewById<LinearLayout>(R.id.tileMood).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MoodFragment())
                .addToBackStack(null)
                .commit()
        }

        v.findViewById<LinearLayout>(R.id.tileReminder).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SettingsFragment()) // swap to ReminderFragment() later
                .addToBackStack(null)
                .commit()
        }

        v.findViewById<LinearLayout>(R.id.tileProfile).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ProfileFragment())
                .addToBackStack(null)
                .commit()
        }

        return v
    }
}
