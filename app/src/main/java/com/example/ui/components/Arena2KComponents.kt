package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueLight

val CutCardShape = CutCornerShape(topStart = 2.dp, topEnd = 12.dp, bottomEnd = 2.dp, bottomStart = 12.dp)
val CutTileShape = CutCornerShape(topStart = 8.dp, topEnd = 2.dp, bottomEnd = 8.dp, bottomStart = 2.dp)
val CutBadgeShape = CutCornerShape(topStart = 6.dp, topEnd = 0.dp, bottomEnd = 6.dp, bottomStart = 0.dp)

// Parallelogram skew matching NBA 2K MyTEAM header & stat pills
val SkewParallelogramShape = GenericShape { size, _ ->
    val skew = (size.height * 0.34f).coerceAtMost(size.width * 0.18f)
    moveTo(skew, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - skew, size.height)
    lineTo(0f, size.height)
    close()
}

// Sharp Hexagon/Shield shape for top-right archetype / OVR badges
val HexShieldShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w, h * 0.22f)
    lineTo(w, h * 0.72f)
    lineTo(w * 0.5f, h)
    lineTo(0f, h * 0.72f)
    lineTo(0f, h * 0.22f)
    close()
}

@Composable
fun RoomiesLogoBadgeBox(
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(size)
            .border(1.5.dp, RoyalBlueBright, CutTileShape),
        shape = CutTileShape,
        color = PureBlack
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_roomies_badge),
                contentDescription = "Logo oficial Roomies",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(CutTileShape)
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.5.dp)
            ) {
                Box(modifier = Modifier.weight(2f).fillMaxHeight().background(RoyalBlueBright))
                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(AlertRedBright))
            }
        }
    }
}

@Composable
fun OvrShieldBadge(
    ovr: Int,
    accent: Color = RoyalBlueBright,
    subLabel: String = "OVR",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.border(1.5.dp, PureWhite.copy(alpha = 0.85f), HexShieldShape),
        shape = HexShieldShape,
        color = PureBlack
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$ovr",
                fontFamily = MontserratFont,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                lineHeight = 15.sp,
                color = PureWhite
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                color = accent
            )
        }
    }
}

@Composable
fun SkewedStatPill(
    valueText: String,
    accent: Color = RoyalBlueBright,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.border(1.5.dp, PureWhite, SkewParallelogramShape),
        shape = SkewParallelogramShape,
        color = PureBlack
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.92f), PureBlack)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = valueText,
                fontFamily = MontserratFont,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = PureWhite
            )
        }
    }
}

@Composable
fun SegmentedXpBar(
    progress: Float,
    segments: Int = 8,
    fillColor: Color = RoyalBlueBright,
    modifier: Modifier = Modifier
) {
    val filledCount = (progress.coerceIn(0f, 1f) * segments).toInt().coerceAtLeast(if (progress > 0f) 1 else 0)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp)
            .background(PureBlack)
            .border(1.dp, ArenaBorder)
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (i in 0 until segments) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (i < filledCount) fillColor else ArenaSurfaceElevated
                    )
            )
        }
    }
}

@Composable
fun PosterDiagonalBackdrop(
    primaryColor: Color,
    stripeColor: Color,
    isLightPoster: Boolean = false,
    variantIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (isLightPoster) {
            // Clean NBA 2K Quick Play light grey/white geometric sheen
            val fold = Path().apply {
                moveTo(w * 0.65f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.38f)
                close()
            }
            drawPath(fold, color = Color(0xFFE2E8F0))
            val accentTick = Path().apply {
                moveTo(0f, h * 0.88f)
                lineTo(w * 0.28f, h * 0.88f)
                lineTo(w * 0.18f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(accentTick, color = RoyalBlueBright)
        } else {
            // Royal Blue / Black NBA 2K vertical poster diagonal ribbons
            val darkTriangle = Path().apply {
                if (variantIndex % 2 == 0) {
                    moveTo(0f, h * 0.56f)
                    lineTo(w * 0.72f, h * 0.28f)
                    lineTo(w, h)
                    lineTo(0f, h)
                } else {
                    moveTo(w * 0.22f, 0f)
                    lineTo(w, 0f)
                    lineTo(w * 0.45f, h)
                    lineTo(0f, h)
                }
                close()
            }
            drawPath(darkTriangle, color = PureBlack.copy(alpha = 0.58f))

            val ribbon = Path().apply {
                moveTo(w * 0.68f, 0f)
                lineTo(w * 0.92f, 0f)
                lineTo(w * 0.36f, h)
                lineTo(w * 0.12f, h)
                close()
            }
            drawPath(ribbon, color = primaryColor.copy(alpha = 0.24f))

            val redWedge = Path().apply {
                moveTo(0f, h * 0.74f)
                lineTo(w * 0.34f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(redWedge, color = stripeColor.copy(alpha = 0.88f))
        }
    }
}

@Composable
fun MyTeamStarburstBackdrop(
    accent: Color = RoyalBlueBright,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.52f
        val cy = h * 0.42f

        // Radial geometric rays echoing the MyTEAM card backgrounds
        val rayCount = 8
        for (i in 0 until rayCount) {
            val x1 = (i.toFloat() / rayCount) * w
            val x2 = ((i + 0.42f) / rayCount) * w
            val ray = Path().apply {
                moveTo(cx, cy)
                lineTo(x1, 0f)
                lineTo(x2, 0f)
                close()
            }
            drawPath(ray, color = accent.copy(alpha = 0.11f))
        }

        // Bold 2K diagonal slash behind portrait
        val slash = Path().apply {
            moveTo(w * 0.62f, 0f)
            lineTo(w * 0.95f, 0f)
            lineTo(w * 0.42f, h)
            lineTo(w * 0.10f, h)
            close()
        }
        drawPath(slash, color = AlertRed.copy(alpha = 0.12f))

        drawCircle(
            color = PureWhite.copy(alpha = 0.06f),
            radius = h * 0.44f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

@Composable
fun BroadcastCourtLinesBackdrop(
    accent: Color = RoyalBlueBright,
    modifier: Modifier = Modifier
) {
    MyTeamStarburstBackdrop(accent = accent, modifier = modifier)
}

@Composable
fun BroadcastSectionHeader(
    title: String,
    tag: String,
    accent: Color = RoyalBlueBright,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(18.dp)
                .background(
                    Brush.verticalGradient(listOf(accent, AlertRedBright)),
                    RoundedCornerShape(1.dp)
                )
        )
        Box(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = PureWhite,
            letterSpacing = 1.sp,
            modifier = Modifier.weight(1f)
        )
        Surface(
            shape = SkewParallelogramShape,
            color = ArenaSurfaceElevated,
            modifier = Modifier.border(1.dp, accent.copy(alpha = 0.7f), SkewParallelogramShape)
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = RoyalBlueLight,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
            )
        }
    }
}
