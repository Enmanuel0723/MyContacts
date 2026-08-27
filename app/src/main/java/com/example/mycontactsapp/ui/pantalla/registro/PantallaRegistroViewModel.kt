package com.example.mycontactsapp.ui.pantalla.registro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycontactsapp.dominio.casouso.RegistrarUsuarioCasoUso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoRegistro(
    val username: String = "",
    val password: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PantallaRegistroViewModel @Inject constructor(
    private val registrarUsuario: RegistrarUsuarioCasoUso
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoRegistro())
    val estado: StateFlow<EstadoRegistro> = _estado.asStateFlow()

    fun alCambiarUsername(valor: String) {
        _estado.update { it.copy(username = valor, error = null) }
    }

    fun alCambiarPassword(valor: String) {
        _estado.update { it.copy(password = valor, error = null) }
    }

    fun enviar() {
        val actual = _estado.value
        if (actual.username.isBlank() || actual.password.length < 3) {
            _estado.update {
                it.copy(error = "Usuario requerido y contrasena de al menos 3 caracteres.")
            }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            val resultado = registrarUsuario(actual.username, actual.password)
            resultado.onFailure { throwable ->
                _estado.update {
                    it.copy(cargando = false, error = throwable.message ?: "No se pudo registrar.")
                }
            }.onSuccess {
                _estado.update { it.copy(cargando = false) }
            }
        }
    }
}
