package com.example.mycontactsapp.ui.pantalla.lista

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycontactsapp.dominio.casouso.BuscarContactosCasoUso
import com.example.mycontactsapp.dominio.casouso.ObservarContactosCasoUso
import com.example.mycontactsapp.dominio.casouso.ObservarSincronizacionCasoUso
import com.example.mycontactsapp.dominio.casouso.ObservarUsuarioActualCasoUso
import com.example.mycontactsapp.dominio.casouso.SincronizarAhoraCasoUso
import com.example.mycontactsapp.dominio.modelo.Contacto
import com.example.mycontactsapp.dominio.modelo.EstadoSincronizacion
import com.example.mycontactsapp.dominio.modelo.Usuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PantallaListaViewModel @Inject constructor(
    observarUsuarioActual: ObservarUsuarioActualCasoUso,
    observarSincronizacion: ObservarSincronizacionCasoUso,
    private val observarContactos: ObservarContactosCasoUso,
    private val buscarContactos: BuscarContactosCasoUso,
    private val sincronizarAhora: SincronizarAhoraCasoUso
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val usuario: StateFlow<Usuario?> = observarUsuarioActual()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val estadoSync: StateFlow<EstadoSincronizacion> = observarSincronizacion()

    val contactos: StateFlow<List<Contacto>> =
        combine(usuario, _query) { u, q -> u to q }
            .flatMapLatest { (u, q) ->
                when {
                    u == null -> flowOf(emptyList())
                    q.isBlank() -> observarContactos(u.id)
                    else -> buscarContactos(u.id, q)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun alCambiarQuery(valor: String) {
        _query.value = valor
    }

    fun reintentarSync() {
        val userId = usuario.value?.id ?: return
        sincronizarAhora(userId)
    }
}
