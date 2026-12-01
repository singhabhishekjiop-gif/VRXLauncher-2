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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
            val shape = RoundedCornerShape(22.dp)
            val uriHandler = LocalUriHandler.current
            val violet = Color(0xFFB12CFF)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xE916092C),
                                Color(0xE80A0A19),
                                Color(0xF510071E)
                            )
                        )
                    )
                    .border(1.5.dp, Brush.horizontalGradient(listOf(Color(0xFFE05BFF), Color(0xFF7625FF))), shape)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier.size(52.dp),
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = "VRX Launcher logo",
                        tint = Color.Unspecified
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("VRX LAUNCHER 2", style = MaterialTheme.typography.headlineSmall, color = Color.White)
                        Text("MINECRAFT JAVA EDITION", style = MaterialTheme.typography.labelMedium, color = Color(0xFFC9A7FF))
                    }
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFF54218B)) {
                        Text("VRX", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color.White)
                    }
                }

                androidx.compose.material3.HorizontalDivider(color = violet.copy(alpha = 0.65f), thickness = 1.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x99100920))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(painter = painterResource(R.drawable.ic_discord_vrx), contentDescription = null, tint = violet, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(9.dp))
                        Text("VRX Launcher 2", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Spacer(Modifier.weight(1f))
                        Text("UPDATE", style = MaterialTheme.typography.labelMedium, color = violet)
                    }
                    Text(
                        "Your World. Your Rules.",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        "Build • Explore • Play",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD0C5E4)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = { uriHandler.openUri("https://discord.gg/zFnTvZEu8e") },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7628C9), contentColor = Color.White)
                        ) {
                            Icon(painter = painterResource(R.drawable.ic_discord_vrx), contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Unspecified)
                            Spacer(Modifier.width(6.dp))
                            Text("Discord")
                        }
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = openGameDirectory,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28203D), contentColor = Color.White)
                        ) {
                            Icon(painter = painterResource(R.drawable.ic_folder_filled), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Game Files")
                        }
                    }
                }
                VrxMusicControl()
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
        mutableStateOf(if (selectedTracks.size >= 2) "Alfaaz • Barsaat ready" else "Select your Alfaaz & Barsaat audio files")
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
                "Alfaaz • Barsaat ready"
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xCC251044), Color(0xCC11101F), Color(0xCC1B1230))
                )
            )
            .border(1.dp, Color(0xFF9B4DDF).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_music_note),
            contentDescription = "Music",
            tint = Color(0xFFD78AFF),
            modifier = Modifier.size(30.dp).padding(end = 5.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "VRX MUSIC",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFFE9DDFF)
            )
            Text(
                text = playbackMessage,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFB8B2C7)
            )
            TextButton(
                onClick = { chooseSongs.launch(arrayOf("audio/mpeg", "audio/*")) }
            ) {
                Text("CHOOSE SONGS")
            }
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
}
