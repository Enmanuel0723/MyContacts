package com.example.mycontactsapp.ui.componente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycontactsapp.ui.theme.AvatarPalette
import kotlin.math.absoluteValue

@Composable
fun AvatarContacto(
    nombre: String,
    modifier: Modifier = Modifier,
    tamano: Dp = 44.dp
) {
    val iniciales = calcularIniciales(nombre)
    val color = colorParaTexto(nombre)
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = iniciales,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = (tamano.value * 0.38f).sp,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

private fun calcularIniciales(nombre: String): String {
    val partes = nombre.trim().split(" ").filter { it.isNotBlank() }
    return when {
        partes.isEmpty() -> "?"
        partes.size == 1 -> partes[0].take(2).uppercase()
        else -> (partes.first().take(1) + partes.last().take(1)).uppercase()
    }
}

fun colorParaTexto(texto: String): Color {
    if (texto.isBlank()) return AvatarPalette.first()
    val indice = (texto.hashCode().absoluteValue) % AvatarPalette.size
    return AvatarPalette[indice]
}
