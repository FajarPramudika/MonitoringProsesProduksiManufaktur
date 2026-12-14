package com.example.monitoringprosesproduksimanufaktur.data.remote

import android.content.Context
import com.example.monitoringprosesproduksimanufaktur.data.model.AuthUser

object SessionManager {
    private const val PREFS = "mes_auth_session"
    private const val TOKEN = "token"
    private const val USER_ID = "user_id"
    private const val USERNAME = "username"
    private const val DISPLAY_NAME = "display_name"
    private const val ROLE = "role"
    @Volatile private var prefs: android.content.SharedPreferences? = null

    fun init(context: Context) { prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val token: String? get() = prefs?.getString(TOKEN, null)
    fun save(token: String, user: AuthUser) {
        prefs?.edit()?.putString(TOKEN, token)?.putInt(USER_ID, user.id)
            ?.putString(USERNAME, user.username)?.putString(DISPLAY_NAME, user.displayName)
            ?.putString(ROLE, user.role)?.apply()
    }
    fun user(): AuthUser? {
        val values = prefs ?: return null
        val id = values.getInt(USER_ID, 0)
        val username = values.getString(USERNAME, null) ?: return null
        val displayName = values.getString(DISPLAY_NAME, null) ?: return null
        val role = values.getString(ROLE, null) ?: return null
        return if (id > 0 && token != null) AuthUser(id, username, displayName, role) else null
    }
    fun clear() { prefs?.edit()?.clear()?.apply() }
}
