package com.example.shoppinglist

import com.example.shoppinglist.data.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShoppingListTextTest {
    @Test
    fun formatsEveryProductOnASeparateLineInListOrder() {
        val products = listOf(Product("Хляб", 1), Product("Мляко", 2))

        assertEquals(
            "Списък за пазаруване\nХляб × 1\nМляко × 2",
            formatShoppingList("Списък за пазаруване", products),
        )
    }

    @Test
    fun emptyListHasNoTextToShare() {
        assertNull(formatShoppingList("Списък за пазаруване", emptyList()))
    }
}
