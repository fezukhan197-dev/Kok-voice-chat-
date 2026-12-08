package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WineBar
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RoomEntity
import com.example.data.local.RoomMemberEntity
import com.example.data.local.UserEntity
import com.example.data.repository.KokRepository
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.UserAvatarView
import com.example.ui.theme.KokDeepNavy
import com.example.ui.theme.KokErrorCoral
import com.example.ui.theme.KokNeonCyan
import com.example.ui.theme.KokRoyalBlue
import com.example.ui.theme.KokSuccessEmerald
import com.example.ui.theme.KokSurfaceBorder
import com.example.ui.theme.KokSurfaceCard
import com.example.ui.theme.KokSurfaceElevated
import com.example.ui.theme.KokTextMuted
import com.example.ui.theme.KokTextSecondary
import com.example.ui.theme.KokWarningAmber

data class GiftCatalogItem(
    val id: String,
    val name: String,
    val priceCoins: Long,
    val icon: ImageVector,
    val accent: Color,
    val category: GiftCategoryTab = GiftCategoryTab.GIFT,
    val badge: GiftCornerBadge = GiftCornerBadge.NONE,
    val isGetAction: Boolean = false
)

val kokGiftCatalog = listOf(
    // Gift Tab
    GiftCatalogItem("recharge_benefits", "Recharge Benefits", 1_000L, Icons.Filled.MonetizationOn, Color(0xFFFFC107), GiftCategoryTab.GIFT, isGetAction = true),
    GiftCatalogItem("fireworks", "Fireworks", 20_000L, Icons.Filled.Flare, Color(0xFFE040FB), GiftCategoryTab.GIFT, GiftCornerBadge.JACKPOT),
    GiftCatalogItem("flute", "Flute", 4_000L, Icons.Filled.MusicNote, Color(0xFFFFD54F), GiftCategoryTab.GIFT),
    GiftCatalogItem("astral_arrow", "Astral Arrow", 1_000_000L, Icons.Filled.Bolt, Color(0xFFFF80AB), GiftCategoryTab.GIFT, GiftCornerBadge.NEW_TAG),
    GiftCatalogItem("royal_knights", "Royal Knights", 3_000_000L, Icons.Filled.Shield, Color(0xFFFF5252), GiftCategoryTab.GIFT),
    GiftCatalogItem("golden_lotus", "Golden Lotus", 10_000L, Icons.Filled.LocalFlorist, Color(0xFFFFCA28), GiftCategoryTab.GIFT),
    GiftCatalogItem("knights_gift", "Knight's Gift", 2_000_000L, Icons.Filled.CardGiftcard, Color(0xFFFFAB40), GiftCategoryTab.GIFT),
    GiftCatalogItem("diya", "Diya", 1_000_000L, Icons.Filled.Whatshot, Color(0xFFFFB74D), GiftCategoryTab.GIFT),

    // Lucky Tab
    GiftCatalogItem("lucky_gold_coin", "Lucky Gold Coin", 500L, Icons.Filled.MonetizationOn, Color(0xFFFFD54F), GiftCategoryTab.LUCKY, GiftCornerBadge.DIAMOND),
    GiftCatalogItem("golden_dice", "Golden Dice", 2_000L, Icons.Filled.Casino, Color(0xFF40C4FF), GiftCategoryTab.LUCKY, GiftCornerBadge.JACKPOT),
    GiftCatalogItem("jeweled_chalice", "Jeweled Chalice", 40_000L, Icons.Filled.WineBar, Color(0xFFFFC107), GiftCategoryTab.LUCKY, GiftCornerBadge.JACKPOT),
    GiftCatalogItem("pirate_chest", "Pirate Treasure", 400_000L, Icons.Filled.AutoAwesome, Color(0xFFFFAB00), GiftCategoryTab.LUCKY, GiftCornerBadge.JACKPOT),
    GiftCatalogItem("captains_spyglass", "Captain's Spyglass", 100_000L, Icons.Filled.Explore, Color(0xFF80D8FF), GiftCategoryTab.LUCKY, GiftCornerBadge.NEW_TAG),
    GiftCatalogItem("captains_tricorn", "Captain's Tricorn", 25_000L, Icons.Filled.WorkspacePremium, Color(0xFFFF8A65), GiftCategoryTab.LUCKY, GiftCornerBadge.DIAMOND),
    GiftCatalogItem("mariners_compass", "Mariner's Compass", 20_000L, Icons.Filled.Explore, Color(0xFF64FFDA), GiftCategoryTab.LUCKY, GiftCornerBadge.DIAMOND),
    GiftCatalogItem("ship_bottle", "Ship in a Bottle", 200_000L, Icons.Filled.DirectionsBoat, Color(0xFF4FC3F7), GiftCategoryTab.LUCKY, GiftCornerBadge.JACKPOT),

    // Lucky firut Tab
    GiftCatalogItem("fruit_cherry", "Lucky Cherry", 10_000L, Icons.Filled.LocalFlorist, Color(0xFFFF5252), GiftCategoryTab.LUCKY_FRUIT, GiftCornerBadge.JACKPOT),
    GiftCatalogItem("fruit_watermelon", "Golden Melon", 50_000L, Icons.Filled.Stars, Color(0xFF69F0AE), GiftCategoryTab.LUCKY_FRUIT, GiftCornerBadge.JACKPOT),
    GiftCatalogItem("fruit_crown_apple", "Jackpot Apple", 100_000L, Icons.Filled.WorkspacePremium, Color(0xFFFFD740), GiftCategoryTab.LUCKY_FRUIT, GiftCornerBadge.NEW_TAG),
    GiftCatalogItem("fruit_burger", "Chef Feast", 250_000L, Icons.Filled.AutoAwesome, Color(0xFFFFAB40), GiftCategoryTab.LUCKY_FRUIT, GiftCornerBadge.DIAMOND),

    // Relationship Tab
    GiftCatalogItem("pink_rose", "Pink Rose", 600_000L, Icons.Filled.LocalFlorist, Color(0xFFFF4081), GiftCategoryTab.RELATIONSHIP, GiftCornerBadge.HEART),
    GiftCatalogItem("love_first_sight", "Love at First Sight", 4_000_000L, Icons.Filled.Favorite, Color(0xFFFF80AB), GiftCategoryTab.RELATIONSHIP, GiftCornerBadge.HEART),
    GiftCatalogItem("rose_romance", "Rose Romance", 1_500_000L, Icons.Filled.LocalFlorist, Color(0xFFFFCC80), GiftCategoryTab.RELATIONSHIP, GiftCornerBadge.HEART),
    GiftCatalogItem("swan_lake", "Crystal Swan Lake", 3_000_000L, Icons.Filled.Castle, Color(0xFFF48FB1), GiftCategoryTab.RELATIONSHIP, GiftCornerBadge.HEART),
    GiftCatalogItem("music_box", "music box", 1_000_000L, Icons.Filled.MusicNote, Color(0xFFCE93D8), GiftCategoryTab.RELATIONSHIP, GiftCornerBadge.HEART),
    GiftCatalogItem("blooming_love", "Blooming Love", 2_000_000L, Icons.Filled.Favorite, Color(0xFFFFAB91), GiftCategoryTab.RELATIONSHIP, GiftCornerBadge.HEART),
    GiftCatalogItem("castle_gift_box", "castle gift box", 3_000_000L, Icons.Filled.Castle, Color(0xFFF06292), GiftCategoryTab.RELATIONSHIP, GiftCornerBadge.HEART),
    GiftCatalogItem("love_fireworks", "love fireworks", 400_000L, Icons.Filled.Flare, Color(0xFFFF4081), GiftCategoryTab.RELATIONSHIP, GiftCornerBadge.HEART),

    // Nation Tab
    GiftCatalogItem("nation_india", "Taj Crown", 500_000L, Icons.Filled.Castle, Color(0xFFFF9800), GiftCategoryTab.NATION, GiftCornerBadge.CROWN),
    GiftCatalogItem("nation_desert", "Arabian Falcon", 800_000L, Icons.Filled.Public, Color(0xFF4CAF50), GiftCategoryTab.NATION, GiftCornerBadge.CROWN),
    GiftCatalogItem("nation_lantern", "Royal Lantern", 300_000L, Icons.Filled.Whatshot, Color(0xFF26C6DA), GiftCategoryTab.NATION),
    GiftCatalogItem("nation_drum", "Festival Drum", 150_000L, Icons.Filled.MusicNote, Color(0xFFFFD54F), GiftCategoryTab.NATION),

    // Aristocracy Tab
    GiftCatalogItem("kok_carnival", "KOK carnival", 1_000_000L, Icons.Filled.AutoAwesome, Color(0xFFFFD54F), GiftCategoryTab.ARISTOCRACY, GiftCornerBadge.CROWN),
    GiftCatalogItem("kok_rocket", "KOK rocket", 1_200_000L, Icons.Filled.RocketLaunch, Color(0xFFFF8A65), GiftCategoryTab.ARISTOCRACY, GiftCornerBadge.CROWN),
    GiftCatalogItem("glory_uniform", "glory uniform", 400_000L, Icons.Filled.Shield, Color(0xFFFFCA28), GiftCategoryTab.ARISTOCRACY, GiftCornerBadge.CROWN),
    GiftCatalogItem("fireworks_castle", "fireworks castle", 600_000L, Icons.Filled.Castle, Color(0xFFB388FF), GiftCategoryTab.ARISTOCRACY, GiftCornerBadge.CROWN),
    GiftCatalogItem("annual_trophy", "annual trophy", 800_000L, Icons.Filled.WorkspacePremium, Color(0xFFFFB300), GiftCategoryTab.ARISTOCRACY, GiftCornerBadge.CROWN),
    GiftCatalogItem("pk_king", "PK king", 1_000_000L, Icons.Filled.Bolt, Color(0xFF40C4FF), GiftCategoryTab.ARISTOCRACY, GiftCornerBadge.CROWN),
    GiftCatalogItem("scepter", "scepter", 400_000L, Icons.Filled.Stars, Color(0xFFFFE57F), GiftCategoryTab.ARISTOCRACY, GiftCornerBadge.CROWN),
    GiftCatalogItem("glory_trophy", "glory trophy", 600_000L, Icons.Filled.WorkspacePremium, Color(0xFFFFD54F), GiftCategoryTab.ARISTOCRACY, GiftCornerBadge.CROWN)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftBoxBottomSheet(
    room: RoomEntity,
    currentUserCoins: Long,
    members: List<RoomMemberEntity>,
    onDismiss: () -> Unit,
    onSendGift: (gift: GiftCatalogItem, quantity: Int, recipientName: String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(GiftCategoryTab.GIFT) }
    val filteredGifts = remember(selectedCategory) {
        kokGiftCatalog.filter { it.category == selectedCategory }
    }
    var selectedGift by remember { mutableStateOf(kokGiftCatalog.first()) }
    var selectedQuantity by remember { mutableIntStateOf(1) }
    var showQuantityMenu by remember { mutableStateOf(false) }
    var selectedRecipient by remember { mutableStateOf("All Stage") }

    val nextMilestone = RoomEntity.ROCKET_MILESTONES.firstOrNull { it > room.rocketCoins }
        ?: RoomEntity.ROCKET_MILESTONES.last()
    val rocketFraction = (room.rocketCoins.toFloat() / nextMilestone.toFloat()).coerceIn(0f, 1f)
    val totalCost = selectedGift.priceCoins * selectedQuantity
    val canAfford = currentUserCoins >= totalCost

    val giftSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = giftSheetState,
        containerColor = Color(0xFF0A0B0F),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Category Tabs: Gift | Lucky | Lucky firut | Relationship | Nation | Aristocracy + Bag Icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GiftCategoryTab.entries.forEach { tab ->
                        val isActive = selectedCategory == tab
                        Text(
                            text = tab.label,
                            fontSize = if (isActive) 15.5.sp else 14.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isActive) Color.White else Color(0xFF7B7E8A),
                            modifier = Modifier
                                .clickable {
                                    selectedCategory = tab
                                    kokGiftCatalog.firstOrNull { it.category == tab }?.let {
                                        selectedGift = it
                                    }
                                }
                                .padding(vertical = 6.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Filled.Backpack,
                    contentDescription = "Gift Backpack",
                    tint = Color(0xFF9EA2B0),
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(20.dp)
                )
            }

            // Compact Recipient + Rocket progress bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val options = listOf("All Stage") + members.map { it.username }.distinct()
                    options.forEach { target ->
                        val chosen = selectedRecipient == target
                        Surface(
                            onClick = { selectedRecipient = target },
                            shape = RoundedCornerShape(50),
                            color = if (chosen) Color(0xFF282616) else Color(0xFF171920),
                            border = BorderStroke(
                                1.dp,
                                if (chosen) Color(0xFFF6DF34) else Color(0xFF2B2E3A)
                            )
                        ) {
                            Text(
                                text = target,
                                fontSize = 11.sp,
                                color = if (chosen) Color(0xFFF6DF34) else Color(0xFFB4B8C4),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "🚀 Lv.${room.rocketLevel} (${(rocketFraction * 100).toInt()}%)",
                    fontSize = 11.sp,
                    color = KokNeonCyan,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // 4-Column Gift Grid matching reference screenshots
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(276.dp)
            ) {
                items(filteredGifts, key = { it.id }) { gift ->
                    val isSelected = selectedGift.id == gift.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) {
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF242110), Color(0xFF18160B))
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.clickable { selectedGift = gift }
                                } else {
                                    Modifier.clickable { selectedGift = gift }
                                }
                            )
                            .testTag("gift_item_${gift.id}")
                    ) {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(12.dp),
                            border = if (isSelected) BorderStroke(1.2.dp, Color(0xFF9C8926)) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    GiftArtworkThumbnail(
                                        giftId = gift.id,
                                        fallbackIcon = gift.icon,
                                        accent = gift.accent,
                                        category = gift.category
                                    )

                                    when (gift.badge) {
                                        GiftCornerBadge.NEW_TAG -> {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFFE65100)
                                            ) {
                                                Text(
                                                    text = "New",
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        GiftCornerBadge.HEART -> {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = Color(0xFFE94057)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Favorite,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier
                                                        .padding(2.dp)
                                                        .size(9.dp)
                                                )
                                            }
                                        }
                                        GiftCornerBadge.CROWN -> {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = Color(0xFFD49617)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.WorkspacePremium,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier
                                                        .padding(2.dp)
                                                        .size(9.dp)
                                                )
                                            }
                                        }
                                        GiftCornerBadge.DIAMOND -> {
                                            Icon(
                                                imageVector = Icons.Filled.Diamond,
                                                contentDescription = null,
                                                tint = Color(0xFF40E0D0),
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        GiftCornerBadge.JACKPOT -> {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = Color(0xFF00897B)
                                            ) {
                                                Text(
                                                    text = "JACKPOT",
                                                    fontSize = 6.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFE0F2F1),
                                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        GiftCornerBadge.NONE -> Unit
                                    }

                                    if (gift.isGetAction) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFFF6DF34),
                                            modifier = Modifier.align(Alignment.BottomCenter)
                                        ) {
                                            Text(
                                                text = "Get",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF7A3800),
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = gift.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )

                                if (!gift.isGetAction) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MonetizationOn,
                                            contentDescription = null,
                                            tint = Color(0xFF7D8292),
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = gift.priceCoins.toString(),
                                            fontSize = 10.sp,
                                            color = Color(0xFF9EA2B0),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Inline Quantity Picker Strip (avoids nested Popup window inside ModalBottomSheet)
            if (showQuantityMenu) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF171922),
                        border = BorderStroke(1.dp, Color(0xFF333645))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(1, 5, 10, 99).forEach { qty ->
                                val activeQty = selectedQuantity == qty
                                Surface(
                                    onClick = {
                                        selectedQuantity = qty
                                        showQuantityMenu = false
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (activeQty) Color(0xFFF6DF34) else Color(0xFF232634)
                                ) {
                                    Text(
                                        text = "x$qty",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (activeQty) Color.Black else Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Footer Bar: Coin Balance + Split [^ Qty | Yellow Send] Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFC107),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Stars,
                                contentDescription = null,
                                tint = Color(0xFF7A4B00),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = KokRepository.formatMillions(currentUserCoins),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFF9EA2B0),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Split [^ 1 | Send] Button
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF14161D),
                    border = BorderStroke(1.2.dp, Color(0xFFF6DF34))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            modifier = Modifier
                                .clickable { showQuantityMenu = !showQuantityMenu }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowUp,
                                contentDescription = "Select Quantity",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = selectedQuantity.toString(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }

                        Surface(
                            onClick = {
                                if (canAfford) {
                                    showQuantityMenu = false
                                    coroutineScope.launch {
                                        try {
                                            giftSheetState.hide()
                                        } finally {
                                            onSendGift(selectedGift, selectedQuantity, selectedRecipient)
                                        }
                                    }
                                }
                            },
                            color = if (canAfford) Color(0xFFF6DF34) else Color(0xFF5A5425),
                            shape = RoundedCornerShape(topEnd = 50.dp, bottomEnd = 50.dp),
                            modifier = Modifier.testTag("send_gift_confirm_button")
                        ) {
                            Text(
                                text = if (canAfford) "Send" else "Low Coins",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canAfford) Color.Black else Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameRewardDialog(
    currentCoins: Long,
    onDismiss: () -> Unit,
    onClaimGameReward: (title: String, coinsWon: Long) -> Unit,
    onShareIcebreaker: (String) -> Unit
) {
    val rewardPool = remember {
        listOf(
            1_000_000L to "Lucky Mic Spin (+1M)",
            2_000_000L to "Neon Star Chest (+2M)",
            3_000_000L to "Rocket Fuel Jackpot (+3M)",
            5_000_000L to "Royal Diamond Win (+5M)"
        )
    }
    val prompts = remember {
        listOf(
            "Icebreaker: What song have you had on repeat all week?",
            "Voice Challenge: Tell a 15-second story without saying 'and'!",
            "Rapid Fire: Headphones or Studio Speakers?"
        )
    }
    var spinCount by remember { mutableIntStateOf(0) }
    var lastRewardText by remember { mutableStateOf("Tap Spin & Win to earn bonus coins for Gifts & Rocket!") }
    var lastRewardCoins by remember { mutableLongStateOf(0L) }
    val spinRotation by animateFloatAsState(
        targetValue = spinCount * 360f,
        animationSpec = tween(durationMillis = 550),
        label = "reward_wheel_spin"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KokSurfaceCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Casino, contentDescription = null, tint = KokWarningAmber)
                Text("Game Reward Hub")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = KokSurfaceElevated,
                    border = BorderStroke(1.dp, KokWarningAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Wallet Balance", style = MaterialTheme.typography.labelSmall, color = KokTextSecondary)
                            Text(
                                text = "${KokRepository.formatMillions(currentCoins)} Coins",
                                style = MaterialTheme.typography.titleMedium,
                                color = KokWarningAmber
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Stars,
                            contentDescription = null,
                            tint = KokNeonCyan,
                            modifier = Modifier
                                .size(34.dp)
                                .rotate(spinRotation)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = KokDeepNavy,
                    border = BorderStroke(1.dp, KokSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (lastRewardCoins > 0) "+${KokRepository.formatMillions(lastRewardCoins)} Won!" else "Spin Lucky Reward",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (lastRewardCoins > 0) KokSuccessEmerald else KokNeonCyan
                        )
                        Text(
                            text = lastRewardText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KokTextSecondary
                        )
                    }
                }

                GradientPrimaryButton(
                    onClick = {
                        spinCount += 1
                        val (coins, title) = rewardPool.random()
                        lastRewardCoins = coins
                        lastRewardText = title
                        onClaimGameReward(title, coins)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("spin_game_reward_button")
                ) {
                    Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Spin & Win Coins", style = MaterialTheme.typography.labelLarge)
                }

                Surface(
                    onClick = { onShareIcebreaker("[Game Prompt] ${prompts.random()}") },
                    shape = RoundedCornerShape(12.dp),
                    color = KokSurfaceElevated,
                    border = BorderStroke(1.dp, KokSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Drop Voice Icebreaker in Chat",
                        style = MaterialTheme.typography.labelLarge,
                        color = KokNeonCyan,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = KokNeonCyan)
            }
        }
    )
}

@Composable
fun MemberActionDialog(
    target: RoomMemberEntity,
    isCurrentUserAdmin: Boolean,
    isCurrentUserOwner: Boolean,
    onDismiss: () -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onToggleHostMute: (String) -> Unit,
    onToggleAdminRole: (String) -> Unit,
    onKickMember: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KokSurfaceCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UserAvatarView(username = target.username, avatarUri = target.avatarUri, size = 44.dp)
                Column {
                    Text(target.username, style = MaterialTheme.typography.titleLarge)
                    Text("ID: ${target.userId} • ${target.role}", style = MaterialTheme.typography.labelSmall, color = KokNeonCyan)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = {
                        onDismiss()
                        onOpenUserProfile(target.userId)
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = KokSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "View Profile",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                if (isCurrentUserAdmin && target.role != RoomMemberEntity.ROLE_OWNER) {
                    Surface(
                        onClick = {
                            onToggleHostMute(target.userId)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = KokSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.MicOff, contentDescription = null, tint = KokWarningAmber)
                            Text(
                                text = if (target.isMutedByHost) "Allow Member Mic" else "Mute Member",
                                color = Color.White
                            )
                        }
                    }

                    if (isCurrentUserOwner) {
                        Surface(
                            onClick = {
                                onToggleAdminRole(target.userId)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = KokSurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = KokNeonCyan)
                                Text(
                                    text = if (target.role == RoomMemberEntity.ROLE_ADMIN) "Remove Admin" else "Make Admin",
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            onKickMember(target.userId)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = KokErrorCoral.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.PersonRemove, contentDescription = null, tint = KokErrorCoral)
                            Text("Remove from Room", color = KokErrorCoral)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = KokTextSecondary)
            }
        }
    )
}

@Composable
fun InviteFriendsDialog(
    roomName: String,
    otherUsers: List<UserEntity>,
    onDismiss: () -> Unit,
    onInviteUser: (String) -> Unit
) {
    var inviteIdInput by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KokSurfaceCard,
        title = { Text("Invite to $roomName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = inviteIdInput,
                    onValueChange = { inviteIdInput = it },
                    label = { Text("Enter User ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (otherUsers.isNotEmpty()) {
                    Text("Registered Users", style = MaterialTheme.typography.labelMedium, color = KokTextSecondary)
                    otherUsers.take(5).forEach { user ->
                        Surface(
                            onClick = {
                                onInviteUser(user.userId)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = KokSurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatarView(username = user.username, avatarUri = user.avatarUri, size = 34.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.username, style = MaterialTheme.typography.labelLarge, color = Color.White)
                                    Text("ID: ${user.userId}", style = MaterialTheme.typography.labelSmall, color = KokNeonCyan)
                                }
                                Text("Invite", color = KokNeonCyan, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (inviteIdInput.isNotBlank()) {
                        onInviteUser(inviteIdInput.trim())
                        onDismiss()
                    }
                }
            ) {
                Text("Send Invite", color = KokNeonCyan)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = KokTextSecondary)
            }
        }
    )
}
