package com.example.ui.components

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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HpWarningAmber
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficialFighterCard(
    fighter: FighterEntity,
    gyms: List<GymEntity>,
    modifier: Modifier = Modifier,
    titleBadge: String = "MyTEAM // ROOMIES CARD",
    rankNumber: Int? = null
) {
    val accent = teamAccentColor(fighter.team)
    val rank = DomainUtils.getRankTitle(fighter.level)
    val earnedIds = DomainUtils.parseBadgeIds(fighter.earnedBadgeIds)
    val xpProgress = DomainUtils.xpIntoCurrentLevel(fighter.xp).toFloat() / DomainUtils.XP_PER_LEVEL.toFloat()
    val winPct = DomainUtils.winRatePercent(fighter.wins, fighter.losses)
    val ovr = DomainUtils.calculateOvr(fighter.level, fighter.wins, fighter.losses)
    val stars = fighter.level.coerceIn(1, 5)
    val archCode = fighter.archetype.take(2).uppercase()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, accent, RoundedCornerShape(6.dp)),
        shape = RoundedCornerShape(6.dp),
        color = PureBlack
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            MyTeamStarburstBackdrop(
                accent = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Top MyTEAM skewed header banner + Team badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = SkewParallelogramShape,
                        color = ArenaSurfaceElevated,
                        modifier = Modifier.border(1.dp, PureWhite.copy(alpha = 0.8f), SkewParallelogramShape)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            RoomiesLogoBadgeBox(size = 20.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = titleBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Surface(shape = SkewParallelogramShape, color = accent) {
                        Text(
                            text = fighter.team,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // MyTEAM Card Centerpiece: Portrait + Overlapping Skewed XP/Rank Pill + Right Shield & Medal Slots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.width(136.dp)) {
                        FighterAvatar(
                            fighter = fighter,
                            size = 128.dp,
                            cornerRadius = 6.dp,
                            borderWidth = 2.dp
                        )
                        SkewedStatPill(
                            valueText = if (rankNumber != null) "#$rankNumber • ${fighter.xp}" else "${fighter.xp} XP",
                            accent = accent,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(top = 106.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fighter.archetype.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = fighter.name.uppercase(),
                                    fontFamily = MontserratFont,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 22.sp,
                                    lineHeight = 24.sp,
                                    color = PureWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                OvrShieldBadge(ovr = ovr, accent = accent, subLabel = archCode)
                                gyms.take(4).forEach { gym ->
                                    val unlocked = earnedIds.contains(gym.id)
                                    Box(
                                        modifier = Modifier
                                            .size(width = 18.dp, height = 10.dp)
                                            .background(if (unlocked) Color(gym.accentColorHex) else ArenaSurfaceElevated)
                                            .border(0.8.dp, if (unlocked) PureWhite else ArenaBorder)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        HeroSpecRow(label = "RANGO", value = rank)
                        if (fighter.currentStreak > 0) {
                            HorizontalDivider(color = ArenaBorder.copy(alpha = 0.6f), thickness = 0.7.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("RACHA", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Whatshot, contentDescription = null, tint = AlertRedBright, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("${fighter.currentStreak}W", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = accent.copy(alpha = 0.75f), thickness = 1.2.dp)
                Spacer(modifier = Modifier.height(8.dp))

                // LVL + 5 Stars Row (exact Photo 1 MyTEAM footer)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LVL ${fighter.level}",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = PureWhite
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (s in 1..5) {
                            Icon(
                                imageVector = if (s <= stars) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = null,
                                tint = if (s <= stars) HpWarningAmber else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = "${DomainUtils.xpIntoCurrentLevel(fighter.xp)} / ${DomainUtils.XP_PER_LEVEL} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("XP", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                    SegmentedXpBar(progress = xpProgress, segments = 10, fillColor = HpWarningAmber)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3 KPI Tiles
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
                        label = "PUNTOS",
                        value = "${fighter.totalPointsScored}",
                        isCenterDark = false,
                        modifier = Modifier.weight(1f)
                    )
                }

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
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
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
        Brush.verticalGradient(listOf(Color(0xFF060912), Color(0xFF0D1422)))
    } else {
        Brush.verticalGradient(listOf(CobaltBlue, Color(0xFF083282)))
    }

    Box(
        modifier = modifier
            .clip(CutTileShape)
            .background(bgBrush)
            .border(
                1.dp,
                if (isCenterDark) ArenaBorder else RoyalBlueBright.copy(alpha = 0.65f),
                CutTileShape
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.78f),
                fontSize = 9.sp,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = MontserratFont,
                fontWeight = FontWeight.Black,
                fontSize = 19.sp,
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
            CutBadgeShape
        ),
        shape = CutBadgeShape,
        color = if (unlocked) badgeColor.copy(alpha = 0.16f) else ArenaSurfaceElevated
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
                Text(gym.badgeCode, style = MaterialTheme.typography.labelSmall, color = if (unlocked) badgeColor else TextMuted)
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
