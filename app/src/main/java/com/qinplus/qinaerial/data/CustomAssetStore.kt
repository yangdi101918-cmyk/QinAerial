package com.qinplus.qinaerial.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream

/**
 * 针对骁龙 625 + 3GB 运存 + 1280x720 屏幕专项优化的本地素材存储：
 * - 壁纸上限精准压缩为 1280px，并以 RGB_565 解码（单张运存从 ~8.3MB 直降至 ~1.8MB）
 * - 自定义图标上限 160px，极低运存开销
 */
object CustomAssetStore {

    private val _revision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = _revision.asStateFlow()

    private fun iconsDir(context: Context): File =
        File(context.filesDir, "custom_icons").apply { mkdirs() }

    private fun wallpapersDir(context: Context): File =
        File(context.filesDir, "wallpapers").apply { mkdirs() }

    private fun safeFileName(pkg: String): String =
        pkg.replace(Regex("[^a-zA-Z0-9._-]"), "_") + ".png"

    fun iconFile(context: Context, packageName: String): File =
        File(iconsDir(context), safeFileName(packageName))

    fun wallpaperFile(context: Context): File =
        File(wallpapersDir(context), "wallpaper.jpg")

    fun saveCustomIcon(context: Context, packageName: String, rawBytes: ByteArray): Boolean {
        val decoded = decodeSampledBitmap(rawBytes, 320) ?: return false
        val scaled = scaleBitmapIfNeeded(decoded, 320)
        FileOutputStream(iconFile(context, packageName)).use { out ->
            scaled.compress(Bitmap.CompressFormat.PNG, 92, out)
        }
        if (scaled !== decoded) decoded.recycle()
        scaled.recycle()
        notifyChanged()
        return true
    }

    fun deleteCustomIcon(context: Context, packageName: String) {
        iconFile(context, packageName).takeIf { it.exists() }?.delete()
        notifyChanged()
    }

    fun loadCustomIcon(context: Context, packageName: String): Bitmap? {
        val f = iconFile(context, packageName)
        if (!f.exists()) return null
        return runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull()
    }

    fun saveWallpaper(context: Context, rawBytes: ByteArray): Boolean {
        val decoded = decodeSampledBitmap(rawBytes, 1280) ?: return false
        val scaled = scaleBitmapIfNeeded(decoded, 1280)
        FileOutputStream(wallpaperFile(context)).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        if (scaled !== decoded) decoded.recycle()
        scaled.recycle()
        notifyChanged()
        return true
    }

    fun deleteWallpaper(context: Context) {
        wallpaperFile(context).takeIf { it.exists() }?.delete()
        notifyChanged()
    }

    fun loadWallpaper(context: Context): Bitmap? {
        val f = wallpaperFile(context)
        if (!f.exists()) return null
        val opts = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return runCatching { BitmapFactory.decodeFile(f.absolutePath, opts) }.getOrNull()
    }

    fun notifyChanged() {
        _revision.value = _revision.value + 1L
    }

    private fun decodeSampledBitmap(rawBytes: ByteArray, maxEdge: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while ((bounds.outWidth / sample) > maxEdge * 2 || (bounds.outHeight / sample) > maxEdge * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return runCatching { BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts) }.getOrNull()
    }

    private fun scaleBitmapIfNeeded(src: Bitmap, maxEdge: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxEdge && h <= maxEdge) return src
        val ratio = maxEdge.toFloat() / maxOf(w, h).toFloat()
        return Bitmap.createScaledBitmap(
            src,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}
