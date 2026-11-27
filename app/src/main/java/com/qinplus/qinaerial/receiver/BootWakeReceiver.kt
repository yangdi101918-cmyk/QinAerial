package com.qinplus.qinaerial.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.qinplus.qinaerial.MainActivity
import com.qinplus.qinaerial.data.LauncherPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 审计修复版开机/唤醒监听：
 * 仅在用户主动开启“休眠唤醒守护”时生效，并增加 1.5 秒延迟避让刚通电即挂倒挡的场景。
 */
class BootWakeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != "android.intent.action.QUICKBOOT_POWERON"
        ) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cfg = LauncherPreferences(appContext).getCurrentConfig()
                if (!cfg.guardEnabled) return@launch
                delay(1500L)
                val launch = Intent(appContext, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { appContext.startActivity(launch) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
