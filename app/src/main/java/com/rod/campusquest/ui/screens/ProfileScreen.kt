package com.rod.campusquest.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rod.campusquest.ui.QuestViewModel
import com.rod.campusquest.ui.components.EmptyState
import com.rod.campusquest.ui.components.SectionHeader
import com.rod.campusquest.ui.theme.QuestGold
import com.rod.campusquest.ui.theme.QuestMaroon
import com.rod.campusquest.ui.theme.QuestMaroonDeep

// PROFILE SCREEN: USER IDENTITY & STATS
@Composable
fun ProfileScreen(viewModel: QuestViewModel) {

    // --- GLOBAL STATE OBSERVERS ---
    val totalXp by viewModel.totalXp.collectAsState()
    val level by viewModel.userLevel.collectAsState()
    val purchases by viewModel.purchaseHistory.collectAsState()
    val allQuests by viewModel.allQuests.collectAsState()
    val coins by viewModel.totalCoins.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userAvatar by viewModel.userAvatar.collectAsState()

    // --- LOCAL UI STATE (Dialog Handling) ---
    var showEditDialog by remember { mutableStateOf(false) }
    var originalAvatar by remember { mutableStateOf(userAvatar) }

    // --- DATA TRANSFORMATION / CALCULATIONS ---
    val totalQuestCount = allQuests.size
    val completedQuestCount = allQuests.count { it.isCompleted }
    val progress = (totalXp % 100) / 100f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // --- AVATAR & IDENTITY SECTION ---
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(QuestMaroon, QuestMaroonDeep))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(userAvatar, fontSize = 46.sp)
            }

            IconButton(
                onClick = { showEditDialog = true },
                modifier = Modifier
                    .size(30.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit profile",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = userName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(4.dp))
        Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f),
            shape = CircleShape
        ) {
            Text(
                text = "Level $level Explorer",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        // --- PROGRESS CARD (XP TRACKER) ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rank progress",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${totalXp % 100} / 100 XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // --- STATISTICS GRID ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileStat(
                label = "Missions done",
                value = "$completedQuestCount/$totalQuestCount",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            ProfileStat(
                label = "Total XP",
                value = "$totalXp",
                accent = QuestGold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileStat(
                label = "Coins",
                value = "$coins",
                accent = QuestGold,
                modifier = Modifier.weight(1f)
            )
            ProfileStat(
                label = "Treats owned",
                value = "${purchases.size}",
                accent = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(28.dp))

        // --- COLLECTION / PURCHASE HISTORY ---
        SectionHeader(
            title = "Collection",
            subtitle = "Rewards you've unlocked"
        )

        Spacer(Modifier.height(12.dp))

        if (purchases.isEmpty()) {
            EmptyState(
                icon = "🎁",
                title = "Your bag is empty",
                message = "Buy a treat from the shop to start your collection."
            )
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
            title = { Text("Edit profile", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Explorer name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Avatar", style = MaterialTheme.typography.labelMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        viewModel.availableAvatars.forEach { avatar ->
                            val isSelected = userAvatar == avatar
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.updateUserAvatar(avatar) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(avatar, fontSize = 22.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        originalAvatar = userAvatar
                        viewModel.updateUserName(tempName.trim())
                        showEditDialog = false
                    },
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.updateUserAvatar(originalAvatar)
                    showEditDialog = false
                }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

// UI HELPERS (Stat Cards & Collection Items)

@Composable
fun RewardItem(icon: String, name: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .width(84.dp)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 24.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProfileStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
