package com.example.shoppinglist.ui.shoppinglist

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shoppinglist.R
import com.example.shoppinglist.data.model.ShoppingItem
import com.example.shoppinglist.databinding.ItemShoppingBinding

class ShoppingListAdapter(
    private val onItemClicked: (ShoppingItem) -> Unit,
    private val onCheckChanged: (ShoppingItem, Boolean) -> Unit,
    private val onDeleteClicked: (ShoppingItem) -> Unit,
    private val onQuantityChanged: (ShoppingItem, Int) -> Unit
) : ListAdapter<ShoppingItem, ShoppingListAdapter.ItemViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemShoppingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class ItemViewHolder(private val binding: ItemShoppingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ShoppingItem) {
            binding.tvName.text = item.name
            binding.tvQuantity.text = item.quantity.toString()
            binding.tvCategory.text = item.category.ifEmpty { "Sem categoria" }

            // Listener do checkbox
            binding.cbCompleted.setOnCheckedChangeListener(null)
            binding.cbCompleted.isChecked = item.isCompleted

            // Visual baseado no estado
            updateVisualState(item.isCompleted)

            binding.cbCompleted.setOnCheckedChangeListener { _, isChecked ->
                updateVisualState(isChecked)
                onCheckChanged(item, isChecked)
            }

            // Botões de quantidade
            binding.btnDecrease.setOnClickListener {
                if (item.quantity > 1) {
                    onQuantityChanged(item, item.quantity - 1)
                }
            }

            binding.btnIncrease.setOnClickListener {
                onQuantityChanged(item, item.quantity + 1)
            }

            // Clique no item para editar
            binding.root.setOnClickListener {
                onItemClicked(item)
            }

            // Long press para eliminar
            binding.root.setOnLongClickListener {
                onDeleteClicked(item)
                true
            }
        }

        private fun updateVisualState(completed: Boolean) {
            val context = binding.root.context
            
            if (completed) {
                // Item marcado como comprado
                binding.cardContainer.setBackgroundResource(R.drawable.bg_card_completed)
                binding.tvName.paintFlags = binding.tvName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvName.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                binding.tvCategory.setTextColor(ContextCompat.getColor(context, R.color.text_hint))
                binding.imageContainer.alpha = 0.5f
                binding.quantityContainer.alpha = 0.5f
            } else {
                // Item não comprado
                binding.cardContainer.setBackgroundResource(R.drawable.bg_card)
                binding.tvName.paintFlags = binding.tvName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvName.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                binding.tvCategory.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                binding.imageContainer.alpha = 1f
                binding.quantityContainer.alpha = 1f
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ShoppingItem>() {
        override fun areItemsTheSame(oldItem: ShoppingItem, newItem: ShoppingItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ShoppingItem, newItem: ShoppingItem) = oldItem == newItem
    }
}
