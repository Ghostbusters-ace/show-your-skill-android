package com.example.showyourskill

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import android.preference.PreferenceManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessaging
import com.onesignal.OneSignal
import org.osmdroid.config.Configuration

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Charge/initialise la config osmdroid + définit un User-Agent explicite
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))
        Configuration.getInstance().userAgentValue = BuildConfig.APPLICATION_ID


        // Android 8.0+ : NotificationChannel requis
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "offers_general",
                "Offres & alertes",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Notifications ShowYourSkill" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        // Android 13+ :Permission POST_NOTIFICATIONS (runtime)
        if (Build.VERSION.SDK_INT >= 33) {
            val requestNotifPermission = registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { /* isGranted -> log/continuer */ }

            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (!granted) {
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }


        // Initialisation OneSignal
        OneSignal.initWithContext(this, BuildConfig.ONE_SIGNAL_APP_ID)
        // Associer l'appareil à l'utilisateur connecté
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) OneSignal.login(uid)

        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                val uid = Firebase.auth.currentUser?.uid ?: return@addOnSuccessListener
                Firebase.firestore.collection("users").document(uid)
                    .set(mapOf("fcmToken" to token), SetOptions.merge())
            }

        setContent { ShowYourSkillApp() }
    }
}
