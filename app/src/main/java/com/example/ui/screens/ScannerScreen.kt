package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.data.GymEntity
import com.example.data.ImageProcessor
import com.example.ui.ScannerUiState
import com.example.ui.components.FighterAvatar
import com.example.ui.components.OfficialFighterCard
import com.example.ui.components.teamAccentColor
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ArenaSurfaceHighest
import com.example.ui.theme.CalleAccent
import com.example.ui.theme.CustomTeamAccent
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HpGreen
import com.example.ui.theme.RoomiesAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScannerScreen(
    scannerState: ScannerUiState,
    customTeams: List<String>,
    gyms: List<GymEntity>,
    onNameChange: (String) -> Unit,
    onSelectTeam: (String, Boolean) -> Unit,
    onCustomTeamNameChange: (String) -> Unit,
    onSelectArchetype: (String) -> Unit,
    onSelectFilter: (String) -> Unit,
    onPhotoReady: (Uri) -> Unit,
    onRegisterFighter: () -> Unit,
    onClearLastCard: () -> Unit,
    onGoToArena: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var cameraDeniedMessage by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            pendingCameraUri?.let { onPhotoReady(it) }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraDeniedMessage = false
            val (uri, _) = ImageProcessor.createTempCameraUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraDeniedMessage = true
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { onPhotoReady(it) }
    }

    val launchCamera: () -> Unit = {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            cameraDeniedMessage = false
            val (uri, _) = ImageProcessor.createTempCameraUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = null,
                        tint = HpGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "ESCÁNER DE COMBATIENTE",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "Registro en vivo con recorte editorial y ficha LVL 1",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Show newly generated official fighter card if just registered
            AnimatedVisibility(visible = scannerState.lastRegisteredFighter != null) {
                scannerState.lastRegisteredFighter?.let { created ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = HpGreen.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, HpGreen, RoundedCornerShape(10.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = HpGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "¡TARJETA OFICIAL GENERADA EN CANCHA!",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = HpGreen
                                )
                            }
                        }

                        OfficialFighterCard(
                            fighter = created,
                            gyms = gyms
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onClearLastCard,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Registrar otro", color = TextPrimary)
                            }
                            Button(
                                onClick = onGoToArena,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("scanner_go_to_arena_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HpGreen,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SportsBasketball,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ir a la Arena", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Camera + Photo Preview & Filter Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = ArenaSurface
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. FOTO DE IDENTIDAD (RECORTE 1:1 AUTOMÁTICO)",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val activeTeam = if (scannerState.isCustomTeam) {
                                scannerState.customTeamName.ifBlank { "CUSTOM" }
                            } else scannerState.selectedTeam

                            val previewFighter = FighterEntity(
                                id = "preview",
                                name = scannerState.name.ifBlank { "NUEVO" },
                                team = activeTeam,
                                archetype = scannerState.archetype,
                                photoPath = scannerState.processedPhotoPath,
                                filterMode = scannerState.filterMode
                            )
                            FighterAvatar(
                                fighter = previewFighter,
                                size = 96.dp,
                                cornerRadius = 12.dp,
                                borderWidth = 2.5.dp
                            )
                            if (scannerState.isProcessingPhoto) {
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = HpGreen,
                                        modifier = Modifier.size(28.dp),
                                        strokeWidth = 3.dp
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = launchCamera,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("camera_capture_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HpGreen,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = "Tomar foto con cámara",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cámara en Vivo", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("gallery_pick_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoLibrary,
                                    contentDescription = "Subir desde galería",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Subir de Galería",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan
                                )
                            }
                        }
                    }

                    if (cameraDeniedMessage) {
                        Text(
                            text = "Permiso de cámara denegado. Puedes usar \"Subir de Galería\" o habilitar la cámara en Ajustes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CalleAccent
                        )
                    }

                    // Filter Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "FILTRO EDITORIAL AUTOMÁTICO",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isBw = scannerState.filterMode == DomainUtils.FILTER_BW_EDITORIAL
                            FilterOptionButton(
                                title = "B&N Alto Contraste",
                                subtitle = "Editorial (Defecto)",
                                selected = isBw,
                                accent = TextPrimary,
                                onClick = { onSelectFilter(DomainUtils.FILTER_BW_EDITORIAL) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_bw_button")
                            )
                            FilterOptionButton(
                                title = "Color Nítido",
                                subtitle = "Cancha HD",
                                selected = !isBw,
                                accent = ElectricCyan,
                                onClick = { onSelectFilter(DomainUtils.FILTER_COLOR_CRISP) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_color_button")
                            )
                        }
                    }
                }
            }

            // Fighter Info Form
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArenaBorder, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = ArenaSurface
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. DATOS DEL COMBATIENTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )

                    OutlinedTextField(
                        value = scannerState.name,
                        onValueChange = onNameChange,
                        label = { Text("Nombre o Apodo en cancha") },
                        placeholder = { Text("Ej. Leo \"El Rayo\"") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fighter_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HpGreen,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = HpGreen,
                            unfocusedLabelColor = TextSecondary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Team Selection
                    Text(
                        text = "BANDO / EQUIPO",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TeamChoiceChip(
                            label = DomainUtils.TEAM_ROOMIES,
                            selected = !scannerState.isCustomTeam && scannerState.selectedTeam == DomainUtils.TEAM_ROOMIES,
                            accent = RoomiesAccent,
                            onClick = { onSelectTeam(DomainUtils.TEAM_ROOMIES, false) },
                            modifier = Modifier.testTag("team_roomies_chip")
                        )
                        TeamChoiceChip(
                            label = DomainUtils.TEAM_CALLE,
                            selected = !scannerState.isCustomTeam && scannerState.selectedTeam == DomainUtils.TEAM_CALLE,
                            accent = CalleAccent,
                            onClick = { onSelectTeam(DomainUtils.TEAM_CALLE, false) },
                            modifier = Modifier.testTag("team_calle_chip")
                        )
                        customTeams.forEach { teamName ->
                            TeamChoiceChip(
                                label = teamName,
                                selected = !scannerState.isCustomTeam && scannerState.selectedTeam == teamName,
                                accent = CustomTeamAccent,
                                onClick = { onSelectTeam(teamName, false) }
                            )
                        }
                        TeamChoiceChip(
                            label = "+ Otro Equipo",
                            selected = scannerState.isCustomTeam,
                            accent = CustomTeamAccent,
                            onClick = { onSelectTeam("", true) },
                            modifier = Modifier.testTag("team_custom_chip")
                        )
                    }

                    AnimatedVisibility(visible = scannerState.isCustomTeam) {
                        OutlinedTextField(
                            value = scannerState.customTeamName,
                            onValueChange = onCustomTeamNameChange,
                            label = { Text("Nombre del nuevo equipo") },
                            placeholder = { Text("Ej. TEAM PETARE") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_team_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CustomTeamAccent,
                                unfocusedBorderColor = ArenaBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    // Archetype Selection
                    Text(
                        text = "ARQUETIPO / ESTILO DE JUEGO",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DomainUtils.ARCHETYPES.forEach { arch ->
                            val selected = scannerState.archetype == arch
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectArchetype(arch) },
                                label = {
                                    Text(
                                        text = arch,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = ElectricCyan,
                                    containerColor = ArenaSurfaceElevated,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = ArenaBorder,
                                    selectedBorderColor = ElectricCyan
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Live LVL 1 Preview Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ArenaSurfaceElevated)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "RANGO INICIAL: NOVATO DE ASFALTO",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = "Nivel 1 • 0 XP • 0 Medallas",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = teamAccentColor(
                                if (scannerState.isCustomTeam) scannerState.customTeamName else scannerState.selectedTeam
                            ).copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "LVL 1",
                                style = MaterialTheme.typography.labelSmall,
                                color = HpGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Button(
                        onClick = onRegisterFighter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("register_fighter_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HpGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GENERAR TARJETA OFICIAL",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FilterOptionButton(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else ArenaBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) accent.copy(alpha = 0.14f) else ArenaSurfaceElevated,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun TeamChoiceChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else ArenaBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) accent.copy(alpha = 0.2f) else ArenaSurfaceElevated,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accent else TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        )
    }
}
