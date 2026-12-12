package com.wdevs.agendly.data


import com.wdevs.agendly.model.Cita
import com.wdevs.agendly.model.Negocio

object AgendlyRepository {
    val negociosIniciales = listOf(
        Negocio(
            1,
            "Estudio Aura Maracay",
            "Estética y Belleza",
            "Av. Las Delicias, Maracay, Aragua",
            "Av. Las Delicias, Maracay, Aragua"
        ),
        Negocio(2, "Barbería El Centro", "Barbería", "Centro de Maracay, Aragua", "Centro de Maracay, Aragua"),
        Negocio(3, "Clínica Dental Aragua", "Salud", "El Limón, Maracay, Aragua", "El Limón, Maracay, Aragua"),
        Negocio(4, "Taller Mecánico Express", "Automotriz", "Turmero, Aragua", "Turmero, Aragua")
    )

    val citasIniciales = listOf(
        Cita(
            id = 101,
            negocioId = 2,
            nombreNegocio = "Barbería El Centro",
            clienteId = 1,
            nombreCliente = "Cliente Agendly",
            fecha = "2026-12-15",
            hora = "10:00 AM",
            notas = "Corte clásico y perfilado",
            estado = "CONFIRMADA"
        )
    )
}