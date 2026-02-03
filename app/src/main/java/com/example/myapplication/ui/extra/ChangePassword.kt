package com.example.myapplication.ui.extra



import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView   // <-- ✅ Add this
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R


class ChangePassword : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)  // make sure this layout exists

        val etNew = findViewById<EditText>(R.id.etNew)
        val etConfirm = findViewById<EditText>(R.id.etConfirm)
        val btnSave = findViewById<Button>(R.id.btnSave)


        val tvBack = findViewById<TextView>(R.id.tvBack)
        tvBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed() // ✅ works for Android 13+
        }

        btnSave.setOnClickListener {
            val newPass = etNew.text.toString()
            val confirmPass = etConfirm.text.toString()

            if (newPass == confirmPass && newPass.isNotBlank()) {
                Toast.makeText(this, "Password changed (demo)", Toast.LENGTH_SHORT).show()
                finish() // close activity and go back
            } else {
                Toast.makeText(this, "Passwords don't match", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
