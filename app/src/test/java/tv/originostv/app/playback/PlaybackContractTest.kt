package tv.originostv.app.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackContractTest {
    @Test
    fun acceptsUserSuppliedHttpStreamRequest() {
        val request = PlaybackRequest(
            uri = "https://media.example/live.m3u8",
            title = "Example channel",
            mimeType = "application/x-mpegURL",
            startPositionMs = 0L,
            isLive = true
        )
        assertEquals("https://media.example/live.m3u8", request.uri)
        assertTrue(request.isLive)
    }

    @Test
    fun rejectsBlankUriAndNegativeStartPosition() {
        assertFalse(runCatching { PlaybackRequest(uri = " ") }.isSuccess)
        assertFalse(runCatching {
            PlaybackRequest(uri = "https://media.example/video.mp4", startPositionMs = -1L)
        }.isSuccess)
    }

    @Test
    fun failedSnapshotRequiresFailureDetails() {
        val failure = PlaybackFailure(
            code = PlaybackErrorCode.NETWORK,
            message = "Network connection failed",
            recoverable = true
        )
        val snapshot = PlaybackSnapshot(state = PlaybackState.FAILED, failure = failure)
        assertEquals(PlaybackErrorCode.NETWORK, snapshot.failure?.code)
        assertFalse(snapshot.failure?.recoverable == false)
        assertFalse(runCatching {
            PlaybackSnapshot(state = PlaybackState.FAILED)
        }.isSuccess)
        assertFalse(runCatching {
            PlaybackSnapshot(state = PlaybackState.PLAYING, failure = failure)
        }.isSuccess)
    }

    @Test
    fun rejectsNegativePlaybackMetrics() {
        assertFalse(runCatching { PlaybackSnapshot(positionMs = -1L) }.isSuccess)
        assertFalse(runCatching { PlaybackSnapshot(durationMs = -1L) }.isSuccess)
        assertFalse(runCatching { PlaybackSnapshot(bufferedPositionMs = -1L) }.isSuccess)
    }
}


class PlaybackRequestValidatorTest {
    @Test
    fun acceptsHttpsAndLocalContentUris() {
        PlaybackRequestValidator.validate(
            PlaybackRequest(uri = "https://media.example/live.m3u8")
        )
        PlaybackRequestValidator.validate(
            PlaybackRequest(uri = "content://tv.originostv.provider/media/1")
        )
        PlaybackRequestValidator.validate(
            PlaybackRequest(uri = "file:///storage/emulated/0/Movies/sample.mp4")
        )
    }

    @Test
    fun rejectsCleartextHttpUntilExplicitPolicyExists() {
        assertFalse(runCatching {
            PlaybackRequestValidator.validate(
                PlaybackRequest(uri = "http://media.example/live.m3u8")
            )
        }.isSuccess)
    }

    @Test
    fun rejectsEmbeddedCredentialsAndInvalidPorts() {
        assertFalse(runCatching {
            PlaybackRequestValidator.validate(
                PlaybackRequest(uri = "https://user:password@media.example/live.m3u8")
            )
        }.isSuccess)
        assertFalse(runCatching {
            PlaybackRequestValidator.validate(
                PlaybackRequest(uri = "https://media.example:70000/live.m3u8")
            )
        }.isSuccess)
    }

    @Test
    fun rejectsHeaderInjectionAndRestrictedHeaders() {
        assertFalse(runCatching {
            PlaybackRequestValidator.validate(
                PlaybackRequest(
                    uri = "https://media.example/live.m3u8",
                    headers = mapOf("Authorization" to "Bearer token\r\nHost: attacker.example")
                )
            )
        }.isSuccess)
        assertFalse(runCatching {
            PlaybackRequestValidator.validate(
                PlaybackRequest(
                    uri = "https://media.example/live.m3u8",
                    headers = mapOf("Host" to "attacker.example")
                )
            )
        }.isSuccess)
    }

    @Test
    fun rejectsExcessiveHeaderCountAndMalformedUris() {
        val headers = (1..17).associate { "X-Test-$it" to "value" }
        assertFalse(runCatching {
            PlaybackRequestValidator.validate(
                PlaybackRequest(uri = "https://media.example/live.m3u8", headers = headers)
            )
        }.isSuccess)
        assertFalse(runCatching {
            PlaybackRequestValidator.validate(PlaybackRequest(uri = "not a uri"))
        }.isSuccess)
    }
}
