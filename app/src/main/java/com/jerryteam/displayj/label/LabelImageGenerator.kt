package com.jerryteam.displayj.label

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.DisplayMetrics
import android.view.WindowManager

/**
 * Renders a label's text centered on a solid-color bitmap sized to the
 * device's wallpaper dimensions, auto-wrapping and auto-shrinking the font
 * so arbitrary-length text always fits on screen.
 */
object LabelImageGenerator {

    private const val BACKGROUND_COLOR = "#1A1A1A"
    private const val MAX_TEXT_SIZE_RATIO = 1f / 8f
    private const val MIN_TEXT_SIZE_RATIO = 1f / 40f
    private const val HORIZONTAL_PADDING_RATIO = 0.08f
    private const val MAX_CONTENT_HEIGHT_RATIO = 0.7f
    private const val TEXT_SIZE_STEP_RATIO = 0.92f

    fun generate(context: Context, text: String): Bitmap {
        val (width, height) = screenSize(context)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor(BACKGROUND_COLOR))

        val horizontalPadding = width * HORIZONTAL_PADDING_RATIO
        val layoutWidth = (width - horizontalPadding * 2).toInt().coerceAtLeast(1)

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.DEFAULT_BOLD
        }

        val maxTextSize = width * MAX_TEXT_SIZE_RATIO
        val minTextSize = width * MIN_TEXT_SIZE_RATIO
        val maxContentHeight = height * MAX_CONTENT_HEIGHT_RATIO

        var textSize = maxTextSize
        var layout = buildStaticLayout(text, textPaint, layoutWidth, textSize)
        while (layout.height > maxContentHeight && textSize > minTextSize) {
            textSize = (textSize * TEXT_SIZE_STEP_RATIO).coerceAtLeast(minTextSize)
            layout = buildStaticLayout(text, textPaint, layoutWidth, textSize)
        }

        canvas.save()
        canvas.translate(horizontalPadding, (height - layout.height) / 2f)
        layout.draw(canvas)
        canvas.restore()

        return bitmap
    }

    private fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        textSize: Float
    ): StaticLayout {
        paint.textSize = textSize
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, 1.1f)
            .build()
    }

    /**
     * Returns the real physical screen size, in pixels.
     *
     * Deliberately NOT [WallpaperManager.getDesiredMinimumWidth]/[WallpaperManager.getDesiredMinimumHeight]:
     * launchers report those as wider than the display (to support panning
     * across multiple home screen pages), which is why a bitmap sized to
     * them scrolls sideways as the user swipes and never shows fully on one
     * page. Sizing to the actual display makes width == one screen's worth,
     * so there is nothing left to pan.
     */
    private fun screenSize(context: Context): Pair<Int, Int> {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            return bounds.width() to bounds.height()
        }
        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(displayMetrics)
        return displayMetrics.widthPixels to displayMetrics.heightPixels
    }
}
