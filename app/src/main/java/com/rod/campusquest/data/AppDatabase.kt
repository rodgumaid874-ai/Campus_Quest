package com.rod.campusquest.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


// DATABASE CONFIGURATION
@Database(
    entities = [Quest::class, ShopItem::class, Purchase::class],
    version = 8, // Version 8: Integrated Integer-based QuestTypes and Calendar Support
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun questDao(): QuestDao


    // SINGLETON PATTERN & THREAD SAFETY
    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null


        /**
         * Returns the database instance.
         * Uses synchronized(this) to act as a mutex lock, preventing race
         * conditions during initialization.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quest_database"
                )
                    // Wipes old schema (isDaily/isMajor) for the new questType system
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}