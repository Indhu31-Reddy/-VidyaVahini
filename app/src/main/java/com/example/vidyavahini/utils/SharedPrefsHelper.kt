package com.example.vidyavahini.utils

import android.content.Context

object SharedPrefsHelper {
    private const val PREFS_NAME = "vidya_vahini_prefs"
    private const val KEY_ROUTE_ID = "selected_route_id"
    private const val KEY_ROUTE_NAME = "selected_route_name"
    private const val KEY_PARENT_CONTACT = "parent_contact"
    private const val KEY_USER_STOP = "user_stop"
    private const val KEY_DARK_MODE = "dark_mode"

    fun saveSelectedRoute(context: Context, routeId: String, routeName: String = "") {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_ROUTE_ID, routeId)
            .putString(KEY_ROUTE_NAME, routeName)
            .apply()
    }

    fun getSelectedRouteId(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ROUTE_ID, null)
    }

    fun getSelectedRouteName(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ROUTE_NAME, "Your Route") ?: "Your Route"
    }

    fun saveParentContact(context: Context, number: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_PARENT_CONTACT, number)
            .apply()
    }

    fun getParentContact(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PARENT_CONTACT, "") ?: ""
    }

    fun saveUserStop(context: Context, stop: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_USER_STOP, stop)
            .apply()
    }

    fun getUserStop(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_USER_STOP, "") ?: ""
    }

    fun clearRoute(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .remove(KEY_ROUTE_ID)
            .remove(KEY_ROUTE_NAME)
            .apply()
    }
}
