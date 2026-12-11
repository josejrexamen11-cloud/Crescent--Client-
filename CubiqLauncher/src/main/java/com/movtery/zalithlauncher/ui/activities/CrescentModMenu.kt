/*
 * Crescent Client in-game module menu.
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.movtery.zalithlauncher.ui.activities

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val accent = Color(0xFF63C7FF)
private val panel = Color(0xD9101825)
private val muted = Color(0xFFAFC5D9)
private val MinecraftSmallCaps = FontFamily(Font(com.movtery.zalithlauncher.R.font.minecraft))

@Composable
internal fun CrescentModMenu(
    menuOpen: Boolean, onClose: () -> Unit, onOpenMods: () -> Unit, editHud: Boolean,
    fpsEnabled: Boolean, onFpsChanged: (Boolean) -> Unit,
    cpsEnabled: Boolean, onCpsChanged: (Boolean) -> Unit,
    keysEnabled: Boolean, onKeysChanged: (Boolean) -> Unit,
    boostEnabled: Boolean, onBoostChanged: (Boolean) -> Unit,
    pingEnabled: Boolean, onPingChanged: (Boolean) -> Unit, pingMs: Long,
    clockEnabled: Boolean, onClockChanged: (Boolean) -> Unit,
    batteryEnabled: Boolean, onBatteryChanged: (Boolean) -> Unit,
    ramEnabled: Boolean, onRamChanged: (Boolean) -> Unit,
    fps: Int, cps: Int, pressedKeys: Set<String>,
    freelookEnabled: Boolean = true, onFreelookChanged: (Boolean) -> Unit = {}
) {
    var selectedSection by remember { mutableStateOf("MODS") }
    var localFreelookEnabled by remember(freelookEnabled) { mutableStateOf(freelookEnabled) }
    val context = LocalContext.current
    var clockText by remember { mutableStateOf("--:--:--") }
    var batteryPercent by remember { mutableIntStateOf(-1) }
    var ramText by remember { mutableStateOf("-- / -- MB") }
    LaunchedEffect(Unit) {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        while (true) {
            clockText = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            batteryPercent = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            activityManager.getMemoryInfo(memoryInfo)
            val usedMb = (memoryInfo.totalMem - memoryInfo.availMem).coerceAtLeast(0L) / (1024L * 1024L)
            val totalMb = memoryInfo.totalMem / (1024L * 1024L)
            ramText = "$usedMb / $totalMb MB"
            delay(1000)
        }
    }
    var filter by remember { mutableStateOf("ALL") }
    val hudOffsets = remember { mutableStateMapOf<String, Offset>() }
    val hudScales = remember { mutableStateMapOf<String, Float>() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val statGapPx = with(density) { 34.dp.toPx() }
    fun moveHud(id: String, delta: Offset) {
        hudOffsets[id] = (hudOffsets[id] ?: Offset.Zero) + delta
    }
    fun resizeHud(id: String, delta: Float) {
        hudScales[id] = ((hudScales[id] ?: 1f) + delta).coerceIn(0.5f, 2.0f)
    }
    CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = FontFamily.Default)) {
    Box(Modifier.fillMaxSize()) {
        if (editHud && !menuOpen) {
            Box(Modifier.fillMaxSize().border(1.dp, Color(0xAA55C8FF)))
            Text(
                "EDIT HUD  •  DRAG TO MOVE  •  − / + TO RESIZE",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
                    .background(Color(0xCC0B1724), RoundedCornerShape(4.dp))
                    .border(1.dp, accent, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
        if (editHud && !menuOpen) {
            HudDraggable(
                id = "center", alignment = Alignment.Center,
                offset = hudOffsets["center"] ?: Offset.Zero,
                scale = hudScales["center"] ?: 1f,
                editHud = true,
                onDrag = { moveHud("center", it) },
                onResize = { resizeHud("center", it) }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = com.movtery.zalithlauncher.R.drawable.ic_crescent_client),
                        contentDescription = "Crescent Client",
                        modifier = Modifier.size(76.dp)
                    )
                    Text("CRESCENT CLIENT", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("HUD", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.background(Color(0xCC111D2B), RoundedCornerShape(5.dp))
                                .border(1.dp, Color(0x8855C8FF), RoundedCornerShape(5.dp))
                                .padding(horizontal = 13.dp, vertical = 11.dp))
                        Text("MODS", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(130.dp).background(Color(0xCC111D2B), RoundedCornerShape(5.dp))
                                .border(1.dp, accent, RoundedCornerShape(5.dp))
                                .clickable { onOpenMods() }.padding(horizontal = 28.dp, vertical = 11.dp))
                        Text("✦", color = Color.White, fontSize = 15.sp,
                            modifier = Modifier.background(Color(0xCC111D2B), RoundedCornerShape(5.dp))
                                .border(1.dp, Color(0x8855C8FF), RoundedCornerShape(5.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp))
                    }
                }
            }
        }
        if (keysEnabled) {
            HudDraggable(
                id = "keystrokes", alignment = Alignment.TopStart,
                offset = hudOffsets["keystrokes"] ?: Offset.Zero,
                scale = hudScales["keystrokes"] ?: 1f,
                editHud = editHud, onDrag = { moveHud("keystrokes", it) },
                onResize = { resizeHud("keystrokes", it) }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    HudKeyCap("W", pressedKeys)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        HudKeyCap("A", pressedKeys)
                        HudKeyCap("S", pressedKeys)
                        HudKeyCap("D", pressedKeys)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        HudKeyCap("LMB", pressedKeys)
                        HudKeyCap("RMB", pressedKeys)
                    }
                }
            }
        }
        val statModules = listOf(
            Triple("FPS", fpsEnabled, fps.toString()),
            Triple("Ping", pingEnabled, if (pingMs >= 0) "$pingMs ms" else "--"),
            Triple("Time", clockEnabled, clockText),
            Triple("Battery", batteryEnabled, if (batteryPercent in 0..100) "$batteryPercent%" else "--"),
            Triple("RAM", ramEnabled, ramText),
            Triple("CPS", cpsEnabled, cps.toString()),
            Triple("BOOST", boostEnabled, "ON")
        )
        statModules.forEachIndexed { index, stat ->
            if (stat.second) {
                val id = "module_${stat.first.lowercase()}"
                HudDraggable(
                    id = id, alignment = Alignment.BottomEnd,
                    offset = hudOffsets[id] ?: Offset(0f, -statGapPx * index),
                    scale = hudScales[id] ?: 1f,
                    editHud = editHud, onDrag = { moveHud(id, it) },
                    onResize = { resizeHud(id, it) }
                ) {
                    if (stat.first == "BOOST") {
                        Text("BOOST ON", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    } else {
                        HudStatLine(stat.first, stat.third)
                    }
                }
            }
        }
        if (menuOpen) {
            Box(Modifier.fillMaxSize().background(Color(0x99000000)), contentAlignment = Alignment.Center) {
                Surface(
                    Modifier.fillMaxWidth(0.985f).fillMaxHeight(0.97f)
                        .border(1.dp, Color(0xFF38577F), RoundedCornerShape(12.dp)),
                    color = Color(0xF20A1220), shape = RoundedCornerShape(12.dp), shadowElevation = 24.dp
                ) {
                    Row(Modifier.fillMaxSize()) {
                        // Left navigation rail — intentionally no Edit HUD item.
                        Column(
                            Modifier.width(172.dp).fillMaxHeight()
                                .background(Color(0xFF101D32))
                                .border(1.dp, Color(0xFF263E5D))
                                .padding(horizontal = 12.dp, vertical = 16.dp)
                        ) {
                            Text("CRESCENT", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                            Text("CLIENT", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(24.dp))
                            Text("MENU", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(start = 8.dp, bottom = 10.dp))
                            listOf("Mods" to "▦", "Settings" to "⚙", "Cosmetics" to "✦").forEach { (name, icon) ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .background(if (selectedSection == name.uppercase()) Color(0xFF203D64) else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable { selectedSection = name.uppercase() }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(icon, color = accent, fontSize = 19.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                                Spacer(Modifier.height(5.dp))
                            }
                            Spacer(Modifier.weight(1f))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF514A45)))
                            Text("CRESCENT CLIENT", color = muted, fontSize = 10.sp,
                                modifier = Modifier.padding(start = 8.dp, top = 12.dp))
                        }
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            var searchText by remember { mutableStateOf("") }
                            Row(
                                Modifier.fillMaxWidth().height(64.dp)
                                    .background(Color(0xFF101D32))
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    when (selectedSection) {
                                        "MODS" -> "Mods"
                                        "SETTINGS" -> "Settings"
                                        "COSMETICS" -> "Cosmetics"
                                        else -> "Emotes"
                                    },
                                    color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.weight(1f))
                                if (selectedSection == "MODS") {
                                    Box(
                                        Modifier.width(220.dp).height(40.dp)
                                            .background(Color(0xFF0B1525), RoundedCornerShape(8.dp))
                                            .border(1.dp, Color(0xFF38577F), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (searchText.isEmpty()) Text("⌕  Search...", color = muted, fontSize = 14.sp)
                                        androidx.compose.foundation.text.BasicTextField(
                                            value = searchText, onValueChange = { searchText = it },
                                            singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Text("✕", color = Color.White, fontSize = 24.sp,
                                    modifier = Modifier.clickable { onClose() }.padding(4.dp))
                            }
                            when (selectedSection) {
                                "MODS" -> {
                                    val categories = listOf("ALL", "HUD", "RENDER", "MOVEMENT", "PLAYER", "UTILITY")
                                    val modules = listOf(
                                        ModuleCardData("FPS", "▣", "HUD", fpsEnabled, "Frame rate counter", onFpsChanged),
                                        ModuleCardData("CPS", "◉", "HUD", cpsEnabled, "Clicks per second", onCpsChanged),
                                        ModuleCardData("Keystrokes", "⌨", "HUD", keysEnabled, "Keyboard and mouse", onKeysChanged),
                                        ModuleCardData("Freelook", "◎", "MOVEMENT", localFreelookEnabled, "Hold V to look around independently") { enabled ->
                                            localFreelookEnabled = enabled
                                            onFreelookChanged(enabled)
                                        },
                                        ModuleCardData("FPS Boost", "ϟ", "RENDER", boostEnabled, "Dynamic FPS: lowers FPS while unfocused or idle", onBoostChanged),
                                        ModuleCardData("Ping", "▤", "UTILITY", pingEnabled, "Server latency", onPingChanged),
                                        ModuleCardData("Clock", "◷", "HUD", clockEnabled, "Current device time", onClockChanged),
                                        ModuleCardData("Battery", "▰", "HUD", batteryEnabled, "Device battery level", onBatteryChanged),
                                        ModuleCardData("RAM", "▥", "HUD", ramEnabled, "Launcher memory usage", onRamChanged)
                                    ).filter { (filter == "ALL" || it.group == filter) && it.name.contains(searchText, ignoreCase = true) }
                                    Row(
                                        Modifier.fillMaxWidth().background(Color(0xFF0C1728)).padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        categories.forEach { category ->
                                            val selected = filter == category
                                            Text(category, color = if (selected) Color.White else Color(0xFFA7B9D2),
                                                fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                                modifier = Modifier.background(if (selected) Color(0xFF285184) else Color(0xFF111E31), RoundedCornerShape(3.dp))
                                                    .border(1.dp, if (selected) Color(0xFF6597D2) else Color(0xFF2B405E), RoundedCornerShape(3.dp))
                                                    .clickable { filter = category }.padding(horizontal = 8.dp, vertical = 8.dp))
                                        }
                                        Spacer(Modifier.weight(1f))
                                        Text("RESET", color = Color(0xFFB8C9DF), fontSize = 9.sp,
                                            modifier = Modifier.clickable { filter = "ALL"; searchText = "" }.padding(6.dp))
                                    }
                                    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                                        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(modules.size) { index -> ModuleTile(modules[index]) }
                                    }
                                }
                                "SETTINGS" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                                    SettingInfoCard("HUD", "Toggle the on-screen indicators from Mods.")
                                    SettingInfoCard("Performance", "Manage FPS Boost from the Mods section.")
                                    SettingInfoCard("Controls", "Right Shift opens or closes the Crescent menu.")
                                }
                                "COSMETICS" -> Column(Modifier.fillMaxSize().padding(16.dp)) {
                                    SettingInfoCard("Dark Navy", "Crescent's dark navy panels with blue highlights — current theme.")
                                    SettingInfoCard("HUD Style", "Lunar-inspired compact HUD indicators.")
                                }
                                else -> Column(Modifier.fillMaxSize().padding(16.dp)) {
                                    SettingInfoCard("Emotes", "Emote support can be added here.")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun HudStatLine(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 11.sp,
            style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(
                color = Color.Black.copy(alpha = 0.95f), offset = Offset(1.5f, 1.5f), blurRadius = 2f
            )))
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(
                color = Color.Black.copy(alpha = 0.95f), offset = Offset(1.5f, 1.5f), blurRadius = 2f
            )))
    }
}

@Composable
private fun BoxScope.HudDraggable(
    id: String,
    alignment: Alignment,
    offset: Offset,
    scale: Float = 1f,
    editHud: Boolean,
    onDrag: (Offset) -> Unit,
    onResize: (Float) -> Unit = {},
    content: @Composable () -> Unit
) {
    Column(
        Modifier
            .align(alignment)
            .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .then(
                if (editHud) Modifier
                    .pointerInput(id, editHud) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount)
                        }
                    }
                    .border(1.dp, accent, RoundedCornerShape(5.dp))
                else Modifier
            )
            .padding(6.dp),
        horizontalAlignment = Alignment.End
    ) {
        if (editHud) {
            Row(
                Modifier.background(Color(0xEE10213A), RoundedCornerShape(4.dp))
                    .border(1.dp, accent, RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("−", color = Color.White, fontSize = 16.sp,
                    modifier = Modifier.clickable { onResize(-0.1f) }.padding(horizontal = 7.dp, vertical = 1.dp))
                Text("${(scale * 100).roundToInt()}%", color = Color.White, fontSize = 9.sp)
                Text("+", color = Color.White, fontSize = 16.sp,
                    modifier = Modifier.clickable { onResize(0.1f) }.padding(horizontal = 7.dp, vertical = 1.dp))
            }
        }
        content()
    }
}

private data class ModuleCardData(val name:String,val icon:String,val group:String,val enabled:Boolean,val details:String,val toggle:(Boolean)->Unit)

@Composable private fun MenuCategory(label: String, icon: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.background(if (selected) Color(0xFF3D3200) else Color(0xFF14243A), RoundedCornerShape(6.dp))
        .border(1.dp, if (selected) accent else Color(0xFF35547B), RoundedCornerShape(6.dp))
        .clickable(onClick = onClick).padding(horizontal = 11.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(icon, color = accent, fontSize = 16.sp)
        Spacer(Modifier.width(10.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable private fun SettingInfoCard(title: String, description: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 9.dp)
        .background(Color(0xFF14243A), RoundedCornerShape(7.dp))
        .border(1.dp, Color(0xFF35547B), RoundedCornerShape(7.dp)).padding(13.dp)) {
        Text(title, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(description, color = muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable private fun ModuleTile(m: ModuleCardData) {
    var optionsOpen by remember(m.name) { mutableStateOf(false) }
    val optionLabels = when (m.name) {
        "FPS" -> listOf("Show FPS label", "Compact display")
        "CPS" -> listOf("Show left-click count", "Show right-click count")
        "Keystrokes" -> listOf("Show mouse buttons", "Highlight pressed keys")
        "Freelook" -> listOf("Hold V to activate", "Keep player movement direction")
        "FPS Boost" -> listOf("15 FPS when unfocused", "30 FPS after 60 seconds idle", "Restore your FPS cap when active")
        "Ping" -> listOf("Show milliseconds (ms)", "Compact display")
        "Clock" -> listOf("24-hour time", "Show seconds")
        "Battery" -> listOf("Show percentage", "Compact display")
        "RAM" -> listOf("Show used / maximum", "Show MB units")
        else -> listOf("Enable module overlay")
    }
    val optionValues = remember(m.name) {
        mutableStateMapOf<String, Boolean>().apply { optionLabels.forEach { this[it] = true } }
    }
    Column(Modifier.fillMaxWidth().height(148.dp)
        .background(Color(0xFF111C2D), RoundedCornerShape(2.dp))
        .border(1.dp, if (m.enabled) Color(0xFF477DBA) else Color(0xFF2C3C52), RoundedCornerShape(2.dp))) {
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 9.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(m.name, color = Color(0xFFE0E9F5), fontFamily = MinecraftSmallCaps, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start), maxLines = 1)
            Spacer(Modifier.weight(1f))
            Text(m.icon, color = if (m.enabled) Color.White else Color(0xFF8294AD), fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(m.group, color = Color(0xFF8298B5), fontFamily = MinecraftSmallCaps, fontSize = 8.sp)
        }
        Row(Modifier.fillMaxWidth().height(34.dp).background(Color(0xFF0C1625)), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(0.34f).fillMaxHeight().clickable { optionsOpen = true }, contentAlignment = Alignment.Center) {
                Text("⚙", color = Color(0xFFAFC1D9), fontSize = 15.sp)
            }
            Box(Modifier.weight(1f).fillMaxHeight().background(if (m.enabled) Color(0xFF155B35) else Color(0xFF17263B)).clickable { m.toggle(!m.enabled) }, contentAlignment = Alignment.Center) {
                Text(if (m.enabled) "Enabled" else "Disabled", color = if (m.enabled) Color(0xFF8EF0AC) else Color(0xFFB8C7DA), fontFamily = MinecraftSmallCaps, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    if (optionsOpen) {
        AlertDialog(
            onDismissRequest = { optionsOpen = false },
            containerColor = Color(0xFF101D30),
            title = { Text("${m.name} OPTIONS", color = accent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    optionLabels.forEach { label ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Switch(
                                checked = optionValues[label] ?: true,
                                onCheckedChange = { optionValues[label] = it }
                            )
                        }
                    }
                    Text(
                        if (m.name == "Freelook") "Hold V in-game to rotate the camera without turning your player. Release V to return." 
                        else "These preferences are currently menu-only.",
                        color = muted, fontSize = 10.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { optionsOpen = false }) {
                    Text("DONE", color = accent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable private fun HudKeyCap(key: String, pressedKeys: Set<String>) {
    val active = key in pressedKeys || when (key) {
        "LMB" -> "MOUSE1" in pressedKeys || "LEFT_MOUSE" in pressedKeys
        "RMB" -> "MOUSE2" in pressedKeys || "RIGHT_MOUSE" in pressedKeys
        else -> false
    }
    Box(
        Modifier
            .width(if (key == "LMB" || key == "RMB") 87.dp else 58.dp)
            .height(58.dp)
            .background(if (active) Color(0xAA667044) else Color(0x99000000)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            key,
            color = Color(0xFFE1E1E1),
            fontSize = if (key.length > 1) 17.sp else 24.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.Monospace
        )
    }
}
