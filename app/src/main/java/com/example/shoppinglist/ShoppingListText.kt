package com.example.shoppinglist

import com.example.shoppinglist.data.Product

internal fun formatShoppingList(
    title: String,
    products: List<Product>,
): String? {
    if (products.isEmpty()) return null

    return products.joinToString(separator = "\n", prefix = "$title\n") { product ->
        "${product.name} × ${product.quantity}"
    }
}
