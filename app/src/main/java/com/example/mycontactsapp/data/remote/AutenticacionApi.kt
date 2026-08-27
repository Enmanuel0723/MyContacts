package com.example.mycontactsapp.data.remote

import com.example.mycontactsapp.data.remote.dto.RespuestaAutenticacionDto
import com.example.mycontactsapp.data.remote.dto.SolicitudInicioSesionDto
import com.example.mycontactsapp.data.remote.dto.SolicitudRegistroDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AutenticacionApi {

    @POST("autenticacion/registrar")
    suspend fun registrar(@Body solicitud: SolicitudRegistroDto): RespuestaAutenticacionDto

    @POST("autenticacion/iniciar-sesion")
    suspend fun iniciarSesion(@Body solicitud: SolicitudInicioSesionDto): RespuestaAutenticacionDto
}
