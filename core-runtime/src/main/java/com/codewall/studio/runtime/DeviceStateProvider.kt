package com.codewall.studio.runtime

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DeviceBridgeState(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val timeFormatted: String,
    val dateFormatted: String
)

object DeviceStateProvider {
    fun readState(context: Context): DeviceBridgeState {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) {
            ((level * 100f) / scale).toInt().coerceIn(0, 100)
        } else {
            100
        }
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val now = Date()
        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(now)
        val dateFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
        return DeviceBridgeState(
            batteryPercent = percent,
            isCharging = isCharging,
            timeFormatted = timeFmt,
            dateFormatted = dateFmt
        )
    }
}
