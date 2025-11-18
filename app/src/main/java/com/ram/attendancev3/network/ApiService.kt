package com.ram.attendancev3.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("subjects")
    suspend fun getSubjects(): Response<List<SubjectResponse>>

    @POST("attendance/mark")
    suspend fun markAttendance(@Body request: MarkAttendanceRequest): Response<AttendanceResponse>

    @GET("attendance/records")
    suspend fun getAttendanceRecords(): Response<List<AttendanceRecord>>

    @GET("subjects/{subjectId}")
    suspend fun getSubjectDetails(@Path("subjectId") subjectId: String): Response<SubjectResponse>

    @POST("attendance/start-session")
    suspend fun startAttendanceSession(@Body request: StartSessionRequest): Response<StartSessionResponse>

    @GET("attendance/session/{sessionId}")
    suspend fun getSessionDetails(@Path("sessionId") sessionId: String): Response<SessionDetailsResponse>
}

// ===== Authentication Data Classes =====
data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class LoginResponse(
    @SerializedName("token")
    val token: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("role")
    val role: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String
)

// ===== Subject Data Classes =====
data class SubjectResponse(
    @SerializedName("subject_id")
    val subjectId: String,
    @SerializedName("subject_name")
    val subjectName: String,
    @SerializedName("teacher_id")
    val teacherId: String,
    @SerializedName("code")
    val code: String,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)

// ===== Attendance Data Classes =====
data class MarkAttendanceRequest(
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("subject_id")
    val subjectId: String,
    @SerializedName("session_id")
    val sessionId: String,
    @SerializedName("timestamp")
    val timestamp: Long
)

data class AttendanceResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("attendance_id")
    val attendanceId: String? = null
)

data class AttendanceRecord(
    @SerializedName("attendance_id")
    val attendanceId: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("subject_id")
    val subjectId: String,
    @SerializedName("session_id")
    val sessionId: String,
    @SerializedName("timestamp")
    val timestamp: Long,
    @SerializedName("marked_at")
    val markedAt: String? = null
)

// ===== Session Data Classes =====
data class StartSessionRequest(
    @SerializedName("subject_id")
    val subjectId: String,
    @SerializedName("teacher_id")
    val teacherId: String,
    @SerializedName("duration_minutes")
    val durationMinutes: Int = 30
)

data class StartSessionResponse(
    @SerializedName("session_id")
    val sessionId: String,
    @SerializedName("subject_id")
    val subjectId: String,
    @SerializedName("teacher_id")
    val teacherId: String,
    @SerializedName("started_at")
    val startedAt: String,
    @SerializedName("expires_at")
    val expiresAt: String,
    @SerializedName("status")
    val status: String
)

data class SessionDetailsResponse(
    @SerializedName("session_id")
    val sessionId: String,
    @SerializedName("subject_id")
    val subjectId: String,
    @SerializedName("teacher_id")
    val teacherId: String,
    @SerializedName("started_at")
    val startedAt: String,
    @SerializedName("expires_at")
    val expiresAt: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("attended_students")
    val attendedStudents: List<String> = emptyList()
)

