package com.example.monitoringprosesproduksimanufaktur.ui.dashboard

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.MachineProblem
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.databinding.FragmentDashboardBinding
import com.example.monitoringprosesproduksimanufaktur.ui.adapter.DashboardLineAdapter
import com.example.monitoringprosesproduksimanufaktur.ui.adapter.ProblemAdapter
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.DashboardViewModel
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ProblemViewModel
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels {
        ViewModelFactory(requireContext())
    }
    private val problemViewModel: ProblemViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    private lateinit var lineAdapter: DashboardLineAdapter
    private lateinit var problemAdapter: ProblemAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeData()
    }

    private fun setupViews() {
        val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"))
        binding.tvDashboardDate.text = dateFormat.format(Date())

        lineAdapter = DashboardLineAdapter { line ->
            val bundle = Bundle().apply {
                putInt("lineId", line.id)
                putString("lineName", line.lineName)
            }
            findNavController().navigate(R.id.action_dashboard_to_machines, bundle)
        }
        binding.rvDashboardLines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDashboardLines.adapter = lineAdapter

        problemAdapter = ProblemAdapter { problem ->
            showUpdateStatusDialog(problem)
        }
        binding.rvDashboardProblems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDashboardProblems.adapter = problemAdapter

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadDashboard()
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.dashboardState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.swipeRefresh.isRefreshing = true
                        }
                        is Resource.Success -> {
                            binding.swipeRefresh.isRefreshing = false
                            val data = resource.data
                            val summary = data.summary
                            val numFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

                            binding.tvKpiTarget.text = numFormat.format(summary.totalTarget)
                            binding.tvKpiActual.text = numFormat.format(summary.todayProductionOk)
                            binding.tvKpiAchievement.text = String.format(Locale.US, "%.1f%%", summary.totalAchievement)

                            // Color for achievement
                            when {
                                summary.totalAchievement >= 100.0 -> {
                                    binding.tvKpiAchievement.setTextColor(
                                        ContextCompat.getColor(requireContext(), R.color.achievement_green)
                                    )
                                }
                                summary.totalAchievement >= 85.0 -> {
                                    binding.tvKpiAchievement.setTextColor(
                                        ContextCompat.getColor(requireContext(), R.color.achievement_yellow)
                                    )
                                }
                                else -> {
                                    binding.tvKpiAchievement.setTextColor(
                                        ContextCompat.getColor(requireContext(), R.color.achievement_red)
                                    )
                                }
                            }

                            binding.tvKpiLines.text = summary.totalLines.toString()
                            binding.tvKpiNormalLines.text = summary.normalLinesCount.toString()
                            binding.tvKpiProblemLines.text = summary.problemLinesCount.toString()
                            binding.tvKpiActiveProblems.text = summary.activeProblemsCount.toString()

                            lineAdapter.submitList(data.lines)
                            problemAdapter.submitList(data.recentProblems)

                            binding.tvEmptyProblems.visibility =
                                if (data.recentProblems.isEmpty()) View.VISIBLE else View.GONE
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
            viewModel.loadDashboard()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
