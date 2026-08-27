package com.example.mycontactsapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SolicitudRegistroDto(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String
)

@Serializable
data class SolicitudInicioSesionDto(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String
)

@Serializable
data class RespuestaAutenticacionDto(
    @SerialName("id") val id: Int,
    @SerialName("username") val username: String
)
