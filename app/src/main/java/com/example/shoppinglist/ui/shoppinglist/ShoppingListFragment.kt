package com.example.shoppinglist.ui.shoppinglist

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.shoppinglist.R
import com.example.shoppinglist.data.model.ShoppingItem
import com.example.shoppinglist.databinding.FragmentShoppingListBinding

class ShoppingListFragment : Fragment() {

    private var _binding: FragmentShoppingListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ShoppingListViewModel by viewModels { ShoppingListViewModelFactory() }
    private lateinit var adapter: ShoppingListAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShoppingListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupAdapter() {
        adapter = ShoppingListAdapter(
            onItemClicked = { item ->
                val action = ShoppingListFragmentDirections.actionShoppingListFragmentToAddEditItemFragment(
                    itemId = item.id,
                    itemName = item.name,
                    itemQuantity = item.quantity,
                    itemCategory = item.category,
                    isCompleted = item.isCompleted,
                    userId = item.userId
                )
                findNavController().navigate(action)
            },
            onCheckChanged = { item, isChecked ->
                viewModel.updateItem(item.copy(isCompleted = isChecked))
            },
            onDeleteClicked = { item ->
                showDeleteConfirmation(item)
            },
            onQuantityChanged = { item, newQuantity ->
                viewModel.updateItem(item.copy(quantity = newQuantity))
            }
        )
        binding.recyclerView.adapter = adapter
    }

    private fun setupClickListeners() {
        // Botão de adicionar item
        binding.btnAddItem.setOnClickListener {
            val action = ShoppingListFragmentDirections.actionShoppingListFragmentToAddEditItemFragment(
                null, null, 1, null, false, null
            )
            findNavController().navigate(action)
        }

        // Botão de logout
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun observeViewModel() {
        viewModel.items.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            updateUI(list)
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun updateUI(items: List<ShoppingItem>) {
        val isEmpty = items.isEmpty()
        binding.emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE

        // Atualizar contador
        val pendingCount = items.count { !it.isCompleted }
        val totalCount = items.size
        binding.tvTotalCount.text = if (totalCount == 0) {
            "0 itens"
        } else {
            "$pendingCount de $totalCount itens"
        }
    }

    private fun showDeleteConfirmation(item: ShoppingItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar item")
            .setMessage("Tem a certeza que deseja eliminar '${item.name}'?")
            .setPositiveButton("Sim") { _, _ -> viewModel.deleteItem(item) }
            .setNegativeButton("Não", null)
            .show()
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Terminar sessão")
            .setMessage("Tem a certeza que deseja sair?")
            .setPositiveButton("Sim") { _, _ ->
                viewModel.logout()
                findNavController().navigate(R.id.action_shoppingListFragment_to_loginFragment)
            }
            .setNegativeButton("Não", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
