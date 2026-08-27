package com.example.mycontactsapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SolicitudContactoDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("phone") val phone: String?,
    @SerialName("email") val email: String?
)

@Serializable
data class RespuestaContactoDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("phone") val phone: String?,
    @SerialName("email") val email: String?,
    @SerialName("updatedAt") val updatedAt: String
)

@Serializable
data class ContactoSincronizacionDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("phone") val phone: String?,
    @SerialName("email") val email: String?,
    @SerialName("updatedAt") val updatedAt: String,
    @SerialName("isDeleted") val isDeleted: Boolean
)

@Serializable
data class SolicitudSincronizacionDto(
    @SerialName("ultimaSincronizacion") val ultimaSincronizacion: String?,
    @SerialName("cambios") val cambios: List<ContactoSincronizacionDto>
)

@Serializable
data class RespuestaSincronizacionDto(
    @SerialName("momento") val momento: String,
    @SerialName("cambios") val cambios: List<ContactoSincronizacionDto>
)
