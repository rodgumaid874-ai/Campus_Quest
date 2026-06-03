package com.rod.campusquest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rod.campusquest.ui.QuestViewModel


// PROFILE SCREEN: USER IDENTITY & STATS
@Composable
fun ProfileScreen(viewModel: QuestViewModel) {

    // --- GLOBAL STATE OBSERVERS ---
    val totalXp by viewModel.totalXp.collectAsState()
    val level by viewModel.userLevel.collectAsState()
    val purchases by viewModel.purchaseHistory.collectAsState()
    val allQuests by viewModel.allQuests.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userAvatar by viewModel.userAvatar.collectAsState()


    // --- LOCAL UI STATE (Dialog Handling) ---
    var showEditDialog by remember { mutableStateOf(false) }
    var originalAvatar by remember { mutableStateOf(userAvatar) }


    // --- DATA TRANSFORMATION / CALCULATIONS ---
    val totalQuestCount = allQuests.size
    val completedQuestCount = allQuests.count { it.isCompleted }
    val progress = (totalXp % 100) / 100f
    val softRose = Color(0xFFD48B8B)


    // MAIN LAYOUT STRUCTURE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9F7))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        // --- AVATAR & IDENTITY SECTION ---
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(4.dp, Color(0xFFD48B8B), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Renders the current avatar stored in ViewModel
                Text(userAvatar, fontSize = 60.sp)
            }

            // Edit Trigger (Modifies local showEditDialog state)
            IconButton(
                onClick = { showEditDialog = true },
                modifier = Modifier
                    .size(32.dp)
                    .background(softRose, CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(userName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Level $level Explorer", color = softRose, fontWeight = FontWeight.Medium)

        Spacer(modifier = Modifier.height(32.dp))


        // --- PROGRESS CARD (XP TRACKER) ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Rank Progress", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${totalXp % 100} / 100 XP", fontSize = 12.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = softRose,
                    trackColor = Color.LightGray.copy(alpha = 0.3f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))


        // --- STATISTICS ROW ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatCard("Missions", "$completedQuestCount/$totalQuestCount", softRose, Modifier.weight(1f))
            StatCard("Total XP", "$totalXp", Color(0xFFDAA520), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(32.dp))


        // --- COLLECTION / PURCHASE HISTORY ---
        Text(
            text = "Collection History",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (purchases.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color.White, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Your reward bag is empty!", color = Color.Gray)
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(purchases) { purchase ->
                    RewardItem(purchase.icon, purchase.itemName)
                }
            }
        }
    }


    // SYSTEM SETTINGS: EDIT PROFILE DIALOG
    if (showEditDialog) {
        var tempName by remember { mutableStateOf(userName) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Explorer Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Choose Avatar", style = MaterialTheme.typography.labelMedium)

                    // Avatar Selection (Immediate Live Preview Logic)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        viewModel.availableAvatars.forEach { avatar ->
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape)
                                    .background(if (userAvatar == avatar) Color(0xFFF0F4F0) else Color.Transparent)
                                    .border(
                                        width = if (userAvatar == avatar) 2.dp else 0.dp,
                                        color = Color(0xFFD48B8B),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        // Interacts with ViewModel state immediately for UI feedback
                                        viewModel.updateUserAvatar(avatar)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(avatar, fontSize = 24.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        originalAvatar = userAvatar
                        viewModel.updateUserName(tempName) // Persists name to system storage
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD48B8B))
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    // Reverts state if the transaction is cancelled
                    viewModel.updateUserAvatar(originalAvatar)
                    showEditDialog = false
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}



// UI HELPERS (Stat Cards & Collection Items)

@Composable
fun RewardItem(icon: String, name: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(56.dp).background(Color(0xFFF0F4F0), CircleShape), contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(name, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}