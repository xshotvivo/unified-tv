package com.originostv.livetv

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
import java.net.HttpURLConnection
import java.net.URL

@OptIn(UnstableApi::class)
class MainActivity : ComponentActivity() {
    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var status: TextView
    private lateinit var channelList: LinearLayout
    private lateinit var playlistUrl: EditText
    private lateinit var channelCount: TextView
    private val channels = mutableListOf<Channel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = Color.rgb(10, 14, 22)
        window.navigationBarColor = Color.rgb(10, 14, 22)
        buildUi()
        initializePlayer()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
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
            hint = "粘贴 M3U / M3U8 订阅地址"
            textSize = 15f
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(Color.rgb(35, 43, 56))
            setPadding(12, 8, 12, 8)
        }
        val importButton = Button(this).apply {
            text = "导入直播源"
            textSize = 16f
            setOnClickListener { importPlaylist() }
        }
        channelCount = TextView(this).apply {
            text = "频道：0"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            setPadding(0, 10, 0, 8)
        }
        channelList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val channelScroll = ScrollView(this).apply {
            isFocusable = false
            addView(channelList)
        }
        sidebar.addView(title)
        sidebar.addView(playlistUrl, LinearLayout.LayoutParams.MATCH_PARENT, 54)
        sidebar.addView(importButton, LinearLayout.LayoutParams.MATCH_PARENT, 52)
        sidebar.addView(channelCount)
        sidebar.addView(channelScroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        status = TextView(this).apply {
            text = "等待导入直播源"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            setPadding(4, 0, 0, 8)
        }
        playerView = PlayerView(this).apply {
            useController = true
            setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
            setBackgroundColor(Color.BLACK)
        }
        content.addView(status)
        content.addView(playerView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(sidebar, LinearLayout.LayoutParams(390, LinearLayout.LayoutParams.MATCH_PARENT))
        root.addView(content, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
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
                    status.text = "播放失败：" + error.errorCodeName
                }
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) status.text = "播放器运行中"
                }
            })
        }
    }

    private fun importPlaylist() {
        val address = playlistUrl.text.toString().trim()
        if (!address.startsWith("http://", true) && !address.startsWith("https://", true)) {
            status.text = "请输入有效的 HTTP / HTTPS M3U 地址"
            playlistUrl.requestFocus()
            return
        }
        status.text = "正在读取直播源…"
        lifecycleScope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    downloadText(address, 15 * 1024 * 1024)
                }
                val parsed = M3uParser.parse(text)
                if (parsed.isEmpty()) {
                    status.text = "没有解析到频道，请检查订阅格式"
                    return@launch
                }
                channels.clear()
                channels.addAll(parsed)
                renderChannels()
                channelCount.text = "频道：" + channels.size
                status.text = "已导入 " + channels.size + " 个频道，选择频道开始播放"
                channelList.getChildAt(0)?.requestFocus()
            } catch (e: Exception) {
                status.text = "导入失败：" + (e.message ?: e.javaClass.simpleName)
            }
        }
    }

    private fun downloadText(address: String, maxBytes: Int): String {
        val connection = (URL(address).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12_000
            readTimeout = 18_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "UTOS-LiveTV/0.1")
        }
        try {
            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) error("HTTP " + code)
            val output = java.io.ByteArrayOutputStream()
            connection.inputStream.use { stream ->
                val buffer = ByteArray(16 * 1024)
                var total = 0
                while (true) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > maxBytes) error("订阅文件超过大小限制")
                    output.write(buffer, 0, count)
                }
            }
            return output.toString(Charsets.UTF_8.name())
        } finally {
            connection.disconnect()
        }
    }

    private fun renderChannels() {
        channelList.removeAllViews()
        channels.forEachIndexed { index, channel ->
            val button = Button(this).apply {
                text = (index + 1).toString() + ". " + channel.name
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
        status.text = "正在打开：" + channel.name
        player?.apply {
            setMediaItem(MediaItem.fromUri(channel.url))
            prepare()
            playWhenReady = true
        }
    }

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
