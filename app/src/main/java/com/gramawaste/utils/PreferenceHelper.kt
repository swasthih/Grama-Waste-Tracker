package com.gramawaste.utils

import android.content.Context
import android.content.SharedPreferences

object PreferenceHelper {
    private const val PREF_NAME = "grama_prefs"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_WARD = "ward_number"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveLanguage(context: Context, lang: String) =
        prefs(context).edit().putString(KEY_LANGUAGE, lang).apply()

    fun getLanguage(context: Context): String =
        prefs(context).getString(KEY_LANGUAGE, "") ?: ""

    fun saveWard(context: Context, ward: Int) =
        prefs(context).edit().putInt(KEY_WARD, ward).apply()

    fun getWard(context: Context): Int =
        prefs(context).getInt(KEY_WARD, 1)
}
