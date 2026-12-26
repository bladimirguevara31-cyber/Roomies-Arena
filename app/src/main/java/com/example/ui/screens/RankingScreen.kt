package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BattleRecordEntity
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.data.PlayerMatchStat
import com.example.ui.RankingSubTab
import com.example.ui.components.CutBadgeShape
import com.example.ui.components.CutCardShape
import com.example.ui.components.CutTileShape
import com.example.ui.components.FighterAvatar
import com.example.ui.components.OfficialFighterCard
import com.example.ui.components.teamAccentColor
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HpHealthyGreen
import com.example.ui.theme.HpWarningAmber
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ComputedFighterStats(
    val fighter: FighterEntity,
    val gamesPlayed: Int,
    val wins: Int,
    val losses: Int,
    val winPct: Int,
    val totalPts: Int,
    val ppg: Float,
    val pts1: Int,
    val pts2: Int,
    val fouls: Int,
    val plusMinus: Int,
    val bestStreak: Int,
    val badgeCount: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    fighters: List<FighterEntity>,
    gyms: List<GymEntity>,
    battles: List<BattleRecordEntity>,
    selectedSubTab: RankingSubTab,
    onSelectSubTab: (RankingSubTab) -> Unit,
    selectedPokedexFighterId: String?,
    onSelectFighterForPokedex: (String?) -> Unit,
    onDeleteFighter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMode by remember { mutableStateOf("Todas") }
    var selectedTeam by remember { mutableStateOf("Todos") }
    var selectedGymId by remember { mutableStateOf("Todas") }
    var selectedPeriod by remember { mutableStateOf("Todo") }
    var fighterPendingDelete by remember { mutableStateOf<FighterEntity?>(null) }

    val availableTeams = remember(fighters) {
        listOf("Todos") + fighters.map { it.team }.distinct()
    }
    val modeOptions = remember {
        listOf(
            "Todas",
            DomainUtils.MODE_1V1,
            DomainUtils.MODE_2V2,
            DomainUtils.MODE_3V3,
            DomainUtils.MODE_TRIPLES,
            DomainUtils.MODE_KNOCKOUT
        )
    }
    val periodOptions = remember { listOf("Todo", "Hoy", "7 días") }

    val isUsingMatchFilter = selectedMode != "Todas" || selectedGymId != "Todas" || selectedPeriod != "Todo"

    val computedRows = remember(fighters, battles, selectedMode, selectedTeam, selectedGymId, selectedPeriod) {
        val now = System.currentTimeMillis()
        val cutoff = when (selectedPeriod) {
            "Hoy" -> now - 24L * 60L * 60L * 1000L
            "7 días" -> now - 7L * 24L * 60L * 60L * 1000L
            else -> 0L
        }

        val matchingBattles = battles.filter { b ->
            val modeOk = selectedMode == "Todas" || b.gameMode == selectedMode
            val gymOk = selectedGymId == "Todas" || b.gymId == selectedGymId
            val timeOk = b.timestamp >= cutoff
            modeOk && gymOk && timeOk
        }

        val filteredFighters = fighters.filter { f ->
            selectedTeam == "Todos" || f.team == selectedTeam
        }

        filteredFighters.map { f ->
            val badgeCount = DomainUtils.parseBadgeIds(f.earnedBadgeIds).size
            if (!isUsingMatchFilter) {
                val gp = (f.wins + f.losses).coerceAtLeast(0)
                val ppg = if (gp > 0) f.totalPointsScored.toFloat() / gp else 0f
                ComputedFighterStats(
                    fighter = f,
                    gamesPlayed = gp,
                    wins = f.wins,
                    losses = f.losses,
                    winPct = DomainUtils.winRatePercent(f.wins, f.losses),
                    totalPts = f.totalPointsScored,
                    ppg = ppg,
                    pts1 = f.pointsOf1,
                    pts2 = f.pointsOf2,
                    fouls = f.totalFouls,
                    plusMinus = f.pointsDifferential,
                    bestStreak = maxOf(f.bestStreak, f.currentStreak),
                    badgeCount = badgeCount
                )
            } else {
                var w = 0
                var l = 0
                var pts = 0
                var p1 = 0
                var p2 = 0
                var fouls = 0
                var pm = 0
                var gp = 0

                matchingBattles.forEach { b ->
                    val statsList = PlayerMatchStat.listFromJson(b.playerStatsJson)
                    val myStat = statsList.find { it.playerId == f.id }
                    if (myStat != null) {
                        gp++
                        if (myStat.won) w++ else l++
                        pts += myStat.totalPts
                        p1 += myStat.pts1
                        p2 += myStat.pts2
                        fouls += myStat.fouls
                        pm += myStat.plusMinus
                    } else if (b.player1Id == f.id || b.player2Id == f.id) {
                        gp++
                        if (b.winnerId == f.id) w++ else l++
                        fouls += if (b.player1Id == f.id) b.player1Fouls else b.player2Fouls
                    }
                }
                ComputedFighterStats(
                    fighter = f,
                    gamesPlayed = gp,
                    wins = w,
                    losses = l,
                    winPct = DomainUtils.winRatePercent(w, l),
                    totalPts = pts,
                    ppg = if (gp > 0) pts.toFloat() / gp else 0f,
                    pts1 = p1,
                    pts2 = p2,
                    fouls = fouls,
                    plusMinus = pm,
                    bestStreak = maxOf(f.bestStreak, f.currentStreak),
                    badgeCount = badgeCount
                )
            }
        }.sortedWith(
            compareByDescending<ComputedFighterStats> { if (isUsingMatchFilter) it.wins else it.fighter.xp }
                .thenByDescending { it.totalPts }
                .thenByDescending { it.fighter.xp }
        )
    }

    val selectedFighter = fighters.find { it.id == selectedPokedexFighterId }

    BackHandler(enabled = selectedFighter != null) {
        onSelectFighterForPokedex(null)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))

                // Sub-Tab Switcher (Ranking Histórico vs Centro Estadístico)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubTabPill(
                        label = "Ranking Histórico",
                        icon = Icons.Filled.Leaderboard,
                        selected = selectedSubTab == RankingSubTab.LEADERBOARD,
                        onClick = { onSelectSubTab(RankingSubTab.LEADERBOARD) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ranking_subtab_leaderboard")
                    )
                    SubTabPill(
                        label = "Centro Estadístico",
                        icon = Icons.Filled.BarChart,
                        selected = selectedSubTab == RankingSubTab.STATS_CENTER,
                        onClick = { onSelectSubTab(RankingSubTab.STATS_CENTER) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ranking_subtab_stats")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Filter Strips (Mode, Team, Gym, Period)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    color = ArenaSurface
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterStripRow(
                            label = "MODO",
                            options = modeOptions.map { it to it },
                            selectedValue = selectedMode,
                            onSelect = { selectedMode = it }
                        )
                        FilterStripRow(
                            label = "EQUIPO",
                            options = availableTeams.map { it to it },
                            selectedValue = selectedTeam,
                            onSelect = { selectedTeam = it }
                        )
                        FilterStripRow(
                            label = "CANCHA",
                            options = listOf("Todas" to "Todas") + gyms.map { it.id to it.badgeCode },
                            selectedValue = selectedGymId,
                            onSelect = { selectedGymId = it }
                        )
                        FilterStripRow(
                            label = "PERIODO",
                            options = periodOptions.map { it to it },
                            selectedValue = selectedPeriod,
                            onSelect = { selectedPeriod = it }
                        )
                    }
                }
            }

            if (selectedSubTab == RankingSubTab.LEADERBOARD) {
                item {
                    computedRows.firstOrNull()?.let { leader ->
                        Spacer(modifier = Modifier.height(4.dp))
                        OfficialFighterCard(
                            fighter = leader.fighter,
                            gyms = gyms,
                            titleBadge = if (isUsingMatchFilter) "LÍDER DE FILTRO #1" else "LÍDER HISTÓRICO #1",
                            rankNumber = 1,
                            modifier = Modifier.clickable { onSelectFighterForPokedex(leader.fighter.id) }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = ArenaSurfaceElevated) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(30.dp))
                            Text("COMBATIENTE", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                            Text("V-D", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(48.dp))
                            Text("PTS", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(52.dp))
                            Spacer(modifier = Modifier.width(40.dp))
                        }
                    }
                }

                itemsIndexed(computedRows, key = { _, item -> item.fighter.id }) { index, row ->
                    val position = index + 1
                    val fighter = row.fighter
                    val teamColor = teamAccentColor(fighter.team)
                    val posColor = when (position) {
                        1 -> ElectricCyan
                        2 -> RoyalBlueBright
                        3 -> AlertRedBright
                        else -> TextSecondary
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CutTileShape)
                            .border(
                                1.dp,
                                if (position == 1) RoyalBlueBright else ArenaBorder,
                                CutTileShape
                            )
                            .clickable { onSelectFighterForPokedex(fighter.id) }
                            .testTag("ranking_row_${fighter.id}"),
                        shape = CutTileShape,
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
                            FighterAvatar(fighter = fighter, size = 46.dp, cornerRadius = 8.dp, borderWidth = 1.5.dp)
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
                                    text = "${row.badgeCount} Medallas • +/- ${if (row.plusMinus >= 0) "+${row.plusMinus}" else "${row.plusMinus}"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(48.dp)) {
                                Text("${row.wins}-${row.losses}", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Text("${row.winPct}%", style = MaterialTheme.typography.labelSmall, color = HpHealthyGreen)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(52.dp)) {
                                Text("${row.totalPts}", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                                Text("${fighter.xp} XP", style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                            }
                            IconButton(
                                onClick = { fighterPendingDelete = fighter },
                                modifier = Modifier.testTag("delete_fighter_row_${fighter.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Eliminar a ${fighter.name}",
                                    tint = AlertRedBright.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // STATS CENTER LEADERBOARDS
                item {
                    StatLeaderCard(
                        title = "MÁXIMOS ANOTADORES (PTS & PPG)",
                        accent = RoyalBlueBright,
                        entries = computedRows.sortedByDescending { it.totalPts }.take(4).map {
                            Triple(it.fighter, "${it.totalPts} PTS", String.format(Locale.US, "%.1f PPG", it.ppg))
                        },
                        onSelectFighter = onSelectFighterForPokedex
                    )
                }
                item {
                    StatLeaderCard(
                        title = "MÁS PUNTOS DE 2 (TIROS LEJANOS / MONEY)",
                        accent = ElectricCyan,
                        entries = computedRows.sortedByDescending { it.pts2 }.take(4).map {
                            Triple(it.fighter, "${it.pts2}×2PT", "${it.pts2 * 2} pts")
                        },
                        onSelectFighter = onSelectFighterForPokedex
                    )
                }
                item {
                    StatLeaderCard(
                        title = "MÁS PUNTOS DE 1 (CANASTAS)",
                        accent = RoyalBlueBright,
                        entries = computedRows.sortedByDescending { it.pts1 }.take(4).map {
                            Triple(it.fighter, "${it.pts1}×1PT", "${it.gamesPlayed} PJ")
                        },
                        onSelectFighter = onSelectFighterForPokedex
                    )
                }
                item {
                    StatLeaderCard(
                        title = "MÁS VICTORIAS Y PORCENTAJE",
                        accent = HpHealthyGreen,
                        entries = computedRows.sortedWith(compareByDescending<ComputedFighterStats> { it.wins }.thenByDescending { it.winPct }).take(4).map {
                            Triple(it.fighter, "${it.wins} V", "${it.winPct}%")
                        },
                        onSelectFighter = onSelectFighterForPokedex
                    )
                }
                item {
                    StatLeaderCard(
                        title = "DIFERENCIAL DE PUNTOS (+/-)",
                        accent = ElectricCyan,
                        entries = computedRows.sortedByDescending { it.plusMinus }.take(4).map {
                            val sign = if (it.plusMinus >= 0) "+${it.plusMinus}" else "${it.plusMinus}"
                            Triple(it.fighter, sign, "${it.wins}-${it.losses}")
                        },
                        onSelectFighter = onSelectFighterForPokedex
                    )
                }
                item {
                    StatLeaderCard(
                        title = "RACHA INVICTA HISTÓRICA",
                        accent = AlertRedBright,
                        entries = computedRows.sortedByDescending { it.bestStreak }.take(4).map {
                            Triple(it.fighter, "${it.bestStreak} W", "Act: ${it.fighter.currentStreak}")
                        },
                        onSelectFighter = onSelectFighterForPokedex
                    )
                }
                item {
                    StatLeaderCard(
                        title = "MÁS FALTAS REGISTRADAS",
                        accent = HpWarningAmber,
                        entries = computedRows.sortedByDescending { it.fouls }.take(4).map {
                            Triple(it.fighter, "${it.fouls} F", "${it.gamesPlayed} PJ")
                        },
                        onSelectFighter = onSelectFighterForPokedex
                    )
                }
                item {
                    StatLeaderCard(
                        title = "MEDALLAS DE GIMNASIO Y XP",
                        accent = RoyalBlueBright,
                        entries = computedRows.sortedWith(compareByDescending<ComputedFighterStats> { it.badgeCount }.thenByDescending { it.fighter.xp }).take(4).map {
                            Triple(it.fighter, "${it.badgeCount} MED", "${it.fighter.xp} XP")
                        },
                        onSelectFighter = onSelectFighterForPokedex
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // POKÉDEX / CAREER DETAIL SHEET
    if (selectedFighter != null) {
        val playerBattles = battles.filter { b ->
            b.player1Id == selectedFighter.id ||
                b.player2Id == selectedFighter.id ||
                PlayerMatchStat.listFromJson(b.playerStatsJson).any { it.playerId == selectedFighter.id }
        }
        val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        val gp = (selectedFighter.wins + selectedFighter.losses).coerceAtLeast(1)
        val ppg = String.format(Locale.US, "%.1f", selectedFighter.totalPointsScored.toFloat() / gp)

        ModalBottomSheet(onDismissRequest = { onSelectFighterForPokedex(null) }, containerColor = ArenaSurface) {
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
                    Text("FICHA DE CARRERA / POKÉDEX", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = TextPrimary)
                    IconButton(onClick = { onSelectFighterForPokedex(null) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar ficha", tint = TextSecondary)
                    }
                }

                OfficialFighterCard(fighter = selectedFighter, gyms = gyms, titleBadge = "EXPEDIENTE OFICIAL")

                // Career Box Score Grid
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CareerMiniStat("PTS", "${selectedFighter.totalPointsScored}", Modifier.weight(1f))
                    CareerMiniStat("PPG", ppg, Modifier.weight(1f))
                    CareerMiniStat("1PT", "${selectedFighter.pointsOf1}", Modifier.weight(1f))
                    CareerMiniStat("2PT", "${selectedFighter.pointsOf2}", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CareerMiniStat("FALTAS", "${selectedFighter.totalFouls}", Modifier.weight(1f))
                    CareerMiniStat("+/-", "${selectedFighter.pointsDifferential}", Modifier.weight(1f))
                    CareerMiniStat("TRIPLES", "${selectedFighter.triplesMade}", Modifier.weight(1f))
                    CareerMiniStat("KO", "${selectedFighter.knockoutWins}", Modifier.weight(1f))
                }

                HorizontalDivider(color = ArenaBorder)

                Text("HISTORIAL DE PARTIDOS (${playerBattles.size})", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)

                if (playerBattles.isEmpty()) {
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), color = ArenaSurfaceElevated) {
                        Text(
                            text = "Aún no tiene partidos registrados.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    playerBattles.forEach { battle ->
                        val myStat = PlayerMatchStat.listFromJson(battle.playerStatsJson).find { it.playerId == selectedFighter.id }
                        val isWinner = myStat?.won ?: (battle.winnerId == selectedFighter.id)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (isWinner) RoyalBlueBright.copy(alpha = 0.65f) else ArenaBorder, RoundedCornerShape(10.dp)),
                            shape = RoundedCornerShape(10.dp),
                            color = ArenaSurfaceElevated
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(shape = RoundedCornerShape(4.dp), color = RoyalBlue) {
                                            Text(
                                                text = battle.gameMode,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite,
                                                fontSize = 9.sp,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isWinner) "VICTORIA" else "DERROTA",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isWinner) HpHealthyGreen else AlertRedBright
                                        )
                                    }
                                    Text(
                                        text = "${battle.player1Name} vs ${battle.player2Name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${battle.gymName} • ${myStat?.let { "${it.totalPts} PTS (${it.fouls} F)" } ?: "Meta ${battle.hpLimit} HP"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(if (isWinner) "+150 XP" else "+50 XP", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                    Text(dateFormat.format(Date(battle.timestamp)), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { fighterPendingDelete = selectedFighter },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_fighter_pokedex_button"),
                    shape = CutBadgeShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRedBright),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AlertRedBright.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = null,
                        tint = AlertRedBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ELIMINAR JUGADOR", style = MaterialTheme.typography.labelLarge, color = AlertRedBright)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    fighterPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { fighterPendingDelete = null },
            containerColor = ArenaSurface,
            title = {
                Text(
                    text = "Eliminar jugador",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = PureWhite
                )
            },
            text = {
                Text(
                    text = "¿Seguro que deseas eliminar a ${target.name} (${target.team})? Se borrará del ranking local y de Firebase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        fighterPendingDelete = null
                        if (selectedPokedexFighterId == target.id) {
                            onSelectFighterForPokedex(null)
                        }
                        onDeleteFighter(target.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlertRedBright,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier.testTag("confirm_delete_fighter_button")
                ) {
                    Text("Eliminar", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { fighterPendingDelete = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SubTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CutBadgeShape)
            .border(1.5.dp, if (selected) RoyalBlueBright else ArenaBorder, CutBadgeShape)
            .clickable(onClick = onClick),
        color = if (selected) RoyalBlue.copy(alpha = 0.28f) else ArenaSurface,
        shape = CutBadgeShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) ElectricCyan else TextMuted, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FilterStripRow(
    label: String,
    options: List<Pair<String, String>>,
    selectedValue: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.width(58.dp)
        )
        options.forEach { (value, display) ->
            val selected = value == selectedValue
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, if (selected) RoyalBlueBright else ArenaBorder, RoundedCornerShape(8.dp))
                    .clickable { onSelect(value) },
                color = if (selected) RoyalBlue.copy(alpha = 0.25f) else ArenaSurfaceElevated,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = display,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) PureWhite else TextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun StatLeaderCard(
    title: String,
    accent: Color,
    entries: List<Triple<FighterEntity, String, String>>,
    onSelectFighter: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, accent.copy(alpha = 0.65f), CutCardShape),
        shape = CutCardShape,
        color = ArenaSurface
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = accent)
            entries.forEachIndexed { idx, (fighter, mainStat, subStat) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectFighter(fighter.id) }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#${idx + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (idx == 0) accent else TextMuted,
                        modifier = Modifier.width(28.dp)
                    )
                    FighterAvatar(fighter = fighter, size = 34.dp, cornerRadius = 6.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(fighter.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(fighter.team, style = MaterialTheme.typography.labelSmall, color = teamAccentColor(fighter.team), maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(mainStat, fontFamily = MontserratFont, fontWeight = FontWeight.Black, fontSize = 15.sp, color = PureWhite)
                        Text(subStat, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                if (idx < entries.lastIndex) {
                    HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f), thickness = 0.6.dp)
                }
            }
        }
    }
}

@Composable
private fun CareerMiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.border(1.dp, ArenaBorder, RoundedCornerShape(8.dp)),
        shape = RoundedCornerShape(8.dp),
        color = ArenaSurfaceElevated
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontFamily = MontserratFont, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite)
            Text(label, style = MaterialTheme.typography.labelSmall, color = ElectricCyan, fontSize = 9.sp)
        }
    }
}
