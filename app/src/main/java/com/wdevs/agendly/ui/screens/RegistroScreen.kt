package com.wdevs.agendly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.wdevs.agendly.model.Negocio
import com.wdevs.agendly.model.RolUsuario
import com.wdevs.agendly.model.Usuario
import com.wdevs.agendly.ui.components.*


@Composable
fun RegistroScreen(
    onRegistroExitoso: (Usuario, Negocio?) -> Unit,
    onVolverALogin: () -> Unit
) {
    var modoRegistro by remember { mutableStateOf(RolUsuario.CLIENTE) }

    var nombreCompleto by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }

    var nombreNegocio by remember { mutableStateOf("") }
    var rubroNegocio by remember { mutableStateOf("") }
    var direccionNegocio by remember { mutableStateOf("") }

    var mensajeError by remember { mutableStateOf<String?>(null) }
    var cuentaCreadaDialogo by remember { mutableStateOf(false) }
    var usuarioCreado by remember { mutableStateOf<Usuario?>(null) }
    var negocioCreado by remember { mutableStateOf<Negocio?>(null) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AgendlyColors.BgDark)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = AgendlyColors.BgCard,
            border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Crear cuenta en Agendly",
                    color = AgendlyColors.TextWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Elige tu rol y completa los datos obligatorios",
                    color = AgendlyColors.TextSlogan,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                SelectorRolAgendly(
                    rolSeleccionado = modoRegistro,
                    onSeleccionarRol = {
                        modoRegistro = it
                        mensajeError = null
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (modoRegistro == RolUsuario.STAFF) {
                    EtiquetaCampo("Nombre del negocio o empresa")
                    CampoTextoAgendly(
                        valor = nombreNegocio,
                        onValorChange = { nombreNegocio = it },
                        placeholder = "Ej. Barbería Central / Clínica Salud"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    EtiquetaCampo("Rubro o tipo de establecimiento")
                    CampoTextoAgendly(
                        valor = rubroNegocio,
                        onValorChange = { rubroNegocio = it },
                        placeholder = "Ej. Barbería, Salud, Estética, Taller"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    EtiquetaCampo("Dirección / Ubicación")
                    CampoTextoAgendly(
                        valor = direccionNegocio,
                        onValorChange = { direccionNegocio = it },
                        placeholder = "Dirección del local o consultorio"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    EtiquetaCampo("Nombre del encargado o administrador")
                    CampoTextoAgendly(
                        valor = nombreCompleto,
                        onValorChange = { nombreCompleto = it },
                        placeholder = "Tu nombre y apellido"
                    )
                } else {
                    EtiquetaCampo("Nombre completo")
                    CampoTextoAgendly(
                        valor = nombreCompleto,
                        onValorChange = { nombreCompleto = it },
                        placeholder = "Tu nombre y apellido"
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    EtiquetaCampo("Teléfono de contacto")
                    CampoTextoAgendly(
                        valor = telefono,
                        onValorChange = { telefono = it },
                        placeholder = "Teléfono o WhatsApp (opcional)"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                EtiquetaCampo("Correo electrónico")
                CampoTextoAgendly(
                    valor = correo,
                    onValorChange = { correo = it },
                    placeholder = "correo@ejemplo.com"
                )

                Spacer(modifier = Modifier.height(10.dp))

                EtiquetaCampo("Contraseña")
                CampoPasswordAgendly(
                    valor = password,
                    onValorChange = { password = it },
                    placeholder = "Crea una contraseña segura"
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mín. 8 caracteres, 1 mayúscula, 1 minúscula y 1 número",
                    color = AgendlyColors.TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                EtiquetaCampo("Confirmar contraseña")
                CampoPasswordAgendly(
                    valor = confirmarPassword,
                    onValorChange = { confirmarPassword = it },
                    placeholder = "Repite tu contraseña"
                )

                if (mensajeError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = mensajeError!!,
                        color = Color(0xFFF87171),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                BotonPrimarioAgendly(
                    texto = "Crear cuenta",
                    onClick = {
                        if (nombreCompleto.isBlank() || correo.isBlank() || password.isBlank() || confirmarPassword.isBlank()) {
                            mensajeError = "Completa todos los campos obligatorios."
                            return@BotonPrimarioAgendly
                        }

                        val errorPass = PasswordValidator.validarPasswordSegura(password)
                        if (errorPass != null) {
                            mensajeError = errorPass
                            return@BotonPrimarioAgendly
                        }

                        if (password != confirmarPassword) {
                            mensajeError = "Las contraseñas no coinciden."
                            return@BotonPrimarioAgendly
                        }

                        var nuevoNegocio: Negocio? = null
                        if (modoRegistro == RolUsuario.STAFF) {
                            if (nombreNegocio.isBlank() || rubroNegocio.isBlank() || direccionNegocio.isBlank()) {
                                mensajeError = "Completa el nombre, rubro y dirección del negocio."
                                return@BotonPrimarioAgendly
                            }
                            nuevoNegocio = Negocio(
                                id = (100..999).random(),
                                nombre = nombreNegocio.trim(),
                                rubro = rubroNegocio.trim(),
                                direccion = direccionNegocio.trim(),
                                referenciaMapa = direccionNegocio.trim()
                            )
                        }

                        mensajeError = null
                        val nuevoUsuario = Usuario(
                            id = (10..999).random(),
                            nombre = nombreCompleto.trim(),
                            correo = correo.trim(),
                            rol = modoRegistro,
                            ubicacion = if (modoRegistro == RolUsuario.STAFF) direccionNegocio.trim() else "Maracay, Aragua",
                            rubro = if (modoRegistro == RolUsuario.STAFF) rubroNegocio.trim() else null,
                            ubicacionMapa = if (modoRegistro == RolUsuario.STAFF) direccionNegocio.trim() else null,
                            correoVerificado = true
                        )

                        usuarioCreado = nuevoUsuario
                        negocioCreado = nuevoNegocio
                        cuentaCreadaDialogo = true
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                BotonSecundarioAgendly(
                    texto = "Ya tengo cuenta · Iniciar sesión",
                    onClick = onVolverALogin
                )
            }
        }
    }

    if (cuentaCreadaDialogo && usuarioCreado != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = AgendlyColors.BgCard,
            title = {
                Text(
                    text = "¡Cuenta creada!",
                    color = AgendlyColors.TextWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Tu cuenta en Agendly ha sido registrada correctamente.",
                    color = AgendlyColors.TextSlogan,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val u = usuarioCreado!!
                        val n = negocioCreado
                        cuentaCreadaDialogo = false
                        onRegistroExitoso(u, n)
                    }
                ) {
                    Text(
                        text = "Continuar",
                        color = AgendlyColors.TealAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }
}

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        text = texto,
        color = AgendlyColors.TextWhite,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    )
}