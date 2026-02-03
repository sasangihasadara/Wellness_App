package com.example.myapplication.ui.habits

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.data.Repository

class HabitDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_habit_detail)

        val habitId = intent.getStringExtra("habitId")
        val repo = Repository.get(this)
        val habit = repo.habits.find { it.id == habitId }

        val tvTitle = findViewById<TextView>(R.id.tvHabitDetailName)
        val tvInfo = findViewById<TextView>(R.id.tvHabitDetailInfo)

        if (habit != null) {
            tvTitle.text = habit.name
            tvInfo.text = "Times per day: ${habit.timesPerDay}\n" +
                    "Progress today: ${(habit.history[repo.todayKey()] ?: 0)}/${habit.timesPerDay}"
        } else {
            tvTitle.text = "Habit not found"
            tvInfo.text = ""
        }
    }
}
