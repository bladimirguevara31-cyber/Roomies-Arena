package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BattleRecordEntity
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.data.UserRole
import com.example.ui.ArenaTab
import com.example.ui.RankingSubTab
import com.example.ui.components.CutBadgeShape
import com.example.ui.components.CutTileShape
import com.example.ui.components.FighterAvatar
import com.example.ui.components.MyTeamStarburstBackdrop
import com.example.ui.components.OvrShieldBadge
import com.example.ui.components.PosterDiagonalBackdrop
import com.example.ui.components.RoomiesLogoBadgeBox
import com.example.ui.components.SegmentedXpBar
import com.example.ui.components.SkewParallelogramShape
import com.example.ui.components.SkewedStatPill
import com.example.ui.components.teamAccentColor
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HpWarningAmber
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class ModePosterSpec(
    val modeKey: String,
    val line1: String,
    val line2: String,
    val description: String,
    val icon: ImageVector,
    val isLightPoster: Boolean,
    val stripeColor: Color,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubScreen(
    fighters: List<FighterEntity>,
    battles: List<BattleRecordEntity>,
    gyms: List<GymEntity>,
    selectedGymId: String,
    userRole: UserRole,
    onSelectMode: (String) -> Unit,
    onNavigateTab: (ArenaTab) -> Unit,
    onOpenRankingSubTab: (RankingSubTab) -> Unit,
    onOpenFighterPokedex: (String) -> Unit,
    onSelectGym: (String) -> Unit,
    onCreateGym: (String, String, String, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showGymsSheet by remember { mutableStateOf(false) }
    var showCreateGymDialog by remember { mutableStateOf(false) }
    val activeGym = gyms.find { it.id == selectedGymId } ?: gyms.firstOrNull()
    val isOperator = userRole == UserRole.OPERATOR

    val modePosters = remember {
        listOf(
            ModePosterSpec(
                modeKey = DomainUtils.MODE_1V1,
                line1 = "1 VS 1",
                line2 = "ARENA",
                description = "Duelo callejero directo con barras HP y medallas.",
                icon = Icons.Filled.SportsBasketball,
                isLightPoster = true,
                stripeColor = RoyalBlueBright,
                testTag = "hub_mode_1v1"
            ),
            ModePosterSpec(
                modeKey = DomainUtils.MODE_2V2,
                line1 = "2 VS 2",
                line2 = "DUOS",
                description = "Parejas en media cancha",
                icon = Icons.Filled.Groups,
                isLightPoster = false,
                stripeColor = AlertRedBright,
                testTag = "hub_mode_2v2"
            ),
            ModePosterSpec(
                modeKey = DomainUtils.MODE_3V3,
                line1 = "3 VS 3",
                line2 = "STREET",
                description = "Media cancha oficial",
                icon = Icons.Filled.Groups,
                isLightPoster = false,
                stripeColor = RoyalBlueBright,
                testTag = "hub_mode_3v3"
            ),
            ModePosterSpec(
                modeKey = DomainUtils.MODE_TRIPLES,
                line1 = "3PT",
                line2 = "CONTEST",
                description = "Rondas y Money Ball",
                icon = Icons.Filled.GpsFixed,
                isLightPoster = false,
                stripeColor = AlertRedBright,
                testTag = "hub_mode_triples"
            ),
            ModePosterSpec(
                modeKey = DomainUtils.MODE_TOURNAMENT_4V4,
                line1 = "4 VS 4",
                line2 = "REY",
                description = "Roomies vs Calle",
                icon = Icons.Filled.EmojiEvents,
                isLightPoster = false,
                stripeColor = AlertRedBright,
                testTag = "hub_mode_4v4"
            ),
            ModePosterSpec(
                modeKey = DomainUtils.MODE_KNOCKOUT,
                line1 = "BLACK",
                line2 = "TOP KO",
                description = "Eliminación rápida",
                icon = Icons.Filled.Bolt,
                isLightPoster = false,
                stripeColor = RoyalBlueBright,
                testTag = "hub_mode_knockout"
            )
        )
    }

    val topLeaders = remember(fighters) {
        fighters.sortedWith(compareByDescending<FighterEntity> { it.xp }.thenByDescending { it.wins }).take(6)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF061126),
                        PureBlack,
                        Color(0xFF080D16)
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. TOP NBA 2K GLASS MENU BAR (PLAY NOW | MyTEAM | MyCAREER | SEDES)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Menu2KTopTile(
                    title = "PLAY NOW",
                    icon = Icons.Filled.SportsBasketball,
                    isActive = true,
                    accent = RoyalBlueBright,
                    onClick = { onSelectMode(DomainUtils.MODE_1V1) }
                )
                Menu2KTopTile(
                    title = "MyTEAM",
                    icon = Icons.Filled.Leaderboard,
                    isActive = false,
                    accent = AlertRedBright,
                    onClick = {
                        onOpenRankingSubTab(RankingSubTab.LEADERBOARD)
                        onNavigateTab(ArenaTab.RANKING)
                    }
                )
                Menu2KTopTile(
                    title = "MyCAREER",
                    icon = Icons.Filled.PersonAdd,
                    isActive = false,
                    accent = ElectricCyan,
                    onClick = { onNavigateTab(ArenaTab.SCANNER) }
                )
                Menu2KTopTile(
                    title = "STATS 2K",
                    icon = Icons.Filled.BarChart,
                    isActive = false,
                    accent = RoyalBlueBright,
                    onClick = {
                        onOpenRankingSubTab(RankingSubTab.STATS_CENTER)
                        onNavigateTab(ArenaTab.RANKING)
                    }
                )
                Menu2KTopTile(
                    title = "GIMNASIOS",
                    icon = Icons.Filled.MilitaryTech,
                    isActive = false,
                    accent = AlertRedBright,
                    onClick = { showGymsSheet = true }
                )
            }

            // 2. BRAND + ACTIVE COURT MARQUEE STRIP
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, RoyalBlueBright.copy(alpha = 0.65f), RoundedCornerShape(4.dp)),
                shape = RoundedCornerShape(4.dp),
                color = PureBlack.copy(alpha = 0.85f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        RoomiesLogoBadgeBox(size = 54.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ROOMIES ARENA",
                                fontFamily = MontserratFont,
                                fontWeight = FontWeight.Black,
                                fontSize = 21.sp,
                                letterSpacing = 0.8.sp,
                                color = PureWhite,
                                maxLines = 1
                            )
                            Text(
                                text = "${activeGym?.name ?: "Cancha Principal"} • ${fighters.size} Jugadores • ${battles.size} Partidos",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = SkewParallelogramShape,
                        color = if (isOperator) RoyalBlue else AlertRed
                    ) {
                        Text(
                            text = if (isOperator) "MESA" else "PÚBLICO",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 3. VERTICAL POSTER CAROUSEL (NBA 2K PLAY NOW / BLACKTOP STYLE FROM PHOTO 2)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                modePosters.forEachIndexed { idx, spec ->
                    Vertical2KModePoster(
                        spec = spec,
                        variantIndex = idx,
                        onClick = { onSelectMode(spec.modeKey) }
                    )
                }
            }

            // Red Floor Tick Trail (from Photo 2 bottom-left floor strip)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                val count = 12
                val gap = size.width / count
                for (i in 0 until count) {
                    val x = i * gap + 6f
                    val tick = Path().apply {
                        moveTo(x, 2f)
                        lineTo(x + gap * 0.45f, 2f)
                        lineTo(x + gap * 0.30f, size.height)
                        lineTo(x - gap * 0.15f, size.height)
                        close()
                    }
                    drawPath(
                        tick,
                        color = if (i < 7) AlertRedBright.copy(alpha = 0.85f - i * 0.08f) else RoyalBlueBright.copy(alpha = 0.35f)
                    )
                }
            }

            // 4. MyTEAM COLLECTIBLE CARDS SECTION (FROM PHOTO 1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = SkewParallelogramShape,
                    color = ArenaSurfaceElevated,
                    modifier = Modifier.border(1.5.dp, PureWhite.copy(alpha = 0.85f), SkewParallelogramShape)
                ) {
                    Text(
                        text = "MyTEAM // ESTRELLAS",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
                TextButton(onClick = {
                    onOpenRankingSubTab(RankingSubTab.LEADERBOARD)
                    onNavigateTab(ArenaTab.RANKING)
                }) {
                    Text("VER TODOS >", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                topLeaders.forEach { fighter ->
                    MyTeamMiniCollectibleCard(
                        fighter = fighter,
                        gyms = gyms,
                        onClick = { onOpenFighterPokedex(fighter.id) }
                    )
                }
            }

            // 5. QUICK ACCESS TILES
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickAccessTile(
                    title = "Registrar Jugador",
                    subtitle = "Cámara y Tarjeta",
                    icon = Icons.Filled.PersonAdd,
                    accent = RoyalBlueBright,
                    onClick = { onNavigateTab(ArenaTab.SCANNER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_quick_scanner")
                )
                QuickAccessTile(
                    title = "Centro Estadístico",
                    subtitle = "Líderes, PPG, +/-",
                    icon = Icons.Filled.BarChart,
                    accent = AlertRedBright,
                    onClick = {
                        onOpenRankingSubTab(RankingSubTab.STATS_CENTER)
                        onNavigateTab(ArenaTab.RANKING)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hub_quick_stats")
                )
            }

            // On-Fire Streak Banner
            val topStreak = fighters.maxByOrNull { it.currentStreak }
            if (topStreak != null && topStreak.currentStreak > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AlertRedBright.copy(alpha = 0.7f), CutTileShape),
                    shape = CutTileShape,
                    color = ArenaSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CutBadgeShape, color = AlertRedBright) {
                            Icon(
                                imageVector = Icons.Filled.Whatshot,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.padding(6.dp).size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ON FIRE: ${topStreak.name.uppercase()} (${topStreak.currentStreak}W SEGUIDAS)",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showGymsSheet) {
        ModalBottomSheet(onDismissRequest = { showGymsSheet = false }, containerColor = ArenaSurface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("GIMNASIOS Y MEDALLAS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = TextPrimary)
                    if (isOperator) {
                        OutlinedButton(onClick = { showCreateGymDialog = true }, shape = CutBadgeShape) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nueva Sede", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                        }
                    }
                }
                gyms.forEach { gym ->
                    val selected = gym.id == selectedGymId
                    val gymColor = Color(gym.accentColorHex)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CutTileShape)
                            .border(if (selected) 1.5.dp else 1.dp, if (selected) RoyalBlueBright else ArenaBorder, CutTileShape)
                            .clickable(enabled = isOperator) {
                                onSelectGym(gym.id)
                                showGymsSheet = false
                            },
                        color = if (selected) RoyalBlue.copy(alpha = 0.22f) else ArenaSurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = gymColor, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(gym.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text("${gym.badgeName} (${gym.badgeCode})", style = MaterialTheme.typography.bodyMedium, color = gymColor)
                                }
                            }
                            if (selected) {
                                Surface(shape = CutBadgeShape, color = RoyalBlueBright) {
                                    Text("ACTIVA", style = MaterialTheme.typography.labelSmall, color = PureWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showCreateGymDialog) {
        HubCreateGymDialog(
            onDismiss = { showCreateGymDialog = false },
            onCreate = { name, badgeName, code, hex ->
                onCreateGym(name, badgeName, code, hex)
                showCreateGymDialog = false
            }
        )
    }
}

@Composable
private fun Menu2KTopTile(
    title: String,
    icon: ImageVector,
    isActive: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .width(96.dp)
            .height(60.dp)
            .border(
                1.dp,
                if (isActive) PureWhite else ArenaBorder,
                RoundedCornerShape(2.dp)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(2.dp),
        color = if (isActive) PureWhite else Color(0xFF0A0D14)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) RoyalBlue else accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontFamily = MontserratFont,
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                color = if (isActive) PureBlack else PureWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun Vertical2KModePoster(
    spec: ModePosterSpec,
    variantIndex: Int,
    onClick: () -> Unit
) {
    val bgColor = if (spec.isLightPoster) PureWhite else Color(0xFF0D2F73)
    Surface(
        modifier = Modifier
            .width(136.dp)
            .height(206.dp)
            .border(
                1.5.dp,
                if (spec.isLightPoster) PureWhite else RoyalBlueBright.copy(alpha = 0.8f),
                RoundedCornerShape(3.dp)
            )
            .clickable(onClick = onClick)
            .testTag(spec.testTag),
        shape = RoundedCornerShape(3.dp),
        color = bgColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            PosterDiagonalBackdrop(
                primaryColor = RoyalBlueBright,
                stripeColor = spec.stripeColor,
                isLightPoster = spec.isLightPoster,
                variantIndex = variantIndex,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(2.dp),
                        color = if (spec.isLightPoster) PureBlack else PureWhite.copy(alpha = 0.14f)
                    ) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.padding(5.dp).size(16.dp)
                        )
                    }
                    Text(
                        text = if (spec.isLightPoster) "QUICK" else "2K MODE",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = if (spec.isLightPoster) RoyalBlue else ElectricCyan
                    )
                }

                Column {
                    Text(
                        text = spec.line1,
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 23.sp,
                        lineHeight = 23.sp,
                        color = if (spec.isLightPoster) PureBlack else PureWhite
                    )
                    Text(
                        text = spec.line2,
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        lineHeight = 20.sp,
                        color = if (spec.isLightPoster) RoyalBlue else spec.stripeColor
                    )
                }

                Text(
                    text = spec.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = if (spec.isLightPoster) Color(0xFF334155) else TextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MyTeamMiniCollectibleCard(
    fighter: FighterEntity,
    gyms: List<GymEntity>,
    onClick: () -> Unit
) {
    val accent = teamAccentColor(fighter.team)
    val ovr = DomainUtils.calculateOvr(fighter.level, fighter.wins, fighter.losses)
    val earnedBadges = DomainUtils.parseBadgeIds(fighter.earnedBadgeIds)
    val xpProgress = DomainUtils.xpIntoCurrentLevel(fighter.xp).toFloat() / DomainUtils.XP_PER_LEVEL.toFloat()
    val stars = fighter.level.coerceIn(1, 5)
    val archCode = fighter.archetype.take(2).uppercase()

    Surface(
        modifier = Modifier
            .width(166.dp)
            .border(1.8.dp, accent, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .testTag("myteam_card_${fighter.id}"),
        shape = RoundedCornerShape(4.dp),
        color = PureBlack
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            MyTeamStarburstBackdrop(
                accent = accent,
                modifier = Modifier.matchParentSize()
            )
            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                // Upper portrait + top-right shield & vertical badge slots (Photo 1 style)
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        FighterAvatar(
                            fighter = fighter,
                            size = 104.dp,
                            cornerRadius = 4.dp,
                            borderWidth = 1.5.dp
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            OvrShieldBadge(ovr = ovr, accent = accent, subLabel = archCode)
                            gyms.take(4).forEach { gym ->
                                val has = earnedBadges.contains(gym.id)
                                Box(
                                    modifier = Modifier
                                        .size(width = 16.dp, height = 10.dp)
                                        .background(if (has) Color(gym.accentColorHex) else ArenaSurfaceElevated)
                                        .border(0.7.dp, if (has) PureWhite else ArenaBorder)
                                )
                            }
                        }
                    }

                    // Skewed Parallelogram Stat Pill overlapping bottom-left
                    SkewedStatPill(
                        valueText = "${fighter.xp}",
                        accent = accent,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(top = 86.dp)
                    )
                }

                // Bold Nameplate right-aligned / high contrast
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = fighter.team.replace("TEAM ", ""),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = accent,
                        maxLines = 1
                    )
                    Text(
                        text = fighter.name.uppercase(),
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End
                    )
                }

                HorizontalDivider(color = accent.copy(alpha = 0.65f), thickness = 1.dp)

                // LVL + 5 Stars Row (Photo 1 style)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LVL ${fighter.level}",
                        fontFamily = MontserratFont,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = PureWhite
                    )
                    Row {
                        for (s in 1..5) {
                            Icon(
                                imageVector = if (s <= stars) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = null,
                                tint = if (s <= stars) HpWarningAmber else TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                // Segmented XP bar at bottom
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("XP", style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = TextSecondary)
                    SegmentedXpBar(progress = xpProgress, fillColor = HpWarningAmber)
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CutTileShape)
            .border(1.dp, ArenaBorder, CutTileShape)
            .clickable(onClick = onClick),
        shape = CutTileShape,
        color = ArenaSurfaceElevated
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CutBadgeShape, color = accent.copy(alpha = 0.22f)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.padding(7.dp).size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = PureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun HubCreateGymDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var badgeName by remember { mutableStateOf("") }
    var badgeCode by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFF2563EBL) }
    val palette = listOf(0xFF2563EBL, 0xFF60A5FAL, 0xFFEF4444L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = { Text("NUEVO GIMNASIO / CANCHA", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la cancha") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlueBright,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = badgeName,
                    onValueChange = { badgeName = it },
                    label = { Text("Nombre de la medalla") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlueBright,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                OutlinedTextField(
                    value = badgeCode,
                    onValueChange = { badgeCode = it.take(4) },
                    label = { Text("Código (3-4 letras)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlueBright,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    palette.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(if (selectedColor == hex) 2.5.dp else 0.dp, PureWhite, CircleShape)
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
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite)
            ) {
                Text("Crear Sede")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
