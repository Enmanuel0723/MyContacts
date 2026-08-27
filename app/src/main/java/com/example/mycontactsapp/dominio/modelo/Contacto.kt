package com.example.mycontactsapp.dominio.modelo

data class Contacto(
    val id: String,
    val name: String,
    val phone: String?,
    val email: String?,
    val updatedAt: Long
)
