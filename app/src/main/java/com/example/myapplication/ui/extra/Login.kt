package com.example.myapplication.ui.extra

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.ui.home.DashboardActivity

class Login : AppCompatActivity() {

    private val PREFS_NAME = "auth_prefs"
    private val KEY_REMEMBER = "remember"
    private val KEY_EMAIL = "email"
    private val KEY_PASSWORD = "password"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val cbRemember = findViewById<CheckBox>(R.id.cbRemember)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnForgot = findViewById<Button>(R.id.btnForgot)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        if (prefs.getBoolean(KEY_REMEMBER, false)) {
            etEmail.setText(prefs.getString(KEY_EMAIL, "") ?: "")
            etPassword.setText(prefs.getString(KEY_PASSWORD, "") ?: "")
            cbRemember.isChecked = true
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email & password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit().apply {
                if (cbRemember.isChecked) {
                    putBoolean(KEY_REMEMBER, true)
                    putString(KEY_EMAIL, email)
                    putString(KEY_PASSWORD, password)
                } else {
                    putBoolean(KEY_REMEMBER, false)
                    remove(KEY_EMAIL)
                    remove(KEY_PASSWORD)
                }
            }.apply()

            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        btnForgot.setOnClickListener {
            startActivity(Intent(this, Forgotpassword::class.java))
        }
    }
}
