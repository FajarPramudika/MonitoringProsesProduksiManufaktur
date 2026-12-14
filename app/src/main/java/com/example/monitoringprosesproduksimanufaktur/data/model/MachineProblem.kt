package com.example.monitoringprosesproduksimanufaktur.data.model

import com.google.gson.annotations.SerializedName

data class MachineProblem(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("problem_code") val problemCode: String = "",
    @SerializedName("line_id") val lineId: Int,
    @SerializedName("machine_id") val machineId: Int,
    @SerializedName("problem_category") val problemCategory: String, // Electrical, Mechanical, Sensor, Quality, Other
    @SerializedName("description") val description: String,
    @SerializedName("impact") val impact: String, // Stop Produksi, Reduced Speed, Minor
    @SerializedName("reported_by") val reportedBy: String,
    @SerializedName("photo_url") val photoUrl: String? = null,
    @SerializedName("problem_status") val problemStatus: String = "OPEN", // OPEN, IN PROGRESS, RESOLVED
    @SerializedName("reported_at") val reportedAt: String,
    @SerializedName("resolved_at") val resolvedAt: String? = null,
    @SerializedName("updated_by") val updatedBy: String? = null,
    @SerializedName("resolved_by") val resolvedBy: String? = null,
    @SerializedName("approved_by") val approvedBy: String? = null,
    @SerializedName("approved_at") val approvedAt: String? = null,
    @SerializedName("approval_note") val approvalNote: String? = null,
    @SerializedName("reported_by_user_id") val reportedByUserId: Int? = null,
    @SerializedName("resolved_by_user_id") val resolvedByUserId: Int? = null,
    @SerializedName("approved_by_user_id") val approvedByUserId: Int? = null,
    @SerializedName("line_name") val lineName: String? = null,
    @SerializedName("line_code") val lineCode: String? = null,
    @SerializedName("machine_name") val machineName: String? = null,
    @SerializedName("machine_code") val machineCode: String? = null
)
