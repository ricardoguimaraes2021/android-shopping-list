package com.example.shoppinglist.ui.shoppinglist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.shoppinglist.data.model.ShoppingItem
import com.example.shoppinglist.databinding.FragmentAddEditItemBinding

class AddEditItemFragment : Fragment() {

    private var _binding: FragmentAddEditItemBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ShoppingListViewModel by viewModels { ShoppingListViewModelFactory() }
    private val args: AddEditItemFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditItemBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        setupClickListeners()
    }

    private fun setupUI() {
        if (args.itemId != null) {
            // Modo edição
            binding.tvTitle.text = "Editar Item"
            binding.etName.setText(args.itemName)
            binding.etQuantity.setText(args.itemQuantity.toString())
            binding.etCategory.setText(args.itemCategory)
            binding.btnSave.text = "Atualizar"
        } else {
            // Modo criação
            binding.tvTitle.text = "Novo Item"
            binding.etQuantity.setText("1")
        }
    }

    private fun setupClickListeners() {
        // Botão voltar
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Botões de quantidade
        binding.btnDecreaseQty.setOnClickListener {
            val current = binding.etQuantity.text.toString().toIntOrNull() ?: 1
            if (current > 1) {
                binding.etQuantity.setText((current - 1).toString())
            }
        }

        binding.btnIncreaseQty.setOnClickListener {
            val current = binding.etQuantity.text.toString().toIntOrNull() ?: 1
            binding.etQuantity.setText((current + 1).toString())
        }

        // Botão guardar
        binding.btnSave.setOnClickListener {
            saveItem()
        }
    }

    private fun saveItem() {
        val name = binding.etName.text.toString().trim()
        val quantityStr = binding.etQuantity.text.toString()
        val category = binding.etCategory.text.toString().trim()

        if (name.isBlank()) {
            binding.etName.error = "Nome obrigatório"
            binding.etName.requestFocus()
            return
        }

        val quantity = quantityStr.toIntOrNull() ?: 1

        if (args.itemId != null) {
            // Atualizar item existente
            val updatedItem = ShoppingItem(
                id = args.itemId!!,
                name = name,
                quantity = quantity,
                category = category,
                isCompleted = args.isCompleted,
                userId = args.userId ?: ""
            )
            viewModel.updateItem(updatedItem)
        } else {
            // Criar novo item
            viewModel.addItem(name, quantity, category)
        }
        
        findNavController().popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
