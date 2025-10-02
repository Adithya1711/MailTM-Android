// data/worker/MessageSyncWorker.kt
package util.aurorus.mailtm.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import util.aurorus.mailtm.domain.repository.MailRepository
import util.aurorus.mailtm.util.Resource

@HiltWorker
class MessageSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: MailRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Get active account
            var activeAccount: util.aurorus.mailtm.domain.model.Account? = null
            repository.getActiveAccount().collect { account ->
                activeAccount = account
            }

            activeAccount?.let { account ->
                when (repository.fetchMessages(account.id, account.token)) {
                    is Resource.Success -> Result.success()
                    is Resource.Error -> Result.retry()
                    is Resource.Loading -> Result.retry()
                }
            } ?: Result.failure()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}