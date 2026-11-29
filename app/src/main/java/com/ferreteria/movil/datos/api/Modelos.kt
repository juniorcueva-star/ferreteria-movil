package com.ferreteria.movil.datos.api

import kotlinx.serialization.Serializable

/** Formato unico de error de la API (ErrorResponse del backend). */
@Serializable
data class ErrorApi(
    val codigo: String = "",
    val mensaje: String = "",
    val detalle: List<String> = emptyList(),
)

@Serializable
data class LoginPeticion(val username: String, val password: String)

/** expiraEn llega como instante ISO-8601 (Ej: 2026-11-29T18:00:00Z). */
@Serializable
data class LoginRespuesta(val token: String, val tipo: String = "Bearer", val expiraEn: String, val usuario: Usuario)

@Serializable
data class Usuario(
    val id: Long,
    val nombres: String,
    val username: String,
    val rol: String,
    val ubicacionId: Long? = null,
    val ubicacionNombre: String? = null,
    val activo: Boolean = true,
)
