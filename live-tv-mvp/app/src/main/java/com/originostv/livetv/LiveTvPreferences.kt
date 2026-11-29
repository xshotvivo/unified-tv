package com.originostv.livetv

import android.content.Context

object SourceListCodec {
    fun encode(urls: Collection<String>): String =
        urls.asSequence().map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString("\n")

    fun decode(value: String?): List<String> =
        value.orEmpty().lineSequence().map { it.trim() }.filter { it.isNotBlank() }.distinct().toList()
}

class LiveTvPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("utos_live_tv", Context.MODE_PRIVATE)

    fun sourceUrls(): List<String> = SourceListCodec.decode(preferences.getString(KEY_SOURCE_URLS, null))

    fun addSourceUrl(url: String) {
        val updated = (sourceUrls() + url.trim()).distinct()
        preferences.edit().putString(KEY_SOURCE_URLS, SourceListCodec.encode(updated)).apply()
    }

    fun removeSourceUrl(url: String) {
        val updated = sourceUrls().filterNot { it == url.trim() }
        preferences.edit().putString(KEY_SOURCE_URLS, SourceListCodec.encode(updated)).apply()
    }

    fun lastPlaylistUrl(): String = preferences.getString(KEY_LAST_PLAYLIST, "").orEmpty()

    fun setLastPlaylistUrl(url: String) {
        preferences.edit().putString(KEY_LAST_PLAYLIST, url.trim()).apply()
    }

    fun epgUrl(): String = preferences.getString(KEY_EPG_URL, DEFAULT_EPG_URL).orEmpty()

    fun setEpgUrl(url: String) {
        preferences.edit().putString(KEY_EPG_URL, url.trim()).apply()
    }

    companion object {
        const val DEFAULT_EPG_URL =
            "https://github.com/mytv-android/myEPG/raw/refs/heads/master/output/epg.gz"
        private const val KEY_SOURCE_URLS = "source_urls"
        private const val KEY_LAST_PLAYLIST = "last_playlist_url"
        private const val KEY_EPG_URL = "epg_url"
    }
}
