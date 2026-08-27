package com.example.mycontactsapp.data.mapper

import com.example.mycontactsapp.data.local.ContactoEntity
import com.example.mycontactsapp.data.local.UsuarioEntity
import com.example.mycontactsapp.data.remote.dto.ContactoSincronizacionDto
import com.example.mycontactsapp.data.remote.dto.RespuestaContactoDto
import com.example.mycontactsapp.data.remote.dto.SolicitudContactoDto
import com.example.mycontactsapp.dominio.modelo.Contacto
import com.example.mycontactsapp.dominio.modelo.Usuario
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val iso8601UtcFormato: SimpleDateFormat
    get() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

private val iso8601ParserFlex: SimpleDateFormat
    get() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

fun Long.aIso8601(): String = iso8601UtcFormato.format(Date(this))

fun String.aEpochMillis(): Long {
    if (isBlank()) return 0L

    var normalizado = trim()
    if (normalizado.endsWith("Z")) {
        normalizado = normalizado.dropLast(1)
    } else {
        val idxOffset = normalizado.lastIndexOfAny(charArrayOf('+', '-'), startIndex = normalizado.length - 1)
        if (idxOffset > 10) {
            normalizado = normalizado.substring(0, idxOffset)
        }
    }

    val punto = normalizado.indexOf('.')
    normalizado = when {
        punto < 0 -> "$normalizado.000"
        normalizado.length - punto > 4 -> normalizado.substring(0, punto + 4)
        normalizado.length - punto < 4 -> normalizado.padEnd(punto + 4, '0')
        else -> normalizado
    }

    return iso8601ParserFlex.parse(normalizado)?.time ?: 0L
}

fun ContactoEntity.aDominio(): Contacto =
    Contacto(id = id, name = name, phone = phone, email = email, updatedAt = updatedAt)

fun Contacto.aEntidad(userId: Int, isPendingSync: Boolean): ContactoEntity =
    ContactoEntity(
        id = id,
        userId = userId,
        name = name,
        phone = phone,
        email = email,
        updatedAt = updatedAt,
        isDeleted = false,
        isPendingSync = isPendingSync
    )

fun Contacto.aSolicitudDto(): SolicitudContactoDto =
    SolicitudContactoDto(id = id, name = name, phone = phone, email = email)

fun RespuestaContactoDto.aEntidad(userId: Int, isPendingSync: Boolean = false): ContactoEntity =
    ContactoEntity(
        id = id,
        userId = userId,
        name = name,
        phone = phone,
        email = email,
        updatedAt = updatedAt.aEpochMillis(),
        isDeleted = false,
        isPendingSync = isPendingSync
    )

fun ContactoEntity.aSincronizacionDto(): ContactoSincronizacionDto =
    ContactoSincronizacionDto(
        id = id,
        name = name,
        phone = phone,
        email = email,
        updatedAt = updatedAt.aIso8601(),
        isDeleted = isDeleted
    )

fun ContactoSincronizacionDto.aEntidad(userId: Int): ContactoEntity =
    ContactoEntity(
        id = id,
        userId = userId,
        name = name,
        phone = phone,
        email = email,
        updatedAt = updatedAt.aEpochMillis(),
        isDeleted = isDeleted,
        isPendingSync = false
    )

fun UsuarioEntity.aDominio(): Usuario = Usuario(id = id, username = username)
