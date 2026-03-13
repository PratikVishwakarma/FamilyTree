package com.pratik.learning.familyTree.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.pratik.learning.familyTree.MainActivity
import com.pratik.learning.familyTree.R
import com.pratik.learning.familyTree.data.local.dto.CalendarScreeMemberUiData
import com.pratik.learning.familyTree.utils.logger
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object NotificationHelper {

    fun scheduleDailyEventWorker(context: Context) {

        val now = LocalDateTime.now()
        val nextRun = now
            .withHour(7)
            .withMinute(0)
            .withSecond(0)

        val adjustedRun =
            if (now >= nextRun) nextRun.plusDays(1)
            else nextRun

        val delay = Duration.between(now, adjustedRun).toMillis()

        val request = PeriodicWorkRequestBuilder<DailyEventWorker>(
            1, TimeUnit.DAYS
        )
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "daily_event_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun showEventNotification(
        context: Context,
        todayEvents: List<CalendarScreeMemberUiData>
    ) {
        logger("showEventNotification::called")

        if (todayEvents.isEmpty()) return

        if (todayEvents.size == 1) {

            val event = todayEvents.first()

            val naturalMessage = when {
                event.description.contains("🎂") ->
                    "आज ${event.title} जी का 🎂 जन्मदिन है"

                event.description.contains("🕊️") ->
                    "आज ${event.title} जी की 🕊️ पुण्यतिथि है"

                event.description.contains("💍") ->
                    "आज ${event.title} जी की 💍 शादी की सालगिरह है"

                else ->
                    "आज ${event.title} जी का कार्यक्रम है"
            }

            buildAndSendNotification(
                title = "आज क्या है?",
                message = naturalMessage,
                content = naturalMessage,
                context = context,
                channelId = "daily_events"
            )

        } else {
            // 🔹 Multiple Events → Show Count Summary

            val birthdayCount = todayEvents.count { it.description.contains("🎂") }
            val deathCount = todayEvents.count { it.description.contains("🕊️") }
            val marriageCount = todayEvents.count { it.description.contains("💍") }

            val summary = buildString {
                if (birthdayCount > 0)
                    append("🎂 $birthdayCount जन्मदिन\n")
                if (marriageCount > 0)
                    append("💍 $marriageCount सालगिरह\n")
                if (deathCount > 0)
                    append("🕊️ $deathCount पुण्यतिथि\n")
            }

            val naturalContent = buildString {

                todayEvents.take(5).forEach { event ->

                    val sentence = when {
                        event.description.contains("🎂") ->
                            "आज ${event.title} जी का 🎂 जन्मदिन है"

                        event.description.contains("🕊️") ->
                            "आज ${event.title} जी की 🕊️ पुण्यतिथि है"

                        event.description.contains("💍") ->
                            "आज ${event.title} जी की 💍 शादी की सालगिरह है"

                        else ->
                            "आज ${event.title} जी का कार्यक्रम है"
                    }

                    append("• $sentence\n")
                }

                if (todayEvents.size > 5) {
                    append("\nऔर ${todayEvents.size - 5} अन्य कार्यक्रम")
                }
            }
            buildAndSendNotification(
                "आज क्या है?",
                "आज ${todayEvents.size} विशेष दिवस हैं",
                "$summary\n$naturalContent",
                context,
                "daily_events"
            )
        }
    }

    fun buildAndSendNotification(
        title: String,
        message: String,
        content: String,
        context: Context,
        channelId: String
    ) {

        logger("buildAndSendNotification:: called message: $message  content: $content")

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            channelId,
            "Daily Events",
            NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)

        // 🔹 Intent to open MainActivity
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_loader_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(content)
            )
            .setContentIntent(pendingIntent)   // 🔥 VERY IMPORTANT
            .setAutoCancel(true)               // removes notification after click
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(1001, notification)
    }
}