package com.qinplus.qinaerial.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.content.ContextCompat
import com.qinplus.qinaerial.data.LiveMapState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * 车机实时 GPS 定位状态器（纯系统 LocationManager，零第三方重型 SDK，自带 WGS84->GCJ02 火星坐标纠偏）
 */
object LiveGpsTracker {
    private val _state = MutableStateFlow(LiveMapState())
    val state: StateFlow<LiveMapState> = _state.asStateFlow()

    private var locationManager: LocationManager? = null
    private var listening = false

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            publish(location)
        }
        @Deprecated("Deprecated in Android API 29")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    fun hasPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun start(context: Context) {
        val granted = hasPermission(context)
        _state.value = _state.value.copy(hasLocationPermission = granted)
        if (!granted || listening) return
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
        locationManager = lm
        runCatching {
            val last = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (last != null) publish(last)
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1500L, 3f, listener, Looper.getMainLooper())
            }
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 5000L, 15f, listener, Looper.getMainLooper())
            }
            listening = true
        }
    }

    fun stop() {
        if (!listening) return
        runCatching { locationManager?.removeUpdates(listener) }
        listening = false
    }

    private fun publish(loc: Location) {
        val kmh = if (loc.hasSpeed()) (loc.speed * 3.6f).roundToInt().coerceAtLeast(0) else 0
        val bearing = if (loc.hasBearing() && kmh >= 3) loc.bearing else _state.value.bearingDeg
        _state.value = LiveMapState(
            hasLocationPermission = true,
            hasFix = true,
            latWgs84 = loc.latitude,
            lonWgs84 = loc.longitude,
            speedKmh = kmh,
            bearingDeg = bearing
        )
    }

    /** 标准中国 WGS-84 -> GCJ-02 火星坐标纠偏，确保车标精准落在高德道路上 */
    fun wgs84ToGcj02(lat: Double, lon: Double): Pair<Double, Double> {
        if (lon < 72.004 || lon > 137.8347 || lat < 0.8293 || lat > 55.8271) return lat to lon
        val a = 6378245.0
        val ee = 0.00669342162296594323
        var dLat = transformLat(lon - 105.0, lat - 35.0)
        var dLon = transformLon(lon - 105.0, lat - 35.0)
        val radLat = lat / 180.0 * PI
        var magic = sin(radLat)
        magic = 1 - ee * magic * magic
        val sqrtMagic = sqrt(magic)
        dLat = (dLat * 180.0) / ((a * (1 - ee)) / (magic * sqrtMagic) * PI)
        dLon = (dLon * 180.0) / (a / sqrtMagic * cos(radLat) * PI)
        return (lat + dLat) to (lon + dLon)
    }

    private fun transformLat(x: Double, y: Double): Double {
        var ret = -100.0 + 2.0 * x + 3.0 * y + 0.2 * y * y + 0.1 * x * y + 0.2 * sqrt(abs(x))
        ret += (20.0 * sin(6.0 * x * PI) + 20.0 * sin(2.0 * x * PI)) * 2.0 / 3.0
        ret += (20.0 * sin(y * PI) + 40.0 * sin(y / 3.0 * PI)) * 2.0 / 3.0
        ret += (160.0 * sin(y / 12.0 * PI) + 320.0 * sin(y * PI / 30.0)) * 2.0 / 3.0
        return ret
    }

    private fun transformLon(x: Double, y: Double): Double {
        var ret = 300.0 + x + 2.0 * y + 0.1 * x * x + 0.1 * x * y + 0.1 * sqrt(abs(x))
        ret += (20.0 * sin(6.0 * x * PI) + 20.0 * sin(2.0 * x * PI)) * 2.0 / 3.0
        ret += (20.0 * sin(x * PI) + 40.0 * sin(x / 3.0 * PI)) * 2.0 / 3.0
        ret += (150.0 * sin(x / 12.0 * PI) + 300.0 * sin(x / 30.0 * PI)) * 2.0 / 3.0
        return ret
    }
}

private object MapTileCache {
    private val cache = object : LruCache<String, Bitmap>(36) {}
    private val inFlight = mutableSetOf<String>()

    fun get(key: String): Bitmap? = cache.get(key)

    suspend fun fetchIfNeeded(z: Int, x: Int, y: Int): Boolean {
        val key = "$z/$x/$y"
        if (cache.get(key) != null) return false
        synchronized(inFlight) {
            if (!inFlight.add(key)) return false
        }
        return try {
            val bmp = withContext(Dispatchers.IO) {
                val hostIdx = ((x + y) and 3) + 1
                val urlStr = "https://webrd0$hostIdx.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=2&style=7&x=$x&y=$y&z=$z"
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000
                    readTimeout = 4000
                    setRequestProperty("User-Agent", "QinAerial/2.28")
                }
                try {
                    if (conn.responseCode == 200) {
                        conn.inputStream.use { BitmapFactory.decodeStream(it) }
                    } else null
                } finally {
                    conn.disconnect()
                }
            }
            if (bmp != null) {
                cache.put(key, bmp)
                true
            } else false
        } catch (_: Throwable) {
            false
        } finally {
            synchronized(inFlight) { inFlight.remove(key) }
        }
    }
}

/**
 * 轻量级 CarPlay 风格实时 GPS 地图画布：
 * - 实时跟随车机 GPS 移动，自动按车速缩放（市区 16 级 / 快速路 15 级 / 高速 14 级）
 * - 夜间深色模式自动应用深蓝夜视 GPU 滤镜，无需额外重下瓦片
 * - 完美裁切在 42dp 同心大圆角内，无任何弹窗遮挡
 */
@Composable
fun LiveGpsMapCanvas(
    mapState: LiveMapState,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val (gcjLat, gcjLon) = remember(mapState.latWgs84, mapState.lonWgs84) {
        LiveGpsTracker.wgs84ToGcj02(mapState.latWgs84, mapState.lonWgs84)
    }
    val zoom = when {
        mapState.speedKmh >= 80 -> 14
        mapState.speedKmh >= 50 -> 15
        else -> 16
    }
    val n = 2.0.pow(zoom.toDouble())
    val exactTileX = (gcjLon + 180.0) / 360.0 * n
    val latRad = gcjLat * PI / 180.0
    val exactTileY = (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n
    val centerTx = floor(exactTileX).toInt()
    val centerTy = floor(exactTileY).toInt()

    var tileVersion by remember { mutableIntStateOf(0) }

    LaunchedEffect(centerTx, centerTy, zoom) {
        for (dx in -2..2) {
            for (dy in -2..2) {
                val tx = centerTx + dx
                val ty = centerTy + dy
                if (tx >= 0 && ty >= 0 && tx < n.toInt() && ty < n.toInt()) {
                    launch {
                        if (MapTileCache.fetchIfNeeded(zoom, tx, ty)) {
                            tileVersion++
                        }
                    }
                }
            }
        }
    }

    val nightMapFilter = remember(isDark) {
        if (!isDark) null else ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    -0.82f, 0f, 0f, 0f, 218f,
                    0f, -0.80f, 0f, 0f, 224f,
                    0f, 0f, -0.68f, 0f, 238f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val _tick = tileVersion
        val tilePx = 280f
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val fracX = (exactTileX - centerTx).toFloat()
        val fracY = (exactTileY - centerTy).toFloat()

        drawRect(if (isDark) Color(0xFF0D1729) else Color(0xFFEAF2F8))

        val maxTile = n.toInt()
        for (dx in -2..2) {
            for (dy in -2..2) {
                val tx = centerTx + dx
                val ty = centerTy + dy
                if (tx < 0 || ty < 0 || tx >= maxTile || ty >= maxTile) continue
                val bmp = MapTileCache.get("$zoom/$tx/$ty") ?: continue
                val left = (cx + (dx - fracX) * tilePx).roundToInt()
                val top = (cy + (dy - fracY) * tilePx).roundToInt()
                drawImage(
                    image = bmp.asImageBitmap(),
                    dstOffset = IntOffset(left, top),
                    dstSize = IntSize(tilePx.roundToInt() + 1, tilePx.roundToInt() + 1),
                    colorFilter = nightMapFilter
                )
            }
        }

        drawCircle(
            color = Color(0x4438BDF8),
            radius = 26f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xFFFFFFFF),
            radius = 15f,
            center = Offset(cx, cy)
        )
        rotate(degrees = mapState.bearingDeg, pivot = Offset(cx, cy)) {
            val arrowPath = Path().apply {
                moveTo(cx, cy - 11f)
                lineTo(cx + 8.5f, cy + 8.5f)
                lineTo(cx, cy + 4.5f)
                lineTo(cx - 8.5f, cy + 8.5f)
                close()
            }
            drawPath(arrowPath, color = Color(0xFF0284C7))
        }
    }
}
