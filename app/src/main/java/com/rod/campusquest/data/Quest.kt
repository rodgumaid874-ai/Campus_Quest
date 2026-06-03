package com.rod.campusquest.data

import androidx.room.Entity
import androidx.room.PrimaryKey


// QUEST ENTITY DEFINITION
@Entity(tableName = "quests")
data class Quest(

    // --- IDENTIFIER ---
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // --- CORE MISSION DATA ---
    val title: String,
    val isCompleted: Boolean = false,

    // --- REWARD VALUES (Locked to the Quest) ---
    val xpReward: Int,
    val coinReward: Int,

    // --- SPATIAL DATA (Map Coordinates) ---
    val targetX: Float, // Aligned with ViewModel Logic
    val targetY: Float,

    // --- METADATA & CLASSIFICATION ---
    // 0 = Daily, 1 = Minor, 2 = Major
    val questType: Int,

    // --- TEMPORAL & SCHEDULING ---
    val deadlineTimestamp: Long? = null, // Used by the Deadline Monitor Thread
    val scheduledDate: String            // Links the Quest to the DateSlidingRow
)