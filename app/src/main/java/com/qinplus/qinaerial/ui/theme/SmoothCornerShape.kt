package com.qinplus.qinaerial.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.min

/**
 * 针对 Android 10 (DiLink 3.0 / Adreno 506) 专项抗锯齿圆角：
 * Android 10 对自定义 Path（Outline.Generic）硬件裁剪不支持抗锯齿会产生明显锯齿，
 * 改用系统原生硬件抗锯齿 RoundRect（Outline.Rounded），彻底消除卡片与图标边缘锯齿并提升渲染帧率。
 */
class SmoothCornerShape(
    private val cornerRadius: Dp,
    @Suppress("UNUSED_PARAMETER") private val smoothness: Float = 0.6f
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            return Outline.Rounded(RoundRect(0f, 0f, 0f, 0f, CornerRadius.Zero))
        }
        val rawR = with(density) { cornerRadius.toPx() }
        val r = rawR.coerceIn(0f, min(w, h) / 2f)
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = w,
                bottom = h,
                cornerRadius = CornerRadius(r, r)
            )
        )
    }
}
