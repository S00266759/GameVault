package com.example.gamevault.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.gamevault.MainActivity
import com.example.gamevault.data.GameDatabase

class BacklogReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val database = GameDatabase.getDatabase(
                applicationContext
            )

            val backlogCount = database.gameDao()
                .getBacklogCount()

            if (backlogCount > 0) {
                showNotification(backlogCount)
            }

            Result.success()

        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) {
                throw e
            }

            Result.retry()
        }
    }

    private fun showNotification(backlogCount: Int) {

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notificationManager =
            applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        val channel = NotificationChannel(
            "gamevault_backlog",
            "Backlog reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description =
                "Reminders about games waiting in your backlog."
        }

        notificationManager.createNotificationChannel(channel)

        val intent = Intent(
            applicationContext,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val message = if (backlogCount == 1) {
            "You have 1 game waiting in your backlog."
        } else {
            "You have $backlogCount games waiting in your backlog."
        }

        val notification = NotificationCompat.Builder(
            applicationContext,
            "gamevault_backlog"
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("GameVault Backlog Reminder")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }
}
