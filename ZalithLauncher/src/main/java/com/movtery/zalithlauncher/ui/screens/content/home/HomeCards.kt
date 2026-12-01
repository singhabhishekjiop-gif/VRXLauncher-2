/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.foundation.shape.CircleShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.account.getAccountTypeName
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardLauncher
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardVersionSettings
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.movtery.cardgrid.model.CardLimits
import com.movtery.cardgrid.model.CardType
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardContent
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardContent

/** System cards shown above the editable home grid. */
class SystemCard(val id: String, val content: @Composable () -> Unit)

val CardIconShape = RoundedCornerShape(percent = 28)

object HomeCards {
    const val VERSION_CARD_TYPE_ID = "version_card"
    const val SERVER_CARD_TYPE_ID = "server_card"

    private val versionCardType = CardType(
        typeId = VERSION_CARD_TYPE_ID,
        defaultSpan = IntOffset(10, 6),
        limits = CardLimits(minWidth = 10, minHeight = 4, maxHeight = 12),
        content = { cardId -> VersionCardContent(cardId) }
    )

    private val serverCardType = CardType(
        typeId = SERVER_CARD_TYPE_ID,
        defaultSpan = IntOffset(10, 6),
        limits = CardLimits(minWidth = 10, minHeight = 4, maxHeight = 12),
        content = { cardId -> ServerCardContent(cardId) }
    )

    fun versionCardType(): CardType = versionCardType
    fun serverCardType(): CardType = serverCardType
    val userCardTypes: List<CardType> = listOf(versionCardType, serverCardType)

    fun systemCards(openGameDirectory: () -> Unit): List<SystemCard> =
        listOf(vrxBrandCard(openGameDirectory))

    private fun vrxBrandCard(openGameDirectory: () -> Unit) =
        SystemCard(id = "system_vrx_brand") {
            val shape = RoundedCornerShape(20.dp)
            val uriHandler = LocalUriHandler.current
            val violet = Color(0xFFB12CFF)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xF01B1030),
                                Color(0xE90D0B1B),
                                Color(0xF0140A24)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(Color(0xFFE05BFF), Color(0xFF7625FF))
                        ),
                        shape
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier.size(44.dp),
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = "VRX Launcher logo",
                        tint = Color.Unspecified
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        "VRX LAUNCHER 2",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    TextButton(
                        onClick = { uriHandler.openUri("https://discord.gg/zFnTvZEu8e") }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_discord_vrx),
                            contentDescription = "Discord",
                            modifier = Modifier.size(20.dp),
                            tint = Color.Unspecified
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Discord", color = Color(0xFFE4C9FF))
                    }
                }

                androidx.compose.material3.HorizontalDivider(
                    color = violet.copy(alpha = 0.55f),
                    thickness = 1.dp
                )

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = openGameDirectory,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF7027B8),
                        contentColor = Color.White
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_folder_filled),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text("Open Game Directory")
                }

                VrxMusicControl()
            }
        }

}

@Composable
fun VrxPortraitHeader(openGameDirectory: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xF01D1035), Color(0xED100B22), Color(0xF01B0C2E))
                )
            )
            .border(1.dp, Color(0xFF9D43E8).copy(alpha = 0.8f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "VRX Launcher logo",
            tint = Color.Unspecified,
            modifier = Modifier.size(46.dp)
        )
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                "VRX LAUNCHER 2",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1
            )
            Text(
                "MINECRAFT JAVA EDITION",
                color = Color(0xFFC69BFF),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
        IconButton(onClick = { uriHandler.openUri("https://discord.gg/zFnTvZEu8e") }) {
            Icon(
                painter = painterResource(R.drawable.ic_discord_vrx),
                contentDescription = "Discord",
                tint = Color(0xFFEAD8FF),
                modifier = Modifier.size(23.dp)
            )
        }
        IconButton(onClick = openGameDirectory) {
            Icon(
                painter = painterResource(R.drawable.ic_folder_filled),
                contentDescription = "Open Game Directory",
                tint = Color(0xFFEAD8FF),
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
fun VrxPortraitQuickActions() {
    val items = listOf(
        Triple(R.drawable.img_minecraft, "MINECRAFT", true),
        Triple(R.drawable.ic_videogame_asset_outlined, "GAMEPAD", false),
        Triple(R.drawable.ic_group_filled, "PLAYERS", false)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (icon, label, selected) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            if (selected) listOf(Color(0xFF391465), Color(0xE9140B28))
                            else listOf(Color(0xD51A1230), Color(0xC90D0B1C))
                        )
                    )
                    .border(
                        1.dp,
                        if (selected) Color(0xFFD45BFF) else Color(0xFF7135A8),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = label,
                    tint = Color(0xFFF1E6FF),
                    modifier = Modifier.size(23.dp)
                )
                Text(
                    label,
                    color = Color(0xFFE8D8FF),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun VrxMusicControl() {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("vrx_music_preferences", Context.MODE_PRIVATE)
    }
    var musicEnabled by remember {
        mutableStateOf(preferences.getBoolean("music_enabled", true))
    }
    var trackIndex by remember { mutableIntStateOf(0) }
    var selectedTracks by remember {
        mutableStateOf(preferences.getStringSet("music_uris", emptySet())?.toList() ?: emptyList())
    }
    var playbackMessage by remember {
        mutableStateOf(if (selectedTracks.size >= 2) "Music ready" else "Select audio files")
    }

    val chooseSongs = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val audioUris = uris.take(2)
            audioUris.forEach { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some document providers do not offer persistable grants.
                }
            }
            selectedTracks = audioUris.map(Uri::toString)
            preferences.edit().putStringSet("music_uris", selectedTracks.toSet()).apply()
            trackIndex = 0
            playbackMessage = if (selectedTracks.size >= 2) {
                "Music ready"
            } else {
                "1 song selected"
            }
        }
    }

    DisposableEffect(musicEnabled, trackIndex, selectedTracks) {
        var player: MediaPlayer? = null
        if (musicEnabled && selectedTracks.isNotEmpty()) {
            val uri = Uri.parse(selectedTracks[trackIndex % selectedTracks.size])
            try {
                player = MediaPlayer().apply {
                    setDataSource(context, uri)
                    setOnPreparedListener { mediaPlayer ->
                        if (musicEnabled) mediaPlayer.start()
                    }
                    setOnCompletionListener {
                        trackIndex = (trackIndex + 1) % selectedTracks.size
                    }
                    setOnErrorListener { _, _, _ ->
                        playbackMessage = "Can't play this file — choose an MP3 audio file"
                        true
                    }
                    prepareAsync()
                }
            } catch (_: Exception) {
                player?.release()
                player = null
                playbackMessage = "Can't open selected audio — choose the files again"
            }
        }
        onDispose {
            player?.setOnCompletionListener(null)
            player?.setOnErrorListener(null)
            try {
                player?.release()
            } catch (_: Exception) {
                // Ignore release errors during screen changes.
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xCC251044), Color(0xCC11101F), Color(0xCC1B1230))
                )
            )
            .border(1.dp, Color(0xFF9B4DDF).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_music_note),
                contentDescription = "Music",
                tint = Color(0xFFD78AFF),
                modifier = Modifier.size(28.dp).padding(end = 5.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "MUSIC",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFFE9DDFF)
                )
                Text(
                    text = playbackMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB8B2C7),
                    maxLines = 1
                )
            }
            Text(
                text = if (musicEnabled) "ON" else "OFF",
                style = MaterialTheme.typography.labelMedium,
                color = if (musicEnabled) Color(0xFFB99AFF) else Color(0xFFAAA5B5)
            )
            Switch(
                checked = musicEnabled,
                onCheckedChange = { enabled ->
                    musicEnabled = enabled
                    preferences.edit().putBoolean("music_enabled", enabled).apply()
                }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                modifier = Modifier.weight(1f),
                enabled = selectedTracks.isNotEmpty(),
                onClick = {
                    if (selectedTracks.isNotEmpty()) {
                        trackIndex = (trackIndex - 1 + selectedTracks.size) % selectedTracks.size
                    }
                },
                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = Color(0xFFE7C5FF), disabledContentColor = Color(0xFF766A80))
            ) { Text("◀", maxLines = 1, style = MaterialTheme.typography.titleMedium) }
            TextButton(
                modifier = Modifier.weight(1f),
                onClick = {
                    musicEnabled = !musicEnabled
                    preferences.edit().putBoolean("music_enabled", musicEnabled).apply()
                }
            , colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = Color(0xFFFFD5FF))
            ) { Text(if (musicEnabled) "Ⅱ" else "▶", maxLines = 1, style = MaterialTheme.typography.titleMedium) }
            TextButton(
                modifier = Modifier.weight(1f),
                enabled = selectedTracks.isNotEmpty(),
                onClick = {
                    if (selectedTracks.isNotEmpty()) {
                        trackIndex = (trackIndex + 1) % selectedTracks.size
                    }
                }
            , colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = Color(0xFFE7C5FF), disabledContentColor = Color(0xFF766A80))
            ) { Text("▶▶", maxLines = 1, style = MaterialTheme.typography.titleMedium) }
            TextButton(
                modifier = Modifier.weight(1f),
                onClick = { chooseSongs.launch(arrayOf("audio/mpeg", "audio/*")) }
            , colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = Color(0xFFE7C5FF))
            ) { Text("＋", maxLines = 1, style = MaterialTheme.typography.titleMedium) }
        }
    }
}


/** Landscape home header matching the VRX reference layout. */
@Composable
fun VrxLandscapeHeader(openGameDirectory: () -> Unit) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val accountName = account?.username ?: "Add account"
    val accountType = account?.let { getAccountTypeName(it) } ?: "Local account"
    val uriHandler = LocalUriHandler.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            modifier = Modifier.size(54.dp),
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "VRX Launcher logo",
            tint = Color.Unspecified
        )
        Text("VRX", color = Color.White, style = MaterialTheme.typography.headlineLarge)
        Text("| LAUNCHER 2", color = Color(0xFFF1E8FF), style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.width(8.dp))
        listOf(
            Triple(R.drawable.img_minecraft, "Minecraft", true),
            Triple(R.drawable.ic_videogame_asset_outlined, "Gamepad", false),
            Triple(R.drawable.ic_group_filled, "Players", false)
        ).forEach { (icon, label, highlighted) ->
            Column(
                modifier = Modifier
                    .size(width = 62.dp, height = 54.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        Brush.verticalGradient(
                            if (highlighted) listOf(Color(0xFF32105D), Color(0xCC130A28))
                            else listOf(Color(0xB5100A24), Color(0x99100A24))
                        )
                    )
                    .border(
                        if (highlighted) 1.8.dp else 1.dp,
                        if (highlighted) Color(0xFFD44CFF) else Color(0xFF7927C8),
                        RoundedCornerShape(15.dp)
                    )
                    .padding(vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
            ) {
                Icon(painterResource(icon), contentDescription = label, tint = Color(0xFFF4E9FF), modifier = Modifier.size(23.dp))
                Text(label, color = Color(0xFFEDE1FF), style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xF51A0B31), Color(0xE80D081C))))
                .border(1.4.dp, Color(0xFF9A35EF), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF32105D), Color(0xFF12091F))))
                    .border(1.dp, Color(0xFFB43DFF), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_person_filled),
                    contentDescription = "Skin",
                    tint = Color(0xFFE7C4FF),
                    modifier = Modifier.size(29.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("SKIN", color = Color(0xFFD34CFF), style = MaterialTheme.typography.labelSmall)
                Text("USERNAME", color = Color(0xFFBDA8D6), style = MaterialTheme.typography.labelSmall)
                Text(accountName, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(accountType, color = Color(0xFFD34CFF), style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
        IconButton(onClick = { uriHandler.openUri("https://discord.gg/zFnTvZEu8e") }) {
            Icon(painterResource(R.drawable.ic_discord_vrx), contentDescription = "Discord", tint = Color(0xFFEAD8FF), modifier = Modifier.size(24.dp))
        }
        IconButton(onClick = openGameDirectory) {
            Icon(painterResource(R.drawable.ic_folder_filled), contentDescription = "Open Game Directory", tint = Color(0xFFEAD8FF), modifier = Modifier.size(24.dp))
        }

    }
}

/** Update panel based on the supplied VRX Launcher reference. */
@Composable
fun VrxUpdatePanel() {
    val version = VersionsManager.currentVersion.value
    val openVersionSettings = LocalHomeCardVersionSettings.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xEA10091F), Color(0xE60A0718))))
            .border(1.4.dp, Color(0xFF9E35FF), shape)
            .padding(horizontal = 20.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("📢", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(10.dp))
            Text(
                "VRX LAUNCHER UPDATE",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1
            )
            Spacer(Modifier.weight(1f))
        }
        Text(
            "Launcher updates and improvements for your Minecraft experience.",
            color = Color(0xFFF0E9FF),
            style = MaterialTheme.typography.bodyLarge
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(Color(0xFFD83DFF), Color(0xFF6E25C7), Color.Transparent))))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("★", color = Color(0xFFD34CFF), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(8.dp))
            Text("UPDATE", color = Color(0xFFD34CFF), style = MaterialTheme.typography.titleLarge)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            listOf(
                "Check the latest launcher version.",
                "Keep your game files and settings ready."
            ).forEach { item ->
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("◆", color = Color(0xFFD34CFF), style = MaterialTheme.typography.bodyMedium)
                    Text(item, color = Color(0xFFF0E9FF), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Button(
            onClick = { version?.let(openVersionSettings) },
            enabled = version != null,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF180B2C),
                contentColor = Color(0xFFE7B9FF),
                disabledContainerColor = Color(0xFF180B2C),
                disabledContentColor = Color(0xFF8F7B9F)
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD03DFF)),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text("⬡", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.width(12.dp))
            Text("Versions", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(20.dp))
            Text("›", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

/** Compact bottom music strip for landscape mode. */
@Composable
fun VrxLandscapeMusicBar() {
    VrxMusicControl()
}


/** Large reference-style launch control, wired to the currently selected version. */
@Composable
fun VrxLargePlayButton() {
    val version = VersionsManager.currentVersion.value
    val launch = LocalHomeCardLauncher.current
    val shape = RoundedCornerShape(24.dp)

    Button(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .border(
                width = 2.dp,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFFFFB7FF), Color(0xFFE04BFF), Color(0xFF8B35FF))
                ),
                shape = shape
            ),
        enabled = version != null,
        onClick = { version?.let(launch) },
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF6414B8),
            contentColor = Color.White,
            disabledContainerColor = Color(0xFF24152F),
            disabledContentColor = Color(0xFFAAA0B5)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 2.dp,
            disabledElevation = 0.dp
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 18.dp,
            vertical = 8.dp
        )
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                "▶  PLAY",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Text(
                if (version == null) "No version selected" else version.getVersionName(),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE8C7FF),
                maxLines = 1
            )
        }
        Text(
            "›",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFFFFD9FF)
        )
    }
}
