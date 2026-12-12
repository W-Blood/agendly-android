package com.wdevs.agendly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendly.app.ui.theme.AgendlyColors
import com.wdevs.agendly.data.AgendlyRepository
import com.wdevs.agendly.model.Cita
import com.wdevs.agendly.model.Negocio
import com.wdevs.agendly.model.Usuario
import com.wdevs.agendly.ui.components.*


data class AvisoCliente(
    val id: Int,
    val titulo: String,
    val mensaje: String,
    val leido: Boolean = false
)

@Composable
fun ClienteDashboardScreen(
    usuario: Usuario,
    negociosExtra: List<Negocio> = emptyList(),
    onAbrirPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var pestanaInferior by remember { mutableStateOf(PestanaInferiorAgendly.INICIO) }
    var ubicacionFiltro by remember { mutableStateOf(usuario.ubicacion.ifBlank { "Maracay, Aragua" }) }
    var textoBusqueda by remember { mutableStateOf("") }
    var rubroSeleccionado by remember { mutableStateOf("Todos") }

    val negocios = remember(negociosExtra) {
        (AgendlyRepository.negociosIniciales + negociosExtra).distinctBy { it.id }
    }

    val rubrosDisponibles = remember(negocios) {
        listOf("Todos") + negocios.mapNotNull { it.rubro.takeIf { r -> r.isNotBlank() } }.distinct()
    }

    val citas = remember {
        mutableStateListOf<Cita>().apply { addAll(AgendlyRepository.citasIniciales) }
    }

    val avisos = remember {
        mutableStateListOf(
            AvisoCliente(
                id = 1,
                titulo = "Recordatorio",
                mensaje = "Cita próxima en Barbería El Centro · 2026-12-15 · 10:00 AM",
                leido = false
            )
        )
    }

    var mostrarDialogoAvisos by remember { mutableStateOf(false) }
    var negocioSeleccionadoDetalle by remember { mutableStateOf<Negocio?>(null) }
    var negocioParaReservar by remember { mutableStateOf<Negocio?>(null) }
    var citaParaModificar by remember { mutableStateOf<Cita?>(null) }

    fun registrarCita(destino: Negocio, fecha: String, hora: String, notas: String) {
        citas.add(
            0,
            Cita(
                id = (200..999).random(),
                negocioId = destino.id,
                nombreNegocio = destino.nombre,
                clienteId = usuario.id,
                nombreCliente = usuario.nombre,
                fecha = fecha,
                hora = hora,
                notas = notas,
                estado = "PENDIENTE"
            )
        )
        avisos.add(
            0,
            AvisoCliente(
                id = (1000..9999).random(),
                titulo = "Cita agendada",
                mensaje = "${destino.nombre} · $fecha · $hora",
                leido = false
            )
        )
        negocioParaReservar = null
        negocioSeleccionadoDetalle = null
        pestanaInferior = PestanaInferiorAgendly.CITAS
    }

    if (negocioSeleccionadoDetalle != null) {
        val actualNegocio = negocioSeleccionadoDetalle!!
        DetalleNegocioScreen(
            negocio = actualNegocio,
            onAgendarCita = { fecha, hora, notas ->
                registrarCita(actualNegocio, fecha, hora, notas)
            },
            onVolver = { negocioSeleccionadoDetalle = null }
        )
        return
    }

    val negociosFiltrados = remember(negocios, textoBusqueda, rubroSeleccionado, ubicacionFiltro) {
        val q = textoBusqueda.trim().lowercase()
        val ubi = ubicacionFiltro.trim().lowercase()
        negocios
            .filter { n ->
                rubroSeleccionado == "Todos" || n.rubro.equals(rubroSeleccionado, ignoreCase = true)
            }
            .filter { n ->
                q.isEmpty() ||
                        n.nombre.lowercase().contains(q) ||
                        n.rubro.lowercase().contains(q) ||
                        n.direccion.lowercase().contains(q)
            }
            .sortedWith(compareByDescending<Negocio> { n ->
                ubi.isNotEmpty() && n.direccion.lowercase().contains(ubi)
            }.thenBy { it.nombre })
    }

    val sinLeerCount = avisos.count { !it.leido }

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
                cantidadCitas = citas.size
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AgendlyColors.BgDark)
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AgendlyColors.BgCard,
                border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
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
                                onSeleccionarFoto = { onAbrirPerfil() },
                                size = 46.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = usuario.nombre,
                                    color = AgendlyColors.TextWhite,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ubicacionFiltro,
                                    color = AgendlyColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { mostrarDialogoAvisos = true },
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, AgendlyColors.TealAccent),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Avisos",
                                    tint = AgendlyColors.TealAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$sinLeerCount",
                                    color = AgendlyColors.TextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(onClick = onCerrarSesion) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                                    contentDescription = "Salir",
                                    tint = AgendlyColors.TealAccent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    CampoTextoAgendly(
                        valor = ubicacionFiltro,
                        onValorChange = { ubicacionFiltro = it },
                        placeholder = "Ubicación"
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (pestanaInferior == PestanaInferiorAgendly.INICIO) {
                CampoTextoAgendly(
                    valor = textoBusqueda,
                    onValorChange = { textoBusqueda = it },
                    placeholder = "Buscar"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rubrosDisponibles.forEach { rubro ->
                        val sel = rubro == rubroSeleccionado
                        FilterChip(
                            selected = sel,
                            onClick = { rubroSeleccionado = rubro },
                            label = {
                                Text(
                                    text = rubro,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sel) AgendlyColors.BgDark else AgendlyColors.TextWhite
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = AgendlyColors.BgInput,
                                selectedContainerColor = AgendlyColors.TealAccent
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (sel) AgendlyColors.TealAccent else AgendlyColors.BorderSubtle
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(negociosFiltrados, key = { it.id }) { negocio ->
                        TarjetaNegocioCliente(
                            negocio = negocio,
                            esCerca = ubicacionFiltro.isNotBlank() &&
                                    negocio.direccion.lowercase().contains(ubicacionFiltro.trim().lowercase()),
                            onAbrirDetalle = { negocioSeleccionadoDetalle = negocio },
                            onAgendar = { negocioParaReservar = negocio }
                        )
                    }
                }
            } else {
                if (citas.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Sin citas",
                            color = AgendlyColors.TextMuted,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(citas.toList(), key = { it.id }) { cita ->
                            TarjetaCitaCliente(
                                cita = cita,
                                onModificar = { citaParaModificar = cita },
                                onEliminar = {
                                    citas.removeAll { it.id == cita.id }
                                    avisos.add(
                                        0,
                                        AvisoCliente(
                                            id = (1000..9999).random(),
                                            titulo = "Cita eliminada",
                                            mensaje = "${cita.nombreNegocio} · ${cita.fecha}",
                                            leido = false
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (negocioParaReservar != null) {
        val destino = negocioParaReservar!!
        DialogoAgendarCitaAgendly(
            tituloNegocio = destino.nombre,
            rubroSugerido = destino.rubro,
            onDismiss = { negocioParaReservar = null },
            onConfirmar = { fecha, hora, notas ->
                registrarCita(destino, fecha, hora, notas)
            }
        )
    }

    if (citaParaModificar != null) {
        val actual = citaParaModificar!!
        var fechaEdit by remember { mutableStateOf(actual.fecha) }
        var horaEdit by remember { mutableStateOf(actual.hora) }
        var notasEdit by remember { mutableStateOf(actual.notas) }

        AlertDialog(
            onDismissRequest = { citaParaModificar = null },
            containerColor = AgendlyColors.BgCard,
            title = {
                Text(
                    text = actual.nombreNegocio,
                    color = AgendlyColors.TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SelectorFechaCalendarioAgendly(
                        fechaSeleccionada = fechaEdit,
                        onFechaSeleccionada = { fechaEdit = it }
                    )
                    SelectorHoraRelojAgendly(
                        horaSeleccionada = horaEdit,
                        onHoraSeleccionada = { horaEdit = it }
                    )
                    CampoTextoAgendly(
                        valor = notasEdit,
                        onValorChange = { notasEdit = it },
                        placeholder = "Nota"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idx = citas.indexOfFirst { it.id == actual.id }
                        if (idx >= 0) {
                            citas[idx] = actual.copy(
                                fecha = fechaEdit,
                                hora = horaEdit,
                                notas = notasEdit.trim(),
                                estado = "MODIFICADA"
                            )
                            avisos.add(
                                0,
                                AvisoCliente(
                                    id = (1000..9999).random(),
                                    titulo = "Cita actualizada",
                                    mensaje = "${actual.nombreNegocio} · $fechaEdit · $horaEdit",
                                    leido = false
                                )
                            )
                        }
                        citaParaModificar = null
                    }
                ) {
                    Text("Guardar", color = AgendlyColors.TealAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { citaParaModificar = null }) {
                    Text("Cancelar", color = AgendlyColors.TextMuted)
                }
            }
        )
    }

    if (mostrarDialogoAvisos) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoAvisos = false },
            containerColor = AgendlyColors.BgCard,
            title = {
                Text("Avisos", color = AgendlyColors.TextWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (avisos.isEmpty()) {
                        Text("Sin avisos", color = AgendlyColors.TextMuted, fontSize = 13.sp)
                    } else {
                        avisos.forEach { aviso ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AgendlyColors.BgInput,
                                border = BorderStroke(1.dp, AgendlyColors.BorderSubtle)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(aviso.titulo, color = AgendlyColors.TealAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(aviso.mensaje, color = AgendlyColors.TextWhite, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        for (i in avisos.indices) {
                            avisos[i] = avisos[i].copy(leido = true)
                        }
                        mostrarDialogoAvisos = false
                    }
                ) {
                    Text("Cerrar", color = AgendlyColors.TealAccent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun TarjetaNegocioCliente(
    negocio: Negocio,
    esCerca: Boolean,
    onAbrirDetalle: () -> Unit,
    onAgendar: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AgendlyColors.BgCard,
        border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAbrirDetalle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            ImagenNegocioPrincipal(
                imagenUri = negocio.imagenesUri.firstOrNull(),
                height = 135.dp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = negocio.nombre,
                color = AgendlyColors.TextWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = negocio.rubro,
                color = AgendlyColors.TealAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = AgendlyColors.TealAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = negocio.direccion,
                    color = AgendlyColors.TextMuted,
                    fontSize = 12.sp
                )
            }

            if (esCerca) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cerca",
                    color = AgendlyColors.TealAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            BotonPrimarioAgendly(texto = "Agendar cita", onClick = onAgendar)
        }
    }
}

@Composable
private fun TarjetaCitaCliente(
    cita: Cita,
    onModificar: () -> Unit,
    onEliminar: () -> Unit
) {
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
                    text = cita.nombreNegocio,
                    color = AgendlyColors.TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = cita.estado,
                    color = AgendlyColors.TealAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${cita.fecha} · ${cita.hora}",
                color = AgendlyColors.TextSlogan,
                fontSize = 12.sp
            )
            if (cita.notas.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = cita.notas,
                    color = AgendlyColors.TextMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onModificar,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, AgendlyColors.TealAccent),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.EditCalendar, contentDescription = "Modificar", tint = AgendlyColors.TealAccent, modifier = Modifier.size(18.dp))
                }
                OutlinedButton(
                    onClick = onEliminar,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = AgendlyColors.TextMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}