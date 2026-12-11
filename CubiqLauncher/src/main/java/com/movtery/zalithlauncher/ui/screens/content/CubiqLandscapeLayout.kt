/*
 * Cubiq Launcher
 * Minecraft Java Edition Landscape PC Layout Replica
 * Strictly matching user design specifications (Cubiq Launcher Landscape UI Collage)
 */

package com.movtery.zalithlauncher.ui.screens.content

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
import com.movtery.zalithlauncher.ui.theme.MinecraftFontFamily
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.path.PathManager
import com.movtery.zalithlauncher.ui.components.MinecraftButton
import com.movtery.zalithlauncher.ui.components.MinecraftButtonStyle
import com.movtery.zalithlauncher.ui.components.SkinPreview3D
import com.movtery.zalithlauncher.game.account.wardrobe.SkinModelType
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.minecraft.InstallationDownloadManager
import com.movtery.zalithlauncher.ui.screens.content.minecraft.MinecraftInstallationsScreen
import com.movtery.zalithlauncher.ui.screens.content.minecraft.MinecraftModsScreen
import com.movtery.zalithlauncher.ui.screens.content.minecraft.MinecraftProfileScreen
import com.movtery.zalithlauncher.ui.screens.content.minecraft.MinecraftSkinsScreen
import com.movtery.zalithlauncher.ui.theme.MinecraftFontFamily
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.versioninfo.MinecraftOfficialContentManager
import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel
import java.io.File

private val CrescentTitleFontFamily = FontFamily(Font(R.font.minecraft_ten_title))

/**
 * Landscape Mode Layout strictly matching Image 2 collage:
 * - Left vertical sidebar: Avatar, Username, Status, Play, Installations, Skins, Patch Notes, News, Versions, Mods, Profile
 * - Top-right: FILES & MULTIPLAYER buttons
 * - Main content: Play screen hero banner + floating bottom dock, or the respective sub-screen
 */
@Composable
fun LandscapeLauncherLayout(
    account: Account?, accountsList: List<Account>, currentVersion: Version?,
    allVersions: List<Version>, isRefreshingVersions: Boolean, selectedBottomNav: Int,
    activeTab: Int, onSelectTab: (bottomNav: Int, tab: Int) -> Unit,
    handlePlayClick: () -> Unit, handlePlayVersion: (Version) -> Unit,
    backStackViewModel: ScreenBackStackViewModel, navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit, onOpenLink: (String) -> Unit, onOpenSettings: () -> Unit
) {
    var showVersionMenu by remember { mutableStateOf(false) }
    var showAccountMenu by remember { mutableStateOf(false) }
    val activeIndex = when {
        selectedBottomNav == 2 -> 3
        selectedBottomNav == 3 -> 4
        selectedBottomNav == 0 -> 5
        selectedBottomNav == 1 && activeTab == 0 -> 1
        selectedBottomNav == 1 && activeTab == 1 -> 2
        else -> 0
    }
    Row(Modifier.fillMaxSize().background(Color(0xFF070E1B))) {
        Column(
            Modifier.width(204.dp).fillMaxHeight()
                .background(Color(0xFF091326))
                .border(BorderStroke(1.dp, Color(0xFF1D3556)))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(top = 7.dp, bottom = 17.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("☾", color = Color(0xFF7DDCFF), fontSize = 43.sp, fontWeight = FontWeight.Light)
                Text("CRESCENT", color = Color(0xFF83D9FF), fontFamily = CrescentTitleFontFamily, fontSize = 17.sp, fontWeight = FontWeight.Black)
                Text("CLIENT", color = Color.White, fontFamily = CrescentTitleFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF203653)))
            Spacer(Modifier.height(14.dp))
            CrescentSidebarItem("⌂", "Home", activeIndex == 0) { onSelectTab(1, -1) }
            CrescentSidebarItem("◇", "Versions", activeIndex == 1) { onSelectTab(1, 0) }
            CrescentSidebarItem("⇩", "Download Hub", activeIndex == 3) { onSelectTab(2, -1) }
            CrescentSidebarItem("♛", "Skins & Cosmetics", activeIndex == 2) { onSelectTab(1, 1) }
            CrescentSidebarItem("⚙", "Settings", false, onOpenSettings)
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF203653)))
            Spacer(Modifier.height(10.dp))
            Box {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF101F37))
                        .clickable { showAccountMenu = true }
                        .padding(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (account != null) PlayerFace(account = account, avatarSize = 38.dp)
                    else Text("◧", color = Color.White, fontSize = 27.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(account?.username ?: "No account", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (account != null) "● Online" else "Not signed in", color = Color(0xFF80CFFF), fontSize = 9.sp)
                    }
                    Text("↗", color = Color(0xFFAFC7E5), fontSize = 17.sp)
                }
                DropdownMenu(expanded = showAccountMenu, onDismissRequest = { showAccountMenu = false }) {
                    accountsList.forEach { item ->
                        DropdownMenuItem(text = { Text(item.username) }, onClick = {
                            AccountsManager.setCurrentAccount(item)
                            showAccountMenu = false
                        })
                    }
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF080F1E))) {
            Row(
                Modifier.fillMaxWidth().height(38.dp)
                    .background(Color(0xFF0B1629))
                    .border(BorderStroke(1.dp, Color(0xFF1D3556)))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Crescent Client Launcher", color = Color(0xFFB8CBE3), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                Text("●", color = Color(0xFF78D7FF), fontSize = 10.sp)
                Spacer(Modifier.width(10.dp))
                Text("—   □   ×", color = Color(0xFF8EA4C0), fontSize = 14.sp)
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(14.dp)) {
                when (activeIndex) {
                    0 -> LandscapePlayScreen(currentVersion, allVersions, account, isRefreshingVersions, showVersionMenu, { showVersionMenu = it }, handlePlayClick, { onSelectTab(1, 0) }, onSelectTab)
                    1 -> MinecraftInstallationsScreen(currentVersion, backStackViewModel, navigateToVersions, onLaunchGame) { onSelectTab(1, -1) }
                    2 -> MinecraftSkinsScreen(account) { onSelectTab(1, -1) }
                    3 -> MinecraftModsScreen(currentVersion, backStackViewModel, navigateToVersions) { onSelectTab(1, -1) }
                    4 -> MinecraftProfileScreen(account, backStackViewModel) { onSelectTab(1, -1) }
                    else -> com.movtery.zalithlauncher.ui.screens.content.minecraft.MinecraftNewsScreen(onOpenLink = onOpenLink, onBackClick = { onSelectTab(1, -1) })
                }
            }
        }
    }
}

@Composable
private fun CrescentSidebarItem(icon: String, label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) Color(0xFF172A46) else Color.Transparent)
            .then(if (selected) Modifier.border(1.dp, Color(0xFF294D79), RoundedCornerShape(7.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, color = if (selected) Color(0xFF83D9FF) else Color(0xFFA8BBD4), fontSize = 19.sp)
        Spacer(Modifier.width(11.dp))
        Text(label, color = if (selected) Color.White else Color(0xFFB4C4D9), fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun LandscapePlayScreen(
    currentVersion: Version?, allVersions: List<Version>, account: Account?,
    isRefreshingVersions: Boolean, showVersionMenu: Boolean,
    onShowVersionMenuChange: (Boolean) -> Unit, onPlayClick: () -> Unit,
    onManageInstallations: () -> Unit, onSelectTab: (bottomNav: Int, tab: Int) -> Unit
) {
    val wardrobeRefresh by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val currentSkinFile = remember(account, wardrobeRefresh) { account?.getSkinFile()?.takeIf { it.exists() } }
    val currentCapeFile = remember(account, wardrobeRefresh) { account?.getCapeFile()?.takeIf { it.exists() } }
    val skinModel = account?.skinModelType ?: SkinModelType.NONE
    val latestReleaseVersion by MinecraftOfficialContentManager.latestReleaseVersion.collectAsStateWithLifecycle()
    val activeVer = currentVersion ?: allVersions.firstOrNull()
    val mcVer = activeVer?.getVersionInfo()?.minecraftVersion
    val versionName = if (activeVer != null) {
        if (mcVer != null) "${activeVer.getVersionName()} • $mcVer" else activeVer.getVersionName()
    } else latestReleaseVersion
    val runtime = remember { Runtime.getRuntime() }
    val usedRam = (runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L)
    val maxRam = runtime.maxMemory() / (1024L * 1024L)

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(13.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF172F50), Color(0xFF0A172A), Color(0xFF101D31))))
                .border(1.dp, Color(0xFF29496F), RoundedCornerShape(13.dp))
        ) {
            Row(Modifier.fillMaxSize().padding(start = 22.dp, top = 18.dp, end = 16.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1.12f).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                    Text("CRESCENT CLIENT", color = Color.White, fontFamily = CrescentTitleFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    Text("THE ULTIMATE PERFORMANCE & PVP CLIENT", color = Color(0xFF9ADFFF), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0x442D6BA5)).border(1.dp, Color(0xFF365F8D), RoundedCornerShape(5.dp)).padding(horizontal = 9.dp, vertical = 6.dp))
                    Spacer(Modifier.height(17.dp))
                    Text("Your next adventure starts here.", color = Color(0xFFB7C9E0), fontSize = 12.sp)
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            Row(
                                Modifier.fillMaxWidth().widthIn(min = 150.dp).height(43.dp)
                                    .clip(RoundedCornerShape(7.dp)).background(Color(0xFF101F37))
                                    .border(1.dp, Color(0xFF3B5F89), RoundedCornerShape(7.dp))
                                    .clickable { onShowVersionMenuChange(true) }.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⚙", color = Color(0xFF9ADFFF), fontSize = 16.sp)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("MINECRAFT VERSION", color = Color(0xFF8FA9C8), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    Text(versionName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("⌄", color = Color(0xFFBBD0E9), fontSize = 16.sp)
                            }
                            DropdownMenu(expanded = showVersionMenu, onDismissRequest = { onShowVersionMenuChange(false) }, modifier = Modifier.background(Color(0xFF12213A))) {
                                if (allVersions.isEmpty()) DropdownMenuItem(text = { Text("Install a Minecraft version") }, onClick = { onShowVersionMenuChange(false); onManageInstallations() })
                                else allVersions.forEach { ver ->
                                    DropdownMenuItem(text = { CommonVersionInfoLayout(ver, Modifier.fillMaxWidth(), iconSize = 22.dp) }, onClick = { VersionsManager.saveVersion(ver); onShowVersionMenuChange(false) })
                                }
                                DropdownMenuItem(text = { Text("+ Manage Installations") }, onClick = { onShowVersionMenuChange(false); onManageInstallations() })
                            }
                        }
                        Box(
                            Modifier.widthIn(min = 132.dp).height(43.dp).clip(RoundedCornerShape(7.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF367BD1), Color(0xFF174A91))))
                                .border(1.dp, Color(0xFF70B8FF), RoundedCornerShape(7.dp))
                                .clickable(enabled = !isRefreshingVersions, onClick = onPlayClick)
                                .padding(horizontal = 15.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isRefreshingVersions) "LOADING..." else "🚀  LAUNCH GAME  [▶]", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                Box(Modifier.weight(0.88f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    SkinPreview3D(
                        skinFile = currentSkinFile, capeFile = currentCapeFile,
                        skinUrl = if (currentSkinFile == null && account != null) "https://minotar.net/skin/${account.username}" else null,
                        modelType = skinModel, azimuth = -25, pitch = 5,
                        interactionEnabled = true, refreshKey = wardrobeRefresh,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Column(
                Modifier.align(Alignment.BottomEnd).padding(12.dp).widthIn(min = 160.dp, max = 205.dp)
                    .clip(RoundedCornerShape(9.dp)).background(Color(0xEE0B172A))
                    .border(1.dp, Color(0xFF35577F), RoundedCornerShape(9.dp)).padding(11.dp)
            ) {
                Text("QUICK SYSTEM STATUS", color = Color(0xFFD8E8FA), fontSize = 9.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Text("RAM IN USE", color = Color(0xFF8FA9C8), fontSize = 8.sp)
                Text("$usedRam MB / $maxRam MB", color = Color(0xFFD4E5F7), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(7.dp))
                Text(if (account != null) "● Account connected" else "○ Sign in to play", color = Color(0xFF8BD5FF), fontSize = 9.sp)
                Text(if (activeVer != null) "✓ Version ready" else "＋ Install a version", color = Color(0xFFB7CBE2), fontSize = 9.sp)
            }
        }
        Row(Modifier.fillMaxWidth().height(32.dp).padding(horizontal = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("CRESCENT CLIENT", color = Color(0xFF83D9FF), fontFamily = CrescentTitleFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("${allVersions.size} INSTALLED VERSION(S)", color = Color(0xFF8FA9C8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Top right action buttons: Rotation lock toggle, FILES & MULTIPLAYER
 */
@Composable
private fun LandscapeTopRightActions(
    onOpenFiles: () -> Unit,
    onOpenMultiplayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? android.app.Activity

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // FILES Button
        MinecraftButton(
            onClick = {
                com.movtery.zalithlauncher.ui.sound.MinecraftSoundHelper.playClickSound()
                onOpenFiles()
            },
            style = MinecraftButtonStyle.STONE,
            text = "FILES",
            fontSize = 11.sp,
            modifier = Modifier
                .height(32.dp)
                .widthIn(min = 64.dp)
        )

        // MULTIPLAYER Button
        MinecraftButton(
            onClick = {
                com.movtery.zalithlauncher.ui.sound.MinecraftSoundHelper.playClickSound()
                onOpenMultiplayer()
            },
            style = MinecraftButtonStyle.GREEN,
            text = "MULTIPLAYER",
            fontSize = 11.sp,
            modifier = Modifier
                .height(32.dp)
                .widthIn(min = 96.dp)
        )

        // Orientation Toggle Button (placed at far right edge)
        MinecraftButton(
            onClick = {
                com.movtery.zalithlauncher.ui.sound.MinecraftSoundHelper.playClickSound()
                val currentOrientation = activity?.resources?.configuration?.orientation
                if (currentOrientation == android.content.res.Configuration.ORIENTATION_PORTRAIT) {
                    activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    com.movtery.zalithlauncher.setting.AllSettings.launcherOrientationLock.save("landscape")
                } else {
                    activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    com.movtery.zalithlauncher.setting.AllSettings.launcherOrientationLock.save("portrait")
                }
            },
            style = MinecraftButtonStyle.STONE,
            modifier = Modifier
                .height(32.dp)
                .width(36.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_screen_rotation),
                contentDescription = "Rotate Screen",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Navigation button in the left sidebar with authentic pixel icons
 */
@Composable
private fun LandscapeNavButton(
    label: String,
    iconRes: Int,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val bgModifier = if (isActive) {
        Modifier
            .background(Color(0xFF173D70), RoundedCornerShape(6.dp))
            .border(BorderStroke(1.5.dp, Color(0xFF5C8CCB)), RoundedCornerShape(6.dp))
    } else {
        Modifier.background(Color.Transparent)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .then(bgModifier)
            .clickable {
                com.movtery.zalithlauncher.ui.sound.MinecraftSoundHelper.playClickSound()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(24.dp)
        )

        Text(
            text = label,
            color = if (isActive) Color.White else Color(0xFFB8CBE6),
            fontFamily = MinecraftFontFamily,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
        )
    }
}

/**
 * Compact horizontal navigation item used by the landscape bottom bar.
 */
@Composable
private fun LandscapeBottomNavButton(
    label: String,
    iconRes: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(shape)
            .background(if (isActive) Color(0xFF173D70) else Color.Transparent)
            .then(
                if (isActive) Modifier.border(
                    BorderStroke(1.dp, Color(0xFF5C8CCB)),
                    shape
                ) else Modifier
            )
            .clickable {
                com.movtery.zalithlauncher.ui.sound.MinecraftSoundHelper.playClickSound()
                onClick()
            }
            .padding(horizontal = 2.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = label,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isActive) Color.White else Color(0xFFB8CBE6),
            fontFamily = MinecraftFontFamily,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            fontSize = 9.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Startup Unofficial Fork Notice Modal Dialog (Requirement #11)
 */
@Composable
fun ForkWarningDialog(
    onDismiss: () -> Unit,
    onDontShowAgain: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF101F38))
                .border(BorderStroke(1.5.dp, Color(0xFF35547F)), RoundedCornerShape(4.dp))
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header with Warning Icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF173D70))
                            .border(BorderStroke(1.dp, Color(0xFF5C8CCB)), RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chat_info),
                            contentDescription = null,
                            tint = Color(0xFF5C8CCB),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "UNOFFICIAL FORK NOTICE",
                            color = Color.White,
                            fontFamily = MinecraftFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "GPLv3 Open Source Attribution",
                            color = Color(0xFFB8CBE6),
                            fontFamily = MinecraftFontFamily,
                            fontSize = 10.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFF29466D))
                )

                // Body content
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Cubiq Launcher is an independent, unofficial fork of Zalith Launcher 2, licensed under the GNU General Public License v3.0 (GPLv3).",
                        color = Color(0xFFE2E2E2),
                        fontFamily = MinecraftFontFamily,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF0B1728))
                            .border(BorderStroke(1.dp, Color(0xFF142746)), RoundedCornerShape(3.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "This launcher is NOT affiliated with, endorsed by, or supported by the original Zalith Launcher authors, Mojang Studios, or Microsoft Corporation.",
                            color = Color(0xFF9FC5FF),
                            fontFamily = MinecraftFontFamily,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp
                        )
                    }

                    Text(
                        text = "All modifications and source code comply with GPLv3. For support or bug reports, please use the official Cubiq Launcher community.",
                        color = Color(0xFF9FB7D6),
                        fontFamily = MinecraftFontFamily,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Balanced Side-by-Side Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MinecraftButton(
                        onClick = onDontShowAgain,
                        text = "DON'T SHOW AGAIN",
                        style = MinecraftButtonStyle.STONE,
                        fontSize = 10.5.sp,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                    )

                    MinecraftButton(
                        onClick = onDismiss,
                        text = "I UNDERSTOOD",
                        style = MinecraftButtonStyle.GREEN,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                    )
                }
            }
        }
    }
}
