package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SwipeRight
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.SmokeOffCard
import com.example.ui.components.BlacklightAmbientBackdrop
import com.example.ui.components.BoosterPackFoilWrapper
import com.example.ui.components.ComicStarburstBadge
import com.example.ui.components.FlippablePackCard
import com.example.ui.components.foilColors
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvVelvetSurface
import com.example.ui.viewmodel.PackPullSession
import kotlin.math.abs

@Composable
fun PackOpeningStage(
    session: PackPullSession,
    ownedCounts: Map<String, Int>,
    onCompleteAndCollect: () -> Unit,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isPackRipped by remember(session) { mutableStateOf(false) }
    var dragRatio by remember(session) { mutableFloatStateOf(0f) }
    var packWidthPx by remember { mutableFloatStateOf(300f) }
    val flippedIndices = remember(session) { mutableStateListOf<Int>() }

    val animatedRip by animateFloatAsState(
        targetValue = if (isPackRipped) 1f else dragRatio,
        label = "ripAnim"
    )
    val (_, foilPrimary, foilAccent) = session.sku.foilColors()
    val allFlipped = flippedIndices.size >= session.pulledCards.size

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        BlacklightAmbientBackdrop(
            accentPrimary = foilPrimary,
            accentSecondary = foilAccent
        )

        AnimatedContent(
            targetState = isPackRipped,
            label = "packStageSwap",
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) { ripped ->
            if (!ripped) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    ComicStarburstBadge(
                        text = session.sku.venue.title,
                        containerColor = foilAccent
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = UvVelvetSurface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.border(1.8.dp, foilAccent, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.SwipeRight, contentDescription = null, tint = foilAccent)
                            Text(
                                text = "SWIPE ACROSS TOP SEAL TO RIP PACK",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Box(
                        modifier = Modifier
                            .size(width = 250.dp, height = 340.dp)
                            .onSizeChanged { packWidthPx = it.width.toFloat().coerceAtLeast(160f) }
                            .pointerInput(session) {
                                var totalDrag = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { totalDrag = 0f },
                                    onDragEnd = {
                                        if (dragRatio >= 0.68f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            isPackRipped = true
                                        } else {
                                            dragRatio = 0f
                                        }
                                    },
                                    onDragCancel = { dragRatio = 0f },
                                    onHorizontalDrag = { _, dragAmount ->
                                        totalDrag += dragAmount
                                        val pct = (abs(totalDrag) / (packWidthPx * 0.62f)).coerceIn(0f, 1f)
                                        dragRatio = pct
                                        if (pct >= 0.72f && !isPackRipped) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            isPackRipped = true
                                        }
                                    }
                                )
                            }
                            .testTag("swipe_to_rip_pack")
                    ) {
                        BoosterPackFoilWrapper(
                            sku = session.sku,
                            ripProgress = animatedRip,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    LinearProgressIndicator(
                        progress = { animatedRip },
                        modifier = Modifier
                            .width(220.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .border(1.dp, ComicInkBlack, RoundedCornerShape(5.dp)),
                        color = foilAccent,
                        trackColor = UvVelvetSurface
                    )

                    Spacer(Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isPackRipped = true
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("quick_rip_fallback")
                    ) {
                        Text("Tear Seal")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = session.sku.title.uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = foilAccent,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (allFlipped) Icons.Filled.CheckCircle else Icons.Filled.TouchApp,
                                    contentDescription = null,
                                    tint = if (allFlipped) NeonLime else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (allFlipped) {
                                        "All ${session.pulledCards.size} cards revealed! Tap any card to inspect."
                                    } else {
                                        "Tap each card to flip (${flippedIndices.size}/${session.pulledCards.size})"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!allFlipped) {
                                OutlinedButton(
                                    onClick = {
                                        session.pulledCards.indices.forEach { idx ->
                                            if (idx !in flippedIndices) flippedIndices.add(idx)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("flip_all_button")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Flip All")
                                }
                            }
                            Button(
                                onClick = onCompleteAndCollect,
                                enabled = allFlipped,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(1.8.dp, ComicInkBlack, RoundedCornerShape(12.dp))
                                    .testTag("collect_pack_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonLime,
                                    contentColor = ComicInkBlack
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (allFlipped) "COLLECT & CLOSE" else "REVEAL ALL TO COLLECT",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    session.pulledCards.chunked(2).forEachIndexed { rowIdx, rowCards ->
                        item(key = "row_$rowIdx") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowCards.forEachIndexed { colIdx, card ->
                                    val absoluteIdx = rowIdx * 2 + colIdx
                                    val flipped = absoluteIdx in flippedIndices
                                    FlippablePackCard(
                                        card = card,
                                        isFlipped = flipped,
                                        isNew = card.id in session.newlyUnlockedIds,
                                        ownedCount = ownedCounts[card.id] ?: 1,
                                        onFlip = {
                                            if (absoluteIdx !in flippedIndices) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                flippedIndices.add(absoluteIdx)
                                            }
                                        },
                                        onInspect = { onInspectCard(card) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(228.dp)
                                    )
                                }
                                if (rowCards.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
