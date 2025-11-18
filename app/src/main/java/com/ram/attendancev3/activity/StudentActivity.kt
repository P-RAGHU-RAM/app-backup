package com.ram.attendancev3.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.ram.attendancev3.R
import com.ram.attendancev3.service.SocketService
import com.ram.attendancev3.utils.SessionManager
import com.ram.attendancev3.viewmodel.StudentViewModel
import kotlinx.coroutines.launch

class StudentActivity : AppCompatActivity() {
    private val studentViewModel: StudentViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private lateinit var statusTextView: TextView
    private lateinit var logoutButton: Button

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            startSocketService()
        } else {
            Toast.makeText(this, "Permissions required for BLE functionality", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student)

        sessionManager = SessionManager(this)
        statusTextView = findViewById(R.id.status_text)
        logoutButton = findViewById(R.id.logout_button)

        // Check if token is valid
        val token = sessionManager.getAuthToken()
        if (token == null) {
            // Token not found, redirect to login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setupUI()
        requestPermissions()
        observeViewModel()
    }

    private fun requestPermissions() {
        val permissionsToRequest = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        // Add Bluetooth permissions for API 31+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissionsToRequest.addAll(listOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE,
                Manifest.permission.BLUETOOTH_CONNECT
            ))
        }

        val missingPermissions = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            requestPermissionsLauncher.launch(missingPermissions.toTypedArray())
        } else {
            startSocketService()
        }
    }

    private fun startSocketService() {
        val socketServiceIntent = Intent(this, SocketService::class.java)
        startService(socketServiceIntent)
        statusTextView.text = getString(R.string.status_waiting_for_session)
    }

    private fun setupUI() {
        logoutButton.setOnClickListener {
            sessionManager.clearSession()
            stopService(Intent(this, SocketService::class.java))
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            studentViewModel.studentState.collect { state ->
                statusTextView.text = state
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopService(Intent(this, SocketService::class.java))
    }
}

