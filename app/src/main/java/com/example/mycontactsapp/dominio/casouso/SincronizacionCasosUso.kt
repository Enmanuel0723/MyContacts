package com.example.mycontactsapp.dominio.casouso

import com.example.mycontactsapp.data.sync.ProgramadorSincronizacion
import com.example.mycontactsapp.data.sync.SincronizacionRegistro
import com.example.mycontactsapp.dominio.modelo.EstadoSincronizacion
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ObservarSincronizacionCasoUso @Inject constructor(
    private val registro: SincronizacionRegistro
) {
    operator fun invoke(): StateFlow<EstadoSincronizacion> = registro.estado
}

class SincronizarAhoraCasoUso @Inject constructor(
    private val programador: ProgramadorSincronizacion
) {
    operator fun invoke(userId: Int) = programador.programarSyncInmediato(userId)
}
