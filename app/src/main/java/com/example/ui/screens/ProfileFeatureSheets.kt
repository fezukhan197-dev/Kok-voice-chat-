package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.data.repository.KokRepository
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.KokDeepNavy
import com.example.ui.theme.KokElectricViolet
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber

enum class ProfileFeatureSheetType {
    ARISTOCRACY,
    MEDAL,
    STORE,
    SVIP,
    LEVEL,
    PROP_WAREHOUSE,
    LOVE_HOUSE,
    CP_LEVEL,
    FAMILY,
    COLLECTION_HALL,
    NAMEPLATE,
    CUSTOMER_SERVICE,
    LANGUAGE,
    FEEDBACK
}

@Composable
fun ProfileQuickActionArtwork(kind: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(40.dp)) {
        val w = size.width
        val h = size.height
        when (kind) {
            0 -> {
                // Gold Wallet with green cash & floating gold coin
                drawRoundRect(
                    color = Color(0xFF4CAF50),
                    topLeft = Offset(w * 0.24f, h * 0.14f),
                    size = Size(w * 0.56f, h * 0.30f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300))),
                    radius = w * 0.14f,
                    center = Offset(w * 0.36f, h * 0.22f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFD98200))),
                    topLeft = Offset(w * 0.16f, h * 0.30f),
                    size = Size(w * 0.68f, h * 0.54f),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )
                drawRoundRect(
                    color = Color(0xFFFFE57F),
                    topLeft = Offset(w * 0.54f, h * 0.48f),
                    size = Size(w * 0.32f, h * 0.20f),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
                drawCircle(Color(0xFF8D4800), radius = 2.5.dp.toPx(), center = Offset(w * 0.66f, h * 0.58f))
            }
            1 -> {
                // Aristocracy Golden Eagle Head Crest
                val eagle = Path().apply {
                    moveTo(w * 0.20f, h * 0.34f)
                    quadraticTo(w * 0.48f, h * 0.10f, w * 0.80f, h * 0.36f)
                    lineTo(w * 0.68f, h * 0.44f)
                    quadraticTo(w * 0.82f, h * 0.54f, w * 0.68f, h * 0.64f)
                    lineTo(w * 0.46f, h * 0.84f)
                    lineTo(w * 0.24f, h * 0.66f)
                    close()
                }
                drawPath(
                    eagle,
                    brush = Brush.linearGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFB300), Color(0xFF9C5E00)))
                )
                drawLine(Color(0xFF5A3000), Offset(w * 0.42f, h * 0.42f), Offset(w * 0.62f, h * 0.46f), 2.2.dp.toPx(), StrokeCap.Round)
            }
            2 -> {
                // Laurel Crown Medal
                drawCircle(
                    color = Color(0xFFFFB300),
                    radius = w * 0.36f,
                    center = Offset(w * 0.50f, h * 0.52f),
                    style = Stroke(width = 4.dp.toPx())
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), Color(0xFFE69100))),
                    radius = w * 0.27f,
                    center = Offset(w * 0.50f, h * 0.52f)
                )
                val crown = Path().apply {
                    moveTo(w * 0.34f, h * 0.60f)
                    lineTo(w * 0.34f, h * 0.44f)
                    lineTo(w * 0.43f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.36f)
                    lineTo(w * 0.57f, h * 0.50f)
                    lineTo(w * 0.66f, h * 0.44f)
                    lineTo(w * 0.66f, h * 0.60f)
                    close()
                }
                drawPath(crown, Color(0xFF7A3B00))
            }
            else -> {
                // Golden Storefront Awning & Counter
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFCA28), Color(0xFFAA6300))),
                    topLeft = Offset(w * 0.16f, h * 0.36f),
                    size = Size(w * 0.68f, h * 0.48f),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                // Awning stripes
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFA000))),
                    topLeft = Offset(w * 0.12f, h * 0.18f),
                    size = Size(w * 0.76f, h * 0.22f),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
                drawRect(Color(0xFF5D3400), topLeft = Offset(w * 0.26f, h * 0.54f), size = Size(w * 0.48f, h * 0.22f))
            }
        }
    }
}

@Composable
fun SvipEmblemCrest(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Pedestal disk
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF3E2E22), Color(0xFF140D08))),
                topLeft = Offset(w * 0.12f, h * 0.78f),
                size = Size(w * 0.76f, h * 0.18f)
            )
            // Diamond-Shield Body
            val shield = Path().apply {
                moveTo(w * 0.22f, h * 0.14f)
                lineTo(w * 0.78f, h * 0.14f)
                lineTo(w * 0.88f, h * 0.38f)
                lineTo(w * 0.50f, h * 0.84f)
                lineTo(w * 0.12f, h * 0.38f)
                close()
            }
            drawPath(
                shield,
                brush = Brush.linearGradient(listOf(Color(0xFFFFF8B0), Color(0xFFFFCA28), Color(0xFF9C5E00)))
            )
            drawPath(shield, Color(0xFFFFF59D), style = Stroke(width = 2.dp.toPx()))
        }
        Text(
            text = "S",
            style = TextStyle(
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFD54F)))
            ),
            modifier = Modifier.offset(y = (-6).dp)
        )
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color(0xFFB71C1C),
            border = BorderStroke(1.dp, Color(0xFFFFD54F)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        ) {
            Text(
                text = "SVIP",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 8.sp),
                color = Color(0xFFFFF59D),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
fun LevelEmblemShield(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawOval(
                brush = Brush.verticalGradient(listOf(Color(0xFF283446), Color(0xFF0E141E))),
                topLeft = Offset(w * 0.12f, h * 0.78f),
                size = Size(w * 0.76f, h * 0.18f)
            )
            val shield = Path().apply {
                moveTo(w * 0.20f, h * 0.14f)
                lineTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.80f, h * 0.14f)
                quadraticTo(w * 0.80f, h * 0.62f, w * 0.50f, h * 0.84f)
                quadraticTo(w * 0.20f, h * 0.62f, w * 0.20f, h * 0.14f)
                close()
            }
            drawPath(
                shield,
                brush = Brush.linearGradient(listOf(Color(0xFFFFF6A8), Color(0xFFFFC107), Color(0xFF7D4B00)))
            )
            drawPath(shield, Color(0xFFFFF8E1), style = Stroke(width = 2.dp.toPx()))
            val innerTri = Path().apply {
                moveTo(w * 0.34f, h * 0.30f)
                lineTo(w * 0.66f, h * 0.30f)
                lineTo(w * 0.50f, h * 0.62f)
                close()
            }
            drawPath(innerTri, Color(0xFF261700))
            val innerGem = Path().apply {
                moveTo(w * 0.38f, h * 0.33f)
                lineTo(w * 0.62f, h * 0.33f)
                lineTo(w * 0.50f, h * 0.56f)
                close()
            }
            drawPath(innerGem, brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFA000))))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileFeatureDetailSheet(
    sheetType: ProfileFeatureSheetType,
    user: UserEntity,
    currentLanguage: String,
    activeNameplate: String,
    onSelectLanguage: (String) -> Unit,
    onSelectNameplate: (String) -> Unit,
    onPurchaseVip: (targetTier: String, costCoins: Long) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var feedbackText by remember { mutableStateOf("") }
    var supportInput by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E182A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (sheetType) {
                ProfileFeatureSheetType.SVIP -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SvipEmblemCrest(modifier = Modifier.size(48.dp))
                        Column {
                            Text("VIP & SVIP Privileges", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFD54F))
                            Text("Current Tier: ${if (user.vipTier == UserEntity.VIP_NONE) "Standard" else user.vipTier}", style = MaterialTheme.typography.labelMedium, color = KokTextSecondary)
                        }
                    }
                    ProfileVipSetupCard(user = user, onPurchaseVip = onPurchaseVip)
                }

                ProfileFeatureSheetType.LEVEL -> {
                    val userLevel = when {
                        user.coins >= 1_000_000_000_000_000L -> 50
                        user.coins >= 1_000_000_000_000L -> 35
                        user.coins >= 100_000_000L -> 20
                        else -> 8
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LevelEmblemShield(modifier = Modifier.size(48.dp))
                        Column {
                            Text("Wealth & Charm Level", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text("Level $userLevel • ${KokRepository.formatMillions(user.coins)} Coins", style = MaterialTheme.typography.labelMedium, color = KokNeonCyan)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF142238),
                        border = BorderStroke(1.dp, Color(0xFF2D4B73)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Progress to Level ${userLevel + 1}", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            LinearProgressIndicator(
                                progress = { 0.82f },
                                color = KokWarningAmber,
                                trackColor = KokDeepNavy,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                            )
                            Text("Unlocked: Gold Entry Crest, Priority Room Seat & High-Limit Game Access.", style = MaterialTheme.typography.bodySmall, color = KokTextSecondary)
                        }
                    }
                }

                ProfileFeatureSheetType.ARISTOCRACY -> {
                    Text("Aristocracy Titles", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFD54F))
                    listOf(
                        Triple("Baron Crest", "10M Coins", "VIP Seat Glow + Custom Intro"),
                        Triple("Duke Eagle", "25M Coins", "SVIP Gold Crest + Priority Entry"),
                        Triple("Emperor Crown", "100M Coins", "Exclusive Golden Aura & Room Frame")
                    ).forEach { (title, cost, perk) ->
                        Surface(
                            onClick = {
                                when (title) {
                                    "Baron Crest" -> onPurchaseVip(UserEntity.VIP_GOLD, 10_000_000L)
                                    else -> onPurchaseVip(UserEntity.VIP_SVIP, 25_000_000L)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF152238),
                            border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Text(perk, style = MaterialTheme.typography.bodySmall, color = KokTextSecondary)
                                }
                                StatusPill(cost, KokWarningAmber.copy(alpha = 0.2f), KokWarningAmber)
                            }
                        }
                    }
                }

                ProfileFeatureSheetType.MEDAL -> {
                    Text("Honors & Medals", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFD54F))
                    listOf(
                        "Founder Badge" to "Verified KOK Voice Chat Member",
                        "Room Legend" to "Host & speak in live voice rooms",
                        "High Roller" to "Play Greedy Pro, Lucky Pro & Rocket Crash X"
                    ).forEach { (name, desc) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF152238),
                            border = BorderStroke(1.dp, KokSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = KokWarningAmber)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = KokTextSecondary)
                                }
                                StatusPill("Unlocked", KokSuccessEmerald.copy(alpha = 0.22f), KokSuccessEmerald)
                            }
                        }
                    }
                }

                ProfileFeatureSheetType.STORE, ProfileFeatureSheetType.PROP_WAREHOUSE -> {
                    val isWarehouse = sheetType == ProfileFeatureSheetType.PROP_WAREHOUSE
                    Text(
                        text = if (isWarehouse) "Prop Warehouse" else "KOK Luxury Store",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    listOf(
                        Triple("Royal Gold Avatar Frame", "Equipped", Color(0xFFFFD54F)),
                        Triple("Cosmic Greedy Ride", "Owned", Color(0xFF9C6BFF)),
                        Triple("Dragon Treasure Aura", "Owned", Color(0xFFFF5252))
                    ).forEach { (item, status, accent) ->
                        Surface(
                            onClick = {
                                onShowMessage("$item active on your profile!")
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF152238),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                StatusPill(status, accent.copy(alpha = 0.22f), accent)
                            }
                        }
                    }
                }

                ProfileFeatureSheetType.LOVE_HOUSE, ProfileFeatureSheetType.CP_LEVEL -> {
                    Text(
                        text = if (sheetType == ProfileFeatureSheetType.LOVE_HOUSE) "Love House" else "CP Level",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFFF80AB)
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF191B36),
                        border = BorderStroke(1.dp, Color(0xFFE040FB).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("CP Partner Slot Open", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text(
                                text = "Send gifts in Voice Rooms to build CP Affinity & unlock shared Love House rings!",
                                style = MaterialTheme.typography.bodySmall,
                                color = KokTextSecondary
                            )
                        }
                    }
                }

                ProfileFeatureSheetType.FAMILY -> {
                    Text("KOK Family & Clan", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFAB40))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF172236),
                        border = BorderStroke(1.dp, Color(0xFFFF9100).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Clan: KOK Royal Family", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text("Room ID: ${user.userId} • Active Voice Squad", style = MaterialTheme.typography.bodySmall, color = KokNeonCyan)
                        }
                    }
                }

                ProfileFeatureSheetType.COLLECTION_HALL -> {
                    Text("Collection Hall", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFD54F))
                    Text(
                        text = "Showcase your rare room gifts, Dragon Chest jackpots, and VIP collectibles.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KokTextSecondary
                    )
                }

                ProfileFeatureSheetType.NAMEPLATE -> {
                    Text("Select Nameplate", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    listOf("India Royal Gold", "Cosmic Neon", "Dragon Emperor").forEach { plate ->
                        val selected = activeNameplate == plate
                        Surface(
                            onClick = {
                                onSelectNameplate(plate)
                                onShowMessage("Nameplate set to $plate")
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) KokRoyalBlue.copy(alpha = 0.25f) else Color(0xFF152238),
                            border = BorderStroke(1.dp, if (selected) KokNeonCyan else KokSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(plate, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                if (selected) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = KokSuccessEmerald)
                                }
                            }
                        }
                    }
                }

                ProfileFeatureSheetType.CUSTOMER_SERVICE -> {
                    Text("Customer Service", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    StatusPill("Support Status: Offline (24h Ticket)", Color.White.copy(alpha = 0.14f), Color.White)
                    OutlinedTextField(
                        value = supportInput,
                        onValueChange = { supportInput = it },
                        label = { Text("Describe your issue (ID: ${user.userId})") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GradientPrimaryButton(
                        onClick = {
                            if (supportInput.isNotBlank()) {
                                onShowMessage("Support ticket submitted for ID ${user.userId}!")
                                onDismiss()
                            } else {
                                onShowMessage("Please write your message first.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Send Support Ticket")
                    }
                }

                ProfileFeatureSheetType.LANGUAGE -> {
                    Text("App Language", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    listOf("English", "हिन्दी (Hindi)", "Hinglish").forEach { lang ->
                        val chosen = currentLanguage == lang
                        Surface(
                            onClick = {
                                onSelectLanguage(lang)
                                onShowMessage("Language switched to $lang")
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (chosen) KokRoyalBlue.copy(alpha = 0.28f) else Color(0xFF152238),
                            border = BorderStroke(1.dp, if (chosen) KokNeonCyan else KokSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(lang, color = Color.White, style = MaterialTheme.typography.titleSmall)
                                if (chosen) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = KokSuccessEmerald)
                            }
                        }
                    }
                }

                ProfileFeatureSheetType.FEEDBACK -> {
                    Text("Send Feedback", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    OutlinedTextField(
                        value = feedbackText,
                        onValueChange = { feedbackText = it },
                        label = { Text("Share suggestions for KOK Voice Chat") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GradientPrimaryButton(
                        onClick = {
                            if (feedbackText.isNotBlank()) {
                                onShowMessage("Thank you for your feedback!")
                                onDismiss()
                            } else {
                                onShowMessage("Please type feedback before sending.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Submit Feedback")
                    }
                }
            }
        }
    }
}
