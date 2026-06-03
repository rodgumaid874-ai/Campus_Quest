package com.rod.campusquest.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow


// DATA ACCESS OBJECT (DAO)
@Dao
interface QuestDao {

    // --- READ OPERATIONS (Flow-based for Real-time UI) ---
    @Query("SELECT * FROM quests ORDER BY id DESC")
    fun getAllQuests(): Flow<List<Quest>>

    @Query("SELECT * FROM purchases ORDER BY timestamp DESC")
    fun getAllPurchases(): Flow<List<Purchase>>


    // --- SYNCHRONOUS OPERATIONS (For Background Workers) ---
    /** * Used by the ResetWorker to check state before applying penalties.
     */
    @Query("SELECT * FROM quests")
    suspend fun getAllQuestsSync(): List<Quest>


    // --- BATCH UPDATE OPERATIONS ---
    /**
     * Resets Daily Quests (Type 0) at midnight.
     * Part of the Daily Reset system logic.
     */
    @Query("UPDATE quests SET isCompleted = 0 WHERE questType = 0")
    suspend fun resetDailyQuests()


    // --- WRITE OPERATIONS (Insertion) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: Quest)

    @Insert
    suspend fun insertPurchase(purchase: Purchase)


    // --- MAINTENANCE OPERATIONS ---
    @Update
    suspend fun updateQuest(quest: Quest)

    @Delete
    suspend fun deleteQuest(quest: Quest)
}