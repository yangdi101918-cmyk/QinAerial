package com.qinplus.qinaerial.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import com.qinplus.qinaerial.guard.HomeGuardState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppRepository {

    private val KNOWN_NAV_PACKAGES = listOf(
        "com.autonavi.amapauto",
        "com.autonavi.minimap",
        "com.baidu.BaiduMap.auto",
        "com.baidu.BaiduMap"
    )

    suspend fun loadInstalledApps(
        context: Context,
        customLabels: Map<String, String>
    ): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val selfPackage = context.packageName
        pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
            .asSequence()
            .mapNotNull { resolveInfo ->
                val pkg = resolveInfo.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == selfPackage) return@mapNotNull null
                val original = resolveInfo.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                val icon = runCatching { resolveInfo.loadIcon(pm) }.getOrNull()
                val customBmp = CustomAssetStore.loadCustomIcon(context, pkg)
                val appFlags = resolveInfo.activityInfo?.applicationInfo?.flags ?: 0
                val isSystem = (appFlags and ApplicationInfo.FLAG_SYSTEM) != 0
                AppInfo(
                    packageName = pkg,
                    originalLabel = original,
                    customLabel = customLabels[pkg],
                    icon = icon,
                    customIconBitmap = customBmp,
                    isSystemApp = isSystem
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.displayLabel.lowercase() }
            .toList()
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching {
                context.startActivity(launchIntent)
                true
            }.getOrElse {
                Toast.makeText(context, "无法启动：$packageName", Toast.LENGTH_SHORT).show()
                false
            }
        } else {
            Toast.makeText(context, "未找到该应用", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun launchNavigation(context: Context, shortcut: NavShortcut) {
        val amapBroadcast = when (shortcut) {
            NavShortcut.HOME -> Intent("AUTONAVI_STANDARD_BROADCAST_RECV").apply {
                putExtra("KEY_TYPE", 10040)
                putExtra("DEST", 0)
                putExtra("IS_START_NAVI", 0)
                putExtra("SOURCE_APP", "QinAerial")
            }
            NavShortcut.COMPANY -> Intent("AUTONAVI_STANDARD_BROADCAST_RECV").apply {
                putExtra("KEY_TYPE", 10040)
                putExtra("DEST", 1)
                putExtra("IS_START_NAVI", 0)
                putExtra("SOURCE_APP", "QinAerial")
            }
            NavShortcut.SEARCH -> Intent("AUTONAVI_STANDARD_BROADCAST_RECV").apply {
                putExtra("KEY_TYPE", 10036)
                putExtra("SOURCE_APP", "QinAerial")
            }
            NavShortcut.CHARGE -> Intent("AUTONAVI_STANDARD_BROADCAST_RECV").apply {
                putExtra("KEY_TYPE", 10036)
                putExtra("KEYWORDS", "充电站")
                putExtra("SOURCE_APP", "QinAerial")
            }
            NavShortcut.PARKING -> Intent("AUTONAVI_STANDARD_BROADCAST_RECV").apply {
                putExtra("KEY_TYPE", 10036)
                putExtra("KEYWORDS", "停车场")
                putExtra("SOURCE_APP", "QinAerial")
            }
        }

        if (context.packageManager.getLaunchIntentForPackage("com.autonavi.amapauto") != null) {
            runCatching { context.sendBroadcast(amapBroadcast) }
            launchApp(context, "com.autonavi.amapauto")
            return
        }

        val installedNav = KNOWN_NAV_PACKAGES.firstOrNull {
            context.packageManager.getLaunchIntentForPackage(it) != null
        }
        if (installedNav != null) {
            launchApp(context, installedNav)
            return
        }

        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(geoIntent) }.onFailure {
            Toast.makeText(context, "未检测到已安装的导航应用（推荐高德车机版）", Toast.LENGTH_SHORT).show()
        }
    }

    fun openSystemSettings(context: Context) {
        HomeGuardState.markIntentionalStockVisit()
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openHomeSettings(context: Context) {
        HomeGuardState.markIntentionalStockVisit()
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            openSystemSettings(context)
        }
    }

    fun openAccessibilitySettings(context: Context) {
        HomeGuardState.markIntentionalStockVisit()
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            openSystemSettings(context)
        }
    }
}
