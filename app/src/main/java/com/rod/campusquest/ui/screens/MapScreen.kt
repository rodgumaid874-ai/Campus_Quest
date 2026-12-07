package com.rod.campusquest.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rod.campusquest.R
import com.rod.campusquest.data.Quest
import com.rod.campusquest.ui.QuestViewModel
import com.rod.campusquest.ui.components.SectionHeader
import com.rod.campusquest.ui.theme.QuestGreen

// MAP SCREEN: SPATIAL RENDERING ENGINE
@Composable
fun MapScreen(viewModel: QuestViewModel) {

    // --- DATA STATE OBSERVERS ---
    val userX by viewModel.mockUserX.collectAsState()
    val userY by viewModel.mockUserY.collectAsState()
    val quests by viewModel.allQuests.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        SectionHeader(
            title = "Campus map",
            subtitle = "MSU Main Campus · ${quests.count { !it.isCompleted }} active pins"
        )

        // --- MAP CARD ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
        ) {

            // LAYER 1: THE STATIC MAP
            Image(
                painter = painterResource(id = R.drawable.campus_map),
                contentDescription = "Campus map",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // LAYER 2: DYNAMIC OVERLAYS (Pins & Player)
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val width = maxWidth.value
                val height = maxHeight.value

                quests.forEach { MapQuestPin(it, userX, userY, width, height) }

                Surface(
                    modifier = Modifier
                        .offset((userX * width).dp - 18.dp, (userY * height).dp - 18.dp)
                        .size(36.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 6.dp,
                    border = BorderStroke(2.dp, QuestGreen)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🐥", fontSize = 18.sp)
                    }
                }
            }

            // LAYER 3: MAP LEGEND CHIP
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(QuestGreen)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "You are here",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2B2B2B)
                    )
                }
            }
        }

        // --- SIMULATION CONTROLS ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Simulated position",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "%.0f%%, %.0f%%".format(userX * 100, userY * 100),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AxisSlider(
                    label = "East ↔ West",
                    value = userX,
                    onValueChange = { viewModel.moveMockPlayer(it, userY) }
                )

                AxisSlider(
                    label = "North ↕ South",
                    value = userY,
                    onValueChange = { viewModel.moveMockPlayer(userX, it) }
                )

                Text(
                    text = "Move close to a pin to complete its mission.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AxisSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(84.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            )
        )
    }
}

// COMPONENT: SPATIAL MISSION PIN
@Composable
fun MapQuestPin(quest: Quest, userX: Float, userY: Float, width: Float, height: Float) {

    // --- PROXIMITY DETECTION ---
    val isNear = Math.abs(userX - quest.targetX) < 0.05f && Math.abs(userY - quest.targetY) < 0.05f
    val size = if (isNear && !quest.isCompleted) 36.dp else 28.dp

    Surface(
        modifier = Modifier
            .offset((quest.targetX * width).dp - (size / 2), (quest.targetY * height).dp - (size / 2))
            .size(size),
        shape = CircleShape,
        color = when {
            quest.isCompleted -> Color.White.copy(alpha = 0.75f)
            isNear -> QuestGreen
            else -> Color.White
        },
        shadowElevation = if (isNear) 8.dp else 4.dp,
        border = BorderStroke(1.5.dp, if (isNear) Color.White else QuestGreen.copy(alpha = 0.6f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Dynamic Icon Dispatch based on QuestType integer
            Text(
                text = when {
                    quest.isCompleted -> "✅"
                    isNear -> "✨"
                    quest.questType == 0 -> "📅" // Daily
                    quest.questType == 2 -> "🌟" // Major
                    else -> "📍"               // Minor
                },
                fontSize = if (isNear) 16.sp else 13.sp
            )
        }
    }
}
