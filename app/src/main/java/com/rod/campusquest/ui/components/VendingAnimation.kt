package com.rod.campusquest.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


// VENDING ANIMATION COMPONENT
@Composable
fun VendingAnimation(icon: String) {

    // --- ANIMATION STATE & CONSTANTS ---
    var targetOffset by remember { mutableStateOf(0.dp) }
    val softRose = Color(0xFFD48B8B)


    // --- PHYSICS ENGINE: THE DROP ---
    /**
     * Simulates a "Vending Machine" drop using a spring-damper system.
     * Equivalent to a physical displacement calculation in a simulation.
     */
    val translateY by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "vending_drop"
    )


    // --- PHYSICS ENGINE: THE FADE ---
    /**
     * Logic for item transparency. Starts at 1f (opaque) and fades as it drops.
     */
    val alpha by animateFloatAsState(
        targetValue = if (targetOffset > 0.dp) 0f else 1f,
        animationSpec = tween(durationMillis = 3000),
        label = "vending_fade"
    )


    // --- TRIGGER: START ON MOUNT ---
    LaunchedEffect(Unit) {
        targetOffset = 450.dp
    }


    // --- UI RENDERING ---
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .offset(y = translateY)
                .size(100.dp)
                .alpha(alpha),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.9f),
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(2.dp, softRose)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = icon, fontSize = 60.sp)
            }
        }
    }
}