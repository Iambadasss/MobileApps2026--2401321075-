package com.example.shoppinglist

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.Product
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

internal class ShoppingListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as ShoppingListApplication).products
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
