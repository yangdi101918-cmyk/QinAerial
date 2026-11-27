package com.qinplus.qinaerial.media

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.view.KeyEvent
import com.qinplus.qinaerial.data.MediaState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object MediaStateHolder {
    private val _state = MutableStateFlow(MediaState())
    val state: StateFlow<MediaState> = _state.asStateFlow()

    @Volatile
    private var activeController: MediaController? = null

    fun adbGrantCommand(context: Context): String =
        "cmd notification allow_listener ${context.packageName}/${MediaBridgeService::class.java.name}"

    fun updatePermission(granted: Boolean) {
        if (!granted) {
            activeController = null
            _state.value = _state.value.copy(hasPermission = false)
        } else {
            _state.value = _state.value.copy(hasPermission = true)
        }
    }

    fun bindController(controller: MediaController?) {
        activeController = controller
        if (controller == null) {
            _state.value = _state.value.copy(hasPermission = true, hasActiveSession = false)
            return
        }
        updateFromController(controller)
    }

    fun refreshPosition() {
        val controller = activeController ?: return
        val playback = controller.playbackState ?: return
        val basePos = playback.position.coerceAtLeast(0L)
        val isPlaying = playback.state == PlaybackState.STATE_PLAYING
        val computedPos = if (isPlaying && playback.lastPositionUpdateTime > 0L) {
            val elapsed = (SystemClock.elapsedRealtime() - playback.lastPositionUpdateTime).coerceAtLeast(0L)
            (basePos + (elapsed * playback.playbackSpeed).toLong()).coerceAtLeast(0L)
        } else {
            basePos
        }
        val cur = _state.value
        val clamped = if (cur.durationMs > 0L) computedPos.coerceIn(0L, cur.durationMs) else computedPos
        if (clamped != cur.positionMs || isPlaying != cur.isPlaying) {
            _state.value = cur.copy(positionMs = clamped, isPlaying = isPlaying)
        }
    }

    fun updateFromController(controller: MediaController) {
        val meta = controller.metadata
        val playback = controller.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?.takeIf { it.isNotBlank() } ?: "正在播放媒体"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?.takeIf { it.isNotBlank() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?.takeIf { it.isNotBlank() }
            ?: controller.packageName
        val album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM)
            ?.takeIf { it.isNotBlank() } ?: ""
        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val pos = playback?.position?.coerceAtLeast(0L) ?: 0L
        val playing = playback?.state == PlaybackState.STATE_PLAYING
        val metaLyric = meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?.takeIf { it.isNotBlank() && it != artist && it != title }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_DESCRIPTION)
            ?.takeIf { it.isNotBlank() && it != artist && it != title }

        val prev = _state.value
        val sameSong = prev.title == title && prev.sourcePackage == controller.packageName
        val nextLine = metaLyric ?: if (sameSong) prev.lyricsLine else ""
        val nextHistory = when {
            !sameSong -> if (!metaLyric.isNullOrBlank()) listOf(metaLyric) else emptyList()
            !metaLyric.isNullOrBlank() && prev.lyricsHistory.lastOrNull() != metaLyric ->
                (prev.lyricsHistory + metaLyric).takeLast(6)
            else -> prev.lyricsHistory
        }

        _state.value = MediaState(
            hasPermission = true,
            hasActiveSession = true,
            title = title,
            artist = artist,
            album = album,
            sourcePackage = controller.packageName,
            isPlaying = playing,
            positionMs = pos,
            durationMs = duration,
            albumArt = art,
            lyricsLine = nextLine,
            lyricsHistory = nextHistory
        )
    }

    fun updateLyricLine(pkg: String, line: String) {
        val clean = line.trim()
        if (clean.isBlank()) return
        val cur = _state.value
        if (cur.sourcePackage.isNotBlank() && cur.sourcePackage != pkg) return
        if (clean == cur.title || clean == cur.artist) return
        if (clean == cur.lyricsLine) return
        _state.value = cur.copy(
            lyricsLine = clean,
            lyricsHistory = (cur.lyricsHistory + clean).takeLast(6)
        )
    }

    private fun dispatchMediaKey(context: Context, keyCode: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val now = SystemClock.uptimeMillis()
        am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
    }

    fun skipPrevious(context: Context) {
        val ctrl = activeController
        if (ctrl != null) {
            ctrl.transportControls.skipToPrevious()
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun togglePlayPause(context: Context) {
        val ctrl = activeController
        if (ctrl != null) {
            val isPlaying = ctrl.playbackState?.state == PlaybackState.STATE_PLAYING
            if (isPlaying) ctrl.transportControls.pause() else ctrl.transportControls.play()
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            _state.value = _state.value.copy(isPlaying = !_state.value.isPlaying)
        }
    }

    fun skipNext(context: Context) {
        val ctrl = activeController
        if (ctrl != null) {
            ctrl.transportControls.skipToNext()
        } else {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun seekTo(positionMs: Long) {
        activeController?.transportControls?.seekTo(positionMs.coerceAtLeast(0L))
        _state.value = _state.value.copy(positionMs = positionMs.coerceAtLeast(0L))
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(context.packageName)
    }

    fun openNotificationListenerSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}

class MediaBridgeService : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private var currentController: MediaController? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            currentController?.let { MediaStateHolder.updateFromController(it) }
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            currentController?.let { MediaStateHolder.updateFromController(it) }
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            selectPrimaryController(controllers)
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        MediaStateHolder.updatePermission(true)
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        sessionManager = manager
        val component = ComponentName(this, MediaBridgeService::class.java)
        runCatching {
            manager?.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            selectPrimaryController(manager?.getActiveSessions(component))
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        val pkg = sbn?.packageName ?: return
        val n = sbn.notification ?: return
        val ticker = n.tickerText?.toString()?.trim().orEmpty()
        val extras = n.extras
        val sub = extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val candidate = when {
            ticker.isNotBlank() -> ticker
            sub.isNotBlank() -> sub
            else -> text
        }
        if (candidate.isNotBlank()) {
            MediaStateHolder.updateLyricLine(pkg, candidate)
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        cleanup()
    }

    override fun onDestroy() {
        cleanup()
        super.onDestroy()
    }

    private fun selectPrimaryController(controllers: List<MediaController>?) {
        currentController?.unregisterCallback(controllerCallback)
        val target = controllers?.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers?.firstOrNull()

        currentController = target
        target?.registerCallback(controllerCallback)
        MediaStateHolder.bindController(target)
    }

    private fun cleanup() {
        currentController?.unregisterCallback(controllerCallback)
        currentController = null
        runCatching {
            sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        }
        MediaStateHolder.bindController(null)
    }
}
