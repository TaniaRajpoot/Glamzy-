package com.example.glamzy.utilis

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.glamzy.MainActivity
import com.example.glamzy.R

object NotificationHelper {

    private const val CHANNEL_BOOKINGS = "glamzy_bookings"
    private const val CHANNEL_ALERTS   = "glamzy_alerts"

    // Call once at app start
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Booking channel
            NotificationChannel(
                CHANNEL_BOOKINGS,
                "Booking Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for new bookings and status updates"
                enableVibration(true)
                manager.createNotificationChannel(this)
            }

            // Alerts channel
            NotificationChannel(
                CHANNEL_ALERTS,
                "General Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Promotional and general alerts"
                manager.createNotificationChannel(this)
            }
        }
    }

    // New booking received (for salon owner)
    fun notifyNewBooking(context: Context, customerName: String, serviceName: String, notifId: Int = 1) {
        if (!hasPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pending = PendingIntent.getActivity(context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, CHANNEL_BOOKINGS)
            .setSmallIcon(R.drawable.ic_calendar)
            .setContentTitle("New Booking! 📅")
            .setContentText("$customerName booked $serviceName")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$customerName has booked '$serviceName'. Open the app to confirm."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setColor(0x6A0DAD)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    // Booking confirmed (for customer)
    fun notifyBookingConfirmed(context: Context, salonName: String, date: String, time: String, notifId: Int = 2) {
        if (!hasPermission(context)) return

        val pending = PendingIntent.getActivity(context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, CHANNEL_BOOKINGS)
            .setSmallIcon(R.drawable.ic_calendar)
            .setContentTitle("Booking Confirmed ✅")
            .setContentText("Your appointment at $salonName is confirmed!")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Your appointment at $salonName has been confirmed for $date at $time. See you there!"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setColor(0x6A0DAD)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    // Booking reminder
    fun notifyReminder(context: Context, salonName: String, time: String, notifId: Int = 3) {
        if (!hasPermission(context)) return

        val notification = NotificationCompat.Builder(context, CHANNEL_BOOKINGS)
            .setSmallIcon(R.drawable.ic_calendar)
            .setContentTitle("Appointment Reminder ⏰")
            .setContentText("You have an appointment at $salonName at $time")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setColor(0x6A0DAD)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    // Generic alert
    fun notifyAlert(context: Context, title: String, message: String, notifId: Int = 10) {
        if (!hasPermission(context)) return

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_person)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setColor(0x6A0DAD)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    private fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else true
    }
}