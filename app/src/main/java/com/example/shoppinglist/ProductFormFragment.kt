package com.example.shoppinglist

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.appbar.MaterialToolbar

class ProductFormFragment : Fragment(R.layout.fragment_product_form) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<MaterialToolbar>(R.id.product_form_toolbar)
            .setNavigationOnClickListener { findNavController().navigateUp() }
    }
}
