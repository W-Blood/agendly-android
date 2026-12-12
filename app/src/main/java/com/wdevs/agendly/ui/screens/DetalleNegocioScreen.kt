package com.wdevs.agendly.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendly.app.ui.theme.AgendlyColors
import com.wdevs.agendly.model.Negocio
import com.wdevs.agendly.ui.components.BotonPrimarioAgendly
import com.wdevs.agendly.ui.components.rememberImagenDesdeUri

@Composable
fun DetalleNegocioScreen(
    negocio: Negocio,
    onAgendarCita: (fecha: String, hora: String, notas: String) -> Unit,
    onVolver: () -> Unit
) {
    var mostrarDialogoAgenda by remember { mutableStateOf(false) }
    val galeria = if (negocio.imagenesUri.isNotEmpty()) negocio.imagenesUri else listOf<String?>(null)
    val pagerState = rememberPagerState(pageCount = { galeria.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgendlyColors.BgDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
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
            Text(
                text = negocio.nombre,
                color = AgendlyColors.TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Carrusel de imágenes
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AgendlyColors.BgCard,
            border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val bitmap = rememberImagenDesdeUri(galeria[page])
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = "${negocio.nombre} ${page + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = negocio.nombre,
                                tint = AgendlyColors.TealAccent,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                }

                if (galeria.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    ) {
                        repeat(galeria.size) { index ->
                            val activa = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .size(if (activa) 10.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (activa) AgendlyColors.TealAccent
                                        else AgendlyColors.TextMuted.copy(alpha = 0.6f)
                                    )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Información y contacto con íconos
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AgendlyColors.BgCard,
            border = BorderStroke(1.dp, AgendlyColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = negocio.rubro,
                    color = AgendlyColors.TealAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                DatoIconoNegocio(
                    icono = Icons.Rounded.LocationOn,
                    valor = negocio.direccion
                )

                if (negocio.descripcion.isNotBlank()) {
                    DatoIconoNegocio(
                        icono = Icons.Rounded.Description,
                        valor = negocio.descripcion
                    )
                }

                if (negocio.telefono.isNotBlank()) {
                    DatoIconoNegocio(
                        icono = Icons.Rounded.Call,
                        valor = negocio.telefono
                    )
                }

                if (negocio.redesSociales.isNotBlank()) {
                    DatoIconoNegocio(
                        icono = Icons.Rounded.Share,
                        valor = negocio.redesSociales
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        BotonPrimarioAgendly(
            texto = "Agendar cita",
            onClick = { mostrarDialogoAgenda = true }
        )
    }

    if (mostrarDialogoAgenda) {
        DialogoAgendarCitaAgendly(
            tituloNegocio = negocio.nombre,
            rubroSugerido = negocio.rubro,
            onDismiss = { mostrarDialogoAgenda = false },
            onConfirmar = { fecha, hora, notas ->
                mostrarDialogoAgenda = false
                onAgendarCita(fecha, hora, notas)
            }
        )
    }
}

@Composable
private fun DatoIconoNegocio(
    icono: ImageVector,
    valor: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = AgendlyColors.TealAccent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = valor,
            color = AgendlyColors.TextWhite,
            fontSize = 13.sp
        )
    }
}