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
            var searchText by remember { mutableStateOf("") }
            var selectedModuleSettings by remember { mutableStateOf<ModuleCardData?>(null) }
            var selectedEmoteSlot by remember { mutableIntStateOf(1) }
            val emoteSlots = remember {
                mutableStateListOf("Floss", "Facepalm", "Cry", "Sit", "Clap", "Twerk", "Backflip", "Dance")
            }
            val modules = listOf(
                ModuleCardData("FPS Counter", "▣", "HUD", fpsEnabled, "Live frames per second", "$fps FPS", onFpsChanged),
                ModuleCardData("CPS Counter", "◉", "HUD", cpsEnabled, "Clicks per second", "$cps CPS", onCpsChanged),
                ModuleCardData("Keystrokes", "⌨", "HUD", keysEnabled, "WASD and mouse input", if (pressedKeys.isEmpty()) "IDLE" else pressedKeys.joinToString(" "), onKeysChanged),
                ModuleCardData("Freelook", "◎", "MOVEMENT", localFreelookEnabled, "Independent camera rotation", "V · ${if (localFreelookEnabled) "ON" else "OFF"}") { enabled ->
                    localFreelookEnabled = enabled
                    onFreelookChanged(enabled)
                },
                ModuleCardData("FPS Boost", "ϟ", "PERFORMANCE", boostEnabled, "Dynamic FPS while idle or unfocused", if (boostEnabled) "ACTIVE" else "INACTIVE", onBoostChanged),
                ModuleCardData("Ping", "⌖", "UTILITY", pingEnabled, "Server latency", if (pingMs >= 0) "$pingMs ms" else "-- ms", onPingChanged),
                ModuleCardData("Clock", "◷", "HUD", clockEnabled, "Current device time", clockText, onClockChanged),
                ModuleCardData("Battery", "▰", "HUD", batteryEnabled, "Device battery level", if (batteryPercent in 0..100) "$batteryPercent%" else "--", onBatteryChanged),
                ModuleCardData("RAM", "▥", "HUD", ramEnabled, "Device memory usage", ramText, onRamChanged)
            )
            Box(Modifier.fillMaxSize().background(Color(0x88030A14)), contentAlignment = Alignment.Center) {
                BoxWithConstraints(Modifier.fillMaxSize(0.985f)) {
                    val compact = maxWidth < 620.dp
                    val railWidth = if (compact) 112.dp else 178.dp
                    Surface(
                        Modifier.fillMaxSize().border(1.dp, Color(0x667F91A8), RoundedCornerShape(12.dp)),
                        color = Color(0xD30A1422),
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 22.dp
                    ) {
                        Row(Modifier.fillMaxSize()) {
                            Column(
                                Modifier.width(railWidth).fillMaxHeight()
                                    .background(Color(0xB90B1523))
                                    .border(1.dp, Color(0x332E4865))
                            ) {
                                Column(
                                    Modifier.weight(1f).fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = if (compact) 7.dp else 12.dp, vertical = 12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("CRESCENT", color = accent, fontSize = if (compact) 12.sp else 16.sp, fontWeight = FontWeight.Black)
                                        Spacer(Modifier.width(4.dp))
                                        Text("CLIENT", color = Color.White, fontSize = if (compact) 11.sp else 15.sp, fontWeight = FontWeight.Medium)
                                    }
                                    Spacer(Modifier.height(23.dp))
                                    Text("HUD", color = Color(0xFF8294A9), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 7.dp, bottom = 7.dp))
                                    CrescentSidebarItem("Edit HUD", "▣", false, compact) { selectedSection = "EDIT HUD" }
                                    Spacer(Modifier.height(17.dp))
                                    Text("MENU", color = Color(0xFF8294A9), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 7.dp, bottom = 7.dp))
                                    CrescentSidebarItem("Mods", "⇄", selectedSection == "MODS", compact) { selectedSection = "MODS" }
                                    CrescentSidebarItem("Settings", "⚙", selectedSection == "SETTINGS", compact) { selectedSection = "SETTINGS" }
                                    CrescentSidebarItem("Cosmetics", "♟", selectedSection == "COSMETICS", compact) { selectedSection = "COSMETICS" }
                                    CrescentSidebarItem("Emotes", "⚝", selectedSection == "EMOTES", compact) { selectedSection = "EMOTES" }
                                }
                                Column {
                                    CrescentSidebarItem("Configs", "⇧", selectedSection == "CONFIGS", compact) { selectedSection = "CONFIGS" }
                                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x443D536B)))
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = if (compact) 7.dp else 13.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = com.movtery.zalithlauncher.R.drawable.ic_crescent_client),
                                            contentDescription = "Crescent Client profile",
                                            modifier = Modifier.size(if (compact) 28.dp else 38.dp)
                                        )
                                        if (!compact) {
                                            Spacer(Modifier.width(9.dp))
                                            Column {
                                                Text("Crescent", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                Text("Fabric 1.21.11", color = muted, fontSize = 9.sp)
                                            }
                                        }
                                    }
                                }
                            }
                            Column(Modifier.weight(1f).fillMaxHeight().background(Color(0x5207121F))) {
                                Row(
                                    Modifier.fillMaxWidth().height(54.dp)
                                        .background(Color(0x48101B2B))
                                        .padding(horizontal = if (compact) 10.dp else 17.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        when (selectedSection) {
                                            "MODS" -> "Mods"
                                            "SETTINGS" -> "Settings"
                                            "COSMETICS" -> "Cosmetics"
                                            "EMOTES" -> "Emotes"
                                            "CONFIGS" -> "Configs"
                                            else -> "Edit HUD"
                                        },
                                        color = Color.White, fontSize = if (compact) 16.sp else 21.sp, fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.weight(1f))
                                    if (selectedSection != "EDIT HUD") {
                                        CrescentSearchBar(
                                            value = searchText,
                                            onValueChange = { searchText = it },
                                            placeholder = if (selectedSection == "EMOTES") "Search emotes" else "Search..."
                                        )
                                        Spacer(Modifier.width(10.dp))
                                    }
                                    Text("×", color = Color(0xFFD7E1EC), fontSize = 25.sp,
                                        modifier = Modifier.clickable { onClose() }.padding(horizontal = 3.dp))
                                }
                                when (selectedSection) {
                                    "MODS" -> {
                                        val visibleModules = modules.filter {
                                            searchText.isBlank() ||
                                                it.name.contains(searchText, ignoreCase = true) ||
                                                it.details.contains(searchText, ignoreCase = true) ||
                                                it.group.contains(searchText, ignoreCase = true)
                                        }
                                        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                                            columns = GridCells.Adaptive(minSize = if (compact) 112.dp else 158.dp),
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(if (compact) 7.dp else 13.dp),
                                            horizontalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp)
                                        ) {
                                            items(visibleModules, key = { it.name }) { module ->
                                                ModuleTile(module) { selectedModuleSettings = module }
                                            }
                                        }
                                    }
                                    "SETTINGS" -> CrescentSettingsPage(
                                        searchText = searchText,
                                        fpsEnabled = fpsEnabled, onFpsChanged = onFpsChanged,
                                        cpsEnabled = cpsEnabled, onCpsChanged = onCpsChanged,
                                        keysEnabled = keysEnabled, onKeysChanged = onKeysChanged,
                                        boostEnabled = boostEnabled, onBoostChanged = onBoostChanged,
                                        pingEnabled = pingEnabled, onPingChanged = onPingChanged,
                                        clockEnabled = clockEnabled, onClockChanged = onClockChanged,
                                        batteryEnabled = batteryEnabled, onBatteryChanged = onBatteryChanged,
                                        ramEnabled = ramEnabled, onRamChanged = onRamChanged,
                                        freelookEnabled = localFreelookEnabled,
                                        onFreelookChanged = {
                                            localFreelookEnabled = it
                                            onFreelookChanged(it)
                                        }
                                    )
                                    "EMOTES" -> CrescentEmotesPage(
                                        slots = emoteSlots,
                                        selectedSlot = selectedEmoteSlot,
                                        onSlotSelected = { selectedEmoteSlot = it },
                                        searchText = searchText,
                                        onEmoteSelected = { emoteSlots[selectedEmoteSlot - 1] = it }
                                    )
                                    "COSMETICS" -> Column(
                                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("APPEARANCE", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            CosmeticPreviewCard("Skin", "♟", Modifier.weight(1f))
                                            CosmeticPreviewCard("Cape", "◈", Modifier.weight(1f))
                                            CosmeticPreviewCard("Wings", "✦", Modifier.weight(1f))
                                        }
                                        SettingInfoCard("Crescent Theme", "Dark navy glass interface with blue accents.")
                                    }
                                    "CONFIGS" -> Column(
                                        Modifier.fillMaxSize().padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SettingInfoCard("No saved configs", "Configuration import and export are not connected yet.")
                                    }
                                    "EDIT HUD" -> Column(
                                        Modifier.fillMaxSize().padding(18.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SettingInfoCard("HUD Editor", "Close this menu, then press Right Shift in-game to enter Edit HUD and move or resize your modules.")
                                        Text("CLOSE MENU", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                            modifier = Modifier.background(Color(0xFF1C4772), RoundedCornerShape(6.dp))
                                                .clickable { onClose() }.padding(horizontal = 14.dp, vertical = 10.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (selectedModuleSettings != null) {
                val selected = selectedModuleSettings!!
                AlertDialog(
                    onDismissRequest = { selectedModuleSettings = null },
                    title = { Text(selected.name, color = Color.White) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(selected.details, color = muted)
                            Text("Current value: ${selected.preview}", color = Color(0xFFDCE8F5), fontSize = 12.sp)
                            Text("Category: ${selected.group}", color = muted, fontSize = 11.sp)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            selected.toggle(!selected.enabled)
                            selectedModuleSettings = null
                        }) {
                            Text(if (selected.enabled) "Disable" else "Enable", color = accent)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { selectedModuleSettings = null }) {
                            Text("Close", color = Color.White)
                        }
                    },
                    containerColor = Color(0xF20D1929)
                )
            }
        }
    }
    }
}

@Composable
private fun HudKeyCap(label: String, pressedKeys: Set<String>) {
    // Map physical input names to the short labels displayed by the HUD.
    val aliases = when (label) {
        "LMB" -> setOf("LMB", "MOUSE1", "MOUSE_LEFT", "LEFT_MOUSE")
        "RMB" -> setOf("RMB", "MOUSE2", "MOUSE_RIGHT", "RIGHT_MOUSE")
        "LSHIFT" -> setOf("LSHIFT", "SHIFT", "LEFT_SHIFT")
        "SPACE" -> setOf("SPACE", " ")
        else -> setOf(label)
    }
    val isPressed = pressedKeys.any { key -> aliases.any { it.equals(key, ignoreCase = true) } }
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
    Row(Modifier.background(if (selected) Color(0xFF203D64) else Color(0xFF14243A), RoundedCornerShape(6.dp))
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

@Composable
private fun CrescentSidebarItem(
    label: String,
    icon: String,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .background(if (selected) Color(0x80516A82) else Color.Transparent, RoundedCornerShape(8.dp))
            .then(if (selected) Modifier.border(1.dp, Color(0x667B9EC5), RoundedCornerShape(8.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 8.dp else 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, color = if (selected) Color.White else Color(0xFFB7C6D7), fontSize = 18.sp)
        Spacer(Modifier.width(if (compact) 7.dp else 12.dp))
        Text(label, color = if (selected) Color.White else Color(0xFFCCD5E0),
            fontSize = if (compact) 10.sp else 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1)
    }
}

@Composable
private fun CrescentSearchBar(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Row(
        Modifier.widthIn(min = 86.dp, max = 210.dp).height(36.dp)
            .background(Color(0x55202C3B), RoundedCornerShape(7.dp))
            .border(1.dp, Color(0x665E7186), RoundedCornerShape(7.dp))
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", color = Color(0xFFB7C5D5), fontSize = 17.sp)
        Spacer(Modifier.width(7.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(placeholder, color = Color(0xFF9DAABD), fontSize = 11.sp)
            androidx.compose.foundation.text.BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 11.sp),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CrescentSettingsPage(
    searchText: String,
    fpsEnabled: Boolean, onFpsChanged: (Boolean) -> Unit,
    cpsEnabled: Boolean, onCpsChanged: (Boolean) -> Unit,
    keysEnabled: Boolean, onKeysChanged: (Boolean) -> Unit,
    boostEnabled: Boolean, onBoostChanged: (Boolean) -> Unit,
    pingEnabled: Boolean, onPingChanged: (Boolean) -> Unit,
    clockEnabled: Boolean, onClockChanged: (Boolean) -> Unit,
    batteryEnabled: Boolean, onBatteryChanged: (Boolean) -> Unit,
    ramEnabled: Boolean, onRamChanged: (Boolean) -> Unit,
    freelookEnabled: Boolean, onFreelookChanged: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("GENERAL", color = Color(0xFF9DAFC3), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            if ("fps counter".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("FPS Counter", "Show current frame rate", fpsEnabled, onFpsChanged)
            if ("cps counter".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("CPS Counter", "Show clicks per second", cpsEnabled, onCpsChanged)
            if ("keystrokes".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("Keystrokes", "Show keyboard and mouse input", keysEnabled, onKeysChanged)
            if ("freelook".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("Freelook", "Allow independent camera movement", freelookEnabled, onFreelookChanged)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("PERFORMANCE & STATUS", color = Color(0xFF9DAFC3), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            if ("fps boost dynamic fps".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("FPS Boost", "Dynamic FPS while idle or unfocused", boostEnabled, onBoostChanged)
            if ("ping".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("Ping", "Show server latency", pingEnabled, onPingChanged)
            if ("clock".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("Clock", "Show device time", clockEnabled, onClockChanged)
            if ("battery".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("Battery", "Show battery percentage", batteryEnabled, onBatteryChanged)
            if ("ram memory".contains(searchText, true) || searchText.isBlank()) CrescentSettingToggle("RAM", "Show memory usage", ramEnabled, onRamChanged)
        }
    }
}

@Composable
private fun CrescentSettingToggle(
    title: String,
    description: String,
    enabled: Boolean,
    onChanged: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().background(Color(0x3A19283A), RoundedCornerShape(7.dp))
            .border(1.dp, Color(0x333F5874), RoundedCornerShape(7.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 5.dp)) {
            Text(title, color = Color(0xFFE4ECF5), fontSize = 12.sp, maxLines = 1)
            Text(description, color = Color(0xFF9EADBF), fontSize = 8.sp, maxLines = 1)
        }
        Switch(checked = enabled, onCheckedChange = onChanged)
    }
}

@Composable
private fun CrescentEmotesPage(
    slots: List<String>,
    selectedSlot: Int,
    onSlotSelected: (Int) -> Unit,
    searchText: String,
    onEmoteSelected: (String) -> Unit
) {
    val emotes = listOf(
        "Wave", "Point", "Clap", "Cheer", "Shrug", "Facepalm",
        "Bow", "Salute", "Dance", "Sit", "Tpose", "Backflip",
        "Cry", "Here", "Twerk", "Spin", "No", "Floss"
    )
    val visibleEmotes = emotes.filter { it.contains(searchText, ignoreCase = true) }
    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 5.dp)) {
        Box(Modifier.weight(0.92f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Box(Modifier.size(258.dp)) {
                Box(
                    Modifier.fillMaxSize()
                        .background(Color(0x241E334B), androidx.compose.foundation.shape.CircleShape)
                        .border(2.dp, Color(0x665C718A), androidx.compose.foundation.shape.CircleShape)
                )
                CrescentEmoteWheelSlot(1, slots[0], selectedSlot == 1, Modifier.align(Alignment.TopCenter)) { onSlotSelected(1) }
                CrescentEmoteWheelSlot(2, slots[1], selectedSlot == 2, Modifier.align(Alignment.TopEnd).offset(y = 28.dp)) { onSlotSelected(2) }
                CrescentEmoteWheelSlot(3, slots[2], selectedSlot == 3, Modifier.align(Alignment.CenterEnd)) { onSlotSelected(3) }
                CrescentEmoteWheelSlot(4, slots[3], selectedSlot == 4, Modifier.align(Alignment.BottomEnd).offset(y = (-28).dp)) { onSlotSelected(4) }
                CrescentEmoteWheelSlot(5, slots[4], selectedSlot == 5, Modifier.align(Alignment.BottomCenter)) { onSlotSelected(5) }
                CrescentEmoteWheelSlot(6, slots[5], selectedSlot == 6, Modifier.align(Alignment.BottomStart).offset(y = (-28).dp)) { onSlotSelected(6) }
                CrescentEmoteWheelSlot(7, slots[6], selectedSlot == 7, Modifier.align(Alignment.CenterStart)) { onSlotSelected(7) }
                CrescentEmoteWheelSlot(8, slots[7], selectedSlot == 8, Modifier.align(Alignment.TopStart).offset(y = 28.dp)) { onSlotSelected(8) }
                Column(
                    Modifier.align(Alignment.Center).size(104.dp)
                        .background(Color(0xD20C1928), androidx.compose.foundation.shape.CircleShape)
                        .border(1.dp, Color(0x775F84AD), androidx.compose.foundation.shape.CircleShape)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("C", color = accent, fontSize = 27.sp, fontWeight = FontWeight.Black)
                    Text(slots[selectedSlot - 1], color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
            Text(
                "SLOT $selectedSlot  ·  ${slots[selectedSlot - 1]}",
                color = Color(0xFFE3EBF5), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp)
            )
        }
        Column(Modifier.weight(1.08f).fillMaxHeight().padding(start = 4.dp, top = 8.dp)) {
            Text("AVAILABLE EMOTES", color = Color(0xFF9EADC0), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Spacer(Modifier.height(8.dp))
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 92.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(visibleEmotes) { emote ->
                    val slotIndex = slots.indexOf(emote)
                    Row(
                        Modifier.fillMaxWidth().height(48.dp)
                            .background(
                                if (slotIndex + 1 == selectedSlot) Color(0x88506A84) else Color(0x3A1B2A3B),
                                RoundedCornerShape(7.dp)
                            )
                            .border(
                                1.dp,
                                if (slotIndex + 1 == selectedSlot) Color(0x887BA0C7) else Color(0x334F647B),
                                RoundedCornerShape(7.dp)
                            )
                            .clickable { onEmoteSelected(emote) }
                            .padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(emote, color = Color(0xFFE1E9F3), fontSize = 10.sp, maxLines = 1)
                        Spacer(Modifier.weight(1f))
                        if (slotIndex >= 0) {
                            Box(
                                Modifier.size(21.dp).background(Color(0xFFE7EDF4), androidx.compose.foundation.shape.CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${slotIndex + 1}", color = Color(0xFF172638), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CrescentEmoteWheelSlot(
    index: Int,
    emote: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier.size(width = 68.dp, height = 55.dp)
            .background(if (selected) Color(0xCC536A82) else Color(0x552C3B4E), RoundedCornerShape(9.dp))
            .border(1.dp, if (selected) Color(0xFFD7E4F3) else Color(0x446E8298), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick).padding(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(index.toString(), color = Color(0xFFBAC8D8), fontSize = 7.sp)
        Text(emote, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun CosmeticPreviewCard(title: String, icon: String, modifier: Modifier = Modifier) {
    Column(
        modifier.height(112.dp)
            .background(Color(0x4D19283A), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0x445A718B), RoundedCornerShape(8.dp))
            .padding(9.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, color = Color(0xFFBBD2EA), fontSize = 30.sp)
        Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text("COMING SOON", color = muted, fontSize = 7.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ModuleTile(m: ModuleCardData, onSettings: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().height(184.dp)
            .background(Color(0x8E111C2B), RoundedCornerShape(8.dp))
            .border(1.dp, if (m.enabled) Color(0x776A91BA) else Color(0x555D7188), RoundedCornerShape(8.dp))
    ) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            Text(
                "⚙", color = Color(0xFFB3C2D2), fontSize = 19.sp,
                modifier = Modifier.align(Alignment.TopEnd).clickable(onClick = onSettings).padding(7.dp)
            )
            Column(
                Modifier.align(Alignment.Center).padding(horizontal = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(m.icon, color = if (m.enabled) Color(0xFFE5EDF7) else Color(0xFF8293A7),
                    fontSize = 48.sp, fontWeight = FontWeight.Light)
                Spacer(Modifier.height(5.dp))
                Text(m.name, color = Color(0xFFE3EAF3), fontSize = 12.sp, fontWeight = FontWeight.Medium,
                    maxLines = 1)
            }
            Text(
                m.details, color = Color(0xFF9EADBF), fontSize = 7.sp, maxLines = 1,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 7.dp)
            )
        }
        Box(
            Modifier.fillMaxWidth().height(30.dp)
                .background(if (m.enabled) Color(0xFF214D75) else Color(0xFF273342))
                .clickable { m.toggle(!m.enabled) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (m.enabled) "ENABLED" else "DISABLED",
                color = if (m.enabled) Color(0xFFE6F1FC) else Color(0xFFADB9C8),
                fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp
            )
        }
    }
}
