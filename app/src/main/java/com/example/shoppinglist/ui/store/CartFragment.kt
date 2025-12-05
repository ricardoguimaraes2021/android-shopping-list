package com.example.shoppinglist.ui.store

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.shoppinglist.databinding.FragmentCartBinding
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StoreViewModel by activityViewModels()
    private lateinit var adapter: CartAdapter

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "PT"))

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(
            onQuantityChanged = { cartItem, newQuantity ->
                viewModel.updateCartQuantity(cartItem, newQuantity)
            },
            onRemove = { cartItem ->
                viewModel.removeFromCart(cartItem)
            }
        )
        binding.recyclerCart.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnCheckout.setOnClickListener {
            showCheckoutConfirmation()
        }
    }

    private fun showCheckoutConfirmation() {
        val total = viewModel.cartTotal.value ?: 0.0
        val itemCount = viewModel.cartCount.value ?: 0

        if (itemCount == 0) {
            Toast.makeText(requireContext(), "O carrinho está vazio!", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Confirmar Compra")
            .setMessage("Total: ${currencyFormat.format(total)}\n\nDeseja finalizar a compra?")
            .setPositiveButton("Confirmar") { _, _ ->
                viewModel.checkout()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.cartItems.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            
            val isEmpty = items.isEmpty()
            binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.recyclerCart.visibility = if (isEmpty) View.GONE else View.VISIBLE
            binding.btnCheckout.isEnabled = !isEmpty
            binding.btnCheckout.alpha = if (isEmpty) 0.5f else 1f
        }

        viewModel.cartTotal.observe(viewLifecycleOwner) { total ->
            binding.tvSubtotal.text = currencyFormat.format(total)
            binding.tvTotal.text = currencyFormat.format(total)
        }

        viewModel.cartCount.observe(viewLifecycleOwner) { count ->
            binding.tvItemCount.text = "$count ${if (count == 1) "item" else "itens"}"
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.success.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearSuccess()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnCheckout.isEnabled = !isLoading && (viewModel.cartItems.value?.isNotEmpty() == true)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

