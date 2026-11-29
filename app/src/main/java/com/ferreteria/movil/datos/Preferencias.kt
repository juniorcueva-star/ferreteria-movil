package com.ferreteria.movil.datos

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ferreteria.movil.datos.api.ClienteApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.almacen: DataStore<Preferences> by preferencesDataStore(name = "ivera")

/** Lo que necesita la app para arrancar: a que servidor conectarse y si hay alguien con sesion. */
data class EstadoGuardado(val servidor: String?, val sesion: Sesion?)

/** Lo que la app recuerda en el celular: la direccion del servidor y la sesion. */
class Preferencias(private val context: Context) {

    private object Claves {
        val SERVIDOR = stringPreferencesKey("servidor")
        val SESION = stringPreferencesKey("sesion")
    }

    val estado: Flow<EstadoGuardado> = context.almacen.data.map { p ->
        EstadoGuardado(p[Claves.SERVIDOR], p[Claves.SESION]?.let(::leerSesion)?.takeIf { it.vigente() })
    }

    val servidor: Flow<String?> = estado.map { it.servidor }
    val sesion: Flow<Sesion?> = estado.map { it.sesion }

    /** Cambiar de servidor cierra la sesion: el token de un servidor no sirve en otro. */
    suspend fun guardarServidor(url: String) {
        context.almacen.edit {
            if (it[Claves.SERVIDOR] != url) it.remove(Claves.SESION)
            it[Claves.SERVIDOR] = url
        }
    }

    suspend fun guardarSesion(sesion: Sesion) {
        context.almacen.edit { it[Claves.SESION] = ClienteApi.json.encodeToString(Sesion.serializer(), sesion) }
    }

    suspend fun cerrarSesion() {
        context.almacen.edit { it.remove(Claves.SESION) }
    }

    private fun leerSesion(texto: String): Sesion? =
        runCatching { ClienteApi.json.decodeFromString(Sesion.serializer(), texto) }.getOrNull()
}
