package com.qinplus.qinaerial.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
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
import com.qinplus.qinaerial.ui.theme.AppIcons
import com.qinplus.qinaerial.ui.theme.LiquidGlassPalette
import com.qinplus.qinaerial.ui.theme.liquidGlassCard

/**
 * 协调比例跑道圆 CarPlay 左侧竖排 Dock 栏（86.dp 宽 / 43.dp 标准跑道半圆）：
 * - 中部最多 4 个快捷应用（46~56.dp 自适应贴合跑道宽度，左右留白均匀）
 * - 底部「设置」与「全部应用」无底框纯图标（24.dp 精致符号 + 42.dp 触控区），层次分明
 */
@Composable
fun CarPlayDock(
    nowText: String,
    recentApps: List<AppInfo>,
    clearGlassIcons: Boolean,
    isDark: Boolean,
    palette: LiquidGlassPalette,
    onLaunchApp: (String) -> Unit,
    onOpenPhoneConfig: () -> Unit,
    onCyclePage: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .width(86.dp)
            .fillMaxHeight()
            .liquidGlassCard(palette = palette, cornerRadius = 43.dp)
            .padding(vertical = 16.dp, horizontal = 10.dp)
    ) {
        val compact = maxHeight < 430.dp
        val appGap = if (compact) 6.dp else 9.dp
        val btnGap = if (compact) 4.dp else 6.dp
        val rawSlot = ((maxHeight - 118.dp - appGap * 3) / 4f)
        val iconSizeDp = rawSlot.value.toInt().coerceIn(44, 56)
        val btnTouch = if (compact) 38.dp else 42.dp
        val btnGlyph = if (compact) 22.dp else 25.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = nowText,
                color = palette.primaryText,
                fontSize = if (compact) 17.sp else 19.sp,
                fontWeight = FontWeight.Bold
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(appGap),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                recentApps.take(4).forEach { app ->
                    Box(
                        modifier = Modifier.clickable { onLaunchApp(app.packageName) }
                    ) {
                        AppIconView(
                            app = app,
                            sizeDp = iconSizeDp,
                            clearGlassStyle = clearGlassIcons,
                            isDark = isDark
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(btnGap),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(btnTouch)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenPhoneConfig),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "基础设置",
                        tint = palette.primaryText,
                        modifier = Modifier.size(btnGlyph)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(btnTouch)
                        .clip(CircleShape)
                        .clickable(onClick = onCyclePage),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Apps,
                        contentDescription = "切换页面",
                        tint = palette.primaryText,
                        modifier = Modifier.size(btnGlyph)
                    )
                }
            }
        }
    }
}
