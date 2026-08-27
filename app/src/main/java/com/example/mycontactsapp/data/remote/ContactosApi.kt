package com.example.mycontactsapp.data.remote

import com.example.mycontactsapp.data.remote.dto.RespuestaContactoDto
import com.example.mycontactsapp.data.remote.dto.RespuestaSincronizacionDto
import com.example.mycontactsapp.data.remote.dto.SolicitudContactoDto
import com.example.mycontactsapp.data.remote.dto.SolicitudSincronizacionDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ContactosApi {

    @GET("contactos")
    suspend fun listar(@Header("X-Usuario-Id") usuarioId: Int): List<RespuestaContactoDto>

    @GET("contactos/buscar")
    suspend fun buscar(
        @Header("X-Usuario-Id") usuarioId: Int,
        @Query("q") q: String?
    ): List<RespuestaContactoDto>

    @GET("contactos/{id}")
    suspend fun obtener(
        @Header("X-Usuario-Id") usuarioId: Int,
        @Path("id") id: String
    ): RespuestaContactoDto

    @POST("contactos")
    suspend fun crear(
        @Header("X-Usuario-Id") usuarioId: Int,
        @Body solicitud: SolicitudContactoDto
    ): RespuestaContactoDto

    @PUT("contactos/{id}")
    suspend fun actualizar(
        @Header("X-Usuario-Id") usuarioId: Int,
        @Path("id") id: String,
        @Body solicitud: SolicitudContactoDto
    ): RespuestaContactoDto

    @DELETE("contactos/{id}")
    suspend fun eliminar(
        @Header("X-Usuario-Id") usuarioId: Int,
        @Path("id") id: String
    )

    @POST("contactos/sincronizar")
    suspend fun sincronizar(
        @Header("X-Usuario-Id") usuarioId: Int,
        @Body solicitud: SolicitudSincronizacionDto
    ): RespuestaSincronizacionDto
}
