package com.example.myapplication.ui.habits

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.Habit
import com.example.myapplication.data.Repository
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HabitsFragment : Fragment() {

    private lateinit var repo: Repository
    private lateinit var adapter: HabitAdapter
    private lateinit var tvProgress: TextView
    private lateinit var rvHabits: RecyclerView
    private var fabAdd: FloatingActionButton? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_habits, container, false)
        repo = Repository.get(requireContext())

        tvProgress = view.findViewById(R.id.tvProgress)
        rvHabits = view.findViewById(R.id.rvHabits)
        fabAdd = view.findViewById(R.id.fabAdd)

        adapter = HabitAdapter(
            items = repo.habits,
            onPlus = { h -> repo.incrementHabitToday(h, +1).also { refresh() } },
            onMinus = { h -> repo.incrementHabitToday(h, -1).also { refresh() } },
            onEdit = { showAddEditDialog(it) },
            // FIX: delete takes the Habit object, not an id string
            onDelete = { h -> repo.deleteHabit(h).also { refresh() } }
        )

        rvHabits.layoutManager = LinearLayoutManager(requireContext())
        rvHabits.adapter = adapter

        fabAdd?.setOnClickListener { showAddEditDialog(null) }

        refresh()
        return view
    }

    private fun refresh() {
        adapter.notifyDataSetChanged()
        tvProgress.text = "${repo.dayProgressPercent()}% done"
    }

    private fun showAddEditDialog(existing: Habit?) {
        val v = layoutInflater.inflate(R.layout.dialog_habit, null)
        val etName = v.findViewById<EditText>(R.id.etName)
        val etTimes = v.findViewById<EditText>(R.id.etTimes)

        if (existing != null) {
            etName.setText(existing.name)
            etTimes.setText(existing.timesPerDay.toString())
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (existing == null) R.string.add_habit else R.string.edit_habit)
            .setView(v)
            .setPositiveButton(R.string.save) { d, _ ->
                val name = etName.text.toString().trim()
                val times = etTimes.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: 1

                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), "Please enter a name", Toast.LENGTH_SHORT).show()
                    d.dismiss(); showAddEditDialog(existing); return@setPositiveButton
                }

                if (existing == null) {
                    repo.addHabit(Habit(name = name, timesPerDay = times))
                } else {
                    // assuming Habit fields are mutable; if not, replace with copy() and list update
                    existing.name = name
                    existing.timesPerDay = times
                    repo.updateHabit(existing)
                }

                refresh()
                d.dismiss()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
