/*
 * Crescent Client in-game module menu.
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.movtery.zalithlauncher.ui.activities

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val accent = Color(0xFFFFD600)
private val panel = Color(0xF0141414)
private val muted = Color(0xFFBDB7A0)

@Composable
internal fun CrescentModMenu(
    menuOpen: Boolean, onClose: () -> Unit,
    fpsEnabled: Boolean, onFpsChanged: (Boolean) -> Unit,
    cpsEnabled: Boolean, onCpsChanged: (Boolean) -> Unit,
    keysEnabled: Boolean, onKeysChanged: (Boolean) -> Unit,
    boostEnabled: Boolean, onBoostChanged: (Boolean) -> Unit,
    fps: Int, cps: Int, pressedKeys: Set<String>
) {
    var category by remember { mutableStateOf("ALL") }
    var expandedOptions by remember { mutableStateOf<String?>(null) }
    Box(Modifier.fillMaxSize()) {
        if (fpsEnabled || cpsEnabled || keysEnabled || boostEnabled) {
            Column(
                Modifier.align(Alignment.TopStart).padding(12.dp)
                    .background(Color(0xD9101411), RoundedCornerShape(8.dp))
                    .border(1.dp, accent, RoundedCornerShape(8.dp))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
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
                            Spacer(Modifier.width(24.dp))
                            TopTab("MODS", true); Spacer(Modifier.width(8.dp))
                            TopTab("SETTINGS", false); Spacer(Modifier.width(8.dp))
                            TopTab("WAYPOINTS", false)
                            Spacer(Modifier.weight(1f))
                            Text("✕", color = Color.White, fontSize = 20.sp,
                                modifier = Modifier.background(Color(0xFF414844), RoundedCornerShape(6.dp))
                                    .clickable { onClose() }.padding(horizontal = 11.dp, vertical = 5.dp))
                        }
                        Row(Modifier.fillMaxSize().padding(10.dp)) {
                            Column(Modifier.width(205.dp).fillMaxHeight()
                                .background(Color(0xAA0D0D0D), RoundedCornerShape(8.dp)).padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("OPTIONS", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                                Text("HUD MODULES", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                SideModuleOption("FPS Counter", fpsEnabled, onFpsChanged)
                                SideModuleOption("CPS Counter", cpsEnabled, onCpsChanged)
                                SideModuleOption("Keystrokes", keysEnabled, onKeysChanged)
                                SideModuleOption("FPS Boost", boostEnabled, onBoostChanged)
                                Spacer(Modifier.weight(1f))
                                Text("RIGHT SHIFT  •  MENU", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f).fillMaxHeight()) {
                                Row(Modifier.fillMaxWidth().padding(bottom = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    listOf("ALL","NEW","HUD","SERVER","MECHANIC").forEach { tab ->
                                        Text(tab, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                            modifier = Modifier.background(if (category == tab) Color(0xFF397BC2) else Color(0xFF302B18), RoundedCornerShape(5.dp))
                                                .clickable { category = tab }.padding(horizontal = 10.dp, vertical = 9.dp))
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text("⌕  search", color = muted, fontSize = 11.sp,
                                        modifier = Modifier.background(Color(0x553D4540), RoundedCornerShape(6.dp)).border(1.dp, Color.DarkGray, RoundedCornerShape(6.dp)).padding(9.dp))
                                }
                                val modules = listOf(
                                    ModuleCardData("FPS","◔","HUD",fpsEnabled,"Live frame rate"),
                                    ModuleCardData("CPS","◉","HUD",cpsEnabled,"Mouse clicks per second"),
                                    ModuleCardData("Keystrokes","⌨","HUD",keysEnabled,"WASD and mouse inputs"),
                                    ModuleCardData("FPS Boost","⚡","MECHANIC",boostEnabled,"Lower render load + sustained mode")
                                ).filter { category == "ALL" || category == "NEW" || it.group == category }
                                LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    items(modules, key = { it.name }) { module -> ModuleTile(module) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ModuleCardData(val name:String,val icon:String,val group:String,val enabled:Boolean,val details:String)

@Composable private fun TopTab(label:String,selected:Boolean) {
    Text(label,color=if(selected) Color.White else muted,fontSize=11.sp,fontWeight=FontWeight.Bold,
        modifier=Modifier.background(if(selected) Color(0xFF4A3D00) else Color.Transparent,RoundedCornerShape(6.dp))
            .border(1.dp,Color(0xFF625318),RoundedCornerShape(6.dp)).padding(horizontal=13.dp,vertical=10.dp))
}
@Composable private fun ProfileRow(label:String,selected:Boolean) {
    Text(label,color=if(selected) Color.White else muted,fontSize=11.sp,
        modifier=Modifier.fillMaxWidth().background(if(selected) Color(0xFF333B36) else Color(0x44252A27),RoundedCornerShape(5.dp))
            .border(1.dp,Color(0xFF454D48),RoundedCornerShape(5.dp)).padding(9.dp))
}
@Composable private fun SideModuleOption(label: String, enabled: Boolean, onChanged: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF242424), RoundedCornerShape(6.dp))
        .border(1.dp, Color(0xFF554A1A), RoundedCornerShape(6.dp)).clickable { onChanged(!enabled) }
        .padding(horizontal = 9.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text(if (enabled) "ON" else "OFF", color = if (enabled) accent else muted,
            fontSize = 10.sp, fontWeight = FontWeight.Black)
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
        Box(Modifier.fillMaxWidth().height(42.dp).background(if (m.enabled) accent else Color(0xFF514A32)),
            contentAlignment = Alignment.Center) {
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
