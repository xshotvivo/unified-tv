package com.originostv.livetv

import org.junit.Assert.assertEquals
import org.junit.Test

class SourceListCodecTest {
    @Test
    fun roundTripsUniqueTrimmedPlaylistUrls() {
        val encoded = SourceListCodec.encode(
            listOf(" https://example.test/a.m3u ", "https://example.test/b.txt", "https://example.test/a.m3u")
        )
        assertEquals(
            listOf("https://example.test/a.m3u", "https://example.test/b.txt"),
            SourceListCodec.decode(encoded)
        )
    }

    @Test
    fun decodesEmptySourceList() {
        assertEquals(emptyList<String>(), SourceListCodec.decode(null))
        assertEquals(emptyList<String>(), SourceListCodec.decode(""))
    }
}
