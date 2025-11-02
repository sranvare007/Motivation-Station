package com.example.dailyquoteapp.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.dailyquoteapp.MainActivity
import com.example.dailyquoteapp.R
import com.example.dailyquoteapp.data.local.AppDatabase
import com.example.dailyquoteapp.data.remote.RetrofitClient
import com.example.dailyquoteapp.data.repository.QuoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuoteFetchWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val repository: QuoteRepository by lazy {
        val database = AppDatabase.getDatabase(applicationContext)
        QuoteRepository(
            quoteDao = database.quoteDao(),
            apiService = RetrofitClient.quoteApiService
        )
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        return@withContext try {
            // Fetch and save new quote
            val result = repository.fetchAndSaveNewQuote()

            if (result.isSuccess) {
                val quote = result.getOrNull()

                // Show notification
                if (quote != null) {
                    showNotification(quote.text, quote.author)
                }

                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }

    private fun showNotification(quoteText: String, author: String?) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Quote Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for daily motivational quotes"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent to open app when notification is tapped
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Build notification
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Your new quote is ready!")
            .setContentText("\"${quoteText.take(50)}${if (quoteText.length > 50) "..." else ""}\"")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("\"$quoteText\"\n\n- ${author ?: "Unknown"}")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val WORK_NAME = "QuoteFetchWork"
        private const val CHANNEL_ID = "daily_quote_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
