package com.example.mycontactsapp.ui.pantalla.detalle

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mycontactsapp.ui.componente.AvatarContacto
import com.example.mycontactsapp.ui.theme.EmeraldAccent
import com.example.mycontactsapp.ui.theme.IndigoBase
import com.example.mycontactsapp.ui.theme.SkyAccent
import com.example.mycontactsapp.ui.theme.VioletAccent
import com.example.mycontactsapp.ui.util.abrirWhatsApp
import com.example.mycontactsapp.ui.util.llamarA

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalle(
    onVolver: () -> Unit,
    viewModel: PantallaDetalleViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val esquema = MaterialTheme.colorScheme

    Scaffold(
        containerColor = esquema.background,
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    if (estado.modoEdicion) {
                        IconButton(onClick = { viewModel.eliminar(onVolver) }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Eliminar",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        if (estado.cargando) {
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Brush.verticalGradient(listOf(IndigoBase, VioletAccent))),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AvatarContacto(
                        nombre = estado.name.ifBlank { "?" },
                        tamano = 96.dp
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (estado.name.isBlank()) "Nuevo contacto" else estado.name,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (estado.modoEdicion) "Editar informacion" else "Rellena los datos",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                CampoEtiquetado(
                    valor = estado.name,
                    label = "Nombre",
                    icono = Icons.Filled.Person,
                    onValor = viewModel::alCambiarName,
                    habilitado = !estado.guardando
                )
                Spacer(Modifier.height(12.dp))
                CampoEtiquetado(
                    valor = estado.phone,
                    label = "Telefono",
                    icono = Icons.Filled.PhoneAndroid,
                    onValor = viewModel::alCambiarPhone,
                    habilitado = !estado.guardando,
                    tipo = KeyboardType.Phone
                )
                Spacer(Modifier.height(12.dp))
                CampoEtiquetado(
                    valor = estado.email,
                    label = "Correo",
                    icono = Icons.Filled.Email,
                    onValor = viewModel::alCambiarEmail,
                    habilitado = !estado.guardando,
                    tipo = KeyboardType.Email
                )

                if (estado.modoEdicion && estado.phone.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { llamarA(context, estado.phone) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = EmeraldAccent)
                            Text(text = "Llamar", modifier = Modifier.padding(start = 8.dp))
                        }
                        FilledTonalButton(
                            onClick = { abrirWhatsApp(context, estado.phone) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = SkyAccent)
                            Text(text = "WhatsApp", modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }

                if (estado.error != null) {
                    Text(
                        text = estado.error!!,
                        color = esquema.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = { viewModel.guardar(onVolver) },
                    enabled = !estado.guardando,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoBase),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    if (estado.guardando) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                    }
                    Text(
                        text = "Guardar",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun CampoEtiquetado(
    valor: String,
    label: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    onValor: (String) -> Unit,
    habilitado: Boolean,
    tipo: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(label) },
        leadingIcon = { Icon(icono, contentDescription = null) },
        singleLine = true,
        enabled = habilitado,
        keyboardOptions = KeyboardOptions(keyboardType = tipo),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = IndigoBase,
            focusedLabelColor = IndigoBase,
            focusedLeadingIconColor = IndigoBase,
            cursorColor = IndigoBase
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
