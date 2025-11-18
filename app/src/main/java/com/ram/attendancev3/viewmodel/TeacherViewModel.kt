package com.ram.attendancev3.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.ram.attendancev3.bluetooth.BleManager
import com.ram.attendancev3.network.ApiService
import com.ram.attendancev3.network.NetworkModule
import com.ram.attendancev3.network.StartSessionRequest
import com.ram.attendancev3.network.SubjectResponse
import com.ram.attendancev3.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TeacherViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService: ApiService = NetworkModule.getApiService(application)
    private val sessionManager: SessionManager = SessionManager(application)
    private val bleManager: BleManager = BleManager(application)

    private val _scanStatus = MutableStateFlow("Ready to scan")
    val scanStatus: StateFlow<String> = _scanStatus

    private var subjects: List<SubjectResponse>? = null

    suspend fun getSubjects(): List<SubjectResponse>? {
        return try {
            val response = apiService.getSubjects()
            if (response.isSuccessful) {
                subjects = response.body()
                subjects
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun startSession(subjectIndex: Int): String? {
        return try {
            val subjects = subjects ?: return null
            if (subjectIndex >= subjects.size) return null

            val subject = subjects[subjectIndex]
            val teacherId = sessionManager.getUserId() ?: return null

            val request = StartSessionRequest(
                subjectId = subject.subjectId,
                teacherId = teacherId,
                durationMinutes = 30
            )

            val response = apiService.startAttendanceSession(request)
            if (response.isSuccessful) {
                val sessionResponse = response.body()
                sessionResponse?.sessionId
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun startScanning(sessionId: String, onStudentFound: (String) -> Unit) {
        _scanStatus.value = "Scanning for students..."
        bleManager.startScanning(sessionId) { studentId ->
            _scanStatus.value = "Student found: $studentId"
            onStudentFound(studentId)
        }
    }

    fun stopScanning() {
        bleManager.stopScanning()
        _scanStatus.value = "Scanning stopped"
    }
}

