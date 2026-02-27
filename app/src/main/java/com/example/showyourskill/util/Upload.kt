package com.example.showyourskill.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import android.webkit.MimeTypeMap
import android.util.Log
import com.example.showyourskill.BuildConfig

suspend fun uploadImageAndGetUrl(
    context: Context,
    fileUri: Uri,
    offerId: String
): String = withContext(Dispatchers.IO) {
    val cloudName = BuildConfig.CLOUDINARY_CLOUD_NAME.trim()
    val preset = BuildConfig.CLOUDINARY_UPLOAD_PRESET.trim()
    require(cloudName.isNotEmpty()) { "CLOUDINARY_CLOUD_NAME manquant" }
    require(preset.isNotEmpty()) { "CLOUDINARY_UPLOAD_PRESET manquant" }

    // 1) Lire l'image (I/O) et déterminer le MIME
    val cr = context.contentResolver
    val mime = cr.getType(fileUri)
        ?: MimeTypeMap.getSingleton()
            .getMimeTypeFromExtension(MimeTypeMap.getFileExtensionFromUrl(fileUri.toString()))
        ?: "application/octet-stream"

    val bytes = cr.openInputStream(fileUri)?.use { it.readBytes() }
        ?: error("Impossible de lire l'image (InputStream nul)")

    val body = bytes.toRequestBody(mime.toMediaTypeOrNull())
    val multipart = MultipartBody.Builder()
        .setType(MultipartBody.FORM)
        .addFormDataPart("file", "photo_${System.currentTimeMillis()}", body)
        .addFormDataPart("upload_preset", preset)
        .addFormDataPart("folder", "offers/$offerId")
        .build()

    val url = "https://api.cloudinary.com/v1_1/$cloudName/image/upload"
    Log.d("Cloudinary", "POST $url preset=$preset folder=offers/$offerId mime=$mime")

    val client = OkHttpClient.Builder()
        .callTimeout(java.time.Duration.ofSeconds(30))
        .connectTimeout(java.time.Duration.ofSeconds(15))
        .readTimeout(java.time.Duration.ofSeconds(30))
        .writeTimeout(java.time.Duration.ofSeconds(30))
        .build()

    val req = Request.Builder().url(url).post(multipart).build()

    client.newCall(req).execute().use { resp ->
        val bodyTxt = resp.body.string()
        Log.d("Cloudinary", "HTTP ${resp.code} body=$bodyTxt")

        if (!resp.isSuccessful) {
            val msg = try {
                JSONObject(bodyTxt).optJSONObject("error")?.optString("message")
            } catch (_: Throwable) { null }
            throw IllegalStateException(
                "Upload Cloudinary échoué: HTTP ${resp.code}${if (!msg.isNullOrBlank()) " - $msg" else ""}"
            )
        }

        val json = JSONObject(bodyTxt)
        val secureUrl = json.optString("secure_url", "")
        if (secureUrl.isBlank()) error("Réponse Cloudinary invalide (secure_url manquant)")
        secureUrl
    }
}