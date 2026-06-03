package com.rod.campusquest.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rod.campusquest.data.AppDatabase


// SYSTEM MAINTENANCE: RESET WORKER
class ResetWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    /**
     * Executes the daily state reset logic.
     * This acts as a background maintenance thread.
     */
    override suspend fun doWork(): Result {

        // --- 1. INITIALIZE SYSTEM RESOURCES ---
        val database = AppDatabase.getDatabase(applicationContext)
        val dao = database.questDao()


        return try {

            // --- 2. EVALUATE PREVIOUS DAY PERFORMANCE ---
            // Fetches all quests synchronously for validation
            val allQuests = dao.getAllQuestsSync()

            // Filter for incomplete Dailies (questType == 0)
            val incompleteDailies = allQuests.filter { it.questType == 0 && !it.isCompleted }


            // --- 3. APPLY SYSTEM PENALTIES ---
            if (incompleteDailies.isNotEmpty()) {
                val sharedPrefs = applicationContext.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                val currentHp = sharedPrefs.getInt("user_hp", 100)

                // Deduct 20 HP from the global shared state
                val newHp = (currentHp - 20).coerceAtLeast(0)
                sharedPrefs.edit().putInt("user_hp", newHp).apply()
            }


            // --- 4. EXECUTE BATCH RESET ---
            // Communicates with the SQL engine to uncheck all Type 0 tasks
            dao.resetDailyQuests()

            Result.success()


        } catch (e: Exception) {
            // Failure handling for the maintenance thread
            Result.failure()
        }
    }
}