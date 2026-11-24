package com.example.monitoringprosesproduksimanufaktur.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.databinding.ItemLineCardBinding
import java.text.NumberFormat
import java.util.Locale

class LineCardAdapter(
    private val onLineClick: (Line) -> Unit
) : ListAdapter<Line, LineCardAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLineCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemLineCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(line: Line) {
            val numFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
            val context = binding.root.context

            binding.tvLineTitle.text = line.lineName
            binding.tvLineTarget.text = numFormat.format(line.dailyTarget)
            binding.tvLineActual.text = numFormat.format(line.actual)
            binding.tvLineGap.text = "${if (line.gap > 0) "+" else ""}${numFormat.format(line.gap)}"
            binding.tvLineAchievement.text = String.format(Locale.US, "%.1f%%", line.achievement)
            binding.tvLineStatusBadge.text = line.status

            // Status badge styling
            when (line.status) {
                "ACHIEVED" -> {
                    binding.tvLineStatusBadge.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_running_bg)
                    )
                    binding.tvLineStatusBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.status_running)
                    )
                    binding.tvLineAchievement.setTextColor(
                        ContextCompat.getColor(context, R.color.achievement_green)
                    )
                }
                "BEHIND TARGET" -> {
                    binding.tvLineStatusBadge.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_stop_bg)
                    )
                    binding.tvLineStatusBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.status_stop)
                    )
                    binding.tvLineAchievement.setTextColor(
                        ContextCompat.getColor(context, R.color.achievement_red)
                    )
                }
                else -> {
                    binding.tvLineStatusBadge.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_problem_bg)
                    )
                    binding.tvLineStatusBadge.setTextColor(
                        ContextCompat.getColor(context, R.color.status_problem)
                    )
                    binding.tvLineAchievement.setTextColor(
                        ContextCompat.getColor(context, R.color.achievement_yellow)
                    )
                }
            }

            // Gap color
            binding.tvLineGap.setTextColor(
                if (line.gap >= 0) ContextCompat.getColor(context, R.color.status_running)
                else ContextCompat.getColor(context, R.color.status_stop)
            )

            // Problem machine info
            if (line.problemMachinesCount > 0) {
                binding.tvLineMachineInfo.text = "${line.totalMachines} Mesin (${line.problemMachinesCount} Bermasalah)"
                binding.tvLineMachineInfo.setTextColor(ContextCompat.getColor(context, R.color.status_stop))
            } else {
                binding.tvLineMachineInfo.text = "${line.totalMachines} Mesin (Semua Normal)"
                binding.tvLineMachineInfo.setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            }

            binding.root.setOnClickListener { onLineClick(line) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Line>() {
        override fun areItemsTheSame(oldItem: Line, newItem: Line) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Line, newItem: Line) = oldItem == newItem
    }
}
