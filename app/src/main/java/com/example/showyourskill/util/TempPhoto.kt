package com.example.showyourskill.util

import android.content.Context
import androidx.core.content.FileProvider
import java.io.File

fun createTempImageUri(context: Context): android.net.Uri {
    val imagesDir = File(context.cacheDir, "images").apply { mkdirs() }
    val file = File(imagesDir, "capture_${System.currentTimeMillis()}.jpg")
    val authority = "${context.packageName}.fileprovider"
    return FileProvider.getUriForFile(context, authority, file)
}
