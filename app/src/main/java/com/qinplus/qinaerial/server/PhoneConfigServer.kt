package com.qinplus.qinaerial.server

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import androidx.core.graphics.drawable.toBitmap
import com.qinplus.qinaerial.data.AppRepository
import com.qinplus.qinaerial.data.CustomAssetStore
import com.qinplus.qinaerial.data.LauncherPreferences
import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

/**
 * 审计加固版局域网配置服务：
 * 直接按 Content-Length 从 session.inputStream 读取完整 POST 请求体，
 * 彻底规避 NanoHTTPD parseBody() 在大图 Base64 (>1KB) 上传时的临时文件与截断问题。
 */
class PhoneConfigServer(
    private val context: Context,
    private val preferences: LauncherPreferences,
    port: Int = 8088
) : NanoHTTPD(port) {

    private val webHtml: String by lazy {
        context.assets.open("web/index.html").bufferedReader().use { it.readText() }
    }

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri ?: "/"
        val method = session.method

        return try {
            when {
                method == Method.GET && (uri == "/" || uri == "/index.html") -> {
                    newFixedLengthResponse(Response.Status.OK, "text/html; charset=utf-8", webHtml)
                }
                method == Method.GET && uri == "/api/apps" -> handleGetApps()
                method == Method.GET && uri == "/api/icon" -> handleGetIcon(session)
                method == Method.POST && uri == "/api/app/icon" -> handleUploadIcon(session)
                method == Method.POST && uri == "/api/app/icon/reset" -> handleResetIcon(session)
                method == Method.POST && uri == "/api/app/meta" -> handleUpdateMeta(session)
                method == Method.GET && uri == "/api/wallpaper/image" -> handleGetWallpaperImage(session)
                method == Method.POST && uri == "/api/wallpaper" -> handleUploadWallpaper(session)
                method == Method.POST && uri == "/api/wallpaper/select" -> handleSelectWallpaper(session)
                method == Method.POST && uri == "/api/wallpaper/delete" -> handleDeleteWallpaper(session)
                method == Method.POST && uri == "/api/wallpaper/reset" -> handleResetWallpaper(session)
                else -> newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Not Found")
            }
        } catch (e: Exception) {
            val err = JSONObject().put("ok", false).put("error", e.message ?: "error").toString()
            jsonResponse(Response.Status.INTERNAL_ERROR, err)
        }
    }

    private fun handleGetApps(): Response = runBlocking {
        val cfg = preferences.getCurrentConfig()
        val apps = AppRepository.loadInstalledApps(context, cfg.customLabels)
        val arr = JSONArray()
        apps.forEach { app ->
            arr.put(JSONObject().apply {
                put("pkg", app.packageName)
                put("originalLabel", app.originalLabel)
                put("customLabel", app.customLabel ?: "")
                put("displayLabel", app.displayLabel)
                put("hasCustomIcon", CustomAssetStore.iconFile(context, app.packageName).exists())
                put("pinned", app.packageName in cfg.pinnedPackages)
                put("hidden", app.packageName in cfg.hiddenPackages)
            })
        }
        val activeWp = CustomAssetStore.getActiveWallpaperName(context)
        val wpArr = JSONArray()
        CustomAssetStore.listWallpapers(context).forEach { f ->
            wpArr.put(JSONObject().apply {
                put("name", f.name)
                put("active", f.name == activeWp)
            })
        }
        val root = JSONObject().apply {
            put("ok", true)
            put("hasWallpaper", wpArr.length() > 0)
            put("maxWallpapers", CustomAssetStore.MAX_CUSTOM_WALLPAPERS)
            put("wallpapers", wpArr)
            put("apps", arr)
        }
        jsonResponse(Response.Status.OK, root.toString())
    }

    private fun handleGetIcon(session: IHTTPSession): Response {
        val pkg = session.parameters["pkg"]?.firstOrNull()
            ?: return newFixedLengthResponse(Response.Status.BAD_REQUEST, MIME_PLAINTEXT, "missing pkg")

        val customFile = CustomAssetStore.iconFile(context, pkg)
        if (customFile.exists()) {
            val bytes = customFile.readBytes()
            return newFixedLengthResponse(Response.Status.OK, "image/png", ByteArrayInputStream(bytes), bytes.size.toLong())
        }

        val drawable = runCatching { context.packageManager.getApplicationIcon(pkg) }.getOrNull()
            ?: return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "no icon")
        val bmp = drawable.toBitmap(96, 96)
        val baos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 90, baos)
        bmp.recycle()
        val bytes = baos.toByteArray()
        return newFixedLengthResponse(Response.Status.OK, "image/png", ByteArrayInputStream(bytes), bytes.size.toLong())
    }

    private fun handleUploadIcon(session: IHTTPSession): Response {
        val body = readJsonBody(session)
        val pkg = body.optString("pkg", "")
        val dataBase64 = body.optString("imageBase64", "")
        if (pkg.isBlank() || dataBase64.isBlank()) {
            return jsonResponse(Response.Status.BAD_REQUEST, JSONObject().put("ok", false).toString())
        }
        val pureBase64 = dataBase64.substringAfter("base64,", dataBase64)
        val bytes = Base64.decode(pureBase64, Base64.DEFAULT)
        val saved = CustomAssetStore.saveCustomIcon(context, pkg, bytes)
        return jsonResponse(Response.Status.OK, JSONObject().put("ok", saved).toString())
    }

    private fun handleResetIcon(session: IHTTPSession): Response {
        val body = readJsonBody(session)
        val pkg = body.optString("pkg", "")
        if (pkg.isNotBlank()) {
            CustomAssetStore.deleteCustomIcon(context, pkg)
        }
        return jsonResponse(Response.Status.OK, JSONObject().put("ok", true).toString())
    }

    private fun handleUpdateMeta(session: IHTTPSession): Response = runBlocking {
        val body = readJsonBody(session)
        val pkg = body.optString("pkg", "")
        if (pkg.isBlank()) {
            return@runBlocking jsonResponse(Response.Status.BAD_REQUEST, JSONObject().put("ok", false).toString())
        }
        if (body.has("customLabel")) {
            preferences.setCustomLabel(pkg, body.optString("customLabel", ""))
        }
        if (body.has("pinned")) {
            preferences.setPinnedPackage(pkg, body.optBoolean("pinned", false))
        }
        if (body.has("hidden")) {
            preferences.setHiddenPackage(pkg, body.optBoolean("hidden", false))
        }
        CustomAssetStore.notifyChanged()
        jsonResponse(Response.Status.OK, JSONObject().put("ok", true).toString())
    }

    private fun handleUploadWallpaper(session: IHTTPSession): Response {
        val body = readJsonBody(session)
        val dataBase64 = body.optString("imageBase64", "")
        if (dataBase64.isBlank()) {
            return jsonResponse(Response.Status.BAD_REQUEST, JSONObject().put("ok", false).toString())
        }
        val pureBase64 = dataBase64.substringAfter("base64,", dataBase64)
        val bytes = Base64.decode(pureBase64, Base64.DEFAULT)
        val saved = CustomAssetStore.saveWallpaper(context, bytes)
        return jsonResponse(Response.Status.OK, JSONObject().put("ok", saved).toString())
    }

    private fun handleGetWallpaperImage(session: IHTTPSession): Response {
        val name = session.parameters["name"]?.firstOrNull()
            ?: return newFixedLengthResponse(Response.Status.BAD_REQUEST, MIME_PLAINTEXT, "missing name")
        val f = CustomAssetStore.wallpaperFileByName(context, name)
        if (!f.exists()) return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "not found")
        val bytes = f.readBytes()
        return newFixedLengthResponse(Response.Status.OK, "image/jpeg", ByteArrayInputStream(bytes), bytes.size.toLong())
    }

    private fun handleSelectWallpaper(session: IHTTPSession): Response {
        val body = readJsonBody(session)
        val name = body.optString("name", "")
        val ok = name.isNotBlank() && CustomAssetStore.setActiveWallpaperName(context, name)
        return jsonResponse(Response.Status.OK, JSONObject().put("ok", ok).toString())
    }

    private fun handleDeleteWallpaper(session: IHTTPSession): Response {
        val body = readJsonBody(session)
        val name = body.optString("name", "")
        if (name.isNotBlank()) CustomAssetStore.deleteWallpaper(context, name)
        return jsonResponse(Response.Status.OK, JSONObject().put("ok", true).toString())
    }

    private fun handleResetWallpaper(session: IHTTPSession): Response {
        readJsonBody(session)
        CustomAssetStore.deleteWallpaper(context, null)
        return jsonResponse(Response.Status.OK, JSONObject().put("ok", true).toString())
    }

    private fun readJsonBody(session: IHTTPSession): JSONObject {
        val len = session.headers["content-length"]?.toIntOrNull() ?: 0
        if (len <= 0 || len > MAX_BODY_BYTES) return JSONObject()
        val buf = ByteArray(len)
        val input = session.inputStream
        var read = 0
        while (read < len) {
            val n = input.read(buf, read, len - read)
            if (n <= 0) break
            read += n
        }
        val raw = String(buf, 0, read, Charsets.UTF_8)
        return runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
    }

    private fun jsonResponse(status: Response.Status, json: String): Response =
        newFixedLengthResponse(status, "application/json; charset=utf-8", json)

    companion object {
        private const val MAX_BODY_BYTES = 8 * 1024 * 1024 // 8MB 上限
    }
}
