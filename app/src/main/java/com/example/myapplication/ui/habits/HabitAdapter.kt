package com.example.myapplication.ui.habits

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.Habit
import java.text.SimpleDateFormat
import java.util.*

class HabitAdapter(
    private val items: MutableList<Habit>,
    private val onPlus: (Habit) -> Unit,
    private val onMinus: (Habit) -> Unit,
    private val onEdit: (Habit) -> Unit,
    private val onDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.VH>() {

    private val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private fun todayKey(): String = dayFmt.format(Date())

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvName: TextView = v.findViewById(R.id.tvName)
        val tvCount: TextView = v.findViewById(R.id.tvCount)
        val circleProgress: ProgressBar = v.findViewById(R.id.circleProgress)
        val tvPercent: TextView = v.findViewById(R.id.tvPercent)
        val btnPlus: Button = v.findViewById(R.id.btnPlus)
        val btnMinus: Button = v.findViewById(R.id.btnMinus)
        val btnEdit: Button = v.findViewById(R.id.btnEdit)
        val btnDelete: Button = v.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val item = items[position]
        val key = todayKey()
        val done = item.history[key] ?: 0
        val total = item.timesPerDay.coerceAtLeast(1)

        h.tvName.text = item.name
        h.tvCount.text = "$done/$total"

        // Update circular progress
        val percent = (done * 100 / total)
        h.circleProgress.progress = percent
        h.tvPercent.text = "$percent%"

        // Button listeners
        h.btnPlus.setOnClickListener { onPlus(item) }
        h.btnMinus.setOnClickListener { onMinus(item) }
        h.btnEdit.setOnClickListener { onEdit(item) }
        h.btnDelete.setOnClickListener { onDelete(item) }

        // Optional: navigate to detail activity
        h.itemView.setOnClickListener {
            val ctx = h.itemView.context
            val intent = Intent(ctx, HabitDetailActivity::class.java)
            intent.putExtra("habitId", item.id)
            ctx.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = items.size
}
