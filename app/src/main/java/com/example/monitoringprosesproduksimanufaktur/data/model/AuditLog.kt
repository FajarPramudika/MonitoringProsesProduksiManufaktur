package com.example.monitoringprosesproduksimanufaktur.data.model

import com.google.gson.annotations.SerializedName

data class AuditLogsPage(
    @SerializedName("items") val items: List<AuditLog> = emptyList(),
    @SerializedName("total") val total: Int = 0,
    @SerializedName("limit") val limit: Int = 0,
    @SerializedName("offset") val offset: Int = 0
)

data class AuditLog(
    @SerializedName("id") val id: Int,
    @SerializedName("request_id") val requestId: String,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("username") val username: String? = null,
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("method") val method: String,
    @SerializedName("path") val path: String,
    @SerializedName("query_json") val queryJson: String? = null,
    @SerializedName("request_body") val requestBody: String? = null,
    @SerializedName("response_status") val responseStatus: Int,
    @SerializedName("response_body") val responseBody: String? = null,
    @SerializedName("duration_ms") val durationMs: Int = 0,
    @SerializedName("client_ip") val clientIp: String? = null,
    @SerializedName("created_at") val createdAt: String
)
