package com.example.shoppinglist

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.runner.AndroidJUnitRunner
import com.example.shoppinglist.data.ShoppingListDatabase

class ShoppingListTestRunner : AndroidJUnitRunner() {
    override fun newApplication(
        loader: ClassLoader,
        className: String,
        context: Context,
    ): Application = super.newApplication(loader, TestShoppingListApplication::class.java.name, context)
}

class TestShoppingListApplication : ShoppingListApplication() {
    override fun createDatabase(): ShoppingListDatabase = Room.inMemoryDatabaseBuilder(this, ShoppingListDatabase::class.java).build()
}
