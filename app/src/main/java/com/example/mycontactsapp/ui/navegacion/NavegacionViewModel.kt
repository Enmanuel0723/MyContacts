package com.example.mycontactsapp.ui.navegacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycontactsapp.dominio.casouso.CerrarSesionCasoUso
import com.example.mycontactsapp.dominio.casouso.ObservarUsuarioActualCasoUso
import com.example.mycontactsapp.dominio.casouso.SincronizarAhoraCasoUso
import com.example.mycontactsapp.dominio.modelo.Usuario
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NavegacionViewModel @Inject constructor(
    observarUsuarioActual: ObservarUsuarioActualCasoUso,
    private val sincronizarAhora: SincronizarAhoraCasoUso,
    private val cerrarSesionCasoUso: CerrarSesionCasoUso
) : ViewModel() {

    val usuarioActual: StateFlow<Usuario?> = observarUsuarioActual()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun sincronizar(userId: Int?) {
        val id = userId ?: return
        sincronizarAhora(id)
    }

    fun cerrarSesion() {
        viewModelScope.launch { cerrarSesionCasoUso() }
    }
}
