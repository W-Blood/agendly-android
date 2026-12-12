package com.wdevs.agendly.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendly.app.ui.theme.AgendlyColors
import com.wdevs.agendly.data.AgendlyRepository
import com.wdevs.agendly.model.Cita
import com.wdevs.agendly.model.Negocio
import com.wdevs.agendly.model.Usuario
import com.wdevs.agendly.ui.components.*


@Composable
fun NegocioDashboardScreen(
    usuario: Usuario,
    negocio: Negocio?,
    onActualizarNegocio: (Negocio) -> Unit = {},
    onAbrirPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var pestanaInferior by remember { mutableStateOf(PestanaInferiorAgendly.INICIO) }

    var negocioState by remember(negocio) {
        mutableStateOf(
            negocio ?: Negocio(
                id = 2,
                nombre = "Mi Negocio Agendly",
                rubro = usuario.rubro ?: "Servicios",
                direccion = usuario.ubicacion.ifBlank { "Maracay, Aragua" },
                descripcion = "",
                telefono = "",
                redesSociales = "",
                imagenesUri = emptyList()
            )
        )
    }

    var telefono by remember(negocioState.id) { mutableStateOf(negocioState.telefono) }
    var redes by remember(negocioState.id) { mutableStateOf(negocioState.redesSociales) }
    var descripcion by remember(negocioState.id) { mutableStateOf(negocioState.descripcion) }
    val galeriaFotos = remember(negocioState.id) {
        mutableStateListOf<String>().apply { addAll(negocioState.imagenesUri) }
    }
    var guardadoConfirmado by remember { mutableStateOf(false) }

    val selectorFotosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(6)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val nuevas = uris.map { it.toString() }.filter { it !in galeriaFotos }
            galeriaFotos.addAll(nuevas)
            val actualizado = negocioState.copy(
                telefono = telefono.trim(),
                redesSociales = redes.trim(),
                descripcion = descripcion.trim(),
                imagenesUri = galeriaFotos.toList()
            )
            negocioState = actualizado
            onActualizarNegocio(actualizado)
            guardadoConfirmado = true
        }
    }

    val citasAgenda = remember {
        mutableStateListOf<Cita>().apply {
            addAll(AgendlyRepository.citasIniciales)
            add(
                Cita(
                    id = 102,
                    negocioId = negocioState.id,
                    nombreNegocio = negocioState.nombre,
                    clienteId = 5,
                    nombreCliente = "María González",
                    fecha = "2026-12-16",
                    hora = "02:00 PM",
                    notas = "Consulta general",
                    estado = "PENDIENTE"
                )
            )
        }
    }

    val pendientes = citasAgenda.count { it.estado == "PENDIENTE" }
    val confirmadas = citasAgenda.count { it.estado == "CONFIRMADA" }

    Scaffold(
        containerColor = AgendlyColors.BgDark,
        bottomBar = {
            BarraInferiorAgendly(
                seleccionada = pestanaInferior,
                onSeleccionar = { elegida ->
                    if (elegida == PestanaInferiorAgendly.PERFIL) {
                        onAbrirPerfil()
                    } else {
                        pestanaInferior = elegida
                    }
                },
                cantidadCitas = citasAgenda.size,
                esStaff = true
            )
        }
    ) { paddingValues ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = paddingValues.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(AgendlyColors.BgDark)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AgendlyColors.BgCard,
                    border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                AvatarPerfilEditable(
                                    fotoUri = usuario.fotoPerfilUri,
                                    onSeleccionarFoto = {},
                                    size = 46.dp,
                                    editable = false
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = negocioState.nombre,
                                        color = AgendlyColors.TextWhite,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${usuario.nombre} · ${negocioState.direccion}",
                                        color = AgendlyColors.TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            IconButton(onClick = onCerrarSesion) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                                    contentDescription = "Salir",
                                    tint = AgendlyColors.TealAccent
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ResumenBadge("Pendientes", pendientes.toString(), Modifier.weight(1f))
                            ResumenBadge("Confirmadas", confirmadas.toString(), Modifier.weight(1f))
                        }
                    }
                }
            }

            if (pestanaInferior == PestanaInferiorAgendly.NEGOCIO) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AgendlyColors.BgCard,
                        border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        tint = AgendlyColors.TealAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Fotos (${galeriaFotos.size})",
                                        color = AgendlyColors.TextWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        selectorFotosLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, AgendlyColors.TealAccent),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = "Agregar fotos",
                                        tint = AgendlyColors.TealAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Fotos",
                                        color = AgendlyColors.TextWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (galeriaFotos.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    galeriaFotos.forEach { uriStr ->
                                        val bmp = rememberImagenDesdeUri(uriStr)
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = AgendlyColors.BgInput,
                                            border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
                                            modifier = Modifier.size(96.dp)
                                        ) {
                                            if (bmp != null) {
                                                Image(
                                                    bitmap = bmp,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Call, contentDescription = null, tint = AgendlyColors.TealAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                CampoTextoAgendly(
                                    valor = telefono,
                                    onValorChange = { telefono = it; guardadoConfirmado = false },
                                    placeholder = "Teléfono",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = AgendlyColors.TealAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                CampoTextoAgendly(
                                    valor = redes,
                                    onValorChange = { redes = it; guardadoConfirmado = false },
                                    placeholder = "Redes sociales (@usuario)",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Description, contentDescription = null, tint = AgendlyColors.TealAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                CampoTextoAgendly(
                                    valor = descripcion,
                                    onValorChange = { descripcion = it; guardadoConfirmado = false },
                                    placeholder = "Descripción breve",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (guardadoConfirmado) {
                                Text(
                                    text = "Guardado",
                                    color = AgendlyColors.TealAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            BotonPrimarioAgendly(
                                texto = "Guardar",
                                onClick = {
                                    val actualizado = negocioState.copy(
                                        telefono = telefono.trim(),
                                        redesSociales = redes.trim(),
                                        descripcion = descripcion.trim(),
                                        imagenesUri = galeriaFotos.toList()
                                    )
                                    negocioState = actualizado
                                    onActualizarNegocio(actualizado)
                                    guardadoConfirmado = true
                                }
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = "Citas (${citasAgenda.size})",
                        color = AgendlyColors.TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(citasAgenda.toList(), key = { it.id }) { cita ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = AgendlyColors.BgCard,
                        border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = cita.nombreCliente,
                                    color = AgendlyColors.TextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = cita.estado,
                                    color = if (cita.estado == "CANCELADA") Color(0xFFF87171) else AgendlyColors.TealAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${cita.fecha} · ${cita.hora}",
                                color = AgendlyColors.TextSlogan,
                                fontSize = 12.sp
                            )
                            Text(
                                text = cita.notas,
                                color = AgendlyColors.TextMuted,
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BotonPrimarioAgendly(
                                    texto = "Confirmar",
                                    onClick = {
                                        val idx = citasAgenda.indexOfFirst { it.id == cita.id }
                                        if (idx >= 0) citasAgenda[idx] = cita.copy(estado = "CONFIRMADA")
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                BotonSecundarioAgendly(
                                    texto = "Cancelar",
                                    onClick = {
                                        val idx = citasAgenda.indexOfFirst { it.id == cita.id }
                                        if (idx >= 0) citasAgenda[idx] = cita.copy(estado = "CANCELADA")
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumenBadge(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AgendlyColors.BgInput,
        border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = valor, color = AgendlyColors.TealAccent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = titulo, color = AgendlyColors.TextMuted, fontSize = 11.sp)
        }
    }
}