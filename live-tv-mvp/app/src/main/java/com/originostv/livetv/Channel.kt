package com.originostv.livetv

data class Channel(
    val name: String,
    val url: String,
    val group: String = "",
    val tvgId: String = "",
    val logo: String = ""
)

object M3uParser {
    fun parse(text: String): List<Channel> {
        val result = mutableListOf<Channel>()
        var name = ""
        var group = ""
        var tvgId = ""
        var logo = ""
        text.lineSequence().forEach { raw ->
            val line = raw.trim().removePrefix("\uFEFF")
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    val comma = line.indexOf(',')
                    val metadata = if (comma >= 0) line.substring(0, comma) else line
                    name = if (comma >= 0 && comma < line.lastIndex) line.substring(comma + 1).trim() else "未命名频道"
                    val attrs = Regex("""([A-Za-z0-9_-]+)="([^"]*)"""" )
                        .findAll(metadata)
                        .associate { it.groupValues[1].lowercase() to it.groupValues[2] }
                    group = attrs["group-title"].orEmpty()
                    tvgId = attrs["tvg-id"].orEmpty()
                    logo = attrs["tvg-logo"].orEmpty()
                }
                line.startsWith("#") -> Unit
                line.startsWith("http://", true) || line.startsWith("https://", true) -> {
                    result += Channel(name.ifBlank { line }, line, group, tvgId, logo)
                    name = ""; group = ""; tvgId = ""; logo = ""
                }
            }
        }
        return result.distinctBy { it.url }
    }
}
