package com.example.monitoringprosesproduksimanufaktur.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.Machine
import com.example.monitoringprosesproduksimanufaktur.databinding.ItemMachineCardBinding
import java.text.NumberFormat
import java.util.Locale

class MachineAdapter(
    private val onMachineClick: (Machine) -> Unit,
    private val onReportProblemClick: (Machine) -> Unit
) : ListAdapter<Machine, MachineAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMachineCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemMachineCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(machine: Machine) {
            val context = binding.root.context
            val numFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

            binding.tvMachineName.text = machine.machineName
            binding.tvMachineCode.text = machine.machineCode
            binding.tvMachineStatus.text = machine.status
            binding.tvMachineProduction.text = "Produksi Hari Ini: ${numFormat.format(machine.todayProduction)} pcs (Reject: ${machine.todayReject})"

            // Machine Status Badge styling
            when (machine.status) {
                "RUNNING" -> {
                    binding.tvMachineStatus.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_running_bg)
                    )
                    binding.tvMachineStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_running)
                    )
                }
                "STOP" -> {
                    binding.tvMachineStatus.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_stop_bg)
                    )
                    binding.tvMachineStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_stop)
                    )
                }
                "PROBLEM" -> {
                    binding.tvMachineStatus.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_problem_bg)
                    )
                    binding.tvMachineStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_problem)
                    )
                }
                "MAINTENANCE" -> {
                    binding.tvMachineStatus.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_maintenance_bg)
                    )
                    binding.tvMachineStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_maintenance)
                    )
                }
            }

            // Active Problem note if present
            if (machine.activeProblem != null) {
                binding.tvMachineProblemNote.visibility = View.VISIBLE
                binding.tvMachineProblemNote.text = "Problem: ${machine.activeProblem.description} (${machine.activeProblem.problemStatus})"
            } else {
                binding.tvMachineProblemNote.visibility = View.GONE
            }

            binding.root.setOnClickListener { onMachineClick(machine) }
            binding.btnQuickReportProblem.setOnClickListener { onReportProblemClick(machine) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Machine>() {
        override fun areItemsTheSame(oldItem: Machine, newItem: Machine) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Machine, newItem: Machine) = oldItem == newItem
    }
}
