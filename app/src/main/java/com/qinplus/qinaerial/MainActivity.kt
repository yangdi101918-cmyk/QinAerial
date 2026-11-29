package com.qinplus.qinaerial

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.ComponentName
import android.content.IntentFilter
import android.service.notification.NotificationListenerService
import android.os.Bundle
import android.widget.Toast
import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qinplus.qinaerial.byd.BydVehicleBridge
import com.qinplus.qinaerial.data.AppInfo
import com.qinplus.qinaerial.data.AppRepository
import com.qinplus.qinaerial.data.BydVehicleState
import com.qinplus.qinaerial.data.CustomAssetStore
import com.qinplus.qinaerial.data.LauncherConfig
import com.qinplus.qinaerial.data.LauncherPreferences
import com.qinplus.qinaerial.guard.HomeGuardState
import com.qinplus.qinaerial.map.AmapGuidanceBridge
import com.qinplus.qinaerial.map.LiveGpsTracker
import com.qinplus.qinaerial.media.MediaBridgeService
import com.qinplus.qinaerial.media.MediaStateHolder
import com.qinplus.qinaerial.server.PhoneConfigServer
import com.qinplus.qinaerial.server.QrCodeUtil
import com.qinplus.qinaerial.ui.HomeScreen
import com.qinplus.qinaerial.ui.theme.CELOSIA_WALLPAPERS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var preferences: LauncherPreferences
    private var configServer: PhoneConfigServer? = null
    @Volatile private var isForeground: Boolean = true
    private val packageRefreshTrigger = mutableLongStateOf(0L)

    // 审计修复：实时监听车机新装/卸载/更新应用，自动刷新桌面应用列表
    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            packageRefreshTrigger.longValue = System.currentTimeMillis()
        }
    }

    private val locationPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        LiveGpsTracker.start(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        preferences = LauncherPreferences(applicationContext)

        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(this, packageReceiver, pkgFilter, ContextCompat.RECEIVER_EXPORTED)
        AmapGuidanceBridge.register(this)
        if (LiveGpsTracker.hasPermission(this)) {
            LiveGpsTracker.start(this)
        }

        // 骁龙625省内存优化：PhoneConfigServer 按需启停，平时零后台监听线程

        setContent {
            val scope = rememberCoroutineScope()
            val config by preferences.configFlow.collectAsStateWithLifecycle(initialValue = LauncherConfig())
            val mediaState by MediaStateHolder.state.collectAsStateWithLifecycle()
            val liveMapState by LiveGpsTracker.state.collectAsStateWithLifecycle()
            val navGuidance by AmapGuidanceBridge.state.collectAsStateWithLifecycle()
            val assetRevision by CustomAssetStore.revision.collectAsStateWithLifecycle()
            val pkgTick = packageRefreshTrigger.longValue

            var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
            var vehicleState by remember { mutableStateOf(BydVehicleState()) }
            var statusHint by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(statusHint) {
                if (statusHint != null) {
                    delay(2000L)
                    statusHint = null
                }
            }
            var serverUrl by remember { mutableStateOf("http://${QrCodeUtil.getLocalIpAddress()}:$SERVER_PORT") }

            val effectiveDark = if (config.autoHeadlightTheme && vehicleState.headlightsOn != null) {
                vehicleState.headlightsOn == true
            } else {
                config.isDarkMode
            }

            val customWallpaper = remember(assetRevision) {
                CustomAssetStore.loadWallpaper(this@MainActivity)
            }

            LaunchedEffect(config.guardEnabled) {
                HomeGuardState.enabled = config.guardEnabled
            }

            LaunchedEffect(assetRevision, pkgTick, config.customLabels, config.appOrder) {
                val raw = AppRepository.loadInstalledApps(this@MainActivity, config.customLabels)
                apps = if (config.appOrder.isEmpty()) {
                    raw
                } else {
                    val rank = config.appOrder.withIndex().associate { it.value to it.index }
                    raw.sortedWith(compareBy<AppInfo> { rank[it.packageName] ?: Int.MAX_VALUE }.thenBy { it.displayLabel.lowercase() })
                }
                serverUrl = "http://${QrCodeUtil.getLocalIpAddress()}:$SERVER_PORT"
            }

            LaunchedEffect(Unit) {
                val realWeather = com.qinplus.qinaerial.data.WeatherRepository.fetchCurrentWeather(this@MainActivity)
                if (!realWeather.isNullOrBlank()) {
                    preferences.saveCachedWeather(realWeather)
                }
            }
            LaunchedEffect(Unit) {
                MediaStateHolder.updatePermission(
                    MediaStateHolder.isNotificationListenerEnabled(this@MainActivity)
                )
                var tick = 0
                while (true) {
                    if (isForeground) {
                        MediaStateHolder.refreshPosition()
                        if (tick % 5 == 0) {
                            vehicleState = withContext(Dispatchers.IO) {
                                BydVehicleBridge.readState(this@MainActivity)
                            }
                        }
                        tick++
                    }
                    delay(1000L)
                }
            }

            HomeScreen(
                config = config,
                effectiveDark = effectiveDark,
                customWallpaper = customWallpaper,
                apps = apps,
                mediaState = mediaState,
                liveMapState = liveMapState,
                navGuidance = navGuidance,
                vehicleState = vehicleState,
                serverUrl = serverUrl,
                onNavAction = { AppRepository.launchNavigation(this@MainActivity, it, config.preferredNavPackage) },
                onLaunchPreferredNav = { AppRepository.launchPreferredNavApp(this@MainActivity, config.preferredNavPackage) },
                onLaunchApp = { AppRepository.launchApp(this@MainActivity, it) },
                onLaunchStockLauncher = { AppRepository.launchStockLauncher(this@MainActivity) },
                onOpenHomeSettings = { AppRepository.openHomeSettings(this@MainActivity) },
                onOpenAccessibilitySettings = { AppRepository.openAccessibilitySettings(this@MainActivity) },
                onRequestMediaPermission = {
                    val ok = MediaStateHolder.openNotificationListenerSettings(this@MainActivity)
                    if (!ok) {
                        statusHint = "车机不支持直接打开通知设置，请使用甲壳虫 ADB 执行指引命令"
                    }
                },
                onRequestLocationPermission = {
                    locationPermLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                onMediaPrev = { MediaStateHolder.skipPrevious(this@MainActivity) },
                onMediaPlayPause = { MediaStateHolder.togglePlayPause(this@MainActivity) },
                onMediaNext = { MediaStateHolder.skipNext(this@MainActivity) },
                onMediaSeek = { MediaStateHolder.seekTo(it) },
                onRefreshVehicle = {
                    scope.launch {
                        vehicleState = withContext(Dispatchers.IO) {
                            BydVehicleBridge.readState(this@MainActivity)
                        }
                    }
                },
                onToggleTheme = { scope.launch { preferences.toggleDarkMode(config.isDarkMode) } },
                onToggleAutoHeadlight = { scope.launch { preferences.setAutoHeadlightTheme(it) } },
                onPhoneConfigVisibilityChanged = { visible ->
                    if (visible) {
                        if (configServer == null) {
                            configServer = PhoneConfigServer(applicationContext, preferences, SERVER_PORT).also {
                                runCatching { it.start() }
                            }
                        }
                        serverUrl = "http://${QrCodeUtil.getLocalIpAddress()}:$SERVER_PORT"
                    } else {
                        runCatching { configServer?.stop() }
                        configServer = null
                    }
                },
                onToggleGlobalMaterial = { scope.launch { preferences.setGlobalGlassMaterial(it) } },
                onToggleClearIcons = { scope.launch { preferences.setClearGlassIcons(it) } },
                onToggleFrostedCards = { scope.launch { preferences.setFrostedGlassCards(it) } },
                onToggleGuard = { scope.launch { preferences.setGuardEnabled(it) } },
                onToggleVehicleStyle = { scope.launch { preferences.toggleVehicleCardStyle(config.vehicleCardCarStyle) } },
                onToggleVehicleModule = { scope.launch { preferences.toggleVehicleModule(it) } },
                onSetEnergyMode = { toHev ->
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) {
                            BydVehicleBridge.setEnergyMode(this@MainActivity, toHev)
                        }
                        val label = if (toHev) "HEV 混动" else "EV 纯电"
                        if (ok) {
                            vehicleState = vehicleState.copy(isHevMode = toHev)
                            statusHint = "已调用比亚迪车辆接口：切换至 $label 模式"
                        } else {
                            statusHint = "当前固件限制第三方切换 $label，请使用车内实体键"
                        }
                    }
                },
                onNextWallpaper = {
                    scope.launch {
                        if (!CustomAssetStore.cycleWallpaper(this@MainActivity)) {
                            preferences.nextWallpaper(config.wallpaperIndex, CELOSIA_WALLPAPERS.size)
                        }
                    }
                },
                onToggleHidden = { scope.launch { preferences.toggleHiddenPackage(it) } },
                onTogglePinned = { scope.launch { preferences.togglePinnedPackage(it, config.pinnedPackages) } },
                onUpdateWidgetOrder = { scope.launch { preferences.saveWidgetOrder(it) } },
                onUpdateAppOrder = { scope.launch { preferences.saveAppOrder(it) } },
                onSelectNavApp = { scope.launch { preferences.savePreferredNavPackage(it) } },
                onSelectMusicApp = { scope.launch { preferences.savePreferredMusicPackage(it) } },
                onHeroModeChange = { scope.launch { preferences.saveHeroMode(it) } },
                onHeroPosChange = { scope.launch { preferences.saveHeroPos(it) } },
                onHeroSizeChange = { scope.launch { preferences.saveHeroSize(it) } },
                onHeroColorChange = { scope.launch { preferences.saveHeroColor(it) } },
                onUpdateBottomCards = { scope.launch { preferences.saveBottomCards(it) } },
                onResetBottomCards = { scope.launch { preferences.resetBottomCards() } },
                statusHint = statusHint
            )
        }
    }

    override fun onResume() {
        super.onResume()
        isForeground = true
        val granted = MediaStateHolder.isNotificationListenerEnabled(this)
        MediaStateHolder.updatePermission(granted)
        if (granted && !MediaStateHolder.state.value.hasActiveSession) {
            runCatching {
                NotificationListenerService.requestRebind(
                    ComponentName(this, MediaBridgeService::class.java)
                )
            }
        }
        if (LiveGpsTracker.hasPermission(this)) {
            LiveGpsTracker.start(this)
        }
    }

    override fun onPause() {
        isForeground = false
        super.onPause()
    }

    override fun onDestroy() {
        LiveGpsTracker.stop()
        AmapGuidanceBridge.unregister(this)
        runCatching { unregisterReceiver(packageReceiver) }
        runCatching { configServer?.stop() }
        super.onDestroy()
    }

    companion object {
        private const val SERVER_PORT = 8088
    }
}
