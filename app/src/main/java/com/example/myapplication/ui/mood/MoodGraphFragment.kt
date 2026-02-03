package com.example.myapplication.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.data.Repository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodGraphFragment : Fragment() {

    private val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dayShort = SimpleDateFormat("E", Locale.getDefault()) // Mon, Tue...

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.activity_mood_graph_fragment, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val repo = Repository.get(requireContext())

        // Map your emojis to scores (tweak to match your set)
        val emojiToScore = mapOf("😢" to 1f, "😡" to 2f, "😐" to 3f, "😊" to 4f, "😴" to 5f)

        // Build last-7 days list (oldest..newest)
        val millisPerDay = 24L * 60L * 60L * 1000L
        val last7Dates = (6 downTo 0).map { offset ->
            Date(System.currentTimeMillis() - offset * millisPerDay)
        }

        val dayKeys = last7Dates.map { dayKey.format(it) }
        val labels  = last7Dates.map { dayShort.format(it).take(3) }  // "Mon","Tue",...

        val scores = dayKeys.map { key ->
            val dayItems = repo.moods.filter { dayKey.format(Date(it.timestamp)) == key }
            val topEmoji = dayItems.groupBy { it.emoji }.maxByOrNull { it.value.size }?.key
            emojiToScore[topEmoji] ?: 3f
        }

        val spark = view.findViewById<CreativeSparklineView>(R.id.sparkline)
        spark.setData(scores, labels)
    }
}
