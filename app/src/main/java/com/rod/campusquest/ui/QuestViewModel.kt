package com.rod.campusquest.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rod.campusquest.data.Purchase
import com.rod.campusquest.data.Quest
import com.rod.campusquest.data.QuestDao
import com.rod.campusquest.data.ShopItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate


// SYSTEM CONSTANTS
private const val KEY_TOTAL_TIME = "total_play_time"


class QuestViewModel(private val questDao: QuestDao, context: Context) : ViewModel() {

    // --- SHARED MEMORY (PERSISTENCE LAYER) ---
    private val prefs: SharedPreferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)



    //  SESSION & USER STATE (Header Section)

    // Time & Milestone State
    private val _totalPlayTime = MutableStateFlow(prefs.getInt(KEY_TOTAL_TIME, 0))
    val totalPlayTime = _totalPlayTime.asStateFlow()

    private val _showMilestoneDialog = MutableStateFlow<Int?>(null)
    val showMilestoneDialog = _showMilestoneDialog.asStateFlow()

    // Identity State
    private val _userName = MutableStateFlow(prefs.getString("user_name", "Gerald") ?: "Gerald")
    val userName = _userName.asStateFlow()

    private val _userAvatar = MutableStateFlow(prefs.getString("user_avatar", "🐥") ?: "🐥")
    val userAvatar = _userAvatar.asStateFlow()

    val availableAvatars = listOf("🐥", "🐱", "🐶", "🦊", "🐻", "🐼")

    // Stats State (XP, Level, Coins, HP, Streaks)
    private val _totalXp = MutableStateFlow(prefs.getInt("total_xp", 0))
    val totalXp = _totalXp.asStateFlow()

    private val _totalCoins = MutableStateFlow(prefs.getInt("total_coins", 0))
    val totalCoins = _totalCoins.asStateFlow()

    private val _currentHp = MutableStateFlow(prefs.getInt("user_hp", 100))
    val currentHp = _currentHp.asStateFlow()

    private val _streakCount = MutableStateFlow(prefs.getInt("user_streak", 0))
    val streakCount = _streakCount.asStateFlow()


    //  DATA STREAMS (Real-Time Observers)

    // Raw Database Flows
    val allQuests = questDao.getAllQuests().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val purchaseHistory = questDao.getAllPurchases().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Category Filters (0=Daily, 1=Minor, 2=Major)
    val dailyQuests = allQuests.map { list -> list.filter { it.questType == 0 } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val minorQuests = allQuests.map { list -> list.filter { it.questType == 1 } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val majorQuests = allQuests.map { list -> list.filter { it.questType == 2 } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Derived Progress States
    val userLevel = totalXp.map { (it / 100) + 1 }.stateIn(viewModelScope, SharingStarted.Lazily, 1)
    val levelProgress = totalXp.map { (it % 100) / 100f }.stateIn(viewModelScope, SharingStarted.Lazily, 0f)


    //  UI & NOTIFICATION STATE
    private val _showLevelUpDialog = MutableStateFlow(false)
    val showLevelUpDialog = _showLevelUpDialog.asStateFlow()

    private val _lastPurchasedItemIcon = MutableStateFlow<String?>(null)
    val lastPurchasedItemIcon = _lastPurchasedItemIcon.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()



    //  INITIALIZATION & DAEMON THREADS
    init {
        startGlobalTimer()    // Session Tracker
        startHpRegenThread()  // Passive Recovery
        startDeadlineMonitor() // Expiration Watchdog
    }


    /** * Thread: Global Session Timer
     * Increments play time and checks for hour-based milestones.
     */
    private fun startGlobalTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val newTotal = _totalPlayTime.value + 1
                _totalPlayTime.value = newTotal

                if (newTotal > 0 && newTotal % 3600 == 0) {
                    _showMilestoneDialog.value = newTotal / 3600
                }
                prefs.edit().putInt(KEY_TOTAL_TIME, newTotal).apply()
            }
        }
    }


    /** * Thread: HP Regeneration
     * Recovers 1 HP every 60 seconds if health is below 100.
     */
    private fun startHpRegenThread() {
        viewModelScope.launch {
            while (true) {
                delay(60000)
                if (_currentHp.value < 100) {
                    val updatedHp = _currentHp.value + 1
                    _currentHp.value = updatedHp
                    prefs.edit().putInt("user_hp", updatedHp).apply()
                }
            }
        }
    }


    /** * Thread: Deadline Monitor
     * Polls active quests every 5 seconds to check for expired timestamps.
     */
    private fun startDeadlineMonitor() {
        viewModelScope.launch {
            while (true) {
                delay(5000)
                val now = System.currentTimeMillis()
                allQuests.value.filter { !it.isCompleted && it.deadlineTimestamp != null }.forEach { quest ->
                    if (now > quest.deadlineTimestamp!!) {
                        handleExpiredQuest(quest)
                    }
                }
            }
        }
    }


    // 5. SYSTEM ACTIONS (Core Logic)

    // --- QUEST ACTIONS ---
    fun addQuestWithType(title: String, xp: Int, x: Float, y: Float, type: Int, deadline: Long?, date: LocalDate) {
        viewModelScope.launch {
            val newQuest = Quest(
                title = title, xpReward = xp, coinReward = xp / 2,
                targetX = x, targetY = y, questType = type,
                deadlineTimestamp = deadline, scheduledDate = date.toString()
            )
            questDao.insertQuest(newQuest)
        }
    }

    fun toggleQuestCompletion(quest: Quest) {
        if (quest.isCompleted) return
        viewModelScope.launch {
            val updatedQuest = quest.copy(isCompleted = true)
            questDao.updateQuest(updatedQuest)

            val currentTotalXp = _totalXp.value
            val newTotalXp = currentTotalXp + quest.xpReward
            val newCoins = _totalCoins.value + quest.coinReward

            _totalXp.value = newTotalXp
            _totalCoins.value = newCoins
            prefs.edit().putInt("total_xp", newTotalXp).putInt("total_coins", newCoins).apply()

            if (((newTotalXp / 100) + 1) > ((currentTotalXp / 100) + 1)) _showLevelUpDialog.value = true
            if (quest.questType == 0) updateStreak()

            _toastMessage.emit("Quest Done! Rewards Locked.")
        }
    }

    private suspend fun handleExpiredQuest(quest: Quest) {
        val penalty = if (quest.questType == 2) 15 else 5
        val newHp = (currentHp.value - penalty).coerceAtLeast(0)
        _currentHp.value = newHp
        prefs.edit().putInt("user_hp", newHp).apply()
        questDao.deleteQuest(quest)
        _toastMessage.emit("Mission Failed: ${quest.title} (Penalty: -$penalty HP)")
    }

    fun deleteQuest(quest: Quest) {
        viewModelScope.launch {
            questDao.deleteQuest(quest)
            _toastMessage.emit(if (quest.isCompleted) "Completed quest removed." else "Quest abandoned.")
        }
    }


    // --- ECONOMY ACTIONS ---
    fun buyItem(item: ShopItem) {
        viewModelScope.launch {
            val currentBalance = _totalCoins.value
            if (currentBalance >= item.price) {
                val newBalance = currentBalance - item.price
                _totalCoins.value = newBalance
                prefs.edit().putInt("total_coins", newBalance).apply()
                questDao.insertPurchase(Purchase(itemName = item.name, icon = item.icon))
                _lastPurchasedItemIcon.value = item.icon
                _toastMessage.emit("Purchased ${item.name}!")
                delay(3000)
                _lastPurchasedItemIcon.value = null
            } else {
                _toastMessage.emit("Not enough coins!")
            }
        }
    }


    // --- USER PROFILE ACTIONS ---
    fun updateUserName(newName: String) {
        _userName.value = newName
        prefs.edit().putString("user_name", newName).apply()
    }

    fun updateUserAvatar(newAvatar: String) {
        _userAvatar.value = newAvatar
        prefs.edit().putString("user_avatar", newAvatar).apply()
    }

    fun updateStreak() {
        val newStreak = _streakCount.value + 1
        _streakCount.value = newStreak
        prefs.edit().putInt("user_streak", newStreak).apply()
    }

    fun dismissMilestoneDialog() { _showMilestoneDialog.value = null }
    fun dismissLevelUpDialog() { _showLevelUpDialog.value = false }


    // --- MAP & LOCATION LOGIC ---
    private val _mockUserX = MutableStateFlow(0.5f)
    val mockUserX = _mockUserX.asStateFlow()

    private val _mockUserY = MutableStateFlow(0.5f)
    val mockUserY = _mockUserY.asStateFlow()

    val campusBuildings = listOf(
        Building("CNSM Annex", 0.4f, 0.4f),
        Building("University Library", 0.6f, 0.3f),
        Building("Grand Stand", 0.3f, 0.7f),
        Building("CICS", 0.7f, 0.6f)
    )

    fun moveMockPlayer(x: Float, y: Float) {
        _mockUserX.value = x
        _mockUserY.value = y
    }

    fun isPlayerNearQuest(quest: Quest): Boolean {
        val dx = Math.abs(quest.targetX - _mockUserX.value)
        val dy = Math.abs(quest.targetY - _mockUserY.value)
        return dx < 0.1f && dy < 0.1f
    }

    fun formatLongTime(totalSeconds: Int): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) String.format("%02dh %02dm %02ds", hours, minutes, seconds)
        else String.format("%02dm %02ds", minutes, seconds)
    }


    // --- SHOP DATA ---
    val shopItems = listOf(
        ShopItem(name = "Ice Cream", price = 50, icon = "🍦"),
        ShopItem(name = "Coffee", price = 30, icon = "☕"),
        ShopItem(name = "Backpack", price = 200, icon = "🎒"),
        ShopItem(name = "Grad Cap", price = 500, icon = "🎓")
    )
}

data class Building(val name: String, val x: Float, val y: Float)