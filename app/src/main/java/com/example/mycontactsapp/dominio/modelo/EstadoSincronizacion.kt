package com.example.mycontactsapp.dominio.modelo

sealed interface EstadoSincronizacion {
    data object Ocioso : EstadoSincronizacion
    data object Sincronizando : EstadoSincronizacion
    data class Exitoso(val momento: Long) : EstadoSincronizacion
    data class Error(val mensaje: String) : EstadoSincronizacion
}
