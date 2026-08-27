package com.example.mycontactsapp.ui.pantalla.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycontactsapp.data.local.PreferenciasApp
import com.example.mycontactsapp.dominio.casouso.IniciarSesionCasoUso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoLogin(
    val username: String = "",
    val password: String = "",
    val recordarme: Boolean = false,
    val mostrarPassword: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PantallaLoginViewModel @Inject constructor(
    private val iniciarSesion: IniciarSesionCasoUso,
    private val preferencias: PreferenciasApp
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoLogin())
    val estado: StateFlow<EstadoLogin> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = preferencias.preferenciasLogin.first()
            if (prefs.recordar) {
                _estado.update { it.copy(username = prefs.username, recordarme = true) }
            }
        }
    }

    fun alCambiarUsername(valor: String) {
        _estado.update { it.copy(username = valor, error = null) }
    }

    fun alCambiarPassword(valor: String) {
        _estado.update { it.copy(password = valor, error = null) }
    }

    fun alCambiarRecordarme(valor: Boolean) {
        _estado.update { it.copy(recordarme = valor) }
    }

    fun alternarMostrarPassword() {
        _estado.update { it.copy(mostrarPassword = !it.mostrarPassword) }
    }

    fun enviar() {
        val actual = _estado.value
        if (actual.username.isBlank() || actual.password.isBlank()) {
            _estado.update { it.copy(error = "Ingresa usuario y contrasena.") }
            return
        }
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            val resultado = iniciarSesion(actual.username, actual.password)
            resultado.onFailure { throwable ->
                _estado.update {
                    it.copy(cargando = false, error = throwable.message ?: "No se pudo iniciar sesion.")
                }
            }.onSuccess {
                if (actual.recordarme) {
                    preferencias.guardarLoginRecordado(actual.username.trim())
                } else {
                    preferencias.olvidarLogin()
                }
                _estado.update { it.copy(cargando = false) }
            }
        }
    }
}
