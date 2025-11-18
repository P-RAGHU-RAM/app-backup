package com.ram.attendancev3.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class StudentViewModel(application: Application) : AndroidViewModel(application) {
    private val _studentState = MutableStateFlow("Awaiting attendance session...")
    val studentState: StateFlow<String> = _studentState

    fun updateState(newState: String) {
        _studentState.value = newState
    }

    fun onAttendanceStart(sessionId: String) {
        _studentState.value = "Broadcasting for session: $sessionId"
    }

    fun onAttendanceStop() {
        _studentState.value = "Attendance session ended"
    }

    fun onAttendanceMarked() {
        _studentState.value = "Attendance marked successfully!"
    }

    fun onError(errorMessage: String) {
        _studentState.value = "Error: $errorMessage"
    }
}

