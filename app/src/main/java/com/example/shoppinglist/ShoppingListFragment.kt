package com.example.shoppinglist

import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.shoppinglist.data.Product
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ShoppingListFragment : Fragment(R.layout.fragment_shopping_list) {
    private val viewModel: ShoppingListViewModel by viewModels()
    private var deleteDialog: AlertDialog? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val status = view.findViewById<TextView>(R.id.list_status)
        val list = view.findViewById<RecyclerView>(R.id.products_list)
        val adapter = ProductsAdapter(
            onEdit = { openProductForm(it.id) },
            onDelete = ::confirmDelete,
        )
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter
        view.findViewById<MaterialButton>(R.id.add_product_button).setOnClickListener {
            openProductForm()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.products
                        .catch { error ->
                            if (error !is SQLiteException) throw error
                            list.isVisible = false
                            status.setText(R.string.list_load_failed)
                            status.isVisible = true
                        }
                        .collect { products ->
                            adapter.submitList(products)
                            list.isVisible = products.isNotEmpty()
                            status.setText(R.string.empty_list)
                            status.isVisible = products.isEmpty()
                        }
                }
                launch {
                    viewModel.deleteFailures.collect {
                        Snackbar.make(view, R.string.delete_product_failed, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun openProductForm(productId: Long = 0L) {
        val controller = findNavController()
        if (controller.currentDestination?.id == R.id.shoppingListFragment) {
            controller.navigate(
                R.id.action_shoppingListFragment_to_productFormFragment,
                Bundle().apply { putLong(PRODUCT_ID_ARGUMENT, productId) },
            )
        }
    }

    private fun confirmDelete(product: Product) {
        deleteDialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_product_title)
            .setMessage(getString(R.string.delete_product_message, product.name))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete_product) { _, _ -> viewModel.delete(product) }
            .show()
        deleteDialog?.setOnDismissListener { deleteDialog = null }
    }

    override fun onDestroyView() {
        deleteDialog?.dismiss()
        deleteDialog = null
        super.onDestroyView()
    }
}
