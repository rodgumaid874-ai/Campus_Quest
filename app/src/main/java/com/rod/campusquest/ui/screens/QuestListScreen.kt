package com.rod.campusquest.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rod.campusquest.data.Quest
import com.rod.campusquest.ui.QuestViewModel
import com.rod.campusquest.ui.components.EmptyState
import com.rod.campusquest.ui.components.InfoPill
import com.rod.campusquest.ui.components.StatTile
import com.rod.campusquest.ui.theme.HeartsRed
import com.rod.campusquest.ui.theme.QuestGold
import com.rod.campusquest.ui.theme.QuestGreen
import com.rod.campusquest.ui.theme.QuestViolet
import kotlinx.coroutines.delay
import java.time.LocalDate

// PRIMARY QUEST LIST SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestListScreen(viewModel: QuestViewModel) {

    val context = LocalContext.current

    // --- UI STATE (NAVIGATION & SELECTION) ---
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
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
    questToDelete?.let { quest ->
        AlertDialog(
            onDismissRequest = { questToDelete = null },
            title = { Text("Abandon mission?", fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    "“${quest.title}” will be removed from your board. This can't be undone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteQuest(quest)
                        questToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { questToDelete = null }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showDialog) {
        AddQuestDialog(
            viewModel = viewModel,
            selectedDate = selectedDate,
            onDismiss = { showDialog = false },
            onConfirm = { title, xp, x, y, type, deadline, date ->
                viewModel.addQuestWithType(title, xp, x, y, type, deadline, date)
                showDialog = false
            }
        )
    }

    // SCREEN CONTENT LAYOUT
    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // --- 1. LEVEL PROGRESS CARD ---
            item {
                LevelProgressCard(
                    level = (totalXp / 100) + 1,
                    progress = progress,
                    xpIntoLevel = totalXp % 100
                )
            }

            // --- 2. HP + STREAK TILES ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatTile(
                        icon = "❤️",
                        label = "Health",
                        value = "$hp / 100",
                        accent = HeartsRed,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        icon = "🔥",
                        label = "Streak",
                        value = "$streaks days",
                        accent = QuestGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // --- 3. CALENDAR STRIP ---
            item {
                DateStrip(
                    selectedDate = selectedDate,
                    onDateSelected = { selectedDate = it }
                )
            }

            // --- 4. CATEGORY SEGMENTED CONTROL ---
            item {
                CategoryTabs(
                    selectedIndex = selectedTabIndex,
                    onSelect = { selectedTabIndex = it }
                )
            }

            // --- 5. MISSION LIST ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedDate == LocalDate.now()) "Today's missions" else "Missions",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${displayQuests.size} total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (displayQuests.isEmpty()) {
                item {
                    EmptyState(
                        icon = "🗺️",
                        title = "No missions here yet",
                        message = "Tap “New mission” to pin an adventure to this day."
                    )
                }
            } else {
                items(items = displayQuests, key = { it.id }) { quest ->
                    QuestItem(
                        quest = quest,
                        viewModel = viewModel,
                        onDeleteRequest = { questToDelete = it }
                    )
                }
            }
        }

        // --- FLOATING ACTION BUTTON (TRIGGER) ---
        ExtendedFloatingActionButton(
            onClick = { showDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = androidx.compose.ui.graphics.Color.White,
            shape = RoundedCornerShape(18.dp),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            icon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp)) },
            text = {
                Text(
                    "New mission",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        )
    }
}

// SUB-COMPONENTS (UI HELPERS)

@Composable
private fun LevelProgressCard(level: Int, progress: Float, xpIntoLevel: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Level $level",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Explorer rank",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "$xpIntoLevel / 100 XP",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(14.dp))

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
}

@Composable
private fun DateStrip(selectedDate: LocalDate, onDateSelected: (LocalDate) -> Unit) {
    val dates = remember { (0..13).map { LocalDate.now().plusDays(it.toLong()) } }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(dates) { date ->
            val isSelected = date == selectedDate
            val isToday = date == LocalDate.now()

            Surface(
                onClick = { onDateSelected(date) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface,
                border = if (isSelected) null
                else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.width(54.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = date.dayOfWeek.name.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) androidx.compose.ui.graphics.Color.White
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> androidx.compose.ui.graphics.Color.White
                                    isToday -> MaterialTheme.colorScheme.primary
                                    else -> Color.Transparent
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTabs(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val labels = listOf("Daily", "Minor", "Major")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            labels.forEachIndexed { index, label ->
                val selected = selectedIndex == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.surface
                            else Color.Transparent
                        )
                        .clickable { onSelect(index) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestItem(
    quest: Quest,
    viewModel: QuestViewModel,
    onDeleteRequest: (Quest) -> Unit
) {

    // Proximity check using live location
    val isNear = viewModel.isPlayerNearQuest(quest)

    // LOCAL UI THREAD: 1-second clock for the deadline timer
    val currentTime by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(1000)
            value = System.currentTimeMillis()
        }
    }

    val accent = when (quest.questType) {
        0 -> QuestGold
        2 -> QuestViolet
        else -> QuestGreen
    }
    val emblem = when (quest.questType) {
        0 -> "📅"
        2 -> "🌟"
        else -> "📍"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isNear && !quest.isCompleted) {
                viewModel.toggleQuestCompletion(quest)
            },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isNear && !quest.isCompleted) QuestGreen.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(emblem, fontSize = 19.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (quest.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = QuestGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = quest.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (quest.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (quest.isCompleted) TextDecoration.LineThrough else null
                    )
                }

                Spacer(Modifier.height(7.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoPill(icon = "🪙", text = "${quest.coinReward}", tint = QuestGold)
                    Spacer(Modifier.width(6.dp))
                    InfoPill(icon = "✨", text = "${quest.xpReward} XP", tint = QuestViolet)

                    if (!quest.isCompleted) {
                        quest.deadlineTimestamp?.let { deadline ->
                            val remaining = (deadline - currentTime) / 1000
                            Spacer(Modifier.width(6.dp))
                            if (remaining > 0) {
                                InfoPill(
                                    icon = "⏳",
                                    text = formatRemaining(remaining),
                                    tint = if (remaining < 300) HeartsRed
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                InfoPill(icon = "⚠️", text = "Expired", tint = HeartsRed)
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = { onDeleteRequest(quest) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Abandon mission",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

private fun formatRemaining(totalSeconds: Long): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return if (minutes >= 60) {
        "${minutes / 60}h ${minutes % 60}m"
    } else {
        "${minutes}m ${seconds.toString().padStart(2, '0')}s"
    }
}

@Composable
fun AddQuestDialog(
    viewModel: QuestViewModel,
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
                        onConfirm(
                            questTitle.trim(),
                            xpAmount.toInt(),
                            selectedBuilding.x,
                            selectedBuilding.y,
                            selectedType,
                            deadline,
                            selectedDate
                        )
                    }
                },
                enabled = questTitle.isNotBlank() && xpAmount.isNotBlank(),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Start mission") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = {
            Column {
                Text("New mission", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = selectedDate.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = questTitle,
                    onValueChange = { questTitle = it },
                    label = { Text("Mission title") },
                    placeholder = { Text("Visit the library") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = xpAmount,
                    onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 4) xpAmount = it },
                    label = { Text("XP reward") },
                    placeholder = { Text("25") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Daily", "Minor", "Major").forEachIndexed { index, label ->
                        FilterChip(
                            selected = selectedType == index,
                            onClick = { selectedType = index },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Custom deadline", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "Adds an expiry timer",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = hasDeadline, onCheckedChange = { hasDeadline = it })
                }

                if (hasDeadline) {
                    OutlinedTextField(
                        value = deadlineMinutes,
                        onValueChange = {
                            if (it.all { c -> c.isDigit() } && it.length <= 4) deadlineMinutes = it
                        },
                        label = { Text("Minutes until expiry") },
                        singleLine = true,
                        suffix = { Text("min") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("Location", style = MaterialTheme.typography.labelMedium)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    viewModel.campusBuildings.forEach { building ->
                        val isSelected = building == selectedBuilding
                        Surface(
                            onClick = { selectedBuilding = building },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedBuilding = building }
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = building.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(26.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}
