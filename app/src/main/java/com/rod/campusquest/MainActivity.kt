package com.rod.campusquest

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.work.*
import com.rod.campusquest.data.AppDatabase
import com.rod.campusquest.ui.QuestViewModel
import com.rod.campusquest.ui.screens.MainScreen
import com.rod.campusquest.ui.theme.CampusQuestTheme
import com.rod.campusquest.worker.ResetWorker
import java.util.concurrent.TimeUnit


// MAIN ENTRY POINT (System Init)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Header artwork is always deep maroon, so keep light system icons on top.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        // --- 1. DATABASE & RESOURCE ALLOCATION ---
        val database = AppDatabase.getDatabase(this)
        val dao = database.questDao()


        // --- 2. VIEWMODEL INJECTION (Process Setup) ---
        val questViewModel: QuestViewModel by viewModels {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return QuestViewModel(dao, applicationContext) as T
                }
            }
        }


        // --- 3. WORKMANAGER: BACKGROUND DAEMON SCHEDULER ---
        val resetRequest = PeriodicWorkRequestBuilder<ResetWorker>(24, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "DailyQuestReset",
            ExistingPeriodicWorkPolicy.KEEP,
            resetRequest
        )


        // --- 4. UI THREAD INITIALIZATION ---
        setContent {
            CampusQuestTheme {
                MainScreen(questViewModel)
            }
        }
    }
}
