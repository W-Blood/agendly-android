package com.wdevs.agendly.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendly.app.ui.theme.AgendlyColors
import com.wdevs.agendly.model.RolUsuario


enum class PestanaInferiorAgendly {
    INICIO,
    CITAS,
    NEGOCIO,
    PERFIL
}

@Composable
fun BarraInferiorAgendly(
    seleccionada: PestanaInferiorAgendly,
    onSeleccionar: (PestanaInferiorAgendly) -> Unit,
    cantidadCitas: Int = 0,
    esStaff: Boolean = false
) {
    NavigationBar(
        containerColor = AgendlyColors.BgCard,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = seleccionada == PestanaInferiorAgendly.INICIO,
            onClick = { onSeleccionar(PestanaInferiorAgendly.INICIO) },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Inicio"
                )
            },
            label = { Text("Inicio", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AgendlyColors.BgDark,
                selectedTextColor = AgendlyColors.TealAccent,
                indicatorColor = AgendlyColors.TealAccent,
                unselectedIconColor = AgendlyColors.TextMuted,
                unselectedTextColor = AgendlyColors.TextMuted
            )
        )

        NavigationBarItem(
            selected = seleccionada == PestanaInferiorAgendly.CITAS,
            onClick = { onSeleccionar(PestanaInferiorAgendly.CITAS) },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.EventNote,
                    contentDescription = "Citas"
                )
            },
            label = {
                Text(
                    text = if (cantidadCitas > 0) "Citas ($cantidadCitas)" else "Citas",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AgendlyColors.BgDark,
                selectedTextColor = AgendlyColors.TealAccent,
                indicatorColor = AgendlyColors.TealAccent,
                unselectedIconColor = AgendlyColors.TextMuted,
                unselectedTextColor = AgendlyColors.TextMuted
            )
        )

        if (esStaff) {
            NavigationBarItem(
                selected = seleccionada == PestanaInferiorAgendly.NEGOCIO,
                onClick = { onSeleccionar(PestanaInferiorAgendly.NEGOCIO) },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = "Negocio"
                    )
                },
                label = { Text("Negocio", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AgendlyColors.BgDark,
                    selectedTextColor = AgendlyColors.TealAccent,
                    indicatorColor = AgendlyColors.TealAccent,
                    unselectedIconColor = AgendlyColors.TextMuted,
                    unselectedTextColor = AgendlyColors.TextMuted
                )
            )
        } else {
            NavigationBarItem(
                selected = seleccionada == PestanaInferiorAgendly.CITAS,
                onClick = { onSeleccionar(PestanaInferiorAgendly.CITAS) },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.EventNote,
                        contentDescription = "Citas"
                    )
                },
                label = {
                    Text(
                        text = if (cantidadCitas > 0) "Citas ($cantidadCitas)" else "Citas",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AgendlyColors.BgDark,
                    selectedTextColor = AgendlyColors.TealAccent,
                    indicatorColor = AgendlyColors.TealAccent,
                    unselectedIconColor = AgendlyColors.TextMuted,
                    unselectedTextColor = AgendlyColors.TextMuted
                )
            )
        }
        NavigationBarItem(
            selected = seleccionada == PestanaInferiorAgendly.PERFIL,
            onClick = { onSeleccionar(PestanaInferiorAgendly.PERFIL) },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Perfil"
                )
            },
            label = { Text("Perfil", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AgendlyColors.BgDark,
                selectedTextColor = AgendlyColors.TealAccent,
                indicatorColor = AgendlyColors.TealAccent,
                unselectedIconColor = AgendlyColors.TextMuted,
                unselectedTextColor = AgendlyColors.TextMuted
            )
        )
    }
}

@Composable
fun SelectorRolAgendly(
    rolSeleccionado: RolUsuario,
    onSeleccionarRol: (RolUsuario) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RolPill(
            texto = "Quiero ser cliente",
            seleccionado = rolSeleccionado == RolUsuario.CLIENTE,
            onClick = { onSeleccionarRol(RolUsuario.CLIENTE) },
            modifier = Modifier.weight(1f)
        )
        RolPill(
            texto = "Deseo gestionar mis citas",
            seleccionado = rolSeleccionado == RolUsuario.STAFF,
            onClick = { onSeleccionarRol(RolUsuario.STAFF) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RolPill(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondo = if (seleccionado) AgendlyColors.TealAccent else AgendlyColors.BgUnselected
    val textoColor = if (seleccionado) AgendlyColors.BgDark else AgendlyColors.TextMuted
    val bordeColor = if (seleccionado) AgendlyColors.TealAccent else AgendlyColors.BorderSubtle

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .background(fondo)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            border = BorderStroke(1.5.dp, bordeColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = texto,
                    color = textoColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CampoTextoAgendly(
    valor: String,
    onValorChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        placeholder = { Text(placeholder, color = AgendlyColors.TextMuted, fontSize = 13.sp) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = AgendlyColors.BgInput,
            unfocusedContainerColor = AgendlyColors.BgInput,
            focusedTextColor = AgendlyColors.TextWhite,
            unfocusedTextColor = AgendlyColors.TextWhite,
            cursorColor = AgendlyColors.TealAccent,
            focusedBorderColor = AgendlyColors.TealAccent,
            unfocusedBorderColor = AgendlyColors.BorderSubtle
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun CampoPasswordAgendly(
    valor: String,
    onValorChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        placeholder = { Text(placeholder, color = AgendlyColors.TextMuted, fontSize = 13.sp) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (visible) "Ocultar contraseña" else "Ver contraseña",
                    tint = AgendlyColors.TealAccent
                )
            }
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = AgendlyColors.BgInput,
            unfocusedContainerColor = AgendlyColors.BgInput,
            focusedTextColor = AgendlyColors.TextWhite,
            unfocusedTextColor = AgendlyColors.TextWhite,
            cursorColor = AgendlyColors.TealAccent,
            focusedBorderColor = AgendlyColors.TealAccent,
            unfocusedBorderColor = AgendlyColors.BorderSubtle
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun BotonPrimarioAgendly(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AgendlyColors.TealAccent,
            contentColor = AgendlyColors.BgDark
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(text = texto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun BotonSecundarioAgendly(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, AgendlyColors.TealAccent),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AgendlyColors.BgInput,
            contentColor = AgendlyColors.TextWhite
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(text = texto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}