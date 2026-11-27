package com.qinplus.qinaerial.map

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.qinplus.qinaerial.data.NavGuidanceState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 高德车机版标准导航广播监听器（AUTONAVI_STANDARD_BROADCAST_SEND）：
 * 无需 Root / 无需 ADB，高德在后台导航时自动同步转弯箭头、距离、路名与剩余时间到桌面顶部胶囊。
 */
object AmapGuidanceBridge {

    private val _state = MutableStateFlow(NavGuidanceState())
    val state: StateFlow<NavGuidanceState> = _state.asStateFlow()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != "AUTONAVI_STANDARD_BROADCAST_SEND") return
            val keyType = intent.getIntExtra("KEY_TYPE", -1)
            when (keyType) {
                10001 -> {
                    val segDis = intent.getIntExtra("SEG_REMAIN_DIS", 0).coerceAtLeast(0)
                    val routeDis = intent.getIntExtra("ROUTE_REMAIN_DIS", 0).coerceAtLeast(0)
                    val routeTime = intent.getIntExtra("ROUTE_REMAIN_TIME", 0).coerceAtLeast(0)
                    val nextRoad = intent.getStringExtra("NEXT_ROAD_NAME").orEmpty().trim()
                    val curRoad = intent.getStringExtra("CUR_ROAD_NAME").orEmpty().trim()
                    val iconCode = intent.getIntExtra("ICON", 9)
                    val (arrow, action) = mapTurnIcon(iconCode)
                    _state.value = NavGuidanceState(
                        isNavigating = routeDis > 0 || segDis > 0 || nextRoad.isNotBlank(),
                        turnArrow = arrow,
                        turnActionText = action,
                        nextRoadName = nextRoad,
                        currentRoadName = curRoad,
                        segRemainMeters = segDis,
                        routeRemainMeters = routeDis,
                        routeRemainSeconds = routeTime
                    )
                }
                10019 -> {
                    val extraState = intent.getIntExtra("EXTRA_STATE", -1)
                    if (extraState == 9 || extraState == 12 || extraState == 39) {
                        _state.value = NavGuidanceState()
                    }
                }
            }
        }
    }

    private var registered = false

    fun register(context: Context) {
        if (registered) return
        val filter = IntentFilter("AUTONAVI_STANDARD_BROADCAST_SEND")
        runCatching {
            ContextCompat.registerReceiver(
                context.applicationContext,
                receiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            registered = true
        }
    }

    fun unregister(context: Context) {
        if (!registered) return
        runCatching { context.applicationContext.unregisterReceiver(receiver) }
        registered = false
    }

    private fun mapTurnIcon(code: Int): Pair<String, String> = when (code) {
        2 -> "↰" to "左转"
        3 -> "↱" to "右转"
        4 -> "↖" to "向左前方行驶"
        5 -> "↗" to "向右前方行驶"
        6 -> "↙" to "向左后方行驶"
        7 -> "↘" to "向右后方行驶"
        8 -> "↶" to "左转掉头"
        9 -> "↑" to "直行"
        11, 12 -> "↻" to "进入环岛"
        15 -> "🏁" to "到达目的地"
        else -> "↑" to "沿当前道路行驶"
    }

    fun formatMeters(meters: Int): String = when {
        meters >= 1000 -> String.format("%.1f 公里", meters / 1000f)
        meters > 0 -> "${meters} 米"
        else -> ""
    }

    fun formatEta(seconds: Int): String {
        val mins = (seconds / 60).coerceAtLeast(1)
        return if (mins >= 60) "${mins / 60} 小时 ${mins % 60} 分钟" else "${mins} 分钟"
    }
}
