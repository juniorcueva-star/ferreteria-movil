package com.ferreteria.movil.datos

import com.ferreteria.movil.datos.api.Usuario
import kotlinx.serialization.Serializable
import java.time.Instant

/** Sesion guardada en el celular. El token dura un turno (8 horas); despues hay que volver a entrar. */
@Serializable
data class Sesion(val token: String, val expiraEn: String, val usuario: Usuario) {

    fun vigente(ahora: Instant = Instant.now()): Boolean =
        runCatching { Instant.parse(expiraEn).isAfter(ahora) }.getOrDefault(false)

    val rol: Rol get() = Rol.desde(usuario.rol)
}

enum class Rol(val nombre: String) {
    ADMIN("Dueño"),
    VENDEDOR("Vendedor"),
    ALMACENERO("Almacenero"),
    DESCONOCIDO("Usuario");

    /** Solo el dueño y el almacenero ajustan inventario (igual que en la API). */
    val ajustaInventario: Boolean get() = this == ADMIN || this == ALMACENERO

    companion object {
        fun desde(texto: String): Rol = entries.firstOrNull { it.name == texto.uppercase() } ?: DESCONOCIDO
    }
}
