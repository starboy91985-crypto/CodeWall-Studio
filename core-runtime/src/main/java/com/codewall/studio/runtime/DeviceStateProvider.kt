package com.codewall.studio.runtime

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DeviceBridgeState(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val timeFormatted: String,
    val dateFormatted: String,
    val weatherCondition: String,
    val tempC: Int,
    val isDay: Boolean
)

object DeviceStateProvider {

    @Volatile
    private var cachedCondition: String? = null

    @Volatile
    private var cachedTempC: Int? = null

    @Volatile
    private var cachedIsDay: Boolean? = null

    @Volatile
    private var lastWeatherFetchMs: Long = 0L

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
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val defaultIsDay = hour in 6..18

        return DeviceBridgeState(
            batteryPercent = percent,
            isCharging = isCharging,
            timeFormatted = timeFmt,
            dateFormatted = dateFmt,
            weatherCondition = cachedCondition ?: "CLEAR",
            tempC = cachedTempC ?: if (defaultIsDay) 28 else 21,
            isDay = cachedIsDay ?: defaultIsDay
        )
    }

    @SuppressLint("MissingPermission")
    fun refreshWeatherInBackground(context: Context) {
        val now = System.currentTimeMillis()
        if (now - lastWeatherFetchMs < 10 * 60 * 1000L) return

        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasCoarse && !hasFine) return

        Thread {
            runCatching {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val loc: Location? = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)

                val lat = loc?.latitude ?: return@runCatching
                val lon = loc.longitude

                val url = URL(
                    "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code,is_day"
                )
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                conn.connect()
                if (conn.responseCode in 200..299) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val current = JSONObject(body).optJSONObject("current")
                    if (current != null) {
                        val temp = current.optDouble("temperature_2m", 26.0).toInt()
                        val code = current.optInt("weather_code", 0)
                        val isDayInt = current.optInt("is_day", 1)
                        cachedTempC = temp
                        cachedIsDay = isDayInt == 1
                        cachedCondition = mapWmoCode(code)
                        lastWeatherFetchMs = System.currentTimeMillis()
                    }
                }
                conn.disconnect()
            }
        }.start()
    }

    private fun mapWmoCode(code: Int): String = when (code) {
        0, 1 -> "CLEAR"
        2, 3 -> "CLOUDY"
        45, 48 -> "FOG"
        in 51..67, in 80..82 -> "RAIN"
        in 71..77, 85, 86 -> "SNOW"
        in 95..99 -> "STORM"
        else -> "CLOUDY"
    }
}
