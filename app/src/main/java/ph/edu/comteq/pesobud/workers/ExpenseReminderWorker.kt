package ph.edu.comteq.pesobud.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ph.edu.comteq.pesobud.MainActivity
import ph.edu.comteq.pesobud.PesoBudApplication
import ph.edu.comteq.pesobud.R
import java.time.LocalDate

class ExpenseReminderWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val forceShow = inputData.getBoolean(EXTRA_FORCE_SHOW, false)

        if (!forceShow) {
            val app = appContext.applicationContext as? PesoBudApplication
            if (app != null) {
                val todayExpenses = app.database.expenseDao().getExpensesForDateSync(LocalDate.now())
                // Meaningful check: skip notification if user already added an expense today
                if (todayExpenses.isNotEmpty()) {
                    return Result.success()
                }
            }
        }

        showNotification(appContext)
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "expense_reminders"
        const val CHANNEL_NAME = "Expense Reminders"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_FORCE_SHOW = "force_show"
        const val EXTRA_OPEN_SCREEN = "open_screen"
        const val SCREEN_ADD_EXPENSE = "add_expense"

        fun showNotification(context: Context) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Daily reminders to record expenses"
                }
                notificationManager.createNotificationChannel(channel)
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_SCREEN, SCREEN_ADD_EXPENSE)
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("PesoBud Expense Reminder")
                .setContentText("Did you record today's expenses? Tap to add.")
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()

            notificationManager.notify(NOTIFICATION_ID, notification)
        }
    }
}
