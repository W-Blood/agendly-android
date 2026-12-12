package com.wdevs.agendly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendly.app.ui.theme.AgendlyColors
import com.agendly.app.util.PasswordValidator
import com.wdevs.agendly.model.RolUsuario
import com.wdevs.agendly.model.Usuario
import com.wdevs.agendly.ui.components.AvatarPerfilEditable
import com.wdevs.agendly.ui.components.BotonPrimarioAgendly
import com.wdevs.agendly.ui.components.BotonSecundarioAgendly
import com.wdevs.agendly.ui.components.CampoPasswordAgendly
import com.wdevs.agendly.ui.components.CampoTextoAgendly


@Composable
fun PerfilScreen(
    usuario: Usuario,
    onGuardarCambios: (Usuario) -> Unit,
    onVolver: () -> Unit
) {
    var fotoUri by remember(usuario.fotoPerfilUri) { mutableStateOf(usuario.fotoPerfilUri) }
    var nombre by remember(usuario.nombre) { mutableStateOf(usuario.nombre) }
    var ubicacion by remember(usuario.ubicacion) { mutableStateOf(usuario.ubicacion) }
    var rubro by remember(usuario.rubro) { mutableStateOf(usuario.rubro ?: "") }
    var nuevaPassword by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }

    var mensajeEstado by remember { mutableStateOf<String?>(null) }
    var esError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgendlyColors.BgDark)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = AgendlyColors.TealAccent
                )
            }
            Column {
                Text(
                    text = "Perfil",
                    color = AgendlyColors.TextWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = usuario.correo,
                    color = AgendlyColors.TealAccent,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = AgendlyColors.BgCard,
            border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AvatarPerfilEditable(
                    fotoUri = fotoUri,
                    onSeleccionarFoto = { fotoUri = it },
                    size = 86.dp
                )

                Text(
                    text = if (usuario.rol == RolUsuario.STAFF) "Staff" else "Cliente",
                    color = AgendlyColors.TealAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                EtiquetaIconoPerfil(
                    icono = Icons.Rounded.Badge,
                    texto = if (usuario.rol == RolUsuario.STAFF) "Encargado" else "Nombre"
                )
                CampoTextoAgendly(
                    valor = nombre,
                    onValorChange = { nombre = it },
                    placeholder = "Nombre"
                )

                EtiquetaIconoPerfil(
                    icono = Icons.Rounded.LocationOn,
                    texto = if (usuario.rol == RolUsuario.STAFF) "Dirección" else "Ubicación"
                )
                CampoTextoAgendly(
                    valor = ubicacion,
                    onValorChange = { ubicacion = it },
                    placeholder = "Ubicación"
                )

                if (usuario.rol == RolUsuario.STAFF) {
                    EtiquetaIconoPerfil(
                        icono = Icons.Rounded.Category,
                        texto = "Rubro"
                    )
                    CampoTextoAgendly(
                        valor = rubro,
                        onValorChange = { rubro = it },
                        placeholder = "Rubro"
                    )
                }

                HorizontalDivider(
                    color = AgendlyColors.BorderSubtle,
                    modifier = Modifier.padding(vertical = 6.dp)
                )

                CampoPasswordAgendly(
                    valor = nuevaPassword,
                    onValorChange = { nuevaPassword = it },
                    placeholder = "Nueva contraseña"
                )
                CampoPasswordAgendly(
                    valor = confirmarPassword,
                    onValorChange = { confirmarPassword = it },
                    placeholder = "Confirmar contraseña"
                )
                Text(
                    text = "Mín. 8 caracteres · 1 mayúscula · 1 minúscula · 1 número",
                    color = AgendlyColors.TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                if (mensajeEstado != null) {
                    Text(
                        text = mensajeEstado!!,
                        color = if (esError) Color(0xFFF87171) else AgendlyColors.TealAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                BotonPrimarioAgendly(
                    texto = "Guardar",
                    onClick = {
                        if (nombre.isBlank()) {
                            esError = true
                            mensajeEstado = "El nombre es obligatorio."
                            return@BotonPrimarioAgendly
                        }

                        if (nuevaPassword.isNotBlank() || confirmarPassword.isNotBlank()) {
                            val err = PasswordValidator.validarPasswordSegura(nuevaPassword)
                            if (err != null) {
                                esError = true
                                mensajeEstado = err
                                return@BotonPrimarioAgendly
                            }
                            if (nuevaPassword != confirmarPassword) {
                                esError = true
                                mensajeEstado = "Las contraseñas no coinciden."
                                return@BotonPrimarioAgendly
                            }
                        }

                        esError = false
                        mensajeEstado = "Guardado"
                        nuevaPassword = ""
                        confirmarPassword = ""

                        onGuardarCambios(
                            usuario.copy(
                                nombre = nombre.trim(),
                                ubicacion = ubicacion.trim(),
                                rubro = if (usuario.rol == RolUsuario.STAFF) rubro.trim() else usuario.rubro,
                                fotoPerfilUri = fotoUri
                            )
                        )
                    }
                )

                BotonSecundarioAgendly(
                    texto = "Volver",
                    onClick = onVolver
                )
            }
        }
    }
}

@Composable
private fun EtiquetaIconoPerfil(
    icono: ImageVector,
    texto: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = AgendlyColors.TealAccent,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = texto,
            color = AgendlyColors.TextWhite,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}