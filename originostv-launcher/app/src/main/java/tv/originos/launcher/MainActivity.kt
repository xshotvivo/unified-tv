package tv.originos.launcher

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF090D16)
private val Panel = Color(0xFF151D2B)
private val Accent = Color(0xFF9BBEFF)
private val Muted = Color(0xFF9AA8BC)

data class TvApp(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap,
    val isSystem: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink, surface = Panel, primary = Accent,
                onBackground = Color.White, onSurface = Color.White
            )) {
                OriginHome()
            }
        }
    }
}

@Composable
private fun OriginHome() {
    val context = LocalContext.current
    val apps = remember {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val name = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val appInfo = info.activityInfo.applicationInfo
                TvApp(
                    label = name,
                    packageName = info.activityInfo.packageName,
                    icon = info.loadIcon(pm).toBitmap(),
                    isSystem = appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    var selectedTab by remember { mutableStateOf("全部应用") }
    val visibleApps = when (selectedTab) {
        "系统应用" -> apps.filter { it.isSystem }
        "第三方应用" -> apps.filterNot { it.isSystem }
        else -> apps
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 54.dp, vertical = 34.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ORIGIN", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                    Text("让电视回归观看本身", color = Muted, fontSize = 13.sp)
                }
                Text("ORIGINOSTV  ·  FOUNDATION 0.1", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(34.dp))
            Text("你的电视，你来掌控。", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("全部应用", "系统应用", "第三方应用").forEach { tab ->
                    val active = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (active) Accent.copy(alpha = 0.18f) else Panel)
                            .border(1.dp, if (active) Accent.copy(alpha = 0.8f) else Color.Transparent, RoundedCornerShape(18.dp))
                            .clickable { selectedTab = tab }
                            .focusable()
                            .padding(horizontal = 20.dp, vertical = 11.dp)
                    ) {
                        Text(tab, color = if (active) Accent else Muted, fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            if (visibleApps.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("没有可显示的应用", color = Muted, fontSize = 18.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 142.dp),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    items(visibleApps, key = { it.packageName }) { app ->
                        var focused by remember { mutableStateOf(false) }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(138.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (focused) Color(0xFF26364D) else Panel)
                                .border(2.dp, if (focused) Accent else Color.Transparent, RoundedCornerShape(22.dp))
                                .onFocusChanged { focused = it.isFocused }
                                .clickable {
                                    context.packageManager.getLaunchIntentForPackage(app.packageName)?.let(context::startActivity)
                                }
                                .focusable()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Image(bitmap = app.icon, contentDescription = app.label, modifier = Modifier.size(54.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(app.label, color = Color.White, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

private fun Drawable.toBitmap(): ImageBitmap {
    val width = intrinsicWidth.coerceAtLeast(1).coerceAtMost(192)
    val height = intrinsicHeight.coerceAtLeast(1).coerceAtMost(192)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, width, height)
    draw(canvas)
    return bitmap.asImageBitmap()
}
