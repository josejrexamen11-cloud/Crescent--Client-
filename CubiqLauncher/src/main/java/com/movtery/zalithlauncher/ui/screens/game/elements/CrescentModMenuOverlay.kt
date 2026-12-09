/*
 * Crescent Client in-game module overlay.
 * Licensed under the GNU General Public License v3.0.
 */
package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val CrescentYellow = Color(0xFFFFD600)
private val HudBackground = Color(0xD9161719)
private val KeyIdle = Color(0xD92B2D31)
private val KeyPressed = Color(0xFFFFD600)

@Composable
fun CrescentModMenuOverlay(
    menuOpen: Boolean,
    fpsEnabled: Boolean,
    cpsEnabled: Boolean,
    keystrokesEnabled: Boolean,
    fps: Int,
    cps: Int,
    pressedKeys: Set<String>,
    onMenuClose: () -> Unit,
    onFpsChanged: (Boolean) -> Unit,
    onCpsChanged: (Boolean) -> Unit,
    onKeystrokesChanged: (Boolean) -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        if (fpsEnabled) {
            HudChip("FPS", fps.toString(), Modifier.align(Alignment.TopStart).padding(12.dp))
        }
        if (cpsEnabled) {
            HudChip("CPS", cps.toString(), Modifier.align(Alignment.TopEnd).padding(12.dp))
        }
        if (keystrokesEnabled) {
            LunarKeystrokes(
                pressedKeys = pressedKeys,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
            )
        }

        if (menuOpen) {
            Box(
                Modifier.fillMaxSize().background(Color(0x88000000)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(0.88f)
                        .border(1.dp, CrescentYellow, RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xF0141517),
                    shadowElevation = 20.dp
                ) {
                    Row(Modifier.fillMaxSize()) {
                        Column(
                            Modifier.width(176.dp).fillMaxSize()
                                .background(Color(0xFF202124)).padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("CRESCENT", color = Color.White, fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleLarge)
                            Text("CLIENT", color = CrescentYellow, fontWeight = FontWeight.Bold)
                            Text("OPTIONS", color = CrescentYellow, fontWeight = FontWeight.Bold)
                            Text("HUD MODULES", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("FPS • CPS • KEYS", color = Color.LightGray,
                                style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.weight(1f))
                            Text("RIGHT SHIFT TOGGLE", color = Color.LightGray,
                                style = MaterialTheme.typography.labelSmall)
                        }
                        Column(
                            Modifier.weight(1f).fillMaxSize().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("CRESCENT", color = Color.White, fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.headlineSmall)
                            Text(" CLIENT", color = CrescentYellow, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.weight(1f))
                            Text(
                                "✕", color = Color.White, fontWeight = FontWeight.Bold,
                                modifier = Modifier.background(KeyIdle, RoundedCornerShape(5.dp))
                                    .clickable { onMenuClose() }.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                        Text("MODS  /  HUD", color = CrescentYellow, fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge)
                        ModuleSwitch("FPS Counter", "Live Minecraft frame rate", fpsEnabled, onFpsChanged)
                        ModuleSwitch("CPS Counter", "Left and right clicks per second", cpsEnabled, onCpsChanged)
                        ModuleSwitch("Keystrokes", "WASD, mouse buttons, Space and Shift", keystrokesEnabled, onKeystrokesChanged)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LunarKeystrokes(pressedKeys: Set<String>, modifier: Modifier = Modifier) {
    Column(
        modifier.background(Color(0x99101318), RoundedCornerShape(9.dp))
            .border(1.dp, Color(0x667A7D83), RoundedCornerShape(9.dp)).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        KeyRow(listOf("W"), pressedKeys)
        KeyRow(listOf("A", "S", "D"), pressedKeys)
        KeyRow(listOf("LMB", "RMB"), pressedKeys)
        KeyRow(listOf("SPACE", "LSHIFT"), pressedKeys)
    }
}

@Composable
private fun KeyRow(keys: List<String>, pressedKeys: Set<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        keys.forEach { key ->
            val active = key in pressedKeys || when (key) {
                "LMB" -> "MOUSE1" in pressedKeys
                "RMB" -> "MOUSE2" in pressedKeys
                "LSHIFT" -> "SHIFT" in pressedKeys
                else -> false
            }
            Box(
                Modifier.size(width = if (key == "SPACE") 82.dp else if (key == "LSHIFT") 58.dp else if (key.length > 1) 48.dp else 38.dp, height = 34.dp)
                    .background(if (active) KeyPressed else KeyIdle, RoundedCornerShape(5.dp))
                    .border(1.dp, if (active) CrescentYellow else Color(0xFF555960), RoundedCornerShape(5.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(key, color = if (active) Color.Black else Color.White,
                    fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun HudChip(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier.background(HudBackground, RoundedCornerShape(6.dp))
            .border(1.dp, CrescentYellow, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(label, color = CrescentYellow, fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ModuleSwitch(
    title: String,
    description: String,
    enabled: Boolean,
    onChanged: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.bodyLarge)
            Text(description, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = enabled, onCheckedChange = onChanged)
    }
}
