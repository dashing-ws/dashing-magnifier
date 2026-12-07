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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Sends a snapshot out of the app: to the share sheet (Share) or to Google Lens (Text).
 *
 * The image goes through the app's private cache and a FileProvider, so sending it leaves
 * nothing in the gallery. Save is the one way to put a snapshot there (MediaStoreHelper).
 */
object SnapshotSharing {

    private const val GOOGLE_APP = "com.google.android.googlequicksearchbox"
    private const val CACHE_DIR = "shared"

    // The app that receives a snapshot may read it later, for example an upload that waits
    // for the network. Files stay this long before the next send cleans them up.
    private val KEEP_FOR_MS = TimeUnit.HOURS.toMillis(1)

    suspend fun share(context: Context, bitmap: Bitmap) {
        val send = sendIntent(context, bitmap)
        context.startActivity(Intent.createChooser(send, "Share snapshot"))
    }

    /**
     * Opens the snapshot in Google Lens, where the person can select and copy its text,
     * translate it or hear it read aloud.
     *
     * Android gives apps no text recognition of its own. Lens is the system's, and it ships
     * inside the Google app, which takes images over ACTION_SEND. Without the Google app the
     * share sheet opens instead, and the person picks where the image goes. The app itself
     * never touches the network: Lens does.
     */
    suspend fun openInGoogleLens(context: Context, bitmap: Bitmap) {
        val send = sendIntent(context, bitmap)
        try {
            context.startActivity(Intent(send).setPackage(GOOGLE_APP))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(Intent.createChooser(send, "Find text"))
        }
    }

    private suspend fun sendIntent(context: Context, bitmap: Bitmap): Intent {
        val uri = withContext(Dispatchers.IO) { writeToCache(context, bitmap) }
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun writeToCache(context: Context, bitmap: Bitmap): Uri {
        val dir = File(context.cacheDir, CACHE_DIR).apply { mkdirs() }
        val now = System.currentTimeMillis()
        dir.listFiles()?.filter { now - it.lastModified() > KEEP_FOR_MS }?.forEach { it.delete() }
        // Same name pattern as Save, so the file reads well as an attachment.
        val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(now))
        val file = File(dir, "Magnifier_$name.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
