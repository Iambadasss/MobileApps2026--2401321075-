package com.example.shoppinglist

import android.app.Application
import androidx.room.Room
import com.example.shoppinglist.data.ProductRepository
import com.example.shoppinglist.data.ShoppingListDatabase

class ShoppingListApplication : Application() {
    internal val products by lazy {
        val database = Room.databaseBuilder(
            this,
            ShoppingListDatabase::class.java,
            "shopping_list.db",
        ).build()
        ProductRepository(database.productDao())
    }
}
