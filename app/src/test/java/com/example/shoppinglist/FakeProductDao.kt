package com.example.shoppinglist

import com.example.shoppinglist.data.Product
import com.example.shoppinglist.data.ProductDao
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeProductDao(
    initial: List<Product> = emptyList(),
) : ProductDao {
    val products = MutableStateFlow(initial)

    override fun observeAll() = products

    override suspend fun findById(id: Long) = products.value.find { it.id == id }

    override suspend fun insert(product: Product) {
        val nextId = (products.value.maxOfOrNull { it.id } ?: 0L) + 1
        products.value = products.value + product.copy(id = nextId)
    }

    override suspend fun update(product: Product): Int {
        if (findById(product.id) == null) return 0
        products.value = products.value.map { if (it.id == product.id) product else it }
        return 1
    }

    override suspend fun delete(product: Product) {
        products.value = products.value.filterNot { it.id == product.id }
    }
}
