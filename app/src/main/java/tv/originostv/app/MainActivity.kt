package tv.originostv.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Remote-first home for the user-space OriginOSTV application.
 *
 * OEM launcher and system services remain untouched. Features without an
 * implemented backend are clearly marked as coming soon rather than presented
 * as working modules.
 */
class MainActivity : Activity() {

    private var showingApps = false
    private var appEntries: List<ResolveInfo> = emptyList()
    private lateinit var clockLabel: TextView

    private val clockHandler = Handler(Looper.getMainLooper())
    private val clockTick = object : Runnable {
        override fun run() {
            if (::clockLabel.isInitialized) {
                val now = Date()
                clockLabel.text = SimpleDateFormat("EEEE  ·  HH:mm", Locale.getDefault()).format(now)
            }
            clockHandler.postDelayed(this, 60_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appEntries = loadLaunchableApps()
        renderHome()
    }

    override fun onResume() {
        super.onResume()
        appEntries = loadLaunchableApps()
        clockHandler.removeCallbacks(clockTick)
        clockHandler.post(clockTick)
    }

    override fun onPause() {
        clockHandler.removeCallbacks(clockTick)
        super.onPause()
    }

    @Deprecated("Deprecated in Android API; retained for Android 12 compatibility")
    override fun onBackPressed() {
        if (showingApps) {
            renderHome()
        } else {
            super.onBackPressed()
        }
    }

    private fun renderHome() {
        showingApps = false
        val page = createPage()

        addHeader(page)
        addHero(page)

        val cards = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        cards.addView(featureCard(
            "直播电视",
            "频道 · 节目单 · 收藏",
            "即将接入",
            enabled = false
        ), weightedCardParams())
        cards.addView(featureCard(
            "媒体中心",
            "本地影片 · 海报 · 续播",
            "即将接入",
            enabled = false
        ), weightedCardParams())
        cards.addView(featureCard(
            "应用库",
            "打开电视上已安装的应用",
            "立即打开",
            enabled = true
        ) { renderApps() }, weightedCardParams())
        cards.addView(featureCard(
            "系统设置",
            "网络 · 显示 · 设备",
            "系统入口",
            enabled = true
        ) { openSystemSettings() }, weightedCardParams())
        page.addView(cards)

        addSectionTitle(page, "常用应用", "直接打开电视上已安装的应用")
        addAppShelf(page)
        addFooter(page)

        setContentView(wrapPage(page))
        page.post {
            val first = findFirstFocusable(page)
            first?.requestFocus()
        }
    }

    private fun renderApps() {
        showingApps = true
        val page = createPage()
        addHeader(page, "应用库", "选择一个应用打开")

        val back = featureCard(
            "返回首页",
            "回到 OriginOSTV",
            "返回",
            enabled = true
        ) { renderHome() }
        back.layoutParams = LinearLayout.LayoutParams(dp(260), dp(112)).apply {
            bottomMargin = dp(24)
        }
        page.addView(back)

        if (appEntries.isEmpty()) {
            page.addView(label(
                "暂未发现可启动的电视应用",
                20f,
                TEXT_SECONDARY
            ).apply {
                setPadding(0, dp(28), 0, 0)
            })
        } else {
            appEntries.chunked(4).forEach { rowEntries ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                rowEntries.forEach { entry ->
                    row.addView(appCard(entry), weightedAppParams())
                }
                repeat(4 - rowEntries.size) {
                    row.addView(View(this), weightedAppParams())
                }
                page.addView(row)
            }
        }

        setContentView(wrapPage(page))
        page.post { findFirstFocusable(page)?.requestFocus() }
    }

    private fun createPage(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(64), dp(34), dp(64), dp(34))
        setBackgroundColor(BACKGROUND)
        isFocusable = true
        isFocusableInTouchMode = true
    }

    private fun wrapPage(page: View): ScrollView = ScrollView(this).apply {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        setBackgroundColor(BACKGROUND)
        addView(page, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun addHeader(page: LinearLayout, title: String = "OriginOSTV", subtitle: String = "让客厅回归简单") {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brandBlock = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        brandBlock.addView(label(title, 30f, TEXT_PRIMARY, bold = true))
        brandBlock.addView(label(subtitle, 14f, TEXT_SECONDARY).apply {
            setPadding(0, dp(3), 0, 0)
        })
        header.addView(brandBlock, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        clockLabel = label("", 17f, TEXT_PRIMARY, bold = true).apply {
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            contentDescription = "当前日期和时间"
        }
        header.addView(clockLabel)
        page.addView(header)

        page.addView(View(this).apply {
            setBackgroundColor(DIVIDER)
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)).apply {
            topMargin = dp(20)
            bottomMargin = dp(26)
        })
        clockLabel.text = SimpleDateFormat("EEEE  ·  HH:mm", Locale.getDefault()).format(Date())
    }

    private fun addHero(page: LinearLayout) {
        page.addView(label("把客厅，留给好内容", 34f, TEXT_PRIMARY, bold = true))
        page.addView(label(
            "干净的首页、清晰的焦点、熟悉的遥控器操作。",
            17f,
            TEXT_SECONDARY
        ).apply {
            setPadding(0, dp(8), 0, dp(26))
        })
    }

    private fun addSectionTitle(page: LinearLayout, title: String, description: String) {
        page.addView(label(title, 21f, TEXT_PRIMARY, bold = true).apply {
            setPadding(0, dp(28), 0, dp(4))
        })
        page.addView(label(description, 14f, TEXT_SECONDARY).apply {
            setPadding(0, 0, 0, dp(14))
        })
    }

    private fun addAppShelf(page: LinearLayout) {
        if (appEntries.isEmpty()) {
            page.addView(label("安装到电视上的应用会显示在这里。", 15f, TEXT_MUTED))
            return
        }

        val shelf = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        appEntries.take(8).forEach { entry ->
            shelf.addView(appShelfCard(entry), LinearLayout.LayoutParams(dp(174), dp(104)).apply {
                marginEnd = dp(14)
            })
        }
        val horizontal = android.widget.HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(shelf)
        }
        page.addView(horizontal)
    }

    private fun addFooter(page: LinearLayout) {
        page.addView(label(
            "无广告推荐流  ·  遥控器优先  ·  用户自主选择",
            13f,
            TEXT_MUTED
        ).apply {
            setPadding(0, dp(28), 0, 0)
        })
    }

    private fun featureCard(
        title: String,
        description: String,
        badge: String,
        enabled: Boolean,
        action: (() -> Unit)? = null
    ): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            isFocusable = enabled
            isClickable = enabled
            alpha = if (enabled) 1f else 0.72f
            contentDescription = "$title，$description，$badge"
            background = cardBackground(false, enabled)
            setOnFocusChangeListener { view, focused ->
                view.background = cardBackground(focused, enabled)
                view.scaleX = if (focused) 1.025f else 1f
                view.scaleY = if (focused) 1.025f else 1f
                view.elevation = if (focused) dp(8).toFloat() else 0f
            }
            if (enabled && action != null) {
                setOnClickListener { action() }
            }
        }
        card.addView(label(badge, 12f, if (enabled) ACCENT else TEXT_MUTED, bold = true))
        card.addView(label(title, 21f, TEXT_PRIMARY, bold = true).apply {
            setPadding(0, dp(10), 0, dp(6))
        })
        card.addView(label(description, 13f, TEXT_SECONDARY))
        return card
    }

    private fun appShelfCard(entry: ResolveInfo): LinearLayout {
        val name = entry.loadLabel(packageManager).toString()
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            isFocusable = true
            isClickable = true
            background = cardBackground(false, true)
            contentDescription = "打开$name"
            setOnFocusChangeListener { view, focused ->
                view.background = cardBackground(focused, true)
                view.scaleX = if (focused) 1.04f else 1f
                view.scaleY = if (focused) 1.04f else 1f
            }
            setOnClickListener { launchApp(entry) }

            addView(ImageView(this@MainActivity).apply {
                setImageDrawable(entry.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, LinearLayout.LayoutParams(dp(42), dp(42)))
            addView(label(name, 15f, TEXT_PRIMARY, bold = true).apply {
                maxLines = 2
                setPadding(dp(10), 0, 0, 0)
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
    }

    private fun appCard(entry: ResolveInfo): LinearLayout {
        val name = entry.loadLabel(packageManager).toString()
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(14), dp(12), dp(14))
            isFocusable = true
            isClickable = true
            background = cardBackground(false, true)
            contentDescription = "打开$name"
            setOnFocusChangeListener { view, focused ->
                view.background = cardBackground(focused, true)
                view.scaleX = if (focused) 1.035f else 1f
                view.scaleY = if (focused) 1.035f else 1f
            }
            setOnClickListener { launchApp(entry) }

            addView(ImageView(this@MainActivity).apply {
                setImageDrawable(entry.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, LinearLayout.LayoutParams(dp(48), dp(48)))
            addView(label(name, 16f, TEXT_PRIMARY, bold = true).apply {
                gravity = Gravity.CENTER
                maxLines = 2
                setPadding(0, dp(10), 0, 0)
            })
        }
    }

    private fun loadLaunchableApps(): List<ResolveInfo> {
        val leanbackIntent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val launcherIntent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)

        // TV apps and ordinary launcher apps are separate populations. Merge
        // both query results so one Leanback app cannot hide mobile-style apps.
        val candidates = packageManager.queryIntentActivities(
            leanbackIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        ) + packageManager.queryIntentActivities(
            launcherIntent,
            PackageManager.MATCH_DEFAULT_ONLY
        )

        return candidates
            .filter { it.activityInfo?.packageName != packageName }
            .distinctBy { "${it.activityInfo?.packageName}/${it.activityInfo?.name}" }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
    }

    private fun launchApp(entry: ResolveInfo) {
        val activityInfo = entry.activityInfo ?: return
        try {
            startActivity(Intent().setClassName(
                activityInfo.packageName,
                activityInfo.name
            ))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "应用暂时无法打开", Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(this, "电视系统限制了此应用启动", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openSystemSettings() {
        try {
            startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "系统设置入口不可用", Toast.LENGTH_SHORT).show()
        }
    }

    private fun weightedCardParams() = LinearLayout.LayoutParams(0, dp(154), 1f).apply {
        marginEnd = dp(14)
    }

    private fun weightedAppParams() = LinearLayout.LayoutParams(0, dp(142), 1f).apply {
        marginEnd = dp(14)
        bottomMargin = dp(14)
    }

    private fun label(
        textValue: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = textValue
        textSize = size
        setTextColor(color)
        typeface = Typeface.create(
            "sans-serif",
            if (bold) Typeface.BOLD else Typeface.NORMAL
        )
        includeFontPadding = true
    }

    private fun cardBackground(focused: Boolean, enabled: Boolean) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(18).toFloat()
        setColor(when {
            focused -> Color.rgb(38, 58, 82)
            enabled -> Color.rgb(25, 34, 46)
            else -> Color.rgb(22, 27, 35)
        })
        setStroke(
            dp(if (focused) 2 else 1),
            when {
                focused -> ACCENT
                enabled -> Color.rgb(58, 73, 91)
                else -> Color.rgb(43, 51, 62)
            }
        )
    }

    private fun findFirstFocusable(parent: ViewGroup): View? {
        for (index in 0 until parent.childCount) {
            val child = parent.getChildAt(index)
            if (child.isFocusable && child.isEnabled && child.visibility == View.VISIBLE) {
                return child
            }
            if (child is ViewGroup) {
                val nested = findFirstFocusable(child)
                if (nested != null) return nested
            }
        }
        return null
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private val BACKGROUND = Color.rgb(11, 16, 23)
        private val DIVIDER = Color.rgb(39, 49, 62)
        private val TEXT_PRIMARY = Color.rgb(245, 248, 252)
        private val TEXT_SECONDARY = Color.rgb(166, 181, 199)
        private val TEXT_MUTED = Color.rgb(117, 132, 151)
        private val ACCENT = Color.rgb(190, 218, 255)
    }
}
