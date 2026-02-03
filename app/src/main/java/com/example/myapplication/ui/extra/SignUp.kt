package com.example.myapplication.ui.extra

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.myapplication.R
import com.example.myapplication.ui.MainActivity
import com.example.myapplication.ui.home.DashboardFragment

class SignUp : AppCompatActivity() {

    // simple prefs
    private val PREFS_NAME = "auth_prefs"
    private val KEY_EMAIL = "email"
    private val KEY_PASSWORD = "password"

    // notifications
    private val CHANNEL_ID = "auth_channel"
    private val NOTIF_ID = 1001
    private val REQ_NOTIF_PERMISSION = 44

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up) // your XML unchanged

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        // Prefill previously saved values
        etEmail.setText(prefs.getString(KEY_EMAIL, "") ?: "")
        etPassword.setText(prefs.getString(KEY_PASSWORD, "") ?: "")

        // Prepare notification channel once
        ensureAuthChannel()

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pwd = etPassword.text.toString()

            if (email.isEmpty() || pwd.isEmpty()) {
                Toast.makeText(this, "Please enter email & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // TODO real auth; assuming success:
            prefs.edit().putString(KEY_EMAIL, email).putString(KEY_PASSWORD, pwd).apply()

            // Show notification (Android 13+ requires POST_NOTIFICATIONS)
            if (needsNotifPermission() && !hasNotifPermission()) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQ_NOTIF_PERMISSION
                )
                // We'll also navigate; notification will show next time after permission is granted
            } else {
                showSignedInNotification(email)
            }

            // Go to app
            startActivity(Intent(this, MainActivity::class.java).apply {
                putExtra("start_destination", R.id.nav_habits)
            })
            finish()
        }
    }

    // If the user grants the permission right away, we can show the notif on the spot (optional)
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_NOTIF_PERMISSION && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            val email = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getString(KEY_EMAIL, "") ?: ""
            if (email.isNotEmpty()) showSignedInNotification(email)
        }
    }

    private fun ensureAuthChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Account notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Sign in/out and account status"
            }
            mgr.createNotificationChannel(channel)
        }
    }

    private fun showSignedInNotification(email: String) {
        // Tap on notification -> open MainActivity
        val intent = Intent(this, DashboardFragment::class.java).apply {
            putExtra("start_destination", R.id.nav_habits)
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        else PendingIntent.FLAG_UPDATE_CURRENT
        val contentPI = PendingIntent.getActivity(this, 0, intent, flags)

        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_upload_done) // system icon = always present
            .setContentTitle("Sign in successful")
            .setContentText("Welcome back, $email")
            .setContentIntent(contentPI)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        if (!needsNotifPermission() || hasNotifPermission()) {
            NotificationManagerCompat.from(this).notify(NOTIF_ID, notif)
        }
    }

    private fun needsNotifPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    private fun hasNotifPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
}
