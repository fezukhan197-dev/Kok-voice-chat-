package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.RoomEntity
import com.example.data.local.UserEntity
import com.example.ui.theme.KokDeepNavy
import com.example.ui.theme.KokElectricViolet
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokGradients
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokWarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KokBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        border = BorderStroke(1.5.dp, KokGradients.accentCyanPurple),
        color = KokDeepNavy
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_kok_hero),
            contentDescription = stringResource(R.string.cd_brand_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun UserAvatarView(
    username: String,
    avatarUri: String?,
    size: Dp = 48.dp,
    onlineStatus: String? = null,
    isSpeaking: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (isSpeaking) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(pulseScale)
                    .border(2.dp, KokNeonCyan.copy(alpha = 0.85f), CircleShape)
            )
        }

        val initial = username.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "K"
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isSpeaking) 3.dp else 0.dp)
                .clip(CircleShape)
                .background(KokGradients.primaryBrand)
                .border(
                    width = if (isSpeaking) 2.dp else 1.2.dp,
                    color = if (isSpeaking) KokNeonCyan else KokSurfaceBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!avatarUri.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = stringResource(R.string.cd_user_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = (size.value * 0.4f).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }
        }

        if (onlineStatus != null) {
            val dotColor = when (onlineStatus) {
                UserEntity.STATUS_ONLINE -> KokSuccessEmerald
                UserEntity.STATUS_BUSY -> KokWarningAmber
                else -> KokTextMuted
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size * 0.28f).coerceAtLeast(10.dp))
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(2.dp, KokDeepNavy, CircleShape)
            )
        }
    }
}

@Composable
fun RoomCoverView(
    coverUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    when (coverUri) {
        null, "", RoomEntity.COVER_STUDIO -> {
            Image(
                painter = painterResource(id = R.drawable.img_cover_studio),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        RoomEntity.COVER_LOFI -> {
            Image(
                painter = painterResource(id = R.drawable.img_cover_lofi),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        RoomEntity.COVER_STAGE -> {
            Image(
                painter = painterResource(id = R.drawable.img_cover_stage),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        else -> {
            AsyncImage(
                model = coverUri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
    }
}

@Composable
fun GradientPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    brush: Brush = KokGradients.primaryBrand,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        contentColor = Color.White,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = if (enabled) brush else Brush.horizontalGradient(
                        listOf(KokRoyalBlue.copy(alpha = 0.35f), KokElectricViolet.copy(alpha = 0.35f))
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun formatRelativeTime(timestamp: Long): String {
    val diff = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    val mins = diff / 60_000L
    val hours = diff / 3_600_000L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}

fun formatClockTime(timestamp: Long): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
}
