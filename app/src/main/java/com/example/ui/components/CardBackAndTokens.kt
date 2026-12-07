package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AccessoryKind
import com.example.model.SeshCard
import com.example.model.SeshRarity
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.BumperOrange
import com.example.ui.theme.CardInnerBevel
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.GlassAqua
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HoloGold
import com.example.ui.theme.PaperHempTan
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.VelvetCardSlate
import com.example.ui.theme.WindCyanBright

/**
 * Luxury emerald & gold Smoke Off Card Back used for face-down opponent hands and deck packs.
 */
@Composable
fun SmokeOffCardBack(
    modifier: Modifier = Modifier,
    label: String? = null,
    countBadge: Int? = null,
    highlightBorder: Color? = null
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .shadow(4.dp, shape)
            .clip(shape)
            .background(CardInnerBevel)
            .border(
                width = if (highlightBorder != null) 2.dp else 1.2.dp,
                color = highlightBorder ?: BrassRimGold.copy(alpha = 0.78f),
                shape = shape
            )
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .border(0.8.dp, HoloGold.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_card_back_1796440073156),
                contentDescription = label ?: "Smoke Off Card Back",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (label != null || countBadge != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VelvetCardSlate.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (label != null) {
                            Surface(
                                color = VelvetCardSlate.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(5.dp),
                                modifier = Modifier.border(0.9.dp, highlightBorder ?: BrassRimGold, RoundedCornerShape(5.dp))
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = highlightBorder ?: HoloGold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        if (countBadge != null) {
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(VelvetCardSlate)
                                    .border(1.dp, highlightBorder ?: BrassRimGold, CircleShape)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$countBadge",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CharcoalMist,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact dark-velvet & gold card badge placed inside Hotbox slots. Tapping inspects the full card.
 */
@Composable
fun PlacedZoneCardBadge(
    card: SmokeOffCard,
    onInspect: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    subBadge: String? = null
) {
    val accent = card.accentColor()
    val isHeady = (card as? SeshCard)?.rarity == SeshRarity.HEADY
    val shape = RoundedCornerShape(9.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(VelvetCardSlate.copy(alpha = 0.92f))
            .border(if (isHeady) 1.5.dp else 1.dp, if (isHeady) SeshHeady else HairlineBorder, shape)
            .then(if (onInspect != null) Modifier.clickable(onClick = onInspect) else Modifier)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(CardInnerBevel)
                .border(0.9.dp, accent.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
        ) {
            CartoonCardArtworkCanvas(
                card = card,
                accent = accent,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (isHeady) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = "Heady",
                        tint = SeshHeady,
                        modifier = Modifier.size(10.dp)
                    )
                }
                Text(
                    text = card.name,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val meta = subBadge ?: when (card) {
                is StashCard -> "${card.basePoints} pts • ${card.rarity.displayName}"
                is SeshCard -> if (card.bonusPoints > 0) "${card.rarity.displayName} • +${card.bonusPoints}" else card.rarity.displayName
            }
            Text(
                text = meta,
                fontSize = 8.5.sp,
                lineHeight = 10.sp,
                color = CharcoalMist.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Distinct miniature 3D/2D model icon rendered for each equipped AccessoryKind in the Shields zone.
 */
@Composable
fun AccessoryMiniModelIcon(
    kind: AccessoryKind,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        when (kind) {
            AccessoryKind.WIND_SHIELD -> {
                val cone = Path().apply {
                    moveTo(w * 0.14f, h * 0.65f)
                    lineTo(w * 0.80f, h * 0.22f)
                    lineTo(w * 0.88f, h * 0.44f)
                    lineTo(w * 0.24f, h * 0.82f)
                    close()
                }
                drawPath(cone, Brush.linearGradient(listOf(WindCyanBright, CrystalFacetWhite)))
            }
            AccessoryKind.SILICONE_BUMPER -> {
                drawOval(
                    color = BumperOrange,
                    topLeft = Offset(w * 0.14f, h * 0.28f),
                    size = Size(w * 0.72f, h * 0.44f),
                    style = Stroke(width = size.minDimension * 0.22f)
                )
            }
            AccessoryKind.CARB_CAP -> {
                val r = size.minDimension * 0.28f
                drawCircle(Brush.radialGradient(listOf(CrystalFacetWhite, GlassAqua)), r, Offset(cx, cy + h * 0.08f))
                drawLine(GlassAqua, Offset(cx, cy - r * 1.1f), Offset(cx, cy - r * 0.3f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            }
            AccessoryKind.MOISTURE_PACK -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(HerbGreen, PaperHempTan)),
                    topLeft = Offset(w * 0.20f, h * 0.14f),
                    size = Size(w * 0.60f, h * 0.72f),
                    cornerRadius = CornerRadius(3f)
                )
            }
        }
    }
}
