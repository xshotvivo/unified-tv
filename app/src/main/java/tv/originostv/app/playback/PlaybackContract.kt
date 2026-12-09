package tv.originostv.app.playback

import java.net.URI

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


/**
 * Shared source policy applied before a request reaches any playback engine.
 * HTTP cleartext remains disabled until a separately reviewed per-source opt-in exists.
 */
object PlaybackRequestValidator {
    private const val MAX_HEADERS = 16
    private const val MAX_HEADER_VALUE_LENGTH = 4_096
    private const val MAX_HEADER_BYTES = 8_192
    private val headerName = Regex("^[A-Za-z0-9-]+$")
    private val forbiddenHeaders = setOf(
        "host",
        "connection",
        "content-length",
        "transfer-encoding"
    )

    fun validate(request: PlaybackRequest) {
        require(request.uri.isNotBlank()) { "Playback URI is blank" }
        val uri = try {
            URI(request.uri.trim())
        } catch (_: Exception) {
            throw IllegalArgumentException("Playback URI is malformed")
        }
        val scheme = uri.scheme?.lowercase()
        when (scheme) {
            "https" -> {
                require(!uri.host.isNullOrBlank()) { "HTTPS URI must include a host" }
                require(uri.rawUserInfo.isNullOrBlank()) {
                    "Credentials must not be embedded in the media URL"
                }
                require(uri.port == -1 || uri.port in 1..65535) { "Invalid media URL port" }
            }
            "content" -> require(!uri.rawAuthority.isNullOrBlank()) {
                "Content URI must include an authority"
            }
            "file" -> require(!uri.path.isNullOrBlank()) { "File URI must include a path" }
            "http" -> throw IllegalArgumentException(
                "Cleartext HTTP is disabled until a per-source opt-in policy exists"
            )
            else -> throw IllegalArgumentException(
                "Only HTTPS, content and file media sources are supported"
            )
        }

        require(request.headers.size <= MAX_HEADERS) { "Too many request headers" }
        var totalHeaderBytes = 0
        request.headers.forEach { (name, value) ->
            require(headerName.matches(name)) { "Invalid request header name" }
            require(name.lowercase() !in forbiddenHeaders) { "Restricted request header" }
            require(value.length <= MAX_HEADER_VALUE_LENGTH) {
                "Request header value is too long"
            }
            require(!value.contains('\r') && !value.contains('\n')) {
                "Request header contains a line break"
            }
            totalHeaderBytes += name.toByteArray(Charsets.UTF_8).size +
                value.toByteArray(Charsets.UTF_8).size
        }
        require(totalHeaderBytes <= MAX_HEADER_BYTES) { "Request headers exceed the size limit" }
    }
}
