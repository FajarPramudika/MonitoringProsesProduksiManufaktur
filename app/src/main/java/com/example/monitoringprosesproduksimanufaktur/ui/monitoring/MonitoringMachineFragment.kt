package com.example.monitoringprosesproduksimanufaktur.ui.monitoring

import android.app.AlertDialog
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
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
import com.example.monitoringprosesproduksimanufaktur.data.model.Machine
import com.example.monitoringprosesproduksimanufaktur.data.model.Resource
import com.example.monitoringprosesproduksimanufaktur.databinding.FragmentMonitoringMachinesBinding
import com.example.monitoringprosesproduksimanufaktur.ui.adapter.MachineAdapter
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.MonitoringViewModel
import com.example.monitoringprosesproduksimanufaktur.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class MonitoringMachineFragment : Fragment() {

    private var _binding: FragmentMonitoringMachinesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MonitoringViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    private var lineId: Int = 1
    private var lineName: String = "Line 01"
    private lateinit var adapter: MachineAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            lineId = it.getInt("lineId", 1)
            lineName = it.getString("lineName", "Line 01")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMonitoringMachinesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        observeData()
        viewModel.loadLineMachines(lineId)
    }

    private fun setupViews() {
        binding.tvDetailLineTitle.text = "Monitoring $lineName"
        binding.tvDetailLineSubtitle.text = "10 Mesin Produksi pada $lineName"

        binding.btnBackToLines.setOnClickListener {
            findNavController().navigateUp()
        }

        adapter = MachineAdapter(
            onMachineClick = { machine ->
                showMachineDetailDialog(machine)
            },
            onReportProblemClick = { machine ->
                navigateToReportProblem(machine.lineId, machine.id)
            }
        )
        binding.rvMonitoringMachines.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMonitoringMachines.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadLineMachines(lineId)
        }
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.lineMachinesState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.swipeRefresh.isRefreshing = true
                        }
                        is Resource.Success -> {
                            binding.swipeRefresh.isRefreshing = false
                            val data = resource.data
                            val summary = data.summary

                            binding.tvCountRunning.text = "Running: ${summary.running}"
                            binding.tvCountStop.text = "Stop: ${summary.stop}"
                            binding.tvCountProblem.text = "Problem: ${summary.problem}"
                            binding.tvCountMaintenance.text = "Maint: ${summary.maintenance}"

                            adapter.submitList(data.machines)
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

    private fun showMachineDetailDialog(machine: Machine) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_machine_detail, null)

        val tvTitle = dialogView.findViewById<TextView>(R.id.dialog_machine_title)
        val tvSubtitle = dialogView.findViewById<TextView>(R.id.dialog_machine_subtitle)
        val tvStatus = dialogView.findViewById<TextView>(R.id.dialog_machine_status)
        val tvOk = dialogView.findViewById<TextView>(R.id.dialog_machine_ok)
        val tvReject = dialogView.findViewById<TextView>(R.id.dialog_machine_reject)
        val cardProblem = dialogView.findViewById<View>(R.id.dialog_problem_card)
        val tvProblemDesc = dialogView.findViewById<TextView>(R.id.dialog_problem_desc)

        val numFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
        tvTitle.text = "Detail ${machine.machineName}"
        tvSubtitle.text = "$lineName · ${machine.machineCode}"
        tvStatus.text = machine.status
        tvOk.text = "${numFormat.format(machine.todayProduction)} pcs"
        tvReject.text = "${numFormat.format(machine.todayReject)} pcs"

        val context = requireContext()
        when (machine.status) {
            "RUNNING" -> {
                tvStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_running_bg))
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_running))
            }
            "STOP" -> {
                tvStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_stop_bg))
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_stop))
            }
            "PROBLEM" -> {
                tvStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_problem_bg))
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_problem))
            }
            "MAINTENANCE" -> {
                tvStatus.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.status_maintenance_bg))
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_maintenance))
            }
        }

        if (machine.activeProblem != null) {
            cardProblem.visibility = View.VISIBLE
            tvProblemDesc.text = "${machine.activeProblem.problemCategory}: ${machine.activeProblem.description} (${machine.activeProblem.impact})"
        } else {
            cardProblem.visibility = View.GONE
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<View>(R.id.dialog_btn_close).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<View>(R.id.dialog_btn_report).setOnClickListener {
            dialog.dismiss()
            navigateToReportProblem(machine.lineId, machine.id)
        }

        dialog.show()
    }

    private fun navigateToReportProblem(lineId: Int, machineId: Int) {
        val bundle = Bundle().apply {
            putInt("prefillLineId", lineId)
            putInt("prefillMachineId", machineId)
        }
        findNavController().navigate(R.id.navigation_input_problem, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
