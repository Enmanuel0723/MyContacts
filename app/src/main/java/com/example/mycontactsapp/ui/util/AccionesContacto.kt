package com.example.mycontactsapp.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

private val NoDigitos = Regex("[^\\d+]")

fun llamarA(context: Context, telefono: String) {
    val numero = telefono.replace(NoDigitos, "")
    if (numero.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero"))
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No se pudo abrir el marcador.", Toast.LENGTH_SHORT).show()
    }
}

fun abrirWhatsApp(context: Context, telefono: String) {
    val numero = telefono.replace(NoDigitos, "").trimStart('+')
    if (numero.isBlank()) return
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$numero"))
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No se pudo abrir WhatsApp.", Toast.LENGTH_SHORT).show()
    }
}
