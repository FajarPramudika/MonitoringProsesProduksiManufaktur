package com.example.monitoringprosesproduksimanufaktur.data.model

import com.google.gson.annotations.SerializedName

data class AuthUser(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String,
    @SerializedName("display_name") val displayName: String,
    @SerializedName("role") val role: String
)

data class LoginPayload(
    @SerializedName("token") val token: String? = null,
    @SerializedName("user") val user: AuthUser? = null,
    // Accept the flat response shape used by earlier backend builds as well.
    @SerializedName("id") val id: Int? = null,
    @SerializedName("username") val username: String? = null,
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("role") val role: String? = null
) {
    fun resolvedUser(): AuthUser? {
        val profile = user ?: run {
            val userId = id ?: return null
            val userName = username ?: return null
            val name = displayName ?: return null
            val userRole = role ?: return null
            AuthUser(userId, userName, name, userRole)
        }
        return profile.takeIf {
            it.id > 0 && it.username.isNotBlank() && it.displayName.isNotBlank() && it.role.isNotBlank()
        }
    }
}

data class UserAccount(
    @SerializedName("id") val id: Int,
    @SerializedName("username") val username: String,
    @SerializedName("display_name") val displayName: String,
    @SerializedName("role") val role: String,
    @SerializedName("is_active") val isActive: Int = 1
)
