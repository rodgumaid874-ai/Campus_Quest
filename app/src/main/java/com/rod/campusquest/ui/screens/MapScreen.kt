package com.rod.campusquest.ui.screens

import androidx.compose.foundation.*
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


// MAP SCREEN: SPATIAL RENDERING ENGINE
@Composable
fun MapScreen(viewModel: QuestViewModel) {

    // --- DATA STATE OBSERVERS ---
    val userX by viewModel.mockUserX.collectAsState()
    val userY by viewModel.mockUserY.collectAsState()
    val quests by viewModel.allQuests.collectAsState()


    Box(modifier = Modifier.fillMaxSize()) {

        // --- LAYER 1: THE STATIC MAP ---
        Image(
            painter = painterResource(id = R.drawable.campus_map),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )


        // --- LAYER 2: DYNAMIC OVERLAYS (Pins & Player) ---
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val width = maxWidth.value
            val height = maxHeight.value

            // Render all stored missions as spatial points
            quests.forEach { MapQuestPin(it, userX, userY, width, height) }

            // User "Avatar" marker reflecting live mock location
            Box(
                modifier = Modifier
                    .offset((userX * width).dp - 18.dp, (userY * height).dp - 18.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, Color(0xFF81C784), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🐥", fontSize = 20.sp)
            }
        }


        // --- LAYER 3: SIMULATION CONTROLS (Location Debugger) ---
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .width(200.dp),
            color = Color.White.copy(alpha = 0.4f),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("MSU Main Campus", fontSize = 10.sp, fontWeight = FontWeight.Bold)

                // Slider-based position interrupts for the Mock Location thread
                Slider(
                    value = userX,
                    onValueChange = { viewModel.moveMockPlayer(it, userY) },
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF81C784)),
                    modifier = Modifier.height(24.dp)
                )

                Slider(
                    value = userY,
                    onValueChange = { viewModel.moveMockPlayer(userX, it) },
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF81C784)),
                    modifier = Modifier.height(24.dp)
                )
            }
        }
    }
}


// COMPONENT: SPATIAL MISSION PIN
@Composable
fun MapQuestPin(quest: Quest, userX: Float, userY: Float, width: Float, height: Float) {

    // --- PROXIMITY DETECTION ---
    // Calculates if the player is within the interactive "Radius" of the quest
    val isNear = Math.abs(userX - quest.targetX) < 0.05f && Math.abs(userY - quest.targetY) < 0.05f
    val size = if (isNear && !quest.isCompleted) 36.dp else 28.dp


    // --- PIN RENDERING ---
    Box(
        modifier = Modifier
            .offset((quest.targetX * width).dp - (size/2), (quest.targetY * height).dp - (size/2))
            .size(size)
            .clip(CircleShape)
            .background(
                if (quest.isCompleted) Color.LightGray.copy(0.4f)
                else if (isNear) Color(0xFF81C784)
                else Color.White.copy(0.7f)
            )
            .border(1.dp, Color(0xFF81C784), CircleShape),
        contentAlignment = Alignment.Center
    ) {

        // Dynamic Icon Dispatch based on QuestType integer
        Text(
            text = when {
                quest.isCompleted -> "✅"
                isNear -> "✨"
                quest.questType == 0 -> "📅" // Daily
                quest.questType == 2 -> "🌟" // Major
                else -> "📍"               // Minor
            },
            fontSize = if (isNear) 16.sp else 12.sp
        )
    }
}