package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.ContextCompat
import com.example.R

object LogoHelper {
    /**
     * Obtains a crisp brand bitmap for PDF rendering or UI display.
     * Safely decodes PNG/JPEG or renders vector drawable into Bitmap.
     */
    fun getBrandLogoBitmap(
        context: Context,
        resId: Int = R.drawable.logo_idola_baru,
        targetWidth: Int = 240,
        targetHeight: Int = 120
    ): Bitmap {
        try {
            val decoded = BitmapFactory.decodeResource(context.resources, resId)
            if (decoded != null) return decoded
        } catch (_: Exception) {}

        try {
            val drawable = ContextCompat.getDrawable(context, resId)
            if (drawable != null) {
                val w = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else targetWidth
                val h = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else targetHeight
                val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                return bitmap
            }
        } catch (_: Exception) {}

        // Fallback: Programmatic high-res Inventory Hub emblem
        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgPaint = Paint().apply {
            color = Color.rgb(27, 94, 32) // Forest green #1B5E20
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val borderPaint = Paint().apply {
            color = Color.rgb(255, 213, 79) // Gold accent
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }
        val rect = RectF(4f, 4f, targetWidth - 4f, targetHeight - 4f)
        val radius = 12f
        canvas.drawRoundRect(rect, radius, radius, bgPaint)
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = targetHeight * 0.32f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val textY = (targetHeight / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText("INVENTORY HUB", targetWidth / 2f, textY, textPaint)
        return bitmap
    }
}
