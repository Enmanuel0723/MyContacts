package com.example.mycontactsapp.ui.pantalla.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mycontactsapp.dominio.modelo.Contacto
import com.example.mycontactsapp.ui.componente.AvatarContacto
import com.example.mycontactsapp.ui.pantalla.lista.BannerSincronizacion
import com.example.mycontactsapp.ui.theme.EmeraldAccent
import com.example.mycontactsapp.ui.theme.IndigoBase
import com.example.mycontactsapp.ui.theme.RoseAccent
import com.example.mycontactsapp.ui.theme.SkyAccent
import com.example.mycontactsapp.ui.theme.VioletAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDashboard(
    onAbrirDrawer: () -> Unit,
    onIrACrear: () -> Unit,
    onIrAContactos: () -> Unit,
    onIrADetalle: (String) -> Unit,
    viewModel: PantallaDashboardViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val estadoSync by viewModel.estadoSync.collectAsStateWithLifecycle()
    val esquema = MaterialTheme.colorScheme

    Scaffold(
        containerColor = esquema.background,
        topBar = {
            TopAppBar(
                title = { Text("Inicio", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onAbrirDrawer) {
                        Icon(Icons.Filled.Menu, contentDescription = "Abrir menu")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = esquema.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onIrACrear,
                containerColor = IndigoBase,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar contacto")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item {
                BannerSincronizacion(
                    estado = estadoSync,
                    onReintentar = viewModel::sincronizar
                )
            }
            item {
                Saludo(
                    nombre = estado.usuario?.username ?: "usuario"
                )
            }
            item {
                Estadisticas(
                    total = estado.total,
                    conTelefono = estado.conTelefono,
                    conCorreo = estado.conCorreo
                )
            }
            item {
                AccionesRapidas(
                    onIrACrear = onIrACrear,
                    onIrAContactos = onIrAContactos,
                    onSincronizar = viewModel::sincronizar
                )
            }
            item {
                CabeceraSeccion(
                    titulo = "Contactos recientes",
                    accionTexto = if (estado.contactos.isNotEmpty()) "Ver todos" else null,
                    onAccion = onIrAContactos
                )
            }
            if (estado.recientes.isEmpty()) {
                item { EmptyStateRecientes(onIrACrear = onIrACrear) }
            } else {
                items(estado.recientes, key = { it.id }) { c ->
                    ContactoFila(contacto = c, onClick = { onIrADetalle(c.id) })
                }
            }
            item { Spacer(Modifier.height(96.dp)) }
        }
    }
}

@Composable
private fun Saludo(nombre: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Hola, $nombre",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Aqui tienes un resumen de tu agenda.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Estadisticas(total: Int, conTelefono: Int, conCorreo: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TarjetaEstadistica(
            titulo = "Total",
            valor = total.toString(),
            icono = Icons.Filled.Contacts,
            color = IndigoBase,
            modifier = Modifier.weight(1f)
        )
        TarjetaEstadistica(
            titulo = "Con tel.",
            valor = conTelefono.toString(),
            icono = Icons.Filled.PhoneAndroid,
            color = EmeraldAccent,
            modifier = Modifier.weight(1f)
        )
        TarjetaEstadistica(
            titulo = "Con correo",
            valor = conCorreo.toString(),
            icono = Icons.Filled.Email,
            color = SkyAccent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TarjetaEstadistica(
    titulo: String,
    valor: String,
    icono: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = valor,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AccionesRapidas(
    onIrACrear: () -> Unit,
    onIrAContactos: () -> Unit,
    onSincronizar: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
        Text(
            text = "Acciones rapidas",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AccionRapida(
                titulo = "Agregar",
                icono = Icons.Filled.Add,
                gradiente = Brush.linearGradient(listOf(IndigoBase, VioletAccent)),
                onClick = onIrACrear,
                modifier = Modifier.weight(1f)
            )
            AccionRapida(
                titulo = "Buscar",
                icono = Icons.Filled.Search,
                gradiente = Brush.linearGradient(listOf(SkyAccent, EmeraldAccent)),
                onClick = onIrAContactos,
                modifier = Modifier.weight(1f)
            )
            AccionRapida(
                titulo = "Sync",
                icono = Icons.Filled.CloudSync,
                gradiente = Brush.linearGradient(listOf(RoseAccent, VioletAccent)),
                onClick = onSincronizar,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AccionRapida(
    titulo: String,
    icono: ImageVector,
    gradiente: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = modifier.height(104.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(gradiente)
                .padding(14.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
            )
            Text(
                text = titulo,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}

@Composable
private fun CabeceraSeccion(
    titulo: String,
    accionTexto: String?,
    onAccion: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (accionTexto != null) {
            Row(
                modifier = Modifier.clickable(onClick = onAccion),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = accionTexto,
                    color = IndigoBase,
                    style = MaterialTheme.typography.labelLarge
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = IndigoBase,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(start = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun ContactoFila(contacto: Contacto, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarContacto(nombre = contacto.name, tamano = 44.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = contacto.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                val sub = listOfNotNull(contacto.phone, contacto.email)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                if (sub.isNotBlank()) {
                    Text(
                        text = sub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (!contacto.phone.isNullOrBlank()) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = null,
                    tint = EmeraldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.size(12.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = null,
                    tint = SkyAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyStateRecientes(onIrACrear: () -> Unit) {
    Card(
        onClick = onIrACrear,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(IndigoBase.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = IndigoBase
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {
                Text(
                    text = "Sin contactos aun",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Toca para crear tu primer contacto.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = IndigoBase
            )
        }
    }
}
