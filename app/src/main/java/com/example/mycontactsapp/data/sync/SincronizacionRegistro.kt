package com.example.mycontactsapp.data.sync

import com.example.mycontactsapp.dominio.modelo.EstadoSincronizacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SincronizacionRegistro @Inject constructor() {

    private val _estado = MutableStateFlow<EstadoSincronizacion>(EstadoSincronizacion.Ocioso)
    val estado: StateFlow<EstadoSincronizacion> = _estado.asStateFlow()

    fun emitir(nuevo: EstadoSincronizacion) {
        _estado.value = nuevo
    }
}
