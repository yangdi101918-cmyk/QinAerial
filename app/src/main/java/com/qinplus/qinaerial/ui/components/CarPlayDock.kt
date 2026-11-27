package com.qinplus.qinaerial.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinplus.qinaerial.data.AppInfo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import com.qinplus.qinaerial.ui.theme.AppIcons
import com.qinplus.qinaerial.ui.theme.LiquidGlassPalette
import com.qinplus.qinaerial.ui.theme.SmoothCornerShape
import com.qinplus.qinaerial.ui.theme.liquidGlassCard

/**
 * iOS 27 CarPlay 经典左侧竖排液态玻璃 Dock 栏（专为 1280x720 横屏定制）
 */
@Composable
fun CarPlayDock(
    nowText: String,
    recentApps: List<AppInfo>,
    clearGlassIcons: Boolean,
    isDark: Boolean,
    palette: LiquidGlassPalette,
    onLaunchApp: (String) -> Unit,
    onOpenStockLauncher: () -> Unit,
    onOpenPhoneConfig: () -> Unit,
    onCyclePage: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .fillMaxHeight()
            .liquidGlassCard(palette = palette, cornerRadius = 28.dp)
            .padding(vertical = 12.dp, horizontal = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 顶部极简时钟（无手机信号与冗余电量）
        Text(
            text = nowText,
            color = palette.primaryText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        // 中部快捷应用区：最多 4 个自定义置顶应用
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            recentApps.take(4).forEach { app ->
                Box(
                    modifier = Modifier.clickable { onLaunchApp(app.packageName) }
                ) {
                    AppIconView(
                        app = app,
                        sizeDp = 42,
                        clearGlassStyle = clearGlassIcons,
                        isDark = isDark
                    )
                }
            }
        }

        // 底部固定工具区：回到原车桌面（固定不可移除）+ 基础设置 + 双页切换
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(SmoothCornerShape(14.dp, 0.6f))
                    .background(palette.innerSurface)
                    .clickable(onClick = onOpenStockLauncher),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Car,
                    contentDescription = "回到原车桌面",
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(SmoothCornerShape(14.dp, 0.6f))
                    .background(palette.innerSurface)
                    .clickable(onClick = onOpenPhoneConfig),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "基础设置",
                    tint = palette.primaryText,
                    modifier = Modifier.size(19.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(SmoothCornerShape(14.dp, 0.6f))
                    .background(palette.innerSurface)
                    .clickable(onClick = onCyclePage),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Apps,
                    contentDescription = "切换页面",
                    tint = palette.primaryText,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
