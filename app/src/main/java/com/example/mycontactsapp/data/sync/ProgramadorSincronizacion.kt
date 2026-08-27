package com.example.mycontactsapp.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgramadorSincronizacion @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun programarSyncInmediato(userId: Int) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val trabajo = OneTimeWorkRequestBuilder<SincronizacionWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(SincronizacionWorker.KEY_USER_ID to userId))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            nombreUnico(userId),
            ExistingWorkPolicy.REPLACE,
            trabajo
        )
    }

    fun cancelar(userId: Int) {
        WorkManager.getInstance(context).cancelUniqueWork(nombreUnico(userId))
    }

    private fun nombreUnico(userId: Int) = "sync-mycontacts-$userId"
}
