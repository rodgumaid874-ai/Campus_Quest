**Campus Quest 🎓📍**

**Campus Quest** is a gamified productivity and exploration app designed to turn university life into an adventure. Built with modern Android development practices, it encourages students to stay active and organized by completing missions scattered across the campus map.

## 🚀 Features

### 🗺️ Spatial Exploration
- **Interactive Campus Map**: Navigate through a custom-rendered map of the MSU Main Campus.
- **Mock Location Simulation**: Use intuitive sliders to simulate movement across the campus for testing and interaction.
- **Quest Pins**: Visualize available missions as spatial points. Pins react dynamically to player proximity.

### 📜 Quest System
- **Categories**: Tasks are divided into **Daily**, **Minor**, and **Major** quests, each offering scaled rewards.
- **Deadline Monitor**: Real-time tracking of mission expiration. Failing to complete a quest on time results in an HP penalty.
- **Proximity Completion**: Quests can only be completed when the player is physically (or via simulation) near the target location.

### 🎮 Gamification & Economy
- **Progress Tracking**: Earn XP to level up your "Explorer" rank.
- **Virtual Currency**: Collect coins from successful missions to spend in the campus shop.
- **HP & Streaks**: Maintain your health by staying on top of daily tasks and build streaks for consistent performance.
- **Passive Recovery**: HP slowly regenerates over time.

### 🛍️ Rewards & Customization
- **In-App Shop**: Purchase virtual treats like Ice Cream, Coffee, or Graduation Caps using earned coins.
- **Vending Animation**: A playful visual feedback system for shop transactions.
- **User Profile**: Customize your explorer identity with unique avatars and names.

### ⚙️ System Architecture
- **Background Maintenance**: A `ResetWorker` (WorkManager) ensures daily quests are refreshed and penalties are applied even when the app is closed.
- **Reactive State**: Built entirely with **Jetpack Compose** and **Kotlin Flow** for a fluid, real-time UI.
- **Local Persistence**: Uses **Room Database** to securely store quest data, purchase history, and user stats.

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Local Database**: Room
- **Background Processing**: WorkManager
- **Architecture**: MVVM (Model-View-ViewModel)
- **Dependency Management**: Gradle (KTS)

## 📦 Getting Started

1. Clone the repository.
2. Open the project in **Android Studio**.
3. Sync the Gradle files.
4. Run the app on an emulator or physical device.

---

*Developed with ❤️ for the MSU Community.*
