package com.example.myapplication.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Repository private constructor(ctx: Context) {
    private val prefs = PrefsStore(ctx.applicationContext)

    var habits: MutableList<Habit> = prefs.loadHabits()
        private set
    var moods: MutableList<MoodEntry> = prefs.loadMoods()
        private set

    private val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    fun todayKey(): String = df.format(Date())

    // --- Habits ---
    fun addHabit(h: Habit) {
        habits.add(h)
        persistHabits()
    }

    fun updateHabit(h: Habit) {
        // If you have fields to update on an existing habit, do them before persisting.
        persistHabits()
    }

    /** Delete by object (no Habit.id required). */
    fun deleteHabit(h: Habit) {
        habits.remove(h)
        persistHabits()
    }

    fun incrementHabitToday(h: Habit, delta: Int) {
        val k = todayKey()
        val cur = h.history[k] ?: 0
        val next = (cur + delta).coerceIn(0, h.timesPerDay)
        h.history[k] = next
        persistHabits()
    }

    fun dayProgressPercent(): Int {
        val key = todayKey()
        var done = 0f
        var total = 0f
        for (h in habits) {
            total += h.timesPerDay
            done += (h.history[key] ?: 0)
        }
        return if (total == 0f) 0 else ((done / total) * 100).toInt()
    }

    private fun persistHabits() = prefs.saveHabits(habits)

    // --- Moods ---
    fun addMood(m: MoodEntry) {
        moods.add(0, m)
        persistMoods()
    }

    /** Update mood identified by its timestamp (since MoodEntry has no id). */
    fun updateMood(timestampKey: Long, newEmoji: String) {
        val idx = moods.indexOfFirst { it.timestamp == timestampKey }
        if (idx >= 0) {
            val old = moods[idx]
            moods[idx] = old.copy(emoji = newEmoji)
            persistMoods()
        }
    }

    /** Delete mood identified by its timestamp. */
    fun deleteMood(timestampKey: Long) {
        val removed = moods.removeAll { it.timestamp == timestampKey }
        if (removed) persistMoods()
    }

    private fun persistMoods() = prefs.saveMoods(moods)

    // --- Hydration settings ---
    fun saveReminder(enabled: Boolean, minutes: Int) {
        prefs.setReminderEnabled(enabled)
        prefs.setReminderIntervalMinutes(minutes)
    }
    fun reminderEnabled() = prefs.isReminderEnabled()
    fun reminderIntervalMinutes() = prefs.getReminderIntervalMinutes()

    companion object {
        @Volatile private var INSTANCE: Repository? = null
        fun get(ctx: Context): Repository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Repository(ctx).also { INSTANCE = it }
            }
    }
}
