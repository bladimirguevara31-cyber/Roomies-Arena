package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CloudConfig
import com.example.data.CloudProvider
import com.example.data.UserRole
import com.example.ui.theme.AlertRedBright
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MontserratFont
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TopArenaBar(
    userRole: UserRole,
    cloudConfig: CloudConfig,
    isFirestoreActive: Boolean = false,
    onToggleRoleQuick: () -> Unit,
    onOpenCloudAndBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOperator = userRole == UserRole.OPERATOR
    val isCloudConnected = isFirestoreActive || (cloudConfig.provider != CloudProvider.LOCAL && cloudConfig.endpointUrl.isNotBlank())

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PureBlack
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                RoyalBlue.copy(alpha = 0.22f),
                                ArenaSurface,
                                PureBlack
                            )
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        RoomiesLogoBadgeBox(size = 44.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ROOMIES ARENA",
                                    fontFamily = MontserratFont,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    letterSpacing = 0.6.sp,
                                    color = PureWhite,
                                    maxLines = 1
                                )
                                Surface(
                                    shape = CutBadgeShape,
                                    color = RoyalBlueBright
                                ) {
                                    Text(
                                        text = "2K",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "v2.1",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AlertRedBright,
                                    fontSize = 10.sp
                                )
                                Text("•", color = TextMuted, fontSize = 10.sp)
                                Icon(
                                    imageVector = if (isCloudConnected) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                    contentDescription = null,
                                    tint = if (isCloudConnected) ElectricCyan else TextMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = when {
                                        isFirestoreActive -> "FIRESTORE"
                                        isCloudConnected -> cloudConfig.provider.name
                                        else -> "LOCAL"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCloudConnected) ElectricCyan else TextMuted,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CutBadgeShape)
                                .border(
                                    1.dp,
                                    if (isOperator) RoyalBlueBright else AlertRedBright,
                                    CutBadgeShape
                                )
                                .clickable(onClick = onToggleRoleQuick)
                                .testTag("role_switch_chip"),
                            color = if (isOperator) RoyalBlue.copy(alpha = 0.30f) else ArenaSurfaceElevated,
                            shape = CutBadgeShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isOperator) Icons.Filled.Shield else Icons.Filled.Public,
                                    contentDescription = "Rol activo",
                                    tint = if (isOperator) ElectricCyan else AlertRedBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isOperator) "MESA" else "PÚBLICO",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = PureWhite
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenCloudAndBackup,
                            modifier = Modifier.testTag("backup_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Conexión Cloud y Respaldo",
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }
            // Signature 2K Royal Blue + Red Broadcast Divider Line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                Box(modifier = Modifier.weight(3f).fillMaxHeight().background(RoyalBlueBright))
                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(AlertRedBright))
            }
        }
    }
}

@Composable
fun CloudAndBackupDialog(
    userRole: UserRole,
    cloudConfig: CloudConfig,
    signedInEmail: String? = null,
    onDismiss: () -> Unit,
    onSwitchRole: (UserRole, String) -> Boolean,
    onSaveCloudConfig: (CloudConfig) -> Unit,
    onPushToCloud: () -> Unit,
    onPullFromCloud: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onSignOut: () -> Unit = {}
) {
    var selectedProvider by remember { mutableStateOf(cloudConfig.provider) }
    var endpointUrl by remember { mutableStateOf(cloudConfig.endpointUrl) }
    var apiKey by remember { mutableStateOf(cloudConfig.apiKey) }
    var autoSync by remember { mutableStateOf(cloudConfig.autoSync) }
    var operatorPin by remember { mutableStateOf(cloudConfig.operatorPin) }
    var pinEntry by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "CONEXIÓN CLOUD, MESA Y RESPALDO",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Role & PIN Section
                Text(
                    text = "ROL DE ACCESO",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoleChoiceChip(
                        label = "Modo Mesa",
                        selected = userRole == UserRole.OPERATOR,
                        onClick = {
                            if (userRole != UserRole.OPERATOR) {
                                onSwitchRole(UserRole.OPERATOR, pinEntry)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    RoleChoiceChip(
                        label = "Modo Público",
                        selected = userRole == UserRole.PUBLIC,
                        onClick = { onSwitchRole(UserRole.PUBLIC, "") },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (userRole == UserRole.PUBLIC && cloudConfig.operatorPin.isNotBlank()) {
                    OutlinedTextField(
                        value = pinEntry,
                        onValueChange = { pinEntry = it.take(8) },
                        label = { Text("Ingresa PIN de Mesa") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalBlueBright,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
                OutlinedTextField(
                    value = operatorPin,
                    onValueChange = { operatorPin = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("PIN opcional para Modo Mesa") },
                    placeholder = { Text("Vacío = sin bloqueo") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlueBright,
                        unfocusedBorderColor = ArenaBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                HorizontalDivider(color = ArenaBorder)

                if (!signedInEmail.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, RoyalBlueBright.copy(alpha = 0.6f), CutBadgeShape),
                        color = RoyalBlue.copy(alpha = 0.16f),
                        shape = CutBadgeShape
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "FIREBASE FIRESTORE CONECTADO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                            }
                            Text(
                                text = signedInEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onSignOut()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sign_out_button"),
                                shape = CutBadgeShape
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    tint = AlertRedBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cerrar sesión", color = AlertRedBright, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    HorizontalDivider(color = ArenaBorder)
                }

                // 2. Cloud Provider (storageService)
                Text(
                    text = "CAPA DE DATOS (storageService)",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Text(
                    text = if (!signedInEmail.isNullOrBlank()) {
                        "Sincronización automática activa con Firebase Firestore."
                    } else {
                        cloudConfig.syncStatusLabel
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CloudProvider.entries.forEach { provider ->
                        RoleChoiceChip(
                            label = provider.name,
                            selected = selectedProvider == provider,
                            onClick = { selectedProvider = provider },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (selectedProvider != CloudProvider.LOCAL) {
                    OutlinedTextField(
                        value = endpointUrl,
                        onValueChange = { endpointUrl = it },
                        label = {
                            Text(
                                if (selectedProvider == CloudProvider.SUPABASE) "Supabase URL"
                                else "Firebase Realtime DB URL"
                            )
                        },
                        placeholder = {
                            Text(
                                if (selectedProvider == CloudProvider.SUPABASE) "https://xyz.supabase.co"
                                else "https://mi-proyecto.firebaseio.com"
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalBlueBright,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = {
                            Text(
                                if (selectedProvider == CloudProvider.SUPABASE) "Supabase Anon Key"
                                else "Firebase Auth Token / API Key"
                            )
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalBlueBright,
                            unfocusedBorderColor = ArenaBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auto-sincronizar cambios", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Switch(
                            checked = autoSync,
                            onCheckedChange = { autoSync = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = RoyalBlueBright)
                        )
                    }
                }

                Button(
                    onClick = {
                        onSaveCloudConfig(
                            cloudConfig.copy(
                                provider = selectedProvider,
                                endpointUrl = endpointUrl,
                                apiKey = apiKey,
                                autoSync = autoSync,
                                operatorPin = operatorPin
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Guardar Ajustes Cloud / PIN", style = MaterialTheme.typography.labelLarge)
                }

                if (!signedInEmail.isNullOrBlank() || (selectedProvider != CloudProvider.LOCAL && endpointUrl.isNotBlank())) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPushToCloud,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Sync, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Subir", color = ElectricCyan, style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = onPullFromCloud,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Bajar", color = ElectricCyan, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                HorizontalDivider(color = ArenaBorder)

                // 3. Offline JSON Export / Import
                Text(
                    text = "RESPALDO MANUAL (JSON)",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
                Button(
                    onClick = {
                        onDismiss()
                        onExportJson()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_backup_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaSurfaceElevated, contentColor = PureWhite),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exportar Respaldo (JSON)", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onImportJson()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_backup_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp), tint = ElectricCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Importar Respaldo", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = TextSecondary)
            }
        }
    )
}

@Composable
fun PinPromptDialog(
    onDismiss: () -> Unit,
    onConfirmPin: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ArenaSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = AlertRedBright)
                Spacer(modifier = Modifier.width(8.dp))
                Text("PIN DE MESA / OPERADOR", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = TextPrimary)
            }
        },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it.filter { ch -> ch.isDigit() }.take(6) },
                label = { Text("PIN de desbloqueo") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBlueBright,
                    unfocusedBorderColor = ArenaBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirmPin(pin) },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueBright, contentColor = PureWhite)
            ) {
                Text("Desbloquear", style = MaterialTheme.typography.labelLarge)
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
private fun RoleChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .border(
                1.dp,
                if (selected) RoyalBlueBright else ArenaBorder,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        color = if (selected) RoyalBlue.copy(alpha = 0.25f) else ArenaSurfaceElevated,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) PureWhite else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        )
    }
}
