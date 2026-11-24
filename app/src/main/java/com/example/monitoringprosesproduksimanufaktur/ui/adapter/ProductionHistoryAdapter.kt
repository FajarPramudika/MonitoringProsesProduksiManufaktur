package com.example.monitoringprosesproduksimanufaktur.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monitoringprosesproduksimanufaktur.data.model.ProductionRecord
import com.example.monitoringprosesproduksimanufaktur.databinding.ItemProductionHistoryBinding
import java.text.NumberFormat
import java.util.Locale

class ProductionHistoryAdapter :
    ListAdapter<ProductionRecord, ProductionHistoryAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductionHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemProductionHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(record: ProductionRecord) {
            val numFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

            val machineText = if (!record.machineName.isNullOrEmpty()) {
                record.machineName
            } else if (record.machineId != null && record.machineId > 0) {
                "Machine ${record.machineId}"
            } else {
                "All Line"
            }

            val lineText = record.lineName ?: "Line ${record.lineId}"
            binding.tvHistLineMachine.text = "$lineText · $machineText"
            binding.tvHistShift.text = "Shift ${record.shift}"

            binding.tvHistOk.text = numFormat.format(record.productionOk)
            binding.tvHistReject.text = numFormat.format(record.rejectQty)
            binding.tvHistTotal.text = numFormat.format(record.totalOutput)
            binding.tvHistRejectRate.text = String.format(Locale.US, "%.2f%%", record.rejectRate)

            binding.tvHistOperator.text = "Operator: ${record.operatorName}"
            binding.tvHistTime.text = "${record.productionDate} ${record.productionTime}"
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<ProductionRecord>() {
        override fun areItemsTheSame(oldItem: ProductionRecord, newItem: ProductionRecord) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ProductionRecord, newItem: ProductionRecord) = oldItem == newItem
    }
}
