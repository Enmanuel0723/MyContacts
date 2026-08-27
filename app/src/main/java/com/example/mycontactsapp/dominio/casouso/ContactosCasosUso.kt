package com.example.mycontactsapp.dominio.casouso

import com.example.mycontactsapp.data.repositorio.ContactosRepositorio
import com.example.mycontactsapp.dominio.modelo.Contacto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarContactosCasoUso @Inject constructor(
    private val repositorio: ContactosRepositorio
) {
    operator fun invoke(userId: Int): Flow<List<Contacto>> = repositorio.observar(userId)
}

class BuscarContactosCasoUso @Inject constructor(
    private val repositorio: ContactosRepositorio
) {
    operator fun invoke(userId: Int, query: String): Flow<List<Contacto>> =
        repositorio.buscar(userId, query)
}

class ObtenerContactoCasoUso @Inject constructor(
    private val repositorio: ContactosRepositorio
) {
    suspend operator fun invoke(id: String): Contacto? = repositorio.obtener(id)
}

class RegistrarContactoCasoUso @Inject constructor(
    private val repositorio: ContactosRepositorio
) {
    suspend operator fun invoke(
        userId: Int,
        name: String,
        phone: String?,
        email: String?
    ): Contacto = repositorio.registrar(userId, name.trim(), phone?.trim(), email?.trim())
}

class ActualizarContactoCasoUso @Inject constructor(
    private val repositorio: ContactosRepositorio
) {
    suspend operator fun invoke(
        id: String,
        name: String,
        phone: String?,
        email: String?
    ): Contacto? = repositorio.actualizar(id, name.trim(), phone?.trim(), email?.trim())
}

class EliminarContactoCasoUso @Inject constructor(
    private val repositorio: ContactosRepositorio
) {
    suspend operator fun invoke(id: String) = repositorio.eliminar(id)
}
