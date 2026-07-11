package com.jerryteam.displayj.label

import android.content.Context

/**
 * Persists the last-applied label text so it can be restored after reboot.
 */
object LabelStore {

    private const val PREFS_NAME = "device_label_prefs"
    private const val KEY_LABEL_TEXT = "label_text"

    fun save(context: Context, text: String) {
        prefs(context).edit().putString(KEY_LABEL_TEXT, text).apply()
    }

    fun load(context: Context): String? {
        return prefs(context).getString(KEY_LABEL_TEXT, null)
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
