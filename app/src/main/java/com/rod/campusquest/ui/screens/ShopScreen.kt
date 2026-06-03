package com.rod.campusquest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.rod.campusquest.data.ShopItem
import com.rod.campusquest.ui.QuestViewModel
import com.rod.campusquest.ui.components.VendingAnimation


// SHOP SCREEN: ECONOMY & REWARDS
@Composable
fun ShopScreen(viewModel: QuestViewModel) {

    // --- DATA STATE OBSERVERS ---
    val coins by viewModel.totalCoins.collectAsState()
    val lastItem by viewModel.lastPurchasedItemIcon.collectAsState()


    // --- THEME CONSTANTS ---
    val softRose = Color(0xFFD48B8B)



    // MAIN LAYOUT (LAYERED STACK)

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F9F7))
                .padding(16.dp)
        ) {

            // --- 1. WALLET HEADER (Status Readout) ---
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("💰", fontSize = 40.sp)

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Your Wallet",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Text(
                            text = "$coins Coins",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFDAA520)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Campus Treats",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(12.dp))


            // --- 2. SHOP GRID (Resource Catalog) ---
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(viewModel.shopItems) { item ->
                    RewardCard(
                        item = item,
                        currentCoins = coins,
                        themeColor = softRose,
                        // Dispatches to the transaction logic in ViewModel
                        onBuy = { viewModel.buyItem(item) }
                    )
                }
            }
        }


        // --- 3. VENDING MACHINE OVERLAY (Visual Feedback) ---
        /**
         * This layer acts as a visual interrupt that triggers whenever
         * a purchase transaction successfully completes.
         */
        lastItem?.let { icon ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f) // Ensures overlay is on top of the Grid
            ) {
                VendingAnimation(icon = icon)
            }
        }
    }
}


// UI HELPER: REWARD CARD
@Composable
fun RewardCard(item: ShopItem, currentCoins: Int, themeColor: Color, onBuy: () -> Unit) {

    // Predicate logic to check resource availability
    val canAfford = currentCoins >= item.price

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (canAfford) 1f else 0.6f),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Color(0xFFF0F4F0), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(item.icon, fontSize = 36.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            Text(
                text = "${item.price} Coins",
                color = Color(0xFFDAA520),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onBuy,
                enabled = canAfford,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canAfford) themeColor else Color.Gray
                )
            ) {
                Text(
                    text = if (canAfford) "Buy" else "Locked",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        }
    }
}