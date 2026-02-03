package com.example.myapplication.ui.mood

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.MoodEntry
import com.example.myapplication.data.Repository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MoodFragment : Fragment() {

    private lateinit var repo: Repository
    private lateinit var adapter: MoodListAdapter

    private lateinit var rvMood: RecyclerView
    private lateinit var tvWeekEmoji: TextView
    private lateinit var btnShare: Button
    private lateinit var emojiViews: List<TextView>
    private lateinit var btnViewGraph: Button

    private val rowTimeFormat = SimpleDateFormat("EEE, dd MMM • HH:mm", Locale.getDefault())
    private val dayKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.fragment_mood, container, false)
        repo = Repository.get(requireContext())

        rvMood = v.findViewById(R.id.rvMood)
        tvWeekEmoji = v.findViewById(R.id.tvWeekEmoji)
        btnShare = v.findViewById(R.id.btnShare)
        btnViewGraph = v.findViewById(R.id.btnViewGraph)

        emojiViews = listOf(
            v.findViewById(R.id.emoji1),
            v.findViewById(R.id.emoji2),
            v.findViewById(R.id.emoji3),
            v.findViewById(R.id.emoji4),
            v.findViewById(R.id.emoji5)
        )

        // UPDATED: adapter now takes repo (not items)
        adapter = MoodListAdapter(repo, rowTimeFormat)
        rvMood.layoutManager = LinearLayoutManager(requireContext())
        rvMood.adapter = adapter

        emojiViews.forEach { tv ->
            tv.setOnClickListener {
                repo.addMood(MoodEntry(emoji = tv.text.toString()))
                adapter.notifyItemInserted(0)
                rvMood.scrollToPosition(0)
                updateWeeklySummary()
            }
        }

        btnShare.setOnClickListener { shareWeeklySummary() }

        // open graph page in the SAME container used by the activity
        btnViewGraph.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MoodGraphFragment())
                .addToBackStack(null)
                .commit()
        }

        updateWeeklySummary()
        return v
    }

    private fun updateWeeklySummary() {
        val last7keys: Set<String> = (0..6)
            .map { offset ->
                Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }.time
            }
            .map { dayKeyFormat.format(it) }
            .toSet()

        val topEmoji = repo.moods
            .asSequence()
            .filter { last7keys.contains(dayKeyFormat.format(Date(it.timestamp))) }
            .groupBy { it.emoji }
            .maxByOrNull { it.value.size }
            ?.key ?: "🙂"

        tvWeekEmoji.text = getString(R.string.this_week_default).replace("🙂", topEmoji)
    }

    private fun shareWeeklySummary() {
        val dayLabel = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
        val grouped = repo.moods
            .take(70)
            .groupBy { dayLabel.format(Date(it.timestamp)) }

        val lines = grouped.entries.joinToString("\n") { (day, list) ->
            val top = list.groupBy { it.emoji }.maxByOrNull { it.value.size }?.key ?: "🙂"
            "$day: $top"
        }

        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Weekly mood summary")
            putExtra(Intent.EXTRA_TEXT, "My week in moods:\n$lines\n— shared from HabitFlow")
        }
        startActivity(Intent.createChooser(send, "Share via"))
    }
}
