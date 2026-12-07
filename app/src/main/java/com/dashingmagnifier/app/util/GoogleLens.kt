package com.dashingmagnifier.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Hands a snapshot to Google Lens, where the person can select and copy its text, translate
 * it or hear it read aloud.
 *
 * Android gives apps no text recognition of its own. Lens is the system's, and it ships inside
 * the Google app, which takes images over ACTION_SEND. Without the Google app the share sheet
 * opens instead, and the person picks where the image goes.
 *
 * The image goes through the app's cache and a FileProvider, so it stays out of the gallery
 * (Share saves to the gallery first). The app itself never touches the network: Lens does.
 */
object GoogleLens {

    private const val GOOGLE_APP = "com.google.android.googlequicksearchbox"
    private const val CACHE_DIR = "lens"

    suspend fun open(context: Context, bitmap: Bitmap) {
        val uri = withContext(Dispatchers.IO) { writeToCache(context, bitmap) }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent(send).setPackage(GOOGLE_APP))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(Intent.createChooser(send, "Find text"))
        }
    }

    private fun writeToCache(context: Context, bitmap: Bitmap): Uri {
        val dir = File(context.cacheDir, CACHE_DIR).apply { mkdirs() }
        // Keep only the image handed over last.
        dir.listFiles()?.forEach { it.delete() }
        val file = File(dir, "snapshot_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
