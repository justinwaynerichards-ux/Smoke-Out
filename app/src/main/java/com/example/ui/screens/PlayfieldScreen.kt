package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.engine.GameMode
import com.example.engine.HitPointPreview
import com.example.engine.MatchState
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffEngine
import com.example.model.DeckPile
import com.example.model.SeshCard
import com.example.model.SmokeOffCard
import com.example.model.SupplyKind
import com.example.ui.components.HotboxPlaymatBackdrop
import com.example.ui.components.ProgressiveHazeOverlay
import com.example.ui.components.SmokeOffTradingCard
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HoloGold
import com.example.ui.theme.VelvetCardSlate
import kotlin.math.abs

@Composable
fun PlayfieldScreen(
    state: MatchState,
    localPlayerSlot: PlayerSlot = PlayerSlot.PLAYER_1,
    turnSecondsRemaining: Int? = null,
    opponentDisconnectGraceSec: Int? = null,
    onConfirmPassHandoff: () -> Unit,
    onDrawCard: (DeckPile) -> Unit,
    onMulliganHand: () -> Unit,
    onPlayStashCard: (Int) -> Unit,
    onPlaySeshCard: (Int, String?, String?) -> Unit,
    onCycleSeshCard: (Int) -> Unit,
    onPackBowl: () -> Unit,
    onLoadFlowerOntoPaper: () -> Unit,
    onLoadBanger: () -> Unit,
    onIgniteTorch: () -> Unit,
    onTriggerEmergencySpark: (String?) -> Unit,
    onTakeJointHit: () -> Unit,
    onTakeDabHit: () -> Unit,
    onEndTurn: () -> Unit,
    onForfeitMatch: () -> Unit,
    onRecordOutcome: (MatchState) -> Unit,
    onExitMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onExitMatch() }

    var selectedHandIndex by remember { mutableStateOf<Int?>(null) }
    var inspectedFieldCard by remember { mutableStateOf<SmokeOffCard?>(null) }
    var inspectedHitPreview by remember { mutableStateOf<HitPointPreview?>(null) }
    var showOpponentDialog by remember { mutableStateOf(false) }
    var showLogDialog by remember { mutableStateOf(false) }
    var showUsedDialog by remember { mutableStateOf(false) }
    var showForfeitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isMatchOver) {
        if (state.isMatchOver) onRecordOutcome(state)
    }

    val activeBoard = state.activeBoard
    val opponentBoard = state.inactiveBoard
    val canHumanAct = !activeBoard.isAiBot && SmokeOffEngine.canAct(state)
    val needsHumanDraw = !activeBoard.isAiBot && !state.hasDrawnThisTurn && !state.awaitingPassHandoff && !state.isMatchOver
    val canHumanMulligan = !activeBoard.isAiBot && SmokeOffEngine.canMulligan(state)

    val displayedBoard = when (state.mode) {
        GameMode.AI_BOT -> state.player1
        GameMode.ONLINE_VS -> state.boardFor(localPlayerSlot)
        GameMode.PASS_AND_PLAY -> activeBoard
    }
    val displayedOpponent = when (state.mode) {
        GameMode.AI_BOT -> state.player2
        GameMode.ONLINE_VS -> state.boardFor(state.opponentOf(localPlayerSlot))
        GameMode.PASS_AND_PLAY -> opponentBoard
    }
    val isOpponentActing = state.activePlayer == displayedOpponent.slot
    val isMySeatTurn = state.mode == GameMode.PASS_AND_PLAY || state.activePlayer == displayedBoard.slot
    val canBottomAct = canHumanAct && isMySeatTurn
    val canBottomDraw = needsHumanDraw && isMySeatTurn
    val canBottomMulligan = canHumanMulligan && isMySeatTurn
    val canCycleSesh = canBottomAct && SmokeOffEngine.canCycleSeshCard(state)

    val canEmergencyBowl = canBottomAct && SmokeOffEngine.canEmergencySpark(state, "BOWL")
    val canEmergencyJoint = canBottomAct && SmokeOffEngine.canEmergencySpark(state, "JOINT")
    val canEmergencyDab = canBottomAct && SmokeOffEngine.canEmergencySpark(state, "DAB")

    val bowlPreview = remember(state, displayedBoard.slot, canEmergencyBowl) {
        if (displayedBoard.flowerPiece.isBowlReady) {
            SmokeOffEngine.previewHitBreakdown(state, displayedBoard.slot, "BOWL", useEmergencySpark = canEmergencyBowl)
        } else null
    }
    val jointPreview = remember(state, displayedBoard.slot, canEmergencyJoint) {
        if (displayedBoard.joint.flowerCard != null &&
            (displayedBoard.joint.isRolledReadyToLight || (displayedBoard.joint.isLit && !displayedBoard.joint.hitTakenThisTurn))
        ) {
            SmokeOffEngine.previewHitBreakdown(state, displayedBoard.slot, "JOINT", useEmergencySpark = canEmergencyJoint)
        } else null
    }
    val dabPreview = remember(state, displayedBoard.slot) {
        if (displayedBoard.dabZone.isHeatedReady) {
            SmokeOffEngine.previewHitBreakdown(state, displayedBoard.slot, "DAB")
        } else null
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val totalHeight = maxHeight
        val maxHandCardH = (totalHeight * 0.145f).coerceIn(76.dp, 114.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Top Scoreboard, Turn Timer & Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExitMatch,
                    modifier = Modifier.size(40.dp).testTag("exit_match_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Exit Match", tint = MaterialTheme.colorScheme.onSurface)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    ScorePill(
                        name = displayedBoard.displayName,
                        score = displayedBoard.score,
                        stashLeft = SmokeOffEngine.remainingStashCount(displayedBoard),
                        isActive = state.activePlayer == displayedBoard.slot
                    )
                    Surface(
                        color = VelvetCardSlate,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(1.1.dp, BrassRimGold.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)) {
                            Text("T${state.turnNumber}", fontSize = 9.5.sp, color = HoloGold, fontWeight = FontWeight.ExtraBold)
                            if (turnSecondsRemaining != null) {
                                val urgent = turnSecondsRemaining <= 10
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Icon(
                                        Icons.Filled.Timer,
                                        contentDescription = "Turn Timer",
                                        tint = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(9.dp)
                                    )
                                    Text(
                                        "${turnSecondsRemaining}s",
                                        fontSize = 8.sp,
                                        color = if (urgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.testTag("online_turn_timer")
                                    )
                                }
                            } else {
                                Text("${state.totalHitsTaken} Hits", fontSize = 7.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    ScorePill(
                        name = displayedOpponent.displayName,
                        score = displayedOpponent.score,
                        stashLeft = SmokeOffEngine.remainingStashCount(displayedOpponent),
                        isActive = state.activePlayer == displayedOpponent.slot
                    )
                }

                Row {
                    if (!state.isMatchOver) {
                        IconButton(onClick = { showForfeitDialog = true }, modifier = Modifier.size(36.dp).testTag("forfeit_match_button")) {
                            Icon(Icons.Filled.Flag, contentDescription = "Forfeit Match", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = { showOpponentDialog = true }, modifier = Modifier.size(36.dp).testTag("inspect_opponent_button")) {
                        Icon(Icons.Filled.Visibility, contentDescription = "Inspect Opponent Board", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { showLogDialog = true }, modifier = Modifier.size(36.dp).testTag("match_log_button")) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Match Log", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Status / Mandatory Draw Prompt Banner
            val bannerBg = if (canBottomDraw) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
            val bannerTextColor = if (canBottomDraw) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onPrimaryContainer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bannerBg)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (canBottomDraw) {
                        "MANDATORY DRAW: Tap STASH or SESH Deck on the playmat!"
                    } else {
                        state.statusBanner
                    },
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = bannerTextColor,
                    maxLines = 1
                )
            }

            if (opponentDisconnectGraceSec != null && !state.isMatchOver) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                        .testTag("opponent_disconnect_banner")
                ) {
                    Text(
                        text = "Opponent disconnected — Auto-Forfeit Win in ${opponentDisconnectGraceSec}s",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        maxLines = 1
                    )
                }
            }

            // Full-Screen Zero-Scroll Playmat Arena
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val arenaH = maxHeight
                val oppPropH = (arenaH * 0.100f).coerceIn(38.dp, 64.dp)
                val playerPropH = (arenaH * 0.125f).coerceIn(48.dp, 82.dp)
                val grinderSz = (arenaH * 0.102f).coerceIn(42.dp, 66.dp)
                val deckH = (arenaH * 0.094f).coerceIn(40.dp, 60.dp)
                val deckW = (deckH * 0.72f).coerceIn(28.dp, 46.dp)
                val actionBtnH = (arenaH * 0.080f).coerceIn(36.dp, 46.dp)
                val lightBowlAction = {
                    val idx = displayedBoard.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.LIGHTER }
                    if (idx >= 0) onPlaySeshCard(idx, "BOWL", null)
                }
                val lightJointAction = {
                    val idx = displayedBoard.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.LIGHTER }
                    if (idx >= 0) onPlaySeshCard(idx, "JOINT", null)
                }
                val heatDabAction = {
                    val idx = displayedBoard.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.TORCH }
                    if (idx >= 0) onPlaySeshCard(idx, null, null)
                }
                val refillTorchAction = {
                    val idx = displayedBoard.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.BUTANE }
                    if (idx >= 0) onPlaySeshCard(idx, null, null)
                }

                HotboxPlaymatBackdrop(
                    hotbox = state.hotbox,
                    topSlot = displayedOpponent.slot,
                    bottomSlot = displayedBoard.slot,
                    modifier = Modifier.matchParentSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationX = 6.5f; cameraDistance = 20f * density }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OpponentBoardSection(
                        opponent = displayedOpponent,
                        isOpponentTurn = isOpponentActing,
                        lastEvent = state.lastEvent,
                        onInspectCard = { inspectedFieldCard = it },
                        propHeight = oppPropH
                    )

                    HotboxZoneCard(
                        hotbox = state.hotbox,
                        activeSlot = state.activePlayer,
                        p1Name = state.player1.displayName,
                        p2Name = state.player2.displayName,
                        onInspectCard = { inspectedFieldCard = it }
                    )

                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        FlowerZoneColumn(
                            board = displayedBoard,
                            canAct = canBottomAct,
                            lastEvent = state.lastEvent,
                            bowlPreview = bowlPreview,
                            canEmergencyBowl = canEmergencyBowl,
                            onPackBowl = onPackBowl,
                            onLoadFlowerOntoPaper = onLoadFlowerOntoPaper,
                            onLightBowl = lightBowlAction,
                            onEmergencySparkBowl = { onTriggerEmergencySpark("BOWL") },
                            onInspectHitPreview = { inspectedHitPreview = it },
                            onInspectCard = { inspectedFieldCard = it },
                            propHeight = playerPropH,
                            grinderSize = grinderSz,
                            buttonHeight = actionBtnH,
                            modifier = Modifier.weight(1f)
                        )
                        CenterFieldColumn(
                            board = displayedBoard,
                            canAct = canBottomAct,
                            lastEvent = state.lastEvent,
                            jointPreview = jointPreview,
                            canEmergencyJoint = canEmergencyJoint,
                            onLoadFlowerOntoPaper = onLoadFlowerOntoPaper,
                            onLightJoint = lightJointAction,
                            onEmergencySparkJoint = { onTriggerEmergencySpark("JOINT") },
                            onTakeJointHit = onTakeJointHit,
                            onInspectHitPreview = { inspectedHitPreview = it },
                            onInspectCard = { inspectedFieldCard = it },
                            propHeight = playerPropH,
                            buttonHeight = actionBtnH,
                            modifier = Modifier.weight(1f)
                        )
                        DabAndDeckColumn(
                            board = displayedBoard,
                            canAct = canBottomAct,
                            needsDraw = canBottomDraw,
                            lastEvent = state.lastEvent,
                            dabPreview = dabPreview,
                            canEmergencyDab = canEmergencyDab,
                            onLoadBanger = onLoadBanger,
                            onIgniteTorch = onIgniteTorch,
                            onHeatDab = heatDabAction,
                            onEmergencySparkDab = { onTriggerEmergencySpark("DAB") },
                            onRefillTorch = refillTorchAction,
                            onTakeDabHit = onTakeDabHit,
                            onDrawStash = { onDrawCard(DeckPile.STASH) },
                            onDrawSesh = { onDrawCard(DeckPile.SESH) },
                            onInspectUsed = { showUsedDialog = true },
                            onInspectHitPreview = { inspectedHitPreview = it },
                            onInspectCard = { inspectedFieldCard = it },
                            propHeight = playerPropH,
                            deckCardW = deckW,
                            deckCardH = deckH,
                            buttonHeight = actionBtnH,
                            modifier = Modifier.weight(1.16f)
                        )
                    }
                }

                ProgressiveHazeOverlay(
                    totalHitsTaken = state.totalHitsTaken,
                    hotbox = state.hotbox,
                    modifier = Modifier.matchParentSize()
                )

                MatchAnimationsOverlay(
                    event = state.lastEvent,
                    mode = state.mode,
                    modifier = Modifier.matchParentSize()
                )
            }

            // Bottom Fanned Card Hand & Turn Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, HairlineBorder)
                    .padding(top = 4.dp, bottom = 5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${displayedBoard.displayName}'s Hand (${displayedBoard.hand.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (canBottomMulligan) {
                            OutlinedButton(
                                onClick = onMulliganHand,
                                modifier = Modifier.height(38.dp).testTag("mulligan_button"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(9.dp)
                            ) {
                                Icon(Icons.Filled.Casino, contentDescription = "Mulligan", modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Mulligan", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Button(
                            onClick = onEndTurn,
                            enabled = canBottomAct,
                            modifier = Modifier.height(38.dp).testTag("end_turn_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(9.dp)
                        ) {
                            Text(if (isMySeatTurn) "End Turn" else "Opp Turn", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                val hand = displayedBoard.hand
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    if (hand.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(maxHandCardH), contentAlignment = Alignment.Center) {
                            Text("Hand Empty", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        val count = hand.size
                        val overlapFactor = when {
                            count <= 4 -> 1.0f
                            count <= 6 -> 1.24f
                            else -> 1.48f
                        }
                        val cardW = ((maxWidth / count) * overlapFactor).coerceIn(54.dp, 88.dp)
                        val cardH = (cardW * 1.38f).coerceIn(74.dp, maxHandCardH)
                        val stepX = if (count == 1) 0.dp else ((maxWidth - cardW) / (count - 1)).coerceAtLeast(18.dp)
                        val totalSpan = cardW + stepX * (count - 1)
                        val startX = ((maxWidth - totalSpan) / 2f).coerceAtLeast(0.dp)
                        val midIdx = (count - 1) / 2f

                        Box(modifier = Modifier.fillMaxWidth().height(cardH + 16.dp)) {
                            hand.forEachIndexed { idx, card ->
                                val isCardSelected = selectedHandIndex == idx
                                val rel = idx - midIdx
                                val fanTilt = if (isCardSelected) 0f else (rel * 1.6f).coerceIn(-6f, 6f)
                                val arcDropY = if (isCardSelected) 0.dp else (abs(rel) * 1.8f + 7f).dp
                                val liftY by animateDpAsState(targetValue = arcDropY, animationSpec = spring(), label = "handLift")
                                val cardScale by animateFloatAsState(targetValue = if (isCardSelected) 1.08f else 1f, animationSpec = spring(), label = "handScale")
                                SmokeOffTradingCard(
                                    card = card,
                                    isSelected = isCardSelected,
                                    compact = true,
                                    modifier = Modifier
                                        .offset(x = startX + stepX * idx, y = liftY)
                                        .width(cardW)
                                        .height(cardH)
                                        .zIndex(if (isCardSelected) 60f else idx.toFloat())
                                        .rotate(fanTilt)
                                        .scale(cardScale)
                                        .clickable(enabled = !activeBoard.isAiBot && isMySeatTurn) { selectedHandIndex = idx }
                                        .testTag("hand_card_$idx")
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.awaitingPassHandoff && !state.isMatchOver) {
            PassHandoffOverlay(state = state, activeBoard = activeBoard, onConfirmPassHandoff = onConfirmPassHandoff)
        }
    }

    val activeHandIdx = selectedHandIndex
    if (activeHandIdx != null && activeHandIdx in displayedBoard.hand.indices) {
        val card = displayedBoard.hand[activeHandIdx]
        HandCardPlayDialog(
            card = card,
            board = displayedBoard,
            opponent = displayedOpponent,
            canAct = canBottomAct,
            needsDraw = canBottomDraw,
            canCycleSesh = canCycleSesh,
            onDismiss = { selectedHandIndex = null },
            onPlayStash = { selectedHandIndex = null; onPlayStashCard(activeHandIdx) },
            onPlaySesh = { lightTarget, breakTarget -> selectedHandIndex = null; onPlaySeshCard(activeHandIdx, lightTarget, breakTarget) },
            onCycleSesh = { selectedHandIndex = null; onCycleSeshCard(activeHandIdx) }
        )
    }

    inspectedFieldCard?.let { CardInspectDialog(card = it, onDismiss = { inspectedFieldCard = null }) }
    inspectedHitPreview?.let { HitBreakdownDialog(preview = it, onDismiss = { inspectedHitPreview = null }) }
    if (showForfeitDialog) {
        ForfeitConfirmDialog(
            onConfirm = { showForfeitDialog = false; onForfeitMatch() },
            onDismiss = { showForfeitDialog = false }
        )
    }
    if (showOpponentDialog) OpponentSummaryDialog(opponent = displayedOpponent, onDismiss = { showOpponentDialog = false })
    if (showLogDialog) MatchLogDialog(state = state, onDismiss = { showLogDialog = false })
    if (showUsedDialog) UsedPileDialog(board = displayedBoard, onDismiss = { showUsedDialog = false })
    if (state.isMatchOver) MatchOverDialog(state = state, localSlot = localPlayerSlot, onExitMatch = onExitMatch)
}
