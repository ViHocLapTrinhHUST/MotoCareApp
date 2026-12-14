package com.example.myapplication.worker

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
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.myapplication.MainActivity
import com.example.myapplication.R
import com.example.myapplication.data.local.MotoCareDatabase
import com.example.myapplication.data.local.UserPreferencesRepository
import com.example.myapplication.util.Formatters
import com.example.myapplication.util.HealthStatus
import java.util.concurrent.TimeUnit

class MaintenanceReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferencesRepository(applicationContext).getPreferencesOnce()
        if (!prefs.notificationsEnabled) return Result.success()

        val dao = MotoCareDatabase.getInstance(applicationContext).motoCareDao()
        val bikes = dao.getAllBikesOnce()
        if (bikes.isEmpty()) return Result.success()

        val alerts = mutableListOf<String>()
        for (bike in bikes) {
            val items = dao.getEnabledMaintenanceItemsOnce(bike.id)
            for (item in items) {
                val computed = Formatters.computeMaintenanceState(
                    item = item,
                    currentOdoKm = bike.currentOdoKm,
                    notifyBeforeKm = prefs.notifyBeforeKm,
                    notifyBeforeDays = prefs.notifyBeforeDays
                )
                when (computed.status) {
                    HealthStatus.OVERDUE -> {
                        val detail = when {
                            computed.remainingKm != null && computed.remainingKm <= 0 ->
                                "quá ${Formatters.formatKm(-computed.remainingKm)}"
                            computed.remainingDays != null && computed.remainingDays <= 0 ->
                                "quá ${-computed.remainingDays} ngày"
                            else -> "đã đến hạn"
                        }
                        alerts.add("${bike.name}: ${item.name} ($detail)")
                    }
                    HealthStatus.DUE_SOON -> {
                        val detail = when {
                            computed.remainingKm != null && computed.remainingKm <= prefs.notifyBeforeKm ->
                                "còn ${Formatters.formatKm(computed.remainingKm)}"
                            computed.remainingDays != null ->
                                "còn ${computed.remainingDays} ngày"
                            else -> "sắp đến hạn"
                        }
                        alerts.add("${bike.name}: ${item.name} ($detail)")
                    }
                    HealthStatus.GOOD -> Unit
                }
            }

            val docs = dao.getDocumentsOnce(bike.id)
            for (doc in docs) {
                val expiry = doc.expiryDate ?: continue
                val daysLeft = Formatters.daysUntil(expiry)
                if (daysLeft <= prefs.notifyBeforeDays) {
                    val label = if (daysLeft < 0) "đã hết hạn ${-daysLeft} ngày"
                    else if (daysLeft == 0) "hết hạn hôm nay"
                    else "còn $daysLeft ngày hết hạn"
                    alerts.add("${bike.name}: ${doc.title} ($label)")
                }
            }
        }

        if (alerts.isNotEmpty()) {
            postSummaryNotification(applicationContext, alerts)
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "so_xe_maintenance_channel"
        private const val WORK_NAME = "so_xe_daily_maintenance_check"
        private const val NOTIFICATION_ID = 4102

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Nhắc bảo dưỡng & giấy tờ xe",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Thông báo khi xe sắp đến mốc bảo dưỡng hoặc giấy tờ sắp hết hạn"
                }
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.createNotificationChannel(channel)
            }
        }

        fun scheduleDaily(context: Context) {
            ensureChannel(context)
            val request = PeriodicWorkRequestBuilder<MaintenanceReminderWorker>(24, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun triggerImmediateCheck(context: Context) {
            ensureChannel(context)
            val request = OneTimeWorkRequestBuilder<MaintenanceReminderWorker>().build()
            WorkManager.getInstance(context).enqueue(request)
        }

        fun postSummaryNotification(context: Context, alerts: List<String>) {
            ensureChannel(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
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

            val title = if (alerts.size == 1) {
                "Nhắc chăm xe: 1 mục cần chú ý"
            } else {
                "Nhắc chăm xe: ${alerts.size} mục cần chú ý"
            }

            val inboxStyle = NotificationCompat.InboxStyle().setBigContentTitle(title)
            alerts.take(5).forEach { inboxStyle.addLine(it) }
            if (alerts.size > 5) {
                inboxStyle.setSummaryText("+${alerts.size - 5} mục khác")
            }

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(alerts.first())
                .setStyle(inboxStyle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }
}
