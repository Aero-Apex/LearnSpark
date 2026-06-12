package com.learnspark.app.ui.shop

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.learnspark.app.R
import com.learnspark.app.domain.model.*
import com.learnspark.app.ui.components.BottomTab
import com.learnspark.app.ui.components.LearnSparkBottomNav
import com.learnspark.app.ui.components.SparkyMascotWithPrefs
import com.learnspark.app.ui.theme.SparkColors
import com.learnspark.app.util.clickableWithSound
import com.learnspark.app.util.playTapSound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    vm: ShopViewModel,
    onBack: () -> Unit,
    onTabSelect: (BottomTab) -> Unit,
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Wardrobe, 1 = SparkPass

    val coins by vm.coins.collectAsState()
    val xp by vm.xp.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedTab == 0)
                            stringResource(R.string.customize_sparky)
                        else
                            stringResource(R.string.sparkpass),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { playTapSound(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clip(RoundedCornerShape(50))
                            .background(SparkColors.GreenDark)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🪙", fontSize = 16.sp)
                        Text("$coins", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Text("💎", fontSize = 16.sp)
                        Text("$xp", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SparkColors.Green)
            )
        },
        bottomBar = {
            LearnSparkBottomNav(
                currentTab = BottomTab.SHOP,
                onTabSelect = onTabSelect
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Tab Header
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = SparkColors.Green,
                contentColor = Color.White,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { playTapSound(); selectedTab = 0 },
                    text = { Text(stringResource(R.string.customize_sparky), fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { playTapSound(); selectedTab = 1 },
                    text = { Text(stringResource(R.string.sparkpass), fontWeight = FontWeight.Bold) }
                )
            }

            if (selectedTab == 0) {
                WardrobeContent(vm)
            } else {
                SparkPassContent(vm)
            }
        }
    }
}

@Composable
private fun localizedItemTitle(item: CustomItem): String {
    return when (item.id) {
        "outfit_none" -> stringResource(R.string.item_outfit_none)
        "outfit_hoodie" -> stringResource(R.string.item_outfit_hoodie)
        "outfit_detective" -> stringResource(R.string.item_outfit_detective)
        "outfit_headphones" -> stringResource(R.string.item_outfit_headphones)
        "outfit_hussar" -> stringResource(R.string.item_outfit_hussar)
        "outfit_super" -> stringResource(R.string.item_outfit_super)
        "outfit_wizard" -> stringResource(R.string.item_outfit_wizard)
        "acc_none" -> stringResource(R.string.item_acc_none)
        "acc_glasses" -> stringResource(R.string.item_acc_glasses)
        "acc_party" -> stringResource(R.string.item_acc_party)
        "acc_headset" -> stringResource(R.string.item_acc_headset)
        "acc_crown" -> stringResource(R.string.item_acc_crown)
        else -> item.defaultTitle
    }
}

@Composable
private fun WardrobeContent(vm: ShopViewModel) {
    val equippedOutfit by vm.equippedOutfit.collectAsState()
    val equippedAcc by vm.equippedAcc.collectAsState()
    val ownedOutfits by vm.ownedOutfits.collectAsState()
    val ownedAccs by vm.ownedAccs.collectAsState()

    var categoryTab by remember { mutableStateOf(ShopCategory.OUTFIT) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Preview Box
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            color = SparkColors.GreenSoft,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SparkyMascotWithPrefs(
                    prefs = vm.prefs,
                    mascotSize = 160
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.customize_equipped),
                    style = MaterialTheme.typography.labelLarge,
                    color = SparkColors.GreenDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Category Sub-tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryButton(
                text = stringResource(R.string.customize_outfits),
                selected = categoryTab == ShopCategory.OUTFIT,
                onClick = { categoryTab = ShopCategory.OUTFIT },
                modifier = Modifier.weight(1f)
            )
            CategoryButton(
                text = stringResource(R.string.customize_accessories),
                selected = categoryTab == ShopCategory.ACCESSORY,
                onClick = { categoryTab = ShopCategory.ACCESSORY },
                modifier = Modifier.weight(1f)
            )
        }

        val itemsToDisplay = if (categoryTab == ShopCategory.OUTFIT) {
            ShopData.outfits
        } else {
            ShopData.accessories
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 100.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(itemsToDisplay, key = { it.id }) { item ->
                val isOwned = if (item.category == ShopCategory.OUTFIT) {
                    item.id in ownedOutfits
                } else {
                    item.id in ownedAccs
                }
                val isEquipped = if (item.category == ShopCategory.OUTFIT) {
                    item.id == equippedOutfit
                } else {
                    item.id == equippedAcc
                }

                ShopItemCard(
                    item = item,
                    isOwned = isOwned,
                    isEquipped = isEquipped,
                    onBuy = { vm.buyItem(item) },
                    onEquip = { vm.equip(item) }
                )
            }
        }
    }
}

@Composable
private fun CategoryButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) SparkColors.Green else SparkColors.Outline
    val textColor = if (selected) Color.White else SparkColors.TextLight
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickableWithSound(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = textColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ShopItemCard(
    item: CustomItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    onBuy: () -> Unit,
    onEquip: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isEquipped) SparkColors.GreenSoft else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(SparkColors.Outline.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(item.emojiOrIcon, fontSize = 36.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = localizedItemTitle(item),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(Modifier.height(12.dp))

            when {
                isEquipped -> {
                    FilledTonalButton(
                        onClick = { playTapSound() },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = SparkColors.Green),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Check, null, tint = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.customize_equipped), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                isOwned -> {
                    OutlinedButton(
                        onClick = { playTapSound(); onEquip() },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SparkColors.Green),
                        border = BorderStroke(1.dp, SparkColors.Green),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.customize_equip), fontWeight = FontWeight.Bold)
                    }
                }
                item.isSparkPassExclusive -> {
                    Surface(
                        color = SparkColors.Gold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Star, null, tint = SparkColors.Gold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.sparkpass), color = SparkColors.GoldDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                else -> {
                    Button(
                        onClick = { playTapSound(); onBuy() },
                        colors = ButtonDefaults.buttonColors(containerColor = SparkColors.Gold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🪙 ${item.costCoins}", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SparkPassContent(vm: ShopViewModel) {
    val lvl by vm.sparkPassLevel.collectAsState()
    val claimed by vm.sparkPassClaimed.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            // Season Header Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SparkColors.Gold,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🌟", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.sparkpass_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = stringResource(R.string.sparkpass_progress, lvl),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(16.dp))

                    // Progress Bar
                    LinearProgressIndicator(
                        progress = { lvl / 50f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color.White,
                        trackColor = SparkColors.GoldDark.copy(alpha = 0.4f)
                    )

                    Spacer(Modifier.height(16.dp))

                    if (lvl < 50) {
                        ElevatedButton(
                            onClick = { playTapSound(); vm.buySparkPassLevel() },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = Color.White,
                                contentColor = SparkColors.GoldDark
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.shop_buy_next_level, 50),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        Surface(
                            color = SparkColors.Green,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.sparkpass_max_level),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(
                    text = stringResource(R.string.sparkpass_rewards),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = SparkColors.GreenDark,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
            }
        }

        // Rewards Milestones using gorgeous LazyColumn items
        items(SparkPassData.levels, key = { it.level }) { reward ->
            val isUnlocked = lvl >= reward.level
            val isClaimed = reward.rewardId in claimed

            val rewardTitle = when (reward.type) {
                RewardType.COINS -> stringResource(R.string.shop_coins_bonus, reward.amountOrItemId.toIntOrNull() ?: 0)
                else -> {
                    val customObj = ShopData.getItem(reward.amountOrItemId)
                    if (customObj != null) localizedItemTitle(customObj) else reward.title
                }
            }

            RewardMilestoneCard(
                reward = reward,
                localizedTitle = rewardTitle,
                isUnlocked = isUnlocked,
                isClaimed = isClaimed,
                onClaim = { vm.claimSparkPassReward(reward.level) }
            )
        }
    }
}

@Composable
private fun RewardMilestoneCard(
    reward: SparkPassReward,
    localizedTitle: String,
    isUnlocked: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit,
) {
    val borderColor = when {
        isClaimed -> SparkColors.Green
        isUnlocked -> SparkColors.Gold
        else -> SparkColors.Outline
    }
    val bgColor = when {
        isClaimed -> SparkColors.GreenSoft.copy(alpha = 0.4f)
        isUnlocked -> SparkColors.Gold.copy(alpha = 0.1f)
        else -> MaterialTheme.colorScheme.surface
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) SparkColors.Gold else SparkColors.Outline.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(reward.iconEmoji, fontSize = 28.sp)
            }
            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stringResource(R.string.sparkpass_level)} ${reward.level}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SparkColors.Muted
                )
                Text(
                    text = localizedTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            when {
                isClaimed -> {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Claimed",
                        tint = SparkColors.Green,
                        modifier = Modifier.size(36.dp)
                    )
                }
                isUnlocked -> {
                    Button(
                        onClick = { playTapSound(); onClaim() },
                        colors = ButtonDefaults.buttonColors(containerColor = SparkColors.Green),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.sparkpass_claim), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = SparkColors.Muted,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
