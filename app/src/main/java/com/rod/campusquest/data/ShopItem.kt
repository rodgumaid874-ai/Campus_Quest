package com.rod.campusquest.data

import androidx.room.Entity
import androidx.room.PrimaryKey


// SHOP ITEM ENTITY (The Catalog)
@Entity(tableName = "shop_items")
data class ShopItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val price: Int,
    val icon: String // e.g., "🍦" ice cream
)


// PURCHASE ENTITY (The Transaction Ledger)
@Entity(tableName = "purchases")
data class Purchase(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val itemName: String,
    val icon: String,
    val timestamp: Long = System.currentTimeMillis() // Acts as the system timestamp for ordering history
)