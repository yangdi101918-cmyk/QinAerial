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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import com.qinplus.qinaerial.data.NavShortcut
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
    vehicleState: BydVehicleState,
    serverUrl: String,
    onNavAction: (NavShortcut) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onRequestMediaPermission: () -> Unit,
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
    val ctx = LocalContext.current

    // 审计修复：拦截返回键，绝不会在主页误触返回键退出回原厂桌面
    BackHandler(enabled = true) {
        when {
            cardPickerType != null -> cardPickerType = null
            showPhoneConfig -> { showPhoneConfig = false; onPhoneConfigVisibilityChanged(false) }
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
    var dateText by remember { mutableStateOf(formatDate()) }
    // 骁龙625省电优化：对齐整分钟刷新时钟，减少 60 倍无效重组
    LaunchedEffect(Unit) {
        while (true) {
            nowText = formatTime()
            dateText = formatDate()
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
                onOpenStockLauncher = onOpenHomeSettings,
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
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                        .absoluteValue.coerceIn(0f, 1f)
                    val smoothOffset = pageOffset * pageOffset * (3f - 2f * pageOffset)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val s = lerp(1f, 0.945f, smoothOffset)
                                scaleX = s
                                scaleY = s
                                alpha = lerp(1f, 0.58f, smoothOffset)
                            }
                    ) {
                    when (page) {
                        0 -> DashboardContent(
                            palette = palette,
                            isDark = effectiveDark,
                            clearGlassIcons = config.clearGlassIcons,
                            mediaState = mediaState,
                            activeNavLabel = apps.firstOrNull { it.packageName == config.preferredNavPackage }?.displayLabel ?: "高德车机版",
                            preferredMusicPackage = config.preferredMusicPackage,
                            onNavAction = onNavAction,
                            onLaunchApp = onLaunchApp,
                            onLongPressNavCard = { cardPickerShowAll = false; cardPickerType = "nav" },
                            onLongPressMusicCard = { cardPickerShowAll = false; cardPickerType = "music" },
                            onRequestMediaPermission = onRequestMediaPermission,
                            onMediaPrev = onMediaPrev,
                            onMediaPlayPause = onMediaPlayPause,
                            onMediaNext = onMediaNext,
                            onMediaSeek = onMediaSeek,
                            modifier = Modifier.fillMaxSize()
                        )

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
                        .clickable(enabled = false) {}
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
                onNextBuiltinWallpaper = onNextWallpaper,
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
    activeNavLabel: String,
    preferredMusicPackage: String,
    onNavAction: (NavShortcut) -> Unit,
    onLaunchApp: (String) -> Unit,
    onLongPressNavCard: () -> Unit,
    onLongPressMusicCard: () -> Unit,
    onRequestMediaPermission: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 左侧 7/12：导航大卡 + 右上角 iOS 27 持久 Mini-Player
        Box(
            modifier = Modifier
                .weight(0.58f)
                .fillMaxHeight()
                .liquidGlassCard(palette = palette, cornerRadius = 28.dp)
        ) {
            MapSchematicCanvas(isDark = isDark)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .liquidGlassCard(palette = palette, cornerRadius = 16.dp)
                            .combinedClickable(
                                onClick = { onNavAction(NavShortcut.SEARCH) },
                                onLongClick = onLongPressNavCard
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "快捷导航 · $activeNavLabel",
                            color = palette.primaryText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "点击导航 · 长按切换地图应用",
                            color = palette.secondaryText,
                            fontSize = 11.sp
                        )
                    }


                }

                // 底部快捷导航条
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .liquidGlassCard(palette = palette, cornerRadius = 16.dp)
                            .clickable { onNavAction(NavShortcut.SEARCH) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Search, "搜索", tint = palette.accent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("搜索目的地", color = palette.primaryText, fontSize = 14.sp)
                    }

                    Box(
                        modifier = Modifier
                            .height(50.dp)
                            .liquidGlassCard(palette = palette, cornerRadius = 16.dp)
                            .clickable { onNavAction(NavShortcut.HOME) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Home, "回家", tint = palette.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("回家", color = palette.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .height(50.dp)
                            .liquidGlassCard(palette = palette, cornerRadius = 16.dp)
                            .clickable { onNavAction(NavShortcut.COMPANY) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(AppIcons.Work, "公司", tint = palette.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("公司", color = palette.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // 右侧 5/12：iOS 27 Now Playing（可拖拽进度条） + 快捷应用卡
        Column(
            modifier = Modifier
                .weight(0.42f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .liquidGlassCard(palette = palette)
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(
                            onClick = {
                                val targetPkg = preferredMusicPackage.ifBlank { mediaState.sourcePackage }
                                if (targetPkg.isNotEmpty()) onLaunchApp(targetPkg)
                            },
                            onLongClick = onLongPressMusicCard
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(SmoothCornerShape(14.dp, 0.6f))
                            .background(palette.innerSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        val art = mediaState.albumArt
                        if (art != null) {
                            Image(
                                bitmap = art.asImageBitmap(),
                                contentDescription = "封面",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(AppIcons.MusicNote, "音乐", tint = palette.accent, modifier = Modifier.size(24.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (mediaState.hasPermission) mediaState.title else "开启媒体卡片联动",
                            color = palette.primaryText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (mediaState.hasPermission) mediaState.artist else "授权通知使用权同步音乐/蓝牙",
                            color = palette.secondaryText,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!mediaState.hasPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(SmoothCornerShape(18.dp, 0.6f))
                            .background(palette.accent)
                            .clickable(onClick = onRequestMediaPermission),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("去授权通知权限", color = palette.accentOnColor, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    if (mediaState.durationMs > 0L) {
                        var isDragging by remember { mutableStateOf(false) }
                        var dragFraction by remember { mutableStateOf(0f) }
                        val liveFraction = (mediaState.positionMs.coerceIn(0L, mediaState.durationMs).toFloat() /
                            mediaState.durationMs.toFloat())
                        Slider(
                            value = if (isDragging) dragFraction else liveFraction,
                            onValueChange = { frac ->
                                isDragging = true
                                dragFraction = frac
                            },
                            onValueChangeFinished = {
                                onMediaSeek((dragFraction * mediaState.durationMs).toLong())
                                isDragging = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accent,
                                activeTrackColor = palette.accent
                            ),
                            modifier = Modifier.height(24.dp)
                        )
                    } else {
                        Text(
                            text = if (mediaState.isPlaying) "蓝牙 / 流媒体播放中" else "已暂停",
                            color = palette.secondaryText,
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(palette.innerSurface)
                                .clickable(onClick = onMediaPrev),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(AppIcons.SkipPrevious, "上一首", tint = palette.primaryText, modifier = Modifier.size(22.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(palette.accent)
                                .clickable(onClick = onMediaPlayPause),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (mediaState.isPlaying) AppIcons.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "播放暂停",
                                tint = palette.accentOnColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(palette.innerSurface)
                                .clickable(onClick = onMediaNext),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(AppIcons.SkipNext, "下一首", tint = palette.primaryText, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }

        }
    }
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
    var localApps by remember(apps) { mutableStateOf(apps) }
    var draggingPkg by remember { mutableStateOf<String?>(null) }
    var pointerPos by remember { mutableStateOf(Offset.Zero) }
    var grabOffsetInItem by remember { mutableStateOf(Offset.Zero) }
    var dragTiltDeg by remember { mutableStateOf(0f) }
    var lastSwapMs by remember { mutableStateOf(0L) }

    // 统一整块磨砂玻璃容器覆盖全部应用（外框 28dp - 内边距 14dp = 磁贴圆角 14dp 严格同心）
    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassCard(palette = palette, cornerRadius = 28.dp)
            .padding(14.dp)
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
                            if (key != null && hit != null) {
                                draggingPkg = key
                                pointerPos = startOffset
                                grabOffsetInItem = Offset(
                                    x = startOffset.x - hit.offset.x,
                                    y = startOffset.y - hit.offset.y
                                )
                                dragTiltDeg = 0f
                                lastSwapMs = 0L
                                onDraggingChanged(true)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                        onDrag = { change, dragAmount ->
                            val activeKey = draggingPkg ?: return@detectDragGesturesAfterLongPress
                            change.consume()
                            // 直接锚定实时绝对指针坐标，杜绝重排/跨帧导致的图标与鼠标错位漂移
                            pointerPos = change.position
                            dragTiltDeg = (dragTiltDeg * 0.72f + (dragAmount.x * 0.14f).coerceIn(-2.4f, 2.4f) * 0.28f)

                            val vpStart = gridState.layoutInfo.viewportStartOffset
                            val vpEnd = gridState.layoutInfo.viewportEndOffset
                            if (pointerPos.y < vpStart + 56f) {
                                scope.launch { gridState.animateScrollBy(-48f) }
                            } else if (pointerPos.y > vpEnd - 56f) {
                                scope.launch { gridState.animateScrollBy(48f) }
                            }

                            val nowMs = System.currentTimeMillis()
                            if (nowMs - lastSwapMs < 120L) return@detectDragGesturesAfterLongPress

                            val itemsInfo = gridState.layoutInfo.visibleItemsInfo
                            val target = itemsInfo.firstOrNull { item ->
                                if (item.key == activeKey) return@firstOrNull false
                                val padX = item.size.width * 0.12f
                                val padY = item.size.height * 0.12f
                                pointerPos.x >= item.offset.x + padX &&
                                    pointerPos.x <= item.offset.x + item.size.width - padX &&
                                    pointerPos.y >= item.offset.y + padY &&
                                    pointerPos.y <= item.offset.y + item.size.height - padY
                            }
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
                                onDraggingChanged(false)
                                onUpdateAppOrder(localApps.map { it.packageName })
                            }
                        },
                        onDragCancel = {
                            if (draggingPkg != null) {
                                draggingPkg = null
                                dragTiltDeg = 0f
                                onDraggingChanged(false)
                                onUpdateAppOrder(localApps.map { it.packageName })
                            }
                        }
                    )
                }
        ) {
            items(localApps, key = { it.packageName }) { app ->
                val isDragging = draggingPkg == app.packageName
                val uxStandardEasing = remember { CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f) }
                val uxDecelEasing = remember { CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f) }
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
                val draggedItemInfo = if (isDragging) {
                    gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == app.packageName }
                } else null
                val tileModifier = if (isDragging) {
                    Modifier
                        .zIndex(10f)
                        .graphicsLayer {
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
private fun formatDate(): String = SimpleDateFormat("M月d日 EEEE", Locale.CHINA).format(Date())
