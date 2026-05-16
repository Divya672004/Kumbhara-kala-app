package com.example.kumbharakala.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface

object ImageGenerator {

    /**
     * Uses Android's Canvas to overlay text on product images to create a "Story Card".
     */
    fun generateStoryCard(
        sourceBitmap: Bitmap,
        productName: String,
        benefit: String,
        artisanName: String,
        artisanPhone: String
    ): Bitmap {
        // Create a mutable copy of the original image
        val resultBitmap = sourceBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(resultBitmap)

        // Draw a dark semi-transparent overlay so the white text is readable
        val overlayPaint = Paint().apply {
            color = Color.parseColor("#77000000") // 45% Black
        }
        canvas.drawRect(0f, 0f, resultBitmap.width.toFloat(), resultBitmap.height.toFloat(), overlayPaint)

        // Setup Paint for Title
        val titlePaint = Paint().apply {
            color = Color.parseColor("#FFF3E0") // Cream white
            textSize = 80f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setShadowLayer(10f, 5f, 5f, Color.BLACK)
            isAntiAlias = true
        }

        // Setup Paint for Health Benefits
        val benefitPaint = Paint().apply {
            color = Color.WHITE
            textSize = 50f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            setShadowLayer(8f, 3f, 3f, Color.BLACK)
            isAntiAlias = true
        }

        // Setup Paint for Artisan Details
        val artisanPaint = Paint().apply {
            color = Color.parseColor("#FFCA28") // Amber/Gold
            textSize = 45f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            setShadowLayer(8f, 3f, 3f, Color.BLACK)
            isAntiAlias = true
        }

        // 1. Draw Product Title at the top
        canvas.drawText(productName, 50f, 120f, titlePaint)

        // 2. Draw Health Benefit with text wrapping
        val textPaint = android.text.TextPaint(benefitPaint)
        val staticLayout = android.text.StaticLayout.Builder.obtain(benefit, 0, benefit.length, textPaint, resultBitmap.width - 100)
            .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
            .build()
            
        canvas.save()
        canvas.translate(50f, 160f)
        staticLayout.draw(canvas)
        canvas.restore()

        // 3. Draw Artisan Bio at the bottom
        val bottomY = resultBitmap.height.toFloat()
        canvas.drawText("Crafted by: $artisanName", 50f, bottomY - 120f, artisanPaint)
        canvas.drawText("Contact: $artisanPhone", 50f, bottomY - 50f, artisanPaint)

        return resultBitmap
    }
}
