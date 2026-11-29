package com.qinplus.qinaerial.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinplus.qinaerial.server.QrCodeUtil
import com.qinplus.qinaerial.ui.theme.LiquidGlassPalette
import com.qinplus.qinaerial.ui.theme.SmoothCornerShape
import com.qinplus.qinaerial.ui.theme.liquidGlassCard

@Composable
fun PhoneConfigDialog(
    serverUrl: String,
    isDarkMode: Boolean,
    autoHeadlightTheme: Boolean,
    clearGlassIcons: Boolean,
    frostedGlassCards: Boolean,
    guardEnabled: Boolean,
    palette: LiquidGlassPalette,
    onToggleTheme: () -> Unit,
    onToggleAutoHeadlight: (Boolean) -> Unit,
    onToggleGlobalMaterial: (Boolean) -> Unit,
    onToggleClearIcons: (Boolean) -> Unit,
    onToggleFrostedCards: (Boolean) -> Unit,
    onToggleGuard: (Boolean) -> Unit,
    onNextBuiltinWallpaper: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    heroMode: String = "both",
    heroPos: String = "top-left",
    heroSize: String = "md",
    heroColor: String = "white",
    onHeroModeChange: (String) -> Unit = {},
    onHeroPosChange: (String) -> Unit = {},
    onHeroSizeChange: (String) -> Unit = {},
    onHeroColorChange: (String) -> Unit = {},
    onResetBottomCards: () -> Unit = {},
    onOpenMediaPermissionGuide: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val qrBitmap = remember(serverUrl) {
        QrCodeUtil.generateQrBitmap(serverUrl, 360)?.asImageBitmap()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .clickable(onClick = onDismiss)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        val dialogBg = if (isDarkMode) Color(0xEE141E33) else Color(0xF6F8FAFC)
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(SmoothCornerShape(36.dp, 0.6f))
                .background(dialogBg)
                .clickable(enabled = false) {}
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "基础设置（外观 · 守护 · 扫码配置）",
                        color = palette.primaryText,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "手机连车机热点扫码即可换图标、改名与传壁纸（昼夜自动调色）",
                        color = palette.secondaryText,
                        fontSize = 13.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.innerSurface)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "关闭",
                        tint = palette.primaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(SmoothCornerShape(18.dp, 0.6f))
                        .background(Color.White)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "扫码配置二维码",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "访问地址：$serverUrl",
                        color = palette.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("深色夜间模式（关闭为浅色白天）", color = palette.primaryText, fontSize = 13.sp)
                        Switch(checked = isDarkMode, onCheckedChange = { onToggleTheme() })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("全局玻璃材质（图标 + 卡片）", color = palette.primaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Switch(
                            checked = clearGlassIcons && frostedGlassCards,
                            onCheckedChange = onToggleGlobalMaterial
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(SmoothCornerShape(14.dp, 0.6f))
                            .background(palette.innerSurface)
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("图标材质", color = palette.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Switch(checked = clearGlassIcons, onCheckedChange = onToggleClearIcons)
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("卡片材质", color = palette.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Switch(checked = frostedGlassCards, onCheckedChange = onToggleFrostedCards)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("大灯自动联动昼夜模式", color = palette.primaryText, fontSize = 14.sp)
                        Switch(checked = autoHeadlightTheme, onCheckedChange = onToggleAutoHeadlight)
                    }

                    Text(
                        text = "主页时间天气（无底色纯文字）",
                        color = palette.primaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        HeroSettingChip("时间+天气", heroMode == "both", palette, Modifier.weight(1f)) { onHeroModeChange("both") }
                        HeroSettingChip("仅时间", heroMode == "time", palette, Modifier.weight(1f)) { onHeroModeChange("time") }
                        HeroSettingChip("白字", heroColor == "white", palette, Modifier.weight(0.75f)) { onHeroColorChange("white") }
                        HeroSettingChip("深字", heroColor == "dark", palette, Modifier.weight(0.75f)) { onHeroColorChange("dark") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        HeroSettingChip("左上", heroPos == "top-left", palette, Modifier.weight(1f)) { onHeroPosChange("top-left") }
                        HeroSettingChip("中间", heroPos == "center", palette, Modifier.weight(1f)) { onHeroPosChange("center") }
                        HeroSettingChip("右上", heroPos == "top-right", palette, Modifier.weight(1f)) { onHeroPosChange("top-right") }
                        HeroSettingChip("小", heroSize == "sm", palette, Modifier.weight(0.7f)) { onHeroSizeChange("sm") }
                        HeroSettingChip("中", heroSize == "md", palette, Modifier.weight(0.7f)) { onHeroSizeChange("md") }
                        HeroSettingChip("大", heroSize == "lg", palette, Modifier.weight(0.7f)) { onHeroSizeChange("lg") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        HeroSettingChip("恢复默认底部卡片", false, palette, Modifier.weight(1f)) { onResetBottomCards() }
                        HeroSettingChip("音乐权限(ADB)", false, palette, Modifier.weight(1f)) { onOpenMediaPermissionGuide() }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("休眠唤醒守护（放行空调/倒车）", color = palette.primaryText, fontSize = 14.sp)
                        Switch(checked = guardEnabled, onCheckedChange = onToggleGuard)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(SmoothCornerShape(14.dp, 0.6f))
                                .background(palette.innerSurface)
                                .clickable(onClick = onOpenAccessibilitySettings)
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "开启无障碍守护",
                                color = palette.primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(SmoothCornerShape(14.dp, 0.6f))
                                .background(palette.innerSurface)
                                .clickable(onClick = onOpenHomeSettings)
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "设为默认桌面",
                                color = palette.primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(SmoothCornerShape(14.dp, 0.6f))
                                .background(palette.innerSurface)
                                .clickable(onClick = onNextBuiltinWallpaper)
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "壁纸设置",
                                color = palette.primaryText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSettingChip(
    text: String,
    selected: Boolean,
    palette: LiquidGlassPalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(SmoothCornerShape(10.dp, 0.6f))
            .background(if (selected) palette.accent else palette.innerSurface)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) palette.accentOnColor else palette.primaryText,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
