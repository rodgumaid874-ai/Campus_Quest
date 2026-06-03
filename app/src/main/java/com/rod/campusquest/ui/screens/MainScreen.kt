package com.rod.campusquest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rod.campusquest.ui.QuestViewModel


// MAIN SCREEN CONTROLLER (Top-Level UI)
@Composable
fun MainScreen(viewModel: QuestViewModel) {

    // --- NAVIGATION STATE ---
    var selectedTab by remember { mutableIntStateOf(0) }


    // --- DATA STATE OBSERVERS (Reactive Streams) ---
    val coins by viewModel.totalCoins.collectAsState()
    val currentLevel by viewModel.userLevel.collectAsState()
    val showLevelUp by viewModel.showLevelUpDialog.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userAvatar by viewModel.userAvatar.collectAsState()
    val totalTime by viewModel.totalPlayTime.collectAsState()
    val milestoneHour by viewModel.showMilestoneDialog.collectAsState()


    // --- THEME CONSTANTS ---
    val finchGreen = Color(0xFF81C784)
    val backgroundGray = Color(0xFFF7F9F7)


    // SYSTEM DIALOGS (Conditional Overlays)

    // Level Up Watchdog
    if (showLevelUp) {
        LevelUpDialog(
            level = currentLevel,
            onDismiss = { viewModel.dismissLevelUpDialog() }
        )
    }

    // Milestone Watchdog
    milestoneHour?.let { hour ->
        MilestoneDialog(
            hour = hour,
            onDismiss = { viewModel.dismissMilestoneDialog() }
        )
    }


    // MAIN SCAFFOLD STRUCTURE
    Scaffold(
        containerColor = backgroundGray,

        // --- BOTTOM NAVIGATION INTERFACE ---
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp
            ) {
                val tabs = listOf("Home", "Map", "Shop", "Social")
                val icons = listOf("🏠", "📍", "🎒", "👤")

                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title, style = MaterialTheme.typography.labelSmall) },
                        icon = { Text(icons[index], fontSize = 24.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = finchGreen,
                            unselectedIconColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {

            // --- DYNAMIC HEADER SECTION (User Status) ---
            Surface(
                color = finchGreen,
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    // Profile/Session Info
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(userAvatar, fontSize = 28.sp)
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                text = userName,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⏳", fontSize = 12.sp)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Total Time: ${viewModel.formatLongTime(totalTime)}",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Level and Coins Status Badges
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge(icon = "🕒", text = "Lv $currentLevel")
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(icon = "🪙", text = "$coins")
                    }
                }
            }


            // --- PRIMARY CONTENT SWITCHER ---
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> QuestListScreen(viewModel)
                    1 -> MapScreen(viewModel)
                    2 -> ShopScreen(viewModel)
                    3 -> ProfileScreen(viewModel)
                }
            }
        }
    }
}


// UI HELPER: STATUS BADGE
@Composable
fun StatusBadge(icon: String, text: String) {
    Surface(
        color = Color.White.copy(alpha = 0.25f),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = text,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}