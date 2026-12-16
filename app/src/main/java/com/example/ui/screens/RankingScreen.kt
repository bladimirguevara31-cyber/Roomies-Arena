package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.unit.dp
import com.example.data.BattleRecordEntity
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.ui.components.FighterAvatar
import com.example.ui.components.OfficialFighterCard
import com.example.ui.components.teamAccentColor
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HpGreen
import com.example.ui.theme.HpYellow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    fighters: List<FighterEntity>,
    gyms: List<GymEntity>,
    battles: List<BattleRecordEntity>,
    selectedPokedexFighterId: String?,
    onSelectFighterForPokedex: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedFighters = fighters.sortedWith(
        compareByDescending<FighterEntity> { it.xp }
            .thenByDescending { it.wins }
            .thenBy { it.losses }
    )

    val selectedFighter = rankedFighters.find { it.id == selectedPokedexFighterId }

    BackHandler(enabled = selectedFighter != null) {
        onSelectFighterForPokedex(null)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Leaderboard,
                        contentDescription = null,
                        tint = HpYellow,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "RANKING NACIONAL Y MEDALLERO",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "Toca cualquier combatiente para abrir su Pokédex de Carrera",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                rankedFighters.firstOrNull()?.let { leader ->
                    OfficialFighterCard(
                        fighter = leader,
                        gyms = gyms,
                        titleBadge = "LÍDER NACIONAL #1",
                        rankNumber = 1,
                        modifier = Modifier.clickable { onSelectFighterForPokedex(leader.id) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Table Column Header
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ArenaSurfaceElevated
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("#", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(30.dp))
                        Text("COMBATIENTE", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                        Text("V-D / %", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(68.dp))
                        Text("XP / MED", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(66.dp))
                    }
                }
            }

            itemsIndexed(rankedFighters, key = { _, item -> item.id }) { index, fighter ->
                val position = index + 1
                val teamColor = teamAccentColor(fighter.team)
                val badgeIds = DomainUtils.parseBadgeIds(fighter.earnedBadgeIds)
                val winPct = DomainUtils.winRatePercent(fighter.wins, fighter.losses)
                val rankTitle = DomainUtils.getRankTitle(fighter.level)
                val posColor = when (position) {
                    1 -> HpYellow
                    2 -> ElectricCyan
                    3 -> HpGreen
                    else -> TextSecondary
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            1.dp,
                            if (position == 1) HpYellow.copy(alpha = 0.6f) else ArenaBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectFighterForPokedex(fighter.id) }
                        .testTag("ranking_row_${fighter.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = ArenaSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#$position",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = posColor,
                            modifier = Modifier.width(34.dp)
                        )

                        FighterAvatar(
                            fighter = fighter,
                            size = 46.dp,
                            cornerRadius = 8.dp,
                            borderWidth = 1.5.dp
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fighter.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${fighter.team} • LVL ${fighter.level}",
                                style = MaterialTheme.typography.labelSmall,
                                color = teamColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = rankTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.width(68.dp)
                        ) {
                            Text(
                                text = "${fighter.wins}-${fighter.losses}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "$winPct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = HpGreen
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.width(62.dp)
                        ) {
                            Text(
                                text = "${fighter.xp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.MilitaryTech,
                                    contentDescription = "Medallas",
                                    tint = if (badgeIds.isNotEmpty()) HpYellow else TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${badgeIds.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (badgeIds.isNotEmpty()) HpYellow else TextMuted
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // POKÉDEX / CAREER DETAIL SHEET
    if (selectedFighter != null) {
        val playerBattles = battles.filter {
            it.player1Id == selectedFighter.id || it.player2Id == selectedFighter.id
        }
        val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

        ModalBottomSheet(
            onDismissRequest = { onSelectFighterForPokedex(null) },
            containerColor = ArenaSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FICHA DE CARRERA / POKÉDEX",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    IconButton(onClick = { onSelectFighterForPokedex(null) }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar ficha",
                            tint = TextSecondary
                        )
                    }
                }

                OfficialFighterCard(
                    fighter = selectedFighter,
                    gyms = gyms,
                    titleBadge = "EXPEDIENTE NACIONAL"
                )

                HorizontalDivider(color = ArenaBorder)

                Text(
                    text = "HISTORIAL DE BATALLAS (${playerBattles.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )

                if (playerBattles.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaSurfaceElevated
                    ) {
                        Text(
                            text = "Aún no tiene combates registrados en esta sesión.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    playerBattles.forEach { battle ->
                        val isWinner = battle.winnerId == selectedFighter.id
                        val opponentName = if (battle.player1Id == selectedFighter.id) {
                            battle.player2Name
                        } else {
                            battle.player1Name
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (isWinner) HpGreen.copy(alpha = 0.5f) else ArenaBorder,
                                    RoundedCornerShape(10.dp)
                                ),
                            shape = RoundedCornerShape(10.dp),
                            color = ArenaSurfaceElevated
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isWinner) "VICTORIA vs $opponentName" else "DERROTA vs $opponentName",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isWinner) HpGreen else com.example.ui.theme.HpRed
                                    )
                                    Text(
                                        text = "${battle.gymName} • Meta ${battle.hpLimit} HP",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (isWinner) "+150 XP" else "+50 XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan
                                    )
                                    Text(
                                        text = dateFormat.format(Date(battle.timestamp)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
