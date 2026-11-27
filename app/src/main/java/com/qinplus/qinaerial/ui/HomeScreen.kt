package com.qinplus.qinaerial.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyListItems
import androidx.compose.ui.platform.LocalContext
import com.qinplus.qinaerial.data.AppRepository
import java.text.Collator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinplus.qinaerial.data.AppInfo
import com.qinplus.qinaerial.data.BydVehicleState
import com.qinplus.qinaerial.data.LauncherConfig
import com.qinplus.qinaerial.data.MediaState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.qinplus.qinaerial.data.CustomAssetStore
import com.qinplus.qinaerial.data.LiveMapState
import com.qinplus.qinaerial.data.NavGuidanceState
import com.qinplus.qinaerial.data.NavShortcut
import com.qinplus.qinaerial.map.AmapGuidanceBridge
import com.qinplus.qinaerial.map.LiveGpsMapCanvas
import com.qinplus.qinaerial.media.MediaStateHolder
import com.qinplus.qinaerial.ui.components.AppIconView
import com.qinplus.qinaerial.ui.components.CarPlayDock
import com.qinplus.qinaerial.ui.components.PhoneConfigDialog
import com.qinplus.qinaerial.ui.theme.AppIcons
import com.qinplus.qinaerial.ui.theme.LiquidGlassPalette
import com.qinplus.qinaerial.ui.theme.SmoothCornerShape
import com.qinplus.qinaerial.ui.theme.adaptiveIconColorFilter
import com.qinplus.qinaerial.ui.theme.adaptiveWallpaperColorFilter
import com.qinplus.qinaerial.ui.theme.liquidGlassCard
import com.qinplus.qinaerial.ui.theme.liquidGlassPalette
import com.qinplus.qinaerial.ui.theme.wallpaperBrush
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    config: LauncherConfig,
    effectiveDark: Boolean,
    customWallpaper: Bitmap?,
    apps: List<AppInfo>,
    mediaState: MediaState,
    liveMapState: LiveMapState,
    navGuidance: NavGuidanceState,
    vehicleState: BydVehicleState,
    serverUrl: String,
    onNavAction: (NavShortcut) -> Unit,
    onLaunchPreferredNav: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onLaunchStockLauncher: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onRequestMediaPermission: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeek: (Long) -> Unit,
    onRefreshVehicle: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleAutoHeadlight: (Boolean) -> Unit,
    onPhoneConfigVisibilityChanged: (Boolean) -> Unit,
    onToggleGlobalMaterial: (Boolean) -> Unit,
    onToggleClearIcons: (Boolean) -> Unit,
    onToggleFrostedCards: (Boolean) -> Unit,
    onToggleGuard: (Boolean) -> Unit,
    onToggleVehicleStyle: () -> Unit,
    onToggleVehicleModule: (String) -> Unit,
    onSetEnergyMode: (Boolean) -> Unit,
    onNextWallpaper: () -> Unit,
    onToggleHidden: (String) -> Unit,
    onTogglePinned: (String) -> Unit,
    onUpdateWidgetOrder: (List<String>) -> Unit,
    onUpdateAppOrder: (List<String>) -> Unit,
    onSelectNavApp: (String) -> Unit,
    onSelectMusicApp: (String) -> Unit,
    statusHint: String? = null
) {
    val palette = remember(effectiveDark, config.frostedGlassCards) {
        liquidGlassPalette(effectiveDark, config.frostedGlassCards)
    }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val pagerScope = rememberCoroutineScope()
    var showPhoneConfig by remember { mutableStateOf(false) }
    var appsManageMode by remember { mutableStateOf(false) }
    var cardPickerType by remember { mutableStateOf<String?>(null) } // "nav" | "music"
    var cardPickerShowAll by remember { mutableStateOf(false) }
    var showMediaPermissionGuide by remember { mutableStateOf(false) }
    var showWallpaperGallery by remember { mutableStateOf(false) }
    val ctx = LocalContext.current

    // 审计修复：拦截返回键，绝不会在主页误触返回键退出回原厂桌面
    BackHandler(enabled = true) {
        when {
            showPhoneConfig -> { showPhoneConfig = false; onPhoneConfigVisibilityChanged(false) }
            showWallpaperGallery -> showWallpaperGallery = false
            showMediaPermissionGuide -> showMediaPermissionGuide = false
            cardPickerType != null -> cardPickerType = null
            appsManageMode -> appsManageMode = false
            pagerState.currentPage != 0 -> pagerScope.launch { pagerState.animateScrollToPage(0, animationSpec = spring(dampingRatio = 0.96f, stiffness = 240f)) }
            else -> Unit
        }
    }

    val visibleApps = remember(apps, config.hiddenPackages) {
        apps.filterNot { it.packageName in config.hiddenPackages }
    }
    val pinnedApps = remember(apps, config.pinnedPackages) {
        val map = apps.associateBy { it.packageName }
        config.pinnedPackages.mapNotNull { map[it] }
    }

    var nowText by remember { mutableStateOf(formatTime()) }
    // 骁龙625省电优化：对齐整分钟刷新时钟，减少 60 倍无效重组
    LaunchedEffect(Unit) {
        while (true) {
            nowText = formatTime()
            val remainMs = 60_000L - (System.currentTimeMillis() % 60_000L)
            delay(remainMs.coerceAtLeast(1000L))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(wallpaperBrush(config.wallpaperIndex, effectiveDark))
    ) {
        if (customWallpaper != null) {
            val wallFilter = remember(effectiveDark) { adaptiveWallpaperColorFilter(effectiveDark) }
            Image(
                bitmap = remember(customWallpaper) { customWallpaper.asImageBitmap() },
                contentDescription = "自定义壁纸",
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                colorFilter = wallFilter,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 严格通过 statusBarsPadding + navigationBarsPadding 完整保留比亚迪原厂顶部栏与底部空调栏
        // 外层 Column 将底部 3 圆点置于整体下方，使左侧 Dock 与右侧页面顶底 100% 齐平
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 左侧经典 CarPlay 竖排液态玻璃 Dock
            CarPlayDock(
                nowText = nowText,
                recentApps = pinnedApps.ifEmpty { visibleApps },
                clearGlassIcons = config.clearGlassIcons,
                isDark = effectiveDark,
                palette = palette,
                onLaunchApp = onLaunchApp,
                onOpenPhoneConfig = { onPhoneConfigVisibilityChanged(true); showPhoneConfig = true },
                onCyclePage = {
                    pagerScope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1) % 2, animationSpec = spring(dampingRatio = 0.96f, stiffness = 240f)) }
                }
            )

            // 右侧主内容区
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 原生阻尼弹簧物理滑页（dampingRatio=0.80 微回弹 + 纯 GPU graphicsLayer 景深缩放，骁龙625 稳60fps）
                var isDraggingApp by remember { mutableStateOf(false) }
                val springFling = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = spring(dampingRatio = 0.96f, stiffness = 240f)
                )
                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 12.dp,
                    userScrollEnabled = !isDraggingApp,
                    flingBehavior = springFling,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                                    .absoluteValue.coerceIn(0f, 1f)
                                val smoothOffset = pageOffset * pageOffset * (3f - 2f * pageOffset)
                                val s = lerp(1f, 0.945f, smoothOffset)
                                scaleX = s
                                scaleY = s
                                alpha = lerp(1f, 0.58f, smoothOffset)
                            }
                    ) {
                    when (page) {
                        0 -> {
                            val activeNavApp = remember(apps, config.preferredNavPackage) {
                                apps.firstOrNull { it.packageName == config.preferredNavPackage }
                                    ?: apps.firstOrNull { it.packageName == "com.autonavi.amapauto" }
                                    ?: apps.firstOrNull { it.packageName == "com.autonavi.minimap" }
                                    ?: apps.firstOrNull { it.packageName.contains("baidu", true) && it.packageName.contains("map", true) }
                            }
                            DashboardContent(
                                palette = palette,
                                isDark = effectiveDark,
                                clearGlassIcons = config.clearGlassIcons,
                                mediaState = mediaState,
                                liveMapState = liveMapState,
                                navGuidance = navGuidance,
                                activeNavApp = activeNavApp,
                                onRequestLocationPermission = onRequestLocationPermission,
                                activeNavLabel = activeNavApp?.displayLabel ?: "高德车机版",
                                preferredMusicPackage = config.preferredMusicPackage,
                                onNavAction = onNavAction,
                                onLaunchPreferredNav = onLaunchPreferredNav,
                                onLaunchApp = onLaunchApp,
                                onLongPressNavCard = { cardPickerShowAll = false; cardPickerType = "nav" },
                                onLongPressMusicCard = { cardPickerShowAll = false; cardPickerType = "music" },
                                onOpenMediaPermissionGuide = { showMediaPermissionGuide = true },
                                onMediaPrev = onMediaPrev,
                                onMediaPlayPause = onMediaPlayPause,
                                onMediaNext = onMediaNext,
                                onMediaSeek = onMediaSeek,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        else -> AppsGridContent(
                            apps = if (appsManageMode) apps else visibleApps,
                            hiddenPackages = config.hiddenPackages,
                            pinnedPackages = config.pinnedPackages,
                            manageMode = appsManageMode,
                            clearGlassIcons = config.clearGlassIcons,
                            isDark = effectiveDark,
                            palette = palette,
                            onToggleManage = { appsManageMode = !appsManageMode },
                            onOpenPhoneConfig = { onPhoneConfigVisibilityChanged(true); showPhoneConfig = true },
                            onLaunchStockLauncher = onLaunchStockLauncher,
                            onLaunchApp = onLaunchApp,
                            onTogglePinned = onTogglePinned,
                            onToggleHidden = onToggleHidden,
                            onUpdateAppOrder = onUpdateAppOrder,
                            onDraggingChanged = { isDraggingApp = it },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    }
                }

            }
        }
            // 底部极简 2 圆点页码指示器（位于 Dock 与页面整体下方，确保左右底边完全对齐）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(2) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(6.dp)
                            .width(if (active) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) palette.accent else palette.secondaryText.copy(alpha = 0.4f))
                            .clickable { pagerScope.launch { pagerState.animateScrollToPage(idx, animationSpec = spring(dampingRatio = 0.96f, stiffness = 240f)) } }
                    )
                }
            }
        }

        // 顶部无底色纯文字状态提示（位于顶部安全区边缘，不遮挡下方卡片内容）
        if (!statusHint.isNullOrBlank()) {
            Text(
                text = statusHint,
                color = palette.primaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 1.dp)
            )
        }

        if (cardPickerType != null) {
            val isNavPicker = cardPickerType == "nav"
            val activePkg = if (isNavPicker) config.preferredNavPackage else config.preferredMusicPackage
            val candidates = remember(apps, cardPickerType, cardPickerShowAll) {
                if (cardPickerShowAll) {
                    val col = Collator.getInstance(Locale.CHINA)
                    apps.sortedWith { a, b -> col.compare(a.displayLabel, b.displayLabel) }
                } else if (isNavPicker) {
                    AppRepository.filterNavApps(ctx, apps)
                } else {
                    AppRepository.filterMusicApps(ctx, apps)
                }
            }
            val dialogBg = if (effectiveDark) Color(0xEE141E33) else Color(0xF6F8FAFC)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable { cardPickerType = null }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.46f)
                        .fillMaxHeight(0.84f)
                        .clip(SmoothCornerShape(26.dp, 0.6f))
                        .background(dialogBg)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isNavPicker) "选择导航应用" else "选择音乐应用",
                                color = palette.primaryText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "已抓取车机同类应用 · 按首字母排列",
                                color = palette.secondaryText,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(SmoothCornerShape(10.dp, 0.6f))
                                .background(palette.innerSurface)
                                .clickable { cardPickerShowAll = !cardPickerShowAll }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (cardPickerShowAll) "仅看同类" else "全部应用",
                                color = palette.primaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        lazyListItems(candidates, key = { it.packageName }) { app ->
                            val isSelected = app.packageName == activePkg
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(SmoothCornerShape(16.dp, 0.6f))
                                    .background(if (isSelected) palette.accent.copy(alpha = 0.20f) else palette.innerSurface)
                                    .clickable {
                                        if (isNavPicker) onSelectNavApp(app.packageName) else onSelectMusicApp(app.packageName)
                                        cardPickerType = null
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AppIconView(app = app, sizeDp = 38, clearGlassStyle = config.clearGlassIcons, isDark = effectiveDark)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.displayLabel, color = palette.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(app.packageName, color = palette.secondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (isSelected) {
                                    Text("当前", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showMediaPermissionGuide) {
            val clipboard = LocalClipboardManager.current
            val adbCmd = remember(ctx) { MediaStateHolder.adbGrantCommand(ctx) }
            var copied by remember { mutableStateOf(false) }
            val dialogBg = if (effectiveDark) Color(0xF011192A) else Color(0xF5FFFFFF)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable { showMediaPermissionGuide = false }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.58f)
                        .clip(SmoothCornerShape(26.dp, 0.6f))
                        .background(dialogBg)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "开启音乐封面 / 进度 / 歌词同步（DiLink 3.0 专属指引）",
                        color = palette.primaryText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "比亚迪 DiLink 3.0 隐藏了系统「通知使用权」开关，直接跳转会提示“多媒体系统不支持该操作”。切歌/播放按钮当前已可直接使用；如需同步专辑封面、进度条与歌词，在甲壳虫 ADB 实用工具（127.0.0.1:5555）命令行里执行下面这一句即可永久授权：",
                        color = palette.secondaryText,
                        fontSize = 12.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SmoothCornerShape(14.dp, 0.6f))
                            .background(palette.innerSurface)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = adbCmd,
                            color = palette.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(SmoothCornerShape(14.dp, 0.6f))
                                .background(palette.accent)
                                .clickable {
                                    clipboard.setText(AnnotatedString(adbCmd))
                                    copied = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (copied) "已复制命令" else "复制 ADB 命令",
                                color = palette.accentOnColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(SmoothCornerShape(14.dp, 0.6f))
                                .background(palette.innerSurface)
                                .clickable { onRequestMediaPermission() }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("尝试打开系统设置", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(SmoothCornerShape(14.dp, 0.6f))
                                .background(palette.innerSurface)
                                .clickable { showMediaPermissionGuide = false }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("关闭", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (showWallpaperGallery) {
            var galleryRefreshTick by remember { mutableStateOf(0) }
            val wpFiles = remember(showWallpaperGallery, customWallpaper, galleryRefreshTick) {
                CustomAssetStore.listWallpapers(ctx)
            }
            val currentActiveName = remember(showWallpaperGallery, customWallpaper, galleryRefreshTick) {
                CustomAssetStore.getActiveWallpaperName(ctx)
            }
            var selectedName by remember(wpFiles, currentActiveName) {
                mutableStateOf(currentActiveName ?: wpFiles.firstOrNull()?.name)
            }
            val previewBmp = remember(selectedName, customWallpaper, galleryRefreshTick) {
                selectedName?.let { CustomAssetStore.loadWallpaperByName(ctx, it, 640)?.asImageBitmap() }
            }
            val dialogBg = if (effectiveDark) Color(0xF211192A) else Color(0xF7FFFFFF)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable { showWallpaperGallery = false }
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .fillMaxHeight(0.88f)
                        .clip(SmoothCornerShape(26.dp, 0.6f))
                        .background(dialogBg)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "壁纸设置 · 单张选择与昼夜对比",
                                color = palette.primaryText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "已上传 ${wpFiles.size} / ${CustomAssetStore.MAX_CUSTOM_WALLPAPERS} 张壁纸 · 左侧白天浅色原彩 / 右侧夜晚深色自动防眩光",
                                color = palette.secondaryText,
                                fontSize = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(SmoothCornerShape(12.dp, 0.6f))
                                .background(palette.innerSurface)
                                .clickable { showWallpaperGallery = false }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text("完成", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // 上半部分：白天浅色模式 vs 夜晚深色模式 实时左右分屏对比预览
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(SmoothCornerShape(18.dp, 0.6f))
                                .background(wallpaperBrush(config.wallpaperIndex, isDark = false))
                        ) {
                            if (previewBmp != null) {
                                Image(
                                    bitmap = previewBmp,
                                    contentDescription = "白天浅色壁纸预览",
                                    contentScale = ContentScale.Crop,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                                    .clip(SmoothCornerShape(10.dp, 0.6f))
                                    .background(Color(0xD9FFFFFF))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("白天浅色模式", color = Color(0xFF0F172A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .clip(SmoothCornerShape(12.dp, 0.6f))
                                    .background(Color(0xCCFFFFFF))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("浅色磨砂卡片 · 清晰通透", color = Color(0xFF0F172A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(SmoothCornerShape(18.dp, 0.6f))
                                .background(wallpaperBrush(config.wallpaperIndex, isDark = true))
                        ) {
                            if (previewBmp != null) {
                                val nightFilter = remember { adaptiveWallpaperColorFilter(true) }
                                Image(
                                    bitmap = previewBmp,
                                    contentDescription = "夜晚深色壁纸预览",
                                    contentScale = ContentScale.Crop,
                                    filterQuality = FilterQuality.High,
                                    colorFilter = nightFilter,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                                    .clip(SmoothCornerShape(10.dp, 0.6f))
                                    .background(Color(0xCC0F172A))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("夜晚深色模式", color = Color(0xFFF8FAFC), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .clip(SmoothCornerShape(12.dp, 0.6f))
                                    .background(Color(0xB80F172A))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("深色磨砂卡片 · 夜间护眼防眩光", color = Color(0xFFF8FAFC), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // 下半部分：已上传壁纸缩略图单张选择栏
                    if (wpFiles.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().height(76.dp)
                        ) {
                            lazyListItems(wpFiles, key = { it.name }) { file ->
                                val thumb = remember(file.name) {
                                    CustomAssetStore.loadWallpaperByName(ctx, file.name, 220)?.asImageBitmap()
                                }
                                val isSel = file.name == selectedName
                                val isCur = file.name == currentActiveName
                                Box(
                                    modifier = Modifier
                                        .width(126.dp)
                                        .fillMaxHeight()
                                        .clip(SmoothCornerShape(14.dp, 0.6f))
                                        .background(if (isSel) palette.accent else palette.innerSurface)
                                        .clickable {
                                            selectedName = file.name
                                            CustomAssetStore.setActiveWallpaperName(ctx, file.name)
                                            galleryRefreshTick++
                                        }
                                        .padding(if (isSel) 2.5.dp else 0.dp)
                                ) {
                                    if (thumb != null) {
                                        Image(
                                            bitmap = thumb,
                                            contentDescription = file.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(SmoothCornerShape(12.dp, 0.6f))
                                        )
                                    }
                                    if (isCur) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(5.dp)
                                                .clip(SmoothCornerShape(8.dp, 0.6f))
                                                .background(palette.accent)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("使用中", color = palette.accentOnColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 底部操作按钮行
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (selectedName != null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(SmoothCornerShape(14.dp, 0.6f))
                                    .background(palette.accent)
                                    .clickable {
                                        selectedName?.let {
                                            CustomAssetStore.setActiveWallpaperName(ctx, it)
                                            galleryRefreshTick++
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (selectedName == currentActiveName) "当前已设为桌面壁纸" else "设为当前单张壁纸",
                                    color = palette.accentOnColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .height(42.dp)
                                    .clip(SmoothCornerShape(14.dp, 0.6f))
                                    .background(palette.innerSurface)
                                    .clickable {
                                        selectedName?.let {
                                            CustomAssetStore.deleteWallpaper(ctx, it)
                                            selectedName = null
                                            galleryRefreshTick++
                                        }
                                    }
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("删除此张", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(SmoothCornerShape(14.dp, 0.6f))
                                .background(palette.innerSurface)
                                .clickable {
                                    CustomAssetStore.deleteWallpaper(ctx, null)
                                    selectedName = null
                                    galleryRefreshTick++
                                    onNextWallpaper()
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("切换内置壁纸", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (showPhoneConfig) {
            PhoneConfigDialog(
                serverUrl = serverUrl,
                isDarkMode = effectiveDark,
                autoHeadlightTheme = config.autoHeadlightTheme,
                clearGlassIcons = config.clearGlassIcons,
                frostedGlassCards = config.frostedGlassCards,
                guardEnabled = config.guardEnabled,
                palette = palette,
                onToggleTheme = onToggleTheme,
                onToggleAutoHeadlight = onToggleAutoHeadlight,
                onToggleGlobalMaterial = onToggleGlobalMaterial,
                onToggleClearIcons = onToggleClearIcons,
                onToggleFrostedCards = onToggleFrostedCards,
                onToggleGuard = onToggleGuard,
                onNextBuiltinWallpaper = { showPhoneConfig = false; onPhoneConfigVisibilityChanged(false); showWallpaperGallery = true },
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onOpenHomeSettings = onOpenHomeSettings,
                onDismiss = { showPhoneConfig = false; onPhoneConfigVisibilityChanged(false) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DashboardContent(
    palette: LiquidGlassPalette,
    isDark: Boolean,
    clearGlassIcons: Boolean,
    mediaState: MediaState,
    liveMapState: LiveMapState,
    navGuidance: NavGuidanceState,
    activeNavApp: AppInfo?,
    onRequestLocationPermission: () -> Unit,
    activeNavLabel: String,
    preferredMusicPackage: String,
    onNavAction: (NavShortcut) -> Unit,
    onLaunchPreferredNav: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onLongPressNavCard: () -> Unit,
    onLongPressMusicCard: () -> Unit,
    onOpenMediaPermissionGuide: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showLyrics by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 左侧 7/12：导航大卡（42.dp 同心大圆角 = 底部 28.dp 跑道圆按钮 + 14.dp 内边距，与左侧 43.dp 跑道 Dock 与右侧音乐卡完全协调）
        Box(
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight()
                .liquidGlassCard(palette = palette, cornerRadius = 42.dp)
                .clickable(onClick = onLaunchPreferredNav)
        ) {
            if (liveMapState.hasFix) {
                LiveGpsMapCanvas(mapState = liveMapState, isDark = isDark)
            } else {
                MapSchematicCanvas(isDark = isDark)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .height(56.dp)
                            .liquidGlassCard(palette = palette, cornerRadius = 28.dp)
                            .combinedClickable(
                                onClick = onLaunchPreferredNav,
                                onLongClick = onLongPressNavCard
                            )
                            .padding(horizontal = 16.dp)
                    ) {
                        if (navGuidance.isNavigating) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = navGuidance.turnArrow,
                                    color = palette.accent,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                val distTxt = AmapGuidanceBridge.formatMeters(navGuidance.segRemainMeters)
                                val titleLine = if (distTxt.isNotBlank()) "${distTxt}后${navGuidance.turnActionText}" else navGuidance.turnActionText
                                Text(
                                    text = titleLine.ifBlank { "正在导航 · $activeNavLabel" },
                                    color = palette.primaryText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val remainTxt = buildString {
                                    if (navGuidance.nextRoadName.isNotBlank()) append("进入${navGuidance.nextRoadName}")
                                    if (navGuidance.routeRemainMeters > 0) {
                                        if (isNotEmpty()) append(" · ")
                                        append("剩 ${AmapGuidanceBridge.formatMeters(navGuidance.routeRemainMeters)}")
                                    }
                                    if (navGuidance.routeRemainSeconds > 0) {
                                        if (isNotEmpty()) append(" / ")
                                        append(AmapGuidanceBridge.formatEta(navGuidance.routeRemainSeconds))
                                    }
                                }.ifBlank { "高德导航联动中 · 长按切换地图" }
                                Text(
                                    text = remainTxt,
                                    color = palette.secondaryText,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            if (activeNavApp != null) {
                                AppIconView(
                                    app = activeNavApp,
                                    sizeDp = 34,
                                    clearGlassStyle = clearGlassIcons,
                                    isDark = isDark
                                )
                            }
                            Column {
                                Text(
                                    text = "快捷导航 · $activeNavLabel",
                                    color = palette.primaryText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (liveMapState.hasFix) "实时 GPS 定位中 · 长按切换地图" else "点击卡片打开地图 · 长按切换地图",
                                    color = palette.secondaryText,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    }

                    // 右上角：与左上角导航胶囊等高的 56.dp 正圆车速表（28.dp 半径 + 14.dp 内边距 = 42.dp 严格同心）
                    if (liveMapState.hasLocationPermission) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .liquidGlassCard(palette = palette, cornerRadius = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (liveMapState.hasFix) "${liveMapState.speedKmh}" else "--",
                                    color = palette.primaryText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 19.sp
                                )
                                Text(
                                    text = if (liveMapState.hasFix) "km/h" else "GPS",
                                    color = palette.secondaryText,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 10.sp
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .liquidGlassCard(palette = palette, cornerRadius = 28.dp)
                                .clickable(onClick = onRequestLocationPermission),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "定位",
                                    color = palette.accent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 15.sp
                                )
                                Text(
                                    text = "开启",
                                    color = palette.secondaryText,
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp
                                )
                            }
                        }
                    }
                }

                // 底部等高跑道圆导航三键（56.dp 高 / 28.dp 跑道圆，严格同心于 42.dp 外框；回家/公司优先居左且主视觉更突出）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(56.dp)
                            .clip(SmoothCornerShape(28.dp, 0.6f))
                            .background(palette.accent)
                            .clickable { onNavAction(NavShortcut.HOME) }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Home, "回家", tint = palette.accentOnColor, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("回家", color = palette.accentOnColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .height(56.dp)
                            .clip(SmoothCornerShape(28.dp, 0.6f))
                            .background(palette.accent.copy(alpha = 0.22f))
                            .clickable { onNavAction(NavShortcut.COMPANY) }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(AppIcons.Work, "公司", tint = palette.accent, modifier = Modifier.size(21.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("公司", color = palette.primaryText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .liquidGlassCard(palette = palette, cornerRadius = 28.dp)
                            .clickable { onNavAction(NavShortcut.SEARCH) }
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Search, "搜索", tint = palette.secondaryText, modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("搜索目的地", color = palette.primaryText, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // 右侧 5/12：Apple Music 风格沉浸式音乐大卡（无论昼夜始终深色专辑氛围底 + 纯白高亮歌词与控件，42.dp 同心大圆角）
        val musicPalette = remember { liquidGlassPalette(isDark = true, frostedCards = true) }
        Box(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight()
                .liquidGlassCard(palette = musicPalette, cornerRadius = 42.dp)
                .background(Color(0xC8111827))
        ) {
            // 若有真实专辑封面，底层叠加一层柔和的深色专辑氛围弥散光晕
            val ambientArtBitmap = remember(mediaState.albumArt) {
                mediaState.albumArt?.asImageBitmap()
            }
            if (ambientArtBitmap != null) {
                Image(
                    bitmap = ambientArtBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.28f,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (!showLyrics) {
                    // 状态一：专辑封面模式（上方居中大正方形封面 + 中部左歌名歌手/右圆形按钮）
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(1f)
                                .clip(SmoothCornerShape(22.dp, 0.6f))
                                .background(musicPalette.innerSurface)
                                .combinedClickable(
                                    onClick = { showLyrics = true },
                                    onLongClick = onLongPressMusicCard
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (ambientArtBitmap != null) {
                                Image(
                                    bitmap = ambientArtBitmap,
                                    contentDescription = "专辑封面",
                                    contentScale = ContentScale.Crop,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(AppIcons.MusicNote, "专辑封面", tint = musicPalette.accent, modifier = Modifier.size(54.dp))
                            }
                        }
                    }

                    // 歌名 / 歌手 + 右侧圆形快捷切换按钮
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .combinedClickable(
                                    onClick = {
                                        val targetPkg = preferredMusicPackage.ifBlank { mediaState.sourcePackage }
                                        if (targetPkg.isNotEmpty()) onLaunchApp(targetPkg)
                                    },
                                    onLongClick = onLongPressMusicCard
                                )
                        ) {
                            Text(
                                text = if (mediaState.hasActiveSession) mediaState.title else "音乐播放卡片",
                                color = musicPalette.primaryText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (mediaState.hasActiveSession) mediaState.artist else "长按切换音乐应用",
                                color = musicPalette.secondaryText,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (!mediaState.hasPermission) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(musicPalette.accent.copy(alpha = 0.22f))
                                        .clickable(onClick = onOpenMediaPermissionGuide),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("权", color = musicPalette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }


                        }
                    }
                } else {
                    // 状态二：Apple Music 歌词模式（顶部小封面+歌名歌手+圆钮 / 中部大号左对齐粗体歌词）
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .combinedClickable(
                                    onClick = { showLyrics = false },
                                    onLongClick = onLongPressMusicCard
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(SmoothCornerShape(11.dp, 0.6f))
                                    .background(musicPalette.innerSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                if (ambientArtBitmap != null) {
                                    Image(
                                        bitmap = ambientArtBitmap,
                                        contentDescription = "小封面",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(AppIcons.MusicNote, "封面", tint = musicPalette.accent, modifier = Modifier.size(22.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (mediaState.hasActiveSession) mediaState.title else "音乐播放卡片",
                                    color = musicPalette.primaryText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (mediaState.hasActiveSession) mediaState.artist else "长按切换音乐应用",
                                    color = musicPalette.secondaryText,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (!mediaState.hasPermission) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(musicPalette.accent.copy(alpha = 0.22f))
                                        .clickable(onClick = onOpenMediaPermissionGuide),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("权", color = musicPalette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }


                        }
                    }

                    // 左对齐大号粗体歌词流（无多余内框，视觉呼吸感拉满）
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { showLyrics = false },
                                onLongClick = onLongPressMusicCard
                            )
                            .padding(vertical = 10.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val rawCurrent = mediaState.lyricsLine.ifBlank { mediaState.lyricsHistory.lastOrNull().orEmpty() }
                        val splitLines = rawCurrent.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                        val currentLyric = splitLines.firstOrNull().orEmpty()
                        val nextLyric = splitLines.getOrNull(1).orEmpty()
                        val prevLyric = mediaState.lyricsHistory.dropLast(1).lastOrNull()
                            ?.substringBefore("\n")
                            ?.trim()
                            .orEmpty()
                        if (currentLyric.isNotBlank()) {
                            // 遵循《UI动效十二法则》+《UX动画设计指南》：
                            // 逐行持久化节点平滑上移 + 第2行->第1行从大到小缩放(1.0->0.833) + 第3行->第2行从小到大放大(0.833->1.0)
                            // 非对称标准曲线 CubicBezier(0.4, 0.0, 0.2, 1.0) · 420ms 平板节奏 · 25ms 跟随重叠交错 · 零多余弹跳
                            val uxStandardCurve = remember { CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f) }
                            val trackKey = "${mediaState.title}|${mediaState.artist}"
                            val lineNodes = remember(trackKey) { mutableStateListOf<Pair<Long, String>>() }
                            var seqId by remember(trackKey) { mutableStateOf(0L) }
                            LaunchedEffect(trackKey, currentLyric, nextLyric, prevLyric) {
                                if (lineNodes.isEmpty()) {
                                    if (prevLyric.isNotBlank()) lineNodes.add(++seqId to prevLyric)
                                    lineNodes.add(++seqId to currentLyric)
                                    if (nextLyric.isNotBlank()) lineNodes.add(++seqId to nextLyric)
                                } else {
                                    val existingIdx = lineNodes.indexOfLast { it.second == currentLyric }
                                    if (existingIdx < 0) {
                                        lineNodes.add(++seqId to currentLyric)
                                    }
                                    if (nextLyric.isNotBlank() && lineNodes.lastOrNull()?.second != nextLyric) {
                                        lineNodes.add(++seqId to nextLyric)
                                    }
                                    while (lineNodes.size > 5) lineNodes.removeAt(0)
                                }
                            }
                            val activeNodeIdx = lineNodes.indexOfLast { it.second == currentLyric }.coerceAtLeast(0)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(156.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val slotHeightDp = 46f
                                lineNodes.forEachIndexed { idx, (nodeId, text) ->
                                    val relSlot = idx - activeNodeIdx
                                    val staggerMs = ((relSlot + 1).coerceIn(0, 3)) * 25
                                    val targetY = (relSlot * slotHeightDp).dp
                                    val targetScale = when (relSlot) {
                                        0 -> 1.0f      // 第2行当前句：24sp (1.0x)
                                        else -> 0.833f // 第1/3行：20sp (20/24 = 0.833x)
                                    }
                                    val targetAlpha = when (relSlot) {
                                        0 -> 1.0f
                                        -1, 1 -> 0.35f
                                        else -> 0f
                                    }
                                    key(nodeId) {
                                        val animY by animateDpAsState(
                                            targetValue = targetY,
                                            animationSpec = tween(durationMillis = 420, delayMillis = staggerMs, easing = uxStandardCurve),
                                            label = "lyric_y"
                                        )
                                        val animScale by animateFloatAsState(
                                            targetValue = targetScale,
                                            animationSpec = tween(durationMillis = 420, delayMillis = staggerMs, easing = uxStandardCurve),
                                            label = "lyric_scale"
                                        )
                                        val animAlpha by animateFloatAsState(
                                            targetValue = targetAlpha,
                                            animationSpec = tween(durationMillis = 380, delayMillis = staggerMs, easing = uxStandardCurve),
                                            label = "lyric_alpha"
                                        )
                                        if (animAlpha > 0.01f) {
                                            Text(
                                                text = text,
                                                color = musicPalette.primaryText,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                lineHeight = 30.sp,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .graphicsLayer {
                                                        translationY = animY.toPx()
                                                        scaleX = animScale
                                                        scaleY = animScale
                                                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                                                        alpha = animAlpha
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = if (mediaState.hasPermission) "等待音乐歌词推送" else "开启同步显示实时歌词",
                                color = musicPalette.primaryText,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (mediaState.hasPermission) {
                                    "请在音乐 App 设置中开启「车载/蓝牙歌词」"
                                } else {
                                    "点击右上角「权」查看 DiLink 3.0 一键授权命令"
                                },
                                color = musicPalette.secondaryText,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // 极简进度条 + 左已播时间 / 中品质标签 / 右剩余时间（Apple Music 风格）
                Column(modifier = Modifier.fillMaxWidth()) {
                    val hasDuration = mediaState.durationMs > 0L
                    var isDragging by remember { mutableStateOf(false) }
                    var dragFraction by remember { mutableStateOf(0f) }
                    val liveFraction = if (hasDuration) {
                        (mediaState.positionMs.coerceIn(0L, mediaState.durationMs).toFloat() / mediaState.durationMs.toFloat())
                    } else 0f
                    val displayPos = if (isDragging && hasDuration) (dragFraction * mediaState.durationMs).toLong() else mediaState.positionMs
                    val remainMs = if (hasDuration) (mediaState.durationMs - displayPos).coerceAtLeast(0L) else 0L

                    Slider(
                        value = if (isDragging) dragFraction else liveFraction,
                        enabled = hasDuration,
                        onValueChange = { frac ->
                            isDragging = true
                            dragFraction = frac
                        },
                        onValueChangeFinished = {
                            if (hasDuration) {
                                onMediaSeek((dragFraction * mediaState.durationMs).toLong())
                            }
                            isDragging = false
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = musicPalette.primaryText,
                            activeTrackColor = musicPalette.primaryText.copy(alpha = 0.90f),
                            inactiveTrackColor = musicPalette.primaryText.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier.height(22.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatDuration(displayPos),
                            color = musicPalette.secondaryText,
                            fontSize = 11.sp
                        )

                        Text(
                            text = if (hasDuration) "-${formatDuration(remainMs)}" else if (mediaState.isPlaying) "播放中" else "00:00",
                            color = musicPalette.secondaryText,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // 无底框纯净大号播放三键（Apple Music 风格：上一曲 · 播放暂停 · 下一曲）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onMediaPrev),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(AppIcons.SkipPrevious, "上一首", tint = musicPalette.primaryText, modifier = Modifier.size(34.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onMediaPlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (mediaState.isPlaying) AppIcons.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "播放暂停",
                            tint = musicPalette.primaryText,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onMediaNext),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(AppIcons.SkipNext, "下一首", tint = musicPalette.primaryText, modifier = Modifier.size(34.dp))
                    }
                }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.CHINA, "%02d:%02d", min, sec)
}

@Composable
private fun AppsGridContent(
    apps: List<AppInfo>,
    hiddenPackages: Set<String>,
    pinnedPackages: List<String>,
    manageMode: Boolean,
    clearGlassIcons: Boolean,
    isDark: Boolean,
    palette: LiquidGlassPalette,
    onToggleManage: () -> Unit,
    onOpenPhoneConfig: () -> Unit,
    onLaunchStockLauncher: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onTogglePinned: (String) -> Unit,
    onToggleHidden: (String) -> Unit,
    onUpdateAppOrder: (List<String>) -> Unit,
    onDraggingChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val currentOnUpdateAppOrder by rememberUpdatedState(onUpdateAppOrder)
    val currentOnDraggingChanged by rememberUpdatedState(onDraggingChanged)
    val uxStandardEasing = remember { CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f) }
    val uxDecelEasing = remember { CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f) }
    var localApps by remember(apps) { mutableStateOf(apps) }
    var draggingPkg by remember { mutableStateOf<String?>(null) }
    var pointerPos by remember { mutableStateOf(Offset.Zero) }
    var grabOffsetInItem by remember { mutableStateOf(Offset.Zero) }
    var dragTiltDeg by remember { mutableStateOf(0f) }
    var lastSwapMs by remember { mutableStateOf(0L) }
    var lastAutoScrollMs by remember { mutableStateOf(0L) }

    // 统一整块磨砂玻璃容器覆盖全部应用（外框 28dp - 内边距 14dp = 磁贴圆角 14dp 严格同心）
    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassCard(palette = palette, cornerRadius = 42.dp)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (manageMode) "管理模式（点磁贴置顶，点右上角隐藏）" else "全部应用（上下滚动 · 长按拖动排序）",
                color = palette.primaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(SmoothCornerShape(12.dp, 0.6f))
                        .background(if (manageMode) palette.accent else palette.innerSurface)
                        .clickable(onClick = onToggleManage)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (manageMode) "完成" else "置顶 / 隐藏",
                        color = if (manageMode) palette.accentOnColor else palette.primaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(SmoothCornerShape(12.dp, 0.6f))
                        .background(palette.innerSurface)
                        .clickable(onClick = onOpenPhoneConfig)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("手机扫码换图标", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 6 列精致 16:10 宽磁贴：超出一屏自动上下流畅滚动，长按任意图标支持物理弹簧拖动排序
        LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            state = gridState,
            userScrollEnabled = draggingPkg == null,
            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .pointerInput(Unit) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { startOffset ->
                            val hit = gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
                                startOffset.x >= item.offset.x &&
                                    startOffset.x <= item.offset.x + item.size.width &&
                                    startOffset.y >= item.offset.y &&
                                    startOffset.y <= item.offset.y + item.size.height
                            }
                            val key = hit?.key as? String
                            if (key != null && key != "__stock_launcher__" && hit != null) {
                                draggingPkg = key
                                pointerPos = startOffset
                                grabOffsetInItem = Offset(
                                    x = startOffset.x - hit.offset.x,
                                    y = startOffset.y - hit.offset.y
                                )
                                dragTiltDeg = 0f
                                lastSwapMs = 0L
                                currentOnDraggingChanged(true)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                        onDrag = { change, dragAmount ->
                            val activeKey = draggingPkg ?: return@detectDragGesturesAfterLongPress
                            change.consume()
                            // 直接锚定实时绝对指针坐标，杜绝重排/跨帧导致的图标与鼠标错位漂移
                            pointerPos = change.position
                            dragTiltDeg = (dragTiltDeg * 0.72f + (dragAmount.x * 0.14f).coerceIn(-2.4f, 2.4f) * 0.28f)

                            val nowMs = System.currentTimeMillis()
                            val vpStart = gridState.layoutInfo.viewportStartOffset
                            val vpEnd = gridState.layoutInfo.viewportEndOffset
                            if (nowMs - lastAutoScrollMs >= 120L) {
                                if (pointerPos.y < vpStart + 56f) {
                                    lastAutoScrollMs = nowMs
                                    scope.launch { gridState.animateScrollBy(-48f) }
                                } else if (pointerPos.y > vpEnd - 56f) {
                                    lastAutoScrollMs = nowMs
                                    scope.launch { gridState.animateScrollBy(48f) }
                                }
                            }
                            if (nowMs - lastSwapMs < 90L) return@detectDragGesturesAfterLongPress

                            val itemsInfo = gridState.layoutInfo.visibleItemsInfo
                            val activeItem = itemsInfo.firstOrNull { it.key == activeKey }
                            val dragW = activeItem?.size?.width?.toFloat() ?: 120f
                            val dragH = activeItem?.size?.height?.toFloat() ?: 96f
                            // 以被拖动图标的实时中心点计算最近格位，彻底消除两图标间隙的触发死区，拖到中间即可触发旁边图标让位动画
                            val centerX = (pointerPos.x - grabOffsetInItem.x) + dragW * 0.5f
                            val centerY = (pointerPos.y - grabOffsetInItem.y) + dragH * 0.5f
                            val target = itemsInfo
                                .filter { it.key != activeKey && it.key != "__stock_launcher__" }
                                .map { item ->
                                    val ix = item.offset.x + item.size.width * 0.5f
                                    val iy = item.offset.y + item.size.height * 0.5f
                                    val dx = centerX - ix
                                    val dy = centerY - iy
                                    Triple(item, dx * dx + dy * dy, item.size)
                                }
                                .minByOrNull { it.second }
                                ?.takeIf { (item, _, sz) ->
                                    val ix = item.offset.x + sz.width * 0.5f
                                    val iy = item.offset.y + sz.height * 0.5f
                                    kotlin.math.abs(centerX - ix) <= sz.width * 0.78f &&
                                        kotlin.math.abs(centerY - iy) <= sz.height * 0.78f
                                }
                                ?.first
                            if (target != null) {
                                val fromIdx = localApps.indexOfFirst { it.packageName == activeKey }
                                val toIdx = localApps.indexOfFirst { it.packageName == target.key }
                                if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                                    val mutable = localApps.toMutableList()
                                    val moved = mutable.removeAt(fromIdx)
                                    mutable.add(toIdx, moved)
                                    localApps = mutable
                                    lastSwapMs = nowMs
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        },
                        onDragEnd = {
                            if (draggingPkg != null) {
                                draggingPkg = null
                                dragTiltDeg = 0f
                                currentOnDraggingChanged(false)
                                currentOnUpdateAppOrder(localApps.map { it.packageName })
                            }
                        },
                        onDragCancel = {
                            if (draggingPkg != null) {
                                draggingPkg = null
                                dragTiltDeg = 0f
                                currentOnDraggingChanged(false)
                                currentOnUpdateAppOrder(localApps.map { it.packageName })
                            }
                        }
                    )
                }
        ) {
            items(localApps, key = { it.packageName }) { app ->
                val isDragging = draggingPkg == app.packageName
                val dragScale by animateFloatAsState(
                    targetValue = if (isDragging) 1.07f else 1f,
                    animationSpec = tween(durationMillis = 240, easing = uxDecelEasing),
                    label = "app_drag_scale"
                )
                val peerAlpha by animateFloatAsState(
                    targetValue = if (draggingPkg != null && !isDragging) 0.88f else 1f,
                    animationSpec = tween(durationMillis = 220),
                    label = "app_peer_alpha"
                )
                val smoothTilt by animateFloatAsState(
                    targetValue = if (isDragging) dragTiltDeg else 0f,
                    animationSpec = tween(durationMillis = 180, easing = uxStandardEasing),
                    label = "app_drag_tilt"
                )
                val tileModifier = if (isDragging) {
                    Modifier
                        .zIndex(10f)
                        .graphicsLayer {
                            val draggedItemInfo = gridState.layoutInfo.visibleItemsInfo
                                .firstOrNull { it.key == app.packageName }
                            val baseX = draggedItemInfo?.offset?.x?.toFloat() ?: 0f
                            val baseY = draggedItemInfo?.offset?.y?.toFloat() ?: 0f
                            translationX = (pointerPos.x - grabOffsetInItem.x) - baseX
                            translationY = (pointerPos.y - grabOffsetInItem.y) - baseY
                            scaleX = dragScale
                            scaleY = dragScale
                            rotationZ = smoothTilt
                        }
                } else {
                    Modifier
                        .animateItem(
                            placementSpec = tween<IntOffset>(
                                durationMillis = 410,
                                easing = uxStandardEasing
                            )
                        )
                        .graphicsLayer { alpha = peerAlpha }
                }
                AppleTvAppTile(
                    app = app,
                    isHidden = app.packageName in hiddenPackages,
                    isPinned = app.packageName in pinnedPackages,
                    manageMode = manageMode,
                    clearGlassIcons = clearGlassIcons,
                    isDark = isDark,
                    palette = palette,
                    onClick = {
                        if (manageMode) onTogglePinned(app.packageName) else onLaunchApp(app.packageName)
                    },
                    onToggleHidden = { onToggleHidden(app.packageName) },
                    modifier = tileModifier
                )
            }
            // 「返回原车桌面」作为独立 16:10 应用卡片放入全部应用网格内，点击直接返回原厂 Launcher3
            item(key = "__stock_launcher__") {
                Column(
                    modifier = Modifier.clickable(onClick = onLaunchStockLauncher),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.6f)
                            .liquidGlassCard(palette = palette, cornerRadius = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(SmoothCornerShape(11.dp, 0.6f))
                                .background(palette.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AppIcons.Car,
                                contentDescription = "返回原车桌面",
                                tint = palette.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = "返回原车桌面",
                        color = palette.primaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleTvAppTile(
    app: AppInfo,
    isHidden: Boolean,
    isPinned: Boolean,
    manageMode: Boolean,
    clearGlassIcons: Boolean,
    isDark: Boolean,
    palette: LiquidGlassPalette,
    onClick: () -> Unit,
    onToggleHidden: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .alpha(if (isHidden) 0.4f else 1f)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.6f)
                .liquidGlassCard(palette = palette, cornerRadius = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            val customBmp = remember(app.customIconBitmap) { app.customIconBitmap?.asImageBitmap() }
            if (customBmp != null) {
                val tileFilter = remember(isDark) { adaptiveIconColorFilter(isDark) }
                Image(
                    bitmap = customBmp,
                    contentDescription = app.displayLabel,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    colorFilter = tileFilter,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AppIconView(
                    app = app,
                    sizeDp = 38,
                    clearGlassStyle = clearGlassIcons,
                    isDark = isDark
                )
            }

            if (manageMode) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "置顶",
                    tint = if (isPinned) palette.accent else palette.secondaryText,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .size(14.dp)
                )
                Text(
                    text = if (isHidden) "显" else "隐",
                    color = palette.primaryText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .clickable(onClick = onToggleHidden)
                )
            }
        }

        Spacer(Modifier.height(5.dp))
        Text(
            text = app.displayLabel,
            color = palette.primaryText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MapSchematicCanvas(isDark: Boolean) {
    val gridColor = if (isDark) Color(0x2238BDF8) else Color(0x330284C7)
    val roadColor = if (isDark) Color(0x7738BDF8) else Color(0x880284C7)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 56f
        var x = 0f
        while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.2f)
            x += step
        }
        var y = 0f
        while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
            y += step
        }
        drawLine(
            color = roadColor,
            start = Offset(size.width * 0.2f, size.height),
            end = Offset(size.width * 0.72f, 0f),
            strokeWidth = 9f
        )
        drawLine(
            color = gridColor,
            start = Offset(0f, size.height * 0.52f),
            end = Offset(size.width, size.height * 0.36f),
            strokeWidth = 5f
        )
    }
}

private fun formatTime(): String = SimpleDateFormat("HH:mm", Locale.CHINA).format(Date())