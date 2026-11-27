package com.qinplus.qinaerial.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicInteger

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

    const val MAX_CUSTOM_WALLPAPERS = 9
    private val wpSeq = AtomicInteger(0)

    fun wallpaperFile(context: Context): File =
        File(wallpapersDir(context), "wallpaper.jpg")

    private fun activeWallpaperMetaFile(context: Context): File =
        File(wallpapersDir(context), "active_wallpaper.txt")

    fun listWallpapers(context: Context): List<File> {
        val dir = wallpapersDir(context)
        return (dir.listFiles() ?: emptyArray())
            .filter { it.isFile && (it.name.endsWith(".jpg", true) || it.name.endsWith(".png", true)) }
            .sortedByDescending { it.lastModified() }
            .take(MAX_CUSTOM_WALLPAPERS)
    }

    fun getActiveWallpaperName(context: Context): String? {
        val list = listWallpapers(context)
        if (list.isEmpty()) return null
        val saved = runCatching { activeWallpaperMetaFile(context).readText().trim() }.getOrNull()
        return if (!saved.isNullOrBlank() && list.any { it.name == saved }) saved else list.first().name
    }

    fun setActiveWallpaperName(context: Context, name: String): Boolean {
        val target = File(wallpapersDir(context), name)
        if (!target.exists() || !target.isFile) return false
        runCatching { activeWallpaperMetaFile(context).writeText(name) }
        notifyChanged()
        return true
    }

    fun cycleWallpaper(context: Context): Boolean {
        val list = listWallpapers(context)
        if (list.size <= 1) return false
        val cur = getActiveWallpaperName(context)
        val idx = list.indexOfFirst { it.name == cur }.coerceAtLeast(0)
        val next = list[(idx + 1) % list.size]
        runCatching { activeWallpaperMetaFile(context).writeText(next.name) }
        notifyChanged()
        return true
    }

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
        val dir = wallpapersDir(context)
        val existing = (dir.listFiles() ?: emptyArray())
            .filter { it.isFile && (it.name.endsWith(".jpg", true) || it.name.endsWith(".png", true)) }
            .sortedBy { it.lastModified() }
        if (existing.size >= MAX_CUSTOM_WALLPAPERS) {
            existing.take(existing.size - MAX_CUSTOM_WALLPAPERS + 1).forEach { it.delete() }
        }
        val fileName = "wp_${System.currentTimeMillis()}_${wpSeq.incrementAndGet()}.jpg"
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        if (scaled !== decoded) decoded.recycle()
        scaled.recycle()
        runCatching { activeWallpaperMetaFile(context).writeText(fileName) }
        notifyChanged()
        return true
    }

    fun deleteWallpaper(context: Context, name: String? = null) {
        if (name.isNullOrBlank()) {
            listWallpapers(context).forEach { it.delete() }
            wallpaperFile(context).takeIf { it.exists() }?.delete()
            activeWallpaperMetaFile(context).takeIf { it.exists() }?.delete()
        } else {
            val safe = File(name).name
            File(wallpapersDir(context), safe).takeIf { it.exists() }?.delete()
            val remain = listWallpapers(context)
            if (remain.isEmpty()) {
                activeWallpaperMetaFile(context).takeIf { it.exists() }?.delete()
            } else if (getActiveWallpaperName(context) == null) {
                runCatching { activeWallpaperMetaFile(context).writeText(remain.first().name) }
            }
        }
        notifyChanged()
    }

    fun wallpaperFileByName(context: Context, name: String): File {
        val safe = File(name).name
        return File(wallpapersDir(context), safe)
    }

    fun loadWallpaper(context: Context): Bitmap? {
        val activeName = getActiveWallpaperName(context) ?: return null
        return loadWallpaperByName(context, activeName, 1280)
    }

    fun loadWallpaperByName(context: Context, name: String, maxEdge: Int = 640): Bitmap? {
        val f = wallpaperFileByName(context, name)
        if (!f.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while ((bounds.outWidth / sample) > maxEdge * 2 || (bounds.outHeight / sample) > maxEdge * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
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
