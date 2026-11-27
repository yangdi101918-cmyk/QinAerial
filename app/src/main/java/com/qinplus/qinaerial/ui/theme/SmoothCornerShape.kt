package com.qinplus.qinaerial.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.tan

/**
 * 苹果 G2 曲率连续平滑圆角（Continuous Corner / iOS 60% 平滑度，严格外凸校验版）：
 * 直线段 -> 三次贝塞尔缓增曲率 -> 居中圆弧段 -> 三次贝塞尔缓降曲率 -> 直线段。
 */
class SmoothCornerShape(
    private val cornerRadius: Dp,
    private val smoothness: Float = 0.6f
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return Outline.Generic(Path())

        val rawR = with(density) { cornerRadius.toPx() }
        val maxR = min(w, h) / 2f
        val r = rawR.coerceIn(0f, maxR)
        if (r <= 0.5f) {
            return Outline.Generic(Path().apply {
                moveTo(0f, 0f); lineTo(w, 0f); lineTo(w, h); lineTo(0f, h); close()
            })
        }

        val s = smoothness.coerceIn(0f, 1f)
        val p = min(r * (1f + s), maxR)
        val effS = ((p / r) - 1f).coerceIn(0f, 1f)

        val arcAngle = (Math.PI / 2.0) * (1.0 - effS)
        val alpha = ((Math.PI / 2.0) - arcAngle) / 2.0
        val sinA = sin(alpha).toFloat()
        val cosA = cos(alpha).toFloat()

        // 相对各角顶点的局部外凸偏移
        val dx1 = r * (1f - sinA)
        val dy1 = r * (1f - cosA)
        val dx2 = r * (1f - cosA)
        val dy2 = r * (1f - sinA)

        val t = r * tan(alpha / 2.0).toFloat()
        val ix = dx1 + t * cosA
        val c1 = p - 0.55f * (p - ix)
        val k = (4.0 / 3.0 * tan(arcAngle / 4.0)).toFloat() * r

        val path = Path().apply {
            // 顶边
            moveTo(p, 0f)
            lineTo(w - p, 0f)

            // 右上角
            cubicTo(w - c1, 0f, w - ix, 0f, w - dx1, dy1)
            cubicTo(w - dx1 + k * cosA, dy1 + k * sinA, w - dx2 - k * sinA, dy2 - k * cosA, w - dx2, dy2)
            cubicTo(w, ix, w, c1, w, p)

            // 右边
            lineTo(w, h - p)

            // 右下角
            cubicTo(w, h - c1, w, h - ix, w - dx2, h - dy2)
            cubicTo(w - dx2 - k * sinA, h - dy2 + k * cosA, w - dx1 + k * cosA, h - dy1 - k * sinA, w - dx1, h - dy1)
            cubicTo(w - ix, h, w - c1, h, w - p, h)

            // 底边
            lineTo(p, h)

            // 左下角
            cubicTo(c1, h, ix, h, dx1, h - dy1)
            cubicTo(dx1 - k * cosA, h - dy1 - k * sinA, dx2 + k * sinA, h - dy2 + k * cosA, dx2, h - dy2)
            cubicTo(0f, h - ix, 0f, h - c1, 0f, h - p)

            // 左边
            lineTo(0f, p)

            // 左上角
            cubicTo(0f, c1, 0f, ix, dx2, dy2)
            cubicTo(dx2 + k * sinA, dy2 - k * cosA, dx1 - k * cosA, dy1 + k * sinA, dx1, dy1)
            cubicTo(ix, 0f, c1, 0f, p, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}
