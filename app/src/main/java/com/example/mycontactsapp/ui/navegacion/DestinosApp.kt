package com.example.mycontactsapp.ui.navegacion

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.ui.graphics.vector.ImageVector

object DestinosApp {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val DASHBOARD = "dashboard"
    const val LISTA = "lista"
    const val DETALLE = "detalle"
    const val DETALLE_CON_ID = "detalle?id={id}"
    fun detalle(id: String? = null): String =
        if (id == null) DETALLE else "detalle?id=$id"
}

enum class EntradaDrawer(val ruta: String, val titulo: String, val icono: ImageVector) {
    Dashboard(DestinosApp.DASHBOARD, "Inicio", Icons.Filled.Dashboard),
    Contactos(DestinosApp.LISTA, "Contactos", Icons.Filled.Contacts),
    Sync("__sync__", "Sincronizar", Icons.Filled.CloudSync),
    CerrarSesion("__logout__", "Cerrar sesion", Icons.AutoMirrored.Filled.ExitToApp)
}
