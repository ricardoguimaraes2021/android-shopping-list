package com.example.shoppinglist.ui.store

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.shoppinglist.R
import com.example.shoppinglist.data.firebase.FirebaseService
import com.example.shoppinglist.databinding.FragmentAdminProductsBinding

class AdminProductsFragment : Fragment() {

    private var _binding: FragmentAdminProductsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StoreViewModel by activityViewModels()
    private lateinit var adapter: ProductAdminAdapter
    
    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivProductImage.load(it) {
                crossfade(true)
            }
            binding.ivProductImage.visibility = View.VISIBLE
            binding.placeholderContainer.visibility = View.GONE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdminAdapter { product ->
            showDeleteConfirmation(product.id, product.name)
        }
        binding.recyclerProducts.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.imagePickerContainer.setOnClickListener {
            pickImage.launch("image/*")
        }
        
        binding.btnAddProduct.setOnClickListener {
            addProduct()
        }

        binding.btnLogout.setOnClickListener {
            FirebaseService.auth.signOut()
            findNavController().navigate(R.id.action_adminProductsFragment_to_loginFragment)
        }
    }

    private fun addProduct() {
        val name = binding.etProductName.text.toString().trim()
        val description = binding.etProductDescription.text.toString().trim()
        val priceText = binding.etProductPrice.text.toString().trim()
        val stockText = binding.etProductStock.text.toString().trim()
        val category = binding.etProductCategory.text.toString().trim()

        if (name.isEmpty()) {
            binding.etProductName.error = "Nome obrigatório"
            return
        }

        if (priceText.isEmpty()) {
            binding.etProductPrice.error = "Preço obrigatório"
            return
        }

        if (stockText.isEmpty()) {
            binding.etProductStock.error = "Stock obrigatório"
            return
        }

        val price = priceText.toDoubleOrNull()
        if (price == null || price < 0) {
            binding.etProductPrice.error = "Preço inválido"
            return
        }

        val stock = stockText.toIntOrNull()
        if (stock == null || stock < 0) {
            binding.etProductStock.error = "Stock inválido"
            return
        }

        viewModel.addProduct(requireContext(), name, description, price, stock, category, selectedImageUri)
        clearForm()
    }

    private fun clearForm() {
        binding.etProductName.text?.clear()
        binding.etProductDescription.text?.clear()
        binding.etProductPrice.text?.clear()
        binding.etProductStock.text?.clear()
        binding.etProductCategory.text?.clear()
        
        // Reset image picker
        selectedImageUri = null
        binding.ivProductImage.visibility = View.GONE
        binding.placeholderContainer.visibility = View.VISIBLE
    }

    private fun showDeleteConfirmation(productId: String, productName: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Produto")
            .setMessage("Tem a certeza que deseja eliminar \"$productName\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteProduct(productId)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        viewModel.success.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearSuccess()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnAddProduct.isEnabled = !isLoading
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
