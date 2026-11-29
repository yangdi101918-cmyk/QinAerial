package com.qinplus.qinaerial.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

data class LiquidGlassPalette(
    val glassTop: Color,
    val glassBottom: Color,
    val clearGlassTop: Color,
    val clearGlassBottom: Color,
    val contentSurface: Color,
    val innerSurface: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val specularRimTop: Color,
    val specularRimBottom: Color,
    val sheenColor: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val accentOnColor: Color,
    val evGreen: Color,
    val frostedEnabled: Boolean
)

fun liquidGlassPalette(isDark: Boolean, frostedCards: Boolean = true): LiquidGlassPalette = if (isDark) {
    LiquidGlassPalette(
        glassTop = if (frostedCards) Color(0x6E162238) else Color(0xFF161F31),
        glassBottom = if (frostedCards) Color(0x880B1324) else Color(0xFF101827),
        clearGlassTop = if (frostedCards) Color(0x4A182640) else Color(0xE8162033),
        clearGlassBottom = if (frostedCards) Color(0x6B0D1628) else Color(0xF0101827),
        contentSurface = if (frostedCards) Color(0x8A10192B) else Color(0xFF141D2F),
        innerSurface = if (frostedCards) Color(0x26FFFFFF) else Color(0xFF1F2B42),
        borderTop = Color.Transparent,
        borderBottom = Color.Transparent,
        specularRimTop = Color.Transparent,
        specularRimBottom = Color.Transparent,
        sheenColor = if (frostedCards) Color(0x36FFFFFF) else Color.Transparent,
        primaryText = Color(0xFFF8FAFC),
        secondaryText = Color(0xFFC8D6EC),
        accent = Color(0xFF38BDF8),
        accentOnColor = Color(0xFF082F49),
        evGreen = Color(0xFF34D399),
        frostedEnabled = frostedCards
    )
} else {
    LiquidGlassPalette(
        glassTop = if (frostedCards) Color(0x45FFFFFF) else Color(0xCCFFFFFF),
        glassBottom = if (frostedCards) Color(0x28F8FCFF) else Color(0xCCF4F7FC),
        clearGlassTop = if (frostedCards) Color(0x70FFFFFF) else Color(0xF5FFFFFF),
        clearGlassBottom = if (frostedCards) Color(0x52EAF2FA) else Color(0xF5F4F7FC),
        contentSurface = if (frostedCards) Color(0xA6F8FAFC) else Color(0xFFFFFFFF),
        innerSurface = if (frostedCards) Color(0xB8FFFFFF) else Color(0xFFE9EFF7),
        borderTop = Color.Transparent,
        borderBottom = Color.Transparent,
        specularRimTop = Color.Transparent,
        specularRimBottom = Color.Transparent,
        sheenColor = if (frostedCards) Color(0x6BFFFFFF) else Color.Transparent,
        primaryText = Color(0xFF0F172A),
        secondaryText = Color(0xFF475569),
        accent = Color(0xFF0284C7),
        accentOnColor = Color(0xFFFFFFFF),
        evGreen = Color(0xFF059669),
        frostedEnabled = frostedCards
    )
}

private fun Modifier.opticalLiquidGlassSurface(
    palette: LiquidGlassPalette,
    cornerRadius: Dp,
    topTint: Color,
    bottomTint: Color,
    rimTop: Color,
    rimBottom: Color,
    refractionZoom: Float = 1.0f
): Modifier = composed {
    val backdrop = LocalLiquidGlassBackdrop.current
    val shape = SmoothCornerShape(cornerRadius, smoothness = 0.6f)
    var bounds by remember { mutableStateOf(Rect.Zero) }

    this
        .onGloballyPositioned { coords ->
            bounds = coords.boundsInRoot()
        }
        .clip(shape)
        .drawBehind {
            val bmp = backdrop.blurredBitmap
            if (palette.frostedEnabled && bmp != null && bounds.width > 1f && bounds.height > 1f && backdrop.rootWidthPx > 1f && backdrop.rootHeightPx > 1f) {
                val scaleX = bmp.width.toFloat() / backdrop.rootWidthPx
                val scaleY = bmp.height.toFloat() / backdrop.rootHeightPx
                val cx = (bounds.left + bounds.width * 0.5f) * scaleX
                val cy = (bounds.top + bounds.height * 0.5f) * scaleY
                val sw = (bounds.width * scaleX / refractionZoom).coerceAtLeast(1f)
                val sh = (bounds.height * scaleY / refractionZoom).coerceAtLeast(1f)
                val sx = (cx - sw * 0.5f).roundToInt().coerceIn(0, (bmp.width - 1).coerceAtLeast(0))
                val sy = (cy - sh * 0.5f).roundToInt().coerceIn(0, (bmp.height - 1).coerceAtLeast(0))
                val clampedW = sw.roundToInt().coerceIn(1, (bmp.width - sx).coerceAtLeast(1))
                val clampedH = sh.roundToInt().coerceIn(1, (bmp.height - sy).coerceAtLeast(1))
                drawImage(
                    image = bmp,
                    srcOffset = IntOffset(sx, sy),
                    srcSize = IntSize(clampedW, clampedH),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1))
                )
            }
            drawRect(
                brush = Brush.verticalGradient(colors = listOf(topTint, bottomTint))
            )
            if (palette.frostedEnabled) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.sheenColor, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.34f
                    )
                )
            }
        }
        .border(
            width = if (palette.frostedEnabled) 1.25.dp else 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(rimTop, Color(0x14FFFFFF), rimBottom),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = shape
        )
}

fun Modifier.liquidGlassCard(
    palette: LiquidGlassPalette,
    cornerRadius: Dp = 24.dp
): Modifier = opticalLiquidGlassSurface(
    palette = palette,
    cornerRadius = cornerRadius,
    topTint = palette.glassTop,
    bottomTint = palette.glassBottom,
    rimTop = palette.borderTop,
    rimBottom = palette.borderBottom,
    refractionZoom = 1.0f
)

fun Modifier.liquidGlassClearControl(
    palette: LiquidGlassPalette,
    cornerRadius: Dp = 28.dp
): Modifier = opticalLiquidGlassSurface(
    palette = palette,
    cornerRadius = cornerRadius,
    topTint = palette.clearGlassTop,
    bottomTint = palette.clearGlassBottom,
    rimTop = palette.specularRimTop,
    rimBottom = palette.specularRimBottom,
    refractionZoom = 1.0f
)

fun Modifier.standardContentSurface(
    palette: LiquidGlassPalette,
    cornerRadius: Dp = 42.dp
): Modifier = opticalLiquidGlassSurface(
    palette = palette,
    cornerRadius = cornerRadius,
    topTint = palette.contentSurface,
    bottomTint = palette.contentSurface,
    rimTop = palette.borderTop.copy(alpha = 0.45f),
    rimBottom = palette.borderBottom,
    refractionZoom = 1.02f
)

fun Modifier.liquidGlassPressScale(interactionSource: MutableInteractionSource): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "glass_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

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
