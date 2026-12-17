package br.com.controlefinanceiro.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class DueBillWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dueBillNotifier: DueBillNotifier,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        dueBillNotifier.notifyDueBills()
        return Result.success()
    }
}
