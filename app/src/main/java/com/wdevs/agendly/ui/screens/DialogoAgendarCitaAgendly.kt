package com.wdevs.agendly.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendly.app.ui.theme.AgendlyColors
import com.wdevs.agendly.ui.components.CampoTextoAgendly
import com.wdevs.agendly.ui.components.SelectorFechaCalendarioAgendly
import com.wdevs.agendly.ui.components.SelectorHoraRelojAgendly
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DialogoAgendarCitaAgendly(
    tituloNegocio: String,
    rubroSugerido: String,
    onDismiss: () -> Unit,
    onConfirmar: (fecha: String, hora: String, notas: String) -> Unit
) {
    val fechaHoy = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    var fecha by remember { mutableStateOf(fechaHoy) }
    var hora by remember { mutableStateOf("10:00 AM") }
    var notas by remember { mutableStateOf(rubroSugerido) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AgendlyColors.BgCard,
        title = {
            Text(
                text = tituloNegocio,
                color = AgendlyColors.TextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SelectorFechaCalendarioAgendly(
                    fechaSeleccionada = fecha,
                    onFechaSeleccionada = { fecha = it }
                )
                SelectorHoraRelojAgendly(
                    horaSeleccionada = hora,
                    onHoraSeleccionada = { hora = it }
                )
                CampoTextoAgendly(
                    valor = notas,
                    onValorChange = { notas = it },
                    placeholder = "Servicio o nota"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmar(
                        fecha,
                        hora,
                        notas.trim().ifBlank { rubroSugerido }
                    )
                }
            ) {
                Text(
                    text = "Confirmar",
                    color = AgendlyColors.TealAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = AgendlyColors.TextMuted
                )
            }
        }
    )
}