package com.ferreteria.movil.datos

import com.ferreteria.movil.datos.api.ApiFerreteria
import com.ferreteria.movil.datos.api.ClienteApi
import com.ferreteria.movil.datos.api.LoginPeticion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Punto unico para hablar con el backend: arma el cliente con el servidor y el token guardados, inicia y cierra
 * sesion. Si el servidor rechaza el token, borra la sesion y la app vuelve sola al inicio de sesion.
 */
class Conexion(
    private val preferencias: Preferencias,
    private val alcance: CoroutineScope,
    private val fabrica: (url: String, token: () -> String?, alVencer: () -> Unit) -> ApiFerreteria = ClienteApi::crear,
) {
    @Volatile private var token: String? = null
    private var cache: Pair<String, ApiFerreteria>? = null

    /** Cliente listo para usar, o null si todavia no se configuro el servidor. */
    suspend fun api(): ApiFerreteria? {
        val estado = preferencias.estado.first()
        val url = estado.servidor ?: return null
        token = estado.sesion?.token
        cache?.let { (u, api) -> if (u == url) return api }
        return fabrica(url, { token }, { alcance.launch { preferencias.cerrarSesion() } }).also { cache = url to it }
    }

    suspend fun iniciarSesion(usuario: String, clave: String): Resultado<Sesion> {
        val api = api() ?: return Resultado.Error(SIN_SERVIDOR)
        token = null
        val r = llamar { api.login(LoginPeticion(usuario.trim(), clave)) }
        return when (r) {
            is Resultado.Error -> if (r.codigo == "CREDENCIALES_INVALIDAS") Resultado.Error(CREDENCIALES, r.codigo, r.estado) else r
            is Resultado.Ok -> {
                val sesion = Sesion(r.valor.token, r.valor.expiraEn, r.valor.usuario)
                preferencias.guardarSesion(sesion)
                token = sesion.token
                Resultado.Ok(sesion)
            }
        }
    }

    suspend fun cerrarSesion() {
        token = null
        preferencias.cerrarSesion()
    }

    companion object {
        const val CREDENCIALES = "Usuario o contraseña incorrectos."
        const val SIN_SERVIDOR = "Primero configura la dirección del servidor."
    }
}
