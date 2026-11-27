package com.example.shoppinglist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    val name: String,
    val quantity: Int,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)
