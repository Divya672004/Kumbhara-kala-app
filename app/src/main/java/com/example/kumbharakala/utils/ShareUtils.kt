package com.example.kumbharakala.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ShareUtils {
    /**
     * Shares the generated story card Bitmap to WhatsApp.
     */
    fun shareToWhatsApp(context: Context, bitmap: Bitmap) {
        try {
            // 1. Save bitmap to cache directory
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs() // create the directory if it doesn't exist
            val file = File(cachePath, "story_card.png")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            // 2. Get URI using FileProvider
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            // 3. Create Share Intent
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Check out the health benefits of this traditional clay craft! \nSupport local artisans. #KumbaraKala #StatePride")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            // 4. Show the Android Share Sheet (works on Emulators too!)
            val chooser = Intent.createChooser(intent, "Share Story Card")
            context.startActivity(chooser)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "No apps installed to share! (Emulators usually don't have WhatsApp or share apps).", Toast.LENGTH_LONG).show()
        }
    }
}
