package tv.originostv.app.playback

/**
 * Engine-neutral playback boundary shared by Live TV and Media Center.
 * UI/domain code must not depend on Media3, LibVLC or another concrete engine.
 */
data class PlaybackRequest(
    val uri: String,
    val title: String? = null,
    val mimeType: String? = null,
    val headers: Map<String, String> = emptyMap(),
    val startPositionMs: Long? = null,
    val isLive: Boolean = false
) {
    init {
        require(uri.isNotBlank()) { "Playback URI must not be blank" }
        require(startPositionMs == null || startPositionMs >= 0L) {
            "Start position must be zero or greater"
        }
    }
}

enum class PlaybackState {
    IDLE,
    PREPARING,
    READY,
    BUFFERING,
    PLAYING,
    PAUSED,
    ENDED,
    FAILED,
    RELEASED
}

enum class PlaybackErrorCode {
    INVALID_REQUEST,
    NETWORK,
    TIMEOUT,
    AUTHORIZATION,
    DRM,
    UNSUPPORTED_FORMAT,
    DECODER,
    ENGINE,
    UNKNOWN
}

data class PlaybackFailure(
    val code: PlaybackErrorCode,
    val message: String,
    val recoverable: Boolean,
    val engineCode: String? = null
) {
    init {
        require(message.isNotBlank()) { "Playback failure must include a safe user-facing message" }
    }
}

data class PlaybackSnapshot(
    val state: PlaybackState = PlaybackState.IDLE,
    val positionMs: Long = 0L,
    val durationMs: Long? = null,
    val bufferedPositionMs: Long = 0L,
    val isLive: Boolean = false,
    val failure: PlaybackFailure? = null
) {
    init {
        require(positionMs >= 0L) { "Position must be zero or greater" }
        require(durationMs == null || durationMs >= 0L) { "Duration must be zero or greater" }
        require(bufferedPositionMs >= 0L) { "Buffered position must be zero or greater" }
        require((state == PlaybackState.FAILED) == (failure != null)) {
            "A failure is required only when playback state is FAILED"
        }
    }
}

interface PlaybackListener {
    fun onSnapshotChanged(snapshot: PlaybackSnapshot)
    fun onFirstFrameRendered()
}

interface PlaybackEngine {
    val engineId: String

    fun setListener(listener: PlaybackListener?)
    fun open(request: PlaybackRequest)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun stop()
    fun snapshot(): PlaybackSnapshot
    fun release()
}
