package com.ferreteria.movil.datos

import com.ferreteria.movil.datos.api.ClienteApi

/** Comprueba que en esa direccion responde el backend de Ivera (y no otra pagina o nada). */
object ProbadorConexion {
    const val NO_ES_IVERA = "En esa dirección responde algo, pero no es el servidor de Ivera. Revisa la IP y el puerto (normalmente 8080)."

    suspend fun probar(urlBase: String): Resultado<Unit> {
        val respuesta = when (val r = llamar { ClienteApi.crear(urlBase).yo() }) {
            is Resultado.Ok -> r.valor
            is Resultado.Error -> return r
        }
        // Sin token, nuestro backend responde 401 con su formato de error
        val esIvera = respuesta.code() == 401 &&
            respuesta.errorBody()?.string()?.let { Errores.leerErrorApi(it) } != null
        return if (esIvera || respuesta.isSuccessful) Resultado.Ok(Unit) else Resultado.Error(NO_ES_IVERA, estado = respuesta.code())
    }
}
