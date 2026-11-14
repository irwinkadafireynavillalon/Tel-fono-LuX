package com.example.sound

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object KdfCallNotificationManager {
    const val CHANNEL_INCOMING_ID = "kdf_incoming_call_channel"
    const val CHANNEL_MISSED_ID = "kdf_missed_call_channel"
    private const val INCOMING_NOTIFICATION_ID = 7001
    private const val MISSED_NOTIFICATION_ID = 7002

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

            val incomingChannel = NotificationChannel(
                CHANNEL_INCOMING_ID,
                "Llamadas Entrantes KDF",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas de llamadas entrantes cifradas VoWiFi y tonos personalizados"
                enableVibration(true)
            }

            val missedChannel = NotificationChannel(
                CHANNEL_MISSED_ID,
                "Historial y Llamadas Perdidas KDF",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos de llamadas rechazadas, perdidas o bloqueadas por KDF Shield"
            }

            nm.createNotificationChannel(incomingChannel)
            nm.createNotificationChannel(missedChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showIncomingCallNotification(
        context: Context,
        callerName: String,
        callerNumber: String,
        ringtoneName: String,
        isVoWifi: Boolean
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            context,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val formattedTone = KdfSoundManager.formatRingtoneDisplayName(ringtoneName)
        val networkTag = if (isVoWifi) "VoWiFi HD • AES-256" else "5G Celular • AES-256"

        val notification = NotificationCompat.Builder(context, CHANNEL_INCOMING_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("📞 Llamada Entrante: $callerName")
            .setContentText("$callerNumber • $networkTag")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "$callerNumber\nRed: $networkTag\nTono: $formattedTone"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(pendingOpen)
            .setFullScreenIntent(pendingOpen, true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(INCOMING_NOTIFICATION_ID, notification)
        }
    }

    fun showActiveCallNotification(
        context: Context,
        callerName: String,
        callerNumber: String,
        isVoWifi: Boolean
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            context,
            101,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val networkTag = if (isVoWifi) "VoWiFi Encriptado AES-256" else "Red Móvil Encriptada"

        val notification = NotificationCompat.Builder(context, CHANNEL_INCOMING_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🔒 En llamada con $callerName")
            .setContentText("$callerNumber • $networkTag")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setOngoing(true)
            .setContentIntent(pendingOpen)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(INCOMING_NOTIFICATION_ID, notification)
        }
    }

    fun cancelCallNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(INCOMING_NOTIFICATION_ID)
        }
    }

    fun showMissedOrRejectedCallNotification(
        context: Context,
        callerName: String,
        callerNumber: String
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            context,
            102,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_MISSED_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Llamada finalizada / sin contestar: $callerName")
            .setContentText("Número: $callerNumber • KDF Telecom")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingOpen)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(MISSED_NOTIFICATION_ID, notification)
        }
    }
}
