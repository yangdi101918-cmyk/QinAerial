package com.qinplus.qinaerial.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class LiquidGlassPalette(
    val glassTop: Color,
    val glassBottom: Color,
    val innerSurface: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val accentOnColor: Color,
    val evGreen: Color
)

fun liquidGlassPalette(isDark: Boolean, frostedCards: Boolean = true): LiquidGlassPalette = if (isDark) {
    LiquidGlassPalette(
        // 深色：磨砂玻璃（半透明） vs 纯净实色卡片
        glassTop = if (frostedCards) Color(0xA6162034) else Color(0xFF161F31),
        glassBottom = if (frostedCards) Color(0xB80F172A) else Color(0xFF101827),
        innerSurface = if (frostedCards) Color(0x1EFFFFFF) else Color(0xFF1F2B42),
        borderTop = if (frostedCards) Color(0x26FFFFFF) else Color(0xFF283754),
        borderBottom = if (frostedCards) Color(0x1CFFFFFF) else Color(0xFF202D46),
        primaryText = Color(0xFFF8FAFC),
        secondaryText = Color(0xFFB6C6DF),
        accent = Color(0xFF38BDF8),
        accentOnColor = Color(0xFF082F49),
        evGreen = Color(0xFF34D399)
    )
} else {
    LiquidGlassPalette(
        // 白天：柔雾磨砂玻璃 vs 干净纯白实色卡片
        glassTop = if (frostedCards) Color(0xCCFFFFFF) else Color(0xFFFFFFFF),
        glassBottom = if (frostedCards) Color(0xB8F1F5F9) else Color(0xFFF4F7FC),
        innerSurface = if (frostedCards) Color(0xB8FFFFFF) else Color(0xFFE9EFF7),
        borderTop = if (frostedCards) Color(0x1C0F172A) else Color(0xFFDBE4F0),
        borderBottom = if (frostedCards) Color(0x140F172A) else Color(0xFFD2DCEB),
        primaryText = Color(0xFF0F172A),
        secondaryText = Color(0xFF475569),
        accent = Color(0xFF0284C7),
        accentOnColor = Color(0xFFFFFFFF),
        evGreen = Color(0xFF059669)
    )
}

/**
 * 细腻磨砂玻璃卡片材质（统一 1dp 细边 + G2 平滑圆角，针对骁龙 625 60fps 流畅渲染）。
 */
fun Modifier.liquidGlassCard(
    palette: LiquidGlassPalette,
    cornerRadius: Dp = 24.dp
): Modifier {
    val shape = SmoothCornerShape(cornerRadius, smoothness = 0.6f)
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(palette.glassTop, palette.glassBottom)
            ),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(palette.borderTop, palette.borderBottom)
            ),
            shape = shape
        )
}

/**
 * 单套标准图标的昼夜自适应 GPU 滤镜（零额外内存拷贝）：
 * 夜间自动压暗防眩光（约 0.78x 亮度 + 0.86x 饱和度 + 柔和冷暗调），白天保持原色清亮通透。
 */
fun adaptiveIconColorFilter(isDark: Boolean): ColorFilter? {
    if (!isDark) return null
    val sat = ColorMatrix().apply { setToSaturation(0.86f) }
    val dim = ColorMatrix(
        floatArrayOf(
            0.78f, 0f, 0f, 0f, -6f,
            0f, 0.78f, 0f, 0f, -4f,
            0f, 0f, 0.82f, 0f, 2f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    dim.timesAssign(sat)
    return ColorFilter.colorMatrix(dim)
}

/**
 * 单张自定义壁纸的昼夜自适应 GPU 滤镜（零额外内存拷贝）：
 * 夜间自动压暗至约 0.56x 亮度 + 柔和冷暗调，防止夜间行车晃眼；白天保持清晰原色。
 */
fun adaptiveWallpaperColorFilter(isDark: Boolean): ColorFilter? {
    if (!isDark) return null
    val sat = ColorMatrix().apply { setToSaturation(0.86f) }
    val dim = ColorMatrix(
        floatArrayOf(
            0.56f, 0f, 0f, 0f, -8f,
            0f, 0.57f, 0f, 0f, -6f,
            0f, 0f, 0.62f, 0f, 2f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    dim.timesAssign(sat)
    return ColorFilter.colorMatrix(dim)
}

data class WallpaperPreset(
    val name: String,
    val darkColors: List<Color>,
    val lightColors: List<Color>
)

val CELOSIA_WALLPAPERS = listOf(
    WallpaperPreset(
        name = "Celosia 深海蓝",
        darkColors = listOf(Color(0xFF071124), Color(0xFF0F2547), Color(0xFF1D3B6B)),
        lightColors = listOf(Color(0xFFE0F2FE), Color(0xFFDBEAFE), Color(0xFFFCE7F3))
    ),
    WallpaperPreset(
        name = "Celosia 极光紫",
        darkColors = listOf(Color(0xFF130B29), Color(0xFF2B144D), Color(0xFF163059)),
        lightColors = listOf(Color(0xFFEDE9FE), Color(0xFFE0E7FF), Color(0xFFCFFAFE))
    ),
    WallpaperPreset(
        name = "Celosia 暮光金",
        darkColors = listOf(Color(0xFF1A100C), Color(0xFF3D2214), Color(0xFF0F172A)),
        lightColors = listOf(Color(0xFFFEF3C7), Color(0xFFFFEDD5), Color(0xFFE0F2FE))
    )
)

@Composable
fun wallpaperBrush(index: Int, isDark: Boolean): Brush {
    val preset = CELOSIA_WALLPAPERS[index.coerceIn(0, CELOSIA_WALLPAPERS.lastIndex)]
    return Brush.linearGradient(colors = if (isDark) preset.darkColors else preset.lightColors)
}
