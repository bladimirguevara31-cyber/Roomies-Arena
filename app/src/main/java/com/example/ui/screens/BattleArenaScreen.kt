package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.ui.BattleImpactEvent
import com.example.ui.LiveBattleState
import com.example.ui.components.FighterAvatar
import com.example.ui.components.teamAccentColor
import com.example.ui.theme.ArenaBlack
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHighest
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HpGreen
import com.example.ui.theme.HpRed
import com.example.ui.theme.HpYellow
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BattleArenaScreen(
    battleState: LiveBattleState,
    fighters: List<FighterEntity>,
    gyms: List<GymEntity>,
    onSelectGym: (String) -> Unit,
    onCreateGym: (String, String, String, Long) -> Unit,
    onSelectPlayers: (String, String) -> Unit,
    onUpdateHpLimit: (Int) -> Unit,
    onScorePoints: (attackerSide: Int, points: Int) -> Unit,
    onRecordFoul: (playerSide: Int) -> Unit,
    onUndo: () -> Unit,
    onResetBattle: () -> Unit,
    onAwardBadge: () -> Unit,
    onBackToTournament: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGym = gyms.find { it.id == battleState.selectedGymId } ?: gyms.firstOrNull()
    val player1 = fighters.find { it.id == battleState.player1Id } ?: fighters.firstOrNull()
    val player2 = fighters.find { it.id == battleState.player2Id } ?: fighters.getOrNull(1) ?: fighters.firstOrNull()

    var showGymSheet by remember { mutableStateOf(false) }
    var showCreateGymDialog by remember { mutableStateOf(false) }
    var pickingSide by remember { mutableStateOf<Int?>(null) }
    var showCustomHpDialog by remember { mutableStateOf(false) }

    // Transient floating banner for critical hits & fouls
    var visibleBanner by remember { mutableStateOf<BattleImpactEvent?>(null) }
    LaunchedEffect(battleState.impactEvent?.eventId) {
        val ev = battleState.impactEvent
        if (ev != null) {
            visibleBanner = ev
            delay(1700L)
            if (visibleBanner?.eventId == ev.eventId) {
                visibleBanner = null
            }
        }
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Gym / Court Bar + HP Limit Strip (NO SHOT CLOCK)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = ArenaSurface
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showGymSheet = true }
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                                .testTag("gym_selector_button")
                        ) {
                            val gymColor = activeGym?.let { Color(it.accentColorHex) } ?: HpGreen
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Gimnasio activo",
                                tint = gymColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "GIMNASIO / CANCHA ACTIVA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Text(
                                    text = activeGym?.name ?: "Seleccionar cancha",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Cambiar gimnasio",
                                tint = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { showCreateGymDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("create_gym_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Nuevo Gimnasio",
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sede", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                    }

                    // HP Limit Selector (editable anytime)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "META HP:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(7, 11, 15, 21).forEach { target ->
                                val selected = battleState.hpLimit == target
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(
                                            1.dp,
                                            if (selected) HpGreen else ArenaBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onUpdateHpLimit(target) }
                                        .testTag("hp_limit_$target"),
                                    color = if (selected) HpGreen.copy(alpha = 0.2f) else ArenaSurfaceElevated,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "$target",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) HpGreen else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        1.dp,
                                        if (battleState.hpLimit !in listOf(7, 11, 15, 21)) ElectricCyan else ArenaBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { showCustomHpDialog = true }
                                    .testTag("hp_limit_custom"),
                                color = ArenaSurfaceElevated,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (battleState.hpLimit !in listOf(7, 11, 15, 21)) {
                                        "${battleState.hpLimit}*"
                                    } else "Otro",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Animated Critical Hit / Foul Banner
            AnimatedVisibility(
                visible = visibleBanner != null && (visibleBanner?.isCritical == true || visibleBanner?.isFoul == true),
                enter = scaleIn(spring()) + fadeIn(),
                exit = fadeOut()
            ) {
                visibleBanner?.let { banner ->
                    val bannerColor = if (banner.isFoul) HpYellow else HpRed
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, bannerColor, RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        color = bannerColor.copy(alpha = 0.22f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (banner.isFoul) Icons.Filled.Warning else Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = bannerColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = banner.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = bannerColor
                            )
                        }
                    }
                }
            }

            // Broadcast Matchup Pill (NBA-inspired clean scoreboard strip)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = ArenaSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
                        Text(
                            text = player1?.name?.substringBefore(" ")?.uppercase() ?: "J1",
                            style = MaterialTheme.typography.labelSmall,
                            color = player1?.let { teamAccentColor(it.team) } ?: ElectricCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${battleState.p1Hp} HP",
                            fontFamily = MontserratFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            color = PureWhite
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CobaltBlue
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (battleState.koOutcome != null) "FINAL K.O." else "EN VIVO",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontSize = 9.sp
                            )
                            Text(
                                text = "META ${battleState.hpLimit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.85f),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                        Text(
                            text = player2?.name?.substringBefore(" ")?.uppercase() ?: "J2",
                            style = MaterialTheme.typography.labelSmall,
                            color = player2?.let { teamAccentColor(it.team) } ?: HpRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${battleState.p2Hp} HP",
                            fontFamily = MontserratFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            color = PureWhite
                        )
                    }
                }
            }

            // 2. FACE-OFF COMBAT CARDS (P1 vs P2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                CombatantCard(
                    sideLabel = "JUGADOR 1",
                    fighter = player1,
                    currentHp = battleState.p1Hp,
                    maxHp = battleState.hpLimit,
                    fouls = battleState.p1Fouls,
                    pointsScored = battleState.p1PointsScored,
                    impactEvent = visibleBanner?.takeIf { it.targetSide == 1 },
                    onPickFighter = { pickingSide = 1 },
                    modifier = Modifier.weight(1f)
                )

                CombatantCard(
                    sideLabel = "JUGADOR 2",
                    fighter = player2,
                    currentHp = battleState.p2Hp,
                    maxHp = battleState.hpLimit,
                    fouls = battleState.p2Fouls,
                    pointsScored = battleState.p2PointsScored,
                    impactEvent = visibleBanner?.takeIf { it.targetSide == 2 },
                    onPickFighter = { pickingSide = 2 },
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. LARGE ONE-HANDED COURT CONTROLS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Controls for Player 1 attacking Player 2
                FighterActionColumn(
                    playerName = player1?.name?.substringBefore(" ") ?: "J1",
                    accent = player1?.let { teamAccentColor(it.team) } ?: HpGreen,
                    enabled = battleState.koOutcome == null,
                    onPlusOne = { onScorePoints(1, 1) },
                    onPlusTwo = { onScorePoints(1, 2) },
                    onFoul = { onRecordFoul(1) },
                    tagPrefix = "p1",
                    modifier = Modifier.weight(1f)
                )

                // Controls for Player 2 attacking Player 1
                FighterActionColumn(
                    playerName = player2?.name?.substringBefore(" ") ?: "J2",
                    accent = player2?.let { teamAccentColor(it.team) } ?: HpRed,
                    enabled = battleState.koOutcome == null,
                    onPlusOne = { onScorePoints(2, 1) },
                    onPlusTwo = { onScorePoints(2, 2) },
                    onFoul = { onRecordFoul(2) },
                    tagPrefix = "p2",
                    modifier = Modifier.weight(1f)
                )
            }

            // Undo & Reset Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onUndo,
                    enabled = battleState.undoStack.isNotEmpty() && battleState.koOutcome == null,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("undo_action_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Deshacer última acción",
                        modifier = Modifier.size(18.dp),
                        tint = ElectricCyan
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Deshacer acción",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (battleState.undoStack.isNotEmpty() && battleState.koOutcome == null) ElectricCyan else TextMuted
                    )
                }

                OutlinedButton(
                    onClick = onResetBattle,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("reset_battle_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Reiniciar duelo",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reiniciar", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }
            }

            // 4. REAL-TIME RPG BATTLE CONSOLE / LOG
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF040609)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Terminal,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "CONSOLA DE BATALLA EN VIVO",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    battleState.battleLog.take(6).forEachIndexed { idx, line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (idx == 0) TextPrimary else TextSecondary,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // CINEMATIC K.O. VICTORY OVERLAY
        AnimatedVisibility(
            visible = battleState.koOutcome != null,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut()
        ) {
            battleState.koOutcome?.let { outcome ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ArenaBlack.copy(alpha = 0.92f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val winnerFighter = if (battleState.p2Hp <= 0) player1 else player2
                    val accent = winnerFighter?.let { teamAccentColor(it.team) } ?: HpGreen
                    val leveledUp = outcome.winnerAfterLevel > outcome.winnerBeforeLevel

                    Surface(
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .border(2.dp, accent, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        color = ArenaSurface
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        listOf(accent.copy(alpha = 0.22f), ArenaSurface)
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = HpRed
                            ) {
                                Text(
                                    text = "¡K.O.! DUELO FINALIZADO",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            FighterAvatar(
                                fighter = winnerFighter,
                                size = 104.dp,
                                cornerRadius = 16.dp,
                                borderWidth = 3.dp
                            )

                            Text(
                                text = "GANADOR: ${outcome.winnerName.uppercase()}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ElectricCyan.copy(alpha = 0.16f),
                                    modifier = Modifier.border(1.dp, ElectricCyan, RoundedCornerShape(8.dp))
                                ) {
                                    Text(
                                        text = "+${outcome.xpGainedWinner} XP GANADOR",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ArenaSurfaceElevated
                                ) {
                                    Text(
                                        text = "+${outcome.xpGainedLoser} XP RIVAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            if (leveledUp) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = HpYellow.copy(alpha = 0.2f),
                                    modifier = Modifier.border(1.dp, HpYellow, RoundedCornerShape(8.dp))
                                ) {
                                    Text(
                                        text = "⬆ ¡SUBIÓ DE NIVEL! LVL ${outcome.winnerBeforeLevel} → LVL ${outcome.winnerAfterLevel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = HpYellow,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            if (!battleState.badgeGrantedInKo && activeGym != null) {
                                OutlinedButton(
                                    onClick = onAwardBadge,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("grant_gym_badge_button"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MilitaryTech,
                                        contentDescription = null,
                                        tint = Color(activeGym.accentColorHex)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Otorgar ${activeGym.badgeName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(activeGym.accentColorHex)
                                    )
                                }
                            } else if (battleState.badgeGrantedInKo && activeGym != null) {
                                Text(
                                    text = "🏅 ${activeGym.badgeName} otorgada!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = HpYellow
                                )
                            }

                            if (battleState.activeTournamentMatchId != null) {
                                Button(
                                    onClick = {
                                        onResetBattle()
                                        onBackToTournament()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = HpYellow,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("VOLVER AL TORNEO 4v4", style = MaterialTheme.typography.labelLarge)
                                }
                            } else {
                                Button(
                                    onClick = onResetBattle,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("ko_new_battle_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = HpGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("NUEVA BATALLA", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // GYM SELECTOR SHEET
    if (showGymSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGymSheet = false },
            containerColor = ArenaSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "SELECCIONAR GIMNASIO / CANCHA",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                gyms.forEach { gym ->
                    val selected = gym.id == battleState.selectedGymId
                    val gymColor = Color(gym.accentColorHex)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) gymColor else ArenaBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                onSelectGym(gym.id)
                                showGymSheet = false
                            },
                        color = if (selected) gymColor.copy(alpha = 0.14f) else ArenaSurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = gym.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${gym.badgeName} (${gym.badgeCode})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = gymColor
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.MilitaryTech,
                                contentDescription = null,
                                tint = gymColor
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // FIGHTER PICKER SHEET
    pickingSide?.let { side ->
        ModalBottomSheet(
            onDismissRequest = { pickingSide = null },
            containerColor = ArenaSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "ELEGIR JUGADOR $side",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(380.dp)
                ) {
                    items(fighters, key = { it.id }) { fighter ->
                        val teamColor = teamAccentColor(fighter.team)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, ArenaBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    val newP1 = if (side == 1) fighter.id else battleState.player1Id
                                    val newP2 = if (side == 2) fighter.id else battleState.player2Id
                                    onSelectPlayers(newP1, newP2)
                                    pickingSide = null
                                },
                            color = ArenaSurfaceElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FighterAvatar(fighter = fighter, size = 48.dp, cornerRadius = 8.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fighter.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${fighter.team} • ${fighter.archetype} • LVL ${fighter.level}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = teamColor
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // CREATE GYM DIALOG
    if (showCreateGymDialog) {
        CreateGymDialog(
            onDismiss = { showCreateGymDialog = false },
            onCreate = { name, badgeName, code, hex ->
                onCreateGym(name, badgeName, code, hex)
                showCreateGymDialog = false
            }
        )
    }

    // CUSTOM HP LIMIT DIALOG
    if (showCustomHpDialog) {
        CustomHpLimitDialog(
            currentLimit = battleState.hpLimit,
            onDismiss = { showCustomHpDialog = false },
            onConfirm = { newVal ->
                onUpdateHpLimit(newVal)
                showCustomHpDialog = false
            }
        )
    }
}

@Composable
private fun CombatantCard(
    sideLabel: String,
    fighter: FighterEntity?,
    currentHp: Int,
    maxHp: Int,
    fouls: Int,
    pointsScored: Int,
    impactEvent: BattleImpactEvent?,
    onPickFighter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val teamColor = fighter?.let { teamAccentColor(it.team) } ?: HpGreen
    val hpFraction = if (maxHp > 0) (currentHp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = hpFraction,
        animationSpec = spring(stiffness = 380f),
        label = "hp_fraction"
    )

    val isMatchPointDanger = currentHp == 1
    val isPenalized = fouls >= DomainUtils.FOUL_PENALTY_THRESHOLD

    val baseHpColor = when {
        hpFraction > 0.25f -> HpGreen
        else -> HpRed
    }
    val animatedHpColor by animateColorAsState(targetValue = baseHpColor, label = "hp_color")

    val infiniteTransition = rememberInfiniteTransition(label = "danger_pulse")
    val dangerAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(420),
            repeatMode = RepeatMode.Reverse
        ),
        label = "danger_alpha"
    )

    // Shake animation on critical hit (-2 HP)
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(impactEvent?.eventId) {
        if (impactEvent != null && impactEvent.isCritical) {
            val offsets = listOf(-16f, 16f, -12f, 12f, -6f, 6f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(40))
            }
        }
    }

    val cardBorderColor = when {
        isMatchPointDanger || isPenalized -> HpRed
        else -> teamColor.copy(alpha = 0.65f)
    }

    Surface(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .border(1.5.dp, cardBorderColor, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = ArenaSurface
    ) {
        Box {
            // Subtle NBA court circle arc + watermark behind fighter card
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                drawCircle(
                    color = PureWhite.copy(alpha = 0.04f),
                    radius = size.height * 0.55f,
                    center = center.copy(x = size.width * 0.72f, y = size.height * 0.48f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            Text(
                text = (fighter?.team?.replace("TEAM ", "") ?: "VS").take(7),
                fontFamily = MontserratFont,
                fontWeight = FontWeight.Black,
                fontSize = 30.sp,
                color = PureWhite.copy(alpha = 0.05f),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 34.dp, end = 8.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Header: Side + Switch Fighter Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = sideLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = teamColor
                    )
                    IconButton(
                        onClick = onPickFighter,
                        modifier = Modifier.testTag("pick_${sideLabel.lowercase().replace(" ", "_")}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = "Cambiar $sideLabel",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Avatar + Oversized HP Numeral + LVL
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FighterAvatar(
                        fighter = fighter,
                        size = 58.dp,
                        cornerRadius = 10.dp,
                        borderWidth = 2.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${currentHp}",
                            fontFamily = MontserratFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp,
                            lineHeight = 28.sp,
                            color = if (isMatchPointDanger) HpRed else PureWhite
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "LVL ${fighter?.level ?: 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            if ((fighter?.currentStreak ?: 0) > 0) {
                                Icon(
                                    imageVector = Icons.Filled.Whatshot,
                                    contentDescription = null,
                                    tint = HpRed,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${fighter?.currentStreak}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = ArenaBorder.copy(alpha = 0.6f), thickness = 0.7.dp)

                // Name & Team
                Text(
                    text = (fighter?.name ?: "Jugador").uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = fighter?.team ?: "SIN EQUIPO",
                    style = MaterialTheme.typography.labelSmall,
                    color = teamColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // DYNAMIC HP BAR
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "HP",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "$currentHp / $maxHp",
                            style = MaterialTheme.typography.labelLarge,
                            color = animatedHpColor,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(ArenaSurfaceHighest)
                            .border(1.dp, ArenaBorder, RoundedCornerShape(7.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedFraction)
                                .height(14.dp)
                                .alpha(if (isMatchPointDanger) dangerAlpha else 1f)
                                .background(animatedHpColor)
                        )
                    }
                }

                // DANGER / MATCH POINT ALERT when 1 HP left
                if (isMatchPointDanger) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(dangerAlpha),
                        shape = RoundedCornerShape(6.dp),
                        color = HpRed.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = "DANGER / MATCH POINT",
                            style = MaterialTheme.typography.labelSmall,
                            color = HpRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }

                // FOULS INDICATOR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isPenalized) "PENALIZACIÓN" else "FALTAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPenalized) HpRed else TextMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (i in 1..3) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            i <= fouls && isPenalized -> HpRed
                                            i <= fouls -> HpYellow
                                            else -> ArenaSurfaceHighest
                                        }
                                    )
                            )
                        }
                        if (fouls > 3) {
                            Text(
                                text = "+${fouls - 3}",
                                style = MaterialTheme.typography.labelSmall,
                                color = HpRed
                            )
                        }
                    }
                }
            }

            // Floating Impact Overlay ("-1 HP" / "-2 HP")
            if (impactEvent != null && !impactEvent.isFoul) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (impactEvent.isCritical) HpRed else HpGreen
                ) {
                    Text(
                        text = if (impactEvent.isCritical) "-2 HP CRÍTICO!" else "-1 HP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FighterActionColumn(
    playerName: String,
    accent: Color,
    enabled: Boolean,
    onPlusOne: () -> Unit,
    onPlusTwo: () -> Unit,
    onFoul: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "ATAQUE: ${playerName.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Button(
            onClick = onPlusOne,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("${tagPrefix}_plus_1_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "+1 CANASTA",
                style = MaterialTheme.typography.labelLarge,
                fontSize = 14.sp
            )
        }

        Button(
            onClick = onPlusTwo,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("${tagPrefix}_plus_2_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = ArenaSurfaceElevated,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan)
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = HpRed,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "+2 TIRO LEJANO",
                style = MaterialTheme.typography.labelLarge,
                fontSize = 12.sp
            )
        }

        OutlinedButton(
            onClick = onFoul,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("${tagPrefix}_foul_button"),
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, HpRed.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = HpRed,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "FALTA (FOUL)",
                style = MaterialTheme.typography.labelSmall,
                color = HpRed
            )
        }
    }
}

@Composable
private fun CreateGymDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var badgeName by remember { mutableStateOf("") }
    var badgeCode by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFF4C88FFL) }

    val palette = listOf(0xFF4C88FFL, 0xFFFFFFFFL, 0xFFFF0000L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = {
            Text(
                text = "NUEVO GIMNASIO / CANCHA",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la cancha / sede") },
                    placeholder = { Text("Ej. Cancha 23 de Enero") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HpGreen,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = badgeName,
                    onValueChange = { badgeName = it },
                    label = { Text("Nombre de su Medalla") },
                    placeholder = { Text("Ej. Medalla Sierra") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HpGreen,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = badgeCode,
                    onValueChange = { badgeCode = it.take(4) },
                    label = { Text("Código (3-4 letras)") },
                    placeholder = { Text("Ej. SIE") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HpGreen,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Text("Color de Medalla", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    palette.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selectedColor == hex) 3.dp else 0.dp,
                                    color = Color.White,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && badgeName.isNotBlank()) {
                        onCreate(name, badgeName, badgeCode.ifBlank { name.take(3) }, selectedColor)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HpGreen, contentColor = Color.White)
            ) {
                Text("Crear Sede", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun CustomHpLimitDialog(
    currentLimit: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var input by remember { mutableStateOf(currentLimit.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = {
            Text(
                text = "LÍMITE DE HP PERSONALIZADO",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )
        },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { v -> input = v.filter { it.isDigit() }.take(2) },
                label = { Text("Puntos / HP (1 - 99)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = ArenaBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = input.toIntOrNull()?.coerceIn(1, 99) ?: currentLimit
                    onConfirm(value)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.White)
            ) {
                Text("Aplicar", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}
