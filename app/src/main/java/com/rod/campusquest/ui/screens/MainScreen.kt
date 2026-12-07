package com.rod.campusquest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rod.campusquest.ui.QuestViewModel
import com.rod.campusquest.ui.theme.QuestGold
import com.rod.campusquest.ui.theme.QuestMaroon
import com.rod.campusquest.ui.theme.QuestMaroonDeep

private data class NavDestination(val label: String, val icon: ImageVector)

private val destinations = listOf(
    NavDestination("Home", Icons.Rounded.Home),
    NavDestination("Map", Icons.Rounded.Map),
    NavDestination("Shop", Icons.Rounded.ShoppingBag),
    NavDestination("Profile", Icons.Rounded.Person)
)

// MAIN SCREEN CONTROLLER (Top-Level UI)
@Composable
fun MainScreen(viewModel: QuestViewModel) {

    // --- NAVIGATION STATE ---
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // --- DATA STATE OBSERVERS (Reactive Streams) ---
    val coins by viewModel.totalCoins.collectAsState()
    val currentLevel by viewModel.userLevel.collectAsState()
    val showLevelUp by viewModel.showLevelUpDialog.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val userAvatar by viewModel.userAvatar.collectAsState()
    val totalTime by viewModel.totalPlayTime.collectAsState()
    val milestoneHour by viewModel.showMilestoneDialog.collectAsState()

    // SYSTEM DIALOGS (Conditional Overlays)
    if (showLevelUp) {
        LevelUpDialog(
            level = currentLevel,
            onDismiss = { viewModel.dismissLevelUpDialog() }
        )
    }

    milestoneHour?.let { hour ->
        MilestoneDialog(
            hour = hour,
            userName = userName,
            onDismiss = { viewModel.dismissMilestoneDialog() }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        topBar = {
            ProfileHeader(
                userName = userName,
                userAvatar = userAvatar,
                level = currentLevel,
                coins = coins,
                timePlayed = viewModel.formatLongTime(totalTime)
            )
        },
        bottomBar = {
            AppBottomBar(
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> QuestListScreen(viewModel)
                1 -> MapScreen(viewModel)
                2 -> ShopScreen(viewModel)
                else -> ProfileScreen(viewModel)
            }
        }
    }
}

// --- HEADER -------------------------------------------------------------

@Composable
private fun ProfileHeader(
    userName: String,
    userAvatar: String,
    level: Int,
    coins: Int,
    timePlayed: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(QuestMaroon, QuestMaroonDeep)
                )
            )
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Identity
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(userAvatar, fontSize = 24.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Level $level Explorer · $timePlayed",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(12.dp))

            HeaderChip(icon = "🪙", text = "$coins")
        }
    }
}

@Composable
private fun HeaderChip(icon: String, text: String) {
    Surface(
        color = Color.White.copy(alpha = 0.15f),
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 13.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                color = QuestGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

// --- BOTTOM NAVIGATION --------------------------------------------------

@Composable
private fun AppBottomBar(selectedIndex: Int, onSelect: (Int) -> Unit) {
    Column {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            destinations.forEachIndexed { index, destination ->
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { onSelect(index) },
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
