package com.smartcallid.app.service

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
import com.smartcallid.app.MainActivity
import com.smartcallid.app.R
import com.smartcallid.app.data.model.VerificationStatus
import com.smartcallid.app.domain.IdentificationResult

object CallerNotificationHelper {

    private const val CHANNEL_ID = "caller_id_alerts"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Incoming Company Caller ID",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Displays identified company name and verification status during incoming calls"
            setSound(null, null)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    fun showCallerNotification(context: Context, result: IdentificationResult) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(context)

        val title = when (result.status) {
            VerificationStatus.VERIFIED -> "${result.companyName} • VERIFIED"
            VerificationStatus.POSSIBLE_MATCH -> "${result.companyName} • POSSIBLE MATCH"
            VerificationStatus.UNKNOWN -> "Unknown Caller (${result.rawNumber})"
        }

        val body = when (result.status) {
            VerificationStatus.VERIFIED ->
                "${result.rawNumber} • ${result.matchedSource ?: "Verified local entry"}. Note: Caller IDs can be spoofed."
            VerificationStatus.POSSIBLE_MATCH ->
                "${result.rawNumber} • Unconfirmed match (${result.matchedSource ?: "pattern rule"})."
            VerificationStatus.UNKNOWN ->
                "No company match found. Tap to tag after the call if it was a delivery/company."
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
