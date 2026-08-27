package com.example.mycontactsapp.data.repositorio

import com.example.mycontactsapp.data.local.ContactoDao
import com.example.mycontactsapp.data.local.ContactoEntity
import com.example.mycontactsapp.data.mapper.aDominio
import com.example.mycontactsapp.data.mapper.aEntidad
import com.example.mycontactsapp.data.mapper.aIso8601
import com.example.mycontactsapp.data.mapper.aSincronizacionDto
import com.example.mycontactsapp.data.remote.ContactosApi
import com.example.mycontactsapp.data.remote.dto.SolicitudSincronizacionDto
import com.example.mycontactsapp.data.sync.ProgramadorSincronizacion
import com.example.mycontactsapp.dominio.modelo.Contacto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactosRepositorio @Inject constructor(
    private val api: ContactosApi,
    private val dao: ContactoDao,
    private val programador: ProgramadorSincronizacion
) {
    fun observar(userId: Int): Flow<List<Contacto>> =
        dao.observarTodos(userId).map { lista -> lista.map(ContactoEntity::aDominio) }

    fun buscar(userId: Int, query: String): Flow<List<Contacto>> {
        val patron = "%${query.trim()}%"
        return dao.buscar(userId, patron).map { lista -> lista.map(ContactoEntity::aDominio) }
    }

    suspend fun obtener(id: String): Contacto? = dao.obtenerPorId(id)?.aDominio()

    suspend fun registrar(userId: Int, name: String, phone: String?, email: String?): Contacto {
        val contacto = Contacto(
            id = UUID.randomUUID().toString(),
            name = name,
            phone = phone,
            email = email,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsert(contacto.aEntidad(userId, isPendingSync = true))
        programador.programarSyncInmediato(userId)
        return contacto
    }

    suspend fun actualizar(id: String, name: String, phone: String?, email: String?): Contacto? {
        val existente = dao.obtenerPorId(id) ?: return null
        val actualizado = existente.copy(
            name = name,
            phone = phone,
            email = email,
            updatedAt = System.currentTimeMillis(),
            isPendingSync = true
        )
        dao.upsert(actualizado)
        programador.programarSyncInmediato(existente.userId)
        return actualizado.aDominio()
    }

    suspend fun eliminar(id: String) {
        val existente = dao.obtenerPorId(id) ?: return
        dao.upsert(
            existente.copy(
                isDeleted = true,
                updatedAt = System.currentTimeMillis(),
                isPendingSync = true
            )
        )
        programador.programarSyncInmediato(existente.userId)
    }

    suspend fun sincronizar(userId: Int): Result<Int> = runCatching {
        val pendientes = dao.obtenerPendientesSync(userId)
        val cambios = pendientes.map(ContactoEntity::aSincronizacionDto)
        val ultimaSync = dao.obtenerMaxUpdatedAt(userId)?.aIso8601()

        val respuesta = api.sincronizar(
            usuarioId = userId,
            solicitud = SolicitudSincronizacionDto(
                ultimaSincronizacion = ultimaSync,
                cambios = cambios
            )
        )

        val nuevos = respuesta.cambios.map { it.aEntidad(userId) }
        if (nuevos.isNotEmpty()) {
            dao.upsertTodos(nuevos)
        }
        if (pendientes.isNotEmpty()) {
            dao.marcarComoSincronizados(pendientes.map { it.id })
        }

        pendientes.size + nuevos.size
    }
}
