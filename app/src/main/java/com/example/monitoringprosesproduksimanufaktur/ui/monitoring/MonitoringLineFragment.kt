package com.example.monitoringprosesproduksimanufaktur.ui.monitoring

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.databinding.FragmentMonitoringLineBinding
import com.example.monitoringprosesproduksimanufaktur.ui.adapter.LineCardAdapter
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.MonitoringViewModel
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch

class MonitoringLineFragment : Fragment() {

    private var _binding: FragmentMonitoringLineBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MonitoringViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    private lateinit var adapter: LineCardAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMonitoringLineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeData()
    }

    private fun setupViews() {
        adapter = LineCardAdapter { line ->
            val bundle = Bundle().apply {
                putInt("lineId", line.id)
                putString("lineName", line.lineName)
            }
            findNavController().navigate(R.id.action_line_to_machines, bundle)
        }
        binding.rvMonitoringLines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMonitoringLines.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadLines()
        }

        binding.chipGroupShift.setOnCheckedStateChangeListener { _, checkedIds ->
            val shift = when {
                checkedIds.contains(R.id.chip_shift_1) -> 1
                checkedIds.contains(R.id.chip_shift_2) -> 2
                checkedIds.contains(R.id.chip_shift_3) -> 3
                else -> null
            }
            viewModel.loadLines(shift)
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.linesState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.swipeRefresh.isRefreshing = true
                        }
                        is Resource.Success -> {
                            binding.swipeRefresh.isRefreshing = false
                            adapter.submitList(resource.data)
                        }
                        is Resource.Error -> {
                            binding.swipeRefresh.isRefreshing = false
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
