package com.example.showyourskill.util

import android.Manifest
import android.content.Context
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.showyourskill.R

@RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
fun notifySubmission(context: Context, title: String, body: String) {
    val notif = NotificationCompat.Builder(context, "offers_general")
        .setSmallIcon(R.drawable.ic_notification) // mono, déjà prêt
        .setContentTitle(title)
        .setContentText(body)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context)
        .notify(System.currentTimeMillis().toInt(), notif)
}