package com.example.shoppinglist.data

internal class ProductRepository(
    private val dao: ProductDao,
) {
    val products = dao.observeAll()

    suspend fun findProduct(id: Long): Product? = dao.findById(id)

    suspend fun addProduct(product: Product) = dao.insert(product)

    suspend fun updateProduct(product: Product): Boolean = dao.update(product) == 1

    suspend fun deleteProduct(product: Product) = dao.delete(product)
}
