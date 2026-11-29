package com.example.shoppinglist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shoppinglist.data.Product
import com.google.android.material.button.MaterialButton

internal class ProductsAdapter(
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit,
) : ListAdapter<Product, ProductsAdapter.ProductViewHolder>(ProductDiff) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProductViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(
        view: View,
    ) : RecyclerView.ViewHolder(view) {
        private val name = view.findViewById<TextView>(R.id.product_row_name)
        private val quantity = view.findViewById<TextView>(R.id.product_row_quantity)
        private val edit = view.findViewById<MaterialButton>(R.id.edit_product_button)
        private val delete = view.findViewById<MaterialButton>(R.id.delete_product_button)

        fun bind(product: Product) {
            val context = itemView.context
            name.text = product.name
            quantity.text = context.getString(R.string.product_quantity_value, product.quantity)
            edit.contentDescription = context.getString(R.string.edit_product_description, product.name)
            delete.contentDescription = context.getString(R.string.delete_product_description, product.name)
            edit.setOnClickListener { onEdit(product) }
            delete.setOnClickListener { onDelete(product) }
        }
    }

    private object ProductDiff : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(
            oldItem: Product,
            newItem: Product,
        ) = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Product,
            newItem: Product,
        ) = oldItem == newItem
    }
}
