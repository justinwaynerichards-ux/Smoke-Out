package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.GrinderDark
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MatFeltOverlay
import com.example.ui.theme.TitaniumBody
import com.example.ui.theme.TitaniumHighlight

/**
 * Clean printed neoprene TCG playmat zone slot: soft translucent cloth tint with a subtle
 * stitched-ink perimeter so the underlying playmat art shines through naturally without harsh grid lines.
 */
@Composable
fun PlaymatZoneSlot(
    modifier: Modifier = Modifier,
    title: String? = null,
    accent: Color = BrassRimGold,
    surfaceColor: Color = MatFeltOverlay.copy(alpha = 0.44f),
    borderColor: Color = HairlineBorder.copy(alpha = 0.55f),
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 11.dp,
    contentPadding: Dp = 5.dp,
    dashedOutline: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            surfaceColor,
                            GlassDropShadow.copy(alpha = 0.22f)
                        )
                    )
                )
                .then(
                    if (!dashedOutline) {
                        Modifier.border(borderWidth, borderColor, shape)
                    } else {
                        Modifier
                    }
                )
                .padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (title != null) {
                Text(
                    text = title,
                    fontSize = 8.sp,
                    color = accent.copy(alpha = 0.92f),
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            content()
        }

        if (dashedOutline) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val cr = cornerRadius.toPx()
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                    size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(
                        width = borderWidth.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f), 0f)
                    )
                )
            }
        }
    }
}

/**
 * Applies a gentle flat-on-mat 2D-with-depth perspective tilt to card stacks on the playmat.
 */
fun Modifier.tabletopCardDepth(
    tiltX: Float = 12f,
    tiltZ: Float = -3f
): Modifier = graphicsLayer {
    rotationX = tiltX
    rotationZ = tiltZ
    cameraDistance = 14f * density
}

/**
 * Subtle stitched neoprene outer border around the full playmat edge.
 */
fun DrawScope.drawNeoprenePlaymatEdge(
    accent: Color = BrassRimGold
) {
    val inset = 3.dp.toPx()
    drawRoundRect(
        color = GlassDropShadow.copy(alpha = 0.55f),
        topLeft = Offset(0f, 0f),
        size = size,
        cornerRadius = CornerRadius(10.dp.toPx()),
        style = Stroke(width = 4.dp.toPx())
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.28f),
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2, size.height - inset * 2),
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(
            width = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f), 0f)
        )
    )
}

/**
 * Draws the tabletop cast shadow and extruded 3D knurled titanium cylinder skirt wall
 * beneath the tilted 3D isometric grinder chamber/lid.
 */
fun DrawScope.drawIsometricGrinderCylinder(
    jitter: Float
) {
    val r = size.minDimension * 0.43f
    val cx = size.width * 0.5f + jitter
    val topCy = size.height * 0.42f
    val ry = r * 0.64f
    val botCy = topCy + r * 0.36f

    drawOval(
        color = GlassDropShadow.copy(alpha = 0.62f),
        topLeft = Offset(cx - r + 2.dp.toPx(), botCy - ry + 2.5.dp.toPx()),
        size = Size(r * 2f, ry * 2f)
    )

    val wallPath = Path().apply {
        moveTo(cx - r, topCy)
        lineTo(cx - r, botCy)
        quadraticTo(cx, botCy + ry * 1.18f, cx + r, botCy)
        lineTo(cx + r, topCy)
        close()
    }
    drawPath(
        path = wallPath,
        brush = Brush.horizontalGradient(
            colors = listOf(GrinderDark, TitaniumBody, TitaniumHighlight, TitaniumBody, GrinderDark),
            startX = cx - r,
            endX = cx + r
        )
    )
    // Middle screw-seam groove separating chamber tiers
    drawArc(
        color = GlassDropShadow.copy(alpha = 0.55f),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r, (topCy + botCy) * 0.5f - ry * 0.55f),
        size = Size(r * 2f, ry * 1.5f),
        style = Stroke(width = 1.dp.toPx())
    )
    for (g in -4..4) {
        val gx = cx + (g / 4.6f) * r * 0.88f
        val arcDrop = (1f - (g * g) / 25f) * ry * 0.88f
        drawLine(
            color = GlassDropShadow.copy(alpha = 0.48f),
            start = Offset(gx, topCy + arcDrop * 0.42f),
            end = Offset(gx, botCy + arcDrop * 0.72f),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
    drawArc(
        color = BrassRimGold.copy(alpha = 0.65f),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r, botCy - ry),
        size = Size(r * 2f, ry * 2f),
        style = Stroke(width = 1.1.dp.toPx())
    )
}
