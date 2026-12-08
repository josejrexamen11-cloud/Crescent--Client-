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

private val accent = Color(0xFF43C879)
private val panel = Color(0xE8171A19)
private val muted = Color(0xFFB8C0BB)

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
                if (keysEnabled) Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    listOf("W","A","S","D","LMB","RMB","SPACE").forEach { key ->
                        Text(key, color = if (key in pressedKeys) Color.Black else Color.White,
                            fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.background(if (key in pressedKeys) accent else Color(0xFF353B37), RoundedCornerShape(4.dp)).padding(5.dp))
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
                            Column(Modifier.width(178.dp).fillMaxHeight()
                                .background(Color(0xAA0D100F), RoundedCornerShape(8.dp)).padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text("PROFILES", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                ProfileRow("♟  Testing", true)
                                ProfileRow("⚒  Main", false)
                                ProfileRow("⚔  Latest Version PvP", false)
                                ProfileRow("Ⅱ  Lower Version PvP", false)
                                Spacer(Modifier.weight(1f))
                                Text("SAVE AS NEW PROFILE", color = Color.White, fontSize = 9.sp,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, Color.Gray, RoundedCornerShape(5.dp))
                                        .clickable { }.padding(9.dp))
                                Text("EDIT HUD LAYOUT", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth().background(Color(0xFF397BC2), RoundedCornerShape(5.dp)).padding(9.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f).fillMaxHeight()) {
                                Row(Modifier.fillMaxWidth().padding(bottom = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    listOf("ALL","NEW","HUD","SERVER","MECHANIC").forEach { tab ->
                                        Text(tab, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                            modifier = Modifier.background(if (category == tab) Color(0xFF397BC2) else Color(0xFF35443A), RoundedCornerShape(5.dp))
                                                .clickable { category = tab }.padding(horizontal = 10.dp, vertical = 9.dp))
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text("⌕  search", color = muted, fontSize = 11.sp,
                                        modifier = Modifier.background(Color(0x553D4540), RoundedCornerShape(6.dp)).border(1.dp, Color.DarkGray, RoundedCornerShape(6.dp)).padding(9.dp))
                                }
                                val modules = listOf(
                                    ModuleCardData("FPS","◔","HUD",fpsEnabled,"Live frame rate",onFpsChanged),
                                    ModuleCardData("CPS","◉","HUD",cpsEnabled,"Mouse clicks per second",onCpsChanged),
                                    ModuleCardData("Keystrokes","⌨","HUD",keysEnabled,"WASD and mouse inputs",onKeysChanged),
                                    ModuleCardData("FPS Boost","⚡","MECHANIC",boostEnabled,"Lower render load + sustained mode",onBoostChanged)
                                ).filter { category == "ALL" || category == "NEW" || it.group == category }
                                LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    items(modules, key = { it.name }) { module ->
                                        ModuleTile(module, expandedOptions == module.name) {
                                            expandedOptions = if (expandedOptions == module.name) null else module.name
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
}

private data class ModuleCardData(val name:String,val icon:String,val group:String,val enabled:Boolean,val details:String,val toggle:(Boolean)->Unit)

@Composable private fun TopTab(label:String,selected:Boolean) {
    Text(label,color=if(selected) Color.White else muted,fontSize=11.sp,fontWeight=FontWeight.Bold,
        modifier=Modifier.background(if(selected) Color(0xFF303733) else Color.Transparent,RoundedCornerShape(6.dp))
            .border(1.dp,Color(0xFF39413B),RoundedCornerShape(6.dp)).padding(horizontal=13.dp,vertical=10.dp))
}
@Composable private fun ProfileRow(label:String,selected:Boolean) {
    Text(label,color=if(selected) Color.White else muted,fontSize=11.sp,
        modifier=Modifier.fillMaxWidth().background(if(selected) Color(0xFF333B36) else Color(0x44252A27),RoundedCornerShape(5.dp))
            .border(1.dp,Color(0xFF454D48),RoundedCornerShape(5.dp)).padding(9.dp))
}
@Composable private fun ModuleTile(m:ModuleCardData,options:Boolean,onOptions:()->Unit) {
    Column(Modifier.fillMaxWidth().height(205.dp).background(Color(0xCC252927),RoundedCornerShape(10.dp))
        .border(1.dp,Color(0xFF59615C),RoundedCornerShape(10.dp))) {
        Column(Modifier.weight(1f).fillMaxWidth().padding(7.dp),horizontalAlignment=Alignment.CenterHorizontally,
            verticalArrangement=Arrangement.Center) {
            Text(m.icon,color=Color.White,fontSize=34.sp,fontWeight=FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text(m.name,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Medium)
            if(options) Text(m.details,color=muted,fontSize=9.sp)
        }
        Row(Modifier.fillMaxWidth().height(42.dp).background(Color(0xFF343A36)),verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.weight(1f).fillMaxHeight().clickable(onClick=onOptions),contentAlignment=Alignment.Center) {
                Text("O P T I O N S",color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold)
            }
            Box(Modifier.width(42.dp).fillMaxHeight().border(1.dp,Color(0xFF59615C)).clickable(onClick=onOptions),
                contentAlignment=Alignment.Center) { Text("⚙",color=Color.White,fontSize=17.sp) }
        }
        Box(Modifier.fillMaxWidth().height(42.dp).background(if(m.enabled) Color(0xFF269B63) else Color(0xFFB52C4B))
            .clickable { m.toggle(!m.enabled) },contentAlignment=Alignment.Center) {
            Text(if(m.enabled) "E N A B L E D" else "D I S A B L E D",color=Color.White,fontSize=11.sp,fontWeight=FontWeight.Black)
        }
    }
}
