package com.example.mycontactsapp.ui.pantalla.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycontactsapp.dominio.casouso.ObservarContactosCasoUso
import com.example.mycontactsapp.dominio.casouso.ObservarSincronizacionCasoUso
import com.example.mycontactsapp.dominio.casouso.ObservarUsuarioActualCasoUso
import com.example.mycontactsapp.dominio.casouso.SincronizarAhoraCasoUso
import com.example.mycontactsapp.dominio.modelo.Contacto
import com.example.mycontactsapp.dominio.modelo.EstadoSincronizacion
import com.example.mycontactsapp.dominio.modelo.Usuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class EstadoDashboard(
    val usuario: Usuario? = null,
    val contactos: List<Contacto> = emptyList()
) {
    val total: Int get() = contactos.size
    val conTelefono: Int get() = contactos.count { !it.phone.isNullOrBlank() }
    val conCorreo: Int get() = contactos.count { !it.email.isNullOrBlank() }
    val recientes: List<Contacto> get() = contactos.sortedByDescending { it.updatedAt }.take(5)
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PantallaDashboardViewModel @Inject constructor(
    observarUsuarioActual: ObservarUsuarioActualCasoUso,
    observarSincronizacion: ObservarSincronizacionCasoUso,
    observarContactos: ObservarContactosCasoUso,
    private val sincronizarAhora: SincronizarAhoraCasoUso
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = observarUsuarioActual()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val estadoSync: StateFlow<EstadoSincronizacion> = observarSincronizacion()

    val estado: StateFlow<EstadoDashboard> = usuario
        .flatMapLatest { u ->
            if (u == null) flowOf(EstadoDashboard())
            else observarContactos(u.id).map { EstadoDashboard(usuario = u, contactos = it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoDashboard())

    fun sincronizar() {
        val userId = usuario.value?.id ?: return
        sincronizarAhora(userId)
    }
}
