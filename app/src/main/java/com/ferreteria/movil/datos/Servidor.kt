package com.ferreteria.movil.datos

/**
 * Direccion del servidor (el backend Spring Boot). En la tienda corre en la laptop de la red local, por ejemplo
 * 192.168.1.10:8080; en la nube sera un dominio con HTTPS.
 */
object Servidor {
    const val PUERTO_POR_DEFECTO = 8080

    /**
     * Acepta lo que escribe el usuario y devuelve una URL lista para usar, o null si no es valida.
     * "192.168.1.10" -> "http://192.168.1.10:8080/"; "https://ivera.pe" -> "https://ivera.pe/".
     */
    fun normalizar(texto: String): String? {
        var limpio = texto.trim().trimEnd('/')
        if (limpio.isEmpty() || limpio.contains(' ')) return null
        val tieneEsquema = limpio.startsWith("http://", ignoreCase = true) || limpio.startsWith("https://", ignoreCase = true)
        if (!tieneEsquema) limpio = "http://$limpio"
        val esquema = limpio.substringBefore("://").lowercase()
        val resto = limpio.substringAfter("://")
        if (resto.contains('/')) return null
        val host = resto.substringBefore(':')
        if (host.isEmpty() || !host.all { it.isLetterOrDigit() || it == '.' || it == '-' }) return null
        val puerto = if (resto.contains(':')) resto.substringAfter(':').toIntOrNull()?.takeIf { it in 1..65535 } ?: return null else null
        // Sin esquema ni puerto se asume el puerto del backend en la red local
        val puertoFinal = puerto ?: if (!tieneEsquema) PUERTO_POR_DEFECTO else null
        return "$esquema://$host${puertoFinal?.let { ":$it" } ?: ""}/"
    }
}
