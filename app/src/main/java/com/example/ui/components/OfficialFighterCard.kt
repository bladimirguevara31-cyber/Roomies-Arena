package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHighest
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureRed
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficialFighterCard(
    fighter: FighterEntity,
    gyms: List<GymEntity>,
    modifier: Modifier = Modifier,
    titleBadge: String = "TARJETA OFICIAL DE COMBATIENTE",
    rankNumber: Int? = null
) {
    val accent = teamAccentColor(fighter.team)
    val rank = DomainUtils.getRankTitle(fighter.level)
    val earnedIds = DomainUtils.parseBadgeIds(fighter.earnedBadgeIds)
    val xpProgress = DomainUtils.xpIntoCurrentLevel(fighter.xp).toFloat() / DomainUtils.XP_PER_LEVEL.toFloat()
    val winPct = DomainUtils.winRatePercent(fighter.wins, fighter.losses)
    val watermarkWord = fighter.team.replace("TEAM ", "").trim().ifBlank { "ARENA" }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ArenaBorder, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        color = ArenaSurface
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle NBA-editorial court arc + giant watermark behind hero area
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                drawCircle(
                    color = PureWhite.copy(alpha = 0.05f),
                    radius = size.height * 0.62f,
                    center = center.copy(x = size.width * 0.68f, y = size.height * 0.45f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Text(
                text = watermarkWord,
                fontFamily = MontserratFont,
                fontWeight = FontWeight.Black,
                fontSize = 54.sp,
                letterSpacing = 2.sp,
                color = PureWhite.copy(alpha = 0.05f),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 24.dp, end = 10.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Top broadcast strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_roomies_mark),
                            contentDescription = "Roomies",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(18.dp)
                                .alpha(0.9f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = titleBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = accent
                    ) {
                        Text(
                            text = fighter.team,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Hero Profile Row: Left Editorial Info + Big Red Number + Square Portrait
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (rankNumber != null) "#$rankNumber" else "L${fighter.level}",
                                fontFamily = MontserratFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 36.sp,
                                lineHeight = 36.sp,
                                color = PureRed
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LVL ${fighter.level}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = fighter.name.uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Hairline NBA spec rows
                        HeroSpecRow(label = "ESTILO", value = fighter.archetype.uppercase())
                        HorizontalDivider(color = ArenaBorder.copy(alpha = 0.6f), thickness = 0.7.dp)
                        HeroSpecRow(label = "RANGO", value = rank)
                        if (fighter.currentStreak > 0) {
                            HorizontalDivider(color = ArenaBorder.copy(alpha = 0.6f), thickness = 0.7.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("RACHA", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Whatshot,
                                        contentDescription = null,
                                        tint = PureRed,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${fighter.currentStreak}W",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    FighterAvatar(
                        fighter = fighter,
                        size = 110.dp,
                        cornerRadius = 12.dp,
                        borderWidth = 2.dp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3 Floating Cobalt/Obsidian KPI Tiles (inspired by the 3 bottom stat cards)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EditorialStatTile(
                        label = "RÉCORD",
                        value = "${fighter.wins}-${fighter.losses}",
                        isCenterDark = false,
                        modifier = Modifier.weight(1f)
                    )
                    EditorialStatTile(
                        label = "EFECTIVIDAD",
                        value = "$winPct%",
                        isCenterDark = true,
                        modifier = Modifier.weight(1f)
                    )
                    EditorialStatTile(
                        label = "XP TOTAL",
                        value = "${fighter.xp}",
                        isCenterDark = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // XP Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PROGRESO DE NIVEL",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = "${DomainUtils.xpIntoCurrentLevel(fighter.xp)} / ${DomainUtils.XP_PER_LEVEL} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { xpProgress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = CobaltBlue,
                    trackColor = ArenaSurfaceHighest
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "MEDALLERO (${earnedIds.size}/${gyms.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gyms.forEach { gym ->
                        val unlocked = earnedIds.contains(gym.id)
                        GymBadgeChip(gym = gym, unlocked = unlocked)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EditorialStatTile(
    label: String,
    value: String,
    isCenterDark: Boolean,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (isCenterDark) {
        Brush.verticalGradient(
            listOf(Color(0xFF060912), Color(0xFF0D1422))
        )
    } else {
        Brush.verticalGradient(
            listOf(CobaltBlue, Color(0xFF083282))
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgBrush)
            .border(
                1.dp,
                if (isCenterDark) ArenaBorder else ElectricCyan.copy(alpha = 0.45f),
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.75f),
                fontSize = 9.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontFamily = MontserratFont,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = PureWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GymBadgeChip(
    gym: GymEntity,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val badgeColor = Color(gym.accentColorHex)
    Surface(
        modifier = modifier.border(
            1.dp,
            if (unlocked) badgeColor else ArenaBorder,
            RoundedCornerShape(8.dp)
        ),
        shape = RoundedCornerShape(8.dp),
        color = if (unlocked) badgeColor.copy(alpha = 0.14f) else ArenaSurfaceElevated
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (unlocked) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                contentDescription = if (unlocked) gym.badgeName else "Bloqueada",
                tint = if (unlocked) badgeColor else TextMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Column {
                Text(
                    text = gym.badgeCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) badgeColor else TextMuted
                )
                Text(
                    text = gym.badgeName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (unlocked) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (unlocked) TextPrimary else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
