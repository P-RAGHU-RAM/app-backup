package com.ram.attendancev3.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import com.ram.attendancev3.bluetooth.BleManager
import com.ram.attendancev3.network.SocketManager
import com.ram.attendancev3.utils.SessionManager

class SocketService : Service() {
    private val binder = LocalBinder()
    private lateinit var socketManager: SocketManager
    private lateinit var bleManager: BleManager
    private lateinit var sessionManager: SessionManager

    companion object {
        private const val TAG = "SocketService"
    }

    inner class LocalBinder : Binder() {
        fun getService(): SocketService = this@SocketService
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "SocketService created")
        socketManager = SocketManager.getInstance()
        bleManager = BleManager(this)
        sessionManager = SessionManager(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "SocketService started")

        val token = sessionManager.getAuthToken()
        val studentId = sessionManager.getUserId()

        if (token != null && studentId != null) {
            // Connect to Socket.io
            socketManager.connect(token)

            // Listen for attendance start events
            socketManager.listenForAttendanceStart { sessionId ->
                startBleAdvertising(sessionId, studentId)
            }

            Log.d(TAG, "Socket connected and listeners registered")
        } else {
            Log.e(TAG, "Auth token or student ID not available")
            stopSelf()
        }

        return START_STICKY
    }

    private fun startBleAdvertising(sessionId: String, studentId: String) {
        try {
            if (bleManager.isBluetoothEnabled()) {
                bleManager.startAdvertising(sessionId, studentId)
                Log.d(TAG, "BLE advertising started for session: $sessionId")
            } else {
                Log.e(TAG, "Bluetooth is not enabled")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting BLE advertising", e)
        }
    }

    fun stopBleAdvertising() {
        bleManager.stopAdvertising()
        Log.d(TAG, "BLE advertising stopped")
    }

    override fun onDestroy() {
        super.onDestroy()
        bleManager.stopAdvertising()
        socketManager.disconnect()
        Log.d(TAG, "SocketService destroyed")
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }
}

