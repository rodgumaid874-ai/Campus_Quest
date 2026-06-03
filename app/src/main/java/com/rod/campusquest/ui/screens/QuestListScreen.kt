package com.rod.campusquest.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rod.campusquest.data.Quest
import com.rod.campusquest.ui.QuestViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate


// PRIMARY QUEST LIST SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestListScreen(viewModel: QuestViewModel) {

    // --- SYSTEM & THEME CONSTANTS ---
    val context = LocalContext.current
    val softRose = Color(0xFFD48B8B)


    // --- UI STATE (NAVIGATION & SELECTION) ---
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDialog by remember { mutableStateOf(false) }
    var questToDelete by remember { mutableStateOf<Quest?>(null) }


    // --- DATA OBSERVERS (REACTIVE STREAMS) ---
    val dailyQuests by viewModel.dailyQuests.collectAsState()
    val minorQuests by viewModel.minorQuests.collectAsState()
    val majorQuests by viewModel.majorQuests.collectAsState()
    val progress by viewModel.levelProgress.collectAsState()
    val totalXp by viewModel.totalXp.collectAsState()
    val hp by viewModel.currentHp.collectAsState()
    val streaks by viewModel.streakCount.collectAsState()


    // --- DATA FILTERING LOGIC ---
    val displayQuests = when (selectedTabIndex) {
        0 -> dailyQuests
        1 -> minorQuests
        else -> majorQuests
    }.filter { it.scheduledDate == selectedDate.toString() }


    // --- SYSTEM LISTENERS & INTERRUPTS ---
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }


    // OVERLAY COMPONENTS (DIALOGS)

    // Abandon Mission Dialog
    questToDelete?.let { quest ->
        AlertDialog(
            onDismissRequest = { questToDelete = null },
            title = { Text("Abandon Mission?") },
            text = { Text("Are you sure you want to delete '${quest.title}'? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteQuest(quest) // Triggers background deletion thread
                        questToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Delete", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { questToDelete = null }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // New Adventure Dialog
    if (showDialog) {
        AddQuestDialog(
            viewModel = viewModel,
            softRose = softRose,
            selectedDate = selectedDate,
            onDismiss = { showDialog = false },
            onConfirm = { title, xp, x, y, type, deadline, date ->
                viewModel.addQuestWithType(title, xp, x, y, type, deadline, date)
                showDialog = false
            }
        )
    }


    // SCREEN CONTENT LAYOUT

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF7F9F7))) {

        Column(modifier = Modifier.fillMaxSize()) {

            // --- 1. DASHBOARD SECTION (LEVEL & STATS) ---
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Level ${(totalXp/100) + 1} >", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${totalXp % 100}XP / 100XP", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }

                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = softRose,
                    trackColor = Color.LightGray.copy(alpha = 0.3f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusRowItem(icon = "❤️", label = "HP", value = "$hp/100", valueColor = Color.Red)
                    StatusRowItem(icon = "📅", label = "Streaks", value = "$streaks Days", valueColor = softRose)
                }
            }


            // --- 2. CALENDAR SLIDER ---
            DateSlidingRow(
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it },
                softRose = softRose
            )


            // --- 3. CATEGORY TAB ROW ---
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
                color = Color.White,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 2.dp
            ) {
                TabRow(selectedTabIndex = selectedTabIndex, containerColor = Color.Transparent, indicator = {}, divider = {}) {
                    listOf("Daily", "Minor", "Major").forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    title,
                                    color = if (selectedTabIndex == index) softRose else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    }
                }
            }


            // --- 4. SCROLLABLE MISSION LIST ---
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = displayQuests, key = { it.id }) { quest ->
                    QuestItem(
                        quest = quest,
                        viewModel = viewModel,
                        softRose = softRose,
                        onDeleteRequest = { questToDelete = it }
                    )
                }
            }
        }


        // --- FLOATING ACTION BUTTON (TRIGGER) ---
        FloatingActionButton(
            onClick = { showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = softRose,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Text("+", fontSize = 28.sp)
        }
    }
}


// SUB-COMPONENTS (UI HELPERS)

@Composable
fun StatusRowItem(icon: String, label: String, value: String, valueColor: Color) {
    Surface(modifier = Modifier.width(160.dp), color = Color.White, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text(value, fontSize = 12.sp, color = valueColor)
        }
    }
}


@Composable
fun QuestItem(quest: Quest, viewModel: QuestViewModel, softRose: Color, onDeleteRequest: (Quest) -> Unit) {

    // Proximity check using live location
    val isNear = viewModel.isPlayerNearQuest(quest)

    // LOCAL UI THREAD: Simulate a 1-second clock loop for the deadline timer
    val currentTime by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(1000)
            value = System.currentTimeMillis()
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isNear && !quest.isCompleted) {
                viewModel.toggleQuestCompletion(quest)
            }
            .alpha(if (quest.isCompleted) 0.6f else 1f),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {

            // Icon mapping by Type integer
            Box(Modifier.size(40.dp).background(Color(0xFFF0F4F0), CircleShape), contentAlignment = Alignment.Center) {
                Text(
                    text = when (quest.questType) {
                        0 -> "📅"
                        2 -> "🌟"
                        else -> "📍"
                    },
                    fontSize = 18.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quest.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (quest.isCompleted) Color.Gray else Color.Black
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🪙", fontSize = 10.sp)
                    Text(" ${quest.coinReward}", fontSize = 12.sp, color = Color(0xFFDAA520))

                    Spacer(Modifier.width(8.dp))

                    Text("✨", fontSize = 10.sp)
                    Text(" ${quest.xpReward} XP", fontSize = 12.sp, color = Color(0xFF9C27B0))

                    Spacer(Modifier.width(12.dp))

                    // LIVE TIMER MONITOR
                    if (!quest.isCompleted) {
                        quest.deadlineTimestamp?.let { deadline ->
                            val remaining = (deadline - currentTime) / 1000
                            if (remaining > 0) {
                                Text(
                                    text = "⏳ ${remaining / 60}m ${remaining % 60}s",
                                    fontSize = 11.sp,
                                    color = if (remaining < 300) Color.Red else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text("⚠️ Expired", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            IconButton(onClick = { onDeleteRequest(quest) }) {
                Icon(Icons.Default.Delete, null, tint = Color.Gray.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
            }

            if (quest.isCompleted) Icon(Icons.Default.CheckCircle, null, tint = softRose, modifier = Modifier.size(24.dp))
            else Text("▶", color = Color.LightGray, fontSize = 14.sp)
        }
    }
}


@Composable
fun AddQuestDialog(
    viewModel: QuestViewModel,
    softRose: Color,
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Float, Float, Int, Long?, LocalDate) -> Unit
) {
    var questTitle by remember { mutableStateOf("") }
    var xpAmount by remember { mutableStateOf("") }
    var selectedType by remember { mutableIntStateOf(1) }
    var selectedBuilding by remember { mutableStateOf(viewModel.campusBuildings[0]) }
    var hasDeadline by remember { mutableStateOf(false) }
    var deadlineMinutes by remember { mutableStateOf("60") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (questTitle.isNotBlank() && xpAmount.isNotBlank()) {
                        val totalMs = deadlineMinutes.toLongOrNull()?.times(60000) ?: 0L
                        val deadline = if (hasDeadline) System.currentTimeMillis() + totalMs else null
                        onConfirm(questTitle, xpAmount.toInt(), selectedBuilding.x, selectedBuilding.y, selectedType, deadline, selectedDate)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = softRose)
            ) { Text("Start Mission") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("New Adventure", fontWeight = FontWeight.Bold, color = softRose) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = questTitle, onValueChange = { questTitle = it }, label = { Text("Mission Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = xpAmount, onValueChange = { if (it.all { c -> c.isDigit() }) xpAmount = it }, label = { Text("XP Reward") }, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasDeadline, onCheckedChange = { hasDeadline = it })
                    Text("Add Custom Deadline", fontSize = 14.sp)
                }

                if (hasDeadline) {
                    OutlinedTextField(value = deadlineMinutes, onValueChange = { if (it.all { c -> c.isDigit() }) deadlineMinutes = it }, label = { Text("Minutes until expiration") }, modifier = Modifier.fillMaxWidth(), suffix = { Text("min") })
                }

                Text("Task Type:", fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("Daily", "Minor", "Major").forEachIndexed { index, label ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedType == index, onClick = { selectedType = index })
                            Text(label, fontSize = 12.sp)
                        }
                    }
                }

                Text("Location:", fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.height(150.dp).verticalScroll(rememberScrollState())) {
                    viewModel.campusBuildings.forEach { building ->
                        Row(modifier = Modifier.fillMaxWidth().clickable { selectedBuilding = building }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = (building == selectedBuilding), onClick = { selectedBuilding = building })
                            Text(text = building.name, modifier = Modifier.padding(start = 8.dp), fontSize = 14.sp)
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}


@Composable
fun DateSlidingRow(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit, softRose: Color) {
    val dates = remember { (0..14).map { LocalDate.now().plusDays(it.toLong()) } }

    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(dates) { date ->
            val isSelected = date == selectedDate
            Column(
                modifier = Modifier
                    .width(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) softRose else Color.White)
                    .clickable { onDateSelected(date) }
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = date.dayOfWeek.name.take(3), fontSize = 12.sp, color = if (isSelected) Color.White else Color.Gray)
                Text(text = date.dayOfMonth.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color.Black)
            }
        }
    }
}