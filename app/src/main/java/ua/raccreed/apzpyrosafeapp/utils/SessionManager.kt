package ua.raccreed.apzpyrosafeapp.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("PyroSafeSession", Context.MODE_PRIVATE)

    companion object {
        const val KEY_USER_ID    = "user_id"
        const val KEY_USERNAME   = "username"
        const val KEY_EMAIL      = "email"
        const val KEY_USER_ROLE  = "user_role"
        const val KEY_IS_LOGGED  = "is_logged_in"
    }

    fun saveUser(id: Int, username: String, email: String, userRole: Boolean) {
        prefs.edit()
            .putInt(KEY_USER_ID, id)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email)
            .putBoolean(KEY_USER_ROLE, userRole)
            .putBoolean(KEY_IS_LOGGED, true)
            .apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED, false)

    fun getUserId(): Int       = prefs.getInt(KEY_USER_ID, -1)
    fun getUsername(): String  = prefs.getString(KEY_USERNAME, "") ?: ""
    fun getEmail(): String     = prefs.getString(KEY_EMAIL, "") ?: ""
    fun isAdmin(): Boolean     = prefs.getBoolean(KEY_USER_ROLE, false)

    fun logout() {
        prefs.edit().clear().apply()
    }
}