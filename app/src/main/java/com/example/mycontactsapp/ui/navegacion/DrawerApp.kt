package com.example.mycontactsapp.ui.navegacion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mycontactsapp.dominio.modelo.Usuario
import com.example.mycontactsapp.ui.componente.LogoApp
import com.example.mycontactsapp.ui.theme.IndigoBase
import com.example.mycontactsapp.ui.theme.VioletAccent

@Composable
fun ContenidoDrawer(
    usuario: Usuario?,
    seleccionada: String,
    onSeleccionar: (EntradaDrawer) -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxHeight()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Brush.linearGradient(listOf(IndigoBase, VioletAccent)))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom) {
                LogoApp(tamano = 56.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = usuario?.username ?: "Invitado",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "MyContacts",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        EntradaDrawer.entries.filter { it != EntradaDrawer.CerrarSesion }.forEach { entrada ->
            NavigationDrawerItem(
                icon = { Icon(entrada.icono, contentDescription = null) },
                label = { Text(entrada.titulo, fontWeight = FontWeight.Medium) },
                selected = entrada.ruta == seleccionada,
                onClick = { onSeleccionar(entrada) },
                shape = RoundedCornerShape(14.dp),
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = IndigoBase,
                    selectedTextColor = IndigoBase
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(12.dp))

        NavigationDrawerItem(
            icon = { Icon(EntradaDrawer.CerrarSesion.icono, contentDescription = null) },
            label = { Text(EntradaDrawer.CerrarSesion.titulo, fontWeight = FontWeight.Medium) },
            selected = false,
            onClick = { onSeleccionar(EntradaDrawer.CerrarSesion) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
        )
    }
}
