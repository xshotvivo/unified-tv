package com.originostv.livetv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class M3uParserTest {
    @Test
    fun parsesChannelMetadataAndUrl() {
        val playlist = """#EXTM3U
#EXTINF:-1 tvg-id="cctv1" tvg-logo="https://example.test/logo.png" group-title="央视频道",CCTV-1 综合
https://example.test/live/cctv1.m3u8
"""
        val channels = M3uParser.parse(playlist)
        assertEquals(1, channels.size)
        assertEquals("CCTV-1 综合", channels[0].name)
        assertEquals("cctv1", channels[0].tvgId)
        assertEquals("央视频道", channels[0].group)
        assertEquals("https://example.test/logo.png", channels[0].logo)
        assertEquals("https://example.test/live/cctv1.m3u8", channels[0].url)
    }

    @Test
    fun ignoresCommentsAndDeduplicatesUrls() {
        val playlist = """#EXTM3U
#EXTINF:-1,频道 A
https://example.test/a.m3u8
#EXTVLCOPT:http-user-agent=Test
#EXTINF:-1,重复地址
https://example.test/a.m3u8
"""
        val channels = M3uParser.parse(playlist)
        assertEquals(1, channels.size)
        assertEquals("频道 A", channels[0].name)
    }

    @Test
    fun rejectsNonHttpStreamLines() {
        val playlist = """#EXTM3U
#EXTINF:-1,本地路径
file:///storage/stream.ts
#EXTINF:-1,网络频道
https://example.test/live.m3u8
"""
        val channels = M3uParser.parse(playlist)
        assertEquals(1, channels.size)
        assertTrue(channels[0].url.startsWith("https://"))
    }
}
