package com.example.arvag.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.arvag.R
import com.example.arvag.adapter.OnHeartClick
import com.example.arvag.adapter.ProductWishlistAdapter
import com.example.arvag.database.ProductDataBase
import com.example.arvag.utils.SpaceItemDecoration
import kotlinx.coroutines.launch

class WishlistFragment : Fragment(), OnHeartClick {
    private lateinit var productsAdapter: ProductWishlistAdapter
    private lateinit var recyclerProductView: RecyclerView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_wishlist, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recyclerProductView = view.findViewById(R.id.recycler_product_wishlist)
        recyclerProductView.layoutManager = GridLayoutManager(context, 2)
        recyclerProductView.addItemDecoration(SpaceItemDecoration())
        view.findViewById<ImageView>(R.id.delete_button).setOnClickListener {
            if (!::productsAdapter.isInitialized || productsAdapter.getList().isEmpty()) return@setOnClickListener
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.wishlist_clear_title)
                .setMessage(R.string.wishlist_clear_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.wishlist_clear_confirm) { _, _ ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        ProductDataBase(requireContext()).productDao().deleteAllItems()
                        refresh()
                    }
                }
                .show()
        }
        refresh()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && view != null) refresh()
    }

    private fun refresh() {
        viewLifecycleOwner.lifecycleScope.launch {
            val products = ProductDataBase(requireContext()).productDao().getAllProducts()
            productsAdapter = ProductWishlistAdapter(requireContext(), products, this@WishlistFragment)
            recyclerProductView.adapter = productsAdapter
        }
    }

    override fun onClickHeart(view: View?, position: Int) {
        if (!::productsAdapter.isInitialized) return
        val product = productsAdapter.getList().getOrNull(position) ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            ProductDataBase(requireContext()).productDao().deleteProductItem(product)
            refresh()
        }
    }
}
