package com.ram.attendancev3.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ram.attendancev3.R
import com.ram.attendancev3.viewmodel.LoginViewModel
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val userIdEditText = findViewById<EditText>(R.id.userId_input)
        val passwordEditText = findViewById<EditText>(R.id.password_input)
        val loginButton = findViewById<Button>(R.id.login_button)

        loginButton.setOnClickListener {
            val userId = userIdEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (userId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter user ID and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (userId.length != 8) {
                Toast.makeText(this, "User ID must be 8 digits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val loginResult = loginViewModel.login(userId, password)
                if (loginResult.isSuccess) {
                    val role = loginViewModel.getUserRole()
                    val targetActivity = if (role == "teacher") {
                        TeacherActivity::class.java
                    } else {
                        StudentActivity::class.java
                    }
                    startActivity(Intent(this@LoginActivity, targetActivity))
                    finish()
                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        "Login failed: ${loginResult.exceptionOrNull()?.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}

