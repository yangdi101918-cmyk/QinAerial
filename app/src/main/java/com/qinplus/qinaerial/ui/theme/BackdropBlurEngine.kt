package com.qinplus.qinaerial.ui.theme

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrix as AndroidColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb

data class LiquidGlassBackdrop(
    val blurredBitmap: ImageBitmap? = null,
    val rootWidthPx: Float = 1280f,
    val rootHeightPx: Float = 720f
)

val LocalLiquidGlassBackdrop = staticCompositionLocalOf { LiquidGlassBackdrop() }

object BackdropBlurEngine {

    fun buildBlurredBackdrop(
        customWallpaper: Bitmap?,
        wallpaperIndex: Int,
        isDark: Boolean
    ): ImageBitmap {
        val w = 320
        val h = 180
        val base = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(base)

        if (customWallpaper != null && !customWallpaper.isRecycled) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            val cm = AndroidColorMatrix().apply { setSaturation(1.22f) }
            if (isDark) {
                val dim = AndroidColorMatrix(
                    floatArrayOf(
                        0.62f, 0f, 0f, 0f, -6f,
                        0f, 0.63f, 0f, 0f, -4f,
                        0f, 0f, 0.68f, 0f, 4f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                cm.postConcat(dim)
            }
            paint.colorFilter = ColorMatrixColorFilter(cm)
            val srcRatio = customWallpaper.width.toFloat() / customWallpaper.height.coerceAtLeast(1).toFloat()
            val dstRatio = w.toFloat() / h.toFloat()
            val srcRect = if (srcRatio > dstRatio) {
                val cropW = (customWallpaper.height * dstRatio).toInt()
                val left = ((customWallpaper.width - cropW) / 2).coerceAtLeast(0)
                android.graphics.Rect(left, 0, (left + cropW).coerceAtMost(customWallpaper.width), customWallpaper.height)
            } else {
                val cropH = (customWallpaper.width / dstRatio).toInt()
                val top = ((customWallpaper.height - cropH) / 2).coerceAtLeast(0)
                android.graphics.Rect(0, top, customWallpaper.width, (top + cropH).coerceAtMost(customWallpaper.height))
            }
            canvas.drawBitmap(customWallpaper, srcRect, android.graphics.Rect(0, 0, w, h), paint)
        } else {
            val preset = CELOSIA_WALLPAPERS[wallpaperIndex.coerceIn(0, CELOSIA_WALLPAPERS.lastIndex)]
            val colors = (if (isDark) preset.darkColors else preset.lightColors).map { it.toArgb() }.toIntArray()
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), colors, null, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

            val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.25f, h * 0.30f, w * 0.42f,
                    if (isDark) 0x5538BDF8 else 0x55FFFFFF,
                    0x00000000,
                    Shader.TileMode.CLAMP
                )
            }
            val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.78f, h * 0.68f, w * 0.46f,
                    if (isDark) 0x44818CF8 else 0x4438BDF8,
                    0x00000000,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), orb1)
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), orb2)
        }

        val pixels = IntArray(w * h)
        base.getPixels(pixels, 0, w, 0, 0, w, h)
        val temp = IntArray(w * h)
        repeat(3) {
            boxBlurHorizontal(pixels, temp, w, h, 9)
            boxBlurVertical(temp, pixels, w, h, 9)
        }
        base.setPixels(pixels, 0, w, 0, 0, w, h)
        return base.asImageBitmap()
    }

    private fun boxBlurHorizontal(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
        val div = r * 2 + 1
        for (y in 0 until h) {
            val row = y * w
            var rSum = 0
            var gSum = 0
            var bSum = 0
            for (i in -r..r) {
                val p = src[row + i.coerceIn(0, w - 1)]
                rSum += (p ushr 16) and 0xFF
                gSum += (p ushr 8) and 0xFF
                bSum += p and 0xFF
            }
            for (x in 0 until w) {
                dst[row + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                val outIdx = (x - r).coerceIn(0, w - 1)
                val inIdx = (x + r + 1).coerceIn(0, w - 1)
                val pOut = src[row + outIdx]
                val pIn = src[row + inIdx]
                rSum += ((pIn ushr 16) and 0xFF) - ((pOut ushr 16) and 0xFF)
                gSum += ((pIn ushr 8) and 0xFF) - ((pOut ushr 8) and 0xFF)
                bSum += (pIn and 0xFF) - (pOut and 0xFF)
            }
        }
    }

    private fun boxBlurVertical(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int) {
        val div = r * 2 + 1
        for (x in 0 until w) {
            var rSum = 0
            var gSum = 0
            var bSum = 0
            for (i in -r..r) {
                val p = src[i.coerceIn(0, h - 1) * w + x]
                rSum += (p ushr 16) and 0xFF
                gSum += (p ushr 8) and 0xFF
                bSum += p and 0xFF
            }
            for (y in 0 until h) {
                dst[y * w + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                val outY = (y - r).coerceIn(0, h - 1)
                val inY = (y + r + 1).coerceIn(0, h - 1)
                val pOut = src[outY * w + x]
                val pIn = src[inY * w + x]
                rSum += ((pIn ushr 16) and 0xFF) - ((pOut ushr 16) and 0xFF)
                gSum += ((pIn ushr 8) and 0xFF) - ((pOut ushr 8) and 0xFF)
                bSum += (pIn and 0xFF) - (pOut and 0xFF)
            }
        }
    }
}
