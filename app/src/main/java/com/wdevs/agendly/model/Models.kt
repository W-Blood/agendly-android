package com.wdevs.agendly.model

enum class RolUsuario {
    CLIENTE,
    STAFF
}

data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: RolUsuario,
    val ubicacion: String = "",
    val rubro: String? = null,
    val ubicacionMapa: String? = null,
    val fotoPerfilUri: String? = null,
    val correoVerificado: Boolean = true
)

data class Negocio(
    val id: Int,
    val nombre: String,
    val rubro: String,
    val direccion: String,
    val referenciaMapa: String = direccion,
    val descripcion: String = "",
    val telefono: String = "",
    val redesSociales: String = "",
    val imagenesUri: List<String> = emptyList()
)

data class Cita(
    val id: Int,
    val negocioId: Int,
    val nombreNegocio: String,
    val clienteId: Int,
    val nombreCliente: String,
    val fecha: String,
    val hora: String,
    val notas: String,
    val estado: String = "PENDIENTE"
)