package com.example.mycontactsapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Query("SELECT * FROM usuario_actual LIMIT 1")
    fun observarUsuarioActual(): Flow<UsuarioEntity?>

    @Query("SELECT * FROM usuario_actual LIMIT 1")
    suspend fun obtenerUsuarioActual(): UsuarioEntity?

    @Upsert
    suspend fun guardar(usuario: UsuarioEntity)

    @Query("DELETE FROM usuario_actual")
    suspend fun limpiar()
}
