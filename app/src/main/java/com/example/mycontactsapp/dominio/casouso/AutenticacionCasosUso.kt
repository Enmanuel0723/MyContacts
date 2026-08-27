package com.example.mycontactsapp.dominio.casouso

import com.example.mycontactsapp.data.repositorio.AutenticacionRepositorio
import com.example.mycontactsapp.dominio.modelo.Usuario
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RegistrarUsuarioCasoUso @Inject constructor(
    private val repositorio: AutenticacionRepositorio
) {
    suspend operator fun invoke(username: String, password: String): Result<Usuario> =
        repositorio.registrar(username.trim(), password)
}

class IniciarSesionCasoUso @Inject constructor(
    private val repositorio: AutenticacionRepositorio
) {
    suspend operator fun invoke(username: String, password: String): Result<Usuario> =
        repositorio.iniciarSesion(username.trim(), password)
}

class CerrarSesionCasoUso @Inject constructor(
    private val repositorio: AutenticacionRepositorio
) {
    suspend operator fun invoke() = repositorio.cerrarSesion()
}

class ObservarUsuarioActualCasoUso @Inject constructor(
    private val repositorio: AutenticacionRepositorio
) {
    operator fun invoke(): Flow<Usuario?> = repositorio.observarUsuarioActual()
}
