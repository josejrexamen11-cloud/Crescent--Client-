/*
 * Cubiq Launcher
 * Minecraft Java Edition Landscape PC Layout Replica
 * Strictly matching user design specifications (Cubiq Launcher Landscape UI Collage)
 */

package com.movtery.zalithlauncher.ui.screens.content

import android.content.Context
import android.graphics.Typeface
import android.util.Base64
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar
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

/**
 * Landscape Mode Layout strictly matching Image 2 collage:
 * - Left vertical sidebar: Avatar, Username, Status, Play, Installations, Skins, Patch Notes, News, Versions, Mods, Profile
 * - Top-right: FILES & MULTIPLAYER buttons
 * - Main content: Play screen hero banner + floating bottom dock, or the respective sub-screen
 */
@Composable
fun LandscapeLauncherLayout(
    account: Account?,
    accountsList: List<Account>,
    currentVersion: Version?,
    allVersions: List<Version>,
    isRefreshingVersions: Boolean,
    selectedBottomNav: Int,
    activeTab: Int,
    onSelectTab: (bottomNav: Int, tab: Int) -> Unit,
    handlePlayClick: () -> Unit,
    handlePlayVersion: (Version) -> Unit,
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onOpenLink: (String) -> Unit
) {
    val context = LocalContext.current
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
    val openFiles = {
        com.movtery.zalithlauncher.filemanager.FileManagerLauncher.launch(
            context = context,
            rootPath = PathManager.DIR_FILES_EXTERNAL.absolutePath,
            currentPath = null,
            logsDir = PathManager.DIR_LAUNCHER_LOGS.absolutePath
        )
    }
    Row(Modifier.fillMaxSize().background(Color(0xFF070D18))) {
        Column(
            Modifier.width(72.dp).fillMaxHeight()
                .background(Color(0xFF23477F))
                .border(BorderStroke(1.dp, Color(0xFF426BA5))),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
                Text("⚡", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
            }
            RailIcon("▶", activeIndex == 0, "Play") { onSelectTab(1, -1) }
            RailIcon("▣", activeIndex == 4, "Profile") { onSelectTab(3, -1) }
            RailIcon("▦", activeIndex == 1 || activeIndex == 3, "Installations") { onSelectTab(1, 0) }
            RailIcon("☻", activeIndex == 2, "Skins") { onSelectTab(1, 1) }
            RailIcon("▤", activeIndex == 5, "News") { onSelectTab(0, -1) }
            Spacer(Modifier.weight(1f))
            RailIcon("⚙", false, "Settings") {
                Toast.makeText(context, "Settings are available from the main launcher menu.", Toast.LENGTH_SHORT).show()
            }
            Spacer(Modifier.height(8.dp))
        }

        Column(Modifier.weight(1f).fillMaxHeight()) {
            Row(
                Modifier.fillMaxWidth().height(62.dp)
                    .background(Color(0xFF0B1425))
                    .border(BorderStroke(1.dp, Color(0xFF263B5B)))
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CRESCENT CLIENT", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    Text("MINECRAFT JAVA EDITION", color = Color(0xFF91A7C7), fontSize = 9.sp)
                }
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xFF172A48))
                        .border(1.dp, Color(0xFF496A9B), RoundedCornerShape(5.dp))
                        .padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("▣  ${allVersions.size} INSTANCES", color = Color(0xFFDCE8F8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(9.dp))
                Box {
                    Row(
                        Modifier.clip(RoundedCornerShape(5.dp)).background(Color(0xFF172A48))
                            .border(1.dp, Color(0xFF496A9B), RoundedCornerShape(5.dp))
                            .clickable { showAccountMenu = true }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (account != null) PlayerFace(account = account, avatarSize = 27.dp)
                        else Text("◧", color = Color.White, fontSize = 22.sp)
                        Spacer(Modifier.width(9.dp))
                        Text(account?.username ?: "NO ACCOUNT", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("  ▾", color = Color(0xFFB7C8E0), fontSize = 12.sp)
                    }
                    DropdownMenu(expanded = showAccountMenu, onDismissRequest = { showAccountMenu = false }) {
                        accountsList.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.username) },
                                onClick = {
                                    AccountsManager.setCurrentAccount(item)
                                    showAccountMenu = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text("●", color = Color(0xFF91A7C7), fontSize = 19.sp)
                Spacer(Modifier.width(14.dp))
                Text("—   □   ✕", color = Color(0xFFB8C7DD), fontSize = 16.sp)
            }

            Row(Modifier.weight(1f).fillMaxWidth()) {
                Box(Modifier.weight(0.70f).fillMaxHeight().background(Color(0xFF07101F))) {
                    when (activeIndex) {
                        0 -> LandscapePlayScreen(
                            currentVersion, allVersions, account, isRefreshingVersions,
                            showVersionMenu, { showVersionMenu = it }, handlePlayClick,
                            { onSelectTab(1, 0) }, onSelectTab
                        )
                        1 -> MinecraftInstallationsScreen(currentVersion, backStackViewModel, navigateToVersions, onLaunchGame) {
                            onSelectTab(1, -1)
                        }
                        2 -> MinecraftSkinsScreen(account) { onSelectTab(1, -1) }
                        3 -> MinecraftModsScreen(currentVersion, backStackViewModel, navigateToVersions) {
                            onSelectTab(1, -1)
                        }
                        4 -> MinecraftProfileScreen(account, backStackViewModel) { onSelectTab(1, -1) }
                        else -> com.movtery.zalithlauncher.ui.screens.content.minecraft.MinecraftNewsScreen(
                            onOpenLink = onOpenLink,
                            onBackClick = { onSelectTab(1, -1) }
                        )
                    }
                }
                Column(
                    Modifier.weight(0.30f).fillMaxHeight()
                        .background(Color(0xFF07101D))
                        .border(BorderStroke(1.dp, Color(0xFF243B5D)))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("▤", color = Color(0xFFDCE8F8), fontSize = 18.sp)
                        Spacer(Modifier.width(9.dp))
                        Text("NEWS", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF263B5B)))
                    Spacer(Modifier.height(28.dp))
                    Text("▤", color = Color(0xFF617895), fontSize = 26.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                    Spacer(Modifier.height(14.dp))
                    Text("NO NEWS AVAILABLE AT THE MOMENT.", color = Color(0xFF9AAAC0), fontSize = 9.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
    }
}

@Composable
private fun RailIcon(label: String, selected: Boolean, description: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(5.dp)
    Box(
        Modifier.padding(horizontal = 9.dp).fillMaxWidth().height(48.dp)
            .clip(shape).background(if (selected) Color(0xFF315C9B) else Color.Transparent)
            .then(if (selected) Modifier.border(1.dp, Color(0xFF78A7EF), shape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) Color.White else Color(0xFFC0D0E6), fontSize = 23.sp)
    }
}

@Composable
private fun LandscapePlayScreen(
    currentVersion: Version?,
    allVersions: List<Version>,
    account: Account?,
    isRefreshingVersions: Boolean,
    showVersionMenu: Boolean,
    onShowVersionMenuChange: (Boolean) -> Unit,
    onPlayClick: () -> Unit,
    onManageInstallations: () -> Unit,
    onSelectTab: (bottomNav: Int, tab: Int) -> Unit
) {
    val wardrobeRefresh by AccountsManager.refreshWardrobe.collectAsStateWithLifecycle()
    val currentSkinFile = remember(account, wardrobeRefresh) { account?.getSkinFile()?.takeIf { it.exists() } }
    val currentCapeFile = remember(account, wardrobeRefresh) { account?.getCapeFile()?.takeIf { it.exists() } }
    val skinModel = account?.skinModelType ?: SkinModelType.NONE
    val latestReleaseVersion by MinecraftOfficialContentManager.latestReleaseVersion.collectAsStateWithLifecycle()
    val activeVer = currentVersion ?: allVersions.firstOrNull()
    val mcVer = activeVer?.getVersionInfo()?.minecraftVersion
    val versionName = if (activeVer != null) {
        if (mcVer != null) "${activeVer.getVersionName()} ($mcVer)" else activeVer.getVersionName()
    } else latestReleaseVersion

    Box(Modifier.fillMaxSize().background(Color(0xFF07101F))) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(0.18f))
            Text(account?.username?.uppercase() ?: "CRESCENT CLIENT",
                color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(3.dp))
            SkinPreview3D(
                skinFile = currentSkinFile,
                capeFile = currentCapeFile,
                skinUrl = if (currentSkinFile == null && account != null) "https://minotar.net/skin/${account.username}" else null,
                modelType = skinModel, azimuth = -25, pitch = 5,
                interactionEnabled = true, refreshKey = wardrobeRefresh,
                modifier = Modifier.weight(1f).fillMaxWidth(0.72f)
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(0.82f).height(58.dp).clip(RoundedCornerShape(5.dp))
                    .background(Color(0xFF1A2D4C))
                    .border(1.5.dp, Color(0xFF5579B0), RoundedCornerShape(5.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f).fillMaxHeight().clickable { onShowVersionMenuChange(true) }
                    .padding(horizontal = 18.dp), contentAlignment = Alignment.CenterStart) {
                    Column {
                        Text("LAUNCH VERSION", color = Color(0xFFB6C9E4), fontSize = 9.sp)
                        Text(versionName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Box(Modifier.width(54.dp).fillMaxHeight()
                    .border(BorderStroke(1.dp, Color(0xFF5579B0)))
                    .clickable { onShowVersionMenuChange(true) }, contentAlignment = Alignment.Center) {
                    Text("▾", color = Color.White, fontSize = 22.sp)
                }
            }
            DropdownMenu(expanded = showVersionMenu, onDismissRequest = { onShowVersionMenuChange(false) },
                modifier = Modifier.width(280.dp).background(Color(0xFF12213A))) {
                if (allVersions.isEmpty()) {
                    DropdownMenuItem(text = { Text("Install a Minecraft version") },
                        onClick = { onShowVersionMenuChange(false); onManageInstallations() })
                } else {
                    allVersions.forEach { ver ->
                        DropdownMenuItem(
                            text = { CommonVersionInfoLayout(Modifier.fillMaxWidth(), ver, iconSize = 22.dp) },
                            onClick = { VersionsManager.saveVersion(ver); onShowVersionMenuChange(false) }
                        )
                    }
                }
                DropdownMenuItem(text = { Text("+ Manage Installations") },
                    onClick = { onShowVersionMenuChange(false); onManageInstallations() })
            }
            Spacer(Modifier.height(7.dp))
            MinecraftButton(onClick = onPlayClick, style = MinecraftButtonStyle.GREEN,
                isLoading = isRefreshingVersions, text = "LAUNCH", fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth(0.82f).height(52.dp))
            Spacer(Modifier.weight(0.10f))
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
            .background(Color(0xFF3D3200), RoundedCornerShape(6.dp))
            .border(BorderStroke(1.5.dp, Color(0xFFFFD600)), RoundedCornerShape(6.dp))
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
            color = if (isActive) Color.White else Color(0xFFAAAAAA),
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
            .background(if (isActive) Color(0xFF3D3200) else Color.Transparent)
            .then(
                if (isActive) Modifier.border(
                    BorderStroke(1.dp, Color(0xFFFFD600)),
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
            color = if (isActive) Color.White else Color(0xFFAAAAAA),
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
                .background(Color(0xFF1E1E20))
                .border(BorderStroke(1.5.dp, Color(0xFF383838)), RoundedCornerShape(4.dp))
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
                            .background(Color(0xFF3D3200))
                            .border(BorderStroke(1.dp, Color(0xFFFFCC00)), RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chat_info),
                            contentDescription = null,
                            tint = Color(0xFFFFCC00),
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
                            color = Color(0xFFAAAAAA),
                            fontFamily = MinecraftFontFamily,
                            fontSize = 10.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFF333333))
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
                            .background(Color(0xFF161618))
                            .border(BorderStroke(1.dp, Color(0xFF2E2E32)), RoundedCornerShape(3.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "This launcher is NOT affiliated with, endorsed by, or supported by the original Zalith Launcher authors, Mojang Studios, or Microsoft Corporation.",
                            color = Color(0xFFFFAA00),
                            fontFamily = MinecraftFontFamily,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp
                        )
                    }

                    Text(
                        text = "All modifications and source code comply with GPLv3. For support or bug reports, please use the official Cubiq Launcher community.",
                        color = Color(0xFF888888),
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
