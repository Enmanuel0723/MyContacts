package com.example.mycontactsapp.ui.pantalla.login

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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mycontactsapp.ui.componente.LogoApp
import com.example.mycontactsapp.ui.theme.IndigoBase
import com.example.mycontactsapp.ui.theme.VioletAccent

@Composable
fun PantallaLogin(
    onIrARegistro: () -> Unit,
    viewModel: PantallaLoginViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val esquema = MaterialTheme.colorScheme

    Scaffold(containerColor = esquema.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(
                        Brush.verticalGradient(listOf(IndigoBase, VioletAccent))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LogoApp(tamano = 96.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "MyContacts",
                        color = esquema.onPrimary,
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tus contactos, siempre contigo",
                        color = esquema.onPrimary.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Surface(
                color = esquema.background,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .offsetUp()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Text(
                        text = "Bienvenido",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Inicia sesion para continuar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = esquema.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                    )

                    CampoUsuario(
                        valor = estado.username,
                        habilitado = !estado.cargando,
                        onValor = viewModel::alCambiarUsername
                    )

                    Spacer(Modifier.height(14.dp))

                    CampoPassword(
                        valor = estado.password,
                        habilitado = !estado.cargando,
                        visible = estado.mostrarPassword,
                        onValor = viewModel::alCambiarPassword,
                        onAlternarVisibilidad = viewModel::alternarMostrarPassword
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = estado.recordarme,
                            onCheckedChange = viewModel::alCambiarRecordarme,
                            enabled = !estado.cargando
                        )
                        Text(
                            text = "Recordarme",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 4.dp)
                        )
                    }

                    if (estado.error != null) {
                        Text(
                            text = estado.error!!,
                            color = esquema.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Button(
                        onClick = viewModel::enviar,
                        enabled = !estado.cargando,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoBase),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(top = 0.dp)
                    ) {
                        if (estado.cargando) {
                            CircularProgressIndicator(
                                color = esquema.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(end = 4.dp)
                            )
                            Spacer(Modifier.size(8.dp))
                        }
                        Text(
                            text = "Iniciar sesion",
                            style = MaterialTheme.typography.titleMedium,
                            color = esquema.onPrimary
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "No tienes cuenta?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = esquema.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onIrARegistro,
                            enabled = !estado.cargando
                        ) {
                            Text(
                                text = "Crear cuenta",
                                style = MaterialTheme.typography.labelLarge,
                                color = IndigoBase
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampoUsuario(
    valor: String,
    habilitado: Boolean,
    onValor: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text("Usuario") },
        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
        singleLine = true,
        enabled = habilitado,
        shape = RoundedCornerShape(14.dp),
        colors = coloresTexto(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CampoPassword(
    valor: String,
    habilitado: Boolean,
    visible: Boolean,
    onValor: (String) -> Unit,
    onAlternarVisibilidad: () -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text("Contrasena") },
        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = onAlternarVisibilidad) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Ocultar contrasena" else "Mostrar contrasena"
                )
            }
        },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        enabled = habilitado,
        shape = RoundedCornerShape(14.dp),
        colors = coloresTexto(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun coloresTexto() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = IndigoBase,
    focusedLabelColor = IndigoBase,
    focusedLeadingIconColor = IndigoBase,
    cursorColor = IndigoBase
)

private fun Modifier.offsetUp(): Modifier = this
    .padding(top = 0.dp)
    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
