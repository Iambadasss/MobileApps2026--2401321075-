package com.example.shoppinglist

import com.example.shoppinglist.data.Product
import com.example.shoppinglist.data.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingListViewModelTest {
    @Test
    fun displaysSavedProductsAndDeletesOnlyTheSelectedRow() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val selected = Product("Мляко", 1, id = 1)
                val remaining = Product("Мляко", 2, id = 2)
                val dao = FakeProductDao(listOf(selected, remaining))
                val viewModel = ShoppingListViewModel(ProductRepository(dao))

                assertEquals(listOf(selected, remaining), viewModel.products.first())
                viewModel.delete(selected)
                advanceUntilIdle()

                assertEquals(listOf(remaining), viewModel.products.first())
            } finally {
                Dispatchers.resetMain()
            }
        }
}
