package com.example.shoppinglist.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun observeAll(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun findById(id: Long): Product?

    @Insert
    suspend fun insert(product: Product)

    @Update
    suspend fun update(product: Product): Int

    @Delete
    suspend fun delete(product: Product)
}
