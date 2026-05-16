package com.example.ledger.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.ledger.databinding.FragmentAddCustomerBinding
import com.example.ledger.data.model.Customer
import com.example.ledger.viewmodel.LedgerViewModel

class AddCustomerFragment : Fragment() {

    private var _binding: FragmentAddCustomerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LedgerViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddCustomerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdown()
        setupListeners()
    }

    private fun setupDropdown() {
        val groups = arrayOf("None", "Morning", "Evening", "Both")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, groups)
        binding.actvDeliveryGroup.setAdapter(adapter)
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            saveCustomer()
        }
    }

    private fun saveCustomer() {
        val name = binding.etName.text.toString().trim()
        val mobile = binding.etMobile.text.toString().trim()
        val deliveryGroup = binding.actvDeliveryGroup.text.toString()
        val morningQty = binding.etMorningQty.text.toString().toDoubleOrNull() ?: 0.0
        val eveningQty = binding.etEveningQty.text.toString().toDoubleOrNull() ?: 0.0
        val rate = binding.etRate.text.toString().toDoubleOrNull() ?: 0.0

        if (name.isEmpty() || mobile.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill name and mobile", Toast.LENGTH_SHORT).show()
            return
        }

        val customer = Customer(
            name = name,
            mobile = mobile,
            deliveryGroup = if (deliveryGroup == "None") null else deliveryGroup,
            morningQty = morningQty,
            eveningQty = eveningQty,
            milkRate = rate,
            customerType = if (rate > 0) "Milk" else "General"
        )

        viewModel.insertCustomer(customer)
        Toast.makeText(requireContext(), "Customer Added Successfully", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
