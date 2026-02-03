package com.example.myapplication.ui.settings

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.notifications.HydrationReceiver
import com.example.myapplication.notifications.ReminderScheduler

class SettingsFragment : Fragment() {

    private lateinit var swEnable: Switch
    private lateinit var tvSelectedInterval: TextView
    private lateinit var btnApply: Button
    private lateinit var btnTestReminder: Button
    private lateinit var btnSetInterval: Button

    private var selectedMinutes = 60 // default value

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        // Find views
        swEnable = view.findViewById(R.id.swEnable)
        tvSelectedInterval = view.findViewById(R.id.tvSelectedInterval)
        btnApply = view.findViewById(R.id.btnApply)
        btnTestReminder = view.findViewById(R.id.btnTestReminder)
        btnSetInterval = view.findViewById(R.id.btnSetInterval)

        val prefs = requireContext().getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)
        swEnable.isChecked = prefs.getBoolean("enabled", false)
        selectedMinutes = prefs.getInt("interval", 60)
        tvSelectedInterval.text = "$selectedMinutes min"

        // ---------------- Creative full-screen clock picker ----------------
        btnSetInterval.setOnClickListener {
            val dialog = Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
            dialog.setContentView(R.layout.dialog_minute_picker)

            val circularPicker = dialog.findViewById<CircularMinutePicker>(R.id.circularPicker)
            val btnOk = dialog.findViewById<Button>(R.id.btnOk)

            circularPicker.selectedMinutes = selectedMinutes
            circularPicker.onMinuteChanged = {
                selectedMinutes = it
            }

            btnOk.setOnClickListener {
                tvSelectedInterval.text = "$selectedMinutes min"
                dialog.dismiss()
            }

            dialog.show()
        }

        // ---------------- Apply reminder ----------------
        btnApply.setOnClickListener {
            val enabled = swEnable.isChecked
            if (enabled) {
                ReminderScheduler.schedule(requireContext(), selectedMinutes)
                prefs.edit().putBoolean("enabled", true).putInt("interval", selectedMinutes).apply()
                Toast.makeText(requireContext(), "Reminder set for every $selectedMinutes minutes", Toast.LENGTH_SHORT).show()
            } else {
                ReminderScheduler.cancel(requireContext())
                prefs.edit().putBoolean("enabled", false).apply()
                Toast.makeText(requireContext(), "Reminder disabled", Toast.LENGTH_SHORT).show()
            }
        }

        // ---------------- Test reminder ----------------
        btnTestReminder.setOnClickListener {
            val receiver = HydrationReceiver()
            receiver.onReceive(requireContext(), null)
        }

        return view
    }
}
