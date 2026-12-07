package com.rod.campusquest.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// VENDING ANIMATION COMPONENT
@Composable
fun VendingAnimation(icon: String) {

    // --- ANIMATION STATE & CONSTANTS ---
    var targetOffset by remember { mutableStateOf(0.dp) }

    // --- PHYSICS ENGINE: THE DROP ---
    val translateY by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "vending_drop"
    )

    // --- PHYSICS ENGINE: THE FADE ---
    val alpha by animateFloatAsState(
        targetValue = if (targetOffset > 0.dp) 0f else 1f,
        animationSpec = tween(durationMillis = 3000),
        label = "vending_fade"
    )

    // --- TRIGGER: START ON MOUNT ---
    LaunchedEffect(Unit) {
        targetOffset = 420.dp
    }

    // --- UI RENDERING ---
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .offset(y = translateY)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(92.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = icon, fontSize = 46.sp)
                }
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "Reward unlocked",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
