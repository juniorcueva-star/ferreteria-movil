package com.ferreteria.movil.datos.api

import kotlinx.serialization.Serializable

/** Formato unico de error de la API (ErrorResponse del backend). */
@Serializable
data class ErrorApi(
    val codigo: String = "",
    val mensaje: String = "",
    val detalle: List<String> = emptyList(),
)
