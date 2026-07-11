package com.jerryteam.displayj.label

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Restores the wallpaper and notification after a reboot using the last
 * label text saved by [LabelStore].
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val text = LabelStore.load(context)?.takeIf { it.isNotBlank() } ?: return
        LabelApplier.apply(context, text, persist = false)
    }
}
