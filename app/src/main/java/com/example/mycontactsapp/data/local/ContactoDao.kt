package com.example.mycontactsapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactoDao {

    @Query("SELECT * FROM contactos WHERE userId = :userId AND isDeleted = 0 ORDER BY name")
    fun observarTodos(userId: Int): Flow<List<ContactoEntity>>

    @Query("SELECT * FROM contactos WHERE id = :id")
    suspend fun obtenerPorId(id: String): ContactoEntity?

    @Query(
        """
        SELECT * FROM contactos
        WHERE userId = :userId AND isDeleted = 0
          AND (name LIKE :patron OR phone LIKE :patron OR email LIKE :patron)
        ORDER BY name
        """
    )
    fun buscar(userId: Int, patron: String): Flow<List<ContactoEntity>>

    @Upsert
    suspend fun upsert(contacto: ContactoEntity)

    @Upsert
    suspend fun upsertTodos(contactos: List<ContactoEntity>)

    @Query("SELECT * FROM contactos WHERE isPendingSync = 1 AND userId = :userId")
    suspend fun obtenerPendientesSync(userId: Int): List<ContactoEntity>

    @Query("UPDATE contactos SET isPendingSync = 0 WHERE id IN (:ids)")
    suspend fun marcarComoSincronizados(ids: List<String>)

    @Query("SELECT MAX(updatedAt) FROM contactos WHERE userId = :userId")
    suspend fun obtenerMaxUpdatedAt(userId: Int): Long?

    @Query("DELETE FROM contactos WHERE userId = :userId")
    suspend fun limpiarPorUsuario(userId: Int)
}
