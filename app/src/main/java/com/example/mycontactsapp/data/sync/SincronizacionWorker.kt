package com.example.mycontactsapp.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.mycontactsapp.data.repositorio.ContactosRepositorio
import com.example.mycontactsapp.dominio.modelo.EstadoSincronizacion
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SincronizacionWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repositorio: ContactosRepositorio,
    private val registro: SincronizacionRegistro
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val userId = inputData.getInt(KEY_USER_ID, -1)
        if (userId <= 0) return Result.failure()

        registro.emitir(EstadoSincronizacion.Sincronizando)

        val resultado = repositorio.sincronizar(userId)

        return resultado.fold(
            onSuccess = {
                registro.emitir(EstadoSincronizacion.Exitoso(System.currentTimeMillis()))
                Result.success()
            },
            onFailure = { error ->
                registro.emitir(EstadoSincronizacion.Error(error.message ?: "Error al sincronizar"))
                if (runAttemptCount < 3) Result.retry() else Result.failure()
            }
        )
    }

    companion object {
        const val KEY_USER_ID = "user_id"
    }
}
