package com.example.shoppinglist

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.Product
import com.example.shoppinglist.data.ProductRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

internal class ShoppingListViewModel(
    private val repository: ProductRepository,
) : ViewModel() {
    private val deletionErrors = Channel<Unit>(Channel.CONFLATED)

    val products = repository.products
    val deleteFailures = deletionErrors.receiveAsFlow()

    fun delete(product: Product) {
        viewModelScope.launch {
            try {
                repository.deleteProduct(product)
            } catch (_: SQLiteException) {
                deletionErrors.trySend(Unit)
            }
        }
    }
}
