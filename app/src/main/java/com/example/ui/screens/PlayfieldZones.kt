package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.HitPointPreview
import com.example.engine.MatchEventVisual
import com.example.engine.PlayerBoardState
import com.example.model.SeshCard
import com.example.model.SmokeOffCard
import com.example.model.SupplyKind
import com.example.ui.components.AccessoryMiniModelIcon
import com.example.ui.components.DabSetupPropView
import com.example.ui.components.FlowerPiecePropView
import com.example.ui.components.GrinderPropView
import com.example.ui.components.JointRollingPropView
import com.example.ui.components.PhysicalCardDeckStack
import com.example.ui.components.PlaymatZoneSlot
import com.example.ui.components.UsedCardPileStack
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.ComicOrangeBurst
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.GrinderAccent
import com.example.ui.theme.MatFeltOverlay
import com.example.ui.theme.NeonLime
import com.example.ui.theme.VelvetCardSlate

@Composable
fun FlowerZoneColumn(
    board: PlayerBoardState,
    canAct: Boolean,
    lastEvent: MatchEventVisual?,
    bowlPreview: HitPointPreview?,
    canEmergencyBowl: Boolean,
    onPackBowl: () -> Unit,
    onLoadFlowerOntoPaper: () -> Unit,
    onLightBowl: () -> Unit,
    onEmergencySparkBowl: () -> Unit,
    onInspectHitPreview: (HitPointPreview) -> Unit,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier,
    propHeight: Dp = 64.dp,
    grinderSize: Dp = 54.dp,
    buttonHeight: Dp = 42.dp
) {
    val shatterFlowerNonce = if (lastEvent?.brokenActor == board.slot && lastEvent.brokenZoneKey == "FLOWER_PIECE") {
        lastEvent.nonce
    } else null
    val bumperNonce = if (lastEvent?.bumperBlockedActor == board.slot) lastEvent.nonce else null
    val hasLighter = board.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.LIGHTER }
    val canQuickPack = canAct && board.grinder.isReady && board.flowerPiece.pieceCard != null && board.flowerPiece.packedFlower == null
    val canQuickPaper = canAct && board.grinder.isReady && board.joint.isPaperReadyForFlower
    val canQuickLightBowl = canAct && board.flowerPiece.isBowlReady && hasLighter

    val grinderTapAction: (() -> Unit)? = when {
        canQuickPack && !canQuickPaper -> onPackBowl
        canQuickPaper && !canQuickPack -> onLoadFlowerOntoPaper
        canQuickPack -> onPackBowl
        else -> null
    }
    val bongTapAction: (() -> Unit)? = when {
        canQuickLightBowl -> onLightBowl
        canEmergencyBowl -> onEmergencySparkBowl
        canQuickPack -> onPackBowl
        else -> null
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        FeltZonePad(
            title = "FLOWER PIECE",
            accent = MaterialTheme.colorScheme.primary
        ) {
            FlowerPiecePropView(
                flowerPiece = board.flowerPiece,
                shatterNonce = shatterFlowerNonce,
                bumperBlockedNonce = bumperNonce,
                onInspectCard = onInspectCard,
                propHeight = propHeight,
                onReadyAction = bongTapAction,
                modifier = Modifier.fillMaxWidth()
            )
            if (bowlPreview != null) {
                HitPreviewBadge(
                    preview = bowlPreview,
                    onClick = { onInspectHitPreview(bowlPreview) },
                    testTag = "preview_hit_bowl"
                )
            }
            if (canQuickLightBowl) {
                BigTabletopActionButton(
                    label = "Light & Rip!",
                    onClick = onLightBowl,
                    buttonHeight = buttonHeight,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.testTag("light_bowl_quick_button")
                )
            } else if (canEmergencyBowl) {
                BigTabletopActionButton(
                    label = "Spark (+0)",
                    onClick = onEmergencySparkBowl,
                    buttonHeight = buttonHeight,
                    containerColor = ComicOrangeBurst,
                    contentColor = ComicInkBlack,
                    modifier = Modifier.testTag("emergency_spark_bowl")
                )
            }
        }

        FeltZonePad(
            title = "GRINDER",
            accent = GrinderAccent
        ) {
            GrinderPropView(
                grinder = board.grinder,
                onInspectCard = onInspectCard,
                propSize = grinderSize,
                onReadyAction = grinderTapAction,
                modifier = Modifier.fillMaxWidth()
            )
            if (canQuickPack) {
                BigTabletopActionButton(
                    label = "Pack Bowl",
                    onClick = onPackBowl,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("pack_bowl_button")
                )
            }
            if (canQuickPaper) {
                BigTabletopActionButton(
                    label = "Load Paper",
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    onClick = onLoadFlowerOntoPaper,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("load_paper_from_grinder_button")
                )
            }
        }
    }
}

@Composable
fun CenterFieldColumn(
    board: PlayerBoardState,
    canAct: Boolean,
    lastEvent: MatchEventVisual?,
    jointPreview: HitPointPreview?,
    canEmergencyJoint: Boolean,
    onLoadFlowerOntoPaper: () -> Unit,
    onLightJoint: () -> Unit,
    onEmergencySparkJoint: () -> Unit,
    onTakeJointHit: () -> Unit,
    onInspectHitPreview: (HitPointPreview) -> Unit,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier,
    propHeight: Dp = 64.dp,
    buttonHeight: Dp = 42.dp
) {
    val extinguishedNonce = if (lastEvent?.extinguishedActor == board.slot) lastEvent.nonce else null
    val windBlockedNonce = if (lastEvent?.windBlockedActor == board.slot) lastEvent.nonce else null
    val j = board.joint
    val hasLighter = board.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.LIGHTER }
    val canLoadPaper = canAct && j.isPaperReadyForFlower && board.grinder.isReady
    val canQuickLightJoint = canAct && j.isRolledReadyToLight && hasLighter
    val canTakeHit = canAct && j.isLit && !j.hitTakenThisTurn

    val trayTapAction: (() -> Unit)? = when {
        canTakeHit -> onTakeJointHit
        canQuickLightJoint -> onLightJoint
        canEmergencyJoint -> onEmergencySparkJoint
        canLoadPaper -> onLoadFlowerOntoPaper
        else -> null
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        FeltZonePad(
            title = "ROLLING TRAY",
            accent = MaterialTheme.colorScheme.secondary
        ) {
            JointRollingPropView(
                joint = j,
                extinguishedNonce = extinguishedNonce,
                windBlockedNonce = windBlockedNonce,
                onInspectCard = onInspectCard,
                propHeight = propHeight,
                onReadyAction = trayTapAction,
                modifier = Modifier.fillMaxWidth()
            )

            if (j.hasWindShield) {
                StatusTag("WIND SHIELDED", MaterialTheme.colorScheme.primary)
            }
            if (jointPreview != null) {
                HitPreviewBadge(
                    preview = jointPreview,
                    onClick = { onInspectHitPreview(jointPreview) },
                    testTag = "preview_hit_joint"
                )
            }
            if (canLoadPaper) {
                BigTabletopActionButton(
                    label = "Load Flower",
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    onClick = onLoadFlowerOntoPaper,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("load_paper_button")
                )
            }
            if (canQuickLightJoint) {
                BigTabletopActionButton(
                    label = "Light Joint!",
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    onClick = onLightJoint,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("light_joint_quick_button")
                )
            } else if (canEmergencyJoint) {
                BigTabletopActionButton(
                    label = "Spark (+0)",
                    containerColor = ComicOrangeBurst,
                    contentColor = ComicInkBlack,
                    onClick = onEmergencySparkJoint,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("emergency_spark_joint")
                )
            }
            if (j.isLit) {
                if (canTakeHit) {
                    BigTabletopActionButton(
                        label = "Take Hit!",
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        onClick = onTakeJointHit,
                        buttonHeight = buttonHeight,
                        modifier = Modifier.testTag("take_joint_hit_button")
                    )
                } else if (j.hitTakenThisTurn) {
                    StatusTag("Hit Claimed", MaterialTheme.colorScheme.primary)
                }
            }
        }

        FeltZonePad(
            title = "SHIELDS",
            accent = MaterialTheme.colorScheme.tertiary
        ) {
            if (board.equippedAccessories.isEmpty()) {
                Text(
                    text = "No Shields",
                    fontSize = 8.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    board.equippedAccessories.forEach { acc ->
                        Surface(
                            color = VelvetCardSlate.copy(alpha = 0.88f),
                            shadowElevation = 3.dp,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                AccessoryMiniModelIcon(kind = acc, modifier = Modifier.size(13.dp))
                                Text(
                                    text = acc.displayName,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DabAndDeckColumn(
    board: PlayerBoardState,
    canAct: Boolean,
    needsDraw: Boolean,
    lastEvent: MatchEventVisual?,
    dabPreview: HitPointPreview?,
    canEmergencyDab: Boolean,
    onLoadBanger: () -> Unit,
    onIgniteTorch: () -> Unit,
    onHeatDab: () -> Unit,
    onEmergencySparkDab: () -> Unit,
    onRefillTorch: () -> Unit,
    onTakeDabHit: () -> Unit,
    onDrawStash: () -> Unit,
    onDrawSesh: () -> Unit,
    onInspectUsed: () -> Unit,
    onInspectHitPreview: (HitPointPreview) -> Unit,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier,
    propHeight: Dp = 64.dp,
    deckCardW: Dp = 38.dp,
    deckCardH: Dp = 52.dp,
    buttonHeight: Dp = 42.dp
) {
    val shatterDabNonce = if (lastEvent?.brokenActor == board.slot &&
        (lastEvent.brokenZoneKey == "RIG_OR_NECTAR" || lastEvent.brokenZoneKey == "ATTACHMENT")
    ) lastEvent.nonce else null
    val bumperNonce = if (lastEvent?.bumperBlockedActor == board.slot) lastEvent.nonce else null

    val rig = board.dabZone.rigOrNectarCard
    val att = board.dabZone.attachmentCard
    val loaded = board.dabZone.bangerLoadedDab
    val toolDab = board.dabZone.dabToolStrain
    val hasTorchInHand = board.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.TORCH }
    val hasButaneInHand = board.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.BUTANE }

    val canLoadBanger = canAct &&
        toolDab != null &&
        att?.supplyKind == SupplyKind.BANGER &&
        loaded == null &&
        board.dabZone.heatTurnsRemaining == 0 &&
        !board.dabZone.isHeatedReady

    val canPieceReceiveHeat = rig?.supplyKind == SupplyKind.NECTAR_COLLECTOR ||
        (rig?.supplyKind == SupplyKind.RIG && att?.supplyKind == SupplyKind.BANGER && loaded != null) ||
        (rig?.supplyKind == SupplyKind.RIG && att?.supplyKind == SupplyKind.TERP_SLURPER)

    val canSparkEquippedTorch = canAct &&
        board.dabZone.isTorchReadyToIgnite &&
        board.dabZone.heatTurnsRemaining == 0 &&
        !board.dabZone.isHeatedReady &&
        canPieceReceiveHeat

    val canHeatWithHandTorch = canAct &&
        !canSparkEquippedTorch &&
        hasTorchInHand &&
        board.dabZone.heatTurnsRemaining == 0 &&
        !board.dabZone.isHeatedReady &&
        canPieceReceiveHeat

    val canQuickRefillTorch = canAct && hasButaneInHand && board.dabZone.canRefillWithButane

    val canDabNow = canAct && board.dabZone.isHeatedReady &&
        ((rig?.supplyKind == SupplyKind.NECTAR_COLLECTOR && toolDab != null) ||
            (att?.supplyKind == SupplyKind.BANGER && loaded != null) ||
            (att?.supplyKind == SupplyKind.TERP_SLURPER && toolDab != null))

    val dabTapAction: (() -> Unit)? = when {
        canDabNow -> onTakeDabHit
        canSparkEquippedTorch -> onIgniteTorch
        canHeatWithHandTorch -> onHeatDab
        canEmergencyDab -> onEmergencySparkDab
        canLoadBanger -> onLoadBanger
        canQuickRefillTorch -> onRefillTorch
        else -> null
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        FeltZonePad(
            title = "DAB STATION",
            accent = MaterialTheme.colorScheme.secondary
        ) {
            DabSetupPropView(
                dab = board.dabZone,
                shatterNonce = shatterDabNonce,
                bumperBlockedNonce = bumperNonce,
                onInspectCard = onInspectCard,
                propHeight = propHeight,
                onReadyAction = dabTapAction,
                modifier = Modifier.fillMaxWidth()
            )
            if (dabPreview != null) {
                HitPreviewBadge(
                    preview = dabPreview,
                    onClick = { onInspectHitPreview(dabPreview) },
                    testTag = "preview_hit_dab"
                )
            }
            if (canLoadBanger) {
                BigTabletopActionButton(
                    label = "Load Banger",
                    onClick = onLoadBanger,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("load_banger_button")
                )
            }
            if (canSparkEquippedTorch) {
                BigTabletopActionButton(
                    label = "Spark (${board.dabZone.torchUsesRemaining}/${board.dabZone.torchMaxUses})",
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = DarkGoldText,
                    onClick = onIgniteTorch,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("spark_torch_button")
                )
            } else if (canHeatWithHandTorch) {
                BigTabletopActionButton(
                    label = "Torch Heat",
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = DarkGoldText,
                    onClick = onHeatDab,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("heat_dab_quick_button")
                )
            } else if (canEmergencyDab) {
                BigTabletopActionButton(
                    label = "Spark Heat (+0)",
                    containerColor = ComicOrangeBurst,
                    contentColor = ComicInkBlack,
                    onClick = onEmergencySparkDab,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("emergency_spark_dab")
                )
            }
            if (canQuickRefillTorch && !canDabNow && !canSparkEquippedTorch) {
                BigTabletopActionButton(
                    label = "Refill (Butane)",
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = onRefillTorch,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("refill_torch_button")
                )
            }
            if (canDabNow) {
                BigTabletopActionButton(
                    label = "Take Dab!",
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    onClick = onTakeDabHit,
                    buttonHeight = buttonHeight,
                    modifier = Modifier.testTag("take_dab_button")
                )
            }
        }

        PlaymatZoneSlot(
            modifier = Modifier.fillMaxWidth(),
            accent = BrassRimGold,
            surfaceColor = MatFeltOverlay.copy(alpha = 0.42f),
            borderColor = BrassRimGold.copy(alpha = 0.35f),
            cornerRadius = 10.dp,
            contentPadding = 4.dp,
            dashedOutline = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                PhysicalCardDeckStack("STASH", board.stashDeck.size, MaterialTheme.colorScheme.primary, needsDraw && board.stashDeck.isNotEmpty(), onDrawStash, Modifier.testTag("draw_stash_button"), deckCardW, deckCardH)
                PhysicalCardDeckStack("SESH", board.seshDeck.size, MaterialTheme.colorScheme.secondary, needsDraw && board.seshDeck.isNotEmpty(), onDrawSesh, Modifier.testTag("draw_sesh_button"), deckCardW, deckCardH)
                UsedCardPileStack(board.usedPile, onInspectUsed, Modifier.testTag("used_pile_button"), deckCardW, deckCardH)
            }
        }
    }
}

@Composable
private fun HitPreviewBadge(
    preview: HitPointPreview,
    onClick: () -> Unit,
    testTag: String
) {
    val accent = if (preview.isEmergencySpark) ComicOrangeBurst else NeonLime
    Surface(
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.Info, contentDescription = "Hit Breakdown", tint = accent, modifier = Modifier.size(11.dp))
            Text(
                text = " +${preview.totalPoints} PTS",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ComicYellow,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FeltZonePad(title: String, accent: Color, content: @Composable () -> Unit) {
    PlaymatZoneSlot(
        modifier = Modifier.fillMaxWidth(),
        title = title,
        accent = accent,
        surfaceColor = MatFeltOverlay.copy(alpha = 0.38f),
        borderColor = accent.copy(alpha = 0.36f),
        cornerRadius = 10.dp,
        contentPadding = 5.dp,
        dashedOutline = true
    ) {
        content()
    }
}

@Composable
private fun StatusTag(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(5.dp),
        modifier = Modifier.border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
    ) {
        Text(text, fontSize = 8.sp, color = color, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun BigTabletopActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonHeight: Dp = 42.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(buttonHeight)
            .border(1.1.dp, BrassRimGold.copy(alpha = 0.55f), RoundedCornerShape(9.dp)),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        shape = RoundedCornerShape(9.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
