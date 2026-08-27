package com.example.mycontactsapp.data.repositorio

import com.example.mycontactsapp.data.local.UsuarioDao
import com.example.mycontactsapp.data.local.UsuarioEntity
import com.example.mycontactsapp.data.mapper.aDominio
import com.example.mycontactsapp.data.remote.AutenticacionApi
import com.example.mycontactsapp.data.remote.dto.SolicitudInicioSesionDto
import com.example.mycontactsapp.data.remote.dto.SolicitudRegistroDto
import com.example.mycontactsapp.data.sync.ProgramadorSincronizacion
import com.example.mycontactsapp.dominio.modelo.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutenticacionRepositorio @Inject constructor(
    private val api: AutenticacionApi,
    private val usuarioDao: UsuarioDao,
    private val programador: ProgramadorSincronizacion
) {
    fun observarUsuarioActual(): Flow<Usuario?> =
        usuarioDao.observarUsuarioActual().map { it?.aDominio() }

    suspend fun obtenerUsuarioActual(): Usuario? =
        usuarioDao.obtenerUsuarioActual()?.aDominio()

    suspend fun registrar(username: String, password: String): Result<Usuario> = runCatching {
        val respuesta = api.registrar(SolicitudRegistroDto(username = username, password = password))
        val usuario = Usuario(id = respuesta.id, username = respuesta.username)
        usuarioDao.guardar(UsuarioEntity(id = usuario.id, username = usuario.username))
        programador.programarSyncInmediato(usuario.id)
        usuario
    }

    suspend fun iniciarSesion(username: String, password: String): Result<Usuario> = runCatching {
        val respuesta = api.iniciarSesion(SolicitudInicioSesionDto(username = username, password = password))
        val usuario = Usuario(id = respuesta.id, username = respuesta.username)
        usuarioDao.guardar(UsuarioEntity(id = usuario.id, username = usuario.username))
        programador.programarSyncInmediato(usuario.id)
        usuario
    }

    suspend fun cerrarSesion() {
        val actual = usuarioDao.obtenerUsuarioActual()
        actual?.let { programador.cancelar(it.id) }
        usuarioDao.limpiar()
    }
}
