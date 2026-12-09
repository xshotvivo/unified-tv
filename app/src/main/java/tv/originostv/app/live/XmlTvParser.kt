package tv.originostv.app.live

import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import java.io.InputStream
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import javax.xml.XMLConstants
import javax.xml.parsers.SAXParserFactory

data class Programme(
    val channelId: String,
    val startMillis: Long,
    val stopMillis: Long,
    val title: String
)

object XmlTvParser {
    fun parse(input: InputStream): List<Programme> {
        val programmes = mutableListOf<Programme>()
        val factory = SAXParserFactory.newInstance().apply {
            isNamespaceAware = false
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        }
        val handler = object : DefaultHandler() {
            private var channelId = ""
            private var startMillis: Long? = null
            private var stopMillis: Long? = null
            private var title = ""
            private var inProgramme = false
            private var inTitle = false
            private val titleText = StringBuilder()

            override fun startElement(uri: String?, localName: String?, qName: String, attributes: Attributes) {
                when (qName.lowercase()) {
                    "programme" -> {
                        inProgramme = true
                        channelId = attributes.getValue("channel").orEmpty()
                        startMillis = parseDate(attributes.getValue("start"))
                        stopMillis = parseDate(attributes.getValue("stop"))
                        title = ""
                    }
                    "title" -> if (inProgramme && title.isBlank()) {
                        inTitle = true
                        titleText.setLength(0)
                    }
                }
            }

            override fun characters(ch: CharArray, start: Int, length: Int) {
                if (inTitle) titleText.append(ch, start, length)
            }

            override fun endElement(uri: String?, localName: String?, qName: String) {
                when (qName.lowercase()) {
                    "title" -> if (inTitle) {
                        title = titleText.toString().trim()
                        inTitle = false
                    }
                    "programme" -> {
                        val start = startMillis
                        val stop = stopMillis
                        if (inProgramme && channelId.isNotBlank() && start != null && stop != null &&
                            stop > start && title.isNotBlank()
                        ) {
                            programmes += Programme(channelId, start, stop, title)
                        }
                        inProgramme = false
                        inTitle = false
                    }
                }
            }
        }
        input.use { stream ->
            factory.newSAXParser().parse(stream, handler)
        }
        return programmes
    }

    /** Returns the current and next programme for an exact XMLTV channel ID match. */
    fun nowNext(
        channelId: String,
        programmes: List<Programme>,
        nowMillis: Long
    ): Pair<Programme?, Programme?> {
        if (channelId.isBlank()) return null to null
        val matching = programmes.filter { it.channelId == channelId }
        val current = matching
            .filter { it.startMillis <= nowMillis && nowMillis < it.stopMillis }
            .maxByOrNull { it.startMillis }
        val nextBoundary = current?.stopMillis ?: nowMillis
        val next = matching
            .filter { it.startMillis >= nextBoundary && it.startMillis > nowMillis }
            .minByOrNull { it.startMillis }
        return current to next
    }

    private fun parseDate(value: String?): Long? {
        if (value.isNullOrBlank()) return null
        val trimmed = value.trim()
        val hasOffset = Regex("""^\d{14}\s+[+-]\d{4}$""").matches(trimmed)
        val formatter = SimpleDateFormat(
            if (hasOffset) "yyyyMMddHHmmss Z" else "yyyyMMddHHmmss",
            Locale.US
        ).apply {
            isLenient = false
            if (!hasOffset) timeZone = TimeZone.getDefault()
        }
        val position = ParsePosition(0)
        val date = formatter.parse(trimmed, position) ?: return null
        return if (position.index == trimmed.length) date.time else null
    }
}
