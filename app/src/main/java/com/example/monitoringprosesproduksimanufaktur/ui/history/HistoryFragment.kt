package com.example.monitoringprosesproduksimanufaktur.ui.history

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.MachineProblem
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.databinding.FragmentHistoryBinding
import com.example.monitoringprosesproduksimanufaktur.ui.adapter.ProblemAdapter
import com.example.monitoringprosesproduksimanufaktur.ui.adapter.ProductionHistoryAdapter
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.HistoryViewModel
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ProblemViewModel
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ViewModelFactory
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryViewModel by viewModels {
        ViewModelFactory(requireContext())
    }
    private val problemViewModel: ProblemViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    private lateinit var productionAdapter: ProductionHistoryAdapter
    private lateinit var problemAdapter: ProblemAdapter
    private var currentTab = 0 // 0 = Produksi, 1 = Problem

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeData()
    }

    private fun setupViews() {
        productionAdapter = ProductionHistoryAdapter()
        problemAdapter = ProblemAdapter { problem ->
            showUpdateStatusDialog(problem)
        }

        binding.rvHistoryList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistoryList.adapter = productionAdapter

        binding.tabLayoutHistory.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                if (currentTab == 0) {
                    binding.rvHistoryList.adapter = productionAdapter
                } else {
                    binding.rvHistoryList.adapter = problemAdapter
                }
                updateEmptyState()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.swipeRefreshHistory.setOnRefreshListener {
            if (currentTab == 0) {
                viewModel.loadProductionHistory()
            } else {
                viewModel.loadProblemHistory()
            }
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.productionHistory.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                if (currentTab == 0) binding.swipeRefreshHistory.isRefreshing = true
                            }
                            is Resource.Success -> {
                                if (currentTab == 0) binding.swipeRefreshHistory.isRefreshing = false
                                productionAdapter.submitList(resource.data)
                                updateEmptyState()
                            }
                            is Resource.Error -> {
                                if (currentTab == 0) binding.swipeRefreshHistory.isRefreshing = false
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }

                launch {
                    viewModel.problemHistory.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                if (currentTab == 1) binding.swipeRefreshHistory.isRefreshing = true
                            }
                            is Resource.Success -> {
                                if (currentTab == 1) binding.swipeRefreshHistory.isRefreshing = false
                                problemAdapter.submitList(resource.data)
                                updateEmptyState()
                            }
                            is Resource.Error -> {
                                if (currentTab == 1) binding.swipeRefreshHistory.isRefreshing = false
                            }
                        }
                    }
                }
            }
        }
    }

    private fun updateEmptyState() {
        val isEmpty = if (currentTab == 0) {
            productionAdapter.itemCount == 0
        } else {
            problemAdapter.itemCount == 0
        }
        binding.tvEmptyHistory.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    private fun showUpdateStatusDialog(problem: MachineProblem) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_update_problem_status, null)

        val spinner = dialogView.findViewById<Spinner>(R.id.spinner_new_status)
        val etUpdatedBy = dialogView.findViewById<EditText>(R.id.et_updated_by)
        val statusList = arrayOf("OPEN", "IN PROGRESS", "RESOLVED")
        spinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusList)

        val currentIndex = statusList.indexOf(problem.problemStatus).coerceAtLeast(0)
        spinner.setSelection(currentIndex)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<View>(R.id.dialog_btn_cancel).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<View>(R.id.dialog_btn_save_status).setOnClickListener {
            val newStatus = spinner.selectedItem.toString()
            val updatedBy = etUpdatedBy.text.toString().trim().ifEmpty { "Teknisi" }

            problemViewModel.updateStatus(problem.id, newStatus, updatedBy)
            dialog.dismiss()
            Toast.makeText(requireContext(), "Status problem berhasil diperbarui", Toast.LENGTH_SHORT).show()
            viewModel.loadProblemHistory()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
