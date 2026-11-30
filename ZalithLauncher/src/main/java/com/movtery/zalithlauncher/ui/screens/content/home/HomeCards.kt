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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
            val shape = MaterialTheme.shapes.extraLarge
            val violet = MaterialTheme.colorScheme.primary
            val uriHandler = LocalUriHandler.current

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF21133D),
                                Color(0xFF171525),
                                Color(0xFF101116)
                            )
                        )
                    )
                    .border(1.dp, violet.copy(alpha = 0.48f), shape)
                    .padding(horizontal = 18.dp, vertical = 17.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        modifier = Modifier.size(62.dp),
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = "VRX Launcher logo",
                        tint = Color.Unspecified
                    )
                    Spacer(Modifier.width(13.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "VRX LAUNCHER 2",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFE9DDFF)
                        )
                        Text(
                            text = "MINECRAFT JAVA EDITION",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFB9A6E8)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = violet.copy(alpha = 0.18f),
                        contentColor = Color(0xFFD9C6FF)
                    ) {
                        Text(
                            text = "VRX",
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                androidx.compose.material3.HorizontalDivider(
                    color = violet.copy(alpha = 0.42f),
                    thickness = 1.dp
                )

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "YOUR WORLD. YOUR RULES.",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Build • Explore • Play",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB8B2C7)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { uriHandler.openUri("https://discord.gg/zFnTvZEu8e") }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painter = painterResource(R.drawable.ic_discord_vrx), contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Unspecified)
                            Spacer(Modifier.width(7.dp))
                            Text("Discord")
                        }
                    }
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = openGameDirectory
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painter = painterResource(R.drawable.ic_folder_filled), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text("Game Files")
                        }
                    }
                }
            }
        }
}
