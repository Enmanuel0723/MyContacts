package com.example.mycontactsapp.ui.pantalla.lista

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mycontactsapp.dominio.modelo.Contacto
import com.example.mycontactsapp.dominio.modelo.EstadoSincronizacion
import com.example.mycontactsapp.ui.componente.AvatarContacto
import com.example.mycontactsapp.ui.theme.IndigoBase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLista(
    onAbrirDrawer: () -> Unit,
    onIrACrear: () -> Unit,
    onIrADetalle: (String) -> Unit,
    viewModel: PantallaListaViewModel = hiltViewModel()
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val contactos by viewModel.contactos.collectAsStateWithLifecycle()
    val estadoSync by viewModel.estadoSync.collectAsStateWithLifecycle()
    val esquema = MaterialTheme.colorScheme

    Scaffold(
        containerColor = esquema.background,
        topBar = {
            TopAppBar(
                title = { Text("Contactos", fontWeight = FontWeight.SemiBold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            BannerSincronizacion(estado = estadoSync, onReintentar = viewModel::reintentarSync)

            OutlinedTextField(
                value = query,
                onValueChange = viewModel::alCambiarQuery,
                placeholder = { Text("Buscar por nombre, telefono o correo") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IndigoBase,
                    focusedLeadingIconColor = IndigoBase,
                    cursorColor = IndigoBase
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (contactos.isEmpty()) {
                EstadoVacio(esBusqueda = query.isNotBlank())
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = contactos, key = { it.id }) { contacto ->
                        ContactoTarjeta(contacto = contacto, onClick = { onIrADetalle(contacto.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun BannerSincronizacion(
    estado: EstadoSincronizacion,
    onReintentar: () -> Unit
) {
    if (estado is EstadoSincronizacion.Ocioso) return

    val fondo: Color = when (estado) {
        EstadoSincronizacion.Sincronizando -> MaterialTheme.colorScheme.tertiaryContainer
        is EstadoSincronizacion.Exitoso -> MaterialTheme.colorScheme.primaryContainer
        is EstadoSincronizacion.Error -> MaterialTheme.colorScheme.errorContainer
        EstadoSincronizacion.Ocioso -> return
    }

    val texto: String = when (estado) {
        EstadoSincronizacion.Sincronizando -> "Sincronizando..."
        is EstadoSincronizacion.Exitoso -> "Datos sincronizados"
        is EstadoSincronizacion.Error -> estado.mensaje
        EstadoSincronizacion.Ocioso -> return
    }

    Surface(
        color = fondo,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (estado) {
                EstadoSincronizacion.Sincronizando -> CircularProgressIndicator(
                    modifier = Modifier.size(18.dp), strokeWidth = 2.dp
                )
                is EstadoSincronizacion.Exitoso -> Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                else -> {}
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            )
            if (estado is EstadoSincronizacion.Error) {
                TextButton(onClick = onReintentar) {
                    Text("Reintentar")
                }
            }
        }
    }
}

@Composable
private fun ContactoTarjeta(contacto: Contacto, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarContacto(nombre = contacto.name, tamano = 48.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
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
        }
    }
}

@Composable
private fun EstadoVacio(esBusqueda: Boolean) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(IndigoBase.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Contacts,
                    contentDescription = null,
                    tint = IndigoBase,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = if (esBusqueda) "Sin resultados" else "Aun no tienes contactos",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (esBusqueda) "Prueba otra busqueda." else "Toca el boton + para agregar el primero.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, start = 24.dp, end = 24.dp)
            )
        }
    }
}
