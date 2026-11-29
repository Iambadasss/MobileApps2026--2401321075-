package com.example.shoppinglist

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.fragment.findNavController
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class ProductFormFragment : Fragment(R.layout.fragment_product_form) {
    private val viewModel: ProductFormViewModel by viewModels {
        viewModelFactory {
            initializer {
                val application = requireActivity().application as ShoppingListApplication
                ProductFormViewModel(
                    application.products,
                    arguments?.getLong(PRODUCT_ID_ARGUMENT) ?: 0L,
                )
            }
        }
    }
    private var fieldsInitialized = false

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        fieldsInitialized = savedInstanceState?.getBoolean(FIELDS_INITIALIZED) == true

        val toolbar = view.findViewById<MaterialToolbar>(R.id.product_form_toolbar)
        val nameField = view.findViewById<TextInputLayout>(R.id.product_name_field)
        val quantityField = view.findViewById<TextInputLayout>(R.id.product_quantity_field)
        val nameInput = view.findViewById<TextInputEditText>(R.id.product_name_input)
        val quantityInput = view.findViewById<TextInputEditText>(R.id.product_quantity_input)
        val saveButton = view.findViewById<MaterialButton>(R.id.save_product_button)
        val unavailable = view.findViewById<TextView>(R.id.product_unavailable)

        toolbar.setTitle(if (viewModel.isEditing) R.string.edit_product else R.string.add_product)
        toolbar.setNavigationOnClickListener { closeForm(view) }
        nameInput.doAfterTextChanged { nameField.error = null }
        quantityInput.doAfterTextChanged { quantityField.error = null }
        saveButton.setOnClickListener {
            when (viewModel.save(nameInput.text.toString(), quantityInput.text.toString())) {
                ProductInputError.NAME -> {
                    nameField.error = getString(R.string.product_name_required)
                    nameInput.requestFocus()
                }

                ProductInputError.QUANTITY -> {
                    quantityField.error = getString(R.string.product_quantity_invalid)
                    quantityInput.requestFocus()
                }

                null -> {
                    Unit
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        if (state is ProductFormState.Ready && !fieldsInitialized) {
                            state.product?.let { product ->
                                nameInput.setText(product.name)
                                quantityInput.setText(product.quantity.toString())
                            }
                            fieldsInitialized = true
                        }
                        val canEdit = state is ProductFormState.Ready && !state.saving
                        nameField.isEnabled = canEdit
                        quantityField.isEnabled = canEdit
                        saveButton.isEnabled = canEdit
                        unavailable.isVisible = state == ProductFormState.Unavailable
                        if (state == ProductFormState.Saved) closeForm(view)
                    }
                }
                launch {
                    viewModel.saveFailures.collect {
                        Snackbar.make(view, R.string.save_product_failed, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun closeForm(view: View) {
        WindowCompat
            .getInsetsController(requireActivity().window, view)
            .hide(WindowInsetsCompat.Type.ime())
        findNavController().navigateUp()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(FIELDS_INITIALIZED, fieldsInitialized)
    }

    private companion object {
        const val FIELDS_INITIALIZED = "fieldsInitialized"
    }
}
