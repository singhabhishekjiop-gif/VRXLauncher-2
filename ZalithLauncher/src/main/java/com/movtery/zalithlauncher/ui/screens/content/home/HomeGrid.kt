/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.movtery.cardgrid.model.CardRect
import com.movtery.cardgrid.state.CardGridState
import com.movtery.cardgrid.state.CardSeed
import com.movtery.cardgrid.ui.CardGrid
import com.movtery.cardgrid.ui.CardGridAutoScroll
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardManager
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardSettingsHost
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardManager
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import kotlinx.coroutines.flow.distinctUntilChanged

/** 主页网格的卡片操作 */
private sealed interface HomeCardOperation {
    data object None : HomeCardOperation
    /** 打开服务器卡片的设置对话框 */
    data class ServerCardSettings(val cardId: String) : HomeCardOperation
}

/**
 * 主页网格：系统卡片列 + 卡片网格库容器，
 * 负责布局的播种、持久化、卡片记录同步与服务器卡片的可见性上报。
 */
@Composable
fun HomeGrid(
    state: CardGridState,
    isVisible: Boolean,
    openGameDirectory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    //长按调整工具栏触发的卡片操作
    var operation by remember { mutableStateOf<HomeCardOperation>(HomeCardOperation.None) }

    // 播种持久化的用户卡片布局
    LaunchedEffect(Unit) {
        val snapshot = HomeGridStore.load()
        state.seed(
            types = HomeCards.userCardTypes,
            seeds = snapshot?.cards?.map { entry ->
                CardSeed(
                    id = entry.id,
                    typeId = entry.type,
                    layout = CardRect(
                        id = entry.id,
                        x = entry.x,
                        y = entry.y,
                        width = entry.width,
                        height = entry.height
                    )
                )
            } ?: emptyList(),
            storedColumns = snapshot?.columns ?: 0
        )
    }

    // 布局结算后持久化
    LaunchedEffect(Unit) {
        state.onLayoutCommitted = {
            HomeGridStore.save(
                cards = state.cards,
                columns = state.geometry.columns
            )
        }
    }

    // 卡片移除回调：同步各卡片管理器的记录
    LaunchedEffect(Unit) {
        state.onCardRemoved = { cardId ->
            VersionCardManager.removeCard(cardId)
            ServerCardManager.removeCard(cardId)
        }
    }

    // 与版本卡片记录保持同步：记录存在而网格缺卡时补齐
    LaunchedEffect(Unit) {
        VersionCardManager.cards.collect { states ->
            states.forEach { cardState ->
                if (state.cards.none { it.id == cardState.record.cardId }) {
                    state.addCard(HomeCards.versionCardType(), cardState.record.cardId)
                }
            }
        }
    }

    // 与服务器卡片记录保持同步：记录存在而网格缺卡时补齐
    LaunchedEffect(Unit) {
        ServerCardManager.cards.collect { states ->
            states.forEach { cardState ->
                if (state.cards.none { it.id == cardState.record.cardId }) {
                    state.addCard(HomeCards.serverCardType(), cardState.record.cardId)
                }
            }
        }
    }

    // 服务器卡片可见性：可见 = 屏幕可见 ∧ App 前台 ∧ 卡片矩形与滚动视口相交，
    // 新进入可见集合的卡片会触发一次静默刷新（15s 冷却由管理器约束）
    val isVisibleState = rememberUpdatedState(isVisible)
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            resumed = event == Lifecycle.Event.ON_RESUME
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(state) {
        snapshotFlow {
            val top = state.viewportTopPx
            val bottom = top + state.viewportHeightPx
            if (!isVisibleState.value || !resumed || bottom <= 0f) {
                emptySet()
            } else {
                state.cards.mapNotNullTo(mutableSetOf()) { card ->
                    if (card.type.typeId != HomeCards.SERVER_CARD_TYPE_ID) return@mapNotNullTo null
                    val rect = state.rootRectOf(card)
                    if (rect.bottom >= top && rect.top <= bottom) card.id else null
                }
            }
        }.distinctUntilChanged().collect { ids ->
            ServerCardManager.onVisibleCardsChanged(ids)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(Color(0xFF10091D), Color(0xFF171027), Color(0xFF0B0B12))))
            .onGloballyPositioned { coordinates ->
                state.onViewportPositioned(
                    topPx = coordinates.positionInRoot().y,
                    heightPx = coordinates.size.height.toFloat()
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Night sky and soft violet horizon glow
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color(0xFF090B1B),
                    0.48f to Color(0xFF29204D),
                    0.78f to Color(0xFF17172D),
                    1f to Color(0xFF080A13)
                )
            )
            // Square Minecraft moon with a soft violet halo.
            drawCircle(Color(0xFF9C48FF).copy(alpha = 0.20f), h * 0.115f, Offset(w * 0.66f, h * 0.22f))
            drawRect(Color(0xFFBBA6FF).copy(alpha = 0.18f), Offset(w * 0.625f, h * 0.105f), androidx.compose.ui.geometry.Size(w * 0.105f, h * 0.19f))
            drawRect(Color(0xFFE9D9FF).copy(alpha = 0.90f), Offset(w * 0.638f, h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.078f, h * 0.15f))
            drawRect(Color(0xFFFFF7FF).copy(alpha = 0.35f), Offset(w * 0.647f, h * 0.13f), androidx.compose.ui.geometry.Size(w * 0.025f, h * 0.04f))

            // Tiny violet stars add depth to the night sky.
            for (i in 0..54) {
                val x = w * (((i * 37) % 97) / 97f)
                val y = h * (0.035f + ((i * 19) % 34) / 100f)
                val radius = if (i % 7 == 0) 2.2f else 1.1f
                drawCircle(
                    color = Color(0xFFD9C5FF).copy(alpha = if (i % 4 == 0) 0.82f else 0.42f),
                    radius = radius,
                    center = Offset(x, y)
                )
            }

            // Distant blocky mountain ridges
            val far = Path().apply {
                moveTo(0f, h * 0.48f)
                lineTo(w * 0.13f, h * 0.31f)
                lineTo(w * 0.23f, h * 0.43f)
                lineTo(w * 0.38f, h * 0.23f)
                lineTo(w * 0.51f, h * 0.43f)
                lineTo(w * 0.67f, h * 0.29f)
                lineTo(w * 0.82f, h * 0.44f)
                lineTo(w, h * 0.28f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(far, Color(0xFF252344))
            val near = Path().apply {
                moveTo(0f, h * 0.62f)
                lineTo(w * 0.16f, h * 0.49f)
                lineTo(w * 0.29f, h * 0.62f)
                lineTo(w * 0.46f, h * 0.45f)
                lineTo(w * 0.61f, h * 0.61f)
                lineTo(w * 0.78f, h * 0.46f)
                lineTo(w, h * 0.59f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(near, Color(0xFF11182A))

            // A distant block-built fortress on the horizon.
            val castle = Color(0xFF111020)
            drawRect(castle, Offset(w * 0.70f, h * 0.39f), androidx.compose.ui.geometry.Size(w * 0.17f, h * 0.22f))
            drawRect(castle, Offset(w * 0.675f, h * 0.34f), androidx.compose.ui.geometry.Size(w * 0.045f, h * 0.27f))
            drawRect(castle, Offset(w * 0.835f, h * 0.32f), androidx.compose.ui.geometry.Size(w * 0.045f, h * 0.29f))
            drawRect(castle, Offset(w * 0.735f, h * 0.30f), androidx.compose.ui.geometry.Size(w * 0.09f, h * 0.31f))
            for (i in 0..5) {
                val wx = w * (0.695f + i * 0.027f)
                drawRect(Color(0xFFB45BFF).copy(alpha = 0.82f), Offset(wx, h * (0.43f + (i % 2) * 0.055f)), androidx.compose.ui.geometry.Size(w * 0.008f, h * 0.022f))
            }
            drawRect(Color(0xFF9D4DFF).copy(alpha = 0.75f), Offset(w * 0.774f, h * 0.49f), androidx.compose.ui.geometry.Size(w * 0.018f, h * 0.07f))
            drawCircle(Color(0xFF9A45FF).copy(alpha = 0.16f), h * 0.09f, Offset(w * 0.78f, h * 0.52f))

            // Purple dragon silhouette flying above the fortress.
            val dragonBody = Color(0xFF090817)
            val dragon = Path().apply {
                moveTo(w * 0.79f, h * 0.31f)
                lineTo(w * 0.84f, h * 0.27f)
                lineTo(w * 0.91f, h * 0.29f)
                lineTo(w * 0.96f, h * 0.25f)
                lineTo(w * 0.99f, h * 0.28f)
                lineTo(w * 0.94f, h * 0.33f)
                lineTo(w * 0.88f, h * 0.34f)
                lineTo(w * 0.84f, h * 0.39f)
                lineTo(w * 0.80f, h * 0.37f)
                close()
            }
            drawPath(dragon, dragonBody)
            val wing = Path().apply {
                moveTo(w * 0.86f, h * 0.30f)
                lineTo(w * 0.83f, h * 0.17f)
                lineTo(w * 0.91f, h * 0.23f)
                lineTo(w * 0.96f, h * 0.18f)
                lineTo(w * 0.94f, h * 0.30f)
                lineTo(w * 0.90f, h * 0.33f)
                close()
            }
            drawPath(wing, Color(0xFF0A0819))
            val tail = Path().apply {
                moveTo(w * 0.80f, h * 0.35f)
                lineTo(w * 0.75f, h * 0.39f)
                lineTo(w * 0.72f, h * 0.37f)
                lineTo(w * 0.77f, h * 0.34f)
                close()
            }
            drawPath(tail, dragonBody)
            drawCircle(Color(0xFFE34BFF), h * 0.004f, Offset(w * 0.965f, h * 0.285f))
            drawCircle(Color(0xFFB34DFF).copy(alpha = 0.25f), h * 0.025f, Offset(w * 0.965f, h * 0.285f))

            // Forest silhouettes
            for (i in 0..11) {
                val x = w * (i / 11f)
                val base = h * (0.69f + (i % 3) * 0.035f)
                val treeHeight = h * (0.13f + (i % 4) * 0.025f)
                val tree = Path().apply {
                    moveTo(x, base - treeHeight)
                    lineTo(x - w * 0.035f, base - treeHeight * 0.42f)
                    lineTo(x - w * 0.018f, base - treeHeight * 0.42f)
                    lineTo(x - w * 0.045f, base)
                    lineTo(x + w * 0.045f, base)
                    lineTo(x + w * 0.018f, base - treeHeight * 0.42f)
                    lineTo(x + w * 0.035f, base - treeHeight * 0.42f)
                    close()
                }
                drawPath(tree, Color(0xFF080F19))
            }

            // Warm lantern-like lights in the valley
            listOf(
                Offset(w * 0.12f, h * 0.72f),
                Offset(w * 0.86f, h * 0.68f),
                Offset(w * 0.72f, h * 0.84f),
                Offset(w * 0.31f, h * 0.88f)
            ).forEach { point ->
                drawCircle(Color(0xFFFFA34D).copy(alpha = 0.16f), h * 0.035f, point)
                drawCircle(Color(0xFFFFB86B).copy(alpha = 0.8f), h * 0.006f, point)
            }

            // Waterfalls descending from the cliffs into the lake.
            for (i in 0..2) {
                val x = w * (0.49f + i * 0.205f)
                val top = h * (0.53f + (i % 2) * 0.045f)
                val width = w * 0.018f
                drawRect(Color(0xFF6C70FF).copy(alpha = 0.28f), Offset(x - width, top), androidx.compose.ui.geometry.Size(width * 2.8f, h * 0.24f))
                drawRect(Color(0xFFB7B5FF).copy(alpha = 0.48f), Offset(x, top), androidx.compose.ui.geometry.Size(width * 0.52f, h * 0.22f))
                drawRect(Color(0xFF7C55FF).copy(alpha = 0.25f), Offset(x + width, top + h * 0.025f), androidx.compose.ui.geometry.Size(width * 0.42f, h * 0.19f))
            }

            // Reflective lake and broken purple light trails.
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color(0xFF17152E),
                    0.18f to Color(0xFF34205E),
                    0.55f to Color(0xFF17112F),
                    1.0f to Color(0xFF090A18),
                    startY = h * 0.68f,
                    endY = h
                ),
                topLeft = Offset(0f, h * 0.68f),
                size = androidx.compose.ui.geometry.Size(w, h * 0.32f)
            )
            for (i in 0..34) {
                val x = w * (((i * 29) % 101) / 101f)
                val y = h * (0.72f + ((i * 17) % 26) / 100f)
                val lineWidth = w * (0.008f + (i % 4) * 0.003f)
                drawRect(
                    color = if (i % 3 == 0) Color(0xFFD45BFF).copy(alpha = 0.38f) else Color(0xFF8E64FF).copy(alpha = 0.22f),
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(lineWidth, h * 0.0035f)
                )
            }

            // Dark foreground fade keeps launcher cards readable
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color(0x33070A14),
                    0.5f to Color(0x55070A14),
                    1f to Color(0xDD070811)
                )
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val landscape = maxWidth > maxHeight
            val systemCards = HomeCards.systemCards(openGameDirectory)

            if (landscape) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 26.dp, end = 24.dp, top = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VrxLandscapeHeader(openGameDirectory)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.59f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            VrxUpdatePanel()
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.41f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color(0x99100920))
                                .border(
                                    width = 1.5.dp,
                                    brush = Brush.linearGradient(
                                        listOf(Color(0xFFB94CFF), Color(0xFF6C2AC1), Color(0xFF39205F))
                                    ),
                                    shape = RoundedCornerShape(26.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            CardGrid(
                                state = state,
                                containerColor = Color.Transparent,
                                contentColor = Color.White,
                                cardBackground = { base ->
                                    base
                                        .backgroundGlass(
                                            blur = LauncherSettings.backgroundBlur.state,
                                            color = Color(0xB50D071D),
                                            enabled = true
                                        )
                                        .border(
                                            width = 1.dp,
                                            brush = Brush.linearGradient(
                                                listOf(Color(0xFF9D43E8), Color(0xFF51218E))
                                            ),
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 0.dp, vertical = 1.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.61f)
                                .padding(vertical = 1.dp)
                        ) {
                            VrxLandscapeMusicBar()
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.39f)
                                .padding(vertical = 1.dp)
                        ) {
                            VrxLargePlayButton()
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (systemCards.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            systemCards.forEach { systemCard ->
                                key(systemCard.id) {
                                    Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                                        systemCard.content()
                                    }
                                }
                            }
                        }
                    }

                    CardGrid(
                        state = state,
                        containerColor = cardColor(),
                        contentColor = onCardColor(),
                        cardBackground = { base ->
                            base.backgroundGlass(
                                blur = LauncherSettings.backgroundBlur.state,
                                color = cardColor(),
                                enabled = true
                            )
                        }
                    )
                }
            }
        }

        CardGridAutoScroll(
            state = state,
            scrollState = scrollState
        )

        //调整态底部操作栏
        AnimatedVisibility(
            visible = state.isAdjusting,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 9.dp)
        ) {
            AdjustingBar(
                state = state,
                onShowSettings = {
                    operation = HomeCardOperation.ServerCardSettings(it)
                }
            )
        }
    }

    HomeCardOperation(
        operation = operation,
        onChange = { operation = it }
    )
}

@Composable
private fun HomeCardOperation(
    operation: HomeCardOperation,
    onChange: (HomeCardOperation) -> Unit
) {
    when (operation) {
        is HomeCardOperation.None -> {}
        is HomeCardOperation.ServerCardSettings -> {
            ServerCardSettingsHost(
                cardId = operation.cardId,
                onDismiss = { onChange(HomeCardOperation.None) }
            )
        }
    }
}

/**
 * 调整态底部操作栏
 */
@Composable
private fun AdjustingBar(
    state: CardGridState,
    onShowSettings: (String) -> Unit
) {
    val adjustingId = state.adjustingCardId
    val isServerCard = remember(state.cards, adjustingId) {
        state.cards.firstOrNull { it.id == adjustingId }?.type?.typeId == HomeCards.SERVER_CARD_TYPE_ID
    }

    Surface(
        modifier = Modifier
            .padding(all = 3.dp)
            .barGuard(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(all = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(visible = isServerCard && adjustingId != null) {
                IconButton(
                    modifier = Modifier.size(34.dp),
                    onClick = { adjustingId?.let(onShowSettings) }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings_filled),
                        contentDescription = stringResource(R.string.generic_setting)
                    )
                }
                Spacer(Modifier.width(2.dp))
            }

            IconButton(
                modifier = Modifier.size(34.dp),
                enabled = adjustingId != null,
                onClick = { adjustingId?.let(state::removeCard) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete_filled),
                    tint = MaterialTheme.colorScheme.error,
                    contentDescription = stringResource(R.string.generic_delete)
                )
            }

            Spacer(Modifier.width(2.dp))

            IconButton(
                modifier = Modifier.size(34.dp),
                onClick = { state.exitAdjusting() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = stringResource(R.string.generic_done)
                )
            }
        }
    }
}

/**
 * 消费落在自身范围内的全部指针事件
 */
private fun Modifier.barGuard(): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false).consume()
        while (true) {
            val event = awaitPointerEvent()
            event.changes.forEach { it.consume() }
            if (event.changes.none { it.pressed }) return@awaitEachGesture
        }
    }
}