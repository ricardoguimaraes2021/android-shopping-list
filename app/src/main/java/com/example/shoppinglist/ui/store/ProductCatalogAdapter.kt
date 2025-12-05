package com.example.shoppinglist.ui.store

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.shoppinglist.R
import com.example.shoppinglist.data.model.Product
import com.example.shoppinglist.databinding.ItemProductCatalogBinding
import java.text.NumberFormat
import java.util.Locale

class ProductCatalogAdapter(
    private val onAddToCart: (Product) -> Unit
) : ListAdapter<Product, ProductCatalogAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductCatalogBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(
        private val binding: ItemProductCatalogBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "PT"))

        fun bind(product: Product) {
            binding.apply {
                tvProductName.text = product.name
                tvCategory.text = product.category
                tvPrice.text = currencyFormat.format(product.price)
                tvStock.text = "Stock: ${product.stock}"

                // Load product image from local storage
                if (product.imageUrl.isNotEmpty()) {
                    val imageFile = java.io.File(product.imageUrl)
                    if (imageFile.exists()) {
                        ivProductImage.load(imageFile) {
                            crossfade(true)
                            placeholder(R.drawable.ic_cart)
                            error(R.drawable.ic_cart)
                        }
                        ivProductImage.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                        ivProductImage.alpha = 1f
                    } else {
                        ivProductImage.setImageResource(R.drawable.ic_cart)
                        ivProductImage.scaleType = android.widget.ImageView.ScaleType.CENTER
                        ivProductImage.alpha = 0.5f
                    }
                } else {
                    ivProductImage.setImageResource(R.drawable.ic_cart)
                    ivProductImage.scaleType = android.widget.ImageView.ScaleType.CENTER
                    ivProductImage.alpha = 0.5f
                }

                val isOutOfStock = product.stock <= 0
                btnAddToCart.isEnabled = !isOutOfStock
                btnAddToCart.alpha = if (isOutOfStock) 0.5f else 1f
                btnAddToCart.text = if (isOutOfStock) "Esgotado" else "Adicionar"

                btnAddToCart.setOnClickListener {
                    if (!isOutOfStock) {
                        onAddToCart(product)
                    }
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

