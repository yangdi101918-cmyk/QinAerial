package com.qinplus.qinaerial.guard

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.qinplus.qinaerial.MainActivity

object HomeGuardState {
    @Volatile
    var enabled: Boolean = false

    @Volatile
    private var intentionalStockVisitUntilMs: Long = 0L

    /** 用户主动点进原厂桌面或系统设置时，30 秒内守护保持静默让路 */
    fun markIntentionalStockVisit(durationMs: Long = 30_000L) {
        intentionalStockVisitUntilMs = System.currentTimeMillis() + durationMs
    }

    fun isIntentionalVisitActive(): Boolean =
        System.currentTimeMillis() < intentionalStockVisitUntilMs
}

/**
 * 借鉴 Aerial TV 的非侵入式桌面守护（默认关闭，用户可按需开启）：
 * 仅在检测到比亚迪原厂桌面意外抢占前台时切回 QinAerial，
 * 对倒车影像/360、空调、车辆设置、通话、语音助手严格放行，绝不抢驾驶安全界面焦点。
 */
class HomeGuardService : AccessibilityService() {

    private val bydStockLauncherKeywords = listOf(
        "com.byd.launcher",
        "com.byd.dilink.launcher",
        "com.android.launcher3"
    )

    private val safetyWhitelistKeywords = listOf(
        "avm", "camera", "reverse", "parking", "radar",
        "ac", "climate", "hvac", "settings", "systemui",
        "phone", "dialer", "telecom", "voice", "speech", "ota"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!HomeGuardState.enabled || event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString()?.lowercase() ?: return
        if (pkg == packageName.lowercase()) return
        if (HomeGuardState.isIntentionalVisitActive()) return
        if (safetyWhitelistKeywords.any { pkg.contains(it) }) return

        val isStockLauncher = bydStockLauncherKeywords.any { pkg == it }
        if (isStockLauncher) {
            val backIntent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            runCatching { startActivity(backIntent) }
        }
    }

    override fun onInterrupt() = Unit
}
