package br.com.controlefinanceiro.notification

import android.Manifest
import android.annotation.SuppressLint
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
import br.com.controlefinanceiro.MainActivity
import br.com.controlefinanceiro.R
import br.com.controlefinanceiro.data.FinanceRepository
import br.com.controlefinanceiro.data.NotificationDao
import br.com.controlefinanceiro.data.SentNotificationEntity
import br.com.controlefinanceiro.domain.DueBill
import br.com.controlefinanceiro.domain.Money
import br.com.controlefinanceiro.domain.billsToNotify
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.first

private const val CHANNEL_ID = "due_bills"
private const val EARLIEST_HOUR = 8
private const val LATEST_HOUR = 21

class DueBillNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: FinanceRepository,
    private val notificationDao: NotificationDao,
) {
    suspend fun notifyDueBills() {
        // Não avisa de madrugada, e não marca como enviado se o usuário não puder ver.
        if (LocalTime.now().hour !in EARLIEST_HOUR..LATEST_HOUR || !canNotify()) return

        val today = LocalDate.now()
        val due = billsToNotify(
            today = today,
            expenses = repository.expenses.first(),
            fixedBills = repository.fixedBills.first(),
            payments = repository.payments.first(),
        )
        for (bill in due) {
            if (notificationDao.wasSent(bill.key)) continue
            show(bill, today)
            notificationDao.markSent(SentNotificationEntity(bill.key))
        }
    }

    private fun canNotify(): Boolean {
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    @SuppressLint("MissingPermission") // verificada em canNotify()
    private fun show(bill: DueBill, today: LocalDate) {
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Contas a pagar", NotificationManager.IMPORTANCE_HIGH),
        )
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val whenText = if (bill.dueDate == today) "hoje" else "amanhã"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${bill.name} vence $whenText")
            .setContentText("Valor: ${Money.format(bill.amountCents)}")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        manager.notify(bill.key, 0, notification)
    }
}
