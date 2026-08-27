package com.example.mycontactsapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contactos")
data class ContactoEntity(
    @PrimaryKey val id: String,
    val userId: Int,
    val name: String,
    val phone: String?,
    val email: String?,
    val updatedAt: Long,
    val isDeleted: Boolean = false,
    val isPendingSync: Boolean = false
)
