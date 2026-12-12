package com.wdevs.agendly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendly.app.ui.theme.AgendlyColors
import com.agendly.app.util.PasswordValidator
import com.wdevs.agendly.model.RolUsuario
import com.wdevs.agendly.model.Usuario
import com.wdevs.agendly.ui.components.*


@Composable
fun AccesoScreen(
    onLoginExitoso: (Usuario) -> Unit,
    onIrARegistro: () -> Unit
) {
    var rolSeleccionado by remember { mutableStateOf(RolUsuario.CLIENTE) }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeAlerta by remember { mutableStateOf<String?>(null) }
    var avisoSeguridadPass by remember { mutableStateOf<String?>(null) }
    var usuarioPendienteNavegar by remember { mutableStateOf<Usuario?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AgendlyColors.BgDark)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LogoAgendlyImagen(size = 86.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Agendly",
                color = AgendlyColors.TealAccent,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Reserva citas al instante o administra la agenda de tu negocio",
                color = AgendlyColors.TextSlogan,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AgendlyColors.BgCard,
                border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Elige cómo deseas ingresar",
                        color = AgendlyColors.TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    SelectorRolAgendly(
                        rolSeleccionado = rolSeleccionado,
                        onSeleccionarRol = { rolSeleccionado = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CampoTextoAgendly(
                        valor = correo,
                        onValorChange = { correo = it },
                        placeholder = "Correo electrónico"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    CampoPasswordAgendly(
                        valor = password,
                        onValorChange = { password = it },
                        placeholder = "Contraseña"
                    )

                    if (mensajeAlerta != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = mensajeAlerta!!,
                            color = Color(0xFFF87171),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    BotonPrimarioAgendly(
                        texto = "Iniciar sesión",
                        onClick = {
                            if (correo.isBlank() || password.isBlank()) {
                                mensajeAlerta = "Ingresa tu correo y contraseña."
                                return@BotonPrimarioAgendly
                            }
                            mensajeAlerta = null

                            val nombreBase = correo.substringBefore("@").replaceFirstChar { it.uppercase() }
                            val usuario = Usuario(
                                id = 1,
                                nombre = if (nombreBase.isBlank()) "Usuario Agendly" else nombreBase,
                                correo = correo.trim(),
                                rol = rolSeleccionado,
                                ubicacion = "Maracay, Aragua"
                            )

                            val errorPass = PasswordValidator.validarPasswordSegura(password)
                            if (errorPass != null) {
                                usuarioPendienteNavegar = usuario
                                avisoSeguridadPass =
                                    "Por seguridad, te recomendamos actualizar tu contraseña desde tu perfil.\n" +
                                            "Requisitos: mín. 8 caracteres, 1 mayúscula, 1 minúscula y 1 número."
                            } else {
                                onLoginExitoso(usuario)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    BotonSecundarioAgendly(
                        texto = "Crear cuenta nueva",
                        onClick = onIrARegistro
                    )
                }
            }
        }
    }

    if (avisoSeguridadPass != null && usuarioPendienteNavegar != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = AgendlyColors.BgCard,
            title = {
                Text(
                    text = "Notificación de seguridad",
                    color = AgendlyColors.TextWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = avisoSeguridadPass!!,
                    color = AgendlyColors.TextSlogan,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val destino = usuarioPendienteNavegar!!
                        avisoSeguridadPass = null
                        usuarioPendienteNavegar = null
                        onLoginExitoso(destino)
                    }
                ) {
                    Text(
                        text = "Continuar al perfil",
                        color = AgendlyColors.TealAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}