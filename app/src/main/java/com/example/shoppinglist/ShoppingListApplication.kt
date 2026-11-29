package com.example.shoppinglist

import android.app.Application
import androidx.room.Room
import com.example.shoppinglist.data.ProductRepository
import com.example.shoppinglist.data.ShoppingListDatabase

open class ShoppingListApplication : Application() {
    internal val products by lazy { ProductRepository(createDatabase().productDao()) }

    protected open fun createDatabase(): ShoppingListDatabase =
        Room
            .databaseBuilder(
                this,
                ShoppingListDatabase::class.java,
                "shopping_list.db",
            ).build()
}
