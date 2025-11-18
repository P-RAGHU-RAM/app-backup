package com.ram.attendancev3.bluetooth

import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid
import android.util.Log
import androidx.core.app.ActivityCompat
import java.util.UUID

class BleManager(private val context: Context) {
    // ...existing code...
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter
    private val bleScanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner
    private val bleAdvertiser: BluetoothLeAdvertiser? = bluetoothAdapter?.bluetoothLeAdvertiser
    private var currentScanCallback: ScanCallback? = null
    private var currentAdvertiseCallback: AdvertiseCallback? = null

    companion object {
        private const val TAG = "BleManager"
        private val SERVICE_UUID = UUID.fromString("12345678-1234-1234-1234-123456789012")
    }

    // Teacher Role: Scanner
    fun startScanning(sessionIdToFind: String, onStudentFound: (String) -> Unit) {
        if (bleScanner == null) {
            Log.e(TAG, "BLE Scanner not available")
            return
        }

        val scanFilter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(SERVICE_UUID))
            .build()

        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        currentScanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                super.onScanResult(callbackType, result)
                val scanRecord = result.scanRecord ?: return
                val manufacturerData = scanRecord.getManufacturerSpecificData(0x004C)

                if (manufacturerData != null) {
                    try {
                        val data = String(manufacturerData, Charsets.UTF_8)
                        val parts = data.split("|")
                        if (parts.size == 2 && parts[0] == sessionIdToFind) {
                            val studentId = parts[1]
                            onStudentFound(studentId)
                            stopScanning()
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing manufacturer data", e)
                    }
                }
            }

            override fun onScanFailed(errorCode: Int) {
                super.onScanFailed(errorCode)
                Log.e(TAG, "Scan failed with error code: $errorCode")
            }
        }

        try {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.BLUETOOTH_SCAN
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                bleScanner.startScan(listOf(scanFilter), scanSettings, currentScanCallback)
                Log.d(TAG, "BLE scanning started for session: $sessionIdToFind")
            } else {
                Log.w(TAG, "BLUETOOTH_SCAN permission not granted")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception during scan start", e)
        }
    }

    fun stopScanning() {
        if (currentScanCallback != null) {
            try {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.BLUETOOTH_SCAN
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    bleScanner?.stopScan(currentScanCallback)
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "Security exception during scan stop", e)
            }
            currentScanCallback = null
        }
        Log.d(TAG, "BLE scanning stopped")
    }

    // Student Role: Broadcaster
    fun startAdvertising(sessionId: String, studentId: String) {
        if (bleAdvertiser == null) {
            Log.e(TAG, "BLE Advertiser not available")
            return
        }

        val advertisementData = AdvertiseData.Builder()
            .setIncludeDeviceName(false)
            .addServiceUuid(ParcelUuid(SERVICE_UUID))
            .addManufacturerData(0x004C, "$sessionId|$studentId".toByteArray(Charsets.UTF_8))
            .build()

        val advertiseSettings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
            .setTxPowerLevel(4) // TX_POWER_HIGH = 4
            .setConnectable(false)
            .setTimeout(0)
            .build()

        currentAdvertiseCallback = object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
                super.onStartSuccess(settingsInEffect)
                Log.d(TAG, "BLE advertising started successfully")
            }

            override fun onStartFailure(errorCode: Int) {
                super.onStartFailure(errorCode)
                Log.e(TAG, "BLE advertising failed with error code: $errorCode")
            }
        }

        try {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.BLUETOOTH_ADVERTISE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                bleAdvertiser.startAdvertising(advertiseSettings, advertisementData, currentAdvertiseCallback)
                Log.d(TAG, "BLE advertising started for session: $sessionId, student: $studentId")
            } else {
                Log.w(TAG, "BLUETOOTH_ADVERTISE permission not granted")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception during advertise start", e)
        }
    }

    fun stopAdvertising() {
        if (currentAdvertiseCallback != null) {
            try {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.BLUETOOTH_ADVERTISE
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    bleAdvertiser?.stopAdvertising(currentAdvertiseCallback)
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "Security exception during advertise stop", e)
            }
            currentAdvertiseCallback = null
        }
        Log.d(TAG, "BLE advertising stopped")
    }

    fun isBluetoothEnabled(): Boolean {
        return bluetoothAdapter?.isEnabled == true
    }
}

