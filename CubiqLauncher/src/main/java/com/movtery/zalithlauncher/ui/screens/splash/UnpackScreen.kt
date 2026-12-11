/*
 * Crescent Client - setup and dependency unpack screen
 */
package com.movtery.zalithlauncher.ui.screens.splash

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.components.InstallableItem
import com.movtery.zalithlauncher.ui.base.BaseScreen
import com.movtery.zalithlauncher.ui.components.MinecraftBlockCard
import com.movtery.zalithlauncher.ui.components.MinecraftPixelDonutSpinner
import com.movtery.zalithlauncher.ui.screens.NormalNavKey
import com.movtery.zalithlauncher.ui.theme.MinecraftFontFamily
import com.movtery.zalithlauncher.viewmodel.SplashBackStackViewModel

private val SetupNavy = Color(0xFF081326)
private val SetupPanel = Color(0xFF111F38)
private val SetupBorder = Color(0xFF293F63)
private val SetupBlue = Color(0xFF2563EB)
private val SetupCyan = Color(0xFF62D5FF)

@Composable
fun UnpackScreen(
    items: List<InstallableItem>,
    screenViewModel: SplashBackStackViewModel,
    onAgreeClick: () -> Unit = {}
) {
    BaseScreen(
        screenKey = NormalNavKey.UnpackDeps,
        currentKey = screenViewModel.splashScreen.currentKey
    ) { _ ->
        var installing by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF070E1C), SetupNavy, Color(0xFF080F1E))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CRESCENT",
                        color = Color(0xFF38BDF8),
                        fontFamily = MinecraftFontFamily,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = " CLIENT",
                        color = Color.White,
                        fontFamily = MinecraftFontFamily,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                }
                Text(
                    text = "SETUP",
                    color = SetupCyan,
                    fontFamily = MinecraftFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(SetupPanel)
                        .border(1.dp, SetupBorder, RoundedCornerShape(18.dp))
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = if (installing) {
                            "Preparing Crescent Client: unpacking Java runtimes, LWJGL libraries, and native assets..."
                        } else {
                            "Crescent Client requires unpacking internal Java runtimes (Java 8, 17, 21), LWJGL libraries, and native assets to run Java Edition."
                        },
                        color = Color(0xFFD2DDED),
                        fontSize = 16.sp,
                        lineHeight = 23.sp
                    )
                }

                Spacer(Modifier.height(18.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items) { item ->
                        MinecraftTaskItem(item = item)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2563EB), Color(0xFF1D4ED8), Color(0xFF2563EB))
                            )
                        )
                        .border(1.dp, Color(0xFF4B8BFF), RoundedCornerShape(17.dp))
                        .clickable(enabled = !installing) {
                            installing = true
                            onAgreeClick()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (installing) "PREPARING..." else "INSTALL & PLAY",
                        color = Color.White,
                        fontFamily = MinecraftFontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun MinecraftTaskItem(
    item: InstallableItem,
    modifier: Modifier = Modifier
) {
    val state by item.state.collectAsStateWithLifecycle()
    val message by item.task.taskMessage.collectAsStateWithLifecycle()

    val borderColor = when (state) {
        InstallableItem.State.FINISHED -> Color(0xFF2878C8)
        InstallableItem.State.RUNNING -> SetupCyan
        else -> SetupBorder
    }

    val itemNameLower = item.name.lowercase()
    val iconRes = when {
        itemNameLower.contains("internal") || itemNameLower.contains("java") || itemNameLower.contains("jre") -> R.drawable.ic_java
        itemNameLower.contains("authlib") -> R.drawable.ic_shield_auth
        itemNameLower.contains("cacio") -> R.drawable.ic_display_gui
        itemNameLower.contains("jna") || itemNameLower.contains("native") -> R.drawable.ic_chip_native
        else -> R.drawable.img_minecraft
    }

    MinecraftBlockCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = SetupPanel,
        borderColor = borderColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = item.name,
                modifier = Modifier.size(42.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.width(16.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .animateContentSize()
            ) {
                Text(
                    text = item.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                item.summary?.let {
                    Text(
                        text = it,
                        color = Color(0xFF9EACC2),
                        fontSize = 13.sp,
                        maxLines = 2
                    )
                }
                if (state == InstallableItem.State.RUNNING) {
                    message?.let { taskMsg ->
                        Text(
                            text = taskMsg,
                            color = SetupCyan,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = SetupCyan,
                        trackColor = Color(0xFF263B5C)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            when (state) {
                InstallableItem.State.NOT_STARTED -> Icon(
                    painter = painterResource(R.drawable.ic_folder_zip_outlined),
                    contentDescription = null,
                    tint = Color(0xFF9AAAC0),
                    modifier = Modifier.size(25.dp)
                )
                InstallableItem.State.PENDING -> Icon(
                    painter = painterResource(R.drawable.ic_update),
                    contentDescription = null,
                    tint = SetupCyan,
                    modifier = Modifier.size(25.dp)
                )
                InstallableItem.State.RUNNING -> MinecraftPixelDonutSpinner(
                    size = 25.dp,
                    baseColor = SetupCyan
                )
                InstallableItem.State.FINISHED -> Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = SetupCyan,
                    modifier = Modifier.size(27.dp)
                )
                else -> Unit
            }
        }
    }
}
