package com.rod.campusquest.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


// LEVEL UP DIALOG COMPONENT
@Composable
fun LevelUpDialog(level: Int, onDismiss: () -> Unit) {

    // --- DIALOG CONFIGURATION & THEME ---
    AlertDialog(
        onDismissRequest = onDismiss,

        // Match the rounded corners from your design
        shape = RoundedCornerShape(28.dp),

        // Light lavender background for celebratory contrast
        containerColor = Color(0xFFF2E7FE),


        // --- ACTION BUTTON ---
        confirmButton = {
            Button(
                onClick = onDismiss,
                // Match the deep red button color for "Confirmation" actions
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.padding(bottom = 8.dp, end = 8.dp)
            ) {
                Text("Awesome!", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },


        // --- HEADER SECTION (Celebratory Text) ---
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "🎊 LEVEL UP! 🎊",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Rank: Level $level Explorer",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    // Bright yellow/gold representing high-tier reward state
                    color = Color(0xFFFFD700),
                    textAlign = TextAlign.Center
                )
            }
        },


        // --- BODY CONTENT (Flavor Text) ---
        text = {
            Text(
                text = "Your journey across the MSU campus is paying off! You've unlocked more potential and earned your stripes. Keep exploring!",
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = Color(0xFF49454F), // High contrast gray for readability
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }
    )
}