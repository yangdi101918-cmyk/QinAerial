package com.qinplus.qinaerial.media

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import com.qinplus.qinaerial.data.MediaState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object MediaStateHolder {
    private val _state = MutableStateFlow(MediaState())
    val state: StateFlow<MediaState> = _state.asStateFlow()

    @Volatile
    private var activeController: MediaController? = null

    fun updatePermission(granted: Boolean) {
        if (!granted) {
            activeController = null
            _state.value = MediaState(hasPermission = false)
        } else {
            _state.value = _state.value.copy(hasPermission = true)
        }
    }

    fun bindController(controller: MediaController?) {
        activeController = controller
        if (controller == null) {
            _state.value = MediaState(hasPermission = true, hasActiveSession = false)
            return
        }
        updateFromController(controller)
    }

    fun refreshPosition() {
        activeController?.let { updateFromController(it) }
    }

    fun updateFromController(controller: MediaController) {
        val meta = controller.metadata
        val playback = controller.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?.takeIf { it.isNotBlank() } ?: "正在播放媒体"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?.takeIf { it.isNotBlank() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM)
            ?.takeIf { it.isNotBlank() }
            ?: controller.packageName
        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val pos = playback?.position?.coerceAtLeast(0L) ?: 0L
        val playing = playback?.state == PlaybackState.STATE_PLAYING

        _state.value = MediaState(
            hasPermission = true,
            hasActiveSession = true,
            title = title,
            artist = artist,
            sourcePackage = controller.packageName,
            isPlaying = playing,
            positionMs = pos,
            durationMs = duration,
            albumArt = art
        )
    }

    fun skipPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    fun togglePlayPause() {
        val controller = activeController ?: return
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (isPlaying) controller.transportControls.pause() else controller.transportControls.play()
    }

    fun skipNext() {
        activeController?.transportControls?.skipToNext()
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

    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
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
