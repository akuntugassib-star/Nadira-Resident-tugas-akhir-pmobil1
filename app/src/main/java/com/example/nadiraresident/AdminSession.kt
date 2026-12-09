package com.example.nadiraresident

import android.content.Context

/**
 * Menyimpan sesi admin (password & status login) di SharedPreferences.
 * Password default awal: "admin123" (sesuai LoginActivity).
 */
object AdminSession {

    private const val PREF_NAME = "nadira_admin"
    private const val KEY_PASSWORD = "admin_password"
    private const val KEY_LOGGED_IN = "is_logged_in"
    private const val DEFAULT_PASSWORD = "admin123"

    private fun pref(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getPassword(context: Context): String =
        pref(context).getString(KEY_PASSWORD, DEFAULT_PASSWORD) ?: DEFAULT_PASSWORD

    fun setPassword(context: Context, newPassword: String) {
        pref(context).edit().putString(KEY_PASSWORD, newPassword).apply()
    }

    fun setLoggedIn(context: Context, loggedIn: Boolean) {
        pref(context).edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply()
    }

    fun isLoggedIn(context: Context): Boolean =
        pref(context).getBoolean(KEY_LOGGED_IN, false)

    fun logout(context: Context) {
        pref(context).edit().putBoolean(KEY_LOGGED_IN, false).apply()
    }
}