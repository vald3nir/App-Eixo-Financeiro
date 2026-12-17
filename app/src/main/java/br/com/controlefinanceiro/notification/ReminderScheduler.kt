package br.com.controlefinanceiro.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

interface ReminderScheduler {
    fun schedulePeriodic()
    fun checkNow()
}

/** O WorkManager mantém o agendamento mesmo após reiniciar o aparelho. */
class AndroidReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : ReminderScheduler {

    override fun schedulePeriodic() {
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "due-bills-periodic",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<DueBillWorker>(3, TimeUnit.HOURS).build(),
        )
    }

    override fun checkNow() {
        WorkManager.getInstance(context).enqueueUniqueWork(
            "due-bills-now",
            ExistingWorkPolicy.REPLACE,
            OneTimeWorkRequestBuilder<DueBillWorker>().build(),
        )
    }
}
