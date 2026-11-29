package com.ferreteria.movil.datos

import com.ferreteria.movil.datos.api.ClienteApi
import com.ferreteria.movil.datos.api.ErrorApi
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Resultado de una llamada al servidor, con un mensaje en espanol listo para mostrar si fallo. */
sealed interface Resultado<out T> {
    data class Ok<T>(val valor: T) : Resultado<T>
    data class Error(val mensaje: String, val codigo: String? = null, val estado: Int? = null) : Resultado<Nothing>
}

object Errores {
    const val SIN_CONEXION = "No se pudo conectar con el servidor. Revisa que el celular y la laptop estén en la misma red Wi-Fi y que el servidor esté encendido."
    const val TIEMPO_AGOTADO = "El servidor tardó demasiado en responder. Inténtalo de nuevo."
    const val SESION_VENCIDA = "Tu sesión terminó. Vuelve a iniciar sesión."
    const val SIN_PERMISO = "Tu usuario no tiene permiso para hacer esto."
    const val DESCONOCIDO = "Ocurrió un error inesperado. Inténtalo de nuevo."

    /** Convierte una excepcion de red en un mensaje para el usuario. */
    fun deExcepcion(e: Throwable): Resultado.Error = when (e) {
        is SocketTimeoutException -> Resultado.Error(TIEMPO_AGOTADO)
        is ConnectException, is UnknownHostException -> Resultado.Error(SIN_CONEXION)
        is HttpException -> deRespuesta(e.response())
        is IOException -> Resultado.Error(SIN_CONEXION)
        else -> Resultado.Error(DESCONOCIDO)
    }

    /** Lee el error de la API (codigo y mensaje en espanol que ya envia el backend). */
    fun deRespuesta(respuesta: Response<*>?): Resultado.Error {
        val estado = respuesta?.code()
        val error = respuesta?.errorBody()?.string()?.let { leerErrorApi(it) }
        val mensaje = when {
            estado == 401 -> SESION_VENCIDA
            estado == 403 -> error?.mensaje?.takeIf { it.isNotBlank() } ?: SIN_PERMISO
            !error?.mensaje.isNullOrBlank() -> error!!.mensaje
            else -> DESCONOCIDO
        }
        return Resultado.Error(mensaje, error?.codigo, estado)
    }

    fun leerErrorApi(cuerpo: String): ErrorApi? =
        runCatching { ClienteApi.json.decodeFromString(ErrorApi.serializer(), cuerpo) }.getOrNull()
            ?.takeIf { it.codigo.isNotBlank() }
}

/** Ejecuta una llamada y atrapa los errores de red para que la pantalla nunca se caiga. */
suspend fun <T> llamar(bloque: suspend () -> T): Resultado<T> = try {
    Resultado.Ok(bloque())
} catch (e: Exception) {
    if (e is kotlinx.coroutines.CancellationException) throw e
    Errores.deExcepcion(e)
}
