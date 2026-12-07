package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.engine.GameMode
import com.example.engine.MatchEventVisual
import com.example.engine.PlayerSlot
import com.example.ui.components.SmokeOffCardBack
import com.example.ui.components.SmokeOffTradingCard
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.TerpGold
import com.example.ui.theme.VelvetCardSlate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Non-blocking animated comic-book overlay that slams newly played cards onto the playmat
 * and pops floating "+XX PTS!" starbursts on hits.
 */
@Composable
fun MatchAnimationsOverlay(
    event: MatchEventVisual?,
    mode: GameMode,
    modifier: Modifier = Modifier
) {
    var visibleEvent by remember { mutableStateOf<MatchEventVisual?>(null) }
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(48f) }
    val scoreFloatY = remember { Animatable(0f) }

    LaunchedEffect(event?.nonce) {
        if (event == null) return@LaunchedEffect
        visibleEvent = event
        scale.snapTo(1.38f)
        alpha.snapTo(0f)
        offsetY.snapTo(if (event.actor == PlayerSlot.PLAYER_1) 92f else -92f)
        scoreFloatY.snapTo(0f)

        launch { alpha.animateTo(1f, animationSpec = tween(150)) }
        launch {
            scale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            offsetY.animateTo(
                0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        if (event.pointsAwarded > 0) {
            launch { scoreFloatY.animateTo(-48f, animationSpec = tween(950)) }
        }

        delay(if (event.pointsAwarded > 0 || event.isDisruption) 1200L else 850L)
        alpha.animateTo(0f, animationSpec = tween(220))
        visibleEvent = null
    }

    val active = visibleEvent ?: return

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .offset { IntOffset(0, offsetY.value.roundToInt()) }
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (active.pointsAwarded > 0) {
                Surface(
                    color = TerpGold,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .offset { IntOffset(0, scoreFloatY.value.roundToInt()) }
                        .rotate(-3f)
                        .border(1.8.dp, BrassRimGold, RoundedCornerShape(18.dp))
                ) {
                    Text(
                        text = "+${active.pointsAwarded} PTS!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkGoldText,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
            }

            val hideBotDrawCard = active.isDraw &&
                mode == GameMode.AI_BOT &&
                active.actor == PlayerSlot.PLAYER_2

            if (active.card != null) {
                if (hideBotDrawCard) {
                    SmokeOffCardBack(
                        label = "BOT DREW",
                        modifier = Modifier.size(width = 128.dp, height = 176.dp)
                    )
                } else {
                    SmokeOffTradingCard(
                        card = active.card,
                        modifier = Modifier.size(width = 152.dp, height = 202.dp)
                    )
                }
            }

            Surface(
                color = VelvetCardSlate.copy(alpha = 0.94f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .border(
                        1.5.dp,
                        if (active.isDisruption) MaterialTheme.colorScheme.error else BrassRimGold,
                        RoundedCornerShape(10.dp)
                    )
            ) {
                Text(
                    text = active.headline,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (active.isDisruption) MaterialTheme.colorScheme.error else CharcoalMist,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
