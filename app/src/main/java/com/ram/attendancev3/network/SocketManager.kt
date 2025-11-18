package com.ram.attendancev3.network

import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import java.net.URISyntaxException

class SocketManager private constructor() {
    private var socket: Socket? = null
    private var isConnected = false

    companion object {
        private const val TAG = "SocketManager"
        private const val SOCKET_URL = "http://10.147.84.70:3000"
        private var instance: SocketManager? = null

        fun getInstance(): SocketManager {
            if (instance == null) {
                instance = SocketManager()
            }
            return instance!!
        }
    }

    fun connect(token: String) {
        if (isConnected) {
            Log.d(TAG, "Socket already connected")
            return
        }

        try {
            val opts = IO.Options().apply {
                auth = mapOf("token" to token)
                reconnection = true
                reconnectionDelay = 1000
                reconnectionDelayMax = 5000
                reconnectionAttempts = 10
            }

            socket = IO.socket(SOCKET_URL, opts)

            socket?.on(Socket.EVENT_CONNECT, onConnect)
            socket?.on(Socket.EVENT_DISCONNECT, onDisconnect)
            socket?.on(Socket.EVENT_CONNECT_ERROR, onConnectError)

            socket?.connect()
            Log.d(TAG, "Socket connecting...")
        } catch (e: URISyntaxException) {
            Log.e(TAG, "Socket URI error", e)
        }
    }

    fun disconnect() {
        socket?.disconnect()
        isConnected = false
        Log.d(TAG, "Socket disconnected")
    }

    fun listenForAttendanceStart(onEvent: (String) -> Unit) {
        socket?.on("attendance_start") { args ->
            if (args.isNotEmpty()) {
                try {
                    val sessionId = args[0] as? String
                    if (sessionId != null) {
                        onEvent(sessionId)
                        Log.d(TAG, "Attendance start event received: $sessionId")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing attendance_start event", e)
                }
            }
        }
    }

    fun emit(eventName: String, data: Any) {
        socket?.emit(eventName, data)
        Log.d(TAG, "Emitted event: $eventName")
    }

    fun isSocketConnected(): Boolean {
        return isConnected && socket?.connected() == true
    }

    private val onConnect = Emitter.Listener {
        isConnected = true
        Log.d(TAG, "Socket connected")
    }

    private val onDisconnect = Emitter.Listener {
        isConnected = false
        Log.d(TAG, "Socket disconnected")
    }

    private val onConnectError = Emitter.Listener { args ->
        Log.e(TAG, "Socket connection error: ${args.firstOrNull()}")
    }
}

