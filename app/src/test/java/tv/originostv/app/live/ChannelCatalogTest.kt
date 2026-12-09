package tv.originostv.app.live

import org.junit.Assert.assertEquals
import org.junit.Test

class ChannelCatalogTest {
    @Test
    fun mergesSameTvgIdIntoPrimaryAndOrderedBackupStreams() {
        val merged = ChannelCatalog.merge(
            listOf(
                Channel("CCTV-1", "https://a.example/live.m3u8", "央视频道", "cctv1"),
                Channel("CCTV-1 综合", "https://b.example/live.m3u8", "央视频道", "cctv1"),
                Channel("CCTV-1", "https://a.example/live.m3u8", "央视频道", "cctv1")
            )
        )
        assertEquals(1, merged.size)
        assertEquals("https://a.example/live.m3u8", merged[0].url)
        assertEquals(listOf("https://a.example/live.m3u8", "https://b.example/live.m3u8"), merged[0].streamUrls)
    }

    @Test
    fun doesNotMergeDifferentTvgIdsEvenWhenNamesMatch() {
        val merged = ChannelCatalog.merge(
            listOf(
                Channel("新闻频道", "https://a.example/live.m3u8", "综合", "channel-a"),
                Channel("新闻频道", "https://b.example/live.m3u8", "综合", "channel-b")
            )
        )
        assertEquals(2, merged.size)
    }

    @Test
    fun groupsChannelsWithoutTvgIdByNormalizedNameAndGroup() {
        val merged = ChannelCatalog.merge(
            listOf(
                Channel("地方台", "https://a.example/live.m3u8", "地方频道"),
                Channel("地方台", "https://b.example/live.m3u8", "地方频道"),
                Channel("地方台", "https://c.example/live.m3u8", "其他频道")
            )
        )
        assertEquals(2, merged.size)
        assertEquals(2, merged.first().streamUrls.size)
    }
}
