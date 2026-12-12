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
    var snapToGrid by remember { mutableStateOf(true) }
    var globalHudScale by remember { mutableFloatStateOf(1f) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val statGapPx = with(density) { 34.dp.toPx() }
    val gridStepPx = with(density) { 8.dp.toPx() }
    fun moveHud(id: String, delta: Offset) {
        val next = (hudOffsets[id] ?: Offset.Zero) + delta
        hudOffsets[id] = if (snapToGrid) Offset(
            (next.x / gridStepPx).roundToInt() * gridStepPx,
            (next.y / gridStepPx).roundToInt() * gridStepPx
        ) else next
    }
    fun resetHud(id: String) { hudOffsets.remove(id); hudScales.remove(id) }
    fun resetAllHud() { hudOffsets.clear(); hudScales.clear(); globalHudScale = 1f }
    fun resizeHud(id: String, delta: Float) {
        hudScales[id] = ((hudScales[id] ?: 1f) + delta).coerceIn(0.5f, 2.0f)
    }
    CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = FontFamily.Default)) {
    Box(Modifier.fillMaxSize()) {
        if (editHud && !menuOpen) {
            Box(Modifier.fillMaxSize().border(1.dp, Color(0x6655C8FF)))
            Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.Center).background(Color(0x557BCFFF)))
            Box(Modifier.fillMaxHeight().width(1.dp).align(Alignment.Center).background(Color(0x557BCFFF)))
            Box(Modifier.size(7.dp).align(Alignment.Center).background(accent, RoundedCornerShape(50)))
        }
        if (editHud && !menuOpen) {
            HudDraggable(
                id = "center", alignment = Alignment.Center,
                offset = hudOffsets["center"] ?: Offset.Zero,
                scale = (hudScales["center"] ?: 1f) * globalHudScale,
                editHud = true,
                onDrag = { moveHud("center", it) },
                onResize = { resizeHud("center", it) }, onReset = { resetHud("center") }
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
                id = "keystrokes", alignment = Alignment.BottomStart,
                offset = hudOffsets["keystrokes"] ?: Offset.Zero,
                scale = (hudScales["keystrokes"] ?: 1f) * globalHudScale,
                editHud = editHud, onDrag = { moveHud("keystrokes", it) },
                onResize = { resizeHud("keystrokes", it) }, onReset = { resetHud("keystrokes") }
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
                val hudAlignment = when (stat.first) {
                    "FPS" -> Alignment.TopStart
                    "Ping" -> Alignment.TopEnd
                    else -> Alignment.BottomEnd
                }
                val defaultOffset = when (stat.first) {
                    "FPS", "Ping", "CPS" -> Offset.Zero
                    else -> Offset(0f, -statGapPx * (index - 2).coerceAtLeast(1))
                }
                HudDraggable(
                    id = id, alignment = hudAlignment,
                    offset = hudOffsets[id] ?: defaultOffset,
                    scale = (hudScales[id] ?: 1f) * globalHudScale,
                    editHud = editHud, onDrag = { moveHud(id, it) },
                    onResize = { resizeHud(id, it) }, onReset = { resetHud(id) }
                ) {
                    if (stat.first == "BOOST") {
                        Text("BOOST ON", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    } else {
                        HudStatLine(stat.first, stat.third)
                    }
                }
            }
        }
        if (editHud && !menuOpen) {
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                    .background(Color(0xF20B1728), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFF365D87), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text("CRESCENT CLIENT", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("HUD EDITOR v2.4.0", color = muted, fontSize = 8.sp)
                }
                Box(Modifier.width(1.dp).height(28.dp).background(Color(0xFF36506D)))
                Text(if (snapToGrid) "▦ Snap to Grid [ON]" else "▦ Snap to Grid [OFF]",
                    color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(Color(0xFF172D49), RoundedCornerShape(5.dp))
                        .clickable { snapToGrid = !snapToGrid }.padding(horizontal = 9.dp, vertical = 8.dp))
                Column(Modifier.width(132.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("HUD Scale", color = muted, fontSize = 9.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${(globalHudScale * 100).roundToInt()}%", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    androidx.compose.material3.Slider(value = globalHudScale,
                        onValueChange = { globalHudScale = it }, valueRange = 0.5f..1.5f)
                }
                Text("↶ Reset All", color = Color.White, fontSize = 9.sp,
                    modifier = Modifier.clickable { resetAllHud() }
                        .background(Color(0xFF172D49), RoundedCornerShape(5.dp)).padding(horizontal = 9.dp, vertical = 8.dp))
                Text("✓ Save & Exit", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(Color(0xFF2858B4), RoundedCornerShape(5.dp))
                        .clickable { onClose() }.padding(horizontal = 10.dp, vertical = 8.dp))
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
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("☾", color = accent, fontSize = 29.sp)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("CRESCENT", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                    Text("CLIENT", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(24.dp))
                            listOf("Mods" to "▦", "Emotes" to "♨", "Cosmetics" to "✦").forEach { (name, icon) ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .background(if (selectedSection == name.uppercase()) Color(0xFF203D64) else Color.Transparent, RoundedCornerShape(8.dp))
                                        .then(if (selectedSection == name.uppercase()) Modifier.border(1.dp, accent, RoundedCornerShape(8.dp)) else Modifier)
                                        .clickable { selectedSection = name.uppercase() }
                                        .padding(horizontal = 10.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(icon, color = accent, fontSize = 19.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                                Spacer(Modifier.height(5.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF263E5D)))
                            Spacer(Modifier.height(10.dp))
                            listOf("Settings" to "⚙", "Profiles" to "♟").forEach { (name, icon) ->
                                Row(
                                    Modifier.fillMaxWidth().clickable { selectedSection = name.uppercase() }
                                        .padding(horizontal = 10.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(icon, color = muted, fontSize = 18.sp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(name, color = muted, fontSize = 13.sp)
                                }
                            }
                        }
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            var searchText by remember { mutableStateOf("") }
                            Row(
                                Modifier.fillMaxWidth().height(64.dp)
                                    .background(Color(0xFF101D32))
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        when (selectedSection) {
                                            "MODS" -> "CRESCENT CLIENT"
                                            "SETTINGS" -> "Settings"
                                            "PROFILES" -> "Profiles"
                                            "COSMETICS" -> "Cosmetics"
                                            else -> "Emotes"
                                        },
                                        color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold
                                    )
                                    if (selectedSection == "MODS") Text("v2.4.0  •  MOD & PERFORMANCE SUITE", color = muted, fontSize = 8.sp)
                                }
                                Spacer(Modifier.weight(1f))
                                if (selectedSection == "MODS") {
                                    Text("⛶  EDIT HUD", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.background(Color(0xFF294F9A), RoundedCornerShape(6.dp))
                                            .border(1.dp, Color(0xFF6C9EFF), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 10.dp, vertical = 9.dp))
                                    Spacer(Modifier.width(9.dp))
                                }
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
                                        ModuleCardData("FPS", "▣", "HUD", fpsEnabled, "Frame rate counter", "[$fps FPS]", onFpsChanged),
                                        ModuleCardData("CPS", "◉", "HUD", cpsEnabled, "Clicks per second", "[$cps CPS]", onCpsChanged),
                                        ModuleCardData("Keystrokes", "⌨", "HUD", keysEnabled, "Keyboard and mouse", if (pressedKeys.isEmpty()) "[ IDLE ]" else "[ ${pressedKeys.joinToString(" ")} ]", onKeysChanged),
                                        ModuleCardData("Freelook", "◎", "MOVEMENT", localFreelookEnabled, "Hold V to look around independently", if (localFreelookEnabled) "[ ENABLED ]" else "[ DISABLED ]") { enabled ->
                                            localFreelookEnabled = enabled
                                            onFreelookChanged(enabled)
                                        },
                                        ModuleCardData("FPS Boost", "ϟ", "RENDER", boostEnabled, "Dynamic FPS: lowers FPS while unfocused or idle", if (boostEnabled) "[ ENABLED ]" else "[ DISABLED ]", onBoostChanged),
                                        ModuleCardData("Ping", "▤", "UTILITY", pingEnabled, "Server latency", if (pingMs >= 0) "[$pingMs ms]" else "[ -- ms ]", onPingChanged),
                                        ModuleCardData("Clock", "◷", "HUD", clockEnabled, "Current device time", "[$clockText]", onClockChanged),
                                        ModuleCardData("Battery", "▰", "HUD", batteryEnabled, "Device battery level", if (batteryPercent in 0..100) "[$batteryPercent%]" else "[ -- ]", onBatteryChanged),
                                        ModuleCardData("RAM", "▥", "HUD", ramEnabled, "Launcher memory usage", "[$ramText]", onRamChanged)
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
                                        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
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
                                "PROFILES" -> Column(Modifier.fillMaxSize().padding(16.dp)) {
                                    SettingInfoCard("Profiles", "Profile presets are not connected yet.")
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
private fun HudKeyCap(label: String, pressedKeys: Set<String>) {
    val isPressed = pressedKeys.any { it.equals(label, ignoreCase = true) }
    val isMouse = label == "LMB" || label == "RMB"
    Box(
        Modifier
            .then(if (isMouse) Modifier.width(43.dp) else Modifier.size(29.dp))
            .height(29.dp)
            .background(
                if (isPressed) Color(0xFF245B91) else Color(0xE6101D30),
                RoundedCornerShape(5.dp)
            )
            .border(
                1.dp,
                if (isPressed) accent else Color(0xFF54708E),
                RoundedCornerShape(5.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (isPressed) Color.White else Color(0xFFDDEBFA),
            fontSize = if (isMouse) 9.sp else 12.sp,
            fontWeight = FontWeight.Bold
        )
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
    onReset: () -> Unit = {},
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
                Modifier.background(Color(0xEE101D30), RoundedCornerShape(4.dp))
                    .border(1.dp, accent, RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("✥ Drag", color = Color.White, fontSize = 8.sp,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp))
                Text("⚙ Edit", color = Color.White, fontSize = 8.sp,
                    modifier = Modifier.clickable { onResize(0.1f) }.padding(horizontal = 5.dp, vertical = 4.dp))
                Text("↶ Reset", color = Color.White, fontSize = 8.sp,
                    modifier = Modifier.clickable { onReset() }.padding(horizontal = 5.dp, vertical = 4.dp))
            }
        }
        content()
    }
}

private data class ModuleCardData(val name:String,val icon:String,val group:String,val enabled:Boolean,val details:String,val preview:String,val toggle:(Boolean)->Unit)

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
    val valueText = m.preview
    Column(
        Modifier.fillMaxWidth().height(126.dp)
            .background(Color(0xFF172438), RoundedCornerShape(9.dp))
            .border(1.dp, Color(0xFF304967), RoundedCornerShape(9.dp))
    ) {
        Row(
            Modifier.weight(1f).fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp).background(Color(0xFF223B59), RoundedCornerShape(7.dp))
                    .border(1.dp, Color(0xFF3B5E83), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(m.icon, color = Color(0xFF8BDFFF), fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(m.name, color = Color(0xFFF0F5FC), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                Text(valueText, color = Color(0xFF8FD9FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Text("⚙", color = muted, fontSize = 16.sp,
                modifier = Modifier.clickable { optionsOpen = true }.padding(4.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF2B405C)))
        Row(
            Modifier.fillMaxWidth().height(42.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(m.details, color = Color(0xFFB0C0D4), fontSize = 9.sp, maxLines = 2,
                modifier = Modifier.weight(1f))
            Switch(checked = m.enabled, onCheckedChange = m.toggle)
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
                            Switch(checked = optionValues[label] ?: true, onCheckedChange = { optionValues[label] = it })
                        }
                    }
                    Text(
                        if (m.name == "Freelook") "Hold V in-game to rotate the camera without turning your player. Release V to return."
                        else "Options are currently menu-only unless supported by the module.",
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
