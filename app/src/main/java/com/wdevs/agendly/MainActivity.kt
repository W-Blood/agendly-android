package com.wdevs.agendly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.wdevs.agendly.model.Negocio
import com.wdevs.agendly.model.RolUsuario
import com.wdevs.agendly.model.Usuario
import com.wdevs.agendly.ui.screens.*
import com.wdevs.agendly.ui.theme.AgendlyTheme

private enum class PantallaAgendly {
    ACCESO,
    REGISTRO,
    DASHBOARD,
    PERFIL
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AgendlyTheme {
                AgendlyAppNavigation()
            }
        }
    }
}

@Composable
fun AgendlyAppNavigation() {
    var pantallaActual by remember { mutableStateOf(PantallaAgendly.ACCESO) }
    var usuarioActual by remember { mutableStateOf<Usuario?>(null) }
    var negocioActual by remember { mutableStateOf<Negocio?>(null) }
    val negociosRegistrados = remember { mutableStateListOf<Negocio>() }

    when (pantallaActual) {
        PantallaAgendly.ACCESO -> {
            AccesoScreen(
                onLoginExitoso = { usuario ->
                    usuarioActual = usuario
                    pantallaActual = PantallaAgendly.DASHBOARD
                },
                onIrARegistro = {
                    pantallaActual = PantallaAgendly.REGISTRO
                }
            )
        }

        PantallaAgendly.REGISTRO -> {
            RegistroScreen(
                onRegistroExitoso = { usuario, negocio ->
                    usuarioActual = usuario
                    negocioActual = negocio
                    if (negocio != null) {
                        val idx = negociosRegistrados.indexOfFirst { it.id == negocio.id }
                        if (idx >= 0) {
                            negociosRegistrados[idx] = negocio
                        } else {
                            negociosRegistrados.add(negocio)
                        }
                    }
                    pantallaActual = PantallaAgendly.DASHBOARD
                },
                onVolverALogin = {
                    pantallaActual = PantallaAgendly.ACCESO
                }
            )
        }

        PantallaAgendly.DASHBOARD -> {
            val u = usuarioActual
            if (u == null) {
                pantallaActual = PantallaAgendly.ACCESO
            } else if (u.rol == RolUsuario.STAFF) {
                NegocioDashboardScreen(
                    usuario = u,
                    negocio = negocioActual,
                    onActualizarNegocio = { actualizado ->
                        negocioActual = actualizado
                        val idx = negociosRegistrados.indexOfFirst { it.id == actualizado.id }
                        if (idx >= 0) {
                            negociosRegistrados[idx] = actualizado
                        } else {
                            negociosRegistrados.add(actualizado)
                        }
                    },
                    onAbrirPerfil = { pantallaActual = PantallaAgendly.PERFIL },
                    onCerrarSesion = {
                        usuarioActual = null
                        negocioActual = null
                        pantallaActual = PantallaAgendly.ACCESO
                    }
                )
            } else {
                ClienteDashboardScreen(
                    usuario = u,
                    negociosExtra = negociosRegistrados.toList(),
                    onAbrirPerfil = { pantallaActual = PantallaAgendly.PERFIL },
                    onCerrarSesion = {
                        usuarioActual = null
                        pantallaActual = PantallaAgendly.ACCESO
                    }
                )
            }
        }

        PantallaAgendly.PERFIL -> {
            val u = usuarioActual
            if (u == null) {
                pantallaActual = PantallaAgendly.ACCESO
            } else {
                PerfilScreen(
                    usuario = u,
                    onGuardarCambios = { actualizado ->
                        usuarioActual = actualizado
                    },
                    onVolver = {
                        pantallaActual = PantallaAgendly.DASHBOARD
                    }
                )
            }
        }
    }
}