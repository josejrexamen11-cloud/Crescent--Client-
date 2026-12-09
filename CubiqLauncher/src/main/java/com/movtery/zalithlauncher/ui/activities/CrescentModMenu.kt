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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val accent = Color(0xFFFFD600)
private val panel = Color(0xF0141414)
private val muted = Color(0xFFBDB7A0)

@Composable
internal fun CrescentModMenu(
    menuOpen: Boolean, onClose: () -> Unit, onOpenMods: () -> Unit, editHud: Boolean,
    fpsEnabled: Boolean, onFpsChanged: (Boolean) -> Unit,
    cpsEnabled: Boolean, onCpsChanged: (Boolean) -> Unit,
    keysEnabled: Boolean, onKeysChanged: (Boolean) -> Unit,
    boostEnabled: Boolean, onBoostChanged: (Boolean) -> Unit,
    fps: Int, cps: Int, pressedKeys: Set<String>
) {
    var selectedSection by remember { mutableStateOf("MODS") }
    var filter by remember { mutableStateOf("ALL") }
    var hudOffset by remember { mutableStateOf(Offset.Zero) }
    Box(Modifier.fillMaxSize()) {
        if (editHud && !menuOpen) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "MODS",
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .background(accent, RoundedCornerShape(9.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                        .clickable { onOpenMods() }
                        .padding(horizontal = 34.dp, vertical = 17.dp)
                )
            }
        }
        if (fpsEnabled || cpsEnabled || keysEnabled || boostEnabled) {
            Column(
                Modifier.align(Alignment.TopStart)
                    .offset { IntOffset(hudOffset.x.roundToInt(), hudOffset.y.roundToInt()) }
                    .then(if (editHud) Modifier.pointerInput(editHud) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            hudOffset += dragAmount
                        }
                    } else Modifier)
                    .padding(12.dp)
                    .background(Color(0xD9101411), RoundedCornerShape(8.dp))
                    .border(1.dp, if (editHud) accent else Color(0xFF514A32), RoundedCornerShape(8.dp))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (editHud) Text("EDIT HUD • DRAG TO MOVE", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Black)
                if (fpsEnabled) Text("FPS  $fps", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                if (cpsEnabled) Text("CPS  $cps", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                if (boostEnabled) Text("FPS BOOST  ON", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                if (keysEnabled) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        HudKeyCap("W", pressedKeys)
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            HudKeyCap("A", pressedKeys); HudKeyCap("S", pressedKeys); HudKeyCap("D", pressedKeys)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                HudKeyCap("LMB", pressedKeys)
                                Text("CPS $cps", color = muted, fontSize = 9.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                HudKeyCap("RMB", pressedKeys)
                                Text("CPS $cps", color = muted, fontSize = 9.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            HudKeyCap("SPACE", pressedKeys)
                            HudKeyCap("LSHIFT", pressedKeys)
                        }
                    }
                }
            }
        }
        if (menuOpen) {
            Box(Modifier.fillMaxSize().background(Color(0x77000000)), contentAlignment = Alignment.Center) {
                Surface(
                    Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.91f).border(1.dp, Color(0xFF68716B), RoundedCornerShape(12.dp)),
                    color = panel, shape = RoundedCornerShape(12.dp), shadowElevation = 22.dp
                ) {
                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.fillMaxWidth().height(60.dp).background(Color(0xF20D100E)).padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("◔", color = accent, fontSize = 30.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.width(8.dp))
                            Text("CRESCENT", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            Text(" CLIENT", color = muted, fontSize = 18.sp)
                            Spacer(Modifier.weight(1f))
                            if (editHud) {
                                Text("HUD EDIT MODE", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("✕", color = Color.White, fontSize = 20.sp,
                                modifier = Modifier.background(Color(0xFF414844), RoundedCornerShape(6.dp))
                                    .clickable { onClose() }.padding(horizontal = 11.dp, vertical = 5.dp))
                        }
                        Column(
                            Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MenuCategory("Mods", "▦", selectedSection == "MODS") { selectedSection = "MODS" }
                                Spacer(Modifier.width(10.dp))
                                MenuCategory("Settings", "⚙", selectedSection == "SETTINGS") { selectedSection = "SETTINGS" }
                                Spacer(Modifier.width(10.dp))
                                MenuCategory("Cosmetics", "✧", selectedSection == "COSMETICS") { selectedSection = "COSMETICS" }
                            }
                            when (selectedSection) {
                                "MODS" -> {
                                    Image(
                                        painter = painterResource(id = com.movtery.zalithlauncher.R.drawable.ic_crescent_client),
                                        contentDescription = "Crescent Client icon",
                                        modifier = Modifier.size(54.dp)
                                    )
                                    Text("MODS", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
                                    Text("Manage your in-game modules", color = muted, fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 3.dp, bottom = 13.dp))
                                    Row(
                                        Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf("ALL", "HUD", "MECHANIC").forEachIndexed { index, tab ->
                                            if (index > 0) Spacer(Modifier.width(8.dp))
                                            Text(tab, color = if (filter == tab) Color.Black else Color.White,
                                                fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                                modifier = Modifier.background(
                                                    if (filter == tab) accent else Color(0xFF302B18),
                                                    RoundedCornerShape(5.dp)
                                                ).clickable { filter = tab }.padding(horizontal = 16.dp, vertical = 9.dp))
                                        }
                                    }
                                    val modules = listOf(
                                        ModuleCardData("FPS", "◔", "HUD", fpsEnabled, "Live frame rate", onFpsChanged),
                                        ModuleCardData("CPS", "◉", "HUD", cpsEnabled, "Mouse clicks per second", onCpsChanged),
                                        ModuleCardData("Keystrokes", "⌨", "HUD", keysEnabled, "WASD and mouse inputs", onKeysChanged),
                                        ModuleCardData("FPS Boost", "⚡", "MECHANIC", boostEnabled, "Lower render load + sustained mode", onBoostChanged)
                                    ).filter { filter == "ALL" || it.group == filter }
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(3),
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        items(modules, key = { it.name }) { module -> ModuleTile(module) }
                                    }
                                }
                                "SETTINGS" -> {
                                    Text("SETTINGS", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
                                    Text("Configure Crescent Client's in-game interface.", color = muted, fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
                                    SettingInfoCard("HUD", "Choose which on-screen indicators appear while playing.")
                                    SettingInfoCard("Performance", "Manage FPS counter and FPS Boost from the Mods section.")
                                    SettingInfoCard("Controls", "Right Shift opens or closes this menu.")
                                }
                                "COSMETICS" -> {
                                    Text("COSMETICS", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
                                    Text("Customize the look of your Crescent Client overlay.", color = muted, fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
                                    SettingInfoCard("Crescent Gold", "Black panels with yellow highlights — current theme.")
                                    SettingInfoCard("HUD Style", "Lunar-inspired keystrokes and compact HUD indicators.")
                                    SettingInfoCard("Player Cosmetics", "Cosmetic integrations can be added here.")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ModuleCardData(val name:String,val icon:String,val group:String,val enabled:Boolean,val details:String,val toggle:(Boolean)->Unit)

@Composable private fun MenuCategory(label: String, icon: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.background(if (selected) Color(0xFF3D3200) else Color(0xFF242424), RoundedCornerShape(6.dp))
        .border(1.dp, if (selected) accent else Color(0xFF514A32), RoundedCornerShape(6.dp))
        .clickable(onClick = onClick).padding(horizontal = 11.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(icon, color = accent, fontSize = 16.sp)
        Spacer(Modifier.width(10.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable private fun SettingInfoCard(title: String, description: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 9.dp)
        .background(Color(0xFF242424), RoundedCornerShape(7.dp))
        .border(1.dp, Color(0xFF514A32), RoundedCornerShape(7.dp)).padding(13.dp)) {
        Text(title, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(description, color = muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable private fun ModuleTile(m: ModuleCardData) {
    Column(Modifier.fillMaxWidth().height(205.dp).background(Color(0xCC252525), RoundedCornerShape(10.dp))
        .border(1.dp, Color(0xFF555044), RoundedCornerShape(10.dp))) {
        Column(Modifier.weight(1f).fillMaxWidth().padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {
            Text(m.icon, color = accent, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text(m.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(m.details, color = muted, fontSize = 9.sp)
        }
        Box(Modifier.fillMaxWidth().height(42.dp).background(if (m.enabled) accent else Color(0xFF514A32))
            .clickable { m.toggle(!m.enabled) }, contentAlignment = Alignment.Center) {
            Text(if (m.enabled) "ENABLED" else "DISABLED",
                color = if (m.enabled) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable private fun HudKeyCap(key: String, pressedKeys: Set<String>) {
    val active = key in pressedKeys ||
        (key == "LSHIFT" && "SHIFT" in pressedKeys)
    Box(
        Modifier.width(if (key == "SPACE") 82.dp else if (key == "LSHIFT") 58.dp else if (key.length > 1) 48.dp else 34.dp)
            .height(30.dp)
            .background(if (active) accent else Color(0xFF292929), RoundedCornerShape(4.dp))
            .border(1.dp, if (active) accent else Color(0xFF5A5545), RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(key, color = if (active) Color.Black else Color.White,
            fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
