package com.example.shoppinglist

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.Product
import com.example.shoppinglist.data.ProductRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

internal const val PRODUCT_ID_ARGUMENT = "productId"

internal sealed interface ProductFormState {
    data object Loading : ProductFormState

    data class Ready(
        val product: Product?,
        val saving: Boolean = false,
    ) : ProductFormState

    data object Unavailable : ProductFormState

    data object Saved : ProductFormState
}

internal enum class ProductInputError {
    NAME,
    QUANTITY,
}

internal class ProductFormViewModel(
    private val repository: ProductRepository,
    private val productId: Long,
) : ViewModel() {
    private val formState = MutableStateFlow<ProductFormState>(ProductFormState.Loading)
    private val savingErrors = Channel<Unit>(Channel.CONFLATED)

    val isEditing = productId != 0L
    val state = formState.asStateFlow()
    val saveFailures = savingErrors.receiveAsFlow()

    init {
        if (isEditing) {
            viewModelScope.launch {
                formState.value =
                    try {
                        repository
                            .findProduct(productId)
                            ?.let { ProductFormState.Ready(it) }
                            ?: ProductFormState.Unavailable
                    } catch (_: SQLiteException) {
                        ProductFormState.Unavailable
                    }
            }
        } else {
            formState.value = ProductFormState.Ready(product = null)
        }
    }

    fun save(
        rawName: String,
        rawQuantity: String,
    ): ProductInputError? {
        val ready = formState.value as? ProductFormState.Ready ?: return null
        if (ready.saving) return null

        val name = rawName.trim()
        if (name.isEmpty()) return ProductInputError.NAME
        val quantity =
            rawQuantity.trim().toIntOrNull()?.takeIf { it > 0 }
                ?: return ProductInputError.QUANTITY

        formState.value = ready.copy(saving = true)
        viewModelScope.launch {
            try {
                val product = Product(name = name, quantity = quantity, id = productId)
                val saved =
                    if (isEditing) {
                        repository.updateProduct(product)
                    } else {
                        repository.addProduct(product)
                        true
                    }
                formState.value =
                    if (saved) {
                        ProductFormState.Saved
                    } else {
                        ProductFormState.Unavailable
                    }
            } catch (_: SQLiteException) {
                formState.value = ready
                savingErrors.trySend(Unit)
            }
        }
        return null
    }
}
