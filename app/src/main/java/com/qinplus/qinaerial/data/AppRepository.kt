package com.qinplus.qinaerial.data

import android.content.ComponentName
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
import java.text.Collator
import java.util.Locale

object AppRepository {

    private val KNOWN_NAV_PACKAGES = listOf(
        "com.autonavi.amapauto",
        "com.autonavi.minimap",
        "com.baidu.BaiduMap.auto",
        "com.baidu.BaiduMap",
        "com.tencent.map"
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

    fun resolveNavPackage(context: Context, preferredPackage: String = ""): String? {
        val pm = context.packageManager
        if (preferredPackage.isNotBlank() && pm.getLaunchIntentForPackage(preferredPackage) != null) {
            return preferredPackage
        }
        return KNOWN_NAV_PACKAGES.firstOrNull { pm.getLaunchIntentForPackage(it) != null }
    }

    fun launchPreferredNavApp(context: Context, preferredPackage: String = "") {
        val target = resolveNavPackage(context, preferredPackage)
        if (target != null) {
            launchApp(context, target)
        } else {
            Toast.makeText(context, "未检测到已安装的导航应用（推荐高德地图/高德车机版）", Toast.LENGTH_SHORT).show()
        }
    }

    fun filterNavApps(context: Context, apps: List<AppInfo>): List<AppInfo> {
        val pm = context.packageManager
        val geoPkgs = runCatching {
            pm.queryIntentActivities(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0")), PackageManager.MATCH_ALL)
                .mapNotNull { it.activityInfo?.packageName }
                .toSet()
        }.getOrDefault(emptySet())
        val navKeys = listOf("amap", "autonavi", "baidumap", "tencent.map", "map", "navi", "地图", "导航")
        val matched = apps.filter { app ->
            val info = runCatching { pm.getApplicationInfo(app.packageName, 0) }.getOrNull()
            val byCat = info?.category == ApplicationInfo.CATEGORY_MAPS
            val hay = (app.packageName + " " + app.displayLabel).lowercase()
            byCat || app.packageName in geoPkgs || navKeys.any { hay.contains(it) }
        }
        val collator = Collator.getInstance(Locale.CHINA)
        return (if (matched.isNotEmpty()) matched else apps).sortedWith { a, b ->
            collator.compare(a.displayLabel, b.displayLabel)
        }
    }

    fun filterMusicApps(context: Context, apps: List<AppInfo>): List<AppInfo> {
        val pm = context.packageManager
        val musicKeys = listOf(
            "music", "qqmusic", "cloudmusic", "kugou", "kuwo", "ximalaya",
            "spotify", "radio", "audio", "luna", "音乐", "听书", "电台", "收音机", "喜马拉雅", "汽水", "网易云", "酷狗", "酷我"
        )
        val matched = apps.filter { app ->
            val info = runCatching { pm.getApplicationInfo(app.packageName, 0) }.getOrNull()
            val byCat = info?.category == ApplicationInfo.CATEGORY_AUDIO
            val hay = (app.packageName + " " + app.displayLabel).lowercase()
            byCat || musicKeys.any { hay.contains(it) }
        }
        val collator = Collator.getInstance(Locale.CHINA)
        return (if (matched.isNotEmpty()) matched else apps).sortedWith { a, b ->
            collator.compare(a.displayLabel, b.displayLabel)
        }
    }

    private fun tryStartUri(context: Context, uriString: String, pkg: String? = null): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (!pkg.isNullOrBlank()) setPackage(pkg)
        }
        return runCatching {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    fun launchNavigation(context: Context, shortcut: NavShortcut, preferredPackage: String = "") {
        val targetPkg = resolveNavPackage(context, preferredPackage)

        // 1. 高德车机版广播（IS_START_NAVI=1：直接开始导航回家/公司）
        val amapBroadcast = when (shortcut) {
            NavShortcut.HOME -> Intent("AUTONAVI_STANDARD_BROADCAST_RECV").apply {
                putExtra("KEY_TYPE", 10040)
                putExtra("DEST", 0)
                putExtra("IS_START_NAVI", 1)
                putExtra("SOURCE_APP", "QinAerial")
            }
            NavShortcut.COMPANY -> Intent("AUTONAVI_STANDARD_BROADCAST_RECV").apply {
                putExtra("KEY_TYPE", 10040)
                putExtra("DEST", 1)
                putExtra("IS_START_NAVI", 1)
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

        when {
            targetPkg == "com.autonavi.amapauto" -> {
                // 优先高德车机版标准 URI Scheme（单次直达并切前台，避免广播与 URI 并发冲突）
                val uris = when (shortcut) {
                    NavShortcut.HOME -> listOf("androidauto://navi2SpecialDest?sourceApplication=QinAerial&dest=home")
                    NavShortcut.COMPANY -> listOf("androidauto://navi2SpecialDest?sourceApplication=QinAerial&dest=company")
                    NavShortcut.SEARCH -> listOf(
                        "androidauto://keywordNavi?sourceApplication=QinAerial&keywords=",
                        "androidauto://search?sourceApplication=QinAerial"
                    )
                    NavShortcut.CHARGE -> listOf("androidauto://keywordNavi?sourceApplication=QinAerial&keywords=%E5%85%85%E7%94%B5%E7%AB%99")
                    NavShortcut.PARKING -> listOf("androidauto://keywordNavi?sourceApplication=QinAerial&keywords=%E5%81%9C%E8%BD%A6%E5%9C%BA")
                }
                if (uris.any { tryStartUri(context, it, targetPkg) }) return
                // 回退：发送高德车机标准广播并拉起前台
                runCatching { context.sendBroadcast(amapBroadcast) }
                launchApp(context, targetPkg)
                return
            }

            targetPkg == "com.autonavi.minimap" -> {
                // 高德地图通用版：优先 androidamap/amapuri 深度链接，失败再回退广播+拉起
                val uris = when (shortcut) {
                    NavShortcut.HOME -> listOf(
                        "androidamap://navi2SpecialDest?sourceApplication=QinAerial&dest=home",
                        "amapuri://route/plan/?sourceApplication=QinAerial&dname=%E5%AE%B6&dev=0&t=0",
                        "androidamap://poi?sourceApplication=QinAerial&keywords=%E5%AE%B6&dev=0"
                    )
                    NavShortcut.COMPANY -> listOf(
                        "androidamap://navi2SpecialDest?sourceApplication=QinAerial&dest=company",
                        "amapuri://route/plan/?sourceApplication=QinAerial&dname=%E5%85%AC%E5%8F%B8&dev=0&t=0",
                        "androidamap://poi?sourceApplication=QinAerial&keywords=%E5%85%AC%E5%8F%B8&dev=0"
                    )
                    NavShortcut.SEARCH -> listOf(
                        "androidamap://poi?sourceApplication=QinAerial&keywords=&dev=0",
                        "amapuri://poi?sourceApplication=QinAerial&keywords="
                    )
                    NavShortcut.CHARGE -> listOf("androidamap://poi?sourceApplication=QinAerial&keywords=%E5%85%85%E7%94%B5%E7%AB%99&dev=0")
                    NavShortcut.PARKING -> listOf("androidamap://poi?sourceApplication=QinAerial&keywords=%E5%81%9C%E8%BD%A6%E5%9C%BA&dev=0")
                }
                if (uris.any { tryStartUri(context, it, targetPkg) }) return
                launchApp(context, targetPkg)
                return
            }

            targetPkg != null && targetPkg.contains("baidu", ignoreCase = true) -> {
                val uris = when (shortcut) {
                    NavShortcut.HOME -> listOf("baidumap://map/navi?query=%E5%AE%B6&src=QinAerial")
                    NavShortcut.COMPANY -> listOf("baidumap://map/navi?query=%E5%85%AC%E5%8F%B8&src=QinAerial")
                    NavShortcut.SEARCH -> listOf("baidumap://map/place/search?query=&src=QinAerial")
                    NavShortcut.CHARGE -> listOf("baidumap://map/place/search?query=%E5%85%85%E7%94%B5%E7%AB%99&src=QinAerial")
                    NavShortcut.PARKING -> listOf("baidumap://map/place/search?query=%E5%81%9C%E8%BD%A6%E5%9C%BA&src=QinAerial")
                }
                if (uris.any { tryStartUri(context, it, targetPkg) }) return
                launchApp(context, targetPkg)
                return
            }

            targetPkg != null -> {
                val q = when (shortcut) {
                    NavShortcut.HOME -> "家"
                    NavShortcut.COMPANY -> "公司"
                    NavShortcut.SEARCH -> ""
                    NavShortcut.CHARGE -> "充电站"
                    NavShortcut.PARKING -> "停车场"
                }
                if (tryStartUri(context, "geo:0,0?q=${Uri.encode(q)}", targetPkg)) return
                launchApp(context, targetPkg)
                return
            }
        }

        if (!tryStartUri(context, "geo:0,0?q=")) {
            Toast.makeText(context, "未检测到已安装的导航应用（推荐高德车机版）", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 直接返回比亚迪原车桌面（如 Launcher3），不再跳转到“默认主屏幕应用”设置页
     */
    fun launchStockLauncher(context: Context) {
        HomeGuardState.markIntentionalStockVisit()
        val pm = context.packageManager
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val candidates = pm.queryIntentActivities(homeIntent, PackageManager.MATCH_ALL)
            .filter { info ->
                val ai = info.activityInfo ?: return@filter false
                val pkg = ai.packageName?.lowercase().orEmpty()
                val cls = ai.name?.lowercase().orEmpty()
                ai.exported &&
                    pkg.isNotBlank() &&
                    pkg != context.packageName.lowercase() &&
                    !pkg.contains("settings") &&
                    !cls.contains("fallbackhome") &&
                    !pkg.contains("setupwizard")
            }

        // 优先匹配原厂 Launcher3 / BYD 原车桌面
        val stock = candidates.firstOrNull { info ->
            val pkg = info.activityInfo.packageName.lowercase()
            pkg == "com.android.launcher3" || pkg.contains("byd") || pkg.contains("launcher3")
        } ?: candidates.firstOrNull { info ->
            info.activityInfo.packageName.lowercase().contains("launcher")
        } ?: candidates.firstOrNull()

        if (stock != null) {
            val stockPkg = stock.activityInfo.packageName
            val comp = ComponentName(stockPkg, stock.activityInfo.name)

            // 关键修复（Android 10 / DiLink 3.0）：
            // 当本应用已设为默认主屏幕时，携带 CATEGORY_HOME 会被系统 ActivityTaskManager 拦截回默认桌面。
            // 去掉 CATEGORY_HOME，直接以显式 ComponentName 作为普通前台页面拉起原车 Launcher3！
            val directNoHomeCat = Intent(Intent.ACTION_MAIN).apply {
                component = comp
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED or
                        Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                )
            }
            val ok1 = runCatching {
                context.startActivity(directNoHomeCat)
                true
            }.getOrDefault(false)
            if (ok1) return

            // 回退 2：尝试通过包名默认启动 Intent 拉起
            val launchIntent = pm.getLaunchIntentForPackage(stockPkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            if (launchIntent != null) {
                val ok2 = runCatching {
                    context.startActivity(launchIntent)
                    true
                }.getOrDefault(false)
                if (ok2) return
            }
        }
        // 回退 3：若车机 ROM 严格禁止非默认桌面拉起 Launcher3，则跳转系统默认主屏幕切换页
        openHomeSettings(context)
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
