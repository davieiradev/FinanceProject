package br.edu.ifal.financeproject

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import br.edu.ifal.financeproject.notificacoes.verificarAlertas
import kotlinx.coroutines.CancellationException

class VerificadorRecorrenciaWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            verificarAlertas(applicationContext)
            Result.success()

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
