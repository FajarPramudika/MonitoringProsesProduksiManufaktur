package com.example.monitoringprosesproduksimanufaktur.ui.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.Line
import com.example.monitoringprosesproduksimanufaktur.databinding.ItemDashboardLineBinding
import java.text.NumberFormat
import java.util.Locale

class DashboardLineAdapter(
    private val onLineClick: (Line) -> Unit
) : ListAdapter<Line, DashboardLineAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemDashboardLineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemDashboardLineBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(line: Line) {
            val numFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
            binding.tvItemLineName.text = line.lineName
            binding.tvItemLineTarget.text = "Tgt: ${numFormat.format(line.dailyTarget)}"
            binding.tvItemLineActual.text = numFormat.format(line.actual)
            binding.tvItemLineGap.text = "Gap: ${if (line.gap > 0) "+" else ""}${numFormat.format(line.gap)}"
            binding.tvItemLineAchieve.text = String.format(Locale.US, "%.1f%%", line.achievement)
            binding.tvItemLineStatus.text = line.status

            // Status Color
            val context = binding.root.context
            when (line.status) {
                "ACHIEVED" -> {
                    binding.tvItemLineAchieve.setTextColor(ContextCompat.getColor(context, R.color.achievement_green))
                    binding.tvItemLineStatus.setTextColor(ContextCompat.getColor(context, R.color.achievement_green))
                }
                "BEHIND TARGET" -> {
                    binding.tvItemLineAchieve.setTextColor(ContextCompat.getColor(context, R.color.achievement_red))
                    binding.tvItemLineStatus.setTextColor(ContextCompat.getColor(context, R.color.achievement_red))
                }
                else -> {
                    binding.tvItemLineAchieve.setTextColor(ContextCompat.getColor(context, R.color.achievement_yellow))
                    binding.tvItemLineStatus.setTextColor(ContextCompat.getColor(context, R.color.status_problem))
                }
            }

            // Problem Badge
            if (line.activeProblems > 0) {
                binding.tvItemLineProblemBadge.text = "${line.activeProblems} Problem"
                binding.tvItemLineProblemBadge.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.status_stop_bg)
                )
                binding.tvItemLineProblemBadge.setTextColor(
                    ContextCompat.getColor(context, R.color.status_stop)
                )
            } else {
                binding.tvItemLineProblemBadge.text = "Normal"
                binding.tvItemLineProblemBadge.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.status_running_bg)
                )
                binding.tvItemLineProblemBadge.setTextColor(
                    ContextCompat.getColor(context, R.color.status_running)
                )
            }

            binding.root.setOnClickListener { onLineClick(line) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Line>() {
        override fun areItemsTheSame(oldItem: Line, newItem: Line) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Line, newItem: Line) = oldItem == newItem
    }
}
