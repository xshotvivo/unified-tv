package com.originostv.livetv

data class Channel(
    val name: String,
    val url: String,
    val group: String = "",
    val tvgId: String = "",
    val logo: String = "",
    val backupUrls: List<String> = emptyList()
) {
    val streamUrls: List<String>
        get() = (listOf(url) + backupUrls).distinct()
}

object ChannelCatalog {
    fun merge(channels: List<Channel>): List<Channel> {
        val merged = LinkedHashMap<String, Channel>()
        channels.forEach { channel ->
            val id = channel.tvgId.trim()
            val key = if (id.isNotBlank()) {
                "id:${id.lowercase()}"
            } else {
                val normalizedGroup = channel.group.trim().replace(Regex("\\s+"), " ").lowercase()
                val normalizedName = channel.name.trim().replace(Regex("\\s+"), " ").lowercase()
                "name:$normalizedGroup|$normalizedName"
            }
            val existing = merged[key]
            if (existing == null) {
                merged[key] = channel.copy(backupUrls = channel.streamUrls.drop(1))
            } else {
                val urls = (existing.streamUrls + channel.streamUrls).distinct()
                merged[key] = existing.copy(
                    group = existing.group.ifBlank { channel.group },
                    logo = existing.logo.ifBlank { channel.logo },
                    backupUrls = urls.drop(1)
                )
            }
        }
        return merged.values.toList()
    }
}

/** Parses common M3U and TXT IPTV subscription formats. */
object PlaylistParser {
    fun parse(text: String): List<Channel> {
        val lines = text.lineSequence().map { it.trim().removePrefix("\uFEFF") }.toList()
        val isM3u = lines.any { it.startsWith("#EXTM3U", true) || it.startsWith("#EXTINF", true) }
        val parsed = if (isM3u) parseM3u(lines) else parseTxt(lines)
        return parsed.distinctBy { it.url }
    }

    private fun parseM3u(lines: List<String>): List<Channel> {
        val result = mutableListOf<Channel>()
        var name = ""
        var group = ""
        var tvgId = ""
        var logo = ""
        var explicitGroup = ""
        for (line in lines) {
            when {
                line.isBlank() -> Unit
                line.startsWith("#EXTINF", true) -> {
                    val comma = findExtInfDelimiter(line)
                    val metadata = if (comma >= 0) line.substring(0, comma) else line
                    val attrs = Regex("""([A-Za-z0-9_-]+)="([^"]*)"""" )
                        .findAll(metadata)
                        .associate { it.groupValues[1].lowercase() to it.groupValues[2] }
                    name = if (comma >= 0) line.substring(comma + 1).trim()
                        else attrs["tvg-name"].orEmpty().ifBlank { "未命名频道" }
                    group = attrs["group-title"].orEmpty()
                    tvgId = attrs["tvg-id"].orEmpty()
                    logo = attrs["tvg-logo"].orEmpty()
                }
                line.startsWith("#EXTGRP:", true) -> explicitGroup = line.substringAfter(':').trim()
                line.startsWith("#") -> Unit
                isHttpUrl(line) -> {
                    result += Channel(
                        name = name.ifBlank { line },
                        url = line,
                        group = explicitGroup.ifBlank { group },
                        tvgId = tvgId,
                        logo = logo
                    )
                    name = ""; group = ""; tvgId = ""; logo = ""; explicitGroup = ""
                }
            }
        }
        return result
    }

    private fun parseTxt(lines: List<String>): List<Channel> {
        val result = mutableListOf<Channel>()
        var group = ""
        for (line in lines) {
            if (line.isBlank() || line.startsWith("#") && !line.endsWith(",#genre#", true)) continue
            val delimiter = line.indexOf(',')
            if (delimiter >= 0) {
                val name = line.substring(0, delimiter).trim()
                val value = line.substring(delimiter + 1).trim()
                if (value.endsWith("#genre#", true)) {
                    group = name.removeSuffix(",").trim()
                    continue
                }
                if (name.isNotBlank() && isHttpUrl(value)) {
                    result += Channel(name = name, url = value, group = group)
                }
            } else if (isHttpUrl(line)) {
                result += Channel(name = line.substringAfterLast('/').ifBlank { line }, url = line, group = group)
            }
        }
        return result
    }

    private fun findExtInfDelimiter(line: String): Int {
        var inQuotes = false
        var escaped = false
        for (index in line.indices) {
            val char = line[index]
            if (escaped) {
                escaped = false
                continue
            }
            if (char == '\\' && inQuotes) {
                escaped = true
                continue
            }
            if (char == '"') inQuotes = !inQuotes
            else if (char == ',' && !inQuotes) return index
        }
        return -1
    }

    private fun isHttpUrl(value: String): Boolean =
        value.startsWith("http://", true) || value.startsWith("https://", true)
}

/** Kept as a source-compatible entry point for the original MVP tests/callers. */
object M3uParser {
    fun parse(text: String): List<Channel> = PlaylistParser.parse(text)
}
