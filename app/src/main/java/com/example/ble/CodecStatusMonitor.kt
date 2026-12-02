package com.example.ble

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Reads the currently negotiated A2DP codec for the connected headset.
 * Uses reflection for older APIs where BluetoothCodecStatus is not public.
 * Requires BLUETOOTH_CONNECT on Android 12+.
 */
class CodecStatusMonitor(private val context: Context) {

    private val _codecName = MutableStateFlow("Unknown")
    val codecName: StateFlow<String> = _codecName.asStateFlow()

    private val _sampleRate = MutableStateFlow(0)
    val sampleRate: StateFlow<Int> = _sampleRate.asStateFlow()

    fun refresh() {
        try {
            val adapter = BluetoothAdapter.getDefaultAdapter() ?: return
            adapter.getProfileProxy(context, object : BluetoothProfile.ServiceListener {
                override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                    if (profile == BluetoothProfile.A2DP) {
                        readCodec(proxy)
                    }
                }
                override fun onServiceDisconnected(profile: Int) {}
            }, BluetoothProfile.A2DP)
        } catch (e: Exception) {
            _codecName.value = "Error: ${e.message}"
        }
    }

    private fun readCodec(proxy: BluetoothProfile) {
        try {
            val method = proxy.javaClass.getMethod("getCodecStatus", android.bluetooth.BluetoothDevice::class.java)
            val devices = proxy.connectedDevices
            if (devices.isEmpty()) {
                _codecName.value = "No device"
                return
            }
            val device = devices[0]
            val status = method.invoke(proxy, device)
            if (status == null) {
                _codecName.value = "No status"
                return
            }

            val codecConfig = status.javaClass.getMethod("getCodecConfig").invoke(status)
            val codecType = codecConfig.javaClass.getMethod("getCodecType").invoke(codecConfig) as Int
            val sampleRate = codecConfig.javaClass.getMethod("getSampleRate").invoke(codecConfig) as Int

            _codecName.value = codecTypeToName(codecType)
            _sampleRate.value = sampleRate
        } catch (e: Exception) {
            _codecName.value = "Reflection failed"
        }
    }

    private fun codecTypeToName(type: Int): String = when (type) {
        0 -> "SBC"
        1 -> "AAC"
        2 -> "aptX"
        3 -> "aptX HD"
        4 -> "LDAC"
        5 -> "LC3"
        6 -> "aptX Adaptive"
        else -> "Codec $type"
    }
}
