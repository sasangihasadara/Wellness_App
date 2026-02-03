package com.example.myapplication.ui.mood

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.MoodEntry
import com.example.myapplication.data.Repository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodListAdapter(
    private val repo: Repository,
    private val timeFormat: SimpleDateFormat = SimpleDateFormat("EEE, dd MMM • HH:mm", Locale.getDefault())
) : RecyclerView.Adapter<MoodListAdapter.VH>() {

    // always reflect current repo list
    private val items: MutableList<MoodEntry> get() = repo.moods

    private val emojiChoices = arrayOf("😊","😐","😢","😡","😴","🙂","😁","🥲")

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvEmoji: TextView = v.findViewById(R.id.tvMoodEmoji)
        val tvNote: TextView  = v.findViewById(R.id.tvMoodNote)
        val tvTime: TextView  = v.findViewById(R.id.tvMoodTime)
        val ibEdit: ImageButton   = v.findViewById(R.id.ibEdit)
        val ibDelete: ImageButton = v.findViewById(R.id.ibDelete)

        fun bind(item: MoodEntry) {
            tvEmoji.text = item.emoji
            tvNote.text  = if (item.note.isBlank()) "Mood" else item.note
            tvTime.text  = timeFormat.format(Date(item.timestamp))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_mood, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val entry = items[position]
        h.bind(entry)

        // EDIT icon → emoji picker (allowed any day)
        h.ibEdit.setOnClickListener {
            AlertDialog.Builder(h.itemView.context)
                .setTitle("Edit mood")
                .setItems(emojiChoices) { _, which ->
                    val newEmoji = emojiChoices[which]
                    // use timestamp as unique key
                    repo.updateMood(entry.timestamp, newEmoji)
                    notifyItemChanged(h.bindingAdapterPosition)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // DELETE icon → confirm (allowed any day)
        h.ibDelete.setOnClickListener {
            AlertDialog.Builder(h.itemView.context)
                .setTitle("Delete mood")
                .setMessage("Delete this mood entry?")
                .setPositiveButton("Delete") { _, _ ->
                    val idx = h.bindingAdapterPosition
                    if (idx != RecyclerView.NO_POSITION) {
                        repo.deleteMood(entry.timestamp)
                        notifyItemRemoved(idx)
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun getItemCount(): Int = items.size
}
