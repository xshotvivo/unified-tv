package tv.originostv.app.live

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayInputStream
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class XmlTvParserTest {
    private fun millis(value: String): Long {
        val format = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.parse(value)!!.time
    }

    @Test
    fun parsesProgrammeTitlesAndExplicitTimezoneOffsets() {
        val xml = """<?xml version="1.0" encoding="UTF-8"?>
<tv>
  <channel id="cctv1"><display-name>CCTV-1</display-name></channel>
  <programme start="20261129100000 +0800" stop="20261129110000 +0800" channel="cctv1">
    <title lang="zh">新闻综合</title>
  </programme>
</tv>"""
        val programmes = XmlTvParser.parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
        assertEquals(1, programmes.size)
        assertEquals("cctv1", programmes[0].channelId)
        assertEquals("新闻综合", programmes[0].title)
        assertEquals(millis("20261129020000 +0000"), programmes[0].startMillis)
        assertEquals(millis("20261129030000 +0000"), programmes[0].stopMillis)
    }

    @Test
    fun nowNextUsesExactChannelIdAndTimeBoundaries() {
        val xml = """<tv>
  <programme start="20261129100000 +0000" stop="20261129110000 +0000" channel="cctv1"><title>正在播出</title></programme>
  <programme start="20261129110000 +0000" stop="20261129120000 +0000" channel="cctv1"><title>下一节目</title></programme>
  <programme start="20261129100000 +0000" stop="20261129110000 +0000" channel="CCTV1"><title>错误频道节目</title></programme>
</tv>"""
        val programmes = XmlTvParser.parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
        val (current, next) = XmlTvParser.nowNext(
            "cctv1",
            programmes,
            millis("20261129103000 +0000")
        )
        assertEquals("正在播出", current?.title)
        assertEquals("下一节目", next?.title)
        val (wrongCurrent, wrongNext) = XmlTvParser.nowNext(
            "CCTV-1",
            programmes,
            millis("20261129103000 +0000")
        )
        assertNull(wrongCurrent)
        assertNull(wrongNext)
    }

    @Test
    fun ignoresProgrammeWithInvalidTimes() {
        val xml = """<tv>
  <programme start="not-a-time" stop="20261129110000 +0000" channel="cctv1"><title>无效节目</title></programme>
</tv>"""
        assertEquals(0, XmlTvParser.parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8))).size)
    }
}
