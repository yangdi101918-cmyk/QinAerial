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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import com.qinplus.qinaerial.ui.theme.BackdropBlurEngine
import com.qinplus.qinaerial.ui.theme.LiquidGlassBackdrop
import com.qinplus.qinaerial.ui.theme.LocalLiquidGlassBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.qinplus.qinaerial.ui.theme.liquidGlassClearControl
import com.qinplus.qinaerial.ui.theme.liquidGlassPalette
import com.qinplus.qinaerial.ui.theme.liquidGlassPressScale
import com.qinplus.qinaerial.ui.theme.standardContentSurface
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
    onHeroModeChange: (String) -> Unit = {},
    onHeroPosChange: (String) -> Unit = {},
    onHeroSizeChange: (String) -> Unit = {},
    onHeroColorChange: (String) -> Unit = {},
    onUpdateBottomCards: (List<String>) -> Unit = {},
    onResetBottomCards: () -> Unit = {},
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

    var rootWidthPx by remember { mutableStateOf(1280f) }
    var rootHeightPx by remember { mutableStateOf(720f) }
    var blurredBackdropBmp by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    LaunchedEffect(customWallpaper, config.wallpaperIndex, effectiveDark) {
        blurredBackdropBmp = withContext(Dispatchers.Default) {
            BackdropBlurEngine.buildBlurredBackdrop(customWallpaper, config.wallpaperIndex, effectiveDark)
        }
    }

    CompositionLocalProvider(
        LocalLiquidGlassBackdrop provides LiquidGlassBackdrop(
            blurredBitmap = blurredBackdropBmp,
            rootWidthPx = rootWidthPx,
            rootHeightPx = rootHeightPx
        )
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { sz ->
                if (sz.width > 0 && sz.height > 0) {
                    rootWidthPx = sz.width.toFloat()
                    rootHeightPx = sz.height.toFloat()
                }
            }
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
                .padding(top = 6.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // 全宽双页主视区（v2.44：去掉左侧 Dock，第一页为 4/5 纯净大壁纸 + 1/5 底部横向毛玻璃卡片栏）
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                var isDraggingApp by remember { mutableStateOf(false) }
                val springFling = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = spring(dampingRatio = 0.96f, stiffness = 240f)
                )
                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 0.dp,
                    userScrollEnabled = !isDraggingApp,
                    flingBehavior = springFling,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    val pageTransitionFrac = ((pagerState.currentPage - 0) + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                    Box(modifier = Modifier.fillMaxSize()) {
                    when (page) {
                        0 -> {
                            val activeNavApp = remember(apps, config.preferredNavPackage) {
                                apps.firstOrNull { it.packageName == config.preferredNavPackage }
                                    ?: apps.firstOrNull { it.packageName == "com.autonavi.amapauto" }
                                    ?: apps.firstOrNull { it.packageName == "com.autonavi.minimap" }
                                    ?: apps.firstOrNull { it.packageName.contains("baidu", true) && it.packageName.contains("map", true) }
                            }
                            DashboardContent(
                                config = config,
                                nowText = nowText,
                                dateText = dateText,
                                allApps = visibleApps,
                                pageFadeFraction = pageTransitionFrac,
                                palette = palette,
                                isDark = effectiveDark,
                                clearGlassIcons = config.clearGlassIcons,
                                mediaState = mediaState,
                                activeNavApp = activeNavApp,
                                onNavAction = onNavAction,
                                onLaunchPreferredNav = onLaunchPreferredNav,
                                onLaunchApp = onLaunchApp,
                                onLaunchStockLauncher = onLaunchStockLauncher,
                                onOpenAllApps = {
                                    pagerScope.launch { pagerState.animateScrollToPage(1, animationSpec = spring(dampingRatio = 0.96f, stiffness = 240f)) }
                                },
                                onOpenSettings = { onPhoneConfigVisibilityChanged(true); showPhoneConfig = true },
                                onLongPressNavCard = { cardPickerShowAll = false; cardPickerType = "nav" },
                                onLongPressMusicCard = { cardPickerShowAll = false; cardPickerType = "music" },
                                onOpenMediaPermissionGuide = { showMediaPermissionGuide = true },
                                onUpdateBottomCards = onUpdateBottomCards,
                                onResetBottomCards = onResetBottomCards,
                                onMediaPrev = onMediaPrev,
                                onMediaPlayPause = onMediaPlayPause,
                                onMediaNext = onMediaNext,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        else -> Box(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
                            AppsGridContent(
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
                            onBackHome = {
                                pagerScope.launch { pagerState.animateScrollToPage(0, animationSpec = spring(dampingRatio = 0.96f, stiffness = 240f)) }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        }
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
                        .clip(SmoothCornerShape(36.dp, 0.6f))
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
                        .clip(SmoothCornerShape(36.dp, 0.6f))
                        .background(dialogBg)
                        .clickable(enabled = false) {}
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
            val wpFiles = remember(showWallpaperGallery, customWallpaper) {
                CustomAssetStore.listWallpapers(ctx)
            }
            val currentActiveName = remember(showWallpaperGallery, customWallpaper) {
                CustomAssetStore.getActiveWallpaperName(ctx)
            }
            var selectedName by remember(wpFiles, currentActiveName) {
                mutableStateOf(currentActiveName ?: wpFiles.firstOrNull()?.name)
            }
            val previewBmp = remember(selectedName, customWallpaper) {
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
                        .clip(SmoothCornerShape(36.dp, 0.6f))
                        .background(dialogBg)
                        .clickable(enabled = false) {}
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
                                        selectedName?.let { CustomAssetStore.setActiveWallpaperName(ctx, it) }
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
                                        selectedName?.let { CustomAssetStore.deleteWallpaper(ctx, it) }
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
                heroMode = config.heroMode,
                heroPos = config.heroPos,
                heroSize = config.heroSize,
                heroColor = config.heroColor,
                onHeroModeChange = onHeroModeChange,
                onHeroPosChange = onHeroPosChange,
                onHeroSizeChange = onHeroSizeChange,
                onHeroColorChange = onHeroColorChange,
                onResetBottomCards = onResetBottomCards,
                onOpenMediaPermissionGuide = {
                    showPhoneConfig = false
                    onPhoneConfigVisibilityChanged(false)
                    showMediaPermissionGuide = true
                },
                onDismiss = { showPhoneConfig = false; onPhoneConfigVisibilityChanged(false) }
            )
        }
    }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DashboardContent(
    config: LauncherConfig,
    nowText: String,
    dateText: String,
    allApps: List<AppInfo>,
    pageFadeFraction: Float,
    palette: LiquidGlassPalette,
    isDark: Boolean,
    clearGlassIcons: Boolean,
    mediaState: MediaPlaybackState,
    activeNavApp: AppInfo?,
    onNavAction: (NavShortcut) -> Unit,
    onLaunchPreferredNav: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onLaunchStockLauncher: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onLongPressNavCard: () -> Unit,
    onLongPressMusicCard: () -> Unit,
    onOpenMediaPermissionGuide: () -> Unit,
    onUpdateBottomCards: (List<String>) -> Unit,
    onResetBottomCards: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var editMode by remember { mutableStateOf(false) }
    var showAddPicker by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }

    val cards = remember(config.bottomCards) {
        if ("settings" in config.bottomCards) config.bottomCards else config.bottomCards + "settings"
    }

    val barAlpha = (1f - pageFadeFraction * 2.4f).coerceIn(0f, 1f)

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom
    ) {
        // 上方 4/5：纯净无遮挡大壁纸 + 无底色纯文字时间天气模块
        Box(
            modifier = Modifier
                .weight(4f)
                .fillMaxWidth()
                .clickable(
                    enabled = editMode,
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) {
                    editMode = false
                    showAddPicker = false
                }
        ) {
            val heroAlignment = when (config.heroPos) {
                "center" -> Alignment.Center
                "top-right" -> Alignment.TopEnd
                else -> Alignment.TopStart
            }
            val heroColAlign = when (config.heroPos) {
                "center" -> Alignment.CenterHorizontally
                "top-right" -> Alignment.End
                else -> Alignment.Start
            }
            val (timeSp, subSp) = when (config.heroSize) {
                "sm" -> 42.sp to 14.sp
                "lg" -> 82.sp to 21.sp
                else -> 60.sp to 17.sp
            }
            val heroTextColor = if (config.heroColor == "dark") Color(0xFF0F172A) else Color.White
            val heroShadowColor = if (config.heroColor == "dark") Color(0x88FFFFFF) else Color(0x55000000)

            Column(
                modifier = Modifier
                    .align(heroAlignment)
                    .padding(horizontal = 28.dp, vertical = 18.dp),
                horizontalAlignment = heroColAlign
            ) {
                Text(
                    text = nowText,
                    color = heroTextColor,
                    fontSize = timeSp,
                    fontWeight = FontWeight.Bold,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = heroShadowColor,
                            offset = Offset(0f, 2f),
                            blurRadius = 14f
                        )
                    )
                )
                val showWeather = config.heroMode != "time" && config.cachedWeather.isNotBlank()
                val subLine = if (showWeather) "$dateText  ·  ${config.cachedWeather}" else dateText
                Text(
                    text = subLine,
                    color = heroTextColor.copy(alpha = 0.92f),
                    fontSize = subSp,
                    fontWeight = FontWeight.Medium,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = heroShadowColor,
                            offset = Offset(0f, 1f),
                            blurRadius = 10f
                        )
                    )
                )
            }

            if (editMode) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xCC0B1324))
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("点 ‹ › 调序 · 点 × 删除", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x4438BDF8))
                                .clickable { showAddPicker = !showAddPicker }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text("+ 添加卡片", color = Color(0xFFBAE6FD), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x28FFFFFF))
                                .clickable {
                                    onResetBottomCards()
                                    showAddPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text("恢复默认", color = Color.White, fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF38BDF8))
                                .clickable { editMode = false; showAddPicker = false }
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                        ) {
                            Text("完成", color = Color(0xFF082F49), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (showAddPicker) {
                        val presets = listOf(
                            "stock" to "BYD 系统桌面",
                            "nav" to "导航三键卡",
                            "media" to "音乐播控卡",
                            "clock" to "时钟日期卡",
                            "apps" to "全部应用"
                        ).filter { it.first !in cards }
                        val extraApps = allApps.filter { "app:${it.packageName}" !in cards }.take(8)
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .clip(SmoothCornerShape(18.dp, 0.6f))
                                .background(Color(0xDE0B1324))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            lazyListItems(presets) { (id, label) ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0x22FFFFFF))
                                        .clickable { onUpdateBottomCards(cards + id) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("+ $label", color = Color.White, fontSize = 12.sp)
                                }
                            }
                            lazyListItems(extraApps) { app ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0x22FFFFFF))
                                        .clickable { onUpdateBottomCards(cards + "app:${app.packageName}") }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("+ ${app.displayLabel}", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 底部 1/5：等高横向滑动无描边毛玻璃卡片栏（贴物理屏幕边缘滑出）
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .graphicsLayer { alpha = barAlpha },
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            lazyListItems(cards, key = { it }) { cardId ->
                val idx = cards.indexOf(cardId)
                val canDelete = cardId != "settings"
                val cardModifier = Modifier
                    .fillMaxHeight()
                    .animateItem()

                Box(modifier = cardModifier) {
                    when {
                        cardId == "stock" -> {
                            Box(
                                modifier = Modifier
                                    .width(108.dp)
                                    .fillMaxHeight()
                                    .liquidGlassCard(palette = palette, cornerRadius = 22.dp)
                                    .combinedClickable(
                                        onClick = { if (!editMode) onLaunchStockLauncher() },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            editMode = true
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "BYD",
                                        color = palette.primaryText,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 3.sp,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Text(
                                        text = "系统桌面",
                                        color = palette.secondaryText,
                                        fontSize = 12.sp,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        cardId == "nav" -> {
                            Row(
                                modifier = Modifier
                                    .width(276.dp)
                                    .fillMaxHeight()
                                    .liquidGlassCard(palette = palette, cornerRadius = 22.dp)
                                    .combinedClickable(
                                        onClick = { if (!editMode) onLaunchPreferredNav() },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            editMode = true
                                        }
                                    )
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(SmoothCornerShape(15.dp, 0.6f))
                                        .combinedClickable(
                                            onClick = { if (!editMode) onLaunchPreferredNav() },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (!editMode) onLongPressNavCard()
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (activeNavApp != null) {
                                        AppIconView(
                                            app = activeNavApp,
                                            clearGlass = clearGlassIcons,
                                            isDark = isDark,
                                            size = 64.dp,
                                            cornerRadius = 15.dp
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(palette.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("导航", color = palette.accentOnColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .width(72.dp)
                                        .fillMaxHeight()
                                        .clickable(enabled = !editMode) { onNavAction(NavShortcut.HOME) },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.Home, contentDescription = "回家", tint = palette.primaryText, modifier = Modifier.size(26.dp))
                                    Spacer(Modifier.height(5.dp))
                                    Text("回家", color = palette.primaryText.copy(alpha = 0.88f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }

                                Column(
                                    modifier = Modifier
                                        .width(72.dp)
                                        .fillMaxHeight()
                                        .clickable(enabled = !editMode) { onNavAction(NavShortcut.COMPANY) },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = "公司", tint = palette.primaryText, modifier = Modifier.size(26.dp))
                                    Spacer(Modifier.height(5.dp))
                                    Text("公司", color = palette.primaryText.copy(alpha = 0.88f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        cardId == "media" -> {
                            Row(
                                modifier = Modifier
                                    .width(326.dp)
                                    .fillMaxHeight()
                                    .liquidGlassCard(palette = palette, cornerRadius = 22.dp)
                                    .combinedClickable(
                                        onClick = { if (!editMode) showLyrics = !showLyrics },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            editMode = true
                                        }
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(SmoothCornerShape(15.dp, 0.6f))
                                        .background(Color(0x33FFFFFF))
                                        .combinedClickable(
                                            onClick = { if (!editMode) showLyrics = !showLyrics },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (!editMode) onLongPressMusicCard()
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val artBmp = mediaState.albumArt
                                    if (artBmp != null) {
                                        Image(
                                            bitmap = artBmp.asImageBitmap(),
                                            contentDescription = mediaState.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Text("♪", color = palette.primaryText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (!showLyrics) {
                                        Column {
                                            Text(
                                                text = mediaState.title.ifBlank { "等待媒体播放" },
                                                color = palette.primaryText,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (!mediaState.hasNotificationPermission) {
                                                    "未授权通知 · 点设置开启 ADB"
                                                } else {
                                                    mediaState.artist.ifBlank { "点击播放键唤起音乐" }
                                                },
                                                color = palette.secondaryText,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    } else {
                                        val activeLyric = mediaState.lyricLine.ifBlank {
                                            if (!mediaState.hasNotificationPermission) "请在设置中复制 ADB 命令授权" else mediaState.title.ifBlank { "暂无同步歌词" }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(38.dp)
                                                .clickable(enabled = !editMode) {
                                                    if (!mediaState.hasNotificationPermission) onOpenMediaPermissionGuide()
                                                    else showLyrics = false
                                                },
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            AnimatedContent(
                                                targetState = activeLyric,
                                                transitionSpec = {
                                                    (fadeIn(tween(320)) + slideInVertically(tween(360)) { it / 2 })
                                                        .togetherWith(fadeOut(tween(260)) + slideOutVertically(tween(320)) { -it / 2 })
                                                },
                                                label = "singleLineLyric"
                                            ) { line ->
                                                Text(
                                                    text = line,
                                                    color = palette.primaryText,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "⏮",
                                            color = palette.primaryText,
                                            fontSize = 20.sp,
                                            modifier = Modifier
                                                .clickable(enabled = !editMode, onClick = onMediaPrev)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                        Text(
                                            text = if (mediaState.isPlaying) "⏸" else "▶",
                                            color = palette.primaryText,
                                            fontSize = 22.sp,
                                            modifier = Modifier
                                                .clickable(enabled = !editMode, onClick = onMediaPlayPause)
                                                .padding(horizontal = 10.dp, vertical = 2.dp)
                                        )
                                        Text(
                                            text = "⏭",
                                            color = palette.primaryText,
                                            fontSize = 20.sp,
                                            modifier = Modifier
                                                .clickable(enabled = !editMode, onClick = onMediaNext)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        cardId == "clock" -> {
                            Row(
                                modifier = Modifier
                                    .width(184.dp)
                                    .fillMaxHeight()
                                    .liquidGlassCard(palette = palette, cornerRadius = 22.dp)
                                    .combinedClickable(
                                        onClick = { if (!editMode) onOpenSettings() },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            editMode = true
                                        }
                                    )
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(nowText, color = palette.primaryText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                Text(dateText, color = palette.secondaryText, fontSize = 12.sp, maxLines = 2)
                            }
                        }

                        cardId == "apps" -> {
                            Box(
                                modifier = Modifier
                                    .width(108.dp)
                                    .fillMaxHeight()
                                    .liquidGlassCard(palette = palette, cornerRadius = 22.dp)
                                    .combinedClickable(
                                        onClick = { if (!editMode) onOpenAllApps() },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            editMode = true
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(":::", color = palette.primaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                    Text("全部应用", color = palette.secondaryText, fontSize = 12.sp)
                                }
                            }
                        }

                        cardId == "settings" -> {
                            Box(
                                modifier = Modifier
                                    .width(108.dp)
                                    .fillMaxHeight()
                                    .liquidGlassCard(palette = palette, cornerRadius = 22.dp)
                                    .combinedClickable(
                                        onClick = { if (!editMode) onOpenSettings() },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            editMode = true
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("⚙", color = palette.primaryText, fontSize = 24.sp)
                                    Text("设置", color = palette.secondaryText, fontSize = 12.sp)
                                }
                            }
                        }

                        cardId.startsWith("app:") -> {
                            val pkg = cardId.removePrefix("app:")
                            val app = allApps.firstOrNull { it.packageName == pkg }
                            if (app != null) {
                                Box(
                                    modifier = Modifier
                                        .size(108.dp)
                                        .clip(SmoothCornerShape(22.dp, 0.6f))
                                        .combinedClickable(
                                            onClick = { if (!editMode) onLaunchApp(app.packageName) },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                editMode = true
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AppIconView(
                                        app = app,
                                        clearGlass = clearGlassIcons,
                                        isDark = isDark,
                                        size = 108.dp,
                                        cornerRadius = 22.dp
                                    )
                                }
                            }
                        }
                    }

                    if (editMode && canDelete) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(36.dp)
                                .clickable {
                                    onUpdateBottomCards(cards.filterNot { it == cardId })
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✕", color = palette.primaryText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (editMode) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (idx > 0) {
                                Text(
                                    text = "‹",
                                    color = palette.primaryText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable {
                                            val m = cards.toMutableList()
                                            val item = m.removeAt(idx)
                                            m.add(idx - 1, item)
                                            onUpdateBottomCards(m)
                                        }
                                        .padding(horizontal = 8.dp)
                                )
                            }
                            if (idx < cards.lastIndex) {
                                Text(
                                    text = "›",
                                    color = palette.primaryText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable {
                                            val m = cards.toMutableList()
                                            val item = m.removeAt(idx)
                                            m.add(idx + 1, item)
                                            onUpdateBottomCards(m)
                                        }
                                        .padding(horizontal = 8.dp)
                                )
                            }
                        }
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
    onBackHome: () -> Unit = {},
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
            .standardContentSurface(palette = palette, cornerRadius = 42.dp)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(SmoothCornerShape(20.dp, 0.6f))
                        .background(palette.innerSurface)
                        .clickable(onClick = onBackHome)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("← 返回主页", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    text = if (manageMode) "管理模式（点磁贴置顶，点右上角隐藏）" else "全部应用 · 长按拖动排序",
                    color = palette.primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(SmoothCornerShape(20.dp, 0.6f))
                        .background(if (manageMode) palette.accent else palette.innerSurface)
                        .clickable(onClick = onToggleManage)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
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
                        .clip(SmoothCornerShape(20.dp, 0.6f))
                        .background(palette.innerSurface)
                        .clickable(onClick = onOpenPhoneConfig)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("手机扫码换图标", color = palette.primaryText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // 6 列精致 16:10 宽磁贴 + Apple 滚动边缘柔雾过渡（Scroll Edge Effect，防止滚动内容与顶部胶囊硬切）
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(6),
            state = gridState,
            userScrollEnabled = draggingPkg == null,
            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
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
                            .clip(SmoothCornerShape(16.dp, 0.6f))
                            .background(palette.innerSurface),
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
        // Apple HIG Scroll Edge Effect：顶部 14dp 柔和渐隐边缘，确保应用滚动至顶栏下方时视觉自然过渡
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .align(Alignment.TopCenter)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(palette.contentSurface, Color.Transparent)
                    )
                )
        )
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
                .clip(SmoothCornerShape(16.dp, 0.6f))
                .background(palette.innerSurface),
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
