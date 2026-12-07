package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.engine.HotboxState
import com.example.engine.PlayerSlot
import com.example.model.EnvironmentKind
import com.example.ui.theme.BasementBoothPurple
import com.example.ui.theme.BasementBrickDark
import com.example.ui.theme.BasementNeonPink
import com.example.ui.theme.BasementTileCream
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CarDashCharcoal
import com.example.ui.theme.CarSeatTan
import com.example.ui.theme.CarWindshieldBottom
import com.example.ui.theme.CarWindshieldTop
import com.example.ui.theme.ClosetCedarDark
import com.example.ui.theme.ClosetHangerWood
import com.example.ui.theme.ClosetShirtCoral
import com.example.ui.theme.ClosetShirtTeal
import com.example.ui.theme.ClosetWallWarm
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.HammockCanvasCoral
import com.example.ui.theme.HammockGrassGreen
import com.example.ui.theme.HammockSkyBottom
import com.example.ui.theme.HammockSkyTop
import com.example.ui.theme.HammockSunYellow
import com.example.ui.theme.HazeAtmosphereWarm
import com.example.ui.theme.HazeCloudCream
import com.example.ui.theme.HazeGoldMist
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.LivingLampMagenta
import com.example.ui.theme.LivingRugOrange
import com.example.ui.theme.LivingSofaGreen
import com.example.ui.theme.LivingSofaShade
import com.example.ui.theme.LivingWallBeige
import com.example.ui.theme.MatFeltOverlay
import com.example.ui.theme.RooftopBuildingNavy
import com.example.ui.theme.RooftopNightBottom
import com.example.ui.theme.RooftopNightTop
import com.example.ui.theme.RooftopRailingSlate
import com.example.ui.theme.RooftopWindowYellow
import com.example.ui.theme.SerratedLeafDark
import com.example.ui.theme.SmokeSoftWisp
import com.example.ui.theme.TerpCaveBgBottom
import com.example.ui.theme.TerpCaveBgTop
import com.example.ui.theme.TerpCaveGridPurple
import com.example.ui.theme.TerpCaveHoneyGold
import com.example.ui.theme.WindCyanLight

/**
 * Luxury emerald-velvet & gold-filigree playmat backdrop that dynamically transforms
 * either a single player's half (Car, Closet, Hammock, Dab Cave) or the entire arena
 * (Living Room, Rooftop Patio, Basement Lounge, Festival Lawn) when Hotbox environments enter play.
 */
@Composable
fun HotboxPlaymatBackdrop(
    hotbox: HotboxState,
    topSlot: PlayerSlot,
    bottomSlot: PlayerSlot,
    modifier: Modifier = Modifier
) {
    val sharedKind = hotbox.sharedEnvironment?.card?.environmentKind
    val topKind = if (topSlot == PlayerSlot.PLAYER_1) {
        hotbox.player1Environment?.card?.environmentKind
    } else {
        hotbox.player2Environment?.card?.environmentKind
    }
    val bottomKind = if (bottomSlot == PlayerSlot.PLAYER_1) {
        hotbox.player1Environment?.card?.environmentKind
    } else {
        hotbox.player2Environment?.card?.environmentKind
    }

    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.cartoon_stoner_playmat_1796443851167),
            contentDescription = "Smoke Off Playmat",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        if (sharedKind != null) {
            Crossfade(
                targetState = sharedKind,
                animationSpec = tween(durationMillis = 550),
                label = "sharedEnvScene"
            ) { envKind ->
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawAtmosphericEnvironmentScene(envKind)
                    drawRect(MatFeltOverlay.copy(alpha = 0.18f))
                    drawNeoprenePlaymatEdge()
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Crossfade(
                        targetState = topKind,
                        animationSpec = tween(durationMillis = 500),
                        label = "topEnvScene"
                    ) { env ->
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (env != null) {
                                drawAtmosphericEnvironmentScene(env)
                                drawRect(MatFeltOverlay.copy(alpha = 0.18f))
                            }
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Crossfade(
                        targetState = bottomKind,
                        animationSpec = tween(durationMillis = 500),
                        label = "bottomEnvScene"
                    ) { env ->
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (env != null) {
                                drawAtmosphericEnvironmentScene(env)
                                drawRect(MatFeltOverlay.copy(alpha = 0.18f))
                            }
                        }
                    }
                }
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawNeoprenePlaymatEdge()
            }
        }
    }
}

/**
 * Progressive hotbox haze overlay with soft layered atmospheric mist and drifting smoke plumes
 * that thicken naturally as more hits are taken across the match.
 */
@Composable
fun ProgressiveHazeOverlay(
    totalHitsTaken: Int,
    hotbox: HotboxState,
    modifier: Modifier = Modifier
) {
    val envBoost = if (hotbox.sharedEnvironment != null ||
        hotbox.player1Environment != null ||
        hotbox.player2Environment != null
    ) 0.08f else 0f

    val targetHaze by animateFloatAsState(
        targetValue = ((totalHitsTaken / 13f) * 0.56f + envBoost).coerceIn(0f, 0.64f),
        animationSpec = tween(durationMillis = 700),
        label = "hazeTarget"
    )

    if (targetHaze <= 0.01f) return

    val drift by rememberInfiniteTransition(label = "hazeDrift").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloudLoop"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    HazeAtmosphereWarm.copy(alpha = targetHaze * 0.30f),
                    HazeCloudCream.copy(alpha = targetHaze * 0.36f),
                    HazeGoldMist.copy(alpha = targetHaze * 0.30f)
                )
            )
        )

        val cloudCount = (3 + (totalHitsTaken / 2)).coerceIn(3, 10)
        for (i in 0 until cloudCount) {
            val phase = (drift + i * (1f / cloudCount)) % 1f
            val cx = -w * 0.15f + phase * w * 1.3f
            val cy = h * (0.12f + ((i * 19) % 76) / 100f)
            val baseR = 36f + (i % 3) * 18f + targetHaze * 44f
            val cloudAlpha = (targetHaze * 0.38f).coerceIn(0.05f, 0.24f)

            drawCircle(
                brush = Brush.radialGradient(
                    listOf(SmokeSoftWisp.copy(alpha = cloudAlpha), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = baseR * 1.35f
                ),
                radius = baseR * 1.35f,
                center = Offset(cx, cy)
            )
        }
    }
}

private fun DrawScope.drawAtmosphericEnvironmentScene(kind: EnvironmentKind) {
    val w = size.width
    val h = size.height

    when (kind) {
        EnvironmentKind.CAR -> {
            drawRect(Brush.verticalGradient(listOf(CarWindshieldTop, CarWindshieldBottom.copy(alpha = 0.72f))))
            drawCartoonSmokePlume(Offset(w * 0.14f, h * 0.34f), w * 0.38f, h * 0.22f, SmokeSoftWisp, HoloCyan)
            drawCartoonSmokePlume(Offset(w * 0.56f, h * 0.28f), w * 0.36f, h * 0.20f, SmokeSoftWisp, RooftopWindowYellow)
            drawRect(CarSeatTan.copy(alpha = 0.72f), topLeft = Offset(w * 0.05f, h * 0.58f), size = Size(w * 0.32f, h * 0.42f))
            drawRect(CarSeatTan.copy(alpha = 0.72f), topLeft = Offset(w * 0.63f, h * 0.58f), size = Size(w * 0.32f, h * 0.42f))
            drawRect(CarDashCharcoal.copy(alpha = 0.90f), topLeft = Offset(0f, h * 0.68f), size = Size(w, h * 0.32f))
            drawLine(BrassRimGold.copy(alpha = 0.45f), Offset(0f, h * 0.68f), Offset(w, h * 0.68f), strokeWidth = 2f)
            drawCircle(GlassDropShadow.copy(alpha = 0.85f), radius = h * 0.22f, center = Offset(w * 0.24f, h * 0.74f), style = Stroke(7f))
            drawCannabisLeaf(Offset(w * 0.50f, h * 0.26f), h * 0.08f, 0f, LivingSofaGreen, SerratedLeafDark)
        }

        EnvironmentKind.WALK_IN_CLOSET -> {
            drawRect(Brush.verticalGradient(listOf(ClosetCedarDark, ClosetWallWarm)))
            for (x in 1..6) {
                val px = w * (x / 7f)
                drawLine(GlassDropShadow.copy(alpha = 0.25f), Offset(px, 0f), Offset(px, h), strokeWidth = 2f)
            }
            drawLine(ClosetHangerWood, Offset(0f, h * 0.18f), Offset(w, h * 0.18f), strokeWidth = 5f)
            val shirtColors = listOf(ClosetShirtTeal, ClosetShirtCoral, TerpCaveHoneyGold, ClosetShirtTeal, ClosetShirtCoral)
            shirtColors.forEachIndexed { idx, col ->
                val sx = w * (0.08f + idx * 0.18f)
                drawRoundRect(col.copy(alpha = 0.75f), Offset(sx, h * 0.22f), Size(w * 0.13f, h * 0.56f), CornerRadius(10f))
            }
            drawCartoonSmokePlume(Offset(w * 0.25f, h * 0.85f), w * 0.44f, h * 0.24f, SmokeSoftWisp, BrassRimGold)
        }

        EnvironmentKind.BACKYARD_HAMMOCK -> {
            drawRect(Brush.verticalGradient(listOf(HammockSkyTop.copy(alpha = 0.75f), HammockSkyBottom.copy(alpha = 0.65f))))
            drawCircle(
                brush = Brush.radialGradient(listOf(HammockSunYellow, Color.Transparent)),
                radius = h * 0.24f,
                center = Offset(w * 0.85f, h * 0.20f)
            )
            drawCartoonSmokePlume(Offset(w * 0.20f, h * 0.24f), w * 0.28f, h * 0.16f, SmokeSoftWisp, HoloCyan)
            drawRect(HammockGrassGreen.copy(alpha = 0.75f), topLeft = Offset(0f, h * 0.74f), size = Size(w, h * 0.26f))
            drawRect(ClosetCedarDark, Offset(0f, 0f), Size(w * 0.08f, h * 0.82f))
            drawRect(ClosetCedarDark, Offset(w * 0.92f, 0f), Size(w * 0.08f, h * 0.82f))
            val hammock = Path().apply {
                moveTo(w * 0.08f, h * 0.36f)
                quadraticTo(w * 0.50f, h * 0.78f, w * 0.92f, h * 0.36f)
                quadraticTo(w * 0.50f, h * 0.62f, w * 0.08f, h * 0.36f)
                close()
            }
            drawPath(hammock, color = HammockCanvasCoral.copy(alpha = 0.85f))
        }

        EnvironmentKind.DAB_STATION_MAT -> {
            drawRect(Brush.verticalGradient(listOf(TerpCaveBgTop, TerpCaveBgBottom)))
            for (i in 0..7) {
                val y = h * (i / 7f)
                drawLine(TerpCaveGridPurple.copy(alpha = 0.35f), Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
            }
            for (j in 0..8) {
                val x = w * (j / 8f)
                drawLine(TerpCaveGridPurple.copy(alpha = 0.28f), Offset(x, 0f), Offset(x, h), strokeWidth = 1.5f)
            }
            drawOval(
                brush = Brush.radialGradient(listOf(TerpCaveHoneyGold.copy(alpha = 0.55f), Color.Transparent)),
                topLeft = Offset(w * 0.20f, h * 0.20f),
                size = Size(w * 0.60f, h * 0.58f)
            )
            drawOval(BrassRimGold.copy(alpha = 0.55f), Offset(w * 0.25f, h * 0.26f), Size(w * 0.50f, h * 0.46f), style = Stroke(1.6f))
        }

        EnvironmentKind.LIVING_ROOM -> {
            drawRect(Brush.verticalGradient(listOf(LivingWallBeige, ClosetCedarDark)))
            drawRoundRect(HammockSkyTop.copy(alpha = 0.45f), Offset(w * 0.36f, h * 0.06f), Size(w * 0.28f, h * 0.16f), CornerRadius(6f))
            drawRoundRect(BrassRimGold.copy(alpha = 0.5f), Offset(w * 0.36f, h * 0.06f), Size(w * 0.28f, h * 0.16f), CornerRadius(6f), style = Stroke(1.4f))
            drawOval(LivingRugOrange.copy(alpha = 0.72f), Offset(w * 0.12f, h * 0.66f), Size(w * 0.76f, h * 0.28f))
            drawRoundRect(LivingSofaGreen.copy(alpha = 0.80f), Offset(w * 0.10f, h * 0.28f), Size(w * 0.80f, h * 0.40f), CornerRadius(24f))
            drawRoundRect(LivingSofaShade.copy(alpha = 0.85f), Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.18f), CornerRadius(14f))
            drawCircle(Brush.radialGradient(listOf(LivingLampMagenta.copy(alpha = 0.6f), Color.Transparent)), radius = w * 0.14f, center = Offset(w * 0.88f, h * 0.24f))
            drawCartoonSmokePlume(Offset(w * 0.12f, h * 0.20f), w * 0.24f, h * 0.14f, SmokeSoftWisp, LivingLampMagenta)
        }

        EnvironmentKind.ROOFTOP_PATIO -> {
            drawRect(Brush.verticalGradient(listOf(RooftopNightTop, RooftopNightBottom)))
            drawCircle(Brush.radialGradient(listOf(RooftopWindowYellow.copy(alpha = 0.85f), Color.Transparent)), radius = w * 0.11f, center = Offset(w * 0.82f, h * 0.14f))
            val bHeights = listOf(0.45f, 0.34f, 0.52f, 0.38f, 0.48f, 0.30f)
            bHeights.forEachIndexed { idx, bh ->
                val bx = w * (idx / 6f)
                val bw = w / 6f
                drawRect(RooftopBuildingNavy.copy(alpha = 0.88f), Offset(bx, h * bh), Size(bw - 3f, h * (0.76f - bh)))
                drawRect(RooftopWindowYellow.copy(alpha = 0.75f), Offset(bx + bw * 0.25f, h * (bh + 0.06f)), Size(bw * 0.22f, h * 0.04f))
                drawRect(RooftopWindowYellow.copy(alpha = 0.65f), Offset(bx + bw * 0.56f, h * (bh + 0.14f)), Size(bw * 0.22f, h * 0.04f))
            }
            drawRect(RooftopRailingSlate.copy(alpha = 0.85f), Offset(0f, h * 0.74f), Size(w, h * 0.26f))
            drawLine(WindCyanLight.copy(alpha = 0.40f), Offset(w * 0.1f, h * 0.22f), Offset(w * 0.55f, h * 0.26f), strokeWidth = 3f, cap = StrokeCap.Round)
        }

        EnvironmentKind.BASEMENT_LOUNGE -> {
            drawRect(Brush.verticalGradient(listOf(BasementBrickDark, BasementTileCream)))
            drawRoundRect(
                color = BasementNeonPink.copy(alpha = 0.75f),
                topLeft = Offset(w * 0.30f, h * 0.08f),
                size = Size(w * 0.40f, h * 0.14f),
                cornerRadius = CornerRadius(14f),
                style = Stroke(3.5f)
            )
            drawRoundRect(BasementBoothPurple.copy(alpha = 0.78f), Offset(w * 0.08f, h * 0.34f), Size(w * 0.84f, h * 0.42f), CornerRadius(24f))
            drawCartoonSmokePlume(Offset(w * 0.16f, h * 0.30f), w * 0.34f, h * 0.18f, SmokeSoftWisp, BasementNeonPink)
        }

        EnvironmentKind.FESTIVAL_LAWN -> {
            drawRect(Brush.verticalGradient(listOf(TerpCaveBgTop, LivingLampMagenta.copy(alpha = 0.55f))))
            drawRect(HammockGrassGreen.copy(alpha = 0.68f), topLeft = Offset(0f, h * 0.68f), size = Size(w, h * 0.32f))
            drawRoundRect(BasementBoothPurple.copy(alpha = 0.72f), Offset(w * 0.18f, h * 0.24f), Size(w * 0.64f, h * 0.44f), CornerRadius(14f))
            for (i in 0..4) {
                drawCircle(
                    color = if (i % 2 == 0) RooftopWindowYellow else HoloCyan,
                    radius = w * 0.024f,
                    center = Offset(w * (0.24f + i * 0.13f), h * 0.28f)
                )
            }
            drawCannabisLeaf(Offset(w * 0.50f, h * 0.50f), h * 0.11f, 0f, LivingSofaGreen, SerratedLeafDark)
        }
    }
}
