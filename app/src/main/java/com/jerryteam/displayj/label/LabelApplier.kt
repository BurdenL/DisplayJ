package com.jerryteam.displayj.label

import android.content.Context

/**
 * Single entry point that turns label text into the wallpaper + notification
 * pair, shared by the UI (manual apply) and the boot receiver (auto-restore).
 */
object LabelApplier {

    /** @return true if the notification was shown (false if permission is missing). */
    fun apply(context: Context, text: String, persist: Boolean = true): Boolean {
        val bitmap = LabelImageGenerator.generate(context, text)
        WallpaperApplier.apply(context, bitmap)
        if (persist) {
            LabelStore.save(context, text)
        }
        return LabelNotifier.notify(context, text)
    }
}
