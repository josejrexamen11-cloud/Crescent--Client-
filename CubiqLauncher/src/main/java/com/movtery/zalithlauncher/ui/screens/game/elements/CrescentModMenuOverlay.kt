/*
 * Crescent Client in-game module overlay.
 * Licensed under the GNU General Public License v3.0.
 */
package com.movtery.zalithlauncher.ui.screens.game.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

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
    Box(modifier = Modifier.fillMaxSize()) {
        if (fpsEnabled) {
            HudChip(
                text = "FPS  $fps",
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
            )
        }

        if (cpsEnabled) {
            HudChip(
                text = "CPS  $cps",
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
            )
        }

        if (keystrokesEnabled) {
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                listOf("W", "A", "S", "D", "SPACE").forEach { key ->
                    val active = key in pressedKeys
                    Box(
                        modifier = Modifier
                            .background(
                                if (active) Color(0xFF3D9B55) else Color(0xCC17191D),
                                RoundedCornerShape(7.dp)
                            )
                            .border(1.dp, Color(0xFF777777), RoundedCornerShape(7.dp))
                            .padding(horizontal = if (key == "SPACE") 15.dp else 12.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        if (menuOpen) {
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(min = 270.dp, max = 340.dp)
                    .border(1.dp, Color(0xFF65D58A), RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xF0181B20),
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CRESCENT", color = Color(0xFF80E69C), style = MaterialTheme.typography.titleMedium)
                            Text("MOD MENU  •  RIGHT SHIFT", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(
                            text = "CLOSE",
                            color = Color(0xFF80E69C),
                            modifier = Modifier
                                .background(Color(0xFF26372C), RoundedCornerShape(7.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    ModuleSwitch("FPS Counter", "Shows the live game render rate", fpsEnabled, onFpsChanged)
                    ModuleSwitch("CPS Counter", "Counts screen and mouse clicks per second", cpsEnabled, onCpsChanged)
                    ModuleSwitch("Keystrokes", "Displays WASD and Space key presses", keystrokesEnabled, onKeystrokesChanged)
                    Text(
                        "Press RIGHT SHIFT to close this menu",
                        color = Color(0xFFB7B7B7),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun HudChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .background(Color(0xCC101216), RoundedCornerShape(7.dp))
            .border(1.dp, Color(0xFF65D58A), RoundedCornerShape(7.dp))
            .padding(horizontal = 11.dp, vertical = 7.dp),
        color = Color.White,
        style = MaterialTheme.typography.labelLarge
    )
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
