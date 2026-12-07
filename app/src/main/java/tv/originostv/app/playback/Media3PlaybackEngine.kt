package tv.originostv.app.playback

import android.content.Context
import android.net.Uri
import android.os.Looper
import android.view.SurfaceView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory

/**
 * Media3-backed playback adapter.
 *
 * All methods are main-thread confined. HTTP cleartext is intentionally rejected:
 * the app does not globally weaken Android's cleartext network policy.
 */
class Media3PlaybackEngine(context: Context) : PlaybackEngine {
    override val engineId: String = "media3-1.11.1"

    private val appContext = context.applicationContext
    private var player: ExoPlayer? = null
    private var listener: PlaybackListener? = null
    private var currentRequest: PlaybackRequest? = null
    private var currentSnapshot = PlaybackSnapshot()
    private var playRequested = false

    private val media3Listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (currentSnapshot.state == PlaybackState.FAILED ||
                currentSnapshot.state == PlaybackState.RELEASED
            ) return

            val mapped = when (playbackState) {
                Player.STATE_BUFFERING -> PlaybackState.BUFFERING
                Player.STATE_READY -> when {
                    player?.isPlaying == true -> PlaybackState.PLAYING
                    playRequested -> PlaybackState.PAUSED
                    else -> PlaybackState.READY
                }
                Player.STATE_ENDED -> PlaybackState.ENDED
                else -> PlaybackState.IDLE
            }
            publish(mapped)
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (currentSnapshot.state == PlaybackState.FAILED ||
                currentSnapshot.state == PlaybackState.RELEASED
            ) return
            val state = if (isPlaying) {
                PlaybackState.PLAYING
            } else if (player?.playbackState == Player.STATE_READY && playRequested) {
                PlaybackState.PAUSED
            } else if (player?.playbackState == Player.STATE_READY) {
                PlaybackState.READY
            } else {
                currentSnapshot.state
            }
            publish(state)
        }

        override fun onPlayerError(error: PlaybackException) {
            val codeName = error.errorCodeName
            val code = when {
                codeName.contains("TIMEOUT", ignoreCase = true) -> PlaybackErrorCode.TIMEOUT
                codeName.contains("NETWORK", ignoreCase = true) ||
                    codeName.contains("CONNECTION", ignoreCase = true) -> PlaybackErrorCode.NETWORK
                codeName.contains("DRM", ignoreCase = true) -> PlaybackErrorCode.DRM
                codeName.contains("DECOD", ignoreCase = true) -> PlaybackErrorCode.DECODER
                codeName.contains("UNSUPPORTED", ignoreCase = true) ||
                    codeName.contains("PARSING", ignoreCase = true) -> PlaybackErrorCode.UNSUPPORTED_FORMAT
                else -> PlaybackErrorCode.ENGINE
            }
            val message = when (code) {
                PlaybackErrorCode.TIMEOUT -> "媒体源响应超时"
                PlaybackErrorCode.NETWORK -> "网络连接失败，请检查网络或媒体源"
                PlaybackErrorCode.DRM -> "媒体内容受到数字版权保护，当前设备或授权不支持"
                PlaybackErrorCode.DECODER -> "设备解码器无法播放此媒体"
                PlaybackErrorCode.UNSUPPORTED_FORMAT -> "媒体格式或封装暂不支持"
                else -> "播放器发生错误"
            }
            publish(
                PlaybackState.FAILED,
                PlaybackFailure(
                    code = code,
                    message = message,
                    recoverable = code == PlaybackErrorCode.NETWORK ||
                        code == PlaybackErrorCode.TIMEOUT,
                    engineCode = codeName
                )
            )
        }

        override fun onRenderedFirstFrame() {
            listener?.onFirstFrameRendered()
        }
    }

    override fun setListener(listener: PlaybackListener?) {
        checkMainThread()
        this.listener = listener
    }

    override fun open(request: PlaybackRequest) {
        checkMainThread()
        try {
            validateRequest(request)
            player?.release()
            currentRequest = request
            playRequested = false

            val httpFactory = DefaultHttpDataSource.Factory().apply {
                setConnectTimeoutMs(CONNECT_TIMEOUT_MS)
                setReadTimeoutMs(READ_TIMEOUT_MS)
                setAllowCrossProtocolRedirects(false)
                setDefaultRequestProperties(request.headers)
            }
            val dataSourceFactory = DefaultDataSource.Factory(appContext, httpFactory)
            val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            val newPlayer = ExoPlayer.Builder(appContext)
                .setMediaSourceFactory(mediaSourceFactory)
                .build()
            player = newPlayer
            newPlayer.addListener(media3Listener)

            val itemBuilder = MediaItem.Builder()
                .setUri(Uri.parse(request.uri.trim()))
            request.mimeType?.let { itemBuilder.setMimeType(it) }
            request.title?.let {
                itemBuilder.setMediaMetadata(MediaMetadata.Builder().setTitle(it).build())
            }
            newPlayer.setMediaItem(itemBuilder.build())
            request.startPositionMs?.let { newPlayer.seekTo(it) }
            publish(PlaybackState.PREPARING)
            newPlayer.prepare()
        } catch (error: IllegalArgumentException) {
            publishFailure(
                PlaybackErrorCode.INVALID_REQUEST,
                "媒体地址或请求参数无效",
                false,
                error.javaClass.simpleName
            )
        } catch (error: Exception) {
            publishFailure(
                PlaybackErrorCode.ENGINE,
                "播放器初始化失败",
                false,
                error.javaClass.simpleName
            )
        }
    }

    override fun play() {
        checkMainThread()
        val activePlayer = player ?: return
        playRequested = true
        activePlayer.play()
        if (activePlayer.playbackState == Player.STATE_READY && !activePlayer.isPlaying) {
            publish(PlaybackState.PAUSED)
        }
    }

    override fun pause() {
        checkMainThread()
        val activePlayer = player ?: return
        playRequested = false
        activePlayer.pause()
        if (activePlayer.playbackState == Player.STATE_READY) {
            publish(PlaybackState.PAUSED)
        }
    }

    override fun seekTo(positionMs: Long) {
        checkMainThread()
        require(positionMs >= 0L) { "Seek position must be zero or greater" }
        player?.seekTo(positionMs)
    }

    override fun stop() {
        checkMainThread()
        playRequested = false
        player?.stop()
        currentRequest = null
        publish(PlaybackState.IDLE)
    }

    override fun snapshot(): PlaybackSnapshot {
        checkMainThread()
        return currentSnapshot
    }

    override fun release() {
        checkMainThread()
        player?.removeListener(media3Listener)
        player?.release()
        player = null
        currentRequest = null
        playRequested = false
        publish(PlaybackState.RELEASED)
    }

    /** Attach a video surface supplied by the playback screen. */
    fun setVideoSurfaceView(surfaceView: SurfaceView?) {
        checkMainThread()
        player?.setVideoSurfaceView(surfaceView)
    }

    private fun validateRequest(request: PlaybackRequest) {
        require(request.uri.isNotBlank()) { "Playback URI is blank" }
        val uri = Uri.parse(request.uri.trim())
        val scheme = uri.scheme?.lowercase()
        require(scheme in setOf("https", "content", "file")) {
            if (scheme == "http") {
                "Cleartext HTTP is disabled until a per-source opt-in policy exists"
            } else {
                "Only HTTPS, content and file media sources are supported"
            }
        }
        require(uri.host.isNullOrBlank() || uri.userInfo.isNullOrBlank()) {
            "Credentials must not be embedded in the media URL"
        }
        require(request.headers.size <= MAX_HEADERS) { "Too many request headers" }
        var totalHeaderBytes = 0
        request.headers.forEach { (name, value) ->
            require(HEADER_NAME.matches(name)) { "Invalid request header name" }
            require(name.lowercase() !in FORBIDDEN_HEADERS) { "Restricted request header" }
            require(value.length <= MAX_HEADER_VALUE_LENGTH) { "Request header value is too long" }
            require(!value.contains('\r') && !value.contains('\n')) {
                "Request header contains a line break"
            }
            totalHeaderBytes += name.toByteArray(Charsets.UTF_8).size +
                value.toByteArray(Charsets.UTF_8).size
        }
        require(totalHeaderBytes <= MAX_HEADER_BYTES) { "Request headers exceed the size limit" }
    }

    private fun publish(
        state: PlaybackState,
        failure: PlaybackFailure? = null
    ) {
        val activePlayer = player
        currentSnapshot = PlaybackSnapshot(
            state = state,
            positionMs = activePlayer?.currentPosition?.coerceAtLeast(0L) ?: 0L,
            durationMs = activePlayer?.duration?.takeIf { it != C.TIME_UNSET && it >= 0L },
            bufferedPositionMs = activePlayer?.bufferedPosition?.coerceAtLeast(0L) ?: 0L,
            isLive = currentRequest?.isLive ?: false,
            failure = failure
        )
        listener?.onSnapshotChanged(currentSnapshot)
    }

    private fun publishFailure(
        code: PlaybackErrorCode,
        message: String,
        recoverable: Boolean,
        engineCode: String?
    ) {
        publish(
            PlaybackState.FAILED,
            PlaybackFailure(code, message, recoverable, engineCode)
        )
    }

    private fun checkMainThread() {
        check(Looper.myLooper() == Looper.getMainLooper()) {
            "Media3PlaybackEngine must be accessed from the main thread"
        }
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 30_000
        const val MAX_HEADERS = 16
        const val MAX_HEADER_VALUE_LENGTH = 4_096
        const val MAX_HEADER_BYTES = 8_192
        val HEADER_NAME = Regex("^[A-Za-z0-9-]+$")
        val FORBIDDEN_HEADERS = setOf(
            "host",
            "connection",
            "content-length",
            "transfer-encoding"
        )
    }
}
