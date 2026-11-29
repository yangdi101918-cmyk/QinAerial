package com.qinplus.qinaerial.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

/**
 * 免 Key 开源实时天气获取（Open-Meteo）。
 * 离线或未授予位置权限时优雅返回 null，绝不展示假温度。
 */
object WeatherRepository {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentWeather(context: Context): String? = withContext(Dispatchers.IO) {
        val loc = getLastKnownLocation(context) ?: return@withContext null
        val urlStr = "https://api.open-meteo.com/v1/forecast?latitude=${loc.latitude}&longitude=${loc.longitude}&current_weather=true"
        runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
            }
            if (conn.responseCode != 200) return@runCatching null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val cw = JSONObject(body).optJSONObject("current_weather") ?: return@runCatching null
            val temp = cw.optDouble("temperature", Double.NaN)
            val code = cw.optInt("weathercode", -1)
            if (temp.isNaN()) return@runCatching null
            val label = mapWmoCode(code)
            "$label ${temp.roundToInt()}°C"
        }.getOrNull()
    }

    @SuppressLint("MissingPermission")
    private fun getLastKnownLocation(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (p in providers) {
            val l = runCatching { lm.getLastKnownLocation(p) }.getOrNull() ?: continue
            if (best == null || l.time > best.time) best = l
        }
        return best
    }

    private fun mapWmoCode(code: Int): String = when (code) {
        0 -> "☀ 晴"
        1, 2, 3 -> "⛅ 多云"
        45, 48 -> "🌫 雾"
        51, 53, 55, 56, 57 -> "🌦 小雨"
        61, 63, 65, 66, 67 -> "🌧 雨"
        71, 73, 75, 77 -> "❄ 雪"
        80, 81, 82 -> "🌧 阵雨"
        95, 96, 99 -> "⛈ 雷阵雨"
        else -> "🌤"
    }
}
