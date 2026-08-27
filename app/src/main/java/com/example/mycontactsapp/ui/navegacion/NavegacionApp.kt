package com.example.mycontactsapp.ui.navegacion

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mycontactsapp.ui.pantalla.dashboard.PantallaDashboard
import com.example.mycontactsapp.ui.pantalla.detalle.PantallaDetalle
import com.example.mycontactsapp.ui.pantalla.lista.PantallaLista
import com.example.mycontactsapp.ui.pantalla.login.PantallaLogin
import com.example.mycontactsapp.ui.pantalla.registro.PantallaRegistro
import kotlinx.coroutines.launch

@Composable
fun NavegacionApp() {
    val navController = rememberNavController()
    val viewModel: NavegacionViewModel = hiltViewModel()
    val usuario by viewModel.usuarioActual.collectAsStateWithLifecycle()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    LaunchedEffect(usuario) {
        val actual = navController.currentDestination?.route
        if (usuario != null && (actual == DestinosApp.LOGIN || actual == DestinosApp.REGISTRO)) {
            navController.navigate(DestinosApp.DASHBOARD) {
                popUpTo(DestinosApp.LOGIN) { inclusive = true }
            }
        } else if (usuario == null && actual != DestinosApp.LOGIN && actual != DestinosApp.REGISTRO) {
            navController.navigate(DestinosApp.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val autenticado = usuario != null

    val manejarSeleccionDrawer = remember(navController, usuario) {
        { entrada: EntradaDrawer ->
            scope.launch { drawerState.close() }
            when (entrada) {
                EntradaDrawer.Dashboard -> navController.navigate(DestinosApp.DASHBOARD) {
                    popUpTo(DestinosApp.DASHBOARD) { inclusive = true }
                    launchSingleTop = true
                }
                EntradaDrawer.Contactos -> navController.navigate(DestinosApp.LISTA) {
                    launchSingleTop = true
                }
                EntradaDrawer.Sync -> viewModel.sincronizar(usuario?.id)
                EntradaDrawer.CerrarSesion -> viewModel.cerrarSesion()
            }
            Unit
        }
    }

    val contenidoNav: @Composable () -> Unit = {
        NavHost(navController = navController, startDestination = DestinosApp.LOGIN) {
            composable(DestinosApp.LOGIN) {
                PantallaLogin(
                    onIrARegistro = { navController.navigate(DestinosApp.REGISTRO) }
                )
            }
            composable(DestinosApp.REGISTRO) {
                PantallaRegistro(onVolver = { navController.popBackStack() })
            }
            composable(DestinosApp.DASHBOARD) {
                PantallaDashboard(
                    onAbrirDrawer = { scope.launch { drawerState.open() } },
                    onIrACrear = { navController.navigate(DestinosApp.detalle()) },
                    onIrAContactos = { navController.navigate(DestinosApp.LISTA) },
                    onIrADetalle = { id -> navController.navigate(DestinosApp.detalle(id)) }
                )
            }
            composable(DestinosApp.LISTA) {
                PantallaLista(
                    onAbrirDrawer = { scope.launch { drawerState.open() } },
                    onIrACrear = { navController.navigate(DestinosApp.detalle()) },
                    onIrADetalle = { id -> navController.navigate(DestinosApp.detalle(id)) }
                )
            }
            composable(
                route = DestinosApp.DETALLE_CON_ID,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) {
                PantallaDetalle(onVolver = { navController.popBackStack() })
            }
        }
    }

    if (autenticado) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = rutaActual == DestinosApp.DASHBOARD || rutaActual == DestinosApp.LISTA,
            drawerContent = {
                ContenidoDrawer(
                    usuario = usuario,
                    seleccionada = rutaActual ?: DestinosApp.DASHBOARD,
                    onSeleccionar = { manejarSeleccionDrawer(it) }
                )
            }
        ) {
            contenidoNav()
        }
    } else {
        contenidoNav()
    }
}
