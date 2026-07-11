package com.jerryteam.displayj.label

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect

/**
 * Applies a generated label bitmap as the device wallpaper.
 */
object WallpaperApplier {

    fun apply(context: Context, bitmap: Bitmap) {
        // The bitmap is already sized to the exact screen dimensions, so the
        // visible crop hint is the whole image: this stops the system from
        // additionally scaling/cropping it to "fill" a different aspect ratio.
        val fullBitmapCrop = Rect(0, 0, bitmap.width, bitmap.height)
        WallpaperManager.getInstance(context).setBitmap(bitmap, fullBitmapCrop, true)
    }
}
