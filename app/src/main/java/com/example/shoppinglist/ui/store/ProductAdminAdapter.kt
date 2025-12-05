package com.example.shoppinglist.ui.store

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shoppinglist.data.model.Product
import com.example.shoppinglist.databinding.ItemProductAdminBinding
import java.text.NumberFormat
import java.util.Locale

class ProductAdminAdapter(
    private val onDelete: (Product) -> Unit
) : ListAdapter<Product, ProductAdminAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductAdminBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(
        private val binding: ItemProductAdminBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "PT"))

        fun bind(product: Product) {
            binding.apply {
                tvProductName.text = product.name
                tvCategory.text = product.category.ifEmpty { "Sem categoria" }
                tvPrice.text = currencyFormat.format(product.price)
                tvStock.text = product.stock.toString()

                btnDelete.setOnClickListener {
                    onDelete(product)
                }
            }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}

