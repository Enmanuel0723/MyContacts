package com.example.mycontactsapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuario_actual")
data class UsuarioEntity(
    @PrimaryKey val id: Int,
    val username: String
)
