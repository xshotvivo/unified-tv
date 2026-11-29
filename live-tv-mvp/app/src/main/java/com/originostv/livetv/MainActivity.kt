package com.originostv.livetv

import android.app.AlertDialog
import androidx.activity.ComponentActivity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.GZIPInputStream

@OptIn(UnstableApi::class)
class MainActivity : ComponentActivity() {
    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var status: TextView
    private lateinit var programInfo: TextView
    private lateinit var channelList: LinearLayout
    private lateinit var playlistUrl: EditText
    private lateinit var epgUrl: EditText
    private lateinit var channelCount: TextView
    private lateinit var preferences: LiveTvPreferences
    private val channels = mutableListOf<Channel>()
    private var programmes: List<Programme> = emptyList()
    private var selectedChannel: Channel? = null
    private var streamIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences = LiveTvPreferences(this)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = Color.rgb(10, 14, 22)
        window.navigationBarColor = Color.rgb(10, 14, 22)
        buildUi()
        initializePlayer()
        updateChannelCount()
        restoreSavedSources()
    }

    private fun buildUi() {
        val compactLayout = resources.configuration.screenWidthDp < 600
        val root = LinearLayout(this).apply {
            orientation = if (compactLayout) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            setBackgroundColor(Color.rgb(10, 14, 22))
            setPadding(20, 16, 20, 16)
        }
        val sidebar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 16, 0)
        }
        val title = TextView(this).apply {
            text = "UTOS  LIVE TV"
            textSize = 25f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 14)
        }
        playlistUrl = EditText(this).apply {
            hint = "M3U / TXT 订阅地址"
            textSize = 15f
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(Color.rgb(35, 43, 56))
            setPadding(12, 8, 12, 8)
            setText(preferences.lastPlaylistUrl())
        }
        val importButton = Button(this).apply {
            text = "添加并导入 M3U / TXT"
            textSize = 16f
            setOnClickListener { importPlaylist() }
        }
        val manageButton = Button(this).apply {
            text = "管理已添加订阅"
            textSize = 14f
            setOnClickListener { manageSources() }
        }
        epgUrl = EditText(this).apply {
            hint = "XMLTV EPG 地址"
            textSize = 13f
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(Color.rgb(35, 43, 56))
            setPadding(12, 8, 12, 8)
            setText(preferences.epgUrl())
        }
        val epgButton = Button(this).apply {
            text = "加载节目单"
            textSize = 15f
            setOnClickListener { loadEpg() }
        }
        channelCount = TextView(this).apply {
            text = "频道：0"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 8)
        }
        channelList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val channelScroll = ScrollView(this).apply {
            isFocusable = false
            addView(channelList)
        }
        sidebar.addView(title)
        sidebar.addView(playlistUrl, LinearLayout.LayoutParams.MATCH_PARENT, 52)
        sidebar.addView(importButton, LinearLayout.LayoutParams.MATCH_PARENT, 48)
        sidebar.addView(manageButton, LinearLayout.LayoutParams.MATCH_PARENT, 42)
        sidebar.addView(epgUrl, LinearLayout.LayoutParams.MATCH_PARENT, 48)
        sidebar.addView(epgButton, LinearLayout.LayoutParams.MATCH_PARENT, 44)
        sidebar.addView(channelCount)
        sidebar.addView(channelScroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        status = TextView(this).apply {
            text = "等待导入直播源"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            setPadding(4, 0, 0, 8)
        }
        programInfo = TextView(this).apply {
            text = "加载 EPG 后显示当前节目与下一节目"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(8, 8, 8, 12)
            setBackgroundColor(Color.rgb(24, 31, 43))
        }
        playerView = PlayerView(this).apply {
            useController = true
            setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
            setBackgroundColor(Color.BLACK)
        }
        content.addView(status)
        content.addView(programInfo, LinearLayout.LayoutParams.MATCH_PARENT, 72)
        content.addView(playerView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        if (compactLayout) {
            root.addView(sidebar, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(420)
            ))
            root.addView(content, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
        } else {
            root.addView(sidebar, LinearLayout.LayoutParams(dp(360), LinearLayout.LayoutParams.MATCH_PARENT))
            root.addView(content, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        }
        setContentView(root)
        importButton.requestFocus()
    }

    private fun initializePlayer() {
        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            exo.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    status.text = when (playbackState) {
                        Player.STATE_BUFFERING -> "正在缓冲…"
                        Player.STATE_READY -> "播放器已就绪"
                        Player.STATE_ENDED -> "播放结束"
                        else -> status.text
                    }
                }
                override fun onPlayerError(error: PlaybackException) {
                    val channel = selectedChannel
                    val nextIndex = streamIndex + 1
                    android.util.Log.w(
                        "UTOSLiveTV",
                        "Playback error channel=${channel?.name ?: "unknown"} streamIndex=$streamIndex code=${error.errorCodeName}"
                    )
                    if (channel != null && nextIndex < channel.streamUrls.size) {
                        streamIndex = nextIndex
                        status.text = "当前线路失败，正在切换备用线路（${nextIndex + 1}/${channel.streamUrls.size}）"
                        startSelectedStream(channel, nextIndex)
                    } else {
                        status.text = "播放失败（已尝试全部线路）：" + error.errorCodeName
                    }
                }
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) status.text = "正在播放"
                }
            })
        }
    }

    private fun importPlaylist() {
        val address = playlistUrl.text.toString().trim()
        if (!isHttpUrl(address)) {
            status.text = "请输入有效的 HTTP / HTTPS M3U 或 TXT 地址"
            playlistUrl.requestFocus()
            return
        }
        status.text = "正在读取直播源…"
        lifecycleScope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    downloadText(address, 15 * 1024 * 1024)
                }
                val trimmed = text.trimStart()
                if (trimmed.startsWith("<!doctype html", true) ||
                    trimmed.startsWith("<html", true) ||
                    trimmed.contains("<html", true)
                ) {
                    error("服务器返回的是网页 HTML，不是 M3U/TXT 播放列表。请使用订阅文件的直链（通常以 .m3u、.m3u8 或 .txt 结尾），不要填写 GitHub 项目主页。")
                }
                val parsed = PlaylistParser.parse(text)
                if (parsed.isEmpty()) {
                    error("下载成功，但没有解析到频道。请确认地址返回的是 M3U/TXT 文件，而不是网页、登录页或错误提示。")
                }
                val merged = ChannelCatalog.merge(channels + parsed)
                channels.clear()
                channels.addAll(merged)
                preferences.addSourceUrl(address)
                preferences.setLastPlaylistUrl(address)
                renderChannels()
                updateChannelCount()
                status.text = "本次导入 ${parsed.size} 个频道，合并后共 ${channels.size} 个"
                channelList.getChildAt(0)?.requestFocus()
            } catch (e: Exception) {
                status.text = "导入失败：" + (e.message ?: e.javaClass.simpleName)
            }
        }
    }

    private fun restoreSavedSources() {
        val savedSources = preferences.sourceUrls()
        if (savedSources.isEmpty()) return
        status.text = "正在恢复 ${savedSources.size} 个已保存订阅…"
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                val restored = mutableListOf<Channel>()
                var failed = 0
                savedSources.forEach { source ->
                    try {
                        restored += PlaylistParser.parse(downloadText(source, 15 * 1024 * 1024))
                    } catch (_: Exception) {
                        failed++
                    }
                }
                restored.distinctBy { it.url } to failed
            }
            channels.clear()
            channels.addAll(ChannelCatalog.merge(result.first))
            renderChannels()
            updateChannelCount()
            status.text = "已恢复 ${channels.size} 个频道；失败订阅：${result.second}"
        }
    }

    private fun manageSources() {
        val sources = preferences.sourceUrls()
        if (sources.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("订阅管理")
                .setMessage("还没有保存的订阅。先粘贴 M3U/TXT 直链，再点击“添加并导入”。")
                .setPositiveButton("知道了", null)
                .show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("已保存的订阅（" + sources.size + "）")
            .setItems(sources.toTypedArray()) { _, index ->
                val selected = sources[index]
                AlertDialog.Builder(this)
                    .setTitle("删除这条订阅？")
                    .setMessage(selected)
                    .setNegativeButton("取消", null)
                    .setPositiveButton("删除") { _, _ ->
                        preferences.removeSourceUrl(selected)
                        channels.clear()
                        selectedChannel = null
                        renderChannels()
                        updateChannelCount()
                        restoreSavedSources()
                    }
                    .show()
            }
            .setNegativeButton("关闭", null)
            .show()
    }

    private fun loadEpg() {
        val address = epgUrl.text.toString().trim()
        if (!isHttpUrl(address)) {
            status.text = "请输入有效的 HTTP / HTTPS XMLTV 地址"
            epgUrl.requestFocus()
            return
        }
        preferences.setEpgUrl(address)
        status.text = "正在下载并解析 EPG…"
        lifecycleScope.launch {
            try {
                val loaded = withContext(Dispatchers.IO) { downloadEpg(address) }
                programmes = loaded
                updateChannelCount()
                updateProgramInfo()
                status.text = "EPG 已加载：${programmes.size} 条节目记录"
            } catch (e: Exception) {
                status.text = "EPG 加载失败：" + (e.message ?: e.javaClass.simpleName)
            }
        }
    }

    private fun downloadText(address: String, maxBytes: Int): String =
        String(downloadBytes(address, maxBytes), Charsets.UTF_8)

    private fun downloadEpg(address: String): List<Programme> {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "UTOS-LiveTV/0.1")
        }
        try {
            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP $code")
            val contentType = connection.contentType.orEmpty()
            val contentEncoding = connection.contentEncoding.orEmpty()
            val isGzip = address.substringBefore('?').endsWith(".gz", true) ||
                contentType.contains("gzip", true) || contentEncoding.contains("gzip", true)
            val maxDownloaded = if (isGzip) 10 * 1024 * 1024 else 35 * 1024 * 1024
            val payload = connection.inputStream.use { readBounded(it, maxDownloaded) }
            val xml = if (isGzip) {
                GZIPInputStream(ByteArrayInputStream(payload)).use { readBounded(it, 60 * 1024 * 1024) }
            } else payload
            return XmlTvParser.parse(ByteArrayInputStream(xml))
        } finally {
            connection.disconnect()
        }
    }

    private fun downloadBytes(address: String, maxBytes: Int): ByteArray {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 18_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "UTOS-LiveTV/0.1")
        }
        try {
            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP $code")
            return connection.inputStream.use { readBounded(it, maxBytes) }
        } finally {
            connection.disconnect()
        }
    }

    private fun readBounded(input: java.io.InputStream, maxBytes: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            if (total > maxBytes) error("下载内容超过大小限制（${maxBytes / 1024 / 1024} MiB）")
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private fun renderChannels() {
        channelList.removeAllViews()
        channels.forEachIndexed { index, channel ->
            val label = if (channel.group.isBlank()) channel.name else "[${channel.group}] ${channel.name}"
            val button = Button(this).apply {
                text = "${index + 1}. $label"
                textSize = 14f
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                isFocusable = true
                isFocusableInTouchMode = true
                setOnClickListener { playChannel(channel) }
            }
            channelList.addView(button, LinearLayout.LayoutParams.MATCH_PARENT, 48)
        }
    }

    private fun playChannel(channel: Channel) {
        selectedChannel = channel
        streamIndex = 0
        updateProgramInfo()
        status.text = "正在打开：" + channel.name
        startSelectedStream(channel, streamIndex)
    }

    private fun startSelectedStream(channel: Channel, index: Int) {
        val streamUrl = channel.streamUrls.getOrNull(index) ?: return
        player?.apply {
            setMediaItem(MediaItem.fromUri(streamUrl))
            prepare()
            playWhenReady = true
        }
    }

    private fun updateProgramInfo() {
        val channel = selectedChannel
        if (channel == null) {
            programInfo.text = "选择频道查看当前节目与下一节目"
            return
        }
        if (channel.tvgId.isBlank()) {
            programInfo.text = "${channel.name}\n该频道没有 tvg-id，无法进行精确 EPG 匹配"
            return
        }
        if (programmes.isEmpty()) {
            programInfo.text = "${channel.name}\n尚未加载 EPG"
            return
        }
        val (current, next) = XmlTvParser.nowNext(channel.tvgId, programmes, System.currentTimeMillis())
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        fun line(label: String, programme: Programme?): String {
            if (programme == null) return "$label：暂无节目数据"
            val start = formatter.format(Date(programme.startMillis))
            val stop = formatter.format(Date(programme.stopMillis))
            return "$label：$start-$stop  ${programme.title}"
        }
        programInfo.text = "${channel.name}\n${line("正在播出", current)}\n${line("下一档", next)}"
    }

    private fun updateChannelCount() {
        channelCount.text = "频道：${channels.size} · 源：${preferences.sourceUrls().size} · EPG：${programmes.size}"
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun isHttpUrl(value: String): Boolean =
        value.startsWith("http://", true) || value.startsWith("https://", true)

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
