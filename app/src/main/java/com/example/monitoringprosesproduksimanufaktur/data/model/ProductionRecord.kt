package com.example.monitoringprosesproduksimanufaktur.data.model

import com.google.gson.annotations.SerializedName

data class ProductionRecord(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("line_id") val lineId: Int,
    @SerializedName("machine_id") val machineId: Int?,
    @SerializedName("production_date") val productionDate: String,
    @SerializedName("shift") val shift: Int,
    @SerializedName("production_time") val productionTime: String,
    @SerializedName("production_ok") val productionOk: Int,
    @SerializedName("reject_qty") val rejectQty: Int,
    @SerializedName("operator_name") val operatorName: String,
    @SerializedName("notes") val notes: String?,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("line_name") val lineName: String? = null,
    @SerializedName("line_code") val lineCode: String? = null,
    @SerializedName("machine_name") val machineName: String? = null,
    @SerializedName("machine_code") val machineCode: String? = null
) {
    val totalOutput: Int
        get() = productionOk + rejectQty

    val rejectRate: Double
        get() = if (totalOutput > 0) (rejectQty.toDouble() / totalOutput) * 100 else 0.0
}
