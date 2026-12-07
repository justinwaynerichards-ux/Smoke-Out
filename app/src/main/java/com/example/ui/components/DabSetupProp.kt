package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.DabZoneState
import com.example.model.SmokeOffCard
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.HoloGold
import com.example.ui.theme.SeshRare

/**
 * Field Dab Station rendering every Rig, Nectar Collector, Quartz Banger, Terp Slurper, and
 * Butane Torch as its own 3D isometric model directly on the playmat, alongside 2D-with-depth
 * concentrate parchment when wax/rosin is staged.
 */
@Composable
fun DabSetupPropView(
    dab: DabZoneState,
    shatterNonce: Long?,
    bumperBlockedNonce: Long? = null,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier,
    propHeight: Dp = 88.dp,
    onReadyAction: (() -> Unit)? = null
) {
    val inspectCard = dab.attachmentCard
        ?: dab.rigOrNectarCard
        ?: dab.activeTorchCard
        ?: dab.dabToolStrain
        ?: dab.bangerLoadedDab
    val isHeating = dab.heatTurnsRemaining > 0
    val isHot = dab.isHeatedReady

    val transition = rememberInfiniteTransition(label = "dabAnim")
    val heatPulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 440, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heatAlpha"
    )
    val bubblePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rigBubble"
    )

    Column(
        modifier = modifier.then(
            when {
                onReadyAction != null -> Modifier.clickable(onClick = onReadyAction)
                inspectCard != null -> Modifier.clickable { onInspectCard(inspectCard) }
                else -> Modifier
            }
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(propHeight),
            contentAlignment = Alignment.Center
        ) {
            val rig = dab.rigOrNectarCard
            val att = dab.attachmentCard
            val torch = dab.activeTorchCard
            val dabVisual = dab.bangerLoadedDab ?: dab.dabToolStrain

            if (rig == null && att == null && torch == null && dabVisual == null) {
                Text(
                    text = "Play Rig / Torch / Dab",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalMist.copy(alpha = 0.78f)
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIsometricDabStation(
                        rigCard = rig,
                        attachmentCard = att,
                        dabCard = dabVisual,
                        bangerLoadedDab = dab.bangerLoadedDab,
                        torchCard = torch,
                        torchUsesRemaining = dab.torchUsesRemaining,
                        torchMaxUses = dab.torchMaxUses.coerceAtLeast(1),
                        isRefillingTorch = dab.torchRefillTurnsRemaining > 0,
                        isHeating = isHeating,
                        isHeatedReady = isHot,
                        heatPulse = heatPulse,
                        bubblePhase = bubblePhase
                    )
                }
            }

            GlassShatterOverlay(
                shatterNonce = shatterNonce,
                modifier = Modifier.fillMaxSize()
            )
            BumperBlockOverlay(
                bumperBlockedNonce = bumperBlockedNonce,
                modifier = Modifier.fillMaxSize()
            )
        }

        val statusText = when {
            dab.torchRefillTurnsRemaining > 0 -> "REFILLING (${dab.torchRefillTurnsRemaining}t)"
            dab.torchNeedsRefill -> "TORCH EMPTY • Play Butane"
            isHot -> "HOT READY! Take Dab"
            isHeating && dab.activeTorchCard != null ->
                "HEATING (${dab.heatTurnsRemaining}t) • ${dab.torchUsesRemaining}/${dab.torchMaxUses}"
            isHeating -> "HEATING (${dab.heatTurnsRemaining}t)"
            dab.bangerLoadedDab != null -> "Banger Loaded • Heat!"
            dab.dabToolStrain != null -> "Tool: ${dab.dabToolStrain.name}"
            dab.rigOrNectarCard != null && dab.activeTorchCard != null ->
                "${dab.rigOrNectarCard.name} • ${dab.torchUsesRemaining}/${dab.torchMaxUses}"
            dab.rigOrNectarCard != null -> dab.rigOrNectarCard.name
            dab.activeTorchCard != null ->
                "${dab.activeTorchCard.name} (${dab.torchUsesRemaining}/${dab.torchMaxUses})"
            else -> null
        }
        if (statusText != null) {
            PropStatusPill(
                text = statusText,
                accent = when {
                    dab.torchRefillTurnsRemaining > 0 -> BrassRimGold
                    dab.torchNeedsRefill -> EmberCoral
                    isHot -> HoloGold
                    isHeating -> SeshRare
                    else -> MaterialTheme.colorScheme.secondary
                },
                modifier = if (inspectCard != null) Modifier.clickable { onInspectCard(inspectCard) } else Modifier
            )
        }
    }
}
