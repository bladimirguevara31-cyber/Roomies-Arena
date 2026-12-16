package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DomainUtils
import com.example.data.FighterEntity
import com.example.ui.theme.ArenaSurfaceHighest
import com.example.ui.theme.CalleAccent
import com.example.ui.theme.CustomTeamAccent
import com.example.ui.theme.RoomiesAccent
import java.io.File

fun teamAccentColor(team: String): Color {
    return when (team.uppercase()) {
        DomainUtils.TEAM_ROOMIES -> RoomiesAccent
        DomainUtils.TEAM_CALLE -> CalleAccent
        else -> CustomTeamAccent
    }
}

fun resolveFighterDrawableId(drawableResName: String?): Int? {
    return when (drawableResName) {
        "img_fighter_dante_1797427269592" -> R.drawable.img_fighter_dante_1797427269592
        "img_fighter_kairo_1797427269768" -> R.drawable.img_fighter_kairo_1797427269768
        "img_fighter_vega_1797427269385" -> R.drawable.img_fighter_vega_1797427269385
        "img_fighter_morro_1797427269832" -> R.drawable.img_fighter_morro_1797427269832
        else -> null
    }
}

@Composable
fun FighterAvatar(
    fighter: FighterEntity?,
    size: Dp = 64.dp,
    cornerRadius: Dp = 10.dp,
    borderWidth: Dp = 2.dp,
    overridePhotoPath: String? = null,
    overrideFilterMode: String? = null,
    modifier: Modifier = Modifier
) {
    val teamColor = if (fighter != null) teamAccentColor(fighter.team) else MaterialTheme.colorScheme.outline
    val shape = RoundedCornerShape(cornerRadius)
    val photoPath = overridePhotoPath ?: fighter?.photoPath
    val drawableId = resolveFighterDrawableId(fighter?.drawableResName)
    val filterMode = overrideFilterMode ?: fighter?.filterMode ?: DomainUtils.FILTER_BW_EDITORIAL

    val bwFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(ArenaSurfaceHighest)
            .border(borderWidth, teamColor, shape),
        contentAlignment = Alignment.Center
    ) {
        when {
            !photoPath.isNullOrBlank() && File(photoPath).exists() -> {
                AsyncImage(
                    model = File(photoPath),
                    contentDescription = fighter?.name ?: "Foto de combatiente",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            drawableId != null -> {
                Image(
                    painter = painterResource(id = drawableId),
                    contentDescription = fighter?.name ?: "Foto de combatiente",
                    contentScale = ContentScale.Crop,
                    colorFilter = if (filterMode == DomainUtils.FILTER_BW_EDITORIAL) bwFilter else null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                val initials = (fighter?.name ?: "?")
                    .split(" ")
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    .take(2)
                    .joinToString("")
                    .ifBlank { "?" }
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = teamColor
                )
            }
        }
    }
}
