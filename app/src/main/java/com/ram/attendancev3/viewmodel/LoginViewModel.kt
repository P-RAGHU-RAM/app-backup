package com.ram.attendancev3.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.ram.attendancev3.network.ApiService
import com.ram.attendancev3.network.LoginRequest
import com.ram.attendancev3.network.NetworkModule
import com.ram.attendancev3.utils.SessionManager

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val apiService: ApiService = NetworkModule.getApiService(application)
    private val sessionManager: SessionManager = SessionManager(application)

    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val loginResponse = response.body()
                if (loginResponse != null) {
                    sessionManager.saveAuthToken(loginResponse.token)
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Empty response body"))
                }
            } else {
                Result.failure(Exception("Login failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserRole(): String? {
        return sessionManager.getUserRole()
    }

    fun getUserId(): String? {
        return sessionManager.getUserId()
    }
}

