package com.example.gamevault.workers

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val PERIODIC_WORK_NAME =
        "gamevault_backlog_reminder"

    private const val TEST_WORK_NAME =
        "gamevault_test_reminder"

    fun schedule(context: Context, frequency: String) {

        val intervalDays = when (frequency) {
            "Daily" -> 1L
            "Weekly" -> 7L
            "Monthly" -> 30L
            else -> 7L
        }

        val request =
            PeriodicWorkRequestBuilder<BacklogReminderWorker>(
                intervalDays,
                TimeUnit.DAYS
            )
                .setInitialDelay(
                    intervalDays,
                    TimeUnit.DAYS
                )
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                request
            )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(PERIODIC_WORK_NAME)
    }

    fun sendTestReminder(context: Context) {

        val request =
            OneTimeWorkRequestBuilder<BacklogReminderWorker>()
                .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                TEST_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
    }
}
