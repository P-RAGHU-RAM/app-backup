package com.ram.attendancev3.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.ram.attendancev3.R
import com.ram.attendancev3.viewmodel.TeacherViewModel
import kotlinx.coroutines.launch

class TeacherActivity : AppCompatActivity() {
    private val teacherViewModel: TeacherViewModel by viewModels()
    private lateinit var subjectSpinner: Spinner
    private lateinit var scanButton: Button
    private lateinit var statusTextView: TextView

    private val requestPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            Toast.makeText(this, "All permissions granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Some permissions were denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher)

        subjectSpinner = findViewById(R.id.subject_spinner)
        scanButton = findViewById(R.id.scan_button)
        statusTextView = findViewById(R.id.status_text)

        requestPermissions()
        loadSubjects()
        setupListeners()
        observeViewModel()
    }

    private fun requestPermissions() {
        val permissionsToRequest = mutableListOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val missingPermissions = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            requestPermissionsLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    private fun loadSubjects() {
        lifecycleScope.launch {
            val subjects = teacherViewModel.getSubjects()
            if (subjects != null) {
                val subjectNames = subjects.map { it.subjectName }
                val adapter = ArrayAdapter(this@TeacherActivity, android.R.layout.simple_spinner_item, subjectNames)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                subjectSpinner.adapter = adapter
                statusTextView.text = "Subjects loaded: ${subjects.size}"
            } else {
                Toast.makeText(this@TeacherActivity, "Failed to load subjects", Toast.LENGTH_SHORT).show()
                statusTextView.text = "Failed to load subjects"
            }
        }
    }

    private fun setupListeners() {
        scanButton.setOnClickListener {
            val selectedPosition = subjectSpinner.selectedItemPosition
            if (selectedPosition >= 0) {
                lifecycleScope.launch {
                    val sessionId = teacherViewModel.startSession(selectedPosition)
                    if (sessionId != null) {
                        statusTextView.text = "Session started: $sessionId\nScanning for students..."
                        teacherViewModel.startScanning(sessionId) { studentId ->
                            statusTextView.text = "Student found: $studentId"
                            Toast.makeText(this@TeacherActivity, "Student marked: $studentId", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        statusTextView.text = "Failed to start session"
                    }
                }
            } else {
                Toast.makeText(this, "Please select a subject first", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            teacherViewModel.scanStatus.collect { status ->
                statusTextView.text = status
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        teacherViewModel.stopScanning()
    }
}

