package com.rod.campusquest.ui.screens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp


// MILESTONE DIALOG (Session Monitor Output)
@Composable
fun MilestoneDialog(hour: Int, onDismiss: () -> Unit) {

    AlertDialog(
        onDismissRequest = onDismiss,


        // --- HEADER SECTION ---
        title = {
            Text(
                text = "🕒 Time Milestone!",
                fontWeight = FontWeight.Bold
            )
        },


        // --- BODY CONTENT ---
        // Dynamically injected "hour" variable from the Global Timer thread
        text = {
            Text(
                text = "Incredible! You've explored the campus for a total of $hour hour(s). Keep up the great work, Gerald!"
            )
        },


        // --- ACTION CONTROLS ---
        confirmButton = {
            Button(
                onClick = onDismiss,
                // Using finchGreen to signify positive progress/milestone
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81C784))
            ) {
                Text("Keep Exploring", color = Color.White)
            }
        },


        // --- STYLING ---
        shape = RoundedCornerShape(28.dp)
    )
}