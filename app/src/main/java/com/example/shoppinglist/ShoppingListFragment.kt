package com.example.shoppinglist

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton

class ShoppingListFragment : Fragment(R.layout.fragment_shopping_list) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<MaterialButton>(R.id.add_product_button).setOnClickListener {
            findNavController().navigate(R.id.action_shoppingListFragment_to_productFormFragment)
        }
    }
}
