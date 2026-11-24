package com.example.monitoringprosesproduksimanufaktur.ui.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.monitoringprosesproduksimanufaktur.R
import com.example.monitoringprosesproduksimanufaktur.data.model.MachineProblem
import com.example.monitoringprosesproduksimanufaktur.data.remote.ApiClient
import com.example.monitoringprosesproduksimanufaktur.databinding.ItemProblemCardBinding

class ProblemAdapter(
    private val onUpdateStatusClick: (MachineProblem) -> Unit
) : ListAdapter<MachineProblem, ProblemAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProblemCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemProblemCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(problem: MachineProblem) {
            val context = binding.root.context

            binding.tvProblemCode.text = problem.problemCode
            binding.tvProblemLocation.text = "${problem.lineName ?: "Line ${problem.lineId}"} · ${problem.machineName ?: "Machine ${problem.machineId}"}"
            binding.tvProblemCategory.text = problem.problemCategory
            binding.tvProblemImpact.text = problem.impact
            binding.tvProblemDescription.text = problem.description
            binding.tvProblemReporter.text = "Pelapor: ${problem.reportedBy}"
            binding.tvProblemTime.text = problem.reportedAt
            binding.tvProblemStatus.text = problem.problemStatus

            // Problem Status Badge styling
            when (problem.problemStatus) {
                "OPEN" -> {
                    binding.tvProblemStatus.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_stop_bg)
                    )
                    binding.tvProblemStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_stop)
                    )
                }
                "IN PROGRESS" -> {
                    binding.tvProblemStatus.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_problem_bg)
                    )
                    binding.tvProblemStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_problem)
                    )
                }
                "RESOLVED" -> {
                    binding.tvProblemStatus.backgroundTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, R.color.status_running_bg)
                    )
                    binding.tvProblemStatus.setTextColor(
                        ContextCompat.getColor(context, R.color.status_running)
                    )
                }
            }

            // Photo Preview
            if (!problem.photoUrl.isNullOrEmpty()) {
                binding.ivProblemPhoto.visibility = View.VISIBLE
                val baseUrl = ApiClient.getBaseUrl(context).removeSuffix("api/")
                val fullImageUrl = if (problem.photoUrl.startsWith("http")) {
                    problem.photoUrl
                } else {
                    baseUrl + problem.photoUrl.removePrefix("/")
                }

                Glide.with(context)
                    .load(fullImageUrl)
                    .placeholder(R.drawable.ic_camera)
                    .error(R.drawable.ic_problem)
                    .into(binding.ivProblemPhoto)
            } else {
                binding.ivProblemPhoto.visibility = View.GONE
            }

            binding.btnUpdateStatus.setOnClickListener { onUpdateStatusClick(problem) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<MachineProblem>() {
        override fun areItemsTheSame(oldItem: MachineProblem, newItem: MachineProblem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MachineProblem, newItem: MachineProblem) = oldItem == newItem
    }
}
