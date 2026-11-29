package com.example.shoppinglist

import com.example.shoppinglist.data.Product
import com.example.shoppinglist.data.ProductRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductFormViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun rejectsBlankNamesAndInvalidQuantitiesWithoutWriting() =
        runTest {
            val dao = FakeProductDao()
            val form = ProductFormViewModel(ProductRepository(dao), productId = 0)

            assertEquals(ProductInputError.NAME, form.save("  ", "1"))
            for (invalidQuantity in listOf("", "0", "-2", "1.5", "abc", "2147483648")) {
                assertEquals(ProductInputError.QUANTITY, form.save("Мляко", invalidQuantity))
            }
            advanceUntilIdle()

            assertTrue(dao.products.value.isEmpty())
            assertEquals(ProductFormState.Ready(product = null), form.state.value)
        }

    @Test
    fun savesTrimmedInputAndIgnoresASecondClickWhileSaving() =
        runTest {
            val dao = FakeProductDao()
            val form = ProductFormViewModel(ProductRepository(dao), productId = 0)

            assertFalse(form.isEditing)
            assertNull(form.save("  Мляко  ", " 2 "))
            assertEquals(ProductFormState.Ready(product = null, saving = true), form.state.value)
            form.save("Хляб", "1")
            advanceUntilIdle()

            assertEquals(listOf(Product("Мляко", 2, id = 1)), dao.products.value)
            assertEquals(ProductFormState.Saved, form.state.value)
        }

    @Test
    fun loadsAndUpdatesTheExistingProduct() =
        runTest {
            val original = Product("Мляко", 1, id = 4)
            val dao = FakeProductDao(listOf(original))
            val form = ProductFormViewModel(ProductRepository(dao), productId = original.id)

            assertTrue(form.isEditing)
            assertEquals(ProductFormState.Loading, form.state.value)
            advanceUntilIdle()
            assertEquals(ProductFormState.Ready(original), form.state.value)

            assertNull(form.save("Прясно мляко", "3"))
            advanceUntilIdle()

            assertEquals(listOf(Product("Прясно мляко", 3, id = original.id)), dao.products.value)
            assertEquals(ProductFormState.Saved, form.state.value)
        }

    @Test
    fun showsAnUnavailableProductIfItWasDeletedBeforeSaving() =
        runTest {
            val original = Product("Мляко", 1, id = 4)
            val dao = FakeProductDao(listOf(original))
            val form = ProductFormViewModel(ProductRepository(dao), productId = original.id)
            advanceUntilIdle()

            dao.delete(original)
            form.save("Мляко", "3")
            advanceUntilIdle()

            assertEquals(ProductFormState.Unavailable, form.state.value)
            assertTrue(dao.products.value.isEmpty())
        }

    @Test
    fun showsAnUnavailableProductIfTheEditScreenOpensWithAMissingId() =
        runTest {
            val dao = FakeProductDao()
            val form = ProductFormViewModel(ProductRepository(dao), productId = 4)
            advanceUntilIdle()

            assertEquals(ProductFormState.Unavailable, form.state.value)
            form.save("Мляко", "3")
            advanceUntilIdle()
            assertTrue(dao.products.value.isEmpty())
        }
}
