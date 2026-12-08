/*
 * Crescent Client HUD modules.
 * Copyright (C) 2026 Crescent Client contributors.
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.movtery.zalithlauncher.ui.activities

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
import androidx.compose.ui.unit.sp

@Composable
internal fun CrescentModMenu(
    menuOpen: Boolean,
    onClose: () -> Unit,
    fpsEnabled: Boolean,
    onFpsChanged: (Boolean) -> Unit,
    cpsEnabled: Boolean,
    onCpsChanged: (Boolean) -> Unit,
    keysEnabled: Boolean,
    onKeysChanged: (Boolean) -> Unit,
    boostEnabled: Boolean,
    onBoostChanged: (Boolean) -> Unit,
    fps: Int,
    cps: Int,
    pressedKeys: Set<String>
) {
    val accent = Color(0xFF63E66B)
    Box(Modifier.fillMaxSize()) {
        if (fpsEnabled || cpsEnabled || keysEnabled || boostEnabled) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .background(Color(0xCC101510), RoundedCornerShape(10.dp))
                    .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (fpsEnabled) Text("FPS  $fps", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (cpsEnabled) Text("CPS  $cps", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (boostEnabled) Text("FPS BOOST  ON", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                if (keysEnabled) {
                    Text("KEYSTROKES", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("W", "A", "S", "D", "LMB", "RMB", "SPACE").forEach { key ->
                            val active = key in pressedKeys
                            Text(
                                key,
                                color = if (active) Color.Black else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(if (active) accent else Color(0xFF303630), RoundedCornerShape(5.dp))
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        if (menuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = Color(0xFF151A16),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .width(340.dp)
                        .border(1.dp, accent, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("CRESCENT", color = accent, fontSize = 19.sp, fontWeight = FontWeight.Black)
                                Text("MOD MENU  •  RIGHT SHIFT", color = Color.LightGray, fontSize = 10.sp)
                            }
                            Text("✕", color = Color.White, fontSize = 20.sp, modifier = Modifier
                                .background(Color(0xFF303630), RoundedCornerShape(8.dp))
                                .clickable { onClose() }
                                .padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                        ModuleToggle("FPS Counter", "Displays the frame rate", fpsEnabled, onFpsChanged)
                        ModuleToggle("CPS Counter", "Counts mouse clicks per second", cpsEnabled, onCpsChanged)
                        ModuleToggle("Keystrokes", "Shows movement and mouse inputs", keysEnabled, onKeysChanged)
                        ModuleToggle("FPS Boost", "Lower render load + sustained performance mode", boostEnabled, onBoostChanged)
                        Text("FPS Boost lowers render resolution to 75% while enabled", color = Color.Gray, fontSize = 10.sp)
                        Text("Press RIGHT SHIFT to close this menu", color = Color.Gray, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleToggle(
    title: String,
    description: String,
    enabled: Boolean,
    onChanged: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(description, color = Color.LightGray, fontSize = 10.sp)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = enabled, onCheckedChange = onChanged)
    }
}
