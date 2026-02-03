package com.example.myapplication.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class PrefsStore(ctx: Context) {
    private val sp: SharedPreferences =
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // -------- Habits --------
    fun saveHabits(list: List<Habit>) {
        val arr = JSONArray()
        list.forEach { h -> arr.put(habitToJson(h)) }
        sp.edit().putString(KEY_HABITS_JSON, arr.toString()).apply()
    }

    fun loadHabits(): MutableList<Habit> {
        val json = sp.getString(KEY_HABITS_JSON, "[]") ?: "[]"
        val out = mutableListOf<Habit>()
        val arr = JSONArray(json)
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            jsonToHabit(obj)?.let { out.add(it) }
        }
        return out
    }

    // -------- Moods --------
    fun saveMoods(list: List<MoodEntry>) {
        val arr = JSONArray()
        list.forEach { m -> arr.put(moodToJson(m)) }
        sp.edit().putString(KEY_MOODS_JSON, arr.toString()).apply()
    }

    fun loadMoods(): MutableList<MoodEntry> {
        val json = sp.getString(KEY_MOODS_JSON, "[]") ?: "[]"
        val out = mutableListOf<MoodEntry>()
        val arr = JSONArray(json)
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            jsonToMood(obj)?.let { out.add(it) }
        }
        return out
    }

    // -------- Settings (hydration) --------
    fun setReminderEnabled(enabled: Boolean) =
        sp.edit().putBoolean(KEY_REMINDER_ENABLED, enabled).apply()

    fun isReminderEnabled(): Boolean =
        sp.getBoolean(KEY_REMINDER_ENABLED, false)

    fun setReminderIntervalMinutes(min: Int) =
        sp.edit().putInt(KEY_REMINDER_INTERVAL_MIN, min).apply()

    fun getReminderIntervalMinutes(): Int =
        sp.getInt(KEY_REMINDER_INTERVAL_MIN, DEFAULT_INTERVAL_MINUTES)

    // -------- JSON helpers --------
    private fun habitToJson(h: Habit) = JSONObject().apply {
        put("id", h.id)
        put("name", h.name)
        put("timesPerDay", h.timesPerDay)
        val hist = JSONObject()
        h.history.forEach { (k, v) -> hist.put(k, v) }
        put("history", hist)
    }

    private fun jsonToHabit(obj: JSONObject): Habit? {
        val id = obj.optString("id", null) ?: return null
        val name = obj.optString("name", "")
        val times = obj.optInt("timesPerDay", 1)
        val history = mutableMapOf<String, Int>()
        obj.optJSONObject("history")?.let { hist ->
            val it = hist.keys()
            while (it.hasNext()) {
                val k = it.next()
                history[k] = hist.optInt(k, 0)
            }
        }
        return Habit(id = id, name = name, timesPerDay = times, history = history)
    }

    private fun moodToJson(m: MoodEntry) = JSONObject().apply {
        put("timestamp", m.timestamp)
        put("emoji", m.emoji)
        put("note", m.note)
    }

    private fun jsonToMood(obj: JSONObject): MoodEntry? {
        if (!obj.has("timestamp") || !obj.has("emoji")) return null
        return MoodEntry(
            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
            emoji = obj.optString("emoji", "🙂"),
            note = obj.optString("note", "")
        )
    }

    companion object {
        private const val PREFS_NAME = "habitflow_prefs"
        private const val KEY_HABITS_JSON = "habits_json"
        private const val KEY_MOODS_JSON = "moods_json"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_INTERVAL_MIN = "reminder_interval"
        private const val DEFAULT_INTERVAL_MINUTES = 60
    }
}
