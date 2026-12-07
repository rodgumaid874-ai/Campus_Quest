package com.rod.campusquest.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.rod.campusquest.data.ShopItem
import com.rod.campusquest.ui.QuestViewModel
import com.rod.campusquest.ui.components.SectionHeader
import com.rod.campusquest.ui.components.VendingAnimation
import com.rod.campusquest.ui.theme.QuestGold
import com.rod.campusquest.ui.theme.QuestMaroon
import com.rod.campusquest.ui.theme.QuestMaroonDeep

// SHOP SCREEN: ECONOMY & REWARDS
@Composable
fun ShopScreen(viewModel: QuestViewModel) {

    // --- DATA STATE OBSERVERS ---
    val coins by viewModel.totalCoins.collectAsState()
    val lastItem by viewModel.lastPurchasedItemIcon.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // --- 1. WALLET CARD ---
            item(span = { GridItemSpan(maxLineSpan) }) {
                WalletCard(coins = coins)
            }

            // --- 2. SECTION HEADER ---
            item(span = { GridItemSpan(maxLineSpan) }) {
                SectionHeader(
                    title = "Campus treats",
                    subtitle = "Spend coins on rewards for your explorer",
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            // --- 3. SHOP GRID ---
            items(viewModel.shopItems) { item ->
                RewardCard(
                    item = item,
                    currentCoins = coins,
                    onBuy = { viewModel.buyItem(item) }
                )
            }
        }

        // --- 4. VENDING MACHINE OVERLAY (Visual Feedback) ---
        lastItem?.let { icon ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f)
            ) {
                VendingAnimation(icon = icon)
            }
        }
    }
}

@Composable
private fun WalletCard(coins: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(QuestMaroon, QuestMaroonDeep)
                )
            )
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🪙", fontSize = 24.sp)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Your wallet",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.72f)
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$coins",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "coins",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }

            Surface(
                color = QuestGold.copy(alpha = 0.16f),
                shape = CircleShape
            ) {
                Text(
                    text = "Shop",
                    style = MaterialTheme.typography.labelSmall,
                    color = QuestGold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

// UI HELPER: REWARD CARD
@Composable
fun RewardCard(item: ShopItem, currentCoins: Int, onBuy: () -> Unit) {

    val canAfford = currentCoins >= item.price

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(item.icon, fontSize = 34.sp)
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )


            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🪙", fontSize = 10.sp)
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${item.price}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = QuestGold
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "coins",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onBuy,
                enabled = canAfford,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(
                    text = if (canAfford) "Buy" else "Need ${item.price - currentCoins}",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
