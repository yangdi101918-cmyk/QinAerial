package com.qinplus.qinaerial.data

import android.graphics.Bitmap
import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val originalLabel: String,
    val customLabel: String? = null,
    val icon: Drawable? = null,
    val customIconBitmap: Bitmap? = null,
    val isSystemApp: Boolean = false
) {
    val displayLabel: String
        get() = customLabel?.takeIf { it.isNotBlank() } ?: originalLabel
}

data class MediaState(
    val hasPermission: Boolean = false,
    val hasActiveSession: Boolean = false,
    val title: String = "暂无播放媒体",
    val artist: String = "打开音乐应用或连接蓝牙音频",
    val album: String = "",
    val sourcePackage: String = "",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val albumArt: Bitmap? = null,
    val lyricsLine: String = "",
    val lyricsHistory: List<String> = emptyList()
)

data class BydVehicleState(
    val isConnected: Boolean = false,
    val socPercent: Int? = null,
    val evRangeKm: Int? = null,
    val fuelRangeKm: Int? = null,
    val totalMileageKm: Int? = null,
    val outsideTempC: Int? = null,
    val headlightsOn: Boolean? = null,
    val tpmsFlKpa: Int? = null,
    val tpmsFrKpa: Int? = null,
    val tpmsRlKpa: Int? = null,
    val tpmsRrKpa: Int? = null,
    val fuel50LPer100: Double? = null,
    val elec50KwhPer100: Double? = null,
    val battery12V: Double? = null,
    val isHevMode: Boolean? = null
)

enum class CarPlayPage {
    DASHBOARD,
    APPS
}

data class LiveMapState(
    val hasLocationPermission: Boolean = false,
    val hasFix: Boolean = false,
    val latWgs84: Double = 0.0,
    val lonWgs84: Double = 0.0,
    val speedKmh: Int = 0,
    val bearingDeg: Float = 0f
)

data class NavGuidanceState(
    val isNavigating: Boolean = false,
    val turnArrow: String = "↑",
    val turnActionText: String = "",
    val nextRoadName: String = "",
    val currentRoadName: String = "",
    val segRemainMeters: Int = 0,
    val routeRemainMeters: Int = 0,
    val routeRemainSeconds: Int = 0
)

enum class NavShortcut {
    HOME,
    COMPANY,
    SEARCH,
    CHARGE,
    PARKING
}
