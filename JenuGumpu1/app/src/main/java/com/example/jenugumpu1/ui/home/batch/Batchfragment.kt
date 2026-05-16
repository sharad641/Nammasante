package com.jenugumpu.ui.batch

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.jenugumpu.HoneyGrader
import com.jenugumpu.data.entity.BatchRecord
import com.jenugumpu.databinding.FragmentBatchBinding
import com.jenugumpu.viewmodel.CollectiveViewModel
import kotlinx.coroutines.launch

class BatchFragment : Fragment() {

    private var _binding: FragmentBatchBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CollectiveViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = BatchAdapter(
            onStatusClick = { batch -> showStatusDialog(batch) }
        )
        binding.rvBatches.adapter = adapter

        viewModel.allBatches.observe(viewLifecycleOwner) { batches ->
            adapter.submitList(batches)
            binding.tvEmptyState.visibility =
                if (batches.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddBatch.setOnClickListener {
            showAddBatchDialog()
        }
    }

    private fun showStatusDialog(batch: BatchRecord) {
        val statuses = arrayOf("Pending", "Filtering", "Ready to Ship", "Sold")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Update status — ${batch.batchId}")
            .setItems(statuses) { _, which ->
                viewModel.updateBatchStatus(batch.batchId, statuses[which])
            }
            .show()
    }

    private fun showAddBatchDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(com.jenugumpu.R.layout.dialog_add_batch, null)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("New Batch Entry")
            .setView(dialogView)
            .setPositiveButton("Create") { _, _ ->
                lifecycleScope.launch {
                    val batchId = viewModel.generateBatchId()
                    val batch = BatchRecord(
                        batchId = batchId,
                        floralSource = "Coffee Blossom",
                        grade = "A",
                        totalQuantityKg = 0f,
                        harvesterName = "",
                        locationName = "",
                        dateMillis = System.currentTimeMillis(),
                        status = "Pending"
                    )
                    viewModel.addBatch(batch)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}