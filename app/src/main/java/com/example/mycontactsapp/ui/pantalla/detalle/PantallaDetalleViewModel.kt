package com.example.mycontactsapp.ui.pantalla.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycontactsapp.dominio.casouso.ActualizarContactoCasoUso
import com.example.mycontactsapp.dominio.casouso.EliminarContactoCasoUso
import com.example.mycontactsapp.dominio.casouso.ObservarUsuarioActualCasoUso
import com.example.mycontactsapp.dominio.casouso.ObtenerContactoCasoUso
import com.example.mycontactsapp.dominio.casouso.RegistrarContactoCasoUso
import com.example.mycontactsapp.dominio.modelo.Usuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EstadoDetalle(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val modoEdicion: Boolean = false,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PantallaDetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observarUsuarioActual: ObservarUsuarioActualCasoUso,
    private val obtenerContacto: ObtenerContactoCasoUso,
    private val registrarContacto: RegistrarContactoCasoUso,
    private val actualizarContacto: ActualizarContactoCasoUso,
    private val eliminarContacto: EliminarContactoCasoUso
) : ViewModel() {

    private val contactoId: String? = savedStateHandle["id"]

    private val _estado = MutableStateFlow(EstadoDetalle(modoEdicion = contactoId != null))
    val estado: StateFlow<EstadoDetalle> = _estado.asStateFlow()

    private val usuario: StateFlow<Usuario?> = observarUsuarioActual()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        if (contactoId != null) {
            _estado.update { it.copy(cargando = true) }
            viewModelScope.launch {
                val contacto = obtenerContacto(contactoId)
                _estado.update {
                    if (contacto != null) {
                        it.copy(
                            name = contacto.name,
                            phone = contacto.phone.orEmpty(),
                            email = contacto.email.orEmpty(),
                            cargando = false
                        )
                    } else {
                        it.copy(cargando = false, error = "No se encontro el contacto.")
                    }
                }
            }
        }
    }

    fun alCambiarName(valor: String) {
        _estado.update { it.copy(name = valor, error = null) }
    }

    fun alCambiarPhone(valor: String) {
        _estado.update { it.copy(phone = valor, error = null) }
    }

    fun alCambiarEmail(valor: String) {
        _estado.update { it.copy(email = valor, error = null) }
    }

    fun guardar(onExito: () -> Unit) {
        val actual = _estado.value
        if (actual.name.isBlank()) {
            _estado.update { it.copy(error = "El nombre es obligatorio.") }
            return
        }
        val userId = usuario.value?.id
        if (userId == null) {
            _estado.update { it.copy(error = "No hay sesion activa.") }
            return
        }
        _estado.update { it.copy(guardando = true, error = null) }
        viewModelScope.launch {
            val phone = actual.phone.ifBlank { null }
            val email = actual.email.ifBlank { null }
            if (contactoId == null) {
                registrarContacto(userId, actual.name, phone, email)
            } else {
                actualizarContacto(contactoId, actual.name, phone, email)
            }
            _estado.update { it.copy(guardando = false) }
            onExito()
        }
    }

    fun eliminar(onExito: () -> Unit) {
        val id = contactoId ?: return
        viewModelScope.launch {
            eliminarContacto(id)
            onExito()
        }
    }
}
